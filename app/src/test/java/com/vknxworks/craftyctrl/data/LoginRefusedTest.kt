package com.vknxworks.craftyctrl.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginRefusedTest {
    private fun error(code: Int, body: String): CraftyException {
        val answer = runCatching { Json.parseToJsonElement(body) as? JsonObject }.getOrNull()
        return CraftyException(code, CraftyException.nameOf(code, answer), "")
    }

    @Test fun craftysOwnNoCounts() {
        assertTrue(error(401, """{"status":"error","error":"NOT_AUTHENTICATED"}""").loginRefused)
        assertEquals("INCORRECT_CREDENTIALS", error(401, """{"status":"error","error":"INCORRECT_CREDENTIALS"}""").errorCode)
    }

    @Test fun anotherOnesAnswerDoesNot() {
        for ((code, body) in listOf(
            401 to "<html>Sign in</html>",
            401 to "",
            401 to "[]",
            401 to """{"error":"login_required"}""",
            401 to """{"status":"error"}""",
            401 to """{"status":"error","error":""}""",
            401 to """{"status":"error","error":null}""",
            403 to """{"status":"error","error":"NOT_AUTHORIZED"}""",
            500 to "",
            0 to "",
        )) assertFalse("$code $body", error(code, body).loginRefused)
        assertEquals("HTTP_401", error(401, """{"error":"login_required"}""").errorCode)
    }

    @Test fun anExpiredTokenIsToldAndAMissingRightIsNot() {
        assertTrue(error(403, """{"status":"error","error":"ACCESS_DENIED","info":"You were denied access"}""").accessDenied)
        for ((code, body) in listOf(403 to """{"status":"error","error":"NOT_AUTHORIZED"}""", 403 to "<html></html>", 401 to """{"error":"ACCESS_DENIED"}""")) {
            assertFalse("$code $body", error(code, body).accessDenied)
        }
        assertFalse(error(403, """{"status":"error","error":"ACCESS_DENIED"}""").loginRefused)
    }

    @Test fun otherErrorsKeepTheirName() {
        assertEquals("NOT_AUTHORIZED", error(403, """{"status":"error","error":"NOT_AUTHORIZED"}""").errorCode)
        assertEquals("OLD_FORM", error(400, """{"error":"OLD_FORM"}""").errorCode)
        assertEquals("HTTP_502", error(502, "<html></html>").errorCode)
    }
}
