package com.vknxworks.craftyctrl.push

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PushParseTest {
    private val id = "0a1b2c3d-0000-4000-8000-000000000000"

    @Test fun `the plain marker gives event server and name`() {
        assertEquals(PushEvent("stop_server", id, "Survival"), Push.parse("CRAFTYCTRL|stop_server|$id|Survival"))
    }

    @Test fun `the marker is found inside the json a webhook provider wraps it in`() {
        val body = """{"username":"CraftyCtrl","embeds":[{"title":"Crafty","description":"CRAFTYCTRL|Crash_Detected|$id|Creative world"}]}"""
        assertEquals(PushEvent("crash_detected", id, "Creative world"), Push.parse(body))
    }

    @Test fun `a missing server id or name is null not empty`() {
        assertEquals(PushEvent("kill", null, null), Push.parse("CRAFTYCTRL|kill||"))
    }

    @Test fun `anything else is not an event`() {
        assertNull(Push.parse("hello"))
        assertNull(Push.parse("""{"message":"server stopped"}"""))
        // An event name with other characters, or a server id with a path in it, doesn't match the pattern.
        assertNull(Push.parse("CRAFTYCTRL|stop server|$id|x"))
        assertNull(Push.parse("CRAFTYCTRL|stop_server|../../etc|x"))
    }

    @Test fun `the name stops at the end of the line`() {
        assertEquals("Survival", Push.parse("CRAFTYCTRL|start_server|$id|Survival\nmore text")?.detail)
    }

    @Test fun `the webhook asks for every trigger with the marker as its body`() {
        val w = Push.webhookFields("https://push.example.org/abc")
        assertEquals("\"https://push.example.org/abc\"", w["url"].toString())
        assertEquals(Push.TRIGGERS.size, (w["trigger"] as kotlinx.serialization.json.JsonArray).size)
        assertEquals(true, w["body"].toString().contains("CRAFTYCTRL|"))
    }
}
