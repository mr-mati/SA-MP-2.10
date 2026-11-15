package xyz.mr_mati.samp.launcher.ui.serversScreen

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import xyz.mr_mati.samp.launcher.data.db.ServerEntity
import xyz.mr_mati.samp.launcher.data.db.ServerRepository

class ServersViewModel(private val context: Context) : ViewModel() {
    private val repository = ServerRepository(context)

    val allServers: StateFlow<List<ServerEntity>> = repository.allServers.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val pinnedAndPresetServers: StateFlow<List<ServerEntity>> = repository.pinnedAndPresetServers.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val pinnedServer: StateFlow<ServerEntity?> = repository.pinnedServer.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    fun refreshServersFromBackend() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                repository.syncOfficialServersFromBackend()
                repository.refreshAllServersStatus()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    init {
        viewModelScope.launch {
            repository.checkAndSeedInitialServers()
            repository.syncOfficialServersFromBackend()
            while (isActive) {
                repository.refreshAllServersStatus()
                delay(8000)
            }
        }
    }

    fun addServer(name: String, ip: String, port: Int, password: String = "") {
        viewModelScope.launch {
            repository.addServer(name, ip, port, password)
        }
    }

    fun updateServer(id: Long, name: String, ip: String, port: Int, password: String = "") {
        viewModelScope.launch {
            repository.updateServer(id, name, ip, port, password)
        }
    }

    fun deleteServer(server: ServerEntity) {
        viewModelScope.launch {
            repository.deleteServer(server)
        }
    }

    fun setPinned(serverId: Long, isPinned: Boolean) {
        viewModelScope.launch {
            repository.setPinned(serverId, isPinned)
        }
    }

    fun refreshServer(server: ServerEntity) {
        viewModelScope.launch {
            repository.refreshServerStatus(server)
        }
    }

    fun refreshAllServers() {
        viewModelScope.launch {
            repository.refreshAllServersStatus()
        }
    }

    fun prepareAndApplyServerConfig(server: ServerEntity, nickname: String) {
        viewModelScope.launch {
            repository.updateLastPlayed(server.id)
        }
        val effectiveNick = if (!server.customNickname.isNullOrBlank()) server.customNickname else nickname
        repository.applyServerConfigToSettingsIni(server.ip, server.port, effectiveNick, server.password)
    }
}
