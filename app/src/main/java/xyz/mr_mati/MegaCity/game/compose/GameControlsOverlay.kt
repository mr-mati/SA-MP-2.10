package xyz.mr_mati.MegaCity.game.ui.compose

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import xyz.mr_mati.MegaCity.game.SAMP

@Composable
fun GameControlsContent(
    // Visibility States
    isKeyboardVisible: MutableState<Boolean>,
    isScoreboardVisible: MutableState<Boolean>,
    isSettingsVisible: MutableState<Boolean>,
    isDialogVisible: MutableState<Boolean>,
    isLoadingVisible: MutableState<Boolean>,
    
    // Data States
    inputText: MutableState<String>,
    chatMessages: MutableState<List<ChatMessageItem>>,
    playersList: MutableState<List<PlayerScoreItem>>,
    loadingProgress: MutableState<Float>,
    loadingStatus: MutableState<String>,
    
    // Dialog Data
    dialogTitle: MutableState<String>,
    dialogContent: MutableState<String>,
    dialogLeftBtn: MutableState<String>,
    dialogRightBtn: MutableState<String>,
    dialogShowInput: MutableState<Boolean>,
    dialogStyle: MutableState<Int>,
    dialogInputText: MutableState<String>,
    dialogSelectedItem: MutableState<Int>,
    
    // Settings States
    chatPosX: MutableState<Float>,
    chatPosY: MutableState<Float>,
    chatScale: MutableState<Float>,
    isChatBackground: MutableState<Boolean>,
    chatFontWeight: MutableState<Int>,
    sampMenuPosX: MutableState<Float> = remember { mutableStateOf(0f) },
    sampMenuPosY: MutableState<Float> = remember { mutableStateOf(0f) },
    sampMenuScale: MutableState<Float> = remember { mutableStateOf(1f) },
    voicePosX: MutableState<Float> = remember { mutableStateOf(0f) },
    voicePosY: MutableState<Float> = remember { mutableStateOf(0f) },
    voiceScale: MutableState<Float> = remember { mutableStateOf(1f) },
    isVoiceButtonVisible: MutableState<Boolean>,
    passengerPosX: MutableState<Float> = remember { mutableStateOf(0f) },
    passengerPosY: MutableState<Float> = remember { mutableStateOf(0f) },
    passengerScale: MutableState<Float> = remember { mutableStateOf(1f) },
    // Vehicle Panel Settings
    isVehiclePanelVisible: MutableState<Boolean>,
    isEngineBtnVisible: MutableState<Boolean>,
    cmdEngine: MutableState<String>,
    isLightBtnVisible: MutableState<Boolean>,
    cmdLight: MutableState<String>,
    isLockBtnVisible: MutableState<Boolean>,
    cmdLock: MutableState<String>,
    vehiclePanelPosX: MutableState<Float> = remember { mutableStateOf(0f) },
    vehiclePanelPosY: MutableState<Float> = remember { mutableStateOf(0f) },
    vehiclePanelScale: MutableState<Float> = remember { mutableStateOf(1f) },
    isFpsCounter: MutableState<Boolean>,
    isPCMoney: MutableState<Boolean>,
    fpsLimit: MutableState<Int>,
    drawDistance: MutableState<Int>,
    shadowQuality: MutableState<Int>,
    keyboardHeightDp: MutableState<Float> = remember { mutableStateOf(0f) },

    // App State
    isVoiceActive: MutableState<Boolean>,
    isNearVehicle: MutableState<Boolean>,
    isInVehicle: MutableState<Boolean>,

    // Callbacks
    onVoiceRecording: (Boolean) -> Unit,
    onPassengerEnter: () -> Unit,
    onKeyPress: (Int) -> Unit,
    onSendMessage: (String) -> Unit,
    onHistoryPrev: () -> Unit,
    onHistoryNext: () -> Unit,
    onSlashClick: () -> Unit,
    onDialogResponse: (Int) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        
        // Show HUD controls ONLY when NOT loading!
        if (!isLoadingVisible.value) {
            // 1. Chat Box - Positioned at Top Left
            Box(
                modifier = Modifier
                    .padding(start = chatPosX.value.dp, top = chatPosY.value.dp)
                    .scale(chatScale.value)
            ) {
                GlassmorphismChatBox(
                    messages = chatMessages.value,
                    onChatClick = {
                        isKeyboardVisible.value = true
                    },
                    isChatBackground = isChatBackground.value,
                    chatFontWeight = chatFontWeight.value
                )
            }

            // 2. Main HUD Overlay
            GameOverlayControls(
                isVoiceActive = isVoiceActive.value,
                isNearVehicle = isNearVehicle.value,
                isInVehicle = isInVehicle.value,
                isVoiceButtonVisible = isVoiceButtonVisible.value,
                isVehiclePanelVisible = isVehiclePanelVisible.value,
                isEngineBtnVisible = isEngineBtnVisible.value,
                isLightBtnVisible = isLightBtnVisible.value,
                isLockBtnVisible = isLockBtnVisible.value,
                onVoicePressChanged = { isRecording ->
                    isVoiceActive.value = isRecording
                    onVoiceRecording(isRecording)
                },
                onPassengerClick = onPassengerEnter,
                onEngineClick = { onSendMessage(cmdEngine.value) },
                onLightClick = { onSendMessage(cmdLight.value) },
                onKeyClick = { onSendMessage(cmdLock.value) },
                onKeyPress = { keyId ->
                    when(keyId) {
                        0 -> {
                            isScoreboardVisible.value = !isScoreboardVisible.value
                            onKeyPress(0)
                        }
                        9 -> isSettingsVisible.value = !isSettingsVisible.value
                        else -> onKeyPress(keyId)
                    }
                },
                sampMenuPosX = sampMenuPosX.value,
                sampMenuPosY = sampMenuPosY.value,
                sampMenuScale = sampMenuScale.value,
                voicePosX = voicePosX.value,
                voicePosY = voicePosY.value,
                voiceScale = voiceScale.value,
                passengerPosX = passengerPosX.value,
                passengerPosY = passengerPosY.value,
                passengerScale = passengerScale.value,
                vehiclePanelPosX = vehiclePanelPosX.value,
                vehiclePanelPosY = vehiclePanelPosY.value,
                vehiclePanelScale = vehiclePanelScale.value
            )

            // 3. Keyboard Input - Bottom Center (Sits directly on top of Soft Keyboard)
            val keyboardHeight = keyboardHeightDp.value
            val imePaddingDp = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
            val effectiveBottomPadding = if (keyboardHeight > 50f) keyboardHeight.dp else if (imePaddingDp > 0.dp) imePaddingDp else 0.dp

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = effectiveBottomPadding)
            ) {
                AnimatedVisibility(
                    visible = isKeyboardVisible.value,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { it })
                ) {
                    GlassmorphismChatInputBox(
                        isVisible = true,
                        inputText = inputText.value,
                        onValueChange = { inputText.value = it },
                        onSend = { text ->
                            onSendMessage(text)
                            inputText.value = ""
                            isKeyboardVisible.value = false
                        },
                        onHistoryPrev = onHistoryPrev,
                        onHistoryNext = onHistoryNext,
                        onSlashClick = onSlashClick
                    )
                }
            }

            // 4. Scoreboard (Full Screen Modal)
            GlassmorphismScoreboard(
                isVisible = isScoreboardVisible.value,
                players = playersList.value,
                onClose = { isScoreboardVisible.value = false }
            )

            // 5. Settings Screen
            GlassmorphismSettingsScreen(
                isVisible = isSettingsVisible.value,
                onClose = {
                    isSettingsVisible.value = false
                    val samp = SAMP.getInstance()
                    samp?.gameOverlayManager?.saveSettings()
                },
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
                shadowQuality = shadowQuality
            )

            // 6. Dialogs
            GlassmorphismDialog(
                isVisible = isDialogVisible.value,
                dialogStyle = dialogStyle.value,
                title = dialogTitle.value,
                content = dialogContent.value,
                leftButtonText = dialogLeftBtn.value,
                rightButtonText = dialogRightBtn.value,
                onLeftClick = { onDialogResponse(1) },
                onRightClick = { onDialogResponse(0) },
                onDismiss = { onDialogResponse(0) },
                showInput = dialogShowInput.value,
                inputValue = dialogInputText.value,
                onInputChange = { dialogInputText.value = it },
                selectedIndex = dialogSelectedItem.value,
                onSelectItem = { dialogSelectedItem.value = it }
            )
        }

        // 7. Loading Screen
        AnimatedVisibility(
            visible = isLoadingVisible.value,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            LoadingScreen(
                progress = loadingProgress.value,
                statusText = loadingStatus.value
            )
        }
    }
}

