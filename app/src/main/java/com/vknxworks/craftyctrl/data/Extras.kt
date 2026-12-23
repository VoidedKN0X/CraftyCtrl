package com.vknxworks.craftyctrl.data

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import com.vknxworks.craftyctrl.R
import com.vknxworks.craftyctrl.str

// Parsers for the endpoints that the official API docs don't describe in detail.
// Every one of them reads several plausible shapes and ignores what it doesn't recognise.

/** Parses Crafty's timestamps ("2026-10-13 12:00:00", ISO, or epoch seconds) to epoch millis. */
internal fun parseTimestamp(raw: String?): Long? {
    val s = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    s.toDoubleOrNull()?.let { n -> return if (n > 1e11) n.toLong() else (n * 1000).toLong() }
    runCatching { return OffsetDateTime.parse(s).toInstant().toEpochMilli() }
    runCatching { return Instant.parse(s).toEpochMilli() }
    val local = s.replace('T', ' ').substringBefore('.').substringBefore('+')
    for (pattern in listOf("yyyy-MM-dd HH:mm:ss", "MM/dd/yyyy, HH:mm:ss", "yyyy/MM/dd HH:mm:ss")) {
        runCatching {
            return LocalDateTime.parse(local, DateTimeFormatter.ofPattern(pattern))
                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }
    }
    return null
}

// ---------------------------------------------------------------- stats history

data class HistoryPoint(
    val time: Long,
    val cpu: Double?,
    val memPercent: Double?,
    val players: Int?,
)

internal fun parseHistory(root: JsonElement): List<HistoryPoint> {
    val data = (root as? JsonObject)?.get("data") ?: root
    val rows: List<JsonObject> = when (data) {
        is JsonArray -> data.filterIsInstance<JsonObject>()
        is JsonObject -> {
            // Either a single list under some key, or a map keyed by id/time.
            val list = data.values.filterIsInstance<JsonArray>().firstOrNull()
            list?.filterIsInstance<JsonObject>() ?: data.values.filterIsInstance<JsonObject>()
        }
        else -> emptyList()
    }
    return rows.mapNotNull { o ->
        val t = parseTimestamp(o.str("created") ?: o.str("time") ?: o.str("timestamp") ?: o.str("date"))
            ?: return@mapNotNull null
        HistoryPoint(
            time = t,
            cpu = o.num("cpu") ?: o.num("cpu_usage"),
            memPercent = o.num("mem_percent") ?: o.num("mem_usage_percent"),
            players = o.int("online") ?: o.int("players_online"),
        )
    }.sortedBy { it.time }
}

/** Keeps at most [max] points, evenly spaced, so long histories still draw quickly. */
internal fun List<HistoryPoint>.downsample(max: Int): List<HistoryPoint> {
    if (size <= max) return this
    val step = size.toDouble() / max
    return List(max) { i -> this[(i * step).toInt()] }
}

// ---------------------------------------------------------------- host stats

data class DiskUsage(
    val mount: String,
    val percent: Double?,
    val used: String?,
    val total: String?,
    val free: String? = null,
    val usedBytes: Double? = null,
    val totalBytes: Double? = null,
    val freeBytes: Double? = null,
)

/** All disks added up. */
data class StorageTotal(val used: Double, val total: Double, val free: Double, val disks: Int) {
    val percent: Double get() = if (total > 0) used / total * 100 else 0.0
}

data class HostStats(
    val cpuPercent: Double?,
    val cpuCores: Int?,
    val cpuFreq: String?,
    val memPercent: Double?,
    val memUsed: String?,
    val memTotal: String?,
    val disks: List<DiskUsage>,
    val bootTime: String?,
) {
    val isEmpty: Boolean get() = cpuPercent == null && memPercent == null && disks.isEmpty()

    /** Total space, used and free across every disk, or null if the sizes aren't known. */
    val storageTotal: StorageTotal?
        get() {
            val known = disks.filter { it.totalBytes != null && it.usedBytes != null }
            if (known.isEmpty()) return null
            val total = known.sumOf { it.totalBytes!! }
            val used = known.sumOf { it.usedBytes!! }
            val free = known.sumOf { it.freeBytes ?: (it.totalBytes!! - it.usedBytes!!).coerceAtLeast(0.0) }
            return StorageTotal(used, total, free, known.size)
        }

    companion object {
        fun fromJson(root: JsonElement): HostStats {
            val r = root as? JsonObject ?: JsonObject(emptyMap())
            val o = JsonObject(r + (r.obj("data") ?: emptyMap()))
            return HostStats(
                cpuPercent = o.num("cpu_usage") ?: o.num("cpu_percent") ?: o.num("cpu"),
                cpuCores = o.int("cpu_cores") ?: o.int("cpu_count"),
                cpuFreq = o.str("cpu_cur_freq")?.let(::prettyFreq),
                memPercent = o.num("mem_percent"),
                memUsed = o.str("mem_usage")?.let(::prettySize),
                memTotal = o.str("mem_total")?.let(::prettySize),
                disks = parseDisks(o["disk_json"] ?: o["disk_data"] ?: o["disks"]),
                bootTime = o.str("boot_time"),
            )
        }

        /**
         * [prev] with the numbers from the dashboard WebSocket's "update_host_stats" filled in. The message
         * has the processor, memory and disks, but no memory total or boot time.
         */
        fun merged(prev: HostStats?, live: JsonObject): HostStats {
            val fresh = fromJson(JsonObject(live + mapOf("disk_json" to (live["disk_usage"] ?: JsonPrimitive("")))))
            if (prev == null) return fresh
            return fresh.copy(
                cpuPercent = fresh.cpuPercent ?: prev.cpuPercent,
                cpuCores = fresh.cpuCores ?: prev.cpuCores,
                cpuFreq = fresh.cpuFreq ?: prev.cpuFreq,
                memPercent = fresh.memPercent ?: prev.memPercent,
                memUsed = fresh.memUsed ?: prev.memUsed,
                memTotal = prev.memTotal,
                disks = fresh.disks.ifEmpty { prev.disks },
                bootTime = prev.bootTime,
            )
        }

        /** Prometheus/OpenMetrics text from /metrics/host, e.g. "CPU_Usage 1.54". */
        fun fromMetrics(text: String): HostStats {
            val values = text.lineSequence()
                .filter { it.isNotBlank() && !it.startsWith("#") }
                .mapNotNull { line ->
                    val parts = line.trim().split(Regex("\\s+"))
                    val v = parts.getOrNull(1)?.toDoubleOrNull() ?: return@mapNotNull null
                    parts[0].substringBefore('{') to v
                }.toMap()
            return HostStats(
                cpuPercent = values["CPU_Usage"],
                cpuCores = null, cpuFreq = null,
                memPercent = values["Mem_Usage"],
                memUsed = null, memTotal = null,
                disks = emptyList(), bootTime = null,
            )
        }

        private fun parseDisks(e: JsonElement?): List<DiskUsage> {
            val list: List<JsonObject> = when (e) {
                is JsonArray -> e.filterIsInstance<JsonObject>()
                is JsonObject -> e.values.filterIsInstance<JsonObject>()
                // Some versions send the disk list as a JSON string.
                // Crafty stores it as Python text ({'mount': '/', 'used': '1.2GB', ...}) rather than
                // JSON, and its own web panel swaps the quotes before reading it, so do the same.
                is JsonPrimitive -> e.contentOrNull?.let { s ->
                    (parseJsonOrNull(s) ?: parseJsonOrNull(pythonToJson(s)))
                        ?.takeIf { it !is JsonPrimitive || it.isString }
                        ?.let { parsed -> return parseDisks(parsed) }
                    emptyList()
                } ?: emptyList()
                else -> emptyList()
            }
            // Crafty sends {device, total, used, free, percent_used, fs, mount}; sizes are either raw
            // bytes or already formatted ("93.4GB"). Older builds called the percentage "percent".
            val disks = list.map { d ->
                val total = d.str("total")
                val used = d.str("used")
                val t = total?.let(::parseSize)
                val u = used?.let(::parseSize)
                val percent = d.num("percent_used") ?: d.num("percent")
                    ?: if (t != null && u != null && t > 0) u / t * 100 else null
                Triple(
                    d.str("device") ?: "",
                    DiskUsage(
                        mount = d.str("mount") ?: d.str("device") ?: str(R.string.disk),
                        percent = percent,
                        used = used?.let(::prettySize),
                        total = total?.let(::prettySize),
                        free = d.str("free")?.let(::prettySize),
                        usedBytes = u,
                        totalBytes = t,
                        freeBytes = d.str("free")?.let(::parseSize),
                    ),
                    "$total|$used",
                )
            }.filterNot { (_, u, _) ->
                // Snap images, boot partitions and Docker's bind-mounted /etc files aren't storage.
                listOf("/snap", "/boot", "/etc/", "/proc", "/sys", "/dev").any { u.mount.startsWith(it) }
            }
            // The same disk mounted in several places (common in Docker) shows once, under its
            // shortest path.
            return disks.groupBy { (dev, _, size) -> "$dev|$size" }.values
                .map { same -> same.minBy { it.second.mount.length }.second }
                .sortedBy { it.mount }
        }
    }
}

private fun parseJsonOrNull(s: String): JsonElement? =
    runCatching { kotlinx.serialization.json.Json.parseToJsonElement(s) }.getOrNull()

/** Turns a Python literal (single quotes, True/False/None) into JSON. */
internal fun pythonToJson(s: String): String = s
    .replace('\'', '"')
    .replace(Regex("""\bTrue\b"""), "true")
    .replace(Regex("""\bFalse\b"""), "false")
    .replace(Regex("""\bNone\b"""), "null")

/** Reads "93.4GB", "512 MB" or a raw byte count into bytes; null if it isn't a size. */
internal fun parseSize(raw: String): Double? {
    val m = Regex("""^\s*([0-9]+(?:[.,][0-9]+)?)\s*([KMGTP]?i?B?)\s*$""", RegexOption.IGNORE_CASE)
        .find(raw) ?: return null
    val n = m.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return null
    val exp = when (m.groupValues[2].firstOrNull()?.uppercaseChar()) {
        'K' -> 1; 'M' -> 2; 'G' -> 3; 'T' -> 4; 'P' -> 5; else -> 0
    }
    return n * Math.pow(1024.0, exp.toDouble())
}

/** Turns raw byte counts into "12.3 GB"; leaves already-formatted strings alone. */
internal fun prettySize(raw: String): String {
    val n = parseSize(raw) ?: return raw
    if (n < 1024) return "${n.toLong()} B"
    val units = listOf("KB", "MB", "GB", "TB", "PB")
    var v = n / 1024
    var i = 0
    while (v >= 1024 && i < units.lastIndex) { v /= 1024; i++ }
    // Always a dot, so our numbers match the ones Crafty formats itself.
    return String.format(java.util.Locale.ROOT, "%.1f %s", v, units[i])
}

private fun prettyFreq(raw: String): String {
    val n = raw.trim().toDoubleOrNull() ?: return raw
    // A dot like the sizes above, whatever the phone's language: "3.40 GHz" next to "7.6 GB", not "3,40 GHz".
    return if (n >= 1000) String.format(java.util.Locale.ROOT, "%.2f GHz", n / 1000) else String.format(java.util.Locale.ROOT, "%.0f MHz", n)
}

// ---------------------------------------------------------------- files

data class FileEntry(
    val name: String,
    val path: String,
    val isDir: Boolean,
    /** Crafty's "can_open": false for binary files it won't show as text. Null when not reported. */
    val canOpen: Boolean? = null,
)

/** Result of asking Crafty for a path: a folder listing or a file's text. */
sealed interface FileResult {
    data class Folder(val entries: List<FileEntry>) : FileResult
    data class Text(val contents: String) : FileResult
}

internal fun parseFileResult(root: JsonElement, requestedPath: String): FileResult =
    when (val r = parseFileResultRaw(root, requestedPath)) {
        // Drop entries whose name or path could point outside the folder (a separator, "." / "..",
        // control characters), so a bad reply can't make a tap open, edit or delete another path.
        is FileResult.Folder -> FileResult.Folder(r.entries.filter { isSafeEntryName(it.name) && !hasDotSegment(it.path) })
        is FileResult.Text -> r
    }

/** A single file or folder name: no path separators, not "." or "..", no control characters. */
internal fun isSafeEntryName(name: String): Boolean =
    name.isNotEmpty() && name != "." && name != ".." &&
        name.none { it == '/' || it == '\\' || it.code < 32 || it.code == 127 }

/** Whether [path] has a "." or ".." segment (with either separator). */
internal fun hasDotSegment(path: String): Boolean =
    path.split('/', '\\').any { it == "." || it == ".." }

private fun parseFileResultRaw(root: JsonElement, requestedPath: String): FileResult {
    val data = (root as? JsonObject)?.get("data")
    return when (data) {
        is JsonPrimitive -> FileResult.Text(data.contentOrNull.orEmpty())
        is JsonArray -> FileResult.Folder(data.mapNotNull { el ->
            when (el) {
                is JsonObject -> entryFrom(el, el.str("name"), requestedPath)
                is JsonPrimitive -> el.contentOrNull?.let { n ->
                    FileEntry(n.trimEnd('/'), join(requestedPath, n.trimEnd('/')), n.endsWith("/"))
                }
                else -> null
            }
        }.sorted())
        is JsonObject -> {
            // A single object with text content, or a map of name -> entry.
            data.str("contents")?.let { return FileResult.Text(it) }
            data.str("content")?.let { return FileResult.Text(it) }
            FileResult.Folder(data.entries.mapNotNull { (key, value) ->
                val o = value as? JsonObject ?: return@mapNotNull null
                if (key == "root_path" || o.bool("top") == true) return@mapNotNull null
                entryFrom(o, key, requestedPath)
            }.sorted())
        }
        else -> FileResult.Folder(emptyList())
    }
}

private fun entryFrom(o: JsonObject, key: String?, parent: String): FileEntry? {
    // Crafty lists entries by name only ("path": "server.properties"), relative to the folder
    // that was asked for, so build the absolute path from that folder.
    val raw = o.str("path")?.takeIf { it.isNotBlank() }
    val name = key?.takeIf { it.isNotBlank() } ?: raw?.trimEnd('/')?.substringAfterLast('/') ?: return null
    // Always built from the folder that was asked for and the entry's own name: an absolute path in the reply is
    // never trusted, so a bad reply can't make rename, delete or the add-on manager act on a path elsewhere.
    val path = join(parent, name)
    val isDir = o.bool("dir") ?: o.bool("is_dir") ?: o.bool("directory")
        ?: (o.str("type")?.lowercase()?.let { it == "dir" || it == "directory" || it == "folder" }) ?: false
    return FileEntry(name, path, isDir, o.bool("can_open"))
}

private fun List<FileEntry>.sorted(): List<FileEntry> =
    sortedWith(compareByDescending<FileEntry> { it.isDir }.thenBy { it.name.lowercase() })

internal fun join(parent: String, name: String): String =
    if (parent.isEmpty()) name else parent.trimEnd('/') + "/" + name

internal fun JsonElement.dataString(): String? = ((this as? JsonObject)?.get("data") as? JsonPrimitive)?.contentOrNull
