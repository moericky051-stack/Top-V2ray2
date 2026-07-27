package com.example.model

enum class VpnState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    DISCONNECTING,
    ERROR
}

data class TrafficStatsData(
    val uploadSpeedBps: Long = 0,   // Bytes per second
    val downloadSpeedBps: Long = 0, // Bytes per second
    val totalRxBytes: Long = 0,
    val totalTxBytes: Long = 0,
    val durationSeconds: Long = 0
)
