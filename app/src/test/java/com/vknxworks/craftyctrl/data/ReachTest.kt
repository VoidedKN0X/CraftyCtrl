package com.vknxworks.craftyctrl.data

import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.nio.file.Files
import java.security.KeyStore
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import kotlin.concurrent.thread

/** A panel with several addresses of which some lead nowhere, with stand-ins on this computer: nothing goes over the network. */
class ReachTest {
    private val open = mutableListOf<AutoCloseable>()

    @After fun close() { open.forEach { runCatching { it.close() } } }

    /** Listens but never accepts and its queue is full: a connection to it gets no answer. */
    private fun dead(addr: String, port: Int) {
        val s = ServerSocket().also { open += it }
        s.bind(InetSocketAddress(addr, port), 1)
        repeat(8) { val c = Socket().also { open += it }; runCatching { c.connect(InetSocketAddress(addr, port), 200) } }
        assumeTrue(runCatching { Socket().use { it.connect(InetSocketAddress(addr, port), 300) } }.isFailure)
    }

    private fun serve(s: ServerSocket): Int {
        open += s
        thread(isDaemon = true) {
            while (!s.isClosed) {
                val c = runCatching { s.accept() }.getOrNull() ?: break
                thread(isDaemon = true) {
                    runCatching {
                        val r = c.getInputStream().bufferedReader()
                        while (!r.readLine().isNullOrEmpty()) Unit
                        c.getOutputStream().write("HTTP/1.1 200 OK\r\nContent-Length: 2\r\n\r\nok".toByteArray())
                    }
                    runCatching { c.close() }
                }
            }
        }
        return s.localPort
    }

    private fun lookup(vararg a: String) = object : Dns { override fun lookup(hostname: String) = a.map(InetAddress::getByName) }
    private val names = lookup("127.0.0.2", "127.0.0.3", "127.0.0.4", "127.0.0.1")
    private fun <T> within(ms: Long, what: () -> T): T {
        val t = System.nanoTime()
        return what().also { assertTrue("${(System.nanoTime() - t) / 1_000_000} ms", System.nanoTime() - t < ms * 1_000_000) }
    }

    @Test fun deadAddressesDontUseUpTheTimeOfTheRequest() {
        val port = serve(ServerSocket(0, 50, InetAddress.getByName("127.0.0.1")))
        for (a in listOf("127.0.0.2", "127.0.0.3", "127.0.0.4")) dead(a, port)
        // The limits of CraftyApi's own client. One address after the other this ended after 30 s without an answer.
        val http = OkHttpClient.Builder().connectTimeout(10, TimeUnit.SECONDS).callTimeout(30, TimeUnit.SECONDS).dns(names).build()
        within(5_000) { http.newCall(Request.Builder().url("http://panel.test:$port/").build()).execute().use { assertEquals("ok", it.body!!.string()) } }
    }

    /** Accepts and never says a word, on [port] of another local address. */
    private fun silent(addr: String, port: Int) {
        val s = ServerSocket(port, 50, InetAddress.getByName(addr))
        thread(isDaemon = true) { val held = mutableListOf<java.net.Socket>(); while (!s.isClosed) held += runCatching { s.accept() }.getOrNull() ?: break }
    }

    @Test fun anAddressThatStaysSilentGoesLast() {
        val port = serve(ServerSocket(0, 50, InetAddress.getByName("127.0.0.1")))
        silent("127.0.0.2", port)
        // OkHttp keeps this itself as long as the client lives, and CraftyApi's client lives as long as the app.
        // Once by the wait for an answer, once by the time for the whole request.
        for (limit in listOf<OkHttpClient.Builder.() -> Unit>({ readTimeout(1, TimeUnit.SECONDS) }, { callTimeout(1, TimeUnit.SECONDS) })) {
            val http = OkHttpClient.Builder().apply(limit).retryOnConnectionFailure(false).dns(lookup("127.0.0.2", "127.0.0.1")).build()
            fun ask() = http.newCall(Request.Builder().url("http://panel.test:$port/").build()).execute().use { it.body!!.string() }
            assertEquals(NetFailure.Kind.TIMEOUT, runCatching { ask() }.exceptionOrNull()?.let(NetFailure::kind))
            within(900) { assertEquals("ok", ask()) }
        }
    }

    @Test fun theCertificateIsReadPastDeadAddresses() {
        val dir = Files.createTempDirectory("cert").toFile()
        val store = File(dir, "k.p12")
        val made = ProcessBuilder(File(System.getProperty("java.home"), "bin/keytool").path, "-genkeypair", "-alias", "a", "-keyalg", "EC", "-dname", "CN=panel.test",
            "-storetype", "PKCS12", "-keystore", store.path, "-storepass", "made-up", "-validity", "2").redirectErrorStream(true).start()
        made.inputStream.readBytes()
        assumeTrue(made.waitFor() == 0)
        val ks = KeyStore.getInstance("PKCS12").apply { store.inputStream().use { load(it, "made-up".toCharArray()) } }
        dir.deleteRecursively()
        val ctx = SSLContext.getInstance("TLS")
        ctx.init(KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm()).apply { init(ks, "made-up".toCharArray()) }.keyManagers, null, null)
        val port = serve(ctx.serverSocketFactory.createServerSocket(0, 50, InetAddress.getByName("127.0.0.1")))
        for (a in listOf("127.0.0.2", "127.0.0.3", "127.0.0.4")) dead(a, port)
        assertEquals(Tls.fingerprint(ks.getCertificate("a") as X509Certificate), Tls.fingerprint(within(5_000) { Tls.fetchLeaf("panel.test", port, names) }))
    }

    /** A panel that takes every command and then ends the connection without an answer. Gives back how many it took. */
    private fun commandsTaken(kept: Boolean, addresses: Array<String>, body: RequestBody): Int {
        val taken = AtomicInteger()
        val s = ServerSocket(0, 50, InetAddress.getByName(addresses[0])).also { open += it }
        val all = listOf(s) + addresses.drop(1).map { a -> ServerSocket(s.localPort, 50, InetAddress.getByName(a)).also { open += it } }
        for (one in all) thread(isDaemon = true) {
            while (!one.isClosed) {
                val c = runCatching { one.accept() }.getOrNull() ?: break
                thread(isDaemon = true) {
                    runCatching {
                        val r = c.getInputStream().bufferedReader()
                        while (true) {
                            val head = generateSequence { r.readLine()?.ifEmpty { null } }.toList().ifEmpty { break }
                            if (head[0].startsWith("POST")) {
                                repeat(head.first { it.startsWith("Content-Length: ") }.substringAfter(": ").toInt()) { r.read() }
                                taken.incrementAndGet()
                                break
                            }
                            c.getOutputStream().write("HTTP/1.1 200 OK\r\nContent-Length: 2\r\n\r\nok".toByteArray())
                        }
                    }
                    runCatching { c.close() }
                }
            }
        }
        val http = OkHttpClient.Builder().callTimeout(30, TimeUnit.SECONDS).dns(lookup(*addresses)).build()
        val to = Request.Builder().url("http://panel.test:${s.localPort}/")
        if (kept) http.newCall(to.build()).execute().use { it.body!!.string() }
        assertTrue(runCatching { http.newCall(to.post(body).build()).execute().close() }.exceptionOrNull() is java.io.IOException)
        return taken.get()
    }

    @Test fun aCommandWhoseAnswerIsLostIsNotSentAgain() {
        val command = "say hello".toRequestBody()
        for (kept in listOf(false, true)) for (addresses in listOf(arrayOf("127.0.0.1"), arrayOf("127.0.0.1", "127.0.0.2"))) {
            val once = Once(command)
            assertEquals(1, commandsTaken(kept, addresses, once))
            assertTrue(once.sent)
            assertEquals(1, commandsTaken(kept, addresses, Once()))
        }
        // What OkHttp does without it.
        assertTrue(commandsTaken(true, arrayOf("127.0.0.1", "127.0.0.2"), command) > 1)
    }

    @Test fun aCommandStillGoesPastAnAddressThatLeadsNowhere() {
        val port = serve(ServerSocket(0, 50, InetAddress.getByName("127.0.0.1")))
        dead("127.0.0.2", port)
        val http = OkHttpClient.Builder().connectTimeout(10, TimeUnit.SECONDS).dns(lookup("127.0.0.2", "127.0.0.1")).build()
        val command = Request.Builder().url("http://panel.test:$port/").post(Once("say hello".toRequestBody())).build()
        within(5_000) { http.newCall(command).execute().use { assertEquals("ok", it.body!!.string()) } }
    }

    @Test fun aCommandThatCouldNotGoOutIsNotCountedAsSent() {
        val once = Once("say hello".toRequestBody())
        val closed = ServerSocket(0, 50, InetAddress.getByName("127.0.0.1")).use { it.localPort }
        assertTrue(runCatching { OkHttpClient().newCall(Request.Builder().url("http://127.0.0.1:$closed/").post(once).build()).execute() }.isFailure)
        assertEquals(false, once.sent)
    }

    @Test fun whatKindOfFailureItIs() {
        assertEquals(NetFailure.Kind.TIMEOUT, NetFailure.kind(java.io.InterruptedIOException("timeout")))
        assertEquals(NetFailure.Kind.REFUSED, NetFailure.kind(java.net.ConnectException("connect failed: ECONNREFUSED (Connection refused)")))
        assertEquals(NetFailure.Kind.UNKNOWN_HOST, NetFailure.kind(java.net.UnknownHostException("panel.test")))
        assertEquals(null, NetFailure.kind(javax.net.ssl.SSLHandshakeException("not trusted")))
    }
}
