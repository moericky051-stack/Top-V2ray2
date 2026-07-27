package com.example.util

import com.example.model.VlessConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

object PingService {

    /**
     * Performs a real TCP socket ping test to the given server host and port.
     * Returns latency in milliseconds, or -1 if unreachable/timeout.
     */
    suspend fun pingServer(address: String, port: Int, timeoutMs: Int = 2000): Int = withContext(Dispatchers.IO) {
        if (address.isBlank()) return@withContext -1
        var socket: Socket? = null
        try {
            val startTime = System.currentTimeMillis()
            socket = Socket()
            socket.connect(InetSocketAddress(address, port), timeoutMs)
            val endTime = System.currentTimeMillis()
            val latency = (endTime - startTime).toInt()
            return@withContext if (latency >= 0) latency else 1
        } catch (e: Exception) {
            return@withContext -1
        } finally {
            try {
                socket?.close()
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    suspend fun pingVlessConfig(config: VlessConfig, timeoutMs: Int = 2000): Int {
        return pingServer(config.address, config.port, timeoutMs)
    }
}
