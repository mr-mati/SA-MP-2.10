package xyz.mr_mati.samp.game.ui.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.mr_mati.samp.R
import xyz.mr_mati.samp.game.SAMP
import xyz.mr_mati.samp.launcher.util.MacroItem
import xyz.mr_mati.samp.launcher.util.MacroManager

@Composable
fun GlassmorphismSettingsScreen(
    isVisible: Boolean,
    onClose: () -> Unit,
    userMacros: MutableState<List<MacroItem>>,
    chatPosX: MutableState<Float>,
    chatPosY: MutableState<Float>,
    chatScale: MutableState<Float>,
    isChatBackground: MutableState<Boolean>,
    chatFontWeight: MutableState<Int>,
    sampMenuPosX: MutableState<Float>,
    sampMenuPosY: MutableState<Float>,
    sampMenuScale: MutableState<Float>,
    voicePosX: MutableState<Float>,
    voicePosY: MutableState<Float>,
    voiceScale: MutableState<Float>,
    isVoiceButtonVisible: MutableState<Boolean>,
    passengerPosX: MutableState<Float>,
    passengerPosY: MutableState<Float>,
    passengerScale: MutableState<Float>,
    isVehiclePanelVisible: MutableState<Boolean>,
    isEngineBtnVisible: MutableState<Boolean>,
    cmdEngine: MutableState<String>,
    isLightBtnVisible: MutableState<Boolean>,
    cmdLight: MutableState<String>,
    isLockBtnVisible: MutableState<Boolean>,
    cmdLock: MutableState<String>,
    vehiclePanelPosX: MutableState<Float>,
    vehiclePanelPosY: MutableState<Float>,
    vehiclePanelScale: MutableState<Float>,
    isFpsCounter: MutableState<Boolean>,
    isPCMoney: MutableState<Boolean>,
    fpsLimit: MutableState<Int>,
    drawDistance: MutableState<Int>,
    shadowQuality: MutableState<Int>,
    miniMapScale: MutableState<Float> = mutableStateOf(8.5f),
    miniMapPosX: MutableState<Float> = mutableStateOf(0f),
    miniMapPosY: MutableState<Float> = mutableStateOf(0f),
    isCustomHudEnabled: MutableState<Boolean> = mutableStateOf(true),
    hudPosX: MutableState<Float> = mutableStateOf(0f),
    hudPosY: MutableState<Float> = mutableStateOf(0f),
    hudScale: MutableState<Float> = mutableStateOf(1f),
    hpPosX: MutableState<Float> = mutableStateOf(0f),
    hpPosY: MutableState<Float> = mutableStateOf(0f),
    hpScale: MutableState<Float> = mutableStateOf(1f),
    isHpVisible: MutableState<Boolean> = mutableStateOf(true),
    shieldPosX: MutableState<Float> = mutableStateOf(0f),
    shieldPosY: MutableState<Float> = mutableStateOf(0f),
    shieldScale: MutableState<Float> = mutableStateOf(1f),
    isShieldVisible: MutableState<Boolean> = mutableStateOf(true),
    breathPosX: MutableState<Float> = mutableStateOf(0f),
    breathPosY: MutableState<Float> = mutableStateOf(0f),
    breathScale: MutableState<Float> = mutableStateOf(1f),
    isBreathVisible: MutableState<Boolean> = mutableStateOf(true),
    moneyPosX: MutableState<Float> = mutableStateOf(0f),
    moneyPosY: MutableState<Float> = mutableStateOf(0f),
    moneyScale: MutableState<Float> = mutableStateOf(1f),
    isMoneyVisible: MutableState<Boolean> = mutableStateOf(true),
    weaponPosX: MutableState<Float> = mutableStateOf(0f),
    weaponPosY: MutableState<Float> = mutableStateOf(0f),
    weaponScale: MutableState<Float> = mutableStateOf(1f),
    isWeaponVisible: MutableState<Boolean> = mutableStateOf(true),
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabTitles = listOf(
        stringResource(R.string.tab_general),
        stringResource(R.string.tab_chat_map),
        stringResource(R.string.tab_hud),
        stringResource(R.string.tab_vehicle)
    )
    val configuration = LocalConfiguration.current
    val realScreenWidthDp =
        maxOf(configuration.screenWidthDp, configuration.screenHeightDp).toFloat()
            .coerceAtLeast(320f)
    val realScreenHeightDp =
        minOf(configuration.screenWidthDp, configuration.screenHeightDp).toFloat()
            .coerceAtLeast(180f)

    val renderLivePreview: @Composable () -> Unit = {
        InGameLiveHudPreviewBox(
            isCustomHudEnabled = isCustomHudEnabled.value,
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
            miniMapPosX = miniMapPosX.value,
            miniMapPosY = miniMapPosY.value,
            miniMapScale = miniMapScale.value,
            isPCMoney = isPCMoney.value,
            chatPosX = chatPosX.value,
            chatPosY = chatPosY.value,
            chatScale = chatScale.value,
            isChatBackground = isChatBackground.value,
            chatFontWeight = chatFontWeight.value,
            sampMenuPosX = sampMenuPosX.value,
            sampMenuPosY = sampMenuPosY.value,
            sampMenuScale = sampMenuScale.value,
            voicePosX = voicePosX.value,
            voicePosY = voicePosY.value,
            voiceScale = voiceScale.value,
            isVoiceButtonVisible = isVoiceButtonVisible.value,
            passengerPosX = passengerPosX.value,
            passengerPosY = passengerPosY.value,
            passengerScale = passengerScale.value,
            vehiclePanelPosX = vehiclePanelPosX.value,
            vehiclePanelPosY = vehiclePanelPosY.value,
            vehiclePanelScale = vehiclePanelScale.value,
            isVehiclePanelVisible = isVehiclePanelVisible.value,
            isEngineBtnVisible = isEngineBtnVisible.value,
            isLightBtnVisible = isLightBtnVisible.value,
            isLockBtnVisible = isLockBtnVisible.value
        )
    }

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(250)) + scaleIn(
            initialScale = 0.88f,
            animationSpec = spring(dampingRatio = 0.75f, stiffness = 380f)
        ),
        exit = fadeOut(tween(200)) + scaleOut(
            targetScale = 0.92f,
            animationSpec = tween(200)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xBB000000))
                .clickable { onClose() },
            contentAlignment = Alignment.Center
        ) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .fillMaxHeight(0.90f)
                    .clickable(enabled = false) {},
                shape = RoundedCornerShape(24.dp),
                backgroundColor = Color(0xF50F172A),
                borderColor = Color(0xFF4ADE80)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.settings_title),
                            color = Color(0xFF4ADE80),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = onClose) {
                            Text(
                                text = "✕",
                                color = Color(0xFFF8FAFC),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1E293B))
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
                                    .background(if (isSelected) Color(0xFF22C55E) else Color.Transparent)
                                    .clickable { selectedTab = index },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = title,
                                    color = if (isSelected) Color(0xFF0F172A) else Color(0xFF94A3B8),
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = Color(0x30FFFFFF))
                    Spacer(modifier = Modifier.height(12.dp))

                    val scrollState = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(scrollState),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        when (selectedTab) {
                            0 -> {
                                SettingsSection(title = stringResource(R.string.settings_perf_section)) {
                                    Text(
                                        text = stringResource(R.string.settings_fps_sub),
                                        color = Color(0xFF94A3B8),
                                        fontSize = 11.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Column {
                                        Text(
                                            text = stringResource(R.string.settings_fps_limit),
                                            color = Color(0xFFF8FAFC),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            val fpsOpts = listOf(
                                                30 to stringResource(R.string.fps_30_cool),
                                                60 to stringResource(R.string.fps_60_normal)
                                            )
                                            fpsOpts.forEach { (fpsVal, fpsName) ->
                                                val isSelected = fpsLimit.value == fpsVal
                                                GlassHudButton(
                                                    text = fpsName,
                                                    onClick = { 
                                                        if (fpsVal <= 60) {
                                                            fpsLimit.value = fpsVal
                                                        }
                                                    },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(38.dp),
                                                    backgroundColor = if (isSelected) Color(
                                                        0xFF22C55E
                                                    ) else Color(0x30FFFFFF)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Column {
                                        Text(
                                            text = stringResource(R.string.settings_draw_distance),
                                            color = Color(0xFFF8FAFC),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            val drawOpts = listOf(
                                                0 to stringResource(R.string.draw_dist_low),
                                                1 to stringResource(R.string.draw_dist_med),
                                                2 to stringResource(R.string.draw_dist_high)
                                            )
                                            drawOpts.forEach { (dVal, dName) ->
                                                val isSelected = drawDistance.value == dVal
                                                GlassHudButton(
                                                    text = dName,
                                                    onClick = { drawDistance.value = dVal },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(38.dp),
                                                    backgroundColor = if (isSelected) Color(
                                                        0xFF22C55E
                                                    ) else Color(0x30FFFFFF)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Column {
                                        Text(
                                            text = stringResource(R.string.settings_shadows),
                                            color = Color(0xFFF8FAFC),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            val shdOpts = listOf(
                                                0 to stringResource(R.string.settings_shadow_off),
                                                1 to stringResource(R.string.settings_shadow_medium),
                                                2 to stringResource(R.string.settings_shadow_high)
                                            )
                                            shdOpts.forEach { (sVal, sName) ->
                                                val isSelected = shadowQuality.value == sVal
                                                GlassHudButton(
                                                    text = sName,
                                                    onClick = { shadowQuality.value = sVal },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(38.dp),
                                                    backgroundColor = if (isSelected) Color(
                                                        0xFF22C55E
                                                    ) else Color(0x30FFFFFF)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))
                                    SettingsToggle(
                                        label = stringResource(R.string.settings_fps_counter_label),
                                        checked = isFpsCounter.value,
                                        onCheckedChange = { isFpsCounter.value = it }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    SettingsToggle(
                                        label = stringResource(R.string.settings_pc_money_label),
                                        checked = isPCMoney.value,
                                        onCheckedChange = { isPCMoney.value = it }
                                    )
                                }
                            }

                            1 -> {
                                renderLivePreview()
                                Spacer(modifier = Modifier.height(8.dp))

                                SettingsSection(title = stringResource(R.string.settings_chat_section_label)) {
                                    SettingsToggle(
                                        label = stringResource(R.string.settings_chat_bg_label),
                                        checked = isChatBackground.value,
                                        onCheckedChange = { isChatBackground.value = it }
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))

                                    Column {
                                        Text(
                                            text = stringResource(R.string.settings_chat_font_weight_label),
                                            color = Color(0xFFF8FAFC),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            val weights = listOf(
                                                stringResource(R.string.settings_chat_weight_normal),
                                                stringResource(R.string.settings_chat_weight_medium),
                                                stringResource(R.string.settings_chat_weight_bold)
                                            )
                                            weights.forEachIndexed { wIndex, wName ->
                                                val isWSelected = chatFontWeight.value == wIndex
                                                GlassHudButton(
                                                    text = wName,
                                                    onClick = { chatFontWeight.value = wIndex },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(38.dp),
                                                    backgroundColor = if (isWSelected) Color(
                                                        0xFF22C55E
                                                    ) else Color(0x30FFFFFF)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_chat_pos_x_label),
                                        value = chatPosX.value,
                                        onValueChange = { chatPosX.value = it },
                                        valueRange = 0f..realScreenWidthDp
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_chat_pos_y_label),
                                        value = chatPosY.value,
                                        onValueChange = { chatPosY.value = it },
                                        valueRange = 0f..realScreenHeightDp
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_chat_scale_label),
                                        value = chatScale.value,
                                        onValueChange = { chatScale.value = it },
                                        valueRange = 0.5f..1.8f
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))
                                    HorizontalDivider(color = Color(0xFFCBD5E1))
                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = stringResource(R.string.settings_minimap_section_label),
                                        color = Color(0xFFF8FAFC),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_minimap_pos_x_label),
                                        value = miniMapPosX.value,
                                        onValueChange = { miniMapPosX.value = it },
                                        valueRange = -500f..500f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_minimap_pos_y_label),
                                        value = miniMapPosY.value,
                                        onValueChange = { miniMapPosY.value = it },
                                        valueRange = -500f..500f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_minimap_scale_label),
                                        value = miniMapScale.value,
                                        onValueChange = { miniMapScale.value = it },
                                        valueRange = 3f..15f
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))
                                    HorizontalDivider(color = Color(0xFFCBD5E1))
                                    Spacer(modifier = Modifier.height(12.dp))

                                    val context = LocalContext.current
                                    var macroLabelInput by remember { mutableStateOf("") }
                                    var macroCommandInput by remember { mutableStateOf("") }

                                    SettingsSection(title = stringResource(R.string.settings_macro_binder_title)) {
                                        Text(
                                            text = stringResource(R.string.settings_macro_binder_sub),
                                            color = Color(0xFF64748B),
                                            fontSize = 11.sp
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedTextField(
                                                value = macroLabelInput,
                                                onValueChange = { macroLabelInput = it },
                                                placeholder = {
                                                    Text(
                                                        stringResource(R.string.settings_macro_title_hint),
                                                        color = Color(0xFF94A3B8),
                                                        fontSize = 11.sp
                                                    )
                                                },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedTextField(
                                                value = macroCommandInput,
                                                onValueChange = { macroCommandInput = it },
                                                placeholder = {
                                                    Text(
                                                        stringResource(R.string.settings_macro_cmd_hint),
                                                        color = Color(0xFF94A3B8),
                                                        fontSize = 11.sp
                                                    )
                                                },
                                                singleLine = true,
                                                modifier = Modifier.weight(1.2f)
                                            )
                                            Button(
                                                onClick = {
                                                    if (macroLabelInput.isNotBlank() && macroCommandInput.isNotBlank()) {
                                                        val newItem = MacroItem(
                                                            id = System.currentTimeMillis()
                                                                .toString(),
                                                            label = macroLabelInput.trim(),
                                                            command = macroCommandInput.trim()
                                                        )
                                                        val updated = userMacros.value + newItem
                                                        userMacros.value = updated
                                                        MacroManager.saveMacros(context, updated)
                                                        macroLabelInput = ""
                                                        macroCommandInput = ""
                                                    }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color(
                                                        0xFF4ADE80
                                                    )
                                                )
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.settings_macro_add_btn),
                                                    color = Color(0xFF062C12),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            userMacros.value.forEach { macro ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color(0xFFE2E8F0))
                                                        .padding(
                                                            horizontal = 10.dp,
                                                            vertical = 6.dp
                                                        ),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(
                                                            8.dp
                                                        ),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = macro.label,
                                                            color = Color(0xFF15803D),
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 12.sp
                                                        )
                                                        Text(
                                                            text = "(${macro.command})",
                                                            color = Color(0xFF64748B),
                                                            fontSize = 11.sp
                                                        )
                                                    }
                                                    IconButton(
                                                        onClick = {
                                                            val updated =
                                                                userMacros.value.filter { it.id != macro.id }
                                                            userMacros.value = updated
                                                            MacroManager.saveMacros(
                                                                context,
                                                                updated
                                                            )
                                                        },
                                                        modifier = Modifier.size(28.dp)
                                                    ) {
                                                        Text(
                                                            text = "✕",
                                                            color = Color(0xFFEF4444),
                                                            fontSize = 14.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            2 -> {
                                renderLivePreview()
                                Spacer(modifier = Modifier.height(14.dp))

                                SettingsSection(title = stringResource(R.string.settings_hud_controls_title)) {
                                    Text(
                                        text = stringResource(R.string.settings_custom_hud_pro),
                                        color = Color(0xFF34D399),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    SettingsToggle(
                                        label = stringResource(R.string.settings_enable_custom_hud),
                                        checked = isCustomHudEnabled.value,
                                        onCheckedChange = {
                                            isCustomHudEnabled.value = it
                                            SAMP.getInstance()?.setCustomHudEnabled(it)
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_hud_pos_x_label),
                                        value = hudPosX.value,
                                        onValueChange = { hudPosX.value = it },
                                        valueRange = -500f..500f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_hud_pos_y_label),
                                        value = hudPosY.value,
                                        onValueChange = { hudPosY.value = it },
                                        valueRange = -500f..500f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_hud_scale_label),
                                        value = hudScale.value,
                                        onValueChange = { hudScale.value = it },
                                        valueRange = 0.5f..1.8f
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = stringResource(R.string.settings_minimap_settings_title),
                                        color = Color(0xFF38BDF8),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    SettingsSlider(
                                        label = stringResource(
                                            R.string.settings_minimap_zoom_format,
                                            miniMapScale.value
                                        ),
                                        value = miniMapScale.value,
                                        onValueChange = { miniMapScale.value = it },
                                        valueRange = 4.0f..14.0f
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = stringResource(R.string.settings_hp_gauge_title),
                                        color = Color(0xFFF87171),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    SettingsToggle(
                                        label = stringResource(R.string.settings_show_hp_gauge),
                                        checked = isHpVisible.value,
                                        onCheckedChange = { isHpVisible.value = it }
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_hp_pos_x),
                                        value = hpPosX.value,
                                        onValueChange = { hpPosX.value = it },
                                        valueRange = -300f..300f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_hp_pos_y),
                                        value = hpPosY.value,
                                        onValueChange = { hpPosY.value = it },
                                        valueRange = -300f..300f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_hp_scale),
                                        value = hpScale.value,
                                        onValueChange = { hpScale.value = it },
                                        valueRange = 0.5f..1.8f
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = stringResource(R.string.settings_shield_gauge_title),
                                        color = Color(0xFF60A5FA),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    SettingsToggle(
                                        label = stringResource(R.string.settings_show_shield_gauge),
                                        checked = isShieldVisible.value,
                                        onCheckedChange = { isShieldVisible.value = it }
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_shield_pos_x),
                                        value = shieldPosX.value,
                                        onValueChange = { shieldPosX.value = it },
                                        valueRange = -300f..300f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_shield_pos_y),
                                        value = shieldPosY.value,
                                        onValueChange = { shieldPosY.value = it },
                                        valueRange = -300f..300f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_shield_scale),
                                        value = shieldScale.value,
                                        onValueChange = { shieldScale.value = it },
                                        valueRange = 0.5f..1.8f
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = stringResource(R.string.settings_breath_gauge_title),
                                        color = Color(0xFF22D3EE),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    SettingsToggle(
                                        label = stringResource(R.string.settings_breath_show),
                                        checked = isBreathVisible.value,
                                        onCheckedChange = { isBreathVisible.value = it }
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_breath_pos_x),
                                        value = breathPosX.value,
                                        onValueChange = { breathPosX.value = it },
                                        valueRange = -300f..300f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_breath_pos_y),
                                        value = breathPosY.value,
                                        onValueChange = { breathPosY.value = it },
                                        valueRange = -300f..300f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_breath_scale),
                                        value = breathScale.value,
                                        onValueChange = { breathScale.value = it },
                                        valueRange = 0.5f..1.8f
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = stringResource(R.string.settings_money_title),
                                        color = Color(0xFF34D399),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    SettingsToggle(
                                        label = stringResource(R.string.settings_show_money),
                                        checked = isMoneyVisible.value,
                                        onCheckedChange = { isMoneyVisible.value = it }
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_money_pos_x),
                                        value = moneyPosX.value,
                                        onValueChange = { moneyPosX.value = it },
                                        valueRange = -300f..300f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_money_pos_y),
                                        value = moneyPosY.value,
                                        onValueChange = { moneyPosY.value = it },
                                        valueRange = -300f..300f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_money_scale),
                                        value = moneyScale.value,
                                        onValueChange = { moneyScale.value = it },
                                        valueRange = 0.5f..1.8f
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = stringResource(R.string.settings_weapon_title),
                                        color = Color(0xFFFBBF24),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    SettingsToggle(
                                        label = stringResource(R.string.settings_show_weapon),
                                        checked = isWeaponVisible.value,
                                        onCheckedChange = { isWeaponVisible.value = it }
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_weapon_pos_x),
                                        value = weaponPosX.value,
                                        onValueChange = { weaponPosX.value = it },
                                        valueRange = -300f..300f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_weapon_pos_y),
                                        value = weaponPosY.value,
                                        onValueChange = { weaponPosY.value = it },
                                        valueRange = -300f..300f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_weapon_scale),
                                        value = weaponScale.value,
                                        onValueChange = { weaponScale.value = it },
                                        valueRange = 0.5f..1.8f
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))
                                    GlassHudButton(
                                        text = stringResource(R.string.settings_reset_hud_btn),
                                        onClick = {
                                            hudPosX.value = 0f
                                            hudPosY.value = 0f
                                            hudScale.value = 1f
                                            hpPosX.value = 0f
                                            hpPosY.value = 0f
                                            hpScale.value = 1f
                                            shieldPosX.value = 0f
                                            shieldPosY.value = 0f
                                            shieldScale.value = 1f
                                            breathPosX.value = 0f
                                            breathPosY.value = 0f
                                            breathScale.value = 1f
                                            moneyPosX.value = 0f
                                            moneyPosY.value = 0f
                                            moneyScale.value = 1f
                                            weaponPosX.value = 0f
                                            weaponPosY.value = 0f
                                            weaponScale.value = 1f
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(42.dp),
                                        backgroundColor = Color(0x99DC2626)
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = stringResource(R.string.settings_voice_chat_title_sec),
                                        color = Color(0xFF38BDF8),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    SettingsToggle(
                                        label = stringResource(R.string.settings_voice_chat_btn_show),
                                        checked = isVoiceButtonVisible.value,
                                        onCheckedChange = { isVoiceButtonVisible.value = it }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_voice_pos_x),
                                        value = voicePosX.value,
                                        onValueChange = { voicePosX.value = it },
                                        valueRange = -500f..500f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_voice_pos_y),
                                        value = voicePosY.value,
                                        onValueChange = { voicePosY.value = it },
                                        valueRange = -500f..500f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_voice_scale_label),
                                        value = voiceScale.value,
                                        onValueChange = { voiceScale.value = it },
                                        valueRange = 0.5f..1.8f
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = stringResource(R.string.settings_samp_menu_title),
                                        color = Color(0xFF38BDF8),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_samp_menu_pos_x),
                                        value = sampMenuPosX.value,
                                        onValueChange = { sampMenuPosX.value = it },
                                        valueRange = -500f..500f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_samp_menu_pos_y),
                                        value = sampMenuPosY.value,
                                        onValueChange = { sampMenuPosY.value = it },
                                        valueRange = -500f..500f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_samp_menu_scale),
                                        value = sampMenuScale.value,
                                        onValueChange = { sampMenuScale.value = it },
                                        valueRange = 0.5f..1.8f
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = stringResource(R.string.settings_passenger_title),
                                        color = Color(0xFF38BDF8),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_passenger_pos_x),
                                        value = passengerPosX.value,
                                        onValueChange = { passengerPosX.value = it },
                                        valueRange = -500f..500f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_passenger_pos_y),
                                        value = passengerPosY.value,
                                        onValueChange = { passengerPosY.value = it },
                                        valueRange = -500f..500f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_passenger_scale_label),
                                        value = passengerScale.value,
                                        onValueChange = { passengerScale.value = it },
                                        valueRange = 0.5f..1.8f
                                    )
                                }
                            }

                            3 -> {
                                renderLivePreview()
                                Spacer(modifier = Modifier.height(8.dp))

                                SettingsSection(title = stringResource(R.string.settings_vehicle_panel_section)) {
                                    SettingsToggle(
                                        label = stringResource(R.string.settings_vehicle_panel_show),
                                        checked = isVehiclePanelVisible.value,
                                        onCheckedChange = { isVehiclePanelVisible.value = it }
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    SettingsToggle(
                                        label = stringResource(R.string.settings_engine_btn_show),
                                        checked = isEngineBtnVisible.value,
                                        onCheckedChange = { isEngineBtnVisible.value = it }
                                    )
                                    SettingsCommandField(
                                        label = stringResource(R.string.settings_engine_cmd_label),
                                        value = cmdEngine.value,
                                        onValueChange = { cmdEngine.value = it }
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    SettingsToggle(
                                        label = stringResource(R.string.settings_lights_btn_show),
                                        checked = isLightBtnVisible.value,
                                        onCheckedChange = { isLightBtnVisible.value = it }
                                    )
                                    SettingsCommandField(
                                        label = stringResource(R.string.settings_lights_cmd_label),
                                        value = cmdLight.value,
                                        onValueChange = { cmdLight.value = it }
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    SettingsToggle(
                                        label = stringResource(R.string.settings_lock_btn_show),
                                        checked = isLockBtnVisible.value,
                                        onCheckedChange = { isLockBtnVisible.value = it }
                                    )
                                    SettingsCommandField(
                                        label = stringResource(R.string.settings_lock_cmd_label),
                                        value = cmdLock.value,
                                        onValueChange = { cmdLock.value = it }
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = stringResource(R.string.settings_vehicle_panel_pos_size),
                                        color = Color(0xFF38BDF8),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    SettingsSlider(
                                        label = stringResource(R.string.settings_vehicle_panel_pos_x_label),
                                        value = vehiclePanelPosX.value,
                                        onValueChange = { vehiclePanelPosX.value = it },
                                        valueRange = -500f..500f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_vehicle_panel_pos_y_label),
                                        value = vehiclePanelPosY.value,
                                        onValueChange = { vehiclePanelPosY.value = it },
                                        valueRange = -500f..500f
                                    )
                                    SettingsSlider(
                                        label = stringResource(R.string.settings_vehicle_panel_scale_label),
                                        value = vehiclePanelScale.value,
                                        onValueChange = { vehiclePanelScale.value = it },
                                        valueRange = 0.5f..1.8f
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        GlassHudButton(
                            text = stringResource(R.string.settings_save_exit_btn),
                            onClick = onClose,
                            modifier = Modifier
                                .width(180.dp)
                                .height(42.dp),
                            backgroundColor = Color(0xFF4ADE80)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(
            text = title,
            color = Color(0xFF34D399),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

@Composable
fun SettingsCommandField(label: String, value: String, onValueChange: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = Color(0xFFF8FAFC), fontSize = 12.sp)
        GlassCard(
            modifier = Modifier
                .width(160.dp)
                .height(36.dp),
            shape = RoundedCornerShape(8.dp),
            backgroundColor = Color(0xFF1E293B),
            borderColor = Color(0x5038BDF8)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    cursorBrush = SolidColor(Color(0xFF34D399)),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun SettingsSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
) {
    val safeValue = value.coerceIn(valueRange.start, valueRange.endInclusive)
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = label, color = Color(0xFFF8FAFC), fontSize = 13.sp)
            Text(
                text = "%.2f".format(safeValue),
                color = Color(0xFF4ADE80),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = safeValue,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFF4ADE80),
                activeTrackColor = Color(0xFF22C55E),
                inactiveTrackColor = Color(0x40FFFFFF)
            )
        )
    }
}

@Composable
fun SettingsToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = Color(0xFFF8FAFC), fontSize = 13.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF4ADE80),
                checkedTrackColor = Color(0xFF15803D),
                uncheckedThumbColor = Color(0xFF94A3B8),
                uncheckedTrackColor = Color(0xFF1E293B)
            )
        )
    }
}

@Composable
fun InGameLiveHudPreviewBox(
    isCustomHudEnabled: Boolean,
    hudPosX: Float,
    hudPosY: Float,
    hudScale: Float,
    hpPosX: Float,
    hpPosY: Float,
    hpScale: Float,
    isHpVisible: Boolean,
    shieldPosX: Float,
    shieldPosY: Float,
    shieldScale: Float,
    isShieldVisible: Boolean,
    breathPosX: Float,
    breathPosY: Float,
    breathScale: Float,
    isBreathVisible: Boolean,
    moneyPosX: Float,
    moneyPosY: Float,
    moneyScale: Float,
    isMoneyVisible: Boolean,
    weaponPosX: Float,
    weaponPosY: Float,
    weaponScale: Float,
    isWeaponVisible: Boolean,
    miniMapPosX: Float,
    miniMapPosY: Float,
    miniMapScale: Float,
    isPCMoney: Boolean,
    chatPosX: Float,
    chatPosY: Float,
    chatScale: Float,
    isChatBackground: Boolean,
    chatFontWeight: Int,
    sampMenuPosX: Float = 0f,
    sampMenuPosY: Float = 0f,
    sampMenuScale: Float = 1f,
    voicePosX: Float = 0f,
    voicePosY: Float = 0f,
    voiceScale: Float = 1f,
    isVoiceButtonVisible: Boolean = true,
    passengerPosX: Float = 0f,
    passengerPosY: Float = 0f,
    passengerScale: Float = 1f,
    vehiclePanelPosX: Float = 0f,
    vehiclePanelPosY: Float = 0f,
    vehiclePanelScale: Float = 1f,
    isVehiclePanelVisible: Boolean = true,
    isEngineBtnVisible: Boolean = true,
    isLightBtnVisible: Boolean = true,
    isLockBtnVisible: Boolean = true
) {
    val configuration = LocalConfiguration.current
    val realScreenWidthDp = maxOf(configuration.screenWidthDp, configuration.screenHeightDp).toFloat().coerceAtLeast(320f)
    val realScreenHeightDp = minOf(configuration.screenWidthDp, configuration.screenHeightDp).toFloat().coerceAtLeast(180f)
    val screenAspectRatio = realScreenWidthDp / realScreenHeightDp

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_hud_canvas_preview, realScreenWidthDp.toInt(), realScreenHeightDp.toInt()),
            color = Color(0xFF38BDF8),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(screenAspectRatio)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF0F172A))
                    .border(1.5.dp, Color(0xFF38BDF8), RoundedCornerShape(16.dp))
            ) {
                val scaleFactor = maxWidth.value / realScreenWidthDp

                Image(
                    painter = painterResource(id = R.drawable.game_preview_bg),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .wrapContentSize(align = Alignment.TopStart, unbounded = true)
                        .size(realScreenWidthDp.dp, realScreenHeightDp.dp)
                        .graphicsLayer {
                            scaleX = scaleFactor
                            scaleY = scaleFactor
                            transformOrigin = TransformOrigin(0f, 0f)
                        }
                ) {
                    // 1. MiniMap Component
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = miniMapPosX.dp, y = miniMapPosY.dp)
                            .padding(start = 14.dp, top = 14.dp)
                    ) {
                        GlassmorphismMiniMap(
                            playerX = 1200f,
                            playerY = -1400f,
                            playerHeading = 45f,
                            isSatelliteMap = false,
                            is3DMap = true,
                            miniMapScale = miniMapScale,
                            targetWorldX = null,
                            targetWorldY = null,
                            onMapClick = {}
                        )
                    }

                    // 2. Chat Component
                    val sampleMessages = remember {
                        listOf(
                            ChatMessageItem(
                                id = 1L,
                                sender = "[SAMP]",
                                senderColor = Color(0xFF38BDF8),
                                message = "Connected to Server...",
                                textColor = Color.White
                            ),
                            ChatMessageItem(
                                id = 2L,
                                sender = "Mati_Mdy (5)",
                                senderColor = Color.Yellow,
                                message = "پیش‌نمایش دقیق جایگاه چت در بازی",
                                textColor = Color.White
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .padding(start = chatPosX.dp, top = chatPosY.dp)
                            .scale(chatScale)
                    ) {
                        GlassmorphismChatBox(
                            messages = sampleMessages,
                            onChatClick = {},
                            isChatBackground = isChatBackground,
                            chatFontWeight = chatFontWeight
                        )
                    }

                    // 3. Custom Game HUD Overlay (Health, Shield/Armour, Breath/Oxygen, Money, Weapon)
                    if (isCustomHudEnabled) {
                        CustomGameHudOverlay(
                            health = 100f,
                            maxHealth = 100f,
                            armour = 80f,
                            breath = 100f,
                            money = 1250000,
                            weaponId = 30,
                            ammo = 120,
                            inClip = 30,
                            isPCMoneyStyle = isPCMoney,
                            showPreview = true,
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
                            isWeaponVisible = isWeaponVisible
                        )
                    }

                    // 4. Game Overlay Controls (SAMP Menu, Voice Button, Passenger Button, Vehicle Panel)
                    GameOverlayControls(
                        isVoiceActive = false,
                        isNearVehicle = true,
                        isInVehicle = true,
                        isVoiceButtonVisible = isVoiceButtonVisible,
                        isVehiclePanelVisible = isVehiclePanelVisible,
                        isEngineBtnVisible = isEngineBtnVisible,
                        isLightBtnVisible = isLightBtnVisible,
                        isLockBtnVisible = isLockBtnVisible,
                        onVoicePressChanged = {},
                        onPassengerClick = {},
                        onEngineClick = {},
                        onLightClick = {},
                        onKeyClick = {},
                        onKeyPress = {},
                        sampMenuPosX = sampMenuPosX,
                        sampMenuPosY = sampMenuPosY,
                        sampMenuScale = sampMenuScale,
                        voicePosX = voicePosX,
                        voicePosY = voicePosY,
                        voiceScale = voiceScale,
                        passengerPosX = passengerPosX,
                        passengerPosY = passengerPosY,
                        passengerScale = passengerScale,
                        vehiclePanelPosX = vehiclePanelPosX,
                        vehiclePanelPosY = vehiclePanelPosY,
                        vehiclePanelScale = vehiclePanelScale,
                        showSampMenu = true,
                        isPreview = true
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 800, heightDp = 480)
@Composable
fun PreviewSettings() {
    GlassmorphismSettingsScreen(
        isVisible = true,
        onClose = {},
        userMacros = remember { mutableStateOf(emptyList()) },
        chatPosX = remember { mutableStateOf(10f) },
        chatPosY = remember { mutableStateOf(10f) },
        chatScale = remember { mutableStateOf(1f) },
        isChatBackground = remember { mutableStateOf(true) },
        chatFontWeight = remember { mutableStateOf(1) },
        sampMenuPosX = remember { mutableStateOf(0f) },
        sampMenuPosY = remember { mutableStateOf(0f) },
        sampMenuScale = remember { mutableStateOf(1f) },
        voicePosX = remember { mutableStateOf(0f) },
        voicePosY = remember { mutableStateOf(0f) },
        voiceScale = remember { mutableStateOf(1f) },
        isVoiceButtonVisible = remember { mutableStateOf(true) },
        passengerPosX = remember { mutableStateOf(0f) },
        passengerPosY = remember { mutableStateOf(0f) },
        passengerScale = remember { mutableStateOf(1f) },
        isVehiclePanelVisible = remember { mutableStateOf(true) },
        isEngineBtnVisible = remember { mutableStateOf(true) },
        cmdEngine = remember { mutableStateOf("/engine") },
        isLightBtnVisible = remember { mutableStateOf(true) },
        cmdLight = remember { mutableStateOf("/light") },
        isLockBtnVisible = remember { mutableStateOf(true) },
        cmdLock = remember { mutableStateOf("/key") },
        vehiclePanelPosX = remember { mutableStateOf(0f) },
        vehiclePanelPosY = remember { mutableStateOf(0f) },
        vehiclePanelScale = remember { mutableStateOf(1f) },
        isFpsCounter = remember { mutableStateOf(true) },
        isPCMoney = remember { mutableStateOf(false) },
        fpsLimit = remember { mutableStateOf(60) },
        drawDistance = remember { mutableStateOf(1) },
        shadowQuality = remember { mutableStateOf(1) },
        isCustomHudEnabled = remember { mutableStateOf(true) },
        hudPosX = remember { mutableStateOf(0f) },
        hudPosY = remember { mutableStateOf(0f) },
        hudScale = remember { mutableStateOf(1f) }
    )
}