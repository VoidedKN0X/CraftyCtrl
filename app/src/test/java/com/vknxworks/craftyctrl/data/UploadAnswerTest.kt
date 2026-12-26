package com.vknxworks.craftyctrl.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UploadAnswerTest {
    private fun taken(text: String, last: Boolean) =
        isUploadAnswer(runCatching { Json.parseToJsonElement(text) as? JsonObject }.getOrNull(), last)

    // As in Crafty 4's app/classes/web/routes/api/crafty/upload/index.py.
    private val partial = """{"status": "partial", "data": {"message": "Chunk 0 received"}}"""
    private val completed = """{"status": "completed", "data": {"message": "File uploaded successfully"}}"""

    @Test fun `Crafty's own answers`() {
        assertTrue(taken(partial, last = false))
        assertTrue(taken(completed, last = true))
    }

    @Test fun `the file isn't there while Crafty still waits for pieces`() {
        assertFalse(taken(partial, last = true))
        assertFalse(taken(completed, last = false))
    }

    @Test fun `what isn't Crafty's answer didn't take the piece`() {
        for (last in listOf(false, true)) for (text in listOf(
            "<html><body>Sign in</body></html>", "", "null", "[]", "\"completed\"", "{}",
            """{"data": {"message": "File uploaded successfully"}}""", """{"status": null}""",
            """{"status": "ok", "data": {"file-id": "abc"}}""", """{"status": "error", "error": "INVALID_HASH"}""",
        )) assertFalse(text, taken(text, last))
    }
}
