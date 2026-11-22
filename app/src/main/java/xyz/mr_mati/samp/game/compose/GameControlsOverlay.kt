package xyz.mr_mati.samp.game.ui.compose

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.mr_mati.samp.game.SAMP

@Composable
fun GameControlsContent(
    // Visibility States
    isKeyboardVisible: MutableState<Boolean>,
    isScoreboardVisible: MutableState<Boolean>,
    isSettingsVisible: MutableState<Boolean>,
    isMapVisible: MutableState<Boolean> = remember { mutableStateOf(false) },
    isSatelliteMap: MutableState<Boolean> = remember { mutableStateOf(false) },
    is3DMap: MutableState<Boolean> = remember { mutableStateOf(true) },
    miniMapScale: MutableState<Float> = remember { mutableStateOf(8.5f) },
    miniMapPosX: MutableState<Float> = remember { mutableStateOf(0f) },
    miniMapPosY: MutableState<Float> = remember { mutableStateOf(0f) },
    playerHeading: MutableState<Float> = remember { mutableStateOf(0f) },
    isDialogVisible: MutableState<Boolean>,
    isLoadingVisible: MutableState<Boolean>,
    
    // Data States
    inputText: MutableState<String>,
    chatMessages: MutableState<List<ChatMessageItem>>,
    playersList: MutableState<List<PlayerScoreItem>>,
    userMacros: MutableState<List<xyz.mr_mati.samp.launcher.util.MacroItem>> = remember { mutableStateOf(emptyList()) },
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

    // Custom HUD States
    isCustomHudEnabled: MutableState<Boolean> = remember { mutableStateOf(true) },
    isGameHudVisible: MutableState<Boolean> = remember { mutableStateOf(true) },
    playerX: MutableState<Float> = remember { mutableStateOf(0f) },
    playerY: MutableState<Float> = remember { mutableStateOf(0f) },
    targetWorldX: MutableState<Float?> = remember { mutableStateOf(null) },
    targetWorldY: MutableState<Float?> = remember { mutableStateOf(null) },
    playerHealth: MutableState<Float> = remember { mutableStateOf(100f) },
    playerMaxHealth: MutableState<Float> = remember { mutableStateOf(100f) },
    playerArmour: MutableState<Float> = remember { mutableStateOf(0f) },
    playerBreath: MutableState<Float> = remember { mutableStateOf(100f) },
    playerMoney: MutableState<Int> = remember { mutableStateOf(0) },
    playerWeaponId: MutableState<Int> = remember { mutableStateOf(0) },
    playerAmmo: MutableState<Int> = remember { mutableStateOf(0) },
    playerInClip: MutableState<Int> = remember { mutableStateOf(0) },
    hudPosX: MutableState<Float> = remember { mutableStateOf(0f) },
    hudPosY: MutableState<Float> = remember { mutableStateOf(0f) },
    hudScale: MutableState<Float> = remember { mutableStateOf(1f) },
    hpPosX: MutableState<Float> = remember { mutableStateOf(0f) },
    hpPosY: MutableState<Float> = remember { mutableStateOf(0f) },
    hpScale: MutableState<Float> = remember { mutableStateOf(1f) },
    isHpVisible: MutableState<Boolean> = remember { mutableStateOf(true) },
    shieldPosX: MutableState<Float> = remember { mutableStateOf(0f) },
    shieldPosY: MutableState<Float> = remember { mutableStateOf(0f) },
    shieldScale: MutableState<Float> = remember { mutableStateOf(1f) },
    isShieldVisible: MutableState<Boolean> = remember { mutableStateOf(true) },
    breathPosX: MutableState<Float> = remember { mutableStateOf(0f) },
    breathPosY: MutableState<Float> = remember { mutableStateOf(0f) },
    breathScale: MutableState<Float> = remember { mutableStateOf(1f) },
    isBreathVisible: MutableState<Boolean> = remember { mutableStateOf(true) },
    moneyPosX: MutableState<Float> = remember { mutableStateOf(0f) },
    moneyPosY: MutableState<Float> = remember { mutableStateOf(0f) },
    moneyScale: MutableState<Float> = remember { mutableStateOf(1f) },
    isMoneyVisible: MutableState<Boolean> = remember { mutableStateOf(true) },
    weaponPosX: MutableState<Float> = remember { mutableStateOf(0f) },
    weaponPosY: MutableState<Float> = remember { mutableStateOf(0f) },
    weaponScale: MutableState<Float> = remember { mutableStateOf(1f) },
    isWeaponVisible: MutableState<Boolean> = remember { mutableStateOf(true) },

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

        val isMapOpen = isMapVisible.value

        // 1. Chat Box - Positioned at Top Left
        // Visible during loading/connecting, gameplay, dialogs, AND in Settings (for live status & chat)
        // Hidden only when Map Dialog or Scoreboard is active
        val isChatVisible = !isScoreboardVisible.value && !isMapOpen
        if (isChatVisible) {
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
        }

        // 0. Custom Professional HUD Overlay (Health Circle, Shield Circle, Money, Weapon)
        // Visible during gameplay AND in Settings (for live preview/adjustment)
        // Hidden when Map Dialog is open (isMapOpen == true), or when Loading Screen / Scoreboard is active
        val isHudOverlayVisible = !isLoadingVisible.value && !isScoreboardVisible.value && !isMapOpen && (isGameHudVisible.value || isSettingsVisible.value)
        if (isCustomHudEnabled.value && isHudOverlayVisible && (!isDialogVisible.value || isSettingsVisible.value)) {
            CustomGameHudOverlay(
                health = playerHealth.value,
                maxHealth = playerMaxHealth.value,
                armour = playerArmour.value,
                breath = playerBreath.value,
                money = playerMoney.value,
                weaponId = playerWeaponId.value,
                ammo = playerAmmo.value,
                inClip = playerInClip.value,
                isPCMoneyStyle = isPCMoney.value,
                hudPosX = hudPosX.value,
                hudPosY = hudPosY.value,
                hudScale = hudScale.value,
                hpPosX = hpPosX.value,
                hpPosY = hpPosY.value,
                hpScale = hpScale.value,
                isHpVisible = isHpVisible.value,
                shieldPosX = shieldPosX.value,
                shieldPosY = shieldPosY.value,
                shieldScale = shieldScale.value,
                isShieldVisible = isShieldVisible.value,
                breathPosX = breathPosX.value,
                breathPosY = breathPosY.value,
                breathScale = breathScale.value,
                isBreathVisible = isBreathVisible.value,
                moneyPosX = moneyPosX.value,
                moneyPosY = moneyPosY.value,
                moneyScale = moneyScale.value,
                isMoneyVisible = isMoneyVisible.value,
                weaponPosX = weaponPosX.value,
                weaponPosY = weaponPosY.value,
                weaponScale = weaponScale.value,
                isWeaponVisible = isWeaponVisible.value,
                onWeaponClick = {
                    val samp = SAMP.getInstance()
                    samp?.cycleNextWeapon()
                },
                showPreview = isSettingsVisible.value
            )

            // Custom Glassmorphic Mini-Map Overlay
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = miniMapPosX.value.dp, y = miniMapPosY.value.dp)
                    .padding(start = 14.dp, top = 14.dp)
            ) {
                GlassmorphismMiniMap(
                    playerX = playerX.value,
                    playerY = playerY.value,
                    playerHeading = playerHeading.value,
                    isSatelliteMap = isSatelliteMap.value,
                    is3DMap = is3DMap.value,
                    miniMapScale = miniMapScale.value,
                    targetWorldX = targetWorldX.value,
                    targetWorldY = targetWorldY.value,
                    onMapClick = {
                        isMapVisible.value = true
                    }
                )
            }
        }

        // 2. Main Game Controls (SAMP Menu, Voice button, Passenger button, Vehicle Quick Panel)
        // Visible during active gameplay AND in Settings screen (for live preview/adjustment)
        // Hidden when Map Dialog is open (isMapOpen == true), or when Dialog / Scoreboard / Loading is active
        val isControlsVisible = !isLoadingVisible.value && !isScoreboardVisible.value && !isMapOpen && (isGameHudVisible.value || isSettingsVisible.value) && (!isDialogVisible.value || isSettingsVisible.value)
        if (isControlsVisible) {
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
            }

        // Modals & Dialogs (Keyboard, Scoreboard, Settings, Dialogs - Rendered whenever NOT loading!)
        if (!isLoadingVisible.value) {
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
                        onSlashClick = onSlashClick,
                        macros = userMacros.value
                    )
                }
            }

            // 4. Scoreboard (Full Screen Modal)
            GlassmorphismScoreboard(
                isVisible = isScoreboardVisible.value,
                players = playersList.value,
                onClose = { isScoreboardVisible.value = false }
            )

            // Interactive Realtime Custom Map Overlay Dialog
            GlassmorphismMapDialog(
                isVisible = isMapVisible.value,
                onClose = { isMapVisible.value = false },
                playerX = playerX.value,
                playerY = playerY.value,
                isSatelliteMap = isSatelliteMap,
                is3DMap = is3DMap,
                targetWorldX = targetWorldX,
                targetWorldY = targetWorldY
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
                miniMapPosX = miniMapPosX,
                miniMapPosY = miniMapPosY,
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
                miniMapScale = miniMapScale,
                isCustomHudEnabled = isCustomHudEnabled,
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
                userMacros = userMacros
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

