package com.samp.mobile.game.ui.compose

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp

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
    
    // Settings States
    chatPosX: MutableState<Float>,
    chatPosY: MutableState<Float>,
    chatScale: MutableState<Float>,
    hudScale: MutableState<Float>,
    isFpsCounter: MutableState<Boolean>,
    isPCMoney: MutableState<Boolean>,

    // App State
    isVoiceActive: MutableState<Boolean>,
    isNearVehicle: MutableState<Boolean>,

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
        modifier = Modifier
            .fillMaxSize()
            .imePadding() // Moves everything up when keyboard is shown
    ) {
        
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
                }
            )
        }

        // 2. Main HUD Overlay
        GameOverlayControls(
            isVoiceActive = isVoiceActive.value,
            isNearVehicle = isNearVehicle.value,
            onVoicePressChanged = { isRecording ->
                isVoiceActive.value = isRecording
                onVoiceRecording(isRecording)
            },
            onPassengerClick = onPassengerEnter,
            onKeyPress = { keyId ->
                when(keyId) {
                    0 -> isScoreboardVisible.value = !isScoreboardVisible.value
                    9 -> isSettingsVisible.value = !isSettingsVisible.value
                    else -> onKeyPress(keyId)
                }
            },
            modifier = Modifier.scale(hudScale.value)
        )

        // 3. Keyboard Input - Bottom Center
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            AnimatedVisibility(
                visible = isKeyboardVisible.value,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it })
            ) {
                GlassmorphismKeyboardBox(
                    isVisible = true,
                    inputText = inputText.value,
                    onValueChange = { inputText.value = it },
                    onSend = { 
                        onSendMessage(it)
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
            onClose = { isSettingsVisible.value = false },
            chatPosX = chatPosX,
            chatPosY = chatPosY,
            chatScale = chatScale,
            hudScale = hudScale,
            isFpsCounter = isFpsCounter,
            isPCMoney = isPCMoney
        )

        // 6. Dialogs
        GlassmorphismDialog(
            isVisible = isDialogVisible.value,
            title = dialogTitle.value,
            content = dialogContent.value,
            leftButtonText = dialogLeftBtn.value,
            rightButtonText = dialogRightBtn.value,
            onLeftClick = { onDialogResponse(1); isDialogVisible.value = false },
            onRightClick = { onDialogResponse(0); isDialogVisible.value = false },
            onDismiss = { isDialogVisible.value = false },
            showInput = dialogShowInput.value,
            inputValue = inputText.value,
            onInputChange = { inputText.value = it }
        )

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
