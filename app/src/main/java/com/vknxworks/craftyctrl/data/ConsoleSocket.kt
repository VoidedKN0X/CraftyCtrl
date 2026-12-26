package com.vknxworks.craftyctrl.data

import android.text.Html
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit

/**
 * Crafty 4's live console: the same WebSocket the web panel's terminal uses. Crafty only pushes a server's
 * console lines (event "vterm_new_line") to sockets that say they are showing that server's page, and it
 * checks the login from the "token" cookie, which takes the same token as the REST API.
 *
 * Only reads the console. Commands still go through the REST API's stdin call, as in the web panel.
 */
class ConsoleSocket(
    baseUrl: String,
    /** The server whose page this socket says it shows, or null for the dashboard (every server and the host). */
    private val serverId: String?,
    private val token: String,
    private val listener: Listener,
) {
    interface Listener {
        fun onOpen()
        fun onLine(line: String)
        /** The socket closed or failed; [unauthorized] when Crafty refused the login. */
        fun onClosed(unauthorized: Boolean)
        /**
         * Crafty's live numbers. On a server's page: "update_server_details" (that server's stats) and
         * "backup_status" (percent of a running backup). On the dashboard: "update_server_status" (a list
         * of servers' stats) and "update_host_stats". Called on the socket's thread.
         */
        fun onEvent(event: String, data: JsonElement) {}
    }

    private val base = CraftyApi.normalizeUrl(baseUrl)
    @Volatile private var socket: WebSocket? = null
    @Volatile private var closedByUs = false

    fun connect(): Boolean {
        val http = base.toHttpUrlOrNull() ?: return false
        // OkHttp opens wss:// for an https panel and ws:// for an http one, but ws:// only for a panel the
        // user accepted plain HTTP for.
        if (!http.isHttps && !CleartextPolicy.isAccepted(base)) return false
        // Crafty's panel connects to <panel>/ws?page=<page path>&page_query_params=<page query>.
        val url = http.newBuilder()
            .addPathSegment("ws")
            .addQueryParameter("page", if (serverId != null) "/panel/server_detail" else "/panel/dashboard")
            .addQueryParameter("page_query_params", if (serverId != null) "?id=$serverId" else "")
            .build()
        val request = Request.Builder()
            .url(url)
            .header("Cookie", "token=$token")
            .header("Authorization", "Bearer $token")
            // Tornado refuses WebSockets whose Origin isn't the panel itself.
            .header("Origin", "${http.scheme}://${http.host}" + if (http.port != okhttp3.HttpUrl.defaultPort(http.scheme)) ":${http.port}" else "")
            .build()
        closedByUs = false
        socket = Tls.clientFor(client, "ws", http).newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                if (!closedByUs) listener.onOpen()
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                if (closedByUs) return
                val o = runCatching { json.parseToJsonElement(text) as? JsonObject }.getOrNull() ?: return
                val event = (o["event"] as? JsonPrimitive)?.contentOrNull
                when (event) {
                    "vterm_new_line" -> {
                        val data = o["data"]
                        val raw = (data as? JsonObject)?.get("line")?.let { (it as? JsonPrimitive)?.contentOrNull }
                            ?: (data as? JsonPrimitive)?.contentOrNull
                            ?: return
                        // Crafty sends HTML: escaped text with highlight spans, lines ending in <br />.
                        raw.split(lineBreak).forEach { part ->
                            val line = clean(part)
                            if (line.isNotBlank()) listener.onLine(line)
                        }
                    }
                    "update_server_details", "backup_status", "update_server_status", "update_host_stats" ->
                        o["data"]?.let { listener.onEvent(event, it) }
                }
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(1000, null)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                if (!closedByUs) listener.onClosed(code == UNAUTHORIZED || code == 4001 || code == 1008)
            }

            // Crafty refuses a login after the socket is open, with a close code. An answer before that can be of a proxy in between.
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (!closedByUs) listener.onClosed(false)
            }
        })
        return true
    }

    /** Closes the socket; if a clean close can't start (already failing or closing), it's cut off at once. */
    fun close() {
        closedByUs = true
        val s = socket ?: return
        socket = null
        if (!runCatching { s.close(1000, null) }.getOrDefault(false)) s.cancel()
    }

    companion object {
        /** Crafty's close code for a missing or rejected login. */
        private const val UNAUTHORIZED = 4013
        private val json = Json { ignoreUnknownKeys = true; isLenient = true }
        private val lineBreak = Regex("(?i)<br\\s*/?>|\\r?\\n")
        private val ansi = Regex("\u001B\\[[;?0-9]*[A-Za-z]")

        private val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.SECONDS)
            .pingInterval(25, TimeUnit.SECONDS)
            // OkHttp skips network interceptors for WebSockets, so the check runs as an app interceptor,
            // and the handshake is never redirected (a panel's /ws doesn't redirect).
            .followRedirects(false)
            .followSslRedirects(false)
            .addInterceptor(CleartextPolicy.interceptor)
            .build()

        /** HTML to plain text: tags removed, entities decoded, colour codes dropped. */
        internal fun clean(html: String): String =
            Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY).toString().replace(ansi, "").trimEnd()
    }
}
