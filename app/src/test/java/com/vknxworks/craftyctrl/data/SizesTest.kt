package com.vknxworks.craftyctrl.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SizesTest {
    @Test fun `sizes with a unit and raw byte counts are read`() {
        assertEquals(1024.0 * 1024 * 1024 * 93.4, parseSize("93.4GB")!!, 1.0)
        assertEquals(512.0 * 1024 * 1024, parseSize("512 MB")!!, 0.1)
        assertEquals(1536.0, parseSize("1,5 KiB")!!, 0.1)
        assertEquals(2048.0, parseSize("2048")!!, 0.1)
    }

    @Test fun `what isn't a size stays unread`() {
        assertNull(parseSize("world"))
        assertNull(parseSize(""))
        assertNull(parseSize("12 apples"))
    }

    @Test fun `byte counts are shown with a dot whatever the language and other texts are left alone`() {
        assertEquals("1.5 KB", prettySize("1536"))
        assertEquals("12.3 GB", prettySize((12.3 * 1024 * 1024 * 1024).toLong().toString()))
        assertEquals("900 B", prettySize("900"))
        assertEquals("n/a", prettySize("n/a"))
    }
}
