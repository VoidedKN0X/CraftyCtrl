package com.vknxworks.craftyctrl.data

import android.os.ParcelFileDescriptor
import android.system.Os
import android.system.OsConstants
import java.net.InetAddress
import java.net.Socket
import javax.net.SocketFactory

/**
 * Sockets on which the system asks the other side whether it is still there (TCP keep-alive): after 30 quiet seconds, then every
 * 15, and it gives up after 4 without an answer. Without the three numbers it would ask for the first time after two hours.
 */
internal object KeepAliveSockets : SocketFactory() {
    private val made = getDefault()
    private fun Socket.kept() = apply {
        keepAlive = true
        runCatching {
            ParcelFileDescriptor.fromSocket(this).use {
                for ((option, value) in listOf(TCP_KEEPIDLE to 30, TCP_KEEPINTVL to 15, TCP_KEEPCNT to 4)) Os.setsockoptInt(it.fileDescriptor, OsConstants.IPPROTO_TCP, option, value)
            }
        }
    }

    // Linux's numbers; Android has no names for them.
    private const val TCP_KEEPIDLE = 4
    private const val TCP_KEEPINTVL = 5
    private const val TCP_KEEPCNT = 6

    override fun createSocket(): Socket = made.createSocket().kept()
    override fun createSocket(host: String, port: Int): Socket = made.createSocket(host, port).kept()
    override fun createSocket(host: String, port: Int, local: InetAddress, localPort: Int): Socket = made.createSocket(host, port, local, localPort).kept()
    override fun createSocket(host: InetAddress, port: Int): Socket = made.createSocket(host, port).kept()
    override fun createSocket(host: InetAddress, port: Int, local: InetAddress, localPort: Int): Socket = made.createSocket(host, port, local, localPort).kept()
}
