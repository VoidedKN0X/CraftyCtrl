package com.vknxworks.craftyctrl.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SchedulesTest {
    private fun obj(s: String) = Json.parseToJsonElement(s) as JsonObject

    // Not ScheduledTask.from: the words of a schedule need the app's texts.
    private fun task(json: String): ScheduledTask = obj(json).let { o ->
        fun text(key: String) = o.str(key)?.takeIf { it.isNotEmpty() }
        ScheduledTask(
            id = "7", name = "Night", action = o.str("action").orEmpty(), actionId = text("action_id"), actionLabel = "",
            command = text("command"), schedule = "", enabled = true, interval = o.int("interval"), intervalType = text("interval_type"),
            startTime = text("start_time"), cronString = text("cron_string"), parent = o.int("parent"),
        )
    }

    private val all = listOf(
        """{"action":"backup","command":"backup_server","action_id":"b1","interval":3,"interval_type":"days","start_time":"04:00","cron_string":""}""",
        """{"action":"backup","command":"backup_server","interval":1,"interval_type":"days","start_time":"4:05","cron_string":""}""",
        """{"action":"restart","command":"restart_server","interval":90,"interval_type":"minutes","start_time":"02:30","cron_string":""}""",
        """{"action":"command","command":"/say hi ","interval":6,"interval_type":"hours","start_time":"00:00","cron_string":""}""",
        """{"action":"stop","command":"stop_server","interval":1,"interval_type":"","start_time":"00:00","cron_string":"0 3 * * mon-fri"}""",
    ).map(::task)

    @Test fun savedUntouchedItStaysWhatItWas() {
        for (e in all) {
            val s = TaskState.of(e)
            assertEquals(e.whole(), s.fields(s, e, "-"))
        }
        // Every third day is not "every day".
        assertEquals(Timing.INTERVAL, TaskState.of(all[0]).timing)
        assertEquals(Timing.DAILY, TaskState.of(all[1]).timing)
    }

    @Test fun everythingCraftySchedulesFromIsSent() {
        val keys = listOf("action", "command", "cron_string", "delay", "enabled", "interval", "interval_type", "name", "one_time", "parent", "start_time")
        for (e in all + null) {
            val opened = TaskState.of(e)
            for (timing in Timing.entries) for (unit in listOf("minutes", "hours", "days")) {
                val m = opened.copy(timing = timing, unit = unit, name = "Other").fields(opened, e, "-")
                assertTrue("$e $timing $unit", m.keys.containsAll(keys))
                assertTrue(Regex("""\d?\d:\d\d""").matches(m.str("start_time")!!) && m.int("interval")!! > 0)
                assertEquals(timing != Timing.CRON, m.str("cron_string") == "")
            }
        }
    }

    @Test fun aServerActionIsSentAsWhatCraftyRuns() {
        val opened = TaskState.of(null)
        val runs = mapOf(
            TaskAction.BACKUP to "backup_server", TaskAction.RESTART to "restart_server",
            TaskAction.START to "start_server", TaskAction.STOP to "stop_server",
        )
        for ((a, c) in runs) assertEquals(c, opened.copy(action = a).fields(opened, null, "-").str("command"))
        val say = opened.copy(action = TaskAction.COMMAND, command = " /say hi")
        assertEquals("say hi", say.fields(opened, null, "-").str("command"))
        assertEquals("-", say.fields(opened, null, "-").str("name"))
        // From a command to an action and back to another command.
        val was = TaskState.of(all[3])
        assertEquals("stop_server", was.copy(action = TaskAction.STOP).fields(was, all[3], "-").str("command"))
        assertEquals("say ho", was.copy(command = "/say ho").fields(was, all[3], "-").str("command"))
    }

    @Test fun whichSchedulesNeverRun() {
        assertEquals("backup_server", task("""{"action":"backup","command":""}""").lacks)
        assertEquals("restart_server", task("""{"action":"restart","command":null}""").lacks)
        assertEquals("stop_server", task("""{"action":"stop","command":"stop"}""").lacks)
        for (e in all) assertNull(e.lacks)
        assertNull(task("""{"action":"else","command":""}""").lacks)
        val old = task("""{"action":"backup","command":"","interval":1,"interval_type":"days","start_time":"03:00"}""")
        val s = TaskState.of(old)
        assertEquals("backup_server", s.fields(s, old, "-").str("command"))
    }

    @Test fun aReactionKeepsItsParentAndOnlyThat() {
        assertEquals(JsonPrimitive(7), task("""{"action":"start","command":"start_server","interval":1,"interval_type":"reaction","parent":7}""").whole()["parent"])
        assertEquals(JsonNull, task("""{"action":"start","interval":1,"interval_type":"hours","parent":7}""").whole()["parent"])
    }

    @Test fun readBackAsSentOrNot() {
        val e = all[0]
        assertTrue(e.isAs(e.whole()))
        assertFalse(e.copy(interval = 1).isAs(e.whole()))
        assertFalse(e.copy(enabled = false).isAs(e.whole()))
        assertFalse(e.copy(command = null).isAs(e.whole()))
        assertFalse(e.copy(actionId = null).isAs(e.whole()))
        // Not asked for, so not a difference.
        assertTrue(e.isAs(all[1].copy(interval = 3, startTime = "04:00").whole()))
        assertNotEquals(e.whole(), all[1].whole())
    }

    @Test fun longRepeatsThatOlderVersionsFailOn() {
        assertTrue(tooLongForOlder(obj("""{"interval":90,"interval_type":"minutes"}""")))
        assertTrue(tooLongForOlder(obj("""{"interval":48,"interval_type":"hours"}""")))
        assertFalse(tooLongForOlder(obj("""{"interval":59,"interval_type":"minutes"}""")))
        assertFalse(tooLongForOlder(obj("""{"interval":30,"interval_type":"days"}""")))
    }

    @Test fun cronAsCraftyPlansIt() {
        for (good in listOf("0 3 * * *", "*/15 * * * *", "0 0,12 1-15 * 0-4", " 5  4 * * 6 ", "*/15 0-6/2 1,15 * 0-4", "5/10 23 31 12 6")) {
            assertEquals(good, null, cronFault(good))
        }
        for (bad in listOf("", "0 3 * *", "60 * * * *", "0 24 * * *", "0 0 0 * *", "0 0 * 13 *", "5-1 * * * *", "*/60 * * * *", "0 3 * */0 *", "+1 3 * * *", "0 3 , * *", "a * * * *", "1- * * * *", "0 3 * * * *")) {
            assertEquals(bad, CronFault.FIELDS, cronFault(bad))
        }
        for (day in listOf("7", "5-7", "mon", "*/7")) assertEquals(day, CronFault.WEEKDAY, cronFault("0 3 * * $day"))
    }

    @Test fun aDeletedBackupProfile() {
        fun profile(id: String?) = BackupConfig(id, "x", isDefault = true, details = emptyList())
        val t = all[0]
        assertTrue(t.lostProfile(listOf(profile("b2"))))
        assertFalse(t.lostProfile(listOf(profile("b1"))))
        assertFalse("not loaded", t.lostProfile(null))
        assertFalse("older versions have no ids", t.lostProfile(listOf(profile(null))))
        assertFalse("the default one", t.copy(actionId = null).lostProfile(listOf(profile("b2"))))
    }
}
