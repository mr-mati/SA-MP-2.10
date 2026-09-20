package com.samp.mobile.game.ui.compose

import android.app.Activity
import android.util.Log
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ComposeView
import com.samp.mobile.game.SAMP
import java.io.File
import org.ini4j.Wini

class GameOverlayManager(private val activity: Activity) {

    @JvmField val isVoiceActive = mutableStateOf(false)
    @JvmField val isNearVehicle = mutableStateOf(false)
    @JvmField val isKeyboardVisible = mutableStateOf(false)
    @JvmField val isScoreboardVisible = mutableStateOf(false)
    @JvmField val isSettingsVisible = mutableStateOf(false)
    @JvmField val isDialogVisible = mutableStateOf(false)
    @JvmField val isLoadingVisible = mutableStateOf(false)

    @JvmField val inputText = mutableStateOf("")
    @JvmField val chatMessages = mutableStateOf(listOf<ChatMessageItem>())
    @JvmField val playersList = mutableStateOf(listOf<PlayerScoreItem>())

    @JvmField val loadingProgress = mutableStateOf(0f)
    @JvmField val loadingStatus = mutableStateOf("Connecting to server...")

    @JvmField val dialogTitle = mutableStateOf("")
    @JvmField val dialogContent = mutableStateOf("")
    @JvmField val dialogLeftBtn = mutableStateOf("")
    @JvmField val dialogRightBtn = mutableStateOf("")
    @JvmField val dialogShowInput = mutableStateOf(false)

    @JvmField val chatPosX = mutableStateOf(10f)
    @JvmField val chatPosY = mutableStateOf(10f)
    @JvmField val chatScale = mutableStateOf(1f)

    @JvmField val sampMenuPosX = mutableStateOf(0f)
    @JvmField val sampMenuPosY = mutableStateOf(0f)
    @JvmField val sampMenuScale = mutableStateOf(1f)

    @JvmField val voicePosX = mutableStateOf(0f)
    @JvmField val voicePosY = mutableStateOf(0f)
    @JvmField val voiceScale = mutableStateOf(1f)

    @JvmField val passengerPosX = mutableStateOf(0f)
    @JvmField val passengerPosY = mutableStateOf(0f)
    @JvmField val passengerScale = mutableStateOf(1f)

    @JvmField val isFpsCounter = mutableStateOf(true)
    @JvmField val isPCMoney = mutableStateOf(false)

    private val composeView: ComposeView = ComposeView(activity)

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
                chatPosX = chatPosX,
                chatPosY = chatPosY,
                chatScale = chatScale,
                sampMenuPosX = sampMenuPosX,
                sampMenuPosY = sampMenuPosY,
                sampMenuScale = sampMenuScale,
                voicePosX = voicePosX,
                voicePosY = voicePosY,
                voiceScale = voiceScale,
                passengerPosX = passengerPosX,
                passengerPosY = passengerPosY,
                passengerScale = passengerScale,
                isFpsCounter = isFpsCounter,
                isPCMoney = isPCMoney,
                isVoiceActive = isVoiceActive,
                isNearVehicle = isNearVehicle,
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
                    val samp = SAMP.getInstance()
                    samp?.OnInputEnd(text)
                },
                onHistoryPrev = {},
                onHistoryNext = {},
                onSlashClick = {},
                onDialogResponse = { response -> }
            )
        }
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

                val pX = wini.get("hud", "passenger_pos_x", Float::class.java)
                val pY = wini.get("hud", "passenger_pos_y", Float::class.java)
                val pS = wini.get("hud", "passenger_scale", Float::class.java)
                if (pX != null) passengerPosX.value = pX
                if (pY != null) passengerPosY.value = pY
                if (pS != null && pS > 0.2f) passengerScale.value = pS

                val fps = wini.get("hud", "fps_counter", Boolean::class.java)
                if (fps != null) isFpsCounter.value = fps

                val pcm = wini.get("hud", "pc_money", Boolean::class.java)
                if (pcm != null) isPCMoney.value = pcm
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

            wini.put("hud", "samp_menu_pos_x", sampMenuPosX.value)
            wini.put("hud", "samp_menu_pos_y", sampMenuPosY.value)
            wini.put("hud", "samp_menu_scale", sampMenuScale.value)

            wini.put("hud", "voice_pos_x", voicePosX.value)
            wini.put("hud", "voice_pos_y", voicePosY.value)
            wini.put("hud", "voice_scale", voiceScale.value)

            wini.put("hud", "passenger_pos_x", passengerPosX.value)
            wini.put("hud", "passenger_pos_y", passengerPosY.value)
            wini.put("hud", "passenger_scale", passengerScale.value)

            wini.put("hud", "fps_counter", isFpsCounter.value)
            wini.put("hud", "pc_money", isPCMoney.value)

            wini.store()
        } catch (e: Exception) {
            Log.e("GameOverlayManager", "saveSettings error: " + e.message)
        }
    }

    fun addChatMessage(id: Long, sender: String?, message: String) {
        val newMsg = ChatMessageItem(id = id, sender = sender, message = message)
        chatMessages.value = chatMessages.value + newMsg
    }

    fun setNearVehicle(near: Boolean) {
        isNearVehicle.value = near
    }
}
