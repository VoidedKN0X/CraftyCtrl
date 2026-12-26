package com.vknxworks.craftyctrl.data

import java.net.InetAddress
import java.net.Socket
import javax.net.SocketFactory

/** Sockets on which the system asks the other side now and then whether it is still there (TCP keep-alive). */
internal object KeepAliveSockets : SocketFactory() {
    private val made = getDefault()
    private fun Socket.kept() = apply { keepAlive = true }

    override fun createSocket(): Socket = made.createSocket().kept()
    override fun createSocket(host: String, port: Int): Socket = made.createSocket(host, port).kept()
    override fun createSocket(host: String, port: Int, local: InetAddress, localPort: Int): Socket = made.createSocket(host, port, local, localPort).kept()
    override fun createSocket(host: InetAddress, port: Int): Socket = made.createSocket(host, port).kept()
    override fun createSocket(host: InetAddress, port: Int, local: InetAddress, localPort: Int): Socket = made.createSocket(host, port, local, localPort).kept()
}
