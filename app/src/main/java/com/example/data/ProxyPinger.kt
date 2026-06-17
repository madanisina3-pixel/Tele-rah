package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.system.measureTimeMillis

object ProxyPinger {
    /**
     * Attempts a socket connection to the specified server and port to determine exact latency.
     * Returns the ping in milliseconds, or -1 if the proxy is unreachable.
     */
    suspend fun ping(server: String, port: Int, timeoutMs: Int = 1500): Int = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        var socket: Socket? = null
        try {
            socket = Socket()
            val socketAddress = InetSocketAddress(server, port)
            // Measures of TCP handshake connection duration
            socket.connect(socketAddress, timeoutMs)
            val duration = (System.currentTimeMillis() - startTime).toInt()
            duration
        } catch (e: Exception) {
            -1
        } finally {
            try {
                socket?.close()
            } catch (e: Exception) {
                // Ignore closing error
            }
        }
    }
}
