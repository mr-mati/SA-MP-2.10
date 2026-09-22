package xyz.mr_mati.MegaCity.game.ui.compose

import android.app.Activity
import android.util.Log
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ComposeView
import xyz.mr_mati.MegaCity.game.SAMP
import java.io.File
import org.ini4j.Wini

class GameOverlayManager(private val activity: Activity) {

    @JvmField val isVoiceActive = mutableStateOf(false)
    @JvmField val isNearVehicle = mutableStateOf(false)
    @JvmField val isInVehicle = mutableStateOf(false)
    @JvmField val isKeyboardVisible = mutableStateOf(false)
    @JvmField val isScoreboardVisible = mutableStateOf(false)
    @JvmField val isSettingsVisible = mutableStateOf(false)
    @JvmField val isDialogVisible = mutableStateOf(false)
    @JvmField val isLoadingVisible = mutableStateOf(true)
    @JvmField val keyboardHeightDp = mutableStateOf(0f)

    @JvmField val inputText = mutableStateOf("")
    @JvmField val chatMessages = mutableStateOf(listOf<ChatMessageItem>())
    @JvmField val playersList = mutableStateOf(listOf<PlayerScoreItem>())

    @JvmField val loadingProgress = mutableStateOf(0f)
    @JvmField val loadingStatus = mutableStateOf("Connecting to server...")

    @JvmField val currentDialogId = mutableStateOf(0)
    @JvmField val dialogStyle = mutableStateOf(0)
    @JvmField val dialogTitle = mutableStateOf("")
    @JvmField val dialogContent = mutableStateOf("")
    @JvmField val dialogLeftBtn = mutableStateOf("")
    @JvmField val dialogRightBtn = mutableStateOf("")
    @JvmField val dialogShowInput = mutableStateOf(false)
    @JvmField val dialogInputText = mutableStateOf("")
    @JvmField val dialogSelectedItem = mutableStateOf(-1)

    @JvmField val chatPosX = mutableStateOf(10f)
    @JvmField val chatPosY = mutableStateOf(10f)
    @JvmField val chatScale = mutableStateOf(1f)
    @JvmField val isChatBackground = mutableStateOf(true)
    @JvmField val chatFontWeight = mutableStateOf(1)

    @JvmField val sampMenuPosX = mutableStateOf(0f)
    @JvmField val sampMenuPosY = mutableStateOf(0f)
    @JvmField val sampMenuScale = mutableStateOf(1f)

    @JvmField val voicePosX = mutableStateOf(0f)
    @JvmField val voicePosY = mutableStateOf(0f)
    @JvmField val voiceScale = mutableStateOf(1f)
    @JvmField val isVoiceButtonVisible = mutableStateOf(true)

    @JvmField val passengerPosX = mutableStateOf(0f)
    @JvmField val passengerPosY = mutableStateOf(0f)
    @JvmField val passengerScale = mutableStateOf(1f)

    // Vehicle Panel Settings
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

    // System & Performance Settings
    @JvmField val isFpsCounter = mutableStateOf(true)
    @JvmField val isPCMoney = mutableStateOf(false)
    @JvmField val fpsLimit = mutableStateOf(60) // 30, 60, 90
    @JvmField val drawDistance = mutableStateOf(1) // 0=Low, 1=Medium, 2=High
    @JvmField val shadowQuality = mutableStateOf(1) // 0=Off, 1=Medium, 2=High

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
                isDialogVisible = isDialogVisible,
                isLoadingVisible = isLoadingVisible,
                inputText = inputText,
                chatMessages = chatMessages,
                playersList = playersList,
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
                isVoiceActive = isVoiceActive,
                isNearVehicle = isNearVehicle,
                isInVehicle = isInVehicle,
                onVoiceRecording = { active ->
                    isVoiceActive.value = active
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
    }

    fun loadSettings() {
        try {
            val settingsFile = File("/storage/emulated/0/GTA/SAMP/settings.ini")
            if (settingsFile.exists()) {
                val wini = Wini(settingsFile)
                val cX = wini.get("hud", "chat_pos_x", Float::class.java)
                val cY = wini.get("hud", "chat_pos_y", Float::class.java)
                val cS = wini.get("hud", "chat_scale", Float::class.java)
                if (cX != null) chatPosX.value = cX
                if (cY != null) chatPosY.value = cY
                if (cS != null && cS > 0.2f) chatScale.value = cS

                val cBg = wini.get("hud", "chat_background", Boolean::class.java)
                if (cBg != null) isChatBackground.value = cBg

                val cFw = wini.get("hud", "chat_font_weight", Int::class.java)
                if (cFw != null) chatFontWeight.value = cFw

                val mX = wini.get("hud", "samp_menu_pos_x", Float::class.java)
                val mY = wini.get("hud", "samp_menu_pos_y", Float::class.java)
                val mS = wini.get("hud", "samp_menu_scale", Float::class.java)
                if (mX != null) sampMenuPosX.value = mX
                if (mY != null) sampMenuPosY.value = mY
                if (mS != null && mS > 0.2f) sampMenuScale.value = mS

                val vX = wini.get("hud", "voice_pos_x", Float::class.java)
                val vY = wini.get("hud", "voice_pos_y", Float::class.java)
                val vS = wini.get("hud", "voice_scale", Float::class.java)
                if (vX != null) voicePosX.value = vX
                if (vY != null) voicePosY.value = vY
                if (vS != null && vS > 0.2f) voiceScale.value = vS

                val vVisible = wini.get("hud", "voice_button_visible", Boolean::class.java)
                if (vVisible != null) isVoiceButtonVisible.value = vVisible

                val pX = wini.get("hud", "passenger_pos_x", Float::class.java)
                val pY = wini.get("hud", "passenger_pos_y", Float::class.java)
                val pS = wini.get("hud", "passenger_scale", Float::class.java)
                if (pX != null) passengerPosX.value = pX
                if (pY != null) passengerPosY.value = pY
                if (pS != null && pS > 0.2f) passengerScale.value = pS

                val vpVisible = wini.get("vehicle", "vehicle_panel_visible", Boolean::class.java)
                if (vpVisible != null) isVehiclePanelVisible.value = vpVisible

                val engVisible = wini.get("vehicle", "engine_btn_visible", Boolean::class.java)
                if (engVisible != null) isEngineBtnVisible.value = engVisible

                val engCmd = wini.get("vehicle", "cmd_engine")
                if (!engCmd.isNullOrBlank()) cmdEngine.value = engCmd

                val lgtVisible = wini.get("vehicle", "light_btn_visible", Boolean::class.java)
                if (lgtVisible != null) isLightBtnVisible.value = lgtVisible

                val lgtCmd = wini.get("vehicle", "cmd_light")
                if (!lgtCmd.isNullOrBlank()) cmdLight.value = lgtCmd

                val lckVisible = wini.get("vehicle", "lock_btn_visible", Boolean::class.java)
                if (lckVisible != null) isLockBtnVisible.value = lckVisible

                val lckCmd = wini.get("vehicle", "cmd_lock")
                if (!lckCmd.isNullOrBlank()) cmdLock.value = lckCmd

                val vpX = wini.get("vehicle", "panel_pos_x", Float::class.java)
                val vpY = wini.get("vehicle", "panel_pos_y", Float::class.java)
                val vpS = wini.get("vehicle", "panel_scale", Float::class.java)
                if (vpX != null) vehiclePanelPosX.value = vpX
                if (vpY != null) vehiclePanelPosY.value = vpY
                if (vpS != null && vpS > 0.2f) vehiclePanelScale.value = vpS

                val fps = wini.get("hud", "fps_counter", Boolean::class.java)
                if (fps != null) isFpsCounter.value = fps

                val pcm = wini.get("hud", "pc_money", Boolean::class.java)
                if (pcm != null) isPCMoney.value = pcm

                val fpsL = wini.get("gui", "FPSLimit", Int::class.java)
                if (fpsL != null) fpsLimit.value = fpsL

                val drawD = wini.get("gui", "draw_distance", Int::class.java)
                if (drawD != null) drawDistance.value = drawD

                val shdQ = wini.get("gui", "shadow_quality", Int::class.java)
                if (shdQ != null) shadowQuality.value = shdQ
            }
        } catch (e: Exception) {
            Log.e("GameOverlayManager", "loadSettings error: " + e.message)
        }
    }

    fun saveSettings() {
        try {
            val gtaDir = File("/storage/emulated/0/GTA/SAMP")
            if (!gtaDir.exists()) gtaDir.mkdirs()
            val settingsFile = File(gtaDir, "settings.ini")
            if (!settingsFile.exists()) settingsFile.createNewFile()

            val wini = Wini(settingsFile)
            wini.put("hud", "chat_pos_x", chatPosX.value)
            wini.put("hud", "chat_pos_y", chatPosY.value)
            wini.put("hud", "chat_scale", chatScale.value)
            wini.put("hud", "chat_background", isChatBackground.value)
            wini.put("hud", "chat_font_weight", chatFontWeight.value)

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

            wini.put("gui", "FPSLimit", fpsLimit.value)
            wini.put("gui", "draw_distance", drawDistance.value)
            wini.put("gui", "shadow_quality", shadowQuality.value)

            wini.store()

            val samp = SAMP.getInstance()
            samp?.reloadSettings()
        } catch (e: Exception) {
            Log.e("GameOverlayManager", "saveSettings error: " + e.message)
        }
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
}

