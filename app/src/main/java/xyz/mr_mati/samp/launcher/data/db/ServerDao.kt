package xyz.mr_mati.samp.launcher.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ServerDao {
    @Query("SELECT * FROM servers ORDER BY isPinned DESC, lastPlayedTimestamp DESC, id DESC")
    fun getAllServers(): Flow<List<ServerEntity>>

    @Query("SELECT * FROM servers WHERE isPinned = 1 OR isDefaultPreset = 1 ORDER BY isPinned DESC, lastPlayedTimestamp DESC")
    fun getPinnedAndPresetServers(): Flow<List<ServerEntity>>

    @Query("SELECT * FROM servers WHERE isPinned = 1 LIMIT 1")
    fun getPinnedServer(): Flow<ServerEntity?>

    @Query("SELECT * FROM servers WHERE id = :id LIMIT 1")
    suspend fun getServerById(id: Long): ServerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServer(server: ServerEntity): Long

    @Update
    suspend fun updateServer(server: ServerEntity)

    @Delete
    suspend fun deleteServer(server: ServerEntity)

    @Query("UPDATE servers SET isPinned = :isPinned WHERE id = :serverId")
    suspend fun setPinned(serverId: Long, isPinned: Boolean)

    @Query("UPDATE servers SET lastPlayedTimestamp = :timestamp WHERE id = :serverId")
    suspend fun updateLastPlayed(serverId: Long, timestamp: Long)

    @Query("UPDATE servers SET cachedPlayers = :players, cachedMaxPlayers = :maxPlayers, cachedPing = :ping, cachedGamemode = :gamemode WHERE id = :serverId")
    suspend fun updateQueryInfo(serverId: Long, players: Int, maxPlayers: Int, ping: Int, gamemode: String)

    @Query("SELECT COUNT(*) FROM servers")
    suspend fun getServerCount(): Int

    @Query("DELETE FROM servers WHERE isDefaultPreset = 1 AND ip NOT IN (:activeIps)")
    suspend fun deleteStalePresetServersNotIn(activeIps: List<String>)
}
