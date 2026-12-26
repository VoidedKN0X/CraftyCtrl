package com.vknxworks.craftyctrl.data

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.nio.file.Files

class DownloadTest {
    private val zip = "PK\u0003\u0004".toByteArray() + ByteArray(200_000) { it.toByte() }
    private val opened = ArrayList<Long>()
    private val out = ByteArrayOutputStream()

    private fun get(body: InputStream, name: String = "world.zip", isZip: Boolean = true, type: String = "application/octet-stream", length: Long = -1, sink: OutputStream = out) =
        runCatching { Download.copy(body, name, isZip, type, length, { opened += it; sink }) {} }.exceptionOrNull()

    /** Gives one byte at a time, then ends or breaks. */
    private fun slow(b: ByteArray, breaks: Boolean = false) = object : InputStream() {
        var at = 0
        override fun read(): Int = if (at < b.size) b[at++].toInt() and 255 else if (breaks) throw IOException("gone") else -1
        override fun read(t: ByteArray, off: Int, len: Int): Int { val c = read(); if (c < 0) return -1; t[off] = c.toByte(); return 1 }
    }

    @Test fun aWholeFileArrives() {
        assertEquals(null, get(ByteArrayInputStream(zip), length = zip.size.toLong()))
        assertArrayEquals(zip, out.toByteArray())
        assertEquals(listOf(zip.size.toLong()), opened)
        out.reset()
        assertEquals(null, get(slow(zip)))
        assertArrayEquals(zip, out.toByteArray())
        // An empty file is a file, too.
        assertEquals(null, get(ByteArrayInputStream(ByteArray(0)), name = "eula.txt", isZip = false, length = 0))
        assertEquals(null, get(ByteArrayInputStream("<html>".toByteArray()), name = "index.html", isZip = false, type = "text/html"))
    }

    @Test fun nothingIsOpenedForSomethingElse() {
        assertTrue(get(ByteArrayInputStream("<html>Sign in</html>".toByteArray())) is NotTheFileException)
        assertTrue(get(ByteArrayInputStream("<html>Sign in</html>".toByteArray()), name = "server.log", isZip = false, type = "text/html; charset=utf-8") is NotTheFileException)
        assertTrue(get(ByteArrayInputStream(ByteArray(0))) is NotTheFileException)
        assertTrue(get(slow(zip.copyOf(2), breaks = true)) is IOException)
        assertEquals(emptyList<Long>(), opened)
    }

    @Test fun aPartIsAnError() {
        assertTrue(get(ByteArrayInputStream(zip.copyOf(1000)), length = zip.size.toLong()) is IOException)
        assertTrue(get(slow(zip.copyOf(1000), breaks = true)) is IOException)
    }

    @Test fun aFullPhoneIsNotTheConnection() {
        val full = object : OutputStream() { override fun write(b: Int) = throw IOException("ENOSPC") }
        assertTrue(get(ByteArrayInputStream(zip), sink = full) is WriteFailedException)
        val late = object : ByteArrayOutputStream() { override fun close() = throw IOException("ENOSPC") }
        assertTrue(get(ByteArrayInputStream(zip), sink = late) is WriteFailedException)
        assertFalse(get(slow(zip, breaks = true)) is WriteFailedException)
    }

    @Test fun whatWaitsHasNoNameAndComesOutWhole() {
        val dir = Files.createTempDirectory("crafty").toFile()
        Waiting(dir).use { w ->
            assertEquals(null, get(ByteArrayInputStream(zip), sink = w.sink))
            assertEquals(0, dir.list()!!.size)
            val copy = ByteArrayOutputStream()
            w.copyTo(copy)
            assertArrayEquals(zip, copy.toByteArray())
        }
    }
}
