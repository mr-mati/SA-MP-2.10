package com.samp.mobile.game.ui.compose

import android.app.Activity
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ComposeView
import com.samp.mobile.game.SAMP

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

    fun addChatMessage(id: Long, sender: String?, message: String) {
        val newMsg = ChatMessageItem(id = id, sender = sender, message = message)
        chatMessages.value = chatMessages.value + newMsg
    }

    fun setNearVehicle(near: Boolean) {
        isNearVehicle.value = near
    }
}
