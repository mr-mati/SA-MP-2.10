package xyz.mr_mati.samp.launcher.data.db

import android.content.Context
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import org.ini4j.Wini
import xyz.mr_mati.samp.launcher.config.Config
import xyz.mr_mati.samp.launcher.network.SampQueryClient
import java.io.File

class ServerRepository(private val context: Context) {
    private val serverDao = AppDatabase.getDatabase(context).serverDao()

    val allServers: Flow<List<ServerEntity>> = serverDao.getAllServers()
    val pinnedAndPresetServers: Flow<List<ServerEntity>> = serverDao.getPinnedAndPresetServers()
    val pinnedServer: Flow<ServerEntity?> = serverDao.getPinnedServer()

    suspend fun checkAndSeedInitialServers() {
        if (serverDao.getServerCount() == 0) {
            val defaultPresets = xyz.mr_mati.samp.launcher.network.ServerSyncClient.getDefaultPresetServers()
            for (dto in defaultPresets) {
                serverDao.insertServer(
                    ServerEntity(
                        name = dto.name,
                        ip = dto.ip,
                        port = dto.port,
                        password = dto.password,
                        isPinned = dto.isPinned,
                        isDefaultPreset = true
                    )
                )
            }
        }
        syncOfficialServersFromBackend()
        refreshAllServersStatus()
    }

    suspend fun syncOfficialServersFromBackend() {
        val networkServers = xyz.mr_mati.samp.launcher.network.ServerSyncClient.fetchOfficialServersFromNetwork()
        if (networkServers.isNotEmpty()) {
            val activeIps = networkServers.map { it.ip }.filter { it.isNotBlank() }

            // Clean up stale official preset servers that were removed from the backend API
            if (activeIps.isNotEmpty()) {
                serverDao.deleteStalePresetServersNotIn(activeIps)
            }

            val currentServers = serverDao.getAllServers().firstOrNull() ?: emptyList()
            for (dto in networkServers) {
                if (dto.ip.isBlank()) continue
                
                val existing = currentServers.find { it.ip == dto.ip && it.port == dto.port }
                if (existing != null) {
                    val updated = existing.copy(
                        name = if (dto.name.isNotBlank()) dto.name else existing.name,
                        password = if (dto.password.isNotBlank()) dto.password else existing.password,
                        isPinned = dto.isPinned || existing.isPinned,
                        isDefaultPreset = true
                    )
                    serverDao.updateServer(updated)
                } else {
                    val newServer = ServerEntity(
                        name = dto.name,
                        ip = dto.ip,
                        port = dto.port,
                        password = dto.password,
                        isPinned = dto.isPinned,
                        isDefaultPreset = true
                    )
                    serverDao.insertServer(newServer)
                }
            }
        }
    }

    suspend fun refreshAllServersStatus() {
        val currentServers = serverDao.getAllServers().firstOrNull() ?: return
        coroutineScope {
            currentServers.map { server ->
                async {
                    refreshServerStatus(server)
                }
            }.awaitAll()
        }
    }

    suspend fun addServer(name: String, ip: String, port: Int, password: String = ""): Long {
        val server = ServerEntity(
            name = if (name.isBlank()) ip else name.trim(),
            ip = ip.trim(),
            port = if (port > 0) port else 7777,
            password = password.trim(),
            isPinned = false
        )
        val id = serverDao.insertServer(server)
        refreshServerStatus(server.copy(id = id))
        return id
    }

    suspend fun updateServer(id: Long, name: String, ip: String, port: Int, password: String = "") {
        val existing = serverDao.getServerById(id) ?: return
        val updated = existing.copy(
            name = if (name.isBlank()) ip else name.trim(),
            ip = ip.trim(),
            port = if (port > 0) port else 7777,
            password = password.trim()
        )
        serverDao.updateServer(updated)
        refreshServerStatus(updated)
    }

    suspend fun deleteServer(server: ServerEntity) {
        serverDao.deleteServer(server)
        val pinned = serverDao.getPinnedServer().firstOrNull()
        if (pinned == null) {
            val first = serverDao.getAllServers().firstOrNull()?.firstOrNull()
            if (first != null) {
                serverDao.setPinned(first.id, true)
            }
        }
    }

    suspend fun setPinned(serverId: Long, isPinned: Boolean) {
        serverDao.setPinned(serverId, isPinned)
    }

    suspend fun updateLastPlayed(serverId: Long) {
        serverDao.updateLastPlayed(serverId, System.currentTimeMillis())
    }

    suspend fun refreshServerStatus(server: ServerEntity) {
        val queryInfo = SampQueryClient.queryServer(server.ip, server.port)
        if (queryInfo != null) {
            serverDao.updateQueryInfo(
                serverId = server.id,
                players = queryInfo.players,
                maxPlayers = queryInfo.maxPlayers,
                ping = queryInfo.pingMs,
                gamemode = queryInfo.gamemode
            )
            if (server.name.isBlank() || server.name == server.ip) {
                serverDao.updateServer(server.copy(name = queryInfo.serverName))
            }
        }
    }

    fun applyServerConfigToSettingsIni(ip: String, port: Int, nickname: String, password: String = "") {
        val targetFiles = listOfNotNull(
            context.getExternalFilesDir(null)?.let { File(it, "SAMP/settings.ini") },
            File(context.filesDir, "SAMP/settings.ini")
        )

        val isDefaultHost = ip.isBlank() || 
                ip.equals("Play.Gta-Sa.ir", ignoreCase = true) || 
                ip == "185.204.170.199" || 
                ip == "217.18.90.148"

        for (file in targetFiles) {
            try {
                file.parentFile?.let {
                    if (!it.exists()) it.mkdirs()
                }
                if (!file.exists()) {
                    file.createNewFile()
                }
                val wini = Wini(file)
                wini.put("client", "version", Config.CLIENT_VERSION_NAME)
                if (nickname.isNotBlank()) {
                    wini.put("client", "name", nickname)
                }

                if (isDefaultHost) {
                    // Keep default host and port encrypted in native binary memory, removed from settings.ini
                    wini.get("client")?.remove("host")
                    wini.get("client")?.remove("port")
                } else {
                    wini.put("client", "host", ip)
                    wini.put("client", "port", port.toString())
                }

                if (password.isNotBlank()) {
                    wini.put("client", "password", password)
                } else {
                    wini.put("client", "password", "")
                }
                wini.store()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
