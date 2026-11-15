package xyz.mr_mati.samp.launcher.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "servers")
data class ServerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val ip: String,
    val port: Int = 7777,
    val password: String = "",
    val customNickname: String? = null,
    val isPinned: Boolean = false,
    val isDefaultPreset: Boolean = false,
    val lastPlayedTimestamp: Long = 0L,
    val cachedPlayers: Int = 0,
    val cachedMaxPlayers: Int = 1000,
    val cachedPing: Int = 0,
    val cachedGamemode: String = ""
)
