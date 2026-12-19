package xyz.mr_mati.samp.launcher.ui.settingsScreen

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.mr_mati.samp.R
import xyz.mr_mati.samp.game.ui.compose.ChatMessageItem
import xyz.mr_mati.samp.game.ui.compose.CustomGameHudOverlay
import xyz.mr_mati.samp.game.ui.compose.GameOverlayControls
import xyz.mr_mati.samp.game.ui.compose.GlassmorphismChatBox
import xyz.mr_mati.samp.game.ui.compose.GlassmorphismMiniMap
import xyz.mr_mati.samp.launcher.ui.theme.*

enum class PreviewType {
    FULL,
    VEHICLE_NEAR,
    VEHICLE_INSIDE
}

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onEvent: (SettingsUiEvent) -> Unit,
    onBack: () -> Unit
) {
    BackHandler {
        onBack()
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var vehiclePreviewMode by remember { mutableStateOf(PreviewType.VEHICLE_NEAR) }

    val tabTitles = listOf(
        stringResource(R.string.tab_general),
        stringResource(R.string.tab_chat_map),
        stringResource(R.string.tab_hud),
        stringResource(R.string.tab_vehicle)
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MegaDarkBg)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                // 1. Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MegaDarkSurfaceVariant)
                                .border(1.dp, MegaDarkBorder, RoundedCornerShape(12.dp))
                                .clickable { onBack() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.settings_back),
                                tint = MegaTextWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Column {
                            Text(
                                text = stringResource(R.string.settings_title),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MegaTextWhite,
                                textAlign = TextAlign.Right
                            )
                            Text(
                                text = stringResource(R.string.settings_language_sub),
                                fontSize = 11.sp,
                                color = MegaGreenPrimary,
                                textAlign = TextAlign.Right
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 2. Navigation Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MegaDarkSurface)
                        .border(1.dp, MegaDarkBorder, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tabTitles.forEachIndexed { index, title ->
                        val isSelected = selectedTab == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) MegaGreenPrimary else Color.Transparent)
                                .clickable { selectedTab = index },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                color = if (isSelected) Color.Black else MegaTextMuted,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 3. FIXED / PINNED LIVE PREVIEW CANVAS (Fixed at Top, Does NOT scroll!)
                if (selectedTab != 0) {
                    val currentPreviewType = when (selectedTab) {
                        1, 2 -> PreviewType.FULL
                        3 -> vehiclePreviewMode
                        else -> PreviewType.FULL
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Vehicle Tab Mode Selector (Near vs Inside Vehicle)
                        if (selectedTab == 3) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MegaDarkSurface)
                                    .border(1.dp, MegaDarkBorder, RoundedCornerShape(10.dp))
                                    .padding(2.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val nearSelected = vehiclePreviewMode == PreviewType.VEHICLE_NEAR
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(30.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (nearSelected) MegaGreenPrimary else Color.Transparent)
                                        .clickable { vehiclePreviewMode = PreviewType.VEHICLE_NEAR },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stringResource(R.string.settings_vehicle_preview_near),
                                        color = if (nearSelected) Color.Black else MegaTextMuted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                val insideSelected = vehiclePreviewMode == PreviewType.VEHICLE_INSIDE
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(30.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (insideSelected) MegaGreenPrimary else Color.Transparent)
                                        .clickable { vehiclePreviewMode = PreviewType.VEHICLE_INSIDE },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stringResource(R.string.settings_vehicle_preview_inside),
                                        color = if (insideSelected) Color.Black else MegaTextMuted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Fixed Preview Box
                        ScreenPreviewBox(state = state, previewType = currentPreviewType)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }

                // 4. SCROLLABLE CONTROLS SECTION (Sliders and switches scroll below the fixed preview)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (selectedTab) {
                        0 -> GeneralAndPerformanceTab(state = state, onEvent = onEvent)
                        1 -> ChatAndMapTab(state = state, onEvent = onEvent)
                        2 -> HudAndPreviewTab(state = state, onEvent = onEvent)
                        3 -> VehicleSettingsTab(
                            state = state,
                            onEvent = onEvent,
                            onSwitchPreviewMode = { vehiclePreviewMode = it }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Bottom Save Button
                    Button(
                        onClick = {
                            onEvent(SettingsUiEvent.SaveSettings)
                            onBack()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MegaGreenPrimary)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.settings_save_btn),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

// ---------------- TAB 0: GENERAL & PERFORMANCE ----------------

@Composable
private fun GeneralAndPerformanceTab(
    state: SettingsUiState,
    onEvent: (SettingsUiEvent) -> Unit
) {
    val context = LocalContext.current
    var isUploadingLogs by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = stringResource(R.string.settings_general_title),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MegaTextMuted,
            textAlign = TextAlign.Right
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            LanguageDropdownTile(
                selectedCode = state.selectedLanguage,
                onLanguageSelected = { code ->
                    onEvent(SettingsUiEvent.ChangeLanguage(code))
                    (context as? Activity)?.let { activity ->
                        activity.intent.putExtra("TARGET_SCREEN", 3)
                        activity.recreate()
                    }
                }
            )

            // Crash Log Upload Tile
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MegaDarkSurfaceVariant)
                    .border(1.dp, MegaDarkBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x22EF4444)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.BugReport,
                                contentDescription = null,
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Column {
                            Text(
                                text = stringResource(R.string.settings_upload_crash_title),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MegaTextWhite,
                                textAlign = TextAlign.Right
                            )
                            Text(
                                text = stringResource(R.string.settings_upload_crash_sub),
                                fontSize = 10.sp,
                                color = MegaTextMuted,
                                textAlign = TextAlign.Right
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            isUploadingLogs = true
                            onEvent(
                                SettingsUiEvent.UploadCrashLog(
                                    context = context,
                                    onResult = { success, msg ->
                                        isUploadingLogs = false
                                        android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
                                    }
                                )
                            )
                        },
                        enabled = !isUploadingLogs,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        if (isUploadingLogs) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.settings_upload_crash_btn),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            DarkSwitchTile(
                icon = Icons.Default.Mic,
                title = stringResource(R.string.settings_voice_chat_title),
                subtitle = stringResource(R.string.settings_voice_chat_sub),
                checked = state.isVoiceEnabled,
                onCheckedChange = { onEvent(SettingsUiEvent.ToggleVoice(it)) }
            )

            DarkSwitchTile(
                icon = Icons.Default.FlashOn,
                title = stringResource(R.string.settings_fast_connect_title),
                subtitle = stringResource(R.string.settings_fast_connect_sub),
                checked = state.isFastConnectEnabled,
                onCheckedChange = { onEvent(SettingsUiEvent.ToggleFastConnect(it)) }
            )

            DarkSwitchTile(
                icon = Icons.Default.Speed,
                title = stringResource(R.string.settings_fps_counter_title),
                subtitle = stringResource(R.string.settings_fps_counter_sub),
                checked = state.isFpsCounterEnabled,
                onCheckedChange = { onEvent(SettingsUiEvent.ToggleFpsCounter(it)) }
            )

            DarkSwitchTile(
                icon = Icons.Default.Refresh,
                title = stringResource(R.string.settings_auto_reconnect_title),
                subtitle = stringResource(R.string.settings_auto_reconnect_sub),
                checked = state.isAutoReconnectEnabled,
                onCheckedChange = { onEvent(SettingsUiEvent.ToggleAutoReconnect(it)) }
            )

            DarkSwitchTile(
                icon = Icons.Default.AspectRatio,
                title = stringResource(R.string.settings_widescreen_title),
                subtitle = stringResource(R.string.settings_widescreen_sub),
                checked = state.isWidescreenFixEnabled,
                onCheckedChange = { onEvent(SettingsUiEvent.ToggleWidescreenFix(it)) }
            )

            DarkSwitchTile(
                icon = Icons.Default.VideoCameraFront,
                title = stringResource(R.string.settings_streamer_title),
                subtitle = stringResource(R.string.settings_streamer_sub),
                checked = state.isStreamerMode,
                onCheckedChange = { onEvent(SettingsUiEvent.ToggleStreamerMode(it)) }
            )

            DarkSwitchTile(
                icon = Icons.Default.AttachMoney,
                title = stringResource(R.string.settings_pc_money),
                subtitle = stringResource(R.string.settings_pc_money),
                checked = state.isPCMoney,
                onCheckedChange = { onEvent(SettingsUiEvent.TogglePCMoney(it)) }
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // FPS Limit Selector
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "${stringResource(R.string.settings_fps_limit)}: ${state.fpsLimit} FPS",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MegaTextMuted,
                textAlign = TextAlign.Right
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(30 to "30 FPS", 60 to "60 FPS").forEach { (fps, label) ->
                    val isLocked = (fps == 60 && state.isLowEndDevice)
                    val isSelected = (state.fpsLimit == fps)
                    val displayLabel = if (isLocked) "60 FPS (محدود)" else label
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isLocked) Color(0x20FFFFFF)
                                else if (isSelected) MegaGreenPrimary
                                else MegaDarkSurface
                            )
                            .border(
                                1.dp,
                                if (isSelected && !isLocked) MegaGreenPrimary else MegaDarkBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable(enabled = !isLocked) {
                                if (!isLocked) onEvent(SettingsUiEvent.ChangeFpsLimit(fps))
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = displayLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isLocked) Color.Gray else if (isSelected) Color.Black else MegaTextWhite
                        )
                    }
                }
            }
        }

        // Draw Distance
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.settings_draw_distance),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MegaTextMuted,
                textAlign = TextAlign.Right
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(0 to stringResource(R.string.settings_shadow_low), 1 to stringResource(R.string.settings_shadow_medium), 2 to stringResource(R.string.settings_shadow_high)).forEach { (dist, label) ->
                    val isSelected = (state.drawDistance == dist)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) MegaGreenPrimary else MegaDarkSurface)
                            .border(1.dp, if (isSelected) MegaGreenPrimary else MegaDarkBorder, RoundedCornerShape(12.dp))
                            .clickable { onEvent(SettingsUiEvent.ChangeDrawDistance(dist)) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.Black else MegaTextWhite
                        )
                    }
                }
            }
        }
    }
}

// ---------------- TAB 1: CHAT & MAP SETTINGS ----------------

@Composable
private fun ChatAndMapTab(
    state: SettingsUiState,
    onEvent: (SettingsUiEvent) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = stringResource(R.string.settings_chat_section_title),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MegaTextMuted,
            textAlign = TextAlign.Right
        )

        DarkSwitchTile(
            icon = Icons.AutoMirrored.Filled.Chat,
            title = stringResource(R.string.settings_chat_bg_title),
            subtitle = stringResource(R.string.settings_chat_bg_sub),
            checked = state.isChatBackground,
            onCheckedChange = { onEvent(SettingsUiEvent.ToggleChatBg(it)) }
        )

        // Chat Font Weight
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.settings_chat_font_weight_title),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MegaTextMuted,
                textAlign = TextAlign.Right
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    0 to stringResource(R.string.settings_chat_weight_normal_label),
                    1 to stringResource(R.string.settings_chat_weight_medium_label),
                    2 to stringResource(R.string.settings_chat_weight_bold_label)
                ).forEach { (weight, label) ->
                    val isSelected = (state.chatFontWeight == weight)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) MegaGreenPrimary else MegaDarkSurface)
                            .border(1.dp, if (isSelected) MegaGreenPrimary else MegaDarkBorder, RoundedCornerShape(12.dp))
                            .clickable { onEvent(SettingsUiEvent.ChangeChatFontWeight(weight)) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.Black else MegaTextWhite
                        )
                    }
                }
            }
        }

        // Chat Position & Scale Sliders
        DarkSliderTile(
            title = stringResource(R.string.settings_chat_pos_x_title, state.chatPosX.toInt()),
            value = state.chatPosX,
            valueRange = 0f..1000f,
            onValueChange = { onEvent(SettingsUiEvent.UpdateChatPos(it, state.chatPosY)) }
        )

        DarkSliderTile(
            title = stringResource(R.string.settings_chat_pos_y_title, state.chatPosY.toInt()),
            value = state.chatPosY,
            valueRange = 0f..600f,
            onValueChange = { onEvent(SettingsUiEvent.UpdateChatPos(state.chatPosX, it)) }
        )

        DarkSliderTile(
            title = stringResource(R.string.settings_chat_scale_title, state.chatScale),
            value = state.chatScale,
            valueRange = 0.5f..1.8f,
            onValueChange = { onEvent(SettingsUiEvent.UpdateChatScale(it)) }
        )

        Spacer(modifier = Modifier.height(4.dp))

        // MiniMap Settings Section
        Text(
            text = stringResource(R.string.settings_minimap_title),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MegaTextMuted,
            textAlign = TextAlign.Right
        )

        DarkSliderTile(
            title = stringResource(R.string.settings_minimap_pos_x, state.miniMapPosX.toInt()),
            value = state.miniMapPosX,
            valueRange = -500f..500f,
            onValueChange = { onEvent(SettingsUiEvent.UpdateMiniMapPos(it, state.miniMapPosY)) }
        )

        DarkSliderTile(
            title = stringResource(R.string.settings_minimap_pos_y, state.miniMapPosY.toInt()),
            value = state.miniMapPosY,
            valueRange = -500f..500f,
            onValueChange = { onEvent(SettingsUiEvent.UpdateMiniMapPos(state.miniMapPosX, it)) }
        )

        DarkSliderTile(
            title = stringResource(R.string.settings_minimap_scale, state.miniMapScale),
            value = state.miniMapScale,
            valueRange = 3.0f..15.0f,
            onValueChange = { onEvent(SettingsUiEvent.UpdateMiniMapScale(it)) }
        )
    }
}

// ---------------- TAB 2: HUD & LIVE INTERACTIVE PREVIEW ----------------

@Composable
private fun HudAndPreviewTab(
    state: SettingsUiState,
    onEvent: (SettingsUiEvent) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = stringResource(R.string.settings_hud_section_title),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MegaTextMuted,
            textAlign = TextAlign.Right
        )

        // Custom HUD Master Toggle
        DarkSwitchTile(
            icon = Icons.Default.Dashboard,
            title = stringResource(R.string.settings_hud_custom_title),
            subtitle = stringResource(R.string.settings_hud_custom_sub),
            checked = state.isCustomHudEnabled,
            onCheckedChange = { onEvent(SettingsUiEvent.ToggleCustomHud(it)) }
        )

        // Visibilities Toggles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = state.isHpVisible,
                onClick = { onEvent(SettingsUiEvent.ToggleHp(!state.isHpVisible)) },
                label = { Text(stringResource(R.string.settings_hud_hp)) }
            )
            FilterChip(
                selected = state.isShieldVisible,
                onClick = { onEvent(SettingsUiEvent.ToggleShield(!state.isShieldVisible)) },
                label = { Text(stringResource(R.string.settings_hud_shield)) }
            )
            FilterChip(
                selected = state.isMoneyVisible,
                onClick = { onEvent(SettingsUiEvent.ToggleMoney(!state.isMoneyVisible)) },
                label = { Text(stringResource(R.string.settings_hud_money)) }
            )
            FilterChip(
                selected = state.isWeaponVisible,
                onClick = { onEvent(SettingsUiEvent.ToggleWeapon(!state.isWeaponVisible)) },
                label = { Text(stringResource(R.string.settings_hud_weapon)) }
            )
        }

        // Sliders for Fine Position Adjustments
        DarkSliderTile(
            title = stringResource(R.string.settings_hud_pos_x, state.hudPosX.toInt()),
            value = state.hudPosX,
            valueRange = -500f..500f,
            onValueChange = { onEvent(SettingsUiEvent.UpdateHudPos(it, state.hudPosY)) }
        )

        DarkSliderTile(
            title = stringResource(R.string.settings_hud_pos_y, state.hudPosY.toInt()),
            value = state.hudPosY,
            valueRange = -500f..500f,
            onValueChange = { onEvent(SettingsUiEvent.UpdateHudPos(state.hudPosX, it)) }
        )

        DarkSliderTile(
            title = stringResource(R.string.settings_hud_scale, state.hudScale),
            value = state.hudScale,
            valueRange = 0.5f..1.8f,
            onValueChange = { onEvent(SettingsUiEvent.UpdateHudScale(it)) }
        )

        DarkSliderTile(
            title = stringResource(R.string.settings_voice_scale, state.voiceScale),
            value = state.voiceScale,
            valueRange = 0.5f..1.8f,
            onValueChange = { onEvent(SettingsUiEvent.UpdateVoiceScale(it)) }
        )

        Button(
            onClick = { onEvent(SettingsUiEvent.ResetHudPositions) },
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MegaDarkSurfaceVariant)
        ) {
            Text(stringResource(R.string.settings_reset_hud_positions), color = MegaTextWhite, fontSize = 12.sp)
        }
    }
}

// ---------------- TAB 3: VEHICLE SETTINGS & PREVIEW ----------------

@Composable
private fun VehicleSettingsTab(
    state: SettingsUiState,
    onEvent: (SettingsUiEvent) -> Unit,
    onSwitchPreviewMode: (PreviewType) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = stringResource(R.string.settings_vehicle_section_title),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MegaTextMuted,
            textAlign = TextAlign.Right
        )

        // Passenger Button Section
        Text(
            text = stringResource(R.string.settings_vehicle_preview_near),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MegaGreenPrimary,
            textAlign = TextAlign.Right
        )

        DarkSliderTile(
            title = stringResource(R.string.settings_vehicle_passenger_scale, state.passengerScale),
            value = state.passengerScale,
            valueRange = 0.5f..1.8f,
            onValueChange = {
                onSwitchPreviewMode(PreviewType.VEHICLE_NEAR)
                onEvent(SettingsUiEvent.UpdatePassengerScale(it))
            }
        )

        DarkSliderTile(
            title = stringResource(R.string.settings_vehicle_passenger_pos_x, state.passengerPosX.toInt()),
            value = state.passengerPosX,
            valueRange = -500f..500f,
            onValueChange = {
                onSwitchPreviewMode(PreviewType.VEHICLE_NEAR)
                onEvent(SettingsUiEvent.UpdatePassengerPos(it, state.passengerPosY))
            }
        )

        DarkSliderTile(
            title = stringResource(R.string.settings_vehicle_passenger_pos_y, state.passengerPosY.toInt()),
            value = state.passengerPosY,
            valueRange = -500f..500f,
            onValueChange = {
                onSwitchPreviewMode(PreviewType.VEHICLE_NEAR)
                onEvent(SettingsUiEvent.UpdatePassengerPos(state.passengerPosX, it))
            }
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Vehicle Quick Panel Section
        Text(
            text = stringResource(R.string.settings_vehicle_preview_inside),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MegaGreenPrimary,
            textAlign = TextAlign.Right
        )

        DarkSwitchTile(
            icon = Icons.Default.DirectionsCar,
            title = stringResource(R.string.settings_vehicle_panel_title),
            subtitle = stringResource(R.string.settings_vehicle_panel_sub),
            checked = state.isVehiclePanelVisible,
            onCheckedChange = {
                onSwitchPreviewMode(PreviewType.VEHICLE_INSIDE)
                onEvent(SettingsUiEvent.ToggleVehiclePanel(it))
            }
        )

        DarkSwitchTile(
            icon = Icons.Default.PowerSettingsNew,
            title = stringResource(R.string.settings_vehicle_engine_title),
            subtitle = state.cmdEngine,
            checked = state.isEngineBtnVisible,
            onCheckedChange = {
                onSwitchPreviewMode(PreviewType.VEHICLE_INSIDE)
                onEvent(SettingsUiEvent.ToggleEngineBtn(it))
            }
        )

        DarkSwitchTile(
            icon = Icons.Default.Lightbulb,
            title = stringResource(R.string.settings_vehicle_light_title),
            subtitle = state.cmdLight,
            checked = state.isLightBtnVisible,
            onCheckedChange = {
                onSwitchPreviewMode(PreviewType.VEHICLE_INSIDE)
                onEvent(SettingsUiEvent.ToggleLightBtn(it))
            }
        )

        DarkSwitchTile(
            icon = Icons.Default.Lock,
            title = stringResource(R.string.settings_vehicle_lock_title),
            subtitle = state.cmdLock,
            checked = state.isLockBtnVisible,
            onCheckedChange = {
                onSwitchPreviewMode(PreviewType.VEHICLE_INSIDE)
                onEvent(SettingsUiEvent.ToggleLockBtn(it))
            }
        )

        DarkSliderTile(
            title = stringResource(R.string.settings_vehicle_panel_scale, state.vehiclePanelScale),
            value = state.vehiclePanelScale,
            valueRange = 0.5f..1.8f,
            onValueChange = {
                onSwitchPreviewMode(PreviewType.VEHICLE_INSIDE)
                onEvent(SettingsUiEvent.UpdateVehiclePanelScale(it))
            }
        )

        DarkSliderTile(
            title = stringResource(R.string.settings_vehicle_panel_pos_x, state.vehiclePanelPosX.toInt()),
            value = state.vehiclePanelPosX,
            valueRange = -500f..500f,
            onValueChange = {
                onSwitchPreviewMode(PreviewType.VEHICLE_INSIDE)
                onEvent(SettingsUiEvent.UpdateVehiclePanelPos(it, state.vehiclePanelPosY))
            }
        )

        DarkSliderTile(
            title = stringResource(R.string.settings_vehicle_panel_pos_y, state.vehiclePanelPosY.toInt()),
            value = state.vehiclePanelPosY,
            valueRange = -500f..500f,
            onValueChange = {
                onSwitchPreviewMode(PreviewType.VEHICLE_INSIDE)
                onEvent(SettingsUiEvent.UpdateVehiclePanelPos(state.vehiclePanelPosX, it))
            }
        )
    }
}

// ---------------- REUSABLE LIVE PREVIEW CANVAS ----------------

@Composable
private fun ScreenPreviewBox(
    state: SettingsUiState,
    previewType: PreviewType = PreviewType.FULL
) {
    // Force Left-To-Right layout direction inside the game preview box so positions match in-game screen space
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(16.dp))
                .border(2.dp, MegaGreenPrimary.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
        ) {
            val scaleFactor = this@BoxWithConstraints.maxWidth.value / 800f // Reference game landscape width = 800dp

            // Background Image from actual game screenshot (R.drawable.game_preview_bg)
            Image(
                painter = painterResource(id = R.drawable.game_preview_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Dark tint overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x15000000))
            )

            // Virtual Game Screen Box (800dp x 450dp) scaled down uniformly to fit preview container
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize(align = Alignment.TopStart, unbounded = true)
                    .size(800.dp, 450.dp)
                    .graphicsLayer {
                        scaleX = scaleFactor
                        scaleY = scaleFactor
                        transformOrigin = TransformOrigin(0f, 0f)
                    }
            ) {
                if (previewType == PreviewType.FULL || previewType == PreviewType.VEHICLE_INSIDE) {
                    // 1. In-Game MiniMap Component (Top-Left)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = state.miniMapPosX.dp, y = state.miniMapPosY.dp)
                            .padding(start = 14.dp, top = 14.dp)
                    ) {
                        GlassmorphismMiniMap(
                            playerX = 1200f,
                            playerY = -1400f,
                            playerHeading = 45f,
                            isSatelliteMap = false,
                            is3DMap = true,
                            miniMapScale = state.miniMapScale,
                            targetWorldX = null,
                            targetWorldY = null,
                            onMapClick = {}
                        )
                    }

                    // 2. In-Game Custom HUD Component (Top-Right)
                    if (state.isCustomHudEnabled) {
                        CustomGameHudOverlay(
                            health = 100f,
                            maxHealth = 100f,
                            armour = 80f,
                            breath = 100f,
                            money = 1250000,
                            weaponId = 30, // AK-47
                            ammo = 120,
                            inClip = 30,
                            isPCMoneyStyle = state.isPCMoney,
                            showPreview = true,
                            hudPosX = state.hudPosX,
                            hudPosY = state.hudPosY,
                            hudScale = state.hudScale,
                            hpPosX = state.hpPosX,
                            hpPosY = state.hpPosY,
                            hpScale = state.hpScale,
                            isHpVisible = state.isHpVisible,
                            shieldPosX = state.shieldPosX,
                            shieldPosY = state.shieldPosY,
                            shieldScale = state.shieldScale,
                            isShieldVisible = state.isShieldVisible,
                            breathPosX = state.breathPosX,
                            breathPosY = state.breathPosY,
                            breathScale = state.breathScale,
                            isBreathVisible = state.isBreathVisible,
                            moneyPosX = state.moneyPosX,
                            moneyPosY = state.moneyPosY,
                            moneyScale = state.moneyScale,
                            isMoneyVisible = state.isMoneyVisible,
                            weaponPosX = state.weaponPosX,
                            weaponPosY = state.weaponPosY,
                            weaponScale = state.weaponScale,
                            isWeaponVisible = state.isWeaponVisible
                        )
                    }
                }

                if (previewType == PreviewType.FULL) {
                    // 3. In-Game Chat Component (Top-Left, offset by chatPosX & chatPosY)
                    val sampleMessages = remember {
                        listOf(
                            ChatMessageItem(
                                id = 1L,
                                sender = "[SAMP]",
                                senderColor = Color(0xFF38BDF8),
                                message = "Connected to Server",
                                textColor = Color.White
                            ),
                            ChatMessageItem(
                                id = 2L,
                                sender = "Player_One (5)",
                                senderColor = Color.Yellow,
                                message = "Hello world!",
                                textColor = Color.White
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .padding(start = state.chatPosX.dp, top = state.chatPosY.dp)
                            .scale(state.chatScale)
                    ) {
                        GlassmorphismChatBox(
                            messages = sampleMessages,
                            onChatClick = {},
                            isChatBackground = state.isChatBackground,
                            chatFontWeight = state.chatFontWeight
                        )
                    }
                }

                // Controls & Vehicle Buttons (Voice, Passenger, Vehicle Panel)
                GameOverlayControls(
                    isVoiceActive = false,
                    isNearVehicle = (previewType == PreviewType.VEHICLE_NEAR || previewType == PreviewType.FULL),
                    isInVehicle = (previewType == PreviewType.VEHICLE_INSIDE || previewType == PreviewType.FULL),
                    isVoiceButtonVisible = state.isVoiceButtonVisible,
                    isVehiclePanelVisible = state.isVehiclePanelVisible,
                    isEngineBtnVisible = state.isEngineBtnVisible,
                    isLightBtnVisible = state.isLightBtnVisible,
                    isLockBtnVisible = state.isLockBtnVisible,
                    onVoicePressChanged = {},
                    onPassengerClick = {},
                    onKeyPress = {},
                    sampMenuPosX = 0f,
                    sampMenuPosY = 0f,
                    sampMenuScale = 1f,
                    showSampMenu = true,
                    isPreview = true,
                    voicePosX = state.voicePosX,
                    voicePosY = state.voicePosY,
                    voiceScale = state.voiceScale,
                    passengerPosX = state.passengerPosX,
                    passengerPosY = state.passengerPosY,
                    passengerScale = state.passengerScale,
                    vehiclePanelPosX = state.vehiclePanelPosX,
                    vehiclePanelPosY = state.vehiclePanelPosY,
                    vehiclePanelScale = state.vehiclePanelScale
                )
            }

            // Canvas Label Overlay
            Text(
                text = when (previewType) {
                    PreviewType.FULL -> stringResource(R.string.settings_hud_canvas_label)
                    PreviewType.VEHICLE_NEAR -> stringResource(R.string.settings_vehicle_preview_near)
                    PreviewType.VEHICLE_INSIDE -> stringResource(R.string.settings_vehicle_preview_inside)
                },
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(6.dp)
            )
        }
    }
}

// ---------------- REUSABLE UI TILES ----------------

@Composable
private fun LanguageDropdownTile(
    selectedCode: String,
    onLanguageSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val languages = xyz.mr_mati.samp.launcher.util.LanguageManager.SUPPORTED_LANGUAGES
    val currentLang = languages.find { it.code == selectedCode } ?: languages.first()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = MegaDarkSurface,
        border = BorderStroke(1.dp, MegaDarkBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MegaDarkSurfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        tint = MegaGreenPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column {
                    Text(
                        text = stringResource(R.string.settings_language),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MegaTextWhite,
                        textAlign = TextAlign.Right
                    )
                    Text(
                        text = stringResource(R.string.settings_language_sub),
                        fontSize = 10.sp,
                        color = MegaTextMuted,
                        textAlign = TextAlign.Right
                    )
                }
            }

            Box {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MegaDarkSurfaceVariant,
                    border = BorderStroke(1.dp, MegaGreenPrimary.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${currentLang.flagEmoji} ${currentLang.displayName}",
                            color = MegaGreenPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            tint = MegaGreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(MegaDarkSurface)
                ) {
                    languages.forEach { lang ->
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = lang.flagEmoji,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = "${lang.displayName} (${lang.englishName})",
                                        color = if (lang.code == selectedCode) MegaGreenPrimary else MegaTextWhite,
                                        fontSize = 12.sp,
                                        fontWeight = if (lang.code == selectedCode) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            },
                            onClick = {
                                expanded = false
                                onLanguageSelected(lang.code)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DarkSwitchTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = MegaDarkSurface,
        border = BorderStroke(1.dp, MegaDarkBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MegaDarkSurfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MegaGreenPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column {
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MegaTextWhite,
                        textAlign = TextAlign.Right
                    )
                    Text(
                        text = subtitle,
                        fontSize = 10.sp,
                        color = MegaTextMuted,
                        textAlign = TextAlign.Right
                    )
                }
            }

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.Black,
                    checkedTrackColor = MegaGreenPrimary,
                    uncheckedThumbColor = MegaTextMuted,
                    uncheckedTrackColor = MegaDarkSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun DarkSliderTile(
    title: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = MegaDarkSurface,
        border = BorderStroke(1.dp, MegaDarkBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MegaTextWhite,
                textAlign = TextAlign.Right
            )
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                colors = SliderDefaults.colors(
                    thumbColor = MegaGreenPrimary,
                    activeTrackColor = MegaGreenPrimary,
                    inactiveTrackColor = MegaDarkSurfaceVariant
                )
            )
        }
    }
}
