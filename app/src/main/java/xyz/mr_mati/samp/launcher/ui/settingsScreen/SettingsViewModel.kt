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
    val selectedLanguage: String = "fa",
    val nickname: String = "NICK_NAME",
    val isVoiceEnabled: Boolean = true,
    val isFastConnectEnabled: Boolean = true,
    val isFpsCounterEnabled: Boolean = true,
    val isAutoReconnectEnabled: Boolean = true,
    val isWidescreenFixEnabled: Boolean = true,
    val isStreamerMode: Boolean = false,
    val isLowEndDevice: Boolean = false,
    val fpsLimit: Int = 60,
    val graphicQuality: String = "Medium",
    val drawDistance: Int = 1,
    val shadowQuality: Int = 1,
    val isPCMoney: Boolean = false,

    // Chat
    val chatPosX: Float = 14f,
    val chatPosY: Float = 135f,
    val chatScale: Float = 0.60f,
    val isChatBackground: Boolean = true,
    val chatFontWeight: Int = 1,

    // Voice Button
    val voicePosX: Float = 0f,
    val voicePosY: Float = -30f,
    val voiceScale: Float = 0.70f,
    val isVoiceButtonVisible: Boolean = true,

    // Passenger Button
    val passengerPosX: Float = 0f,
    val passengerPosY: Float = 0f,
    val passengerScale: Float = 0.75f,

    // Vehicle Panel
    val isVehiclePanelVisible: Boolean = true,
    val isEngineBtnVisible: Boolean = true,
    val cmdEngine: String = "/engine",
    val isLightBtnVisible: Boolean = true,
    val cmdLight: String = "/light",
    val isLockBtnVisible: Boolean = true,
    val cmdLock: String = "/key",
    val vehiclePanelPosX: Float = 0f,
    val vehiclePanelPosY: Float = 0f,
    val vehiclePanelScale: Float = 1f,

    // Custom HUD
    val isCustomHudEnabled: Boolean = true,
    val hudPosX: Float = 0f,
    val hudPosY: Float = 0f,
    val hudScale: Float = 1f,
    val hpPosX: Float = 0f,
    val hpPosY: Float = 0f,
    val hpScale: Float = 1f,
    val isHpVisible: Boolean = true,
    val shieldPosX: Float = 0f,
    val shieldPosY: Float = 0f,
    val shieldScale: Float = 1f,
    val isShieldVisible: Boolean = true,
    val breathPosX: Float = 0f,
    val breathPosY: Float = 0f,
    val breathScale: Float = 1f,
    val isBreathVisible: Boolean = true,
    val moneyPosX: Float = 0f,
    val moneyPosY: Float = 0f,
    val moneyScale: Float = 1f,
    val isMoneyVisible: Boolean = true,
    val weaponPosX: Float = 0f,
    val weaponPosY: Float = 0f,
    val weaponScale: Float = 1f,
    val isWeaponVisible: Boolean = true,
    val miniMapScale: Float = 8.5f,
    val miniMapPosX: Float = 0f,
    val miniMapPosY: Float = 0f
)

sealed interface SettingsUiEvent {
    data class ChangeLanguage(val languageCode: String) : SettingsUiEvent
    data class ChangeNickname(val nickname: String) : SettingsUiEvent
    data class ToggleVoice(val enabled: Boolean) : SettingsUiEvent
    data class ToggleFastConnect(val enabled: Boolean) : SettingsUiEvent
    data class ToggleFpsCounter(val enabled: Boolean) : SettingsUiEvent
    data class ToggleAutoReconnect(val enabled: Boolean) : SettingsUiEvent
    data class ToggleWidescreenFix(val enabled: Boolean) : SettingsUiEvent
    data class ToggleStreamerMode(val enabled: Boolean) : SettingsUiEvent
    data class ChangeFpsLimit(val fps: Int) : SettingsUiEvent
    data class ChangeGraphicQuality(val quality: String) : SettingsUiEvent
    data class ChangeDrawDistance(val distance: Int) : SettingsUiEvent
    data class ChangeShadowQuality(val quality: Int) : SettingsUiEvent
    data class TogglePCMoney(val enabled: Boolean) : SettingsUiEvent

    // Chat
    data class UpdateChatPos(val x: Float, val y: Float) : SettingsUiEvent
    data class UpdateChatScale(val scale: Float) : SettingsUiEvent
    data class ToggleChatBg(val enabled: Boolean) : SettingsUiEvent
    data class ChangeChatFontWeight(val weight: Int) : SettingsUiEvent

    // Voice
    data class UpdateVoicePos(val x: Float, val y: Float) : SettingsUiEvent
    data class UpdateVoiceScale(val scale: Float) : SettingsUiEvent
    data class ToggleVoiceBtn(val visible: Boolean) : SettingsUiEvent

    // HUD
    data class ToggleCustomHud(val enabled: Boolean) : SettingsUiEvent
    data class UpdateHudPos(val x: Float, val y: Float) : SettingsUiEvent
    data class UpdateHudScale(val scale: Float) : SettingsUiEvent
    data class UpdateHpPos(val x: Float, val y: Float) : SettingsUiEvent
    data class UpdateHpScale(val scale: Float) : SettingsUiEvent
    data class ToggleHp(val visible: Boolean) : SettingsUiEvent
    data class UpdateShieldPos(val x: Float, val y: Float) : SettingsUiEvent
    data class UpdateShieldScale(val scale: Float) : SettingsUiEvent
    data class ToggleShield(val visible: Boolean) : SettingsUiEvent
    data class UpdateMoneyPos(val x: Float, val y: Float) : SettingsUiEvent
    data class UpdateMoneyScale(val scale: Float) : SettingsUiEvent
    data class ToggleMoney(val visible: Boolean) : SettingsUiEvent
    data class UpdateWeaponPos(val x: Float, val y: Float) : SettingsUiEvent
    data class UpdateWeaponScale(val scale: Float) : SettingsUiEvent
    data class ToggleWeapon(val visible: Boolean) : SettingsUiEvent
    data class UpdateMiniMapScale(val scale: Float) : SettingsUiEvent
    data class UpdateMiniMapPos(val x: Float, val y: Float) : SettingsUiEvent
    object ResetHudPositions : SettingsUiEvent

    // Vehicle Panel
    data class ToggleVehiclePanel(val enabled: Boolean) : SettingsUiEvent
    data class ToggleEngineBtn(val enabled: Boolean) : SettingsUiEvent
    data class ToggleLightBtn(val enabled: Boolean) : SettingsUiEvent
    data class ToggleLockBtn(val enabled: Boolean) : SettingsUiEvent
    data class UpdatePassengerScale(val scale: Float) : SettingsUiEvent
    data class UpdatePassengerPos(val x: Float, val y: Float) : SettingsUiEvent
    data class UpdateVehiclePanelScale(val scale: Float) : SettingsUiEvent
    data class UpdateVehiclePanelPos(val x: Float, val y: Float) : SettingsUiEvent

    data class UploadCrashLog(val context: Context, val onResult: (Boolean, String) -> Unit) : SettingsUiEvent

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

                val isLowEnd = checkIsLowEndDevice(context)
                var fps = prefCore.getInt(context, "FPS_LIMIT", if (isLowEnd) 30 else 60).let { if (it == 0) (if (isLowEnd) 30 else 60) else it }
                if (fps > 60) fps = 60
                if (isLowEnd) fps = 30

                val quality = prefCore.getString(context, "GRAPHIC_QUALITY")?.ifEmpty { "Medium" } ?: "Medium"

                val loadedLang = xyz.mr_mati.samp.launcher.util.LanguageManager.getSavedLanguage(context) ?: "fa"

                var state = SettingsUiState(
                    selectedLanguage = loadedLang,
                    nickname = loadedNick,
                    isVoiceEnabled = prefCore.getBoolean(context, "AIM"),
                    isFastConnectEnabled = prefCore.getBoolean(context, "FAST_CONNECT"),
                    isFpsCounterEnabled = prefCore.getBoolean(context, "FPS_DISPLAY"),
                    isAutoReconnectEnabled = prefCore.getBoolean(context, "AUTO_RECONNECT"),
                    isWidescreenFixEnabled = prefCore.getBoolean(context, "WIDESCREEN_FIX"),
                    isStreamerMode = prefCore.getBoolean(context, "STREAMER_MODE"),
                    isLowEndDevice = isLowEnd,
                    fpsLimit = fps,
                    graphicQuality = quality
                )

                // Read full INI settings if present
                val file = getPrimaryIniFile()
                if (file != null && file.exists()) {
                    val wini = Wini(file)
                    val hud = wini.get("hud")
                    val vehicle = wini.get("vehicle")
                    val customHud = wini.get("custom_hud")
                    val gui = wini.get("gui")

                    state = state.copy(
                        chatPosX = hud?.get("chat_pos_x")?.toFloatOrNull() ?: state.chatPosX,
                        chatPosY = hud?.get("chat_pos_y")?.toFloatOrNull() ?: state.chatPosY,
                        chatScale = hud?.get("chat_scale")?.toFloatOrNull() ?: state.chatScale,
                        isChatBackground = hud?.get("chat_background")?.toBooleanStrictOrNull() ?: state.isChatBackground,
                        chatFontWeight = hud?.get("chat_font_weight")?.toIntOrNull() ?: state.chatFontWeight,

                        voicePosX = hud?.get("voice_pos_x")?.toFloatOrNull() ?: state.voicePosX,
                        voicePosY = hud?.get("voice_pos_y")?.toFloatOrNull() ?: state.voicePosY,
                        voiceScale = hud?.get("voice_scale")?.toFloatOrNull() ?: state.voiceScale,
                        isVoiceButtonVisible = hud?.get("voice_button_visible")?.toBooleanStrictOrNull() ?: state.isVoiceButtonVisible,

                        passengerPosX = hud?.get("passenger_pos_x")?.toFloatOrNull() ?: state.passengerPosX,
                        passengerPosY = hud?.get("passenger_pos_y")?.toFloatOrNull() ?: state.passengerPosY,
                        passengerScale = hud?.get("passenger_scale")?.toFloatOrNull() ?: state.passengerScale,

                        isFpsCounterEnabled = hud?.get("fps_counter")?.toBooleanStrictOrNull() ?: state.isFpsCounterEnabled,
                        isPCMoney = hud?.get("pc_money")?.toBooleanStrictOrNull() ?: state.isPCMoney,
                        miniMapScale = hud?.get("minimap_scale")?.toFloatOrNull() ?: state.miniMapScale,
                miniMapPosX = hud?.get("minimap_pos_x")?.toFloatOrNull() ?: state.miniMapPosX,
                miniMapPosY = hud?.get("minimap_pos_y")?.toFloatOrNull() ?: state.miniMapPosY,

                        isVehiclePanelVisible = vehicle?.get("vehicle_panel_visible")?.toBooleanStrictOrNull() ?: state.isVehiclePanelVisible,
                        isEngineBtnVisible = vehicle?.get("engine_btn_visible")?.toBooleanStrictOrNull() ?: state.isEngineBtnVisible,
                        cmdEngine = vehicle?.get("cmd_engine") ?: state.cmdEngine,
                        isLightBtnVisible = vehicle?.get("light_btn_visible")?.toBooleanStrictOrNull() ?: state.isLightBtnVisible,
                        cmdLight = vehicle?.get("cmd_light") ?: state.cmdLight,
                        isLockBtnVisible = vehicle?.get("lock_btn_visible")?.toBooleanStrictOrNull() ?: state.isLockBtnVisible,
                        cmdLock = vehicle?.get("cmd_lock") ?: state.cmdLock,
                        vehiclePanelPosX = vehicle?.get("panel_pos_x")?.toFloatOrNull() ?: state.vehiclePanelPosX,
                        vehiclePanelPosY = vehicle?.get("panel_pos_y")?.toFloatOrNull() ?: state.vehiclePanelPosY,
                        vehiclePanelScale = vehicle?.get("panel_scale")?.toFloatOrNull() ?: state.vehiclePanelScale,

                        isCustomHudEnabled = customHud?.get("enabled")?.toBooleanStrictOrNull() ?: state.isCustomHudEnabled,
                        hudPosX = customHud?.get("pos_x")?.toFloatOrNull() ?: state.hudPosX,
                        hudPosY = customHud?.get("pos_y")?.toFloatOrNull() ?: state.hudPosY,
                        hudScale = customHud?.get("scale")?.toFloatOrNull() ?: state.hudScale,

                        hpPosX = customHud?.get("hp_pos_x")?.toFloatOrNull() ?: state.hpPosX,
                        hpPosY = customHud?.get("hp_pos_y")?.toFloatOrNull() ?: state.hpPosY,
                        hpScale = customHud?.get("hp_scale")?.toFloatOrNull() ?: state.hpScale,
                        isHpVisible = customHud?.get("hp_visible")?.toBooleanStrictOrNull() ?: state.isHpVisible,

                        shieldPosX = customHud?.get("shield_pos_x")?.toFloatOrNull() ?: state.shieldPosX,
                        shieldPosY = customHud?.get("shield_pos_y")?.toFloatOrNull() ?: state.shieldPosY,
                        shieldScale = customHud?.get("shield_scale")?.toFloatOrNull() ?: state.shieldScale,
                        isShieldVisible = customHud?.get("shield_visible")?.toBooleanStrictOrNull() ?: state.isShieldVisible,

                        breathPosX = customHud?.get("breath_pos_x")?.toFloatOrNull() ?: state.breathPosX,
                        breathPosY = customHud?.get("breath_pos_y")?.toFloatOrNull() ?: state.breathPosY,
                        breathScale = customHud?.get("breath_scale")?.toFloatOrNull() ?: state.breathScale,
                        isBreathVisible = customHud?.get("breath_visible")?.toBooleanStrictOrNull() ?: state.isBreathVisible,

                        moneyPosX = customHud?.get("money_pos_x")?.toFloatOrNull() ?: state.moneyPosX,
                        moneyPosY = customHud?.get("money_pos_y")?.toFloatOrNull() ?: state.moneyPosY,
                        moneyScale = customHud?.get("money_scale")?.toFloatOrNull() ?: state.moneyScale,
                        isMoneyVisible = customHud?.get("money_visible")?.toBooleanStrictOrNull() ?: state.isMoneyVisible,

                        weaponPosX = customHud?.get("weapon_pos_x")?.toFloatOrNull() ?: state.weaponPosX,
                        weaponPosY = customHud?.get("weapon_pos_y")?.toFloatOrNull() ?: state.weaponPosY,
                        weaponScale = customHud?.get("weapon_scale")?.toFloatOrNull() ?: state.weaponScale,
                        isWeaponVisible = customHud?.get("weapon_visible")?.toBooleanStrictOrNull() ?: state.isWeaponVisible,

                        drawDistance = gui?.get("draw_distance")?.toIntOrNull() ?: state.drawDistance,
                        shadowQuality = gui?.get("shadow_quality")?.toIntOrNull() ?: state.shadowQuality
                    )
                }

                withContext(Dispatchers.Main) {
                    uiState = state
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun onEvent(event: SettingsUiEvent) {
        when (event) {
            is SettingsUiEvent.UploadCrashLog -> {
                viewModelScope.launch {
                    xyz.mr_mati.samp.launcher.util.CrashLogManager.uploadCrashReport(
                        context = event.context,
                        reportType = "manual",
                        userDetails = "ارسال دستی لاگ از تنظیمات برنامه",
                        stackTraceContent = xyz.mr_mati.samp.launcher.util.CrashLogManager.gatherFullLogContent(event.context),
                        onResult = event.onResult
                    )
                }
            }
            is SettingsUiEvent.ChangeLanguage -> {
                uiState = uiState.copy(selectedLanguage = event.languageCode)
                xyz.mr_mati.samp.launcher.util.LanguageManager.setLanguage(context, event.languageCode)
            }
            is SettingsUiEvent.ChangeNickname -> {
                uiState = uiState.copy(nickname = event.nickname)
                prefCore.setString(context, "PLAYER_NICK", event.nickname)
                saveNickToIni(event.nickname)
            }
            is SettingsUiEvent.ToggleVoice -> {
                uiState = uiState.copy(isVoiceEnabled = event.enabled)
                prefCore.setBoolean(context, "AIM", event.enabled)
                saveIniKey("gui", "autoaim", if (event.enabled) "1" else "0")
            }
            is SettingsUiEvent.ToggleFastConnect -> {
                uiState = uiState.copy(isFastConnectEnabled = event.enabled)
                prefCore.setBoolean(context, "FAST_CONNECT", event.enabled)
                saveIniKey("gui", "fastconnect", if (event.enabled) "1" else "0")
            }
            is SettingsUiEvent.ToggleFpsCounter -> {
                uiState = uiState.copy(isFpsCounterEnabled = event.enabled)
                prefCore.setBoolean(context, "FPS_DISPLAY", event.enabled)
                saveIniKey("hud", "fps_counter", event.enabled.toString())
            }
            is SettingsUiEvent.ToggleAutoReconnect -> {
                uiState = uiState.copy(isAutoReconnectEnabled = event.enabled)
                prefCore.setBoolean(context, "AUTO_RECONNECT", event.enabled)
            }
            is SettingsUiEvent.ToggleWidescreenFix -> {
                uiState = uiState.copy(isWidescreenFixEnabled = event.enabled)
                prefCore.setBoolean(context, "WIDESCREEN_FIX", event.enabled)
            }
            is SettingsUiEvent.ToggleStreamerMode -> {
                uiState = uiState.copy(isStreamerMode = event.enabled)
                prefCore.setBoolean(context, "STREAMER_MODE", event.enabled)
            }
            is SettingsUiEvent.ChangeFpsLimit -> {
                val finalFps = if (uiState.isLowEndDevice) 30 else if (event.fps > 60) 60 else event.fps
                uiState = uiState.copy(fpsLimit = finalFps)
                prefCore.setInt(context, "FPS_LIMIT", finalFps)
                saveIniKey("gui", "FPSLimit", finalFps.toString())
            }
            is SettingsUiEvent.ChangeGraphicQuality -> {
                uiState = uiState.copy(graphicQuality = event.quality)
                prefCore.setString(context, "GRAPHIC_QUALITY", event.quality)
            }
            is SettingsUiEvent.ChangeDrawDistance -> {
                uiState = uiState.copy(drawDistance = event.distance)
                saveIniKey("gui", "draw_distance", event.distance.toString())
            }
            is SettingsUiEvent.ChangeShadowQuality -> {
                uiState = uiState.copy(shadowQuality = event.quality)
                saveIniKey("gui", "shadow_quality", event.quality.toString())
            }
            is SettingsUiEvent.TogglePCMoney -> {
                uiState = uiState.copy(isPCMoney = event.enabled)
                saveIniKey("hud", "pc_money", event.enabled.toString())
            }

            // Chat
            is SettingsUiEvent.UpdateChatPos -> {
                uiState = uiState.copy(chatPosX = event.x, chatPosY = event.y)
            }
            is SettingsUiEvent.UpdateChatScale -> {
                uiState = uiState.copy(chatScale = event.scale)
            }
            is SettingsUiEvent.ToggleChatBg -> {
                uiState = uiState.copy(isChatBackground = event.enabled)
            }
            is SettingsUiEvent.ChangeChatFontWeight -> {
                uiState = uiState.copy(chatFontWeight = event.weight)
            }

            // Voice
            is SettingsUiEvent.UpdateVoicePos -> {
                uiState = uiState.copy(voicePosX = event.x, voicePosY = event.y)
            }
            is SettingsUiEvent.UpdateVoiceScale -> {
                uiState = uiState.copy(voiceScale = event.scale)
            }
            is SettingsUiEvent.ToggleVoiceBtn -> {
                uiState = uiState.copy(isVoiceButtonVisible = event.visible)
            }

            // HUD
            is SettingsUiEvent.ToggleCustomHud -> {
                uiState = uiState.copy(isCustomHudEnabled = event.enabled)
            }
            is SettingsUiEvent.UpdateHudPos -> {
                uiState = uiState.copy(hudPosX = event.x, hudPosY = event.y)
            }
            is SettingsUiEvent.UpdateHudScale -> {
                uiState = uiState.copy(hudScale = event.scale)
            }
            is SettingsUiEvent.UpdateHpPos -> {
                uiState = uiState.copy(hpPosX = event.x, hpPosY = event.y)
            }
            is SettingsUiEvent.UpdateHpScale -> {
                uiState = uiState.copy(hpScale = event.scale)
            }
            is SettingsUiEvent.ToggleHp -> {
                uiState = uiState.copy(isHpVisible = event.visible)
            }
            is SettingsUiEvent.UpdateShieldPos -> {
                uiState = uiState.copy(shieldPosX = event.x, shieldPosY = event.y)
            }
            is SettingsUiEvent.UpdateShieldScale -> {
                uiState = uiState.copy(shieldScale = event.scale)
            }
            is SettingsUiEvent.ToggleShield -> {
                uiState = uiState.copy(isShieldVisible = event.visible)
            }
            is SettingsUiEvent.UpdateMoneyPos -> {
                uiState = uiState.copy(moneyPosX = event.x, moneyPosY = event.y)
            }
            is SettingsUiEvent.UpdateMoneyScale -> {
                uiState = uiState.copy(moneyScale = event.scale)
            }
            is SettingsUiEvent.ToggleMoney -> {
                uiState = uiState.copy(isMoneyVisible = event.visible)
            }
            is SettingsUiEvent.UpdateWeaponPos -> {
                uiState = uiState.copy(weaponPosX = event.x, weaponPosY = event.y)
            }
            is SettingsUiEvent.UpdateWeaponScale -> {
                uiState = uiState.copy(weaponScale = event.scale)
            }
            is SettingsUiEvent.ToggleWeapon -> {
                uiState = uiState.copy(isWeaponVisible = event.visible)
            }
            is SettingsUiEvent.UpdateMiniMapScale -> {
                uiState = uiState.copy(miniMapScale = event.scale)
            }
            is SettingsUiEvent.UpdateMiniMapPos -> {
                uiState = uiState.copy(miniMapPosX = event.x, miniMapPosY = event.y)
            }
            is SettingsUiEvent.ResetHudPositions -> {
                uiState = uiState.copy(
                    hudPosX = 0f, hudPosY = 0f, hudScale = 1f,
                    hpPosX = 0f, hpPosY = 0f, hpScale = 1f,
                    shieldPosX = 0f, shieldPosY = 0f, shieldScale = 1f,
                    breathPosX = 0f, breathPosY = 0f, breathScale = 1f,
                    moneyPosX = 0f, moneyPosY = 0f, moneyScale = 1f,
                    weaponPosX = 0f, weaponPosY = 0f, weaponScale = 1f,
                    chatPosX = 14f, chatPosY = 135f, chatScale = 0.60f
                )
            }

            is SettingsUiEvent.ToggleVehiclePanel -> {
                uiState = uiState.copy(isVehiclePanelVisible = event.enabled)
            }
            is SettingsUiEvent.ToggleEngineBtn -> {
                uiState = uiState.copy(isEngineBtnVisible = event.enabled)
            }
            is SettingsUiEvent.ToggleLightBtn -> {
                uiState = uiState.copy(isLightBtnVisible = event.enabled)
            }
            is SettingsUiEvent.ToggleLockBtn -> {
                uiState = uiState.copy(isLockBtnVisible = event.enabled)
            }
            is SettingsUiEvent.UpdatePassengerScale -> {
                uiState = uiState.copy(passengerScale = event.scale)
            }
            is SettingsUiEvent.UpdatePassengerPos -> {
                uiState = uiState.copy(passengerPosX = event.x, passengerPosY = event.y)
            }
            is SettingsUiEvent.UpdateVehiclePanelScale -> {
                uiState = uiState.copy(vehiclePanelScale = event.scale)
            }
            is SettingsUiEvent.UpdateVehiclePanelPos -> {
                uiState = uiState.copy(vehiclePanelPosX = event.x, vehiclePanelPosY = event.y)
            }

            is SettingsUiEvent.SaveSettings -> {
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        saveFullSettingsToIni(uiState)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    private fun getPrimaryIniFile(): File? {
        val files = getSettingsFiles()
        return files.firstOrNull { it.exists() } ?: files.firstOrNull()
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

    private fun saveFullSettingsToIni(state: SettingsUiState) {
        for (file in getSettingsFiles()) {
            try {
                file.parentFile?.let {
                    if (!it.exists()) it.mkdirs()
                }
                if (!file.exists()) {
                    file.createNewFile()
                }
                val wini = Wini(file)
                wini.put("client", "name", state.nickname)

                wini.put("hud", "chat_pos_x", state.chatPosX)
                wini.put("hud", "chat_pos_y", state.chatPosY)
                wini.put("hud", "chat_scale", state.chatScale)
                wini.put("hud", "chat_background", state.isChatBackground)
                wini.put("hud", "chat_font_weight", state.chatFontWeight)

                wini.put("hud", "voice_pos_x", state.voicePosX)
                wini.put("hud", "voice_pos_y", state.voicePosY)
                wini.put("hud", "voice_scale", state.voiceScale)
                wini.put("hud", "voice_button_visible", state.isVoiceButtonVisible)

                wini.put("hud", "passenger_pos_x", state.passengerPosX)
                wini.put("hud", "passenger_pos_y", state.passengerPosY)
                wini.put("hud", "passenger_scale", state.passengerScale)

                wini.put("vehicle", "vehicle_panel_visible", state.isVehiclePanelVisible)
                wini.put("vehicle", "engine_btn_visible", state.isEngineBtnVisible)
                wini.put("vehicle", "cmd_engine", state.cmdEngine)
                wini.put("vehicle", "light_btn_visible", state.isLightBtnVisible)
                wini.put("vehicle", "cmd_light", state.cmdLight)
                wini.put("vehicle", "lock_btn_visible", state.isLockBtnVisible)
                wini.put("vehicle", "cmd_lock", state.cmdLock)
                wini.put("vehicle", "panel_pos_x", state.vehiclePanelPosX)
                wini.put("vehicle", "panel_pos_y", state.vehiclePanelPosY)
                wini.put("vehicle", "panel_scale", state.vehiclePanelScale)

                wini.put("hud", "fps_counter", state.isFpsCounterEnabled)
                wini.put("hud", "pc_money", state.isPCMoney)
                wini.put("hud", "minimap_scale", state.miniMapScale)
        wini.put("hud", "minimap_pos_x", state.miniMapPosX)
        wini.put("hud", "minimap_pos_y", state.miniMapPosY)

                wini.put("custom_hud", "enabled", state.isCustomHudEnabled)
                wini.put("custom_hud", "pos_x", state.hudPosX)
                wini.put("custom_hud", "pos_y", state.hudPosY)
                wini.put("custom_hud", "scale", state.hudScale)

                wini.put("custom_hud", "hp_pos_x", state.hpPosX)
                wini.put("custom_hud", "hp_pos_y", state.hpPosY)
                wini.put("custom_hud", "hp_scale", state.hpScale)
                wini.put("custom_hud", "hp_visible", state.isHpVisible)

                wini.put("custom_hud", "shield_pos_x", state.shieldPosX)
                wini.put("custom_hud", "shield_pos_y", state.shieldPosY)
                wini.put("custom_hud", "shield_scale", state.shieldScale)
                wini.put("custom_hud", "shield_visible", state.isShieldVisible)

                wini.put("custom_hud", "breath_pos_x", state.breathPosX)
                wini.put("custom_hud", "breath_pos_y", state.breathPosY)
                wini.put("custom_hud", "breath_scale", state.breathScale)
                wini.put("custom_hud", "breath_visible", state.isBreathVisible)

                wini.put("custom_hud", "money_pos_x", state.moneyPosX)
                wini.put("custom_hud", "money_pos_y", state.moneyPosY)
                wini.put("custom_hud", "money_scale", state.moneyScale)
                wini.put("custom_hud", "money_visible", state.isMoneyVisible)

                wini.put("custom_hud", "weapon_pos_x", state.weaponPosX)
                wini.put("custom_hud", "weapon_pos_y", state.weaponPosY)
                wini.put("custom_hud", "weapon_scale", state.weaponScale)
                wini.put("custom_hud", "weapon_visible", state.isWeaponVisible)

                wini.put("gui", "FPSLimit", state.fpsLimit)
                wini.put("gui", "draw_distance", state.drawDistance)
                wini.put("gui", "shadow_quality", state.shadowQuality)

                wini.store()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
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

    private fun checkIsLowEndDevice(context: Context): Boolean {
        return try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
            val memInfo = android.app.ActivityManager.MemoryInfo()
            am?.getMemoryInfo(memInfo)

            val totalRamGb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)
            val cpuCores = Runtime.getRuntime().availableProcessors()
            val isLowRam = am?.isLowRamDevice == true

            totalRamGb < 3.8 || cpuCores < 8 || isLowRam
        } catch (e: Exception) {
            false
        }
    }
}
