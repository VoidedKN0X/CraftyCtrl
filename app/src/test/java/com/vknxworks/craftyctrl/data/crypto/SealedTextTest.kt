package com.vknxworks.craftyctrl.data.crypto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SealedTextTest {
    private val key = ByteArray(32) { it.toByte() }

    @Test
    fun withoutAKeyNothingIsHandedOutToSave() {
        assertNull(SealedText.seal(null, "alice is online"))
        assertNull(SealedText.seal(ByteArray(5), "alice is online"))
    }

    @Test
    fun sealedTextOpensAgainAndHidesWhatItSays() {
        val sealed = SealedText.seal(key, "alice is online")!!
        assertTrue(SealedText.isSealed(sealed))
        assertFalse("alice" in sealed)
        assertEquals("alice is online", SealedText.open(key, sealed))
        assertNull(SealedText.open(null, sealed))
        assertNull(SealedText.open(ByteArray(32), sealed))
        assertEquals("from an earlier version", SealedText.open(null, "from an earlier version"))
    }
}
