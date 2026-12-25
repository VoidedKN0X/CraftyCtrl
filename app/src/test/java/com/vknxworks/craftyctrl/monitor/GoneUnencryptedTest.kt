package com.vknxworks.craftyctrl.monitor

import com.vknxworks.craftyctrl.data.crypto.SealedText
import com.vknxworks.craftyctrl.data.dataArray
import com.vknxworks.craftyctrl.data.str
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Test

class GoneUnencryptedTest {
    private val sealed = SealedText.seal(ByteArray(32) { it.toByte() }, "{\"players\":[\"alice\"]}")!!
    private val saved = mapOf(
        "one" to "{\"players\":[\"alice\"]}",
        "gone" to "{\"players\":[\"bob\"]}",
        "gone-encrypted" to sealed,
        "down_alerted:gone" to 1234L,
    )

    /** The servers in a reply, read the way the app reads the panel's list. */
    private fun listed(reply: String) = Json.parseToJsonElement(reply).dataArray().mapNotNull { (it as? JsonObject)?.str("server_id") }

    @Test
    fun onlyTheUnencryptedCheckOfAServerThatHasGoneIsRemoved() {
        assertEquals(listOf("gone"), goneUnencrypted(saved, listed("""{"status":"ok","data":[{"server_id":"one"}]}""")))
        assertEquals(emptyList<String>(), goneUnencrypted(saved, listOf("one", "gone")))
    }

    @Test
    fun anEmptyOrOddListRemovesNothing() {
        for (reply in listOf(
            """{"status":"ok","data":[]}""",
            """{"status":"ok","data":null}""",
            """{"status":"ok","data":{}}""",
            """{"status":"ok","data":"an error"}""",
            """{"status":"ok"}""",
            """{"status":"ok","data":[{"error":"no id"}]}""",
            """[]""",
        )) assertEquals(reply, emptyList<String>(), goneUnencrypted(saved, listed(reply)))
    }
}
