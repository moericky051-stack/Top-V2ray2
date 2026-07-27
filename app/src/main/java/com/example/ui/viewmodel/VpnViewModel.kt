package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.db.AppDatabase
import com.example.db.ServerRepository
import com.example.model.AppSettings
import com.example.model.ServerEntity
import com.example.model.VlessConfig
import com.example.model.VpnState
import com.example.parser.VlessParser
import com.example.util.PingService
import com.example.vpn.TopV2RayVpnService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VpnViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ServerRepository

    val vpnState = TopV2RayVpnService.vpnState
    val trafficStats = TopV2RayVpnService.trafficStats
    val activeServerName = TopV2RayVpnService.activeServerName

    val allServers: StateFlow<List<ServerEntity>>
    val appSettings: StateFlow<AppSettings>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ServerRepository(database.serverDao(), application)

        allServers = repository.allServers.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        appSettings = repository.appSettings

        viewModelScope.launch(Dispatchers.IO) {
            repository.populateDefaultServersIfEmpty()
        }
    }

    fun toggleVpn(context: Context, selectedServer: ServerEntity?) {
        if (vpnState.value == VpnState.CONNECTED || vpnState.value == VpnState.CONNECTING) {
            TopV2RayVpnService.stopVpn(context)
        } else {
            val server = selectedServer ?: allServers.value.firstOrNull()
            if (server != null) {
                val settings = appSettings.value
                TopV2RayVpnService.startVpn(
                    context = context,
                    vlessUrl = server.vlessUrl,
                    primaryDns = settings.primaryDns,
                    secondaryDns = settings.secondaryDns
                )
            }
        }
    }

    fun selectDefaultServer(serverId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.setDefaultServer(serverId)
        }
    }

    fun pingServer(server: ServerEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val parsed = VlessParser.parse(server.vlessUrl)
            if (parsed != null) {
                val latency = PingService.pingVlessConfig(parsed)
                repository.updatePing(server.id, latency)
            } else {
                repository.updatePing(server.id, -1)
            }
        }
    }

    fun pingAllServers() {
        viewModelScope.launch(Dispatchers.IO) {
            val list = allServers.value
            for (server in list) {
                val parsed = VlessParser.parse(server.vlessUrl)
                val latency = if (parsed != null) PingService.pingVlessConfig(parsed) else -1
                repository.updatePing(server.id, latency)
            }
        }
    }

    fun importVlessUrl(url: String): Boolean {
        val parsed = VlessParser.parse(url) ?: return false
        val country = guessCountryCode(parsed.remark, parsed.address)
        val entity = ServerEntity(
            name = parsed.remark,
            vlessUrl = url,
            countryCode = country,
            pingMs = -1
        )
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertServer(entity)
        }
        return true
    }

    fun addManualConfig(config: VlessConfig): Boolean {
        val url = VlessParser.toUrl(config)
        return importVlessUrl(url)
    }

    fun deleteServer(serverId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteServer(serverId)
        }
    }

    fun updateSettings(newSettings: AppSettings) {
        repository.updateSettings(newSettings)
    }

    private fun guessCountryCode(remark: String, address: String): String {
        val upper = (remark + address).uppercase()
        return when {
            upper.contains("US") || upper.contains("UNITED STATES") || upper.contains("AMERICA") -> "US"
            upper.contains("SG") || upper.contains("SINGAPORE") -> "SG"
            upper.contains("JP") || upper.contains("JAPAN") || upper.contains("TOKYO") -> "JP"
            upper.contains("DE") || upper.contains("GERMANY") || upper.contains("FRANKFURT") -> "DE"
            upper.contains("FI") || upper.contains("FINLAND") || upper.contains("HELSINKI") -> "FI"
            upper.contains("UK") || upper.contains("LONDON") || upper.contains("GB") -> "GB"
            upper.contains("KR") || upper.contains("KOREA") || upper.contains("SEOUL") -> "KR"
            upper.contains("HK") || upper.contains("HONG KONG") -> "HK"
            upper.contains("CA") || upper.contains("CANADA") -> "CA"
            else -> "UN"
        }
    }
}
