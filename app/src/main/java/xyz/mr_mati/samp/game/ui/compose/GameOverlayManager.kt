package xyz.mr_mati.samp.game.ui.compose

import android.app.Activity
import android.util.Log
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ComposeView
import xyz.mr_mati.samp.game.SAMP
import java.io.File
import org.ini4j.Wini

class GameOverlayManager(private val activity: Activity) {

    @JvmField val isVoiceActive = mutableStateOf(false)
    @JvmField val isNearVehicle = mutableStateOf(false)
    @JvmField val isInVehicle = mutableStateOf(false)
    @JvmField val isKeyboardVisible = mutableStateOf(false)
    @JvmField val isScoreboardVisible = mutableStateOf(false)
    @JvmField val isSettingsVisible = mutableStateOf(false)
    @JvmField val isMapVisible = mutableStateOf(false)
    @JvmField val isSatelliteMap = mutableStateOf(false)
    @JvmField val is3DMap = mutableStateOf(true)
    @JvmField val miniMapScale = mutableStateOf(8.5f)
    @JvmField val miniMapPosX = mutableStateOf(0f)
    @JvmField val miniMapPosY = mutableStateOf(0f)
    @JvmField val playerHeading = mutableStateOf(0f)
    @JvmField val playerX = mutableStateOf(0f)
    @JvmField val playerY = mutableStateOf(0f)
    @JvmField val targetWorldX = mutableStateOf<Float?>(null)
    @JvmField val targetWorldY = mutableStateOf<Float?>(null)
    @JvmField val isDialogVisible = mutableStateOf(false)
    @JvmField val isLoadingVisible = mutableStateOf(true)
    @JvmField val keyboardHeightDp = mutableStateOf(0f)

    @JvmField val inputText = mutableStateOf("")
    @JvmField val chatMessages = mutableStateOf(listOf<ChatMessageItem>())
    @JvmField val playersList = mutableStateOf(listOf<PlayerScoreItem>())

    @JvmField val loadingProgress = mutableStateOf(0f)
    @JvmField val loadingStatus = mutableStateOf("")

    @JvmField val currentDialogId = mutableStateOf(0)
    @JvmField val dialogStyle = mutableStateOf(0)
    @JvmField val dialogTitle = mutableStateOf("")
    @JvmField val dialogContent = mutableStateOf("")
    @JvmField val dialogLeftBtn = mutableStateOf("")
    @JvmField val dialogRightBtn = mutableStateOf("")
    @JvmField val dialogShowInput = mutableStateOf(false)
    @JvmField val dialogInputText = mutableStateOf("")
    @JvmField val dialogSelectedItem = mutableStateOf(-1)

    @JvmField val chatPosX = mutableStateOf(14f)
    @JvmField val chatPosY = mutableStateOf(135f)
    @JvmField val chatScale = mutableStateOf(0.60f)
    @JvmField val isChatBackground = mutableStateOf(true)
    @JvmField val chatFontWeight = mutableStateOf(1)

    @JvmField val sampMenuPosX = mutableStateOf(0f)
    @JvmField val sampMenuPosY = mutableStateOf(0f)
    @JvmField val sampMenuScale = mutableStateOf(0.65f)

    @JvmField val voicePosX = mutableStateOf(0f)
    @JvmField val voicePosY = mutableStateOf(-30f)
    @JvmField val voiceScale = mutableStateOf(0.70f)
    @JvmField val isVoiceButtonVisible = mutableStateOf(true)

    @JvmField val passengerPosX = mutableStateOf(0f)
    @JvmField val passengerPosY = mutableStateOf(0f)
    @JvmField val passengerScale = mutableStateOf(0.75f)

    @JvmField val isVehiclePanelVisible = mutableStateOf(true)
    @JvmField val isEngineBtnVisible = mutableStateOf(true)
    @JvmField val cmdEngine = mutableStateOf("/engine")
    @JvmField val isLightBtnVisible = mutableStateOf(true)
    @JvmField val cmdLight = mutableStateOf("/light")
    @JvmField val isLockBtnVisible = mutableStateOf(true)
    @JvmField val cmdLock = mutableStateOf("/key")
    @JvmField val vehiclePanelPosX = mutableStateOf(0f)
    @JvmField val vehiclePanelPosY = mutableStateOf(0f)
    @JvmField val vehiclePanelScale = mutableStateOf(1f)

    // Command Binder Macros
    @JvmField val userMacros = mutableStateOf<List<xyz.mr_mati.samp.launcher.util.MacroItem>>(emptyList())
    @JvmField val isMacrosBarVisible = mutableStateOf(true)

    // System & Performance Settings
    @JvmField val isFpsCounter = mutableStateOf(true)
    @JvmField val isPCMoney = mutableStateOf(false)
    @JvmField val fpsLimit = mutableStateOf(60) // 30, 60, 90
    @JvmField val drawDistance = mutableStateOf(1) // 0=Low, 1=Medium, 2=High
    @JvmField val shadowQuality = mutableStateOf(1) // 0=Off, 1=Medium, 2=High

    // Custom HUD States
    @JvmField val isCustomHudEnabled = mutableStateOf(true)
    @JvmField val isGameHudVisible = mutableStateOf(true)
    @JvmField val playerHealth = mutableStateOf(100f)
    @JvmField val playerMaxHealth = mutableStateOf(100f)
    @JvmField val playerArmour = mutableStateOf(0f)
    @JvmField val playerBreath = mutableStateOf(100f)
    @JvmField val playerMoney = mutableStateOf(0)
    @JvmField val playerWeaponId = mutableStateOf(0)
    @JvmField val playerAmmo = mutableStateOf(0)
    @JvmField val playerInClip = mutableStateOf(0)
    @JvmField val hudPosX = mutableStateOf(0f)
    @JvmField val hudPosY = mutableStateOf(0f)
    @JvmField val hudScale = mutableStateOf(1f)

    // Individual Item Positions & Visibilities
    @JvmField val hpPosX = mutableStateOf(0f)
    @JvmField val hpPosY = mutableStateOf(0f)
    @JvmField val hpScale = mutableStateOf(1f)
    @JvmField val isHpVisible = mutableStateOf(true)

    @JvmField val shieldPosX = mutableStateOf(0f)
    @JvmField val shieldPosY = mutableStateOf(0f)
    @JvmField val shieldScale = mutableStateOf(1f)
    @JvmField val isShieldVisible = mutableStateOf(true)

    @JvmField val breathPosX = mutableStateOf(0f)
    @JvmField val breathPosY = mutableStateOf(0f)
    @JvmField val breathScale = mutableStateOf(1f)
    @JvmField val isBreathVisible = mutableStateOf(true)

    @JvmField val moneyPosX = mutableStateOf(0f)
    @JvmField val moneyPosY = mutableStateOf(0f)
    @JvmField val moneyScale = mutableStateOf(1f)
    @JvmField val isMoneyVisible = mutableStateOf(true)

    @JvmField val weaponPosX = mutableStateOf(0f)
    @JvmField val weaponPosY = mutableStateOf(0f)
    @JvmField val weaponScale = mutableStateOf(1f)
    @JvmField val isWeaponVisible = mutableStateOf(true)

    private var nextChatMessageId = 100L

    private val composeView: ComposeView = ComposeView(activity)

    private val historyList = mutableListOf<String>()
    private var historyIndex = -1

    init {
        loadSettings()

        val layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        activity.addContentView(composeView, layoutParams)

        composeView.setContent {
            GameControlsContent(
                isKeyboardVisible = isKeyboardVisible,
                isScoreboardVisible = isScoreboardVisible,
                isSettingsVisible = isSettingsVisible,
                isMapVisible = isMapVisible,
                isSatelliteMap = isSatelliteMap,
                is3DMap = is3DMap,
                miniMapScale = miniMapScale,
                miniMapPosX = miniMapPosX,
                miniMapPosY = miniMapPosY,
                playerHeading = playerHeading,
                isDialogVisible = isDialogVisible,
                playerX = playerX,
                playerY = playerY,
                isLoadingVisible = isLoadingVisible,
                inputText = inputText,
                chatMessages = chatMessages,
                playersList = playersList,
                userMacros = userMacros,
                loadingProgress = loadingProgress,
                loadingStatus = loadingStatus,
                dialogTitle = dialogTitle,
                dialogContent = dialogContent,
                dialogLeftBtn = dialogLeftBtn,
                dialogRightBtn = dialogRightBtn,
                dialogShowInput = dialogShowInput,
                dialogStyle = dialogStyle,
                dialogInputText = dialogInputText,
                dialogSelectedItem = dialogSelectedItem,
                chatPosX = chatPosX,
                chatPosY = chatPosY,
                chatScale = chatScale,
                isChatBackground = isChatBackground,
                chatFontWeight = chatFontWeight,
                sampMenuPosX = sampMenuPosX,
                sampMenuPosY = sampMenuPosY,
                sampMenuScale = sampMenuScale,
                voicePosX = voicePosX,
                voicePosY = voicePosY,
                voiceScale = voiceScale,
                isVoiceButtonVisible = isVoiceButtonVisible,
                passengerPosX = passengerPosX,
                passengerPosY = passengerPosY,
                passengerScale = passengerScale,
                isVehiclePanelVisible = isVehiclePanelVisible,
                isEngineBtnVisible = isEngineBtnVisible,
                cmdEngine = cmdEngine,
                isLightBtnVisible = isLightBtnVisible,
                cmdLight = cmdLight,
                isLockBtnVisible = isLockBtnVisible,
                cmdLock = cmdLock,
                vehiclePanelPosX = vehiclePanelPosX,
                vehiclePanelPosY = vehiclePanelPosY,
                vehiclePanelScale = vehiclePanelScale,
                isFpsCounter = isFpsCounter,
                isPCMoney = isPCMoney,
                fpsLimit = fpsLimit,
                drawDistance = drawDistance,
                shadowQuality = shadowQuality,
                isCustomHudEnabled = isCustomHudEnabled,
                isGameHudVisible = isGameHudVisible,
                playerHealth = playerHealth,
                playerMaxHealth = playerMaxHealth,
                playerArmour = playerArmour,
                playerBreath = playerBreath,
                playerMoney = playerMoney,
                playerWeaponId = playerWeaponId,
                playerAmmo = playerAmmo,
                playerInClip = playerInClip,
                hudPosX = hudPosX,
                hudPosY = hudPosY,
                hudScale = hudScale,
                hpPosX = hpPosX,
                hpPosY = hpPosY,
                hpScale = hpScale,
                isHpVisible = isHpVisible,
                shieldPosX = shieldPosX,
                shieldPosY = shieldPosY,
                shieldScale = shieldScale,
                isShieldVisible = isShieldVisible,
                breathPosX = breathPosX,
                breathPosY = breathPosY,
                breathScale = breathScale,
                isBreathVisible = isBreathVisible,
                moneyPosX = moneyPosX,
                moneyPosY = moneyPosY,
                moneyScale = moneyScale,
                isMoneyVisible = isMoneyVisible,
                weaponPosX = weaponPosX,
                weaponPosY = weaponPosY,
                weaponScale = weaponScale,
                isWeaponVisible = isWeaponVisible,
                isVoiceActive = isVoiceActive,
                isNearVehicle = isNearVehicle,
                isInVehicle = isInVehicle,
                onVoiceRecording = { active ->
                    isVoiceActive.value = active
                    val samp = SAMP.getInstance()
                    if (samp != null) {
                        if (active) {
                            samp.checkAndRequestAudioPermission()
                        }
                        samp.setVoiceRecording(active)
                    }
                },
                onPassengerEnter = {
                    val samp = SAMP.getInstance()
                    samp?.sendPassengerEnter()
                },
                onKeyPress = { keyId ->
                    val samp = SAMP.getInstance()
                    samp?.sendKeyPress(keyId)
                },
                onSendMessage = { text ->
                    if (text.isNotBlank()) {
                        historyList.remove(text)
                        historyList.add(0, text)
                        if (historyList.size > 20) {
                            historyList.removeAt(historyList.size - 1)
                        }
                        historyIndex = -1
                    }
                    val samp = SAMP.getInstance()
                    samp?.OnInputEnd(text)
                },
                onHistoryPrev = {
                    if (historyList.isNotEmpty()) {
                        if (historyIndex < historyList.size - 1) {
                            historyIndex++
                        }
                        inputText.value = historyList[historyIndex]
                    }
                },
                onHistoryNext = {
                    if (historyIndex > 0) {
                        historyIndex--
                        inputText.value = historyList[historyIndex]
                    } else if (historyIndex == 0) {
                        historyIndex = -1
                        inputText.value = ""
                    }
                },
                onSlashClick = {
                    if (!inputText.value.startsWith("/")) {
                        inputText.value = "/" + inputText.value
                    }
                },
                onDialogResponse = { buttonId ->
                    val samp = SAMP.getInstance()
                    samp?.sendDialogResponseCompose(
                        currentDialogId.value,
                        buttonId,
                        dialogSelectedItem.value,
                        dialogInputText.value
                    )
                    isDialogVisible.value = false
                }
            )
        }
    }

    fun showDialog(dialogId: Int, dialogTypeId: Int, caption: String, content: String, leftBtnText: String, rightBtnText: String) {
        currentDialogId.value = dialogId
        dialogStyle.value = dialogTypeId
        dialogTitle.value = caption
        dialogContent.value = content
        dialogLeftBtn.value = leftBtnText
        dialogRightBtn.value = rightBtnText
        dialogShowInput.value = (dialogTypeId == 1 || dialogTypeId == 3)
        dialogInputText.value = ""
        dialogSelectedItem.value = if (dialogTypeId == 2 || dialogTypeId == 4 || dialogTypeId == 5) 0 else -1
        isDialogVisible.value = true
        isLoadingVisible.value = false
    }

    fun loadSettings() {
        try {
            val storageDir = SAMP.getGameStorageDir(activity)
            val settingsFile = File(storageDir, "SAMP/settings.ini")
            if (settingsFile.exists()) {
                val wini = Wini(settingsFile)
                val hud = wini.get("hud")
                if (hud != null) {
                    hud.get("chat_pos_x")?.toFloatOrNull()?.let { chatPosX.value = it }
                    hud.get("chat_pos_y")?.toFloatOrNull()?.let { chatPosY.value = it }
                    hud.get("chat_scale")?.toFloatOrNull()?.let { if (it > 0.2f) chatScale.value = it }
                    hud.get("chat_background")?.toBooleanStrictOrNull()?.let { isChatBackground.value = it }
                    hud.get("chat_font_weight")?.toIntOrNull()?.let { chatFontWeight.value = it }
                    hud.get("is_satellite_map")?.toBooleanStrictOrNull()?.let { isSatelliteMap.value = it }
                    hud.get("is_3d_map")?.toBooleanStrictOrNull()?.let { is3DMap.value = it }
                    hud.get("minimap_scale")?.toFloatOrNull()?.let { if (it in 3.0f..15.0f) miniMapScale.value = it }
  hud.get("minimap_pos_x")?.toFloatOrNull()?.let { miniMapPosX.value = it }
  hud.get("minimap_pos_y")?.toFloatOrNull()?.let { miniMapPosY.value = it }

                    hud.get("samp_menu_pos_x")?.toFloatOrNull()?.let { sampMenuPosX.value = it }
                    hud.get("samp_menu_pos_y")?.toFloatOrNull()?.let { sampMenuPosY.value = it }
                    hud.get("samp_menu_scale")?.toFloatOrNull()?.let { if (it > 0.2f) sampMenuScale.value = it }

                    hud.get("voice_pos_x")?.toFloatOrNull()?.let { voicePosX.value = it }
                    hud.get("voice_pos_y")?.toFloatOrNull()?.let { voicePosY.value = it }
                    hud.get("voice_scale")?.toFloatOrNull()?.let { if (it > 0.2f) voiceScale.value = it }
                    hud.get("voice_button_visible")?.toBooleanStrictOrNull()?.let { isVoiceButtonVisible.value = it }

                    hud.get("passenger_pos_x")?.toFloatOrNull()?.let { passengerPosX.value = it }
                    hud.get("passenger_pos_y")?.toFloatOrNull()?.let { passengerPosY.value = it }
                    hud.get("passenger_scale")?.toFloatOrNull()?.let { if (it > 0.2f) passengerScale.value = it }

                    hud.get("fps_counter")?.toBooleanStrictOrNull()?.let { isFpsCounter.value = it }
                    hud.get("pc_money")?.toBooleanStrictOrNull()?.let { isPCMoney.value = it }
                }

                val vehicle = wini.get("vehicle")
                if (vehicle != null) {
                    vehicle.get("vehicle_panel_visible")?.toBooleanStrictOrNull()?.let { isVehiclePanelVisible.value = it }
                    vehicle.get("engine_btn_visible")?.toBooleanStrictOrNull()?.let { isEngineBtnVisible.value = it }
                    vehicle.get("cmd_engine")?.takeIf { it.isNotBlank() }?.let { cmdEngine.value = it }

                    vehicle.get("light_btn_visible")?.toBooleanStrictOrNull()?.let { isLightBtnVisible.value = it }
                    vehicle.get("cmd_light")?.takeIf { it.isNotBlank() }?.let { cmdLight.value = it }

                    vehicle.get("lock_btn_visible")?.toBooleanStrictOrNull()?.let { isLockBtnVisible.value = it }
                    vehicle.get("cmd_lock")?.takeIf { it.isNotBlank() }?.let { cmdLock.value = it }

                    vehicle.get("panel_pos_x")?.toFloatOrNull()?.let { vehiclePanelPosX.value = it }
                    vehicle.get("panel_pos_y")?.toFloatOrNull()?.let { vehiclePanelPosY.value = it }
                    vehicle.get("panel_scale")?.toFloatOrNull()?.let { if (it > 0.2f) vehiclePanelScale.value = it }
                }

                val gui = wini.get("gui")
                if (gui != null) {
                    gui.get("FPSLimit")?.toIntOrNull()?.let { fpsLimit.value = it }
                    gui.get("draw_distance")?.toIntOrNull()?.let { drawDistance.value = it }
                    gui.get("shadow_quality")?.toIntOrNull()?.let { shadowQuality.value = it }
                }
                val customHud = wini.get("custom_hud")
                if (customHud != null) {
                    customHud.get("enabled")?.toBooleanStrictOrNull()?.let { isCustomHudEnabled.value = it }
                    customHud.get("pos_x")?.toFloatOrNull()?.let { hudPosX.value = it }
                    customHud.get("pos_y")?.toFloatOrNull()?.let { hudPosY.value = it }
                    customHud.get("scale")?.toFloatOrNull()?.let { if (it > 0.2f) hudScale.value = it }

                    customHud.get("hp_pos_x")?.toFloatOrNull()?.let { hpPosX.value = it }
                    customHud.get("hp_pos_y")?.toFloatOrNull()?.let { hpPosY.value = it }
                    customHud.get("hp_scale")?.toFloatOrNull()?.let { if (it > 0.2f) hpScale.value = it }
                    customHud.get("hp_visible")?.toBooleanStrictOrNull()?.let { isHpVisible.value = it }

                    customHud.get("shield_pos_x")?.toFloatOrNull()?.let { shieldPosX.value = it }
                    customHud.get("shield_pos_y")?.toFloatOrNull()?.let { shieldPosY.value = it }
                    customHud.get("shield_scale")?.toFloatOrNull()?.let { if (it > 0.2f) shieldScale.value = it }
                    customHud.get("shield_visible")?.toBooleanStrictOrNull()?.let { isShieldVisible.value = it }

                    customHud.get("breath_pos_x")?.toFloatOrNull()?.let { breathPosX.value = it }
                    customHud.get("breath_pos_y")?.toFloatOrNull()?.let { breathPosY.value = it }
                    customHud.get("breath_scale")?.toFloatOrNull()?.let { if (it > 0.2f) breathScale.value = it }
                    customHud.get("breath_visible")?.toBooleanStrictOrNull()?.let { isBreathVisible.value = it }

                    customHud.get("money_pos_x")?.toFloatOrNull()?.let { moneyPosX.value = it }
                    customHud.get("money_pos_y")?.toFloatOrNull()?.let { moneyPosY.value = it }
                    customHud.get("money_scale")?.toFloatOrNull()?.let { if (it > 0.2f) moneyScale.value = it }
                    customHud.get("money_visible")?.toBooleanStrictOrNull()?.let { isMoneyVisible.value = it }

                    customHud.get("weapon_pos_x")?.toFloatOrNull()?.let { weaponPosX.value = it }
                    customHud.get("weapon_pos_y")?.toFloatOrNull()?.let { weaponPosY.value = it }
                    customHud.get("weapon_scale")?.toFloatOrNull()?.let { if (it > 0.2f) weaponScale.value = it }
                    customHud.get("weapon_visible")?.toBooleanStrictOrNull()?.let { isWeaponVisible.value = it }
                }
                SAMP.getInstance()?.setCustomHudEnabled(isCustomHudEnabled.value)
            }
        } catch (e: Exception) {
            Log.e("GameOverlayManager", "loadSettings error: " + e.message)
        }
    }

    fun saveSettings() {
        try {
            val storageDir = SAMP.getGameStorageDir(activity)
            val gtaDir = File(storageDir, "SAMP")
            if (!gtaDir.exists()) gtaDir.mkdirs()
            val settingsFile = File(gtaDir, "settings.ini")
            if (!settingsFile.exists()) settingsFile.createNewFile()

            val wini = Wini(settingsFile)
            wini.put("hud", "chat_pos_x", chatPosX.value)
            wini.put("hud", "chat_pos_y", chatPosY.value)
            wini.put("hud", "chat_scale", chatScale.value)
            wini.put("hud", "chat_background", isChatBackground.value)
            wini.put("hud", "chat_font_weight", chatFontWeight.value)
            wini.put("hud", "is_satellite_map", isSatelliteMap.value)
            wini.put("hud", "is_3d_map", is3DMap.value)
            wini.put("hud", "minimap_scale", miniMapScale.value)
            wini.put("hud", "minimap_pos_x", miniMapPosX.value)
            wini.put("hud", "minimap_pos_y", miniMapPosY.value)

            wini.put("hud", "samp_menu_pos_x", sampMenuPosX.value)
            wini.put("hud", "samp_menu_pos_y", sampMenuPosY.value)
            wini.put("hud", "samp_menu_scale", sampMenuScale.value)

            wini.put("hud", "voice_pos_x", voicePosX.value)
            wini.put("hud", "voice_pos_y", voicePosY.value)
            wini.put("hud", "voice_scale", voiceScale.value)
            wini.put("hud", "voice_button_visible", isVoiceButtonVisible.value)

            wini.put("hud", "passenger_pos_x", passengerPosX.value)
            wini.put("hud", "passenger_pos_y", passengerPosY.value)
            wini.put("hud", "passenger_scale", passengerScale.value)

            wini.put("vehicle", "vehicle_panel_visible", isVehiclePanelVisible.value)
            wini.put("vehicle", "engine_btn_visible", isEngineBtnVisible.value)
            wini.put("vehicle", "cmd_engine", cmdEngine.value)
            wini.put("vehicle", "light_btn_visible", isLightBtnVisible.value)
            wini.put("vehicle", "cmd_light", cmdLight.value)
            wini.put("vehicle", "lock_btn_visible", isLockBtnVisible.value)
            wini.put("vehicle", "cmd_lock", cmdLock.value)
            wini.put("vehicle", "panel_pos_x", vehiclePanelPosX.value)
            wini.put("vehicle", "panel_pos_y", vehiclePanelPosY.value)
            wini.put("vehicle", "panel_scale", vehiclePanelScale.value)

            wini.put("hud", "fps_counter", isFpsCounter.value)
            wini.put("hud", "pc_money", isPCMoney.value)

            wini.put("custom_hud", "enabled", isCustomHudEnabled.value)
            wini.put("custom_hud", "pos_x", hudPosX.value)
            wini.put("custom_hud", "pos_y", hudPosY.value)
            wini.put("custom_hud", "scale", hudScale.value)

            wini.put("custom_hud", "hp_pos_x", hpPosX.value)
            wini.put("custom_hud", "hp_pos_y", hpPosY.value)
            wini.put("custom_hud", "hp_scale", hpScale.value)
            wini.put("custom_hud", "hp_visible", isHpVisible.value)

            wini.put("custom_hud", "shield_pos_x", shieldPosX.value)
            wini.put("custom_hud", "shield_pos_y", shieldPosY.value)
            wini.put("custom_hud", "shield_scale", shieldScale.value)
            wini.put("custom_hud", "shield_visible", isShieldVisible.value)

            wini.put("custom_hud", "breath_pos_x", breathPosX.value)
            wini.put("custom_hud", "breath_pos_y", breathPosY.value)
            wini.put("custom_hud", "breath_scale", breathScale.value)
            wini.put("custom_hud", "breath_visible", isBreathVisible.value)

            wini.put("custom_hud", "money_pos_x", moneyPosX.value)
            wini.put("custom_hud", "money_pos_y", moneyPosY.value)
            wini.put("custom_hud", "money_scale", moneyScale.value)
            wini.put("custom_hud", "money_visible", isMoneyVisible.value)

            wini.put("custom_hud", "weapon_pos_x", weaponPosX.value)
            wini.put("custom_hud", "weapon_pos_y", weaponPosY.value)
            wini.put("custom_hud", "weapon_scale", weaponScale.value)
            wini.put("custom_hud", "weapon_visible", isWeaponVisible.value)

            wini.put("gui", "FPSLimit", fpsLimit.value)
            wini.put("gui", "draw_distance", drawDistance.value)
            wini.put("gui", "shadow_quality", shadowQuality.value)

            wini.store()

            val samp = SAMP.getInstance()
            samp?.reloadSettings()
            samp?.setCustomHudEnabled(isCustomHudEnabled.value)
        } catch (e: Exception) {
            Log.e("GameOverlayManager", "saveSettings error: " + e.message)
        }
    }

    init {
        try {
            userMacros.value = xyz.mr_mati.samp.launcher.util.MacroManager.getMacros(activity)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun addMacro(label: String, command: String) {
        val newItem = xyz.mr_mati.samp.launcher.util.MacroItem(id = System.currentTimeMillis().toString(), label = label, command = command)
        val updated = userMacros.value + newItem
        userMacros.value = updated
        xyz.mr_mati.samp.launcher.util.MacroManager.saveMacros(activity, updated)
    }

    fun removeMacro(macroId: String) {
        val updated = userMacros.value.filter { it.id != macroId }
        userMacros.value = updated
        xyz.mr_mati.samp.launcher.util.MacroManager.saveMacros(activity, updated)
    }

    fun addChatMessage(id: Long, sender: String?, message: String) {
        val uniqueId = System.currentTimeMillis() * 1000L + (nextChatMessageId++ % 1000L)
        val newMsg = ChatMessageItem(id = uniqueId, sender = sender, message = message)
        chatMessages.value = chatMessages.value + newMsg
    }

    fun setNearVehicle(near: Boolean) {
        isNearVehicle.value = near
    }

    fun setInVehicle(inVeh: Boolean) {
        isInVehicle.value = inVeh
    }

    private var lastPosUpdateTimestamp = 0L

    fun updatePlayerStats(health: Float, maxHealth: Float, armour: Float, breath: Float, money: Int, weaponId: Int, ammo: Int, inClip: Int, isHudVisible: Boolean, posX: Float, posY: Float) {
        if (playerHealth.value != health) playerHealth.value = health
        val computedMaxHp = if (maxHealth > 0f) maxHealth else 100f
        if (playerMaxHealth.value != computedMaxHp) playerMaxHealth.value = computedMaxHp
        if (playerArmour.value != armour) playerArmour.value = armour
        if (playerBreath.value != breath) playerBreath.value = breath
        if (playerMoney.value != money) playerMoney.value = money
        if (playerWeaponId.value != weaponId) playerWeaponId.value = weaponId
        if (playerAmmo.value != ammo) playerAmmo.value = ammo
        if (playerInClip.value != inClip) playerInClip.value = inClip
        if (isGameHudVisible.value != isHudVisible) isGameHudVisible.value = isHudVisible

        val now = System.currentTimeMillis()
        if (now - lastPosUpdateTimestamp > 250) {
            lastPosUpdateTimestamp = now
            if (kotlin.math.abs(playerX.value - posX) > 0.2f) playerX.value = posX
            if (kotlin.math.abs(playerY.value - posY) > 0.2f) playerY.value = posY
            try {
                val h = SAMP.getHeading()
                if (kotlin.math.abs(playerHeading.value - h) > 1.0f) playerHeading.value = h
            } catch (e: Exception) {
            }
        }
    }

    fun updatePlayerStats(health: Float, maxHealth: Float, armour: Float, breath: Float, money: Int, weaponId: Int, ammo: Int, inClip: Int, isHudVisible: Boolean = true) {
        updatePlayerStats(health, maxHealth, armour, breath, money, weaponId, ammo, inClip, isHudVisible, playerX.value, playerY.value)
    }

    fun updatePlayerStats(health: Float, maxHealth: Float, armour: Float, breath: Float, money: Int, weaponId: Int, ammo: Int, inClip: Int) {
        updatePlayerStats(health, maxHealth, armour, breath, money, weaponId, ammo, inClip, true)
    }

    fun updatePlayerStats(health: Float, maxHealth: Float, armour: Float, money: Int, weaponId: Int, ammo: Int, inClip: Int) {
        updatePlayerStats(health, maxHealth, armour, 100f, money, weaponId, ammo, inClip, true)
    }
}

