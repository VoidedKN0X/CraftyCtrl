package com.vknxworks.craftyctrl.data

import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.io.RandomAccessFile

/** The phone couldn't write what came in (its storage is full, say); the connection was fine. */
class WriteFailedException(cause: Throwable) : IOException(cause)

/** What arrived isn't the file that was asked for, such as a sign-in page of something in between. */
class NotTheFileException : IOException()

/** The part of a download that needs no server and no Android. */
internal object Download {
    /**
     * Copies [input] to what [open] gives, and opens that only once the answer is known to be the file: [name] and [zip] say
     * what is expected, [type] is the answer's Content-Type and [length] its size, -1 when it wasn't said. An answer that ends
     * too early is an error. [open] gets [length].
     */
    fun copy(input: InputStream, name: String, zip: Boolean, type: String, length: Long, open: (Long) -> OutputStream, onProgress: (Long) -> Unit) {
        val buffer = ByteArray(64 * 1024)
        // Filled as far as it goes: the first piece may be a single byte.
        var n = 0
        while (n < 4) {
            val more = input.read(buffer, n, buffer.size - n)
            if (more < 0) break
            n += more
        }
        if (!isTheFile(name, zip, type, buffer, n)) throw NotTheFileException()
        val sink = write { open(length) }
        var total = 0L
        try {
            while (n >= 0) {
                write { sink.write(buffer, 0, n) }
                total += n
                onProgress(total)
                n = input.read(buffer)
            }
            if (length >= 0 && total != length) throw java.io.EOFException("$total of $length")
        } catch (e: Throwable) {
            runCatching { sink.close() }
            throw e
        }
        // Closing writes the rest out: when that fails, the file isn't whole.
        write { sink.close() }
    }

    /** Whether an answer that starts with [head] can be the file [name]. A web page is only right for a web page. */
    fun isTheFile(name: String, zip: Boolean, type: String, head: ByteArray, size: Int): Boolean {
        val lower = name.lowercase()
        if (type.startsWith("text/html", ignoreCase = true) && !lower.endsWith(".html") && !lower.endsWith(".htm")) return false
        return !zip || size >= 4 && head[0] == 'P'.code.toByte() && head[1] == 'K'.code.toByte()
    }

    private inline fun <T> write(block: () -> T): T = try {
        block()
    } catch (e: IOException) {
        throw if (e is WriteFailedException) e else WriteFailedException(e)
    }
}

/**
 * Where a download goes first when the picked file already holds something: that one is only touched when everything is
 * here. The file has no name any more once it's open, so nothing of it stays, also when Android ends the app.
 */
internal class Waiting(dir: File) : AutoCloseable {
    private val file = File.createTempFile("download", null, dir.apply { mkdirs() }).let { f -> RandomAccessFile(f, "rw").also { f.delete() } }

    val sink: OutputStream = object : OutputStream() {
        override fun write(b: Int) = file.write(b)
        override fun write(b: ByteArray, off: Int, len: Int) = file.write(b, off, len)
    }

    fun copyTo(out: OutputStream) {
        file.seek(0)
        val buffer = ByteArray(64 * 1024)
        while (true) {
            val n = file.read(buffer)
            if (n < 0) return
            out.write(buffer, 0, n)
        }
    }

    override fun close() = file.close()
}
