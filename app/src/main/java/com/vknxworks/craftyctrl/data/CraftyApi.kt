package com.vknxworks.craftyctrl.data

import android.os.Handler
import android.os.Looper
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLException
import com.vknxworks.craftyctrl.R
import com.vknxworks.craftyctrl.str

class CraftyException(
    val httpCode: Int,
    val errorCode: String,
    message: String,
) : Exception(message) {
    /** Crafty itself refused the login. A 401 of a page in between (a proxy or VPN) isn't that: the login stays. */
    val loginRefused: Boolean get() = httpCode == 401 && errorCode != NOT_CRAFTYS

    /**
     * What Crafty 4 says to a token that expired or was taken back, and also when checking it went wrong for a moment. So it
     * is told, and the login stays. A right that is missing is "NOT_AUTHORIZED".
     */
    val accessDenied: Boolean get() = httpCode == 403 && errorCode == "ACCESS_DENIED"

    companion object {
        private const val NOT_CRAFTYS = "HTTP_401"

        /** What an answer with an error is called. A 401 counts only in Crafty's own form: "status":"error" and its name. */
        internal fun nameOf(code: Int, answer: JsonObject?): String {
            val own = answer?.takeIf { code != 401 || it.str("status") == "error" }?.str("error")
            return own?.takeIf { it.isNotEmpty() } ?: "HTTP_$code"
        }
    }
}

/**
 * Thin client for Crafty Controller 4's REST API (v2).
 * Uses Android's normal certificate checks for https panels. Plain http is only used for a panel the user
 * accepted after the "unencrypted connection" warning ([CleartextPolicy]).
 */
class CraftyApi(
    baseUrl: String,
    private val fixedToken: String?,
    private val onUnauthorized: () -> Unit = {},
    /** Where the app's screens get the token from, so it can be wiped while the app is locked. */
    private val tokenProvider: (() -> String?)? = null,
) {
    val baseUrl: String = normalizeUrl(baseUrl)

    /**
     * The token for the next request. With a [tokenProvider] and no token (the app is locked), nothing
     * is sent at all, and it doesn't count as being signed out.
     */
    private val token: String?
        get() {
            if (tokenProvider == null) return fixedToken
            return tokenProvider.invoke()
                ?: throw CraftyException(0, "LOCKED", str(R.string.craftyctrl_is_locked))
        }

    /** The token the next request would use, or null while the app is locked (for the console's WebSocket). */
    fun currentToken(): String? = if (tokenProvider == null) fixedToken else tokenProvider.invoke()

    /**
     * A server's webhooks (Crafty 4.4+), as (id, fields). Crafty sends them as a list or as a map keyed by id.
     */
    suspend fun webhooks(serverId: String): List<Pair<String?, JsonObject>> {
        val data = (call("GET", "/servers/$serverId/webhook") as? JsonObject)?.get("data")
        return when (data) {
            is kotlinx.serialization.json.JsonArray -> data.filterIsInstance<JsonObject>().map { (it.str("id") ?: it.str("webhook_id")) to it }
            is JsonObject -> data.entries.mapNotNull { (key, v) ->
                (v as? JsonObject)?.let { (it.str("id") ?: it.str("webhook_id") ?: key) to it }
            }
            else -> emptyList()
        }
    }

    suspend fun createWebhook(serverId: String, fields: JsonObject) {
        call("POST", "/servers/$serverId/webhook", jsonBody(fields))
    }

    /** Crafty's docs give this one as /server/ (singular); try the plural form the other calls use first. */
    suspend fun updateWebhook(serverId: String, webhookId: String, fields: JsonObject) {
        try {
            call("PATCH", "/servers/$serverId/webhook/$webhookId", jsonBody(fields))
        } catch (e: CraftyException) {
            if (e.httpCode !in listOf(404, 405)) throw e
            call("PATCH", "/server/$serverId/webhook/$webhookId", jsonBody(fields))
        }
    }

    suspend fun servers(): List<ServerSummary> =
        call("GET", "/servers").dataArray()
            .mapNotNull { (it as? JsonObject)?.let(ServerSummary::from) }

    /** Creates a server (see CreateServerScreen for the body). Returns the new server's id. */
    suspend fun createServer(body: JsonObject): String {
        val res = call("POST", "/servers", jsonBody(body)) as? JsonObject
        return res?.obj("data")?.let { it.str("new_server_id") ?: it.str("new_server_uuid") }
            ?: throw CraftyException(0, "NO_ID", str(R.string.crafty_created_the_server_but_didn))
    }

    /**
     * Removes a server from Crafty. With [deleteFiles], Crafty also deletes its folder
     * (world, configs, jar); otherwise the files stay on disk and only the server entry goes.
     */
    suspend fun deleteServer(serverId: String, deleteFiles: Boolean) {
        call("DELETE", "/servers/$serverId" + if (deleteFiles) "?files=true" else "")
    }

    suspend fun serverInfo(serverId: String): ServerSummary? =
        (call("GET", "/servers/$serverId") as? JsonObject)?.obj("data")?.let(ServerSummary::from)

    /**
     * Version when the stats ping doesn't report one: first Crafty's Prometheus metrics
     * (Minecraft_Version_info{version="Paper 1.21.10"}), then the jar's file name.
     */
    suspend fun versionFallback(serverId: String, executable: String?): String? {
        val (code, body) = getRaw("/metrics/servers/$serverId", apiPrefix = false)
        if (code == 200) {
            Regex("""Minecraft_Version_info\{[^}]*version="([^"]+)"""").find(body)
                ?.groupValues?.get(1)?.trim()
                ?.takeIf { it.isNotEmpty() && !it.equals("false", true) && !it.equals("none", true) }
                ?.let { return it }
        }
        // The startup line in the console log: Java "Starting minecraft server version 26.3",
        // Bedrock "Version: 1.21.x". Only present while it's still in Crafty's console buffer.
        runCatching { logs(serverId) }.getOrNull()?.let { lines ->
            val re = Regex("""(?i)\bversion:?\s+v?(\d+\.\d+(?:\.\d+)*)""")
            lines.asReversed().firstNotNullOfOrNull { re.find(it)?.groupValues?.get(1) }?.let { return it }
        }
        return versionFromJar(executable)
    }

    suspend fun history(serverId: String): List<HistoryPoint> =
        parseHistory(call("GET", "/servers/$serverId/history"))

    /** Host CPU/RAM/disk. Prefers /crafty/stats, falls back to the Prometheus endpoint. */
    suspend fun hostStats(): HostStats {
        val first = try {
            HostStats.fromJson(call("GET", "/crafty/stats"))
        } catch (e: CraftyException) {
            if (e.httpCode == 401) throw e
            null
        }
        if (first != null && !first.isEmpty) return first
        val (code, body) = getRaw("/metrics/host", apiPrefix = false)
        if (code == 200) {
            val m = HostStats.fromMetrics(body)
            if (!m.isEmpty) return m
        }
        throw CraftyException(code, "HOST_STATS", str(R.string.host_stats_need_an_account_with))
    }

    /**
     * Lists a folder or reads a file. Crafty uses one POST for both; some versions require a
     * "page" field and some reject unknown fields, so try with it first and retry without.
     */
    suspend fun browse(serverId: String, path: String): FileResult {
        val withPage = buildJsonObject { put("page", "files"); put("path", path) }
        val root = try {
            call("POST", "/servers/$serverId/files", jsonBody(withPage), reads = true)
        } catch (e: CraftyException) {
            if (e.httpCode != 400) throw e
            call("POST", "/servers/$serverId/files", jsonBody(buildJsonObject { put("path", path) }), reads = true)
        }
        return parseFileResult(root, path)
    }

    /**
     * Saves a text file. Crafty answers 409 (conflict) unless it's told to overwrite an
     * existing file, so the user's explicit Save always overwrites.
     */
    suspend fun saveFile(serverId: String, path: String, contents: String) {
        val body = buildJsonObject {
            put("path", path)
            put("contents", contents)
            put("overwrite", true)
        }
        call("PATCH", "/servers/$serverId/files", jsonBody(body))
    }

    /**
     * Renames or moves an item. Crafty joins [newName] onto the item's current folder, so a move
     * passes a path relative to that folder (e.g. "../plugins/config.yml").
     */
    suspend fun renameEntry(serverId: String, path: String, newName: String) {
        val body = buildJsonObject {
            put("path", path)
            put("new_name", newName)
        }
        call("PATCH", "/servers/$serverId/files/create", jsonBody(body))
    }

    /** Deletes a file or a folder with everything in it. */
    suspend fun deleteEntry(serverId: String, path: String) {
        val current = buildJsonObject {
            put("file_system_objects", kotlinx.serialization.json.buildJsonArray {
                add(buildJsonObject { put("filename", path) })
            })
        }
        try {
            call("DELETE", "/servers/$serverId/files", jsonBody(current))
        } catch (e: CraftyException) {
            // Older Crafty versions take a single filename instead of a list.
            if (e.httpCode != 400) throw e
            call("DELETE", "/servers/$serverId/files", jsonBody(buildJsonObject { put("filename", path) }))
        }
    }

    /**
     * Whether a Java server's eula.txt says eula=true. A missing file counts as not accepted;
     * null means the app couldn't tell (e.g. no file permission), so callers shouldn't block on it.
     */
    suspend fun eulaAccepted(serverId: String, serverPath: String): Boolean? = try {
        when (val r = browse(serverId, join(serverPath, "eula.txt"))) {
            // Mirror Crafty's own check: it only reads the first line and wants exactly "eula=true".
            // (Minecraft accepts comment lines above it, but then Crafty refuses to start the server.)
            is FileResult.Text -> r.contents.lineSequence().firstOrNull()?.trim()?.lowercase() == "eula=true"
            is FileResult.Folder -> null
        }
    } catch (e: CraftyException) {
        if (e.httpCode in listOf(401, 403)) null else false
    }

    /** Writes eula=true, which is what accepting the Minecraft EULA means for a Java server. */
    suspend fun acceptEula(serverId: String, serverPath: String) {
        runCatching { createEntry(serverId, serverPath, "eula.txt", false) } // may already exist
        // Exactly what Crafty's web panel writes when you accept the EULA there.
        saveFile(serverId, join(serverPath, "eula.txt"), "eula=true")
    }

    /** Creates an empty file or folder named [name] inside [parent]. */
    suspend fun createEntry(serverId: String, parent: String, name: String, directory: Boolean) {
        val body = buildJsonObject {
            put("parent", parent)
            put("name", name)
            put("directory", directory)
        }
        call("PUT", "/servers/$serverId/files/create", jsonBody(body))
    }

    /**
     * Uploads a file into [folder] using Crafty's chunked upload (the same one its web panel uses):
     * every chunk is posted with a client-chosen upload id, its index and its SHA-256.
     * [readInto] works like InputStream.read(buffer, offset, length): bytes read, or -1 at the end.
     */
    suspend fun upload(
        serverId: String,
        folder: String,
        fileName: String,
        size: Long,
        readInto: (ByteArray, Int, Int) -> Int,
        onProgress: (Float) -> Unit,
    ) = withContext(Dispatchers.IO) {
        // The name comes from whichever app provided the file; keep only its last part so a
        // name like "../plugins/x.jar" can't place the upload outside the chosen folder.
        val fileName = safeFileName(fileName)
        val chunkSize = UPLOAD_CHUNK
        val total = maxOf(1L, (size + chunkSize - 1) / chunkSize).toInt()
        val url = "$baseUrl/api/v2/servers/$serverId/files/upload/".toHttpUrlOrNull()
            ?: throw CraftyException(0, "BAD_URL", str(R.string.that_panel_address_isn_t_a))

        fun request(extra: Map<String, String>, body: ByteArray, last: Boolean): Pair<Int, String> {
            val b = Request.Builder().url(url).header("Accept", "application/json")
            token?.let { b.header("Authorization", "Bearer $it") }
            mapOf(
                "chunked" to "true",
                "type" to "server_upload",
                "fileName" to fileName,
                "fileSize" to size.toString(),
                "chunkSize" to chunkSize.toString(),
                "totalChunks" to total.toString(),
                "location" to folder,
            ).plus(extra).forEach { (k, v) -> b.header(k, v) }
            // The last piece puts the file together. Sent twice, Crafty would answer the second one as if pieces were missing.
            val once = if (last) Once(body.toRequestBody(OCTET)) else null
            b.post(once ?: body.toRequestBody(OCTET))
            var elsewhere: CraftyException? = null
            val answer = try {
                (if (last) lastPieceClient(baseUrl).forChanges() else client(baseUrl)).newCall(b.build()).execute().use { elsewhere = redirected(it, "POST"); it.code to it.body?.string().orEmpty() }
            } catch (e: IOException) {
                throw noAnswer(e, once, "upload")
            }
            elsewhere?.let { throw it }
            return answer
        }

        fun check(code: Int, text: String, last: Boolean) {
            val obj = runCatching { json.parseToJsonElement(text) as? JsonObject }.getOrNull()
            if (code !in 200..299 || obj?.str("status") == "error") {
                val err = obj?.str("error") ?: "HTTP_$code"
                // Crafty answers crashes with a Python traceback; its last line names the actual error.
                val detail = obj?.str("error_data")
                    ?: text.lineSequence().map { it.trim() }.lastOrNull { it.isNotEmpty() }?.take(160)
                throw CraftyException(code, err, describeError(code, err, detail))
            }
            if (!isUploadAnswer(obj, last)) throw CraftyException(code, "BAD_RESPONSE", str(R.string.got_a_response_that_isn_t))
        }

        // Opening request: newer Crafty hands back an id for the chunks that follow.
        // Crafty expects the client to pick the upload id and send it with every chunk.
        val fileId = java.util.UUID.randomUUID().toString()

        val buffer = ByteArray(chunkSize)
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        for (i in 0 until total) {
            // Fill a whole chunk; streams may return fewer bytes per read than asked.
            var filled = 0
            while (filled < chunkSize) {
                val n = readInto(buffer, filled, chunkSize - filled)
                if (n < 0) break
                filled += n
            }
            val chunk = buffer.copyOf(filled)
            val hash = digest.digest(chunk).joinToString("") { "%02x".format(it) }
            val extra = buildMap {
                put("chunkId", i.toString())
                put("chunkHash", hash)
                put("fileId", fileId)
            }
            val last = i == total - 1
            val (code, text) = request(extra, chunk, last)
            check(code, text, last)
            onProgress((i + 1f) / total)
        }
    }

    suspend fun stats(serverId: String): ServerStats =
        ServerStats.from(call("GET", "/servers/$serverId/stats"))

    suspend fun logs(serverId: String): List<String> =
        call("GET", "/servers/$serverId/logs").dataArray()
            .mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
            .map { it.replace(ansi, "") }

    /**
     * Console command, without the leading slash. Crafty expects a plain-text body and writes it to
     * the server's console followed by a newline, so line breaks are flattened: a player name or
     * message taken from the server can never smuggle in a second command.
     */
    suspend fun sendCommand(serverId: String, command: String) {
        val oneLine = command.replace(lineBreaks, " ").replace(controlChars, " ")
        call("POST", "/servers/$serverId/stdin", oneLine.toRequestBody(TEXT))
    }

    /** start_server, stop_server, restart_server, kill_server, backup_server, ... */
    suspend fun action(serverId: String, action: String, actionId: String? = null) {
        val suffix = actionId?.let { "/$it" }.orEmpty()
        call("POST", "/servers/$serverId/action/$action$suffix")
    }

    suspend fun backups(serverId: String): List<BackupConfig> =
        call("GET", "/servers/$serverId/backups").backupItems().map(BackupConfig::from)

    /**
     * Some Crafty versions have no working "list schedules" call (it errors or isn't routed),
     * but single-task lookups work. In that case, look task ids up one by one instead.
     */
    suspend fun tasks(serverId: String): List<ScheduledTask> = try {
        call("GET", "/servers/$serverId/tasks").dataItems().mapNotNull(ScheduledTask::from)
    } catch (e: CraftyException) {
        if (e.httpCode in listOf(401, 403) || e.httpCode == 0) throw e
        probeTasks(serverId) ?: throw CraftyException(
            e.httpCode, e.errorCode,
            str(R.string.this_crafty_version_can_t_list, e.message),
        )
    }

    /**
     * Looks task ids up one by one. Crafty answers a missing id with a 500 whose body names
     * "SchedulesDoesNotExist", which still proves single lookups work. Returns null only if
     * lookups fail for some other reason, so the caller can report the original error.
     */
    private suspend fun probeTasks(serverId: String): List<ScheduledTask>? = coroutineScope {
        val found = mutableListOf<ScheduledTask>()
        var lookupsWork = false
        var refused = false
        var start = 1
        var highestHit = 0
        while (start <= MAX_TASK_PROBE && start <= highestHit + TASK_PROBE_GAP) {
            val batch = (start until start + TASK_PROBE_BATCH).map { id ->
                async { id to getRaw("/servers/$serverId/tasks/$id") }
            }.awaitAll()
            for ((id, result) in batch) {
                val (code, body) = result
                if (code == 200) {
                    val data = objectIn(body)?.let { it.obj("data") ?: it } ?: continue
                    lookupsWork = true
                    // Task ids are shared across servers, so keep scanning past other servers' tasks.
                    highestHit = maxOf(highestHit, id)
                    val owner = data.str("server_id")
                    if (owner == null || owner == serverId) taskIn(data, id.toString())?.let(found::add)
                } else if ("DoesNotExist" in body) {
                    lookupsWork = true
                } else if (code == 0) {
                    // Without its answer a schedule would be missing from the list without a word.
                    throw CraftyException(0, "NETWORK", body)
                } else if (code == 401 || code == 403) {
                    // (NOT_AUTHORIZED: no right to see schedules, and since 4.11 also "there is none with this number".)
                    val answer = objectIn(body)
                    if (code == 401 || answer?.str("error") == "ACCESS_DENIED") throw refusal(code, answer)
                    refused = true
                }
            }
            start += TASK_PROBE_BATCH
        }
        if (!lookupsWork && refused) {
            if (!seesAll()) throw CraftyException(403, "NO_SCHEDULES", str(R.string.no_schedules_shown))
            lookupsWork = true
        }
        if (lookupsWork) found.sortedBy { it.id.toIntOrNull() ?: Int.MAX_VALUE } else null
    }

    /** One schedule's answer. Crafty sends it as a bare object here, not wrapped in "data". */
    private fun taskIn(data: JsonObject, id: String): ScheduledTask? {
        val withId = if (data.str("schedule_id") == null && data.str("id") == null) {
            JsonObject(data + ("schedule_id" to JsonPrimitive(id)))
        } else {
            data
        }
        return ScheduledTask.from(withId)
    }

    private fun objectIn(body: String): JsonObject? = runCatching { json.parseToJsonElement(body) }.getOrNull() as? JsonObject

    /** A superuser signed in with a password: nothing is kept from them. (An API key can have fewer rights than its user.) */
    private suspend fun seesAll(): Boolean {
        val payload = token?.split('.')?.getOrNull(1) ?: return false
        val claims = runCatching { String(Base64.decode(payload, Base64.URL_SAFE)) }.getOrNull()?.let(::objectIn) ?: return false
        if ("token_id" in claims) return false
        return try {
            (call("GET", "/users/@me") as? JsonObject)?.obj("data")?.bool("superuser") == true
        } catch (e: CraftyException) {
            false
        }
    }

    /** Status code and body of an authenticated GET; code 0 means a network failure. */
    private suspend fun getRaw(path: String, apiPrefix: Boolean = true): Pair<Int, String> = withContext(Dispatchers.IO) {
        val prefix = if (apiPrefix) "/api/v2" else ""
        val url = "$baseUrl$prefix$path".toHttpUrlOrNull() ?: return@withContext 0 to str(R.string.invalid_url)
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .apply { token?.let { header("Authorization", "Bearer $it") } }
            .build()
        try {
            client(baseUrl).newCall(request).execute().use { resp -> resp.code to resp.body?.string().orEmpty() }
        } catch (e: IOException) {
            0 to str(R.string.network_error_x, networkMessage(e))
        }
    }

    /** One schedule; null when Crafty doesn't have it. Only the list can tell: a 403 may also be a session that ended. */
    private suspend fun task(serverId: String, taskId: String): ScheduledTask? {
        val (code, body) = getRaw("/servers/$serverId/tasks/$taskId")
        if (code == 403 || code == 404 || "DoesNotExist" in body) return tasks(serverId).find { it.id == taskId }
        if (code == 0) throw CraftyException(0, "NETWORK", body)
        val answer = objectIn(body)
        return answer?.takeIf { code == 200 }?.let { taskIn(it.obj("data") ?: it, taskId) } ?: throw refusal(code, answer)
    }

    /** The newest schedule that is what was [sent]. */
    private suspend fun made(serverId: String, sent: JsonObject): ScheduledTask? = tasks(serverId).lastOrNull { it.isAs(sent) }

    /** Makes ([taskId] null) or changes a schedule and reads it back: Crafty answers "ok" too when it threw the schedule away. */
    suspend fun saveTask(serverId: String, taskId: String?, fields: JsonObject): ScheduleSaved {
        if (taskId != null && task(serverId, taskId) == null) return ScheduleSaved.NotThere
        return sendTask(serverId, taskId, fields)
    }

    private suspend fun sendTask(serverId: String, taskId: String?, fields: JsonObject): ScheduleSaved {
        val answer = try {
            if (taskId != null) {
                call("PATCH", "/servers/$serverId/tasks/$taskId", jsonBody(fields))
            } else {
                call("POST", "/servers/$serverId/tasks", jsonBody(fields))
            }
        } catch (e: CraftyException) {
            if (e.httpCode != 500 || !tooLongForOlder(fields)) throw e
            return ScheduleSaved.TooLong(if (taskId != null) null else try { made(serverId, fields) } catch (x: CraftyException) { null })
        }
        val there = try {
            val data = (answer as? JsonObject)?.obj("data")
            val id = taskId ?: data?.int("schedule_id")?.toString()
            when {
                id != null -> task(serverId, id)
                // It gives no number for one it threw away, nor for one that is off.
                data != null && "schedule_id" in data && fields.bool("enabled") == true && fields.str("interval_type") != "reaction" -> null
                else -> made(serverId, fields)
            }
        } catch (e: CraftyException) {
            return ScheduleSaved.Unchecked
        }
        return if (there == null) ScheduleSaved.Gone else if (there.isAs(fields)) ScheduleSaved.Yes(there) else ScheduleSaved.Differs
    }

    /** Changes [what] of a schedule and sends the rest as Crafty has it now. */
    suspend fun changeTask(serverId: String, task: ScheduledTask, what: (ScheduledTask) -> ScheduledTask): ScheduleSaved {
        val now = what(task(serverId, task.id) ?: return ScheduleSaved.NotThere)
        val saved = sendTask(serverId, task.id, now.whole())
        // Crafty 4.10.3 to 4.10.5 delete a reaction when it is turned on, whatever is sent; a new one they take.
        if (saved == ScheduleSaved.Gone && now.intervalType == "reaction") return sendTask(serverId, null, now.whole())
        return saved
    }

    suspend fun deleteTask(serverId: String, taskId: String) {
        call("DELETE", "/servers/$serverId/tasks/$taskId")
    }

    /**
     * Saves a backup profile. Crafty 4.4+ addresses each profile by id; older versions have a
     * single per-server config, so fall back to that endpoint if the first isn't routed.
     */
    suspend fun updateBackup(serverId: String, backupId: String?, fields: JsonObject) {
        if (backupId != null) {
            try {
                call("PATCH", "/servers/$serverId/backups/backup/$backupId", jsonBody(fields))
                return
            } catch (e: CraftyException) {
                if (e.httpCode !in listOf(404, 405)) throw e
            }
        }
        call("PATCH", "/servers/$serverId/backups/config", jsonBody(fields))
    }

    // ------------------------------------------------------------ server management

    /** Crafty's settings for the server (name, auto-start, start command, ...) and its live status flags. */
    suspend fun serverConfig(serverId: String): ServerConfig =
        ServerConfig.from(call("GET", "/servers/$serverId"))
            ?: throw CraftyException(0, "BAD_RESPONSE", str(R.string.crafty_didn_t_send_this_server))

    /** Changes Crafty's settings for the server; only the given fields change. */
    suspend fun updateServer(serverId: String, fields: JsonObject) {
        call("PATCH", "/servers/$serverId", jsonBody(fields))
    }

    /** Like [action], but returns Crafty's reply (clone_server answers with the new server's id). */
    suspend fun actionResult(serverId: String, action: String): JsonElement =
        call("POST", "/servers/$serverId/action/$action")

    /** Runs a scheduled task straight away. */
    suspend fun runTask(serverId: String, taskId: String) {
        call("POST", "/servers/$serverId/tasks/$taskId/run")
    }

    /** Extracts a .zip inside the server folder, next to the archive. */
    suspend fun unzip(serverId: String, path: String) {
        call("POST", "/servers/$serverId/files/zip", jsonBody(buildJsonObject { put("folder", path) }))
    }

    /** Contents of a text file in the server folder, or null if it doesn't exist. */
    suspend fun readText(serverId: String, path: String): String? = try {
        when (val r = browse(serverId, path)) {
            is FileResult.Text -> r.contents
            is FileResult.Folder -> null
        }
    } catch (e: CraftyException) {
        // A missing file comes back as one of several errors depending on the Crafty version.
        if (e.httpCode in listOf(0, 401, 403)) throw e else null
    }

    /** Writes a whole text file, creating it first if needed. */
    suspend fun writeText(serverId: String, folder: String, name: String, contents: String, exists: Boolean) {
        if (!exists) runCatching { createEntry(serverId, folder, name, false) }
        saveFile(serverId, join(folder, name), contents)
    }

    /**
     * Backup archives for a backup profile. Crafty has no documented call for this, so try the
     * likely ones and, last, the backup folder through the file browser. Null means none worked.
     */
    suspend fun backupFiles(serverId: String, backupId: String?, location: String?): List<String>? {
        val paths = buildList {
            if (backupId != null) {
                add("/servers/$serverId/backups/backup/$backupId/files")
                add("/servers/$serverId/backups/backup/$backupId")
            }
        }
        for (p in paths) {
            val (code, body) = getRaw(p)
            if (code != 200) continue
            val names = backupNamesIn(runCatching { json.parseToJsonElement(body) }.getOrNull())
            if (names.isNotEmpty()) return names.sortedDescending()
        }
        if (location != null && backupId != null) {
            for (folder in listOf(join(location, backupId), location)) {
                val r = runCatching { browse(serverId, folder) }.getOrNull() as? FileResult.Folder ?: continue
                val names = r.entries.filter { !it.isDir }.map { it.name }.filter { backupNamesIn(JsonPrimitive(it)).isNotEmpty() }
                if (names.isNotEmpty()) return names.sortedDescending()
            }
        }
        return null
    }

    /**
     * Restores a backup archive. [inPlace] extracts over the current files; otherwise Crafty
     * clears the server folder first. The endpoint moved between Crafty versions, so try both.
     */
    suspend fun restoreBackup(serverId: String, backupId: String?, fileName: String, inPlace: Boolean) {
        val body = buildJsonObject {
            put("filename", fileName)
            put("inPlace", inPlace)
        }
        // Crafty before 4.4 has one backup setup per server and no profile ids.
        val base = if (backupId != null) "/servers/$serverId/backups/backup/$backupId" else "/servers/$serverId/backups/backup"
        try {
            call("POST", "$base/restore", jsonBody(body))
        } catch (e: CraftyException) {
            if (e.httpCode !in listOf(404, 405)) throw e
            call("POST", base, jsonBody(body))
        }
    }

    // ------------------------------------------------------------ panel: audit log, users, roles

    /** Crafty's audit log, newest first. Only a superuser may read it. */
    suspend fun auditLog(): List<AuditEntry> =
        call("GET", "/crafty/logs/audit").dataArray().mapNotNull { (it as? JsonObject)?.let(AuditEntry::from) }

    /** Every user (with the "user config" permission), or only yourself without it. */
    suspend fun users(): List<PanelUser> =
        call("GET", "/users").dataArray().mapNotNull { (it as? JsonObject)?.let(PanelUser::from) }

    /** One user, with the roles they have. */
    suspend fun user(userId: String): PanelUser =
        (call("GET", "/users/$userId") as? JsonObject)?.obj("data")?.let(PanelUser::whole)
            ?: throw CraftyException(0, "BAD_RESPONSE", str(R.string.got_a_response_that_isn_t))

    suspend fun userPermissions(userId: String): UserPermissions =
        UserPermissions.from(call("GET", "/users/$userId/permissions"))
            ?: throw CraftyException(0, "BAD_RESPONSE", str(R.string.got_a_response_that_isn_t))

    /** Creates a user; returns the new user's id. */
    suspend fun createUser(fields: JsonObject): String? =
        (call("POST", "/users", jsonBody(fields)) as? JsonObject)?.obj("data")?.str("user_id")

    /** Changes a user; only the given fields change. */
    suspend fun updateUser(userId: String, fields: JsonObject) {
        call("PATCH", "/users/$userId", jsonBody(fields))
    }

    suspend fun deleteUser(userId: String) {
        call("DELETE", "/users/$userId")
    }

    suspend fun roles(): List<PanelRole> =
        call("GET", "/roles").dataArray().mapNotNull { (it as? JsonObject)?.let(PanelRole::from) }

    /** The servers a role gives access to, with what it may do on each. Only a superuser may read this. */
    suspend fun roleServers(roleId: String): List<RoleServer> =
        RoleServer.all(call("GET", "/roles/$roleId/servers"))
            ?: throw CraftyException(0, "BAD_RESPONSE", str(R.string.got_a_response_that_isn_t))

    suspend fun createRole(fields: JsonObject) {
        call("POST", "/roles", jsonBody(fields))
    }

    suspend fun updateRole(roleId: String, fields: JsonObject) {
        call("PATCH", "/roles/$roleId", jsonBody(fields))
    }

    suspend fun deleteRole(roleId: String) {
        call("DELETE", "/roles/$roleId")
    }

    // ------------------------------------------------------------ downloads

    /**
     * Downloads a file from the server's folder; for a folder Crafty makes a zip of it first and sends that.
     * [path] is the item's path as the file browser lists it.
     */
    suspend fun downloadFile(serverId: String, path: String, name: String, zip: Boolean, open: (Long) -> java.io.OutputStream, onProgress: (Long) -> Unit) {
        // Crafty's panel sends the whole path as one encoded segment (encodeURIComponent), so do the same.
        val url = "$baseUrl/api/v2/servers/$serverId/files".toHttpUrlOrNull()?.newBuilder()
            ?.addPathSegment(path)?.addPathSegment("download")?.build()
            ?: throw CraftyException(0, "BAD_URL", str(R.string.that_panel_address_isn_t_a))
        download(url, name, zip, open, onProgress)
    }

    /** Downloads one archive of a backup profile (Crafty 4.4+, where every profile has an id). */
    suspend fun downloadBackup(serverId: String, backupId: String, fileName: String, open: (Long) -> java.io.OutputStream, onProgress: (Long) -> Unit) {
        val url = "$baseUrl/api/v2/servers/$serverId/backups/backup/$backupId/download".toHttpUrlOrNull()?.newBuilder()
            ?.addPathSegment(fileName)?.build()
            ?: throw CraftyException(0, "BAD_URL", str(R.string.that_panel_address_isn_t_a))
        download(url, fileName, fileName.endsWith(".zip", ignoreCase = true), open, onProgress)
    }

    /**
     * Streams [url] into what [open] gives, which is only asked for once Crafty really sends [name], reporting the bytes written so far. Crafty sends downloads in pieces without
     * saying the total size, and a big backup can take a while, so this request has no overall time limit
     * (it still gives up when nothing arrives for a minute).
     */
    private suspend fun download(url: okhttp3.HttpUrl, name: String, zip: Boolean, open: (Long) -> java.io.OutputStream, onProgress: (Long) -> Unit) = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/octet-stream, application/json")
            .apply { token?.let { header("Authorization", "Bearer $it") } }
            .build()
        val call = downloadClient(baseUrl).newCall(request)
        // Leaving the screen cancels the coroutine; that must also stop the transfer.
        val job = coroutineContext[kotlinx.coroutines.Job]
        val handle = job?.invokeOnCompletion { call.cancel() }
        try {
            val response = try {
                call.execute()
            } catch (e: IOException) {
                throw networkError(e)
            }
            response.use { resp ->
                val body = resp.body
                val type = resp.header("Content-Type").orEmpty()
                if (!resp.isSuccessful || body == null || type.startsWith("application/json")) {
                    // An error comes back as Crafty's usual JSON, not as a file.
                    val text = runCatching { body?.string().orEmpty() }.getOrDefault("")
                    val obj = runCatching { json.parseToJsonElement(text) as? JsonObject }.getOrNull()
                    throw refusal(resp.code, obj)
                }
                try {
                    Download.copy(body.byteStream(), name, zip, type, body.contentLength(), open, onProgress)
                } catch (e: IOException) {
                    if (e is WriteFailedException) throw e
                    if (e is NotTheFileException) throw CraftyException(resp.code, "BAD_RESPONSE", str(R.string.got_a_response_that_isn_t))
                    throw networkError(e)
                }
            }
        } finally {
            handle?.dispose()
        }
    }

    /** The error of an answer; when Crafty itself refused the login, the app's screens are told. */
    private fun refusal(code: Int, answer: JsonObject?): CraftyException {
        val name = CraftyException.nameOf(code, answer)
        val e = CraftyException(code, name, describeError(code, name, answer?.str("error_data")))
        if (e.loginRefused) main.post { onUnauthorized() }
        return e
    }

    private suspend fun call(
        method: String,
        path: String,
        body: RequestBody? = null,
        /** Only reads, although it isn't a GET: may be asked again when the connection ends before the answer. */
        reads: Boolean = false,
    ): JsonElement = withContext(Dispatchers.IO) {
        val url = "$baseUrl/api/v2$path".toHttpUrlOrNull()
            ?: throw CraftyException(0, "BAD_URL", str(R.string.that_panel_address_isn_t_a))

        // Everything that changes something goes out once, a deletion as well: a second one would answer "not found".
        val once = if (method == "GET" || reads) null else body?.let(::Once) ?: Once()
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .apply { token?.let { header("Authorization", "Bearer $it") } }
            .method(method, once ?: body)
            .build()

        val response = try {
            // The panel may have ended a kept connection meanwhile, and what goes out once isn't tried again.
            client(baseUrl).let { if (once != null) it.forChanges() else it }.newCall(request).execute()
        } catch (e: IOException) {
            throw noAnswer(e, once, path)
        }

        response.use { resp ->
            if (once != null) redirected(resp, method)?.let { throw it }
            val text = try {
                resp.body?.string().orEmpty()
            } catch (e: IOException) {
                throw noAnswer(e, once, path)
            }
            val root = runCatching { json.parseToJsonElement(text) }.getOrNull()
            val obj = root as? JsonObject

            if (!resp.isSuccessful || obj?.str("status") == "error") {
                throw refusal(resp.code, obj)
            }

            root ?: throw CraftyException(
                resp.code, "BAD_RESPONSE",
                str(R.string.got_a_response_that_isn_t),
            )
        }
    }

    companion object {
        /** "paper-1.21.1.jar" -> "Paper 1.21.1"; "server.jar" -> null. */
        fun versionFromJar(executable: String?): String? {
            val name = executable?.substringAfterLast('/')?.removeSuffix(".jar") ?: return null
            val m = Regex("""^([A-Za-z]+)?[-_ ]*(\d+\.\d+(?:\.\d+)?(?:[-.][\w.]+)?)""").find(name) ?: return null
            val brand = m.groupValues[1].takeIf { it.isNotEmpty() && !it.equals("server", true) && !it.equals("minecraft", true) }
            val ver = m.groupValues[2].substringBefore("-build").substringBefore("-R")
            return listOfNotNull(brand?.replaceFirstChar { it.uppercase() }, ver).joinToString(" ")
        }

        private const val MAX_TASK_PROBE = 300
        private const val TASK_PROBE_BATCH = 20
        private const val TASK_PROBE_GAP = 60
        private const val UPLOAD_CHUNK = 4 * 1024 * 1024
        private val OCTET = "application/octet-stream".toMediaType()
        private val TEXT = "text/plain; charset=utf-8".toMediaType()
        private val JSON_TYPE = "application/json; charset=utf-8".toMediaType()
        private val ansi = Regex("\u001B\\[[;?0-9]*[A-Za-z]")
        private val lineBreaks = Regex("[\\r\\n\\u000B\\u000C\\u001C-\\u001E\\u0085\\u2028\\u2029]+")
        /** Any other control character (escape sequences, NUL, ...) never belongs in a console command. */
        private val controlChars = Regex("[\\p{Cntrl}]")
        /** Invisible direction overrides that can make a file name read differently from what it is. */
        private val bidiControls = Regex("[\\u200E\\u200F\\u202A-\\u202E\\u2066-\\u2069]")
        private val main = Handler(Looper.getMainLooper())
        private val json = Json { ignoreUnknownKeys = true; isLenient = true }

        private val http = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .callTimeout(30, TimeUnit.SECONDS)
            // Checks every hop, so an https request is never redirected down to http.
            .addNetworkInterceptor(CleartextPolicy.interceptor)
            // The token, cookies and request bodies (your password when signing in) never follow a redirect
            // to another server.
            .addNetworkInterceptor(RedirectGuard.interceptor)
            .build()

        @Volatile private var dropPooled = false

        /**
         * Pooled connections can be dead after the phone slept or switched networks (a VPN reconnecting,
         * Wi-Fi to mobile data). The next request closes them first, on its own background thread.
         */
        fun dropIdleConnections() {
            dropPooled = true
        }

        /**
         * The shared client, after closing old connections if [dropIdleConnections] asked for it. For a panel
         * whose self-signed certificate was confirmed by fingerprint, a client that also accepts exactly that
         * certificate (same connection pool, timeouts and checks otherwise).
         */
        private fun client(baseUrl: String): OkHttpClient {
            if (dropPooled) {
                dropPooled = false
                runCatching { http.connectionPool.evictAll() }
            }
            val url = baseUrl.toHttpUrlOrNull() ?: return http
            return Tls.clientFor(http, "rest", url)
        }

        /**
         * A failed connection as the app's own error. "CERT" means the panel's certificate isn't trusted by
         * the phone (the sign-in screen then offers to confirm it by fingerprint); "CERT_CHANGED" means the
         * panel no longer shows the certificate that was confirmed.
         */
        private fun networkError(e: IOException): CraftyException = when {
            Tls.isPinMismatch(e) -> CraftyException(0, "CERT_CHANGED", str(R.string.cert_pin_mismatch))
            Tls.isCertificateError(e) -> CraftyException(0, "CERT", str(R.string.secure_connection_failed_android_doesn_t))
            else -> CraftyException(0, "NETWORK", networkMessage(e))
        }

        /** Not null when the panel sent the change on elsewhere: it wasn't carried out, whatever the answer says. */
        private fun redirected(answer: okhttp3.Response, method: String): CraftyException? =
            if (turnedIntoARead(answer, method)) CraftyException(answer.code, "REDIRECTED", str(R.string.error_change_redirected, answer.request.url.host)) else null

        /** [networkError], or that it isn't known whether a change was carried out: it went out and no answer came. */
        private fun noAnswer(e: IOException, once: Once?, path: String): CraftyException =
            if (once?.sent == true && path != "/auth/login") CraftyException(0, NO_ANSWER, str(R.string.no_answer_outcome_unknown)) else networkError(e)

        /** [CraftyException.errorCode] of a change that went out without an answer: it may have been carried out. */
        const val NO_ANSWER = "NO_ANSWER"

        /** The panel's client without the 30-second limit on a whole request, for downloads. */
        private val httpDownloads by lazy {
            http.newBuilder()
                .callTimeout(0, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .build()
        }

        private fun downloadClient(baseUrl: String): OkHttpClient {
            val url = baseUrl.toHttpUrlOrNull() ?: return httpDownloads
            return Tls.clientFor(httpDownloads, "download", url)
        }

        /**
         * For the last piece of an upload: Crafty only answers when it has put the whole file together, which takes long for a
         * very large one. The connection is quiet meanwhile, so the system asks now and then whether it is still there.
         */
        private val httpLastPiece by lazy {
            http.newBuilder()
                .callTimeout(0, TimeUnit.SECONDS)
                .readTimeout(600, TimeUnit.SECONDS)
                .socketFactory(KeepAliveSockets)
                .build()
        }

        private fun lastPieceClient(baseUrl: String): OkHttpClient {
            val url = baseUrl.toHttpUrlOrNull() ?: return httpLastPiece
            return Tls.clientFor(httpLastPiece, "last piece", url)
        }

        /** Mojang is third party: HTTPS only, on every hop. */
        private val thirdParty = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .callTimeout(30, TimeUnit.SECONDS)
            .followSslRedirects(false)
            .addNetworkInterceptor(CleartextPolicy.httpsOnly)
            .build()

        /** The last part of [raw], without control characters; "upload.bin" if nothing usable is left. */
        internal fun safeFileName(raw: String): String {
            val name = raw.substringAfterLast('/').substringAfterLast('\\')
                .filter { it.code >= 32 && it.code != 127 && it != '\u0085' && it != '\u2028' && it != '\u2029' }
                .replace(bidiControls, "")
                // A colon is a drive letter or an alternate data stream on Windows hosts ("C:x", "a.txt:x").
                .replace(':', '_')
                // Windows drops trailing dots and spaces, which can turn a name like ".. ." into "..".
                .trimEnd('.', ' ')
                .trim()
                .take(200)
            return if (name.isEmpty() || name.all { it == '.' || it == ' ' }) "upload.bin" else name
        }

        private fun jsonBody(o: JsonObject): RequestBody = o.toString().toRequestBody(JSON_TYPE)

        /** Accepts "crafty.example.com", "https://host/panel/dashboard", etc. */
        fun normalizeUrl(input: String): String {
            var u = input.trim()
            if (!u.startsWith("http://", true) && !u.startsWith("https://", true)) u = "https://$u"
            val scheme = u.substringBefore("://")
            val rest = u.substringAfter("://")
            val host = rest.substringBefore('/')
            // Drop any pasted page path (e.g. /panel/dashboard) but keep a reverse-proxy subpath.
            val path = rest.removePrefix(host).substringBefore("/panel/").substringBefore("/login")
            return "$scheme://$host$path".trimEnd('/')
        }

        /**
         * A Java account's UUID from Mojang, dashed. Null when no account has that name;
         * throws when Mojang can't be reached.
         */
        suspend fun mojangUuid(name: String): String? = withContext(Dispatchers.IO) {
            val url = "https://api.mojang.com/users/profiles/minecraft/".toHttpUrlOrNull()!!
                .newBuilder().addPathSegment(name).build()
            val req = Request.Builder().url(url).header("Accept", "application/json").build()
            try {
                thirdParty.newCall(req).execute().use { resp ->
                    when {
                        resp.code == 200 -> (json.parseToJsonElement(resp.body?.string().orEmpty()) as? JsonObject)
                            ?.str("id")?.let(::dashedUuid)
                        resp.code == 204 || resp.code == 404 -> null
                        else -> throw CraftyException(resp.code, "MOJANG", str(R.string.mojang_s_name_lookup_failed_http, resp.code))
                    }
                }
            } catch (e: IOException) {
                throw CraftyException(0, "NETWORK", str(R.string.couldn_t_reach_mojang_to_look, networkMessage(e)))
            }
        }

        /** Username/password (+ optional TOTP) login. Returns a bearer token. */
        suspend fun login(baseUrl: String, username: String, password: String, totp: String?): String {
            val body = buildJsonObject {
                put("username", username)
                put("password", password)
                if (!totp.isNullOrBlank()) put("totp", totp)
            }
            val res = CraftyApi(baseUrl, null).call("POST", "/auth/login", jsonBody(body))
            return (res as? JsonObject)?.obj("data")?.str("token")
                ?: throw CraftyException(0, "NO_TOKEN", str(R.string.crafty_didn_t_return_a_token))
        }

        private fun describeError(code: Int, err: String, data: String?): String {
            val upper = err.uppercase()
            val base = when {
                code == 401 && err == "HTTP_401" -> return str(R.string.got_a_response_that_isn_t)
                "TOTP" in upper || "MFA" in upper || "2FA" in upper -> str(R.string.a_valid_2fa_code_is_required)
                "CRED" in upper || "PASSWORD" in upper || "INCORRECT" in upper -> str(R.string.wrong_username_or_password)
                code == 401 -> str(R.string.not_signed_in_or_the_session)
                code == 403 || "NOT_AUTHORIZED" in upper -> str(R.string.crafty_refused_this_the_key_or)
                code == 404 -> str(R.string.not_found_this_crafty_version_may)
                code == 429 -> str(R.string.too_many_attempts_wait_a_bit)
                code >= 500 -> str(R.string.crafty_hit_an_internal_error)
                else -> err.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }
            }
            return if (!data.isNullOrBlank() && data != err) "$base ($data)" else base
        }

        private fun networkMessage(e: IOException): String = when (NetFailure.kind(e)) {
            NetFailure.Kind.UNKNOWN_HOST -> str(R.string.can_t_find_that_host_check)
            NetFailure.Kind.TIMEOUT -> str(R.string.crafty_took_too_long_to_respond)
            NetFailure.Kind.REFUSED, NetFailure.Kind.NO_ROUTE -> str(R.string.couldn_t_connect_is_crafty_reachable)
            NetFailure.Kind.CLOSED, NetFailure.Kind.INTERRUPTED -> str(R.string.network_error)
            null -> if (e is SSLException) str(R.string.secure_connection_failed_android_doesn_t)
                else e.message?.takeIf { it.isNotBlank() } ?: str(R.string.network_error)
        }
    }
}
