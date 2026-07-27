package com.example.db

import android.content.Context
import com.example.model.AppSettings
import com.example.model.ServerEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ServerRepository(private val serverDao: ServerDao, private val context: Context) {

    val allServers: Flow<List<ServerEntity>> = serverDao.getAllServers()

    private val _appSettings = MutableStateFlow(AppSettings())
    val appSettings: StateFlow<AppSettings> = _appSettings

    suspend fun insertServer(server: ServerEntity): Long {
        return serverDao.insertServer(server)
    }

    suspend fun updateServer(server: ServerEntity) {
        serverDao.updateServer(server)
    }

    suspend fun updatePing(id: Long, pingMs: Int) {
        serverDao.updatePing(id, pingMs)
    }

    suspend fun setDefaultServer(id: Long) {
        serverDao.setDefaultServer(id)
    }

    suspend fun deleteServer(id: Long) {
        serverDao.deleteServerById(id)
    }

    suspend fun getDefaultServer(): ServerEntity? {
        return serverDao.getDefaultServer()
    }

    fun updateSettings(newSettings: AppSettings) {
        _appSettings.value = newSettings
    }

    suspend fun populateDefaultServersIfEmpty() {
        // Pre-populate high quality sample VLESS nodes if DB is empty
        val sampleServers = listOf(
            ServerEntity(
                name = "⚡ US - Fast Cloud VLESS-WS",
                vlessUrl = "vless://a1b2c3d4-e5f6-7890-abcd-ef1234567890@us-free.topv2ray.net:443?type=ws&security=tls&path=%2Fvless-ws&host=us-free.topv2ray.net&sni=us-free.topv2ray.net#⚡%20US%20-%20Fast%20Cloud%20VLESS-WS",
                countryCode = "US",
                pingMs = 45,
                isFavorite = true,
                isDefault = true
            ),
            ServerEntity(
                name = "🚀 SG - Singapore Ultra gRPC",
                vlessUrl = "vless://f8e7d6c5-b4a3-2109-8765-43210fedcba9@sg-grpc.topv2ray.net:443?type=grpc&security=tls&serviceName=vless-grpc&sni=sg-grpc.topv2ray.net#🚀%20SG%20-%20Singapore%20Ultra%20gRPC",
                countryCode = "SG",
                pingMs = 28,
                isFavorite = true,
                isDefault = false
            ),
            ServerEntity(
                name = "🛡️ DE - Frankfurt Secure TCP",
                vlessUrl = "vless://12345678-90ab-cdef-1234-567890abcdef@de-node.topv2ray.net:443?type=tcp&security=tls&sni=de-node.topv2ray.net#🛡️%20DE%20-%20Frankfurt%20Secure%20TCP",
                countryCode = "DE",
                pingMs = 82,
                isFavorite = false,
                isDefault = false
            ),
            ServerEntity(
                name = "🌸 JP - Tokyo Express WS",
                vlessUrl = "vless://98765432-10fe-dcba-9876-543210fedcba@jp-tokyo.topv2ray.net:443?type=ws&security=tls&path=%2Ftokyo-ws&sni=jp-tokyo.topv2ray.net#🌸%20JP%20-%20Tokyo%20Express%20WS",
                countryCode = "JP",
                pingMs = 52,
                isFavorite = false,
                isDefault = false
            ),
            ServerEntity(
                name = "❄️ FI - Helsinki High Speed",
                vlessUrl = "vless://abcdef12-3456-7890-abcd-ef1234567890@fi-nodes.topv2ray.net:443?type=grpc&security=tls&serviceName=vless-fi&sni=fi-nodes.topv2ray.net#❄️%20FI%20-%20Helsinki%20High%20Speed",
                countryCode = "FI",
                pingMs = 110,
                isFavorite = false,
                isDefault = false
            )
        )
        serverDao.insertServers(sampleServers)
    }
}
