package com.vknxworks.craftyctrl.data

import androidx.annotation.StringRes
import com.vknxworks.craftyctrl.R
import com.vknxworks.craftyctrl.str
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** What became of a schedule that was sent, read back from Crafty. */
sealed interface ScheduleSaved {
    data class Yes(val task: ScheduledTask) : ScheduleSaved
    /** Crafty has something else now. */
    data object Differs : ScheduleSaved
    /** Crafty threw it away with this change, or never kept it. */
    data object Gone : ScheduleSaved
    /** It was gone before; nothing was sent. */
    data object NotThere : ScheduleSaved
    /** Stored, but this Crafty can't repeat so seldom: it won't run. With the schedule, when it is a new one. */
    data class TooLong(val made: ScheduledTask?) : ScheduleSaved
    /** Sent without an error, but it couldn't be read back. */
    data object Unchecked : ScheduleSaved
}

/**
 * What Crafty runs for it: a schedule's "command" alone decides, its "action" is never looked at.
 * Null for a console command, which is its own.
 */
internal val TaskAction.runs: String?
    get() = if (this == TaskAction.COMMAND) null else "${api}_server"

/** More days than this no version of Crafty can plan. */
internal const val MAX_DAYS = 30

/** Up to 4.10.2 Crafty fails on these after it stored them; newer ones take them. */
internal fun tooLongForOlder(fields: JsonObject): Boolean = when (fields.str("interval_type")) {
    "minutes" -> (fields.int("interval") ?: 0) > 59
    "hours" -> (fields.int("interval") ?: 0) > 23
    else -> false
}

/**
 * Every value as Crafty has it, for a change. Crafty schedules from what it gets and not from what it has:
 * an edit without "start_time" makes it delete the schedule (4.10.3 and newer), one without "interval_type"
 * takes a reaction's parent.
 */
internal fun ScheduledTask.whole(): JsonObject = buildJsonObject {
    put("name", name)
    put("enabled", enabled)
    put("action", action)
    put("command", command)
    put("one_time", oneTime)
    put("delay", delay)
    put("interval", interval ?: 1)
    put("interval_type", intervalType.orEmpty())
    put("start_time", startTime ?: "00:00")
    put("cron_string", cronString.orEmpty())
    put("parent", parent?.takeIf { intervalType == "reaction" }?.let { JsonPrimitive(it) } ?: JsonNull)
    // Crafty before 4.5 refuses the key; without one it takes the server's default backup.
    actionId?.let { put("action_id", it) }
}

/** Whether this is what was [sent]. */
internal fun ScheduledTask.isAs(sent: JsonObject): Boolean = whole().let { here -> sent.all { (k, v) -> here[k] == v } }

enum class Timing(@StringRes private val labelRes: Int) {
    INTERVAL(R.string.timing_repeat), DAILY(R.string.timing_daily), CRON(R.string.timing_cron);

    val label: String get() = str(labelRes)
}

private val spaces = Regex("""\s+""")

/** What the schedule editor shows. */
data class TaskState(
    val name: String,
    val action: TaskAction,
    val actionId: String?,
    val command: String,
    val enabled: Boolean,
    val oneTime: Boolean,
    val delay: String,
    val timing: Timing,
    val every: String,
    val unit: String,
    val at: String,
    val cron: String,
) {
    /** When it runs, as it opened. */
    fun sameTiming(o: TaskState): Boolean =
        timing == o.timing && every == o.every && unit == o.unit && at == o.at && cron == o.cron

    /**
     * Everything Crafty schedules from, also what the editor doesn't show ([whole]); what wasn't touched
     * since it [opened] goes back as it was. [label] is the name of one without a name.
     */
    fun fields(opened: TaskState, existing: ScheduledTask?, label: String): JsonObject {
        val m = (existing ?: NOTHING).whole().toMutableMap()
        fun set(key: String, value: String) { m[key] = JsonPrimitive(value) }
        set("name", name.trim().ifEmpty { label })
        m["enabled"] = JsonPrimitive(enabled)
        set("action", action.api)
        // The backup config to run; other actions don't take one.
        if (action == TaskAction.BACKUP) actionId?.let { set("action_id", it) }
        val runs = action.runs
        when {
            runs != null -> set("command", runs)
            existing != null && action == opened.action && command == opened.command -> Unit
            else -> set("command", command.trim().removePrefix("/"))
        }
        m["one_time"] = JsonPrimitive(oneTime)
        m["delay"] = JsonPrimitive(delay.toIntOrNull() ?: 0)
        when {
            existing != null && sameTiming(opened) -> Unit
            timing == Timing.CRON -> {
                set("interval_type", "")
                set("cron_string", cron.trim().replace(spaces, " "))
            }
            else -> {
                val daily = timing == Timing.DAILY
                // Crafty's own "start_time" has two digits for the hour.
                if (daily || unit == "days") set("start_time", at.trim().padStart(5, '0'))
                m["interval"] = JsonPrimitive(if (daily) 1 else every.toIntOrNull() ?: 1)
                set("interval_type", if (daily) "days" else unit)
                set("cron_string", "")
            }
        }
        return JsonObject(m)
    }

    companion object {
        private val NOTHING = ScheduledTask(
            id = "", name = "", action = "", actionId = null, actionLabel = "", command = null, schedule = "", enabled = true,
        )

        /** What the editor opens with. */
        fun of(ex: ScheduledTask?, preset: Pair<TaskAction, String?>? = null) = TaskState(
            name = ex?.name.orEmpty(),
            action = ex?.kind ?: preset?.first ?: TaskAction.BACKUP,
            actionId = if (ex != null) ex.actionId else preset?.second,
            // For the others it is only what Crafty runs.
            command = ex?.takeIf { it.kind == TaskAction.COMMAND }?.command.orEmpty(),
            enabled = ex?.enabled ?: true,
            oneTime = ex?.oneTime ?: false,
            delay = (ex?.delay ?: 0).toString(),
            timing = when {
                ex == null -> Timing.DAILY
                ex.cronString != null -> Timing.CRON
                ex.intervalType == "days" && ex.interval == 1 -> Timing.DAILY
                else -> Timing.INTERVAL
            },
            every = (ex?.interval ?: 1).toString(),
            unit = ex?.intervalType?.takeIf { it in listOf("minutes", "hours", "days") } ?: "hours",
            // Only the days use it; for the others Crafty keeps a "00:00" nobody chose.
            at = if (ex?.intervalType == "days") ex.startTime ?: "00:00" else "03:00",
            cron = ex?.cronString ?: "0 3 * * *",
        )
    }
}

/** What is wrong with five cron fields: Crafty throws a schedule away that it can't plan. */
internal enum class CronFault { FIELDS, WEEKDAY }

internal fun cronFault(cron: String): CronFault? {
    val fields = cron.trim().split(spaces)
    val ranges = listOf(0..59, 0..23, 1..31, 1..12)
    return when {
        fields.size != 5 || !ranges.indices.all { cronPart(fields[it], ranges[it]) } -> CronFault.FIELDS
        !cronPart(fields[4], 0..6) -> CronFault.WEEKDAY
        else -> null
    }
}

/** One cron field as Crafty's planner takes it: digits and * , - / within [all]. */
private fun cronPart(field: String, all: IntRange): Boolean = field.split(',').all { part ->
    fun num(s: String): Int? = s.takeIf { it.isNotEmpty() && it.all { c -> c in '0'..'9' } }?.toIntOrNull()
    val range = part.substringBefore('/')
    val step = if ('/' in part) part.substringAfter('/') else null
    val from = if (range == "*") all.first else num(range.substringBefore('-'))
    val to = when {
        range == "*" -> all.last
        '-' in range -> num(range.substringAfter('-'))
        else -> if (step != null) all.last else from
    }
    if (from == null || to == null || from !in all || to !in all || from > to) return@all false
    step == null || (num(step) ?: 0) in 1..(to - from)
}
