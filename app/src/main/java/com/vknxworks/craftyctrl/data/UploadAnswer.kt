package com.vknxworks.craftyctrl.data

import kotlinx.serialization.json.JsonObject

/**
 * Crafty really took this piece of an upload. It answers "partial" as long as pieces are missing and "completed" once it
 * has put the file together, the same in 4.4.1, 4.5.0, 4.10.0 and the source of December 2026. Anything else, such as
 * a sign-in page that something in between shows with a 200, didn't take it.
 */
internal fun isUploadAnswer(answer: JsonObject?, last: Boolean): Boolean = answer?.str("status") == if (last) "completed" else "partial"
