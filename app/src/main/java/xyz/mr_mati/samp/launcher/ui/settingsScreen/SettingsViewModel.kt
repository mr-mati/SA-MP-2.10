package xyz.mr_mati.samp.launcher.ui.settingsScreen

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.ini4j.Wini
import xyz.mr_mati.samp.launcher.util.SharedPreferenceCore
import java.io.File

data class SettingsUiState(
    val nickname: String = "Mati_Mohammadi",
    val isVoiceEnabled: Boolean = true,
    val isFastConnectEnabled: Boolean = true,
    val isFpsCounterEnabled: Boolean = true,
    val isAutoReconnectEnabled: Boolean = true,
    val isWidescreenFixEnabled: Boolean = true,
    val isStreamerMode: Boolean = false,
    val fpsLimit: Int = 60,
    val graphicQuality: String = "متوسط"
)

sealed interface SettingsUiEvent {
    data class ChangeNickname(val nickname: String) : SettingsUiEvent
    data class ToggleVoice(val enabled: Boolean) : SettingsUiEvent
    data class ToggleFastConnect(val enabled: Boolean) : SettingsUiEvent
    data class ToggleFpsCounter(val enabled: Boolean) : SettingsUiEvent
    data class ToggleAutoReconnect(val enabled: Boolean) : SettingsUiEvent
    data class ToggleWidescreenFix(val enabled: Boolean) : SettingsUiEvent
    data class ToggleStreamerMode(val enabled: Boolean) : SettingsUiEvent
    data class ChangeFpsLimit(val fps: Int) : SettingsUiEvent
    data class ChangeGraphicQuality(val quality: String) : SettingsUiEvent
    object SaveSettings : SettingsUiEvent
}

class SettingsViewModel(private val context: Context) : ViewModel() {

    private val prefCore = SharedPreferenceCore()

    var uiState by mutableStateOf(SettingsUiState())
        private set

    init {
        loadSettings()
    }

    fun loadSettings() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val prefsNick = prefCore.getString(context, "PLAYER_NICK")
                val iniNick = readNickFromIni()
                val loadedNick = when {
                    !prefsNick.isNullOrBlank() -> prefsNick
                    !iniNick.isNullOrBlank() -> iniNick
                    else -> "Mati_Mohammadi"
                }

                val fps = prefCore.getInt(context, "FPS_LIMIT", 60).let { if (it == 0) 60 else it }
                val quality = prefCore.getString(context, "GRAPHIC_QUALITY")?.ifEmpty { "متوسط" } ?: "متوسط"

                val newState = SettingsUiState(
                    nickname = loadedNick,
                    isVoiceEnabled = prefCore.getBoolean(context, "AIM"),
                    isFastConnectEnabled = prefCore.getBoolean(context, "FAST_CONNECT"),
                    isFpsCounterEnabled = prefCore.getBoolean(context, "FPS_DISPLAY"),
                    isAutoReconnectEnabled = prefCore.getBoolean(context, "AUTO_RECONNECT"),
                    isWidescreenFixEnabled = prefCore.getBoolean(context, "WIDESCREEN_FIX"),
                    isStreamerMode = prefCore.getBoolean(context, "STREAMER_MODE"),
                    fpsLimit = fps,
                    graphicQuality = quality
                )
                withContext(Dispatchers.Main) {
                    uiState = newState
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    uiState = SettingsUiState(nickname = "Mati_Mohammadi")
                }
            }
        }
    }

    fun onEvent(event: SettingsUiEvent) {
        when (event) {
            is SettingsUiEvent.ChangeNickname -> {
                uiState = uiState.copy(nickname = event.nickname)
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        prefCore.setString(context, "PLAYER_NICK", event.nickname)
                        saveNickToIni(event.nickname)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            is SettingsUiEvent.ToggleVoice -> {
                uiState = uiState.copy(isVoiceEnabled = event.enabled)
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        prefCore.setBoolean(context, "AIM", event.enabled)
                        saveIniKey("gui", "autoaim", if (event.enabled) "1" else "0")
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            is SettingsUiEvent.ToggleFastConnect -> {
                uiState = uiState.copy(isFastConnectEnabled = event.enabled)
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        prefCore.setBoolean(context, "FAST_CONNECT", event.enabled)
                        saveIniKey("gui", "fastconnect", if (event.enabled) "1" else "0")
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            is SettingsUiEvent.ToggleFpsCounter -> {
                uiState = uiState.copy(isFpsCounterEnabled = event.enabled)
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        prefCore.setBoolean(context, "FPS_DISPLAY", event.enabled)
                        saveIniKey("gui", "fps", if (event.enabled) "1" else "0")
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            is SettingsUiEvent.ToggleAutoReconnect -> {
                uiState = uiState.copy(isAutoReconnectEnabled = event.enabled)
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        prefCore.setBoolean(context, "AUTO_RECONNECT", event.enabled)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            is SettingsUiEvent.ToggleWidescreenFix -> {
                uiState = uiState.copy(isWidescreenFixEnabled = event.enabled)
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        prefCore.setBoolean(context, "WIDESCREEN_FIX", event.enabled)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            is SettingsUiEvent.ToggleStreamerMode -> {
                uiState = uiState.copy(isStreamerMode = event.enabled)
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        prefCore.setBoolean(context, "STREAMER_MODE", event.enabled)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            is SettingsUiEvent.ChangeFpsLimit -> {
                uiState = uiState.copy(fpsLimit = event.fps)
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        prefCore.setInt(context, "FPS_LIMIT", event.fps)
                        saveIniKey("gui", "FPSLimit", event.fps.toString())
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            is SettingsUiEvent.ChangeGraphicQuality -> {
                uiState = uiState.copy(graphicQuality = event.quality)
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        prefCore.setString(context, "GRAPHIC_QUALITY", event.quality)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            is SettingsUiEvent.SaveSettings -> {
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        saveNickToIni(uiState.nickname)
                        saveIniKey("gui", "FPSLimit", uiState.fpsLimit.toString())
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    private fun getSettingsFiles(): List<File> {
        val files = mutableListOf<File>()
        try {
            context.getExternalFilesDir(null)?.let {
                files.add(File(it, "SAMP/settings.ini"))
            }
            files.add(File(context.filesDir, "SAMP/settings.ini"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return files
    }

    private fun readNickFromIni(): String? {
        for (file in getSettingsFiles()) {
            try {
                if (file.exists()) {
                    val wini = Wini(file)
                    val name = wini.get("client", "name")
                    if (!name.isNullOrBlank()) return name
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return null
    }

    private fun saveNickToIni(nickname: String) {
        saveIniKey("client", "name", nickname)
    }

    private fun saveIniKey(section: String, key: String, value: String) {
        for (file in getSettingsFiles()) {
            try {
                file.parentFile?.let {
                    if (!it.exists()) it.mkdirs()
                }
                if (!file.exists()) {
                    file.createNewFile()
                }
                val wini = Wini(file)
                wini.put(section, key, value)
                wini.store()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
