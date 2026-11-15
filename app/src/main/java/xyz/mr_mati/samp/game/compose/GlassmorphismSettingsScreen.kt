package xyz.mr_mati.samp.game.ui.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GlassmorphismSettingsScreen(
    isVisible: Boolean,
    onClose: () -> Unit,
    // Chat Settings
    chatPosX: MutableState<Float>,
    chatPosY: MutableState<Float>,
    chatScale: MutableState<Float>,
    isChatBackground: MutableState<Boolean>,
    chatFontWeight: MutableState<Int>,
    // SAMP MENU Positioning & Scale
    sampMenuPosX: MutableState<Float>,
    sampMenuPosY: MutableState<Float>,
    sampMenuScale: MutableState<Float>,
    // VOICE Button Settings
    voicePosX: MutableState<Float>,
    voicePosY: MutableState<Float>,
    voiceScale: MutableState<Float>,
    isVoiceButtonVisible: MutableState<Boolean>,
    // PASSENGER Button Positioning & Scale
    passengerPosX: MutableState<Float>,
    passengerPosY: MutableState<Float>,
    passengerScale: MutableState<Float>,
    // Vehicle Panel Settings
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
    // System & Performance Settings
    isFpsCounter: MutableState<Boolean>,
    isPCMoney: MutableState<Boolean>,
    fpsLimit: MutableState<Int>,
    drawDistance: MutableState<Int>,
    shadowQuality: MutableState<Int>,
    miniMapScale: MutableState<Float> = mutableStateOf(8.5f),
    // Custom HUD Settings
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
    isWeaponVisible: MutableState<Boolean> = mutableStateOf(true)
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabTitles = listOf("عمومی و عملکرد", "چت", "رابط کاربری (HUD)", "ماشین")

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(250)) + scaleIn(initialScale = 0.88f, animationSpec = spring(dampingRatio = 0.75f, stiffness = 380f)),
        exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.92f, animationSpec = tween(200))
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
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "تنظیمات بازی و عملکرد (Settings)",
                        color = Color(0xFF4ADE80),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onClose) {
                        Text("✕", color = Color(0xFFF8FAFC), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Tab Navigation Bar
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

                // Settings Content Body
                val scrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    when (selectedTab) {
                        0 -> {
                            // 0. General & Performance Tab
                            SettingsSection(title = "تنظیمات عملکرد و بهینه‌سازی (Performance & FPS)") {
                                Text(
                                    text = "جهت جلوگیری از داغ شدن گوشی و افت فریم، حد فریم 30 یا 60 را انتخاب کنید.",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                // FPS Limit Option
                                Column {
                                    Text(text = "حد فریم (FPS Limit):", color = Color(0xFFF8FAFC), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        val fpsOpts = listOf(30 to "30 FPS (خنک)", 60 to "60 FPS (عادی)", 90 to "90 FPS (حداکثر)")
                                        fpsOpts.forEach { (fpsVal, fpsName) ->
                                            val isSelected = (fpsLimit.value == fpsVal)
                                            GlassHudButton(
                                                text = fpsName,
                                                onClick = { fpsLimit.value = fpsVal },
                                                modifier = Modifier.weight(1f).height(38.dp),
                                                backgroundColor = if (isSelected) Color(0xFF22C55E) else Color(0x30FFFFFF)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Draw Distance Option
                                Column {
                                    Text(text = "فاصله رندر اشیاء (Draw Distance):", color = Color(0xFFF8FAFC), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        val drawOpts = listOf(0 to "پایین (روان)", 1 to "متوسط", 2 to "زیاد")
                                        drawOpts.forEach { (dVal, dName) ->
                                            val isSelected = (drawDistance.value == dVal)
                                            GlassHudButton(
                                                text = dName,
                                                onClick = { drawDistance.value = dVal },
                                                modifier = Modifier.weight(1f).height(38.dp),
                                                backgroundColor = if (isSelected) Color(0xFF22C55E) else Color(0x30FFFFFF)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Shadow Quality Option
                                Column {
                                    Text(text = "کیفیت سایه‌ها (Shadow Quality):", color = Color(0xFFF8FAFC), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        val shdOpts = listOf(0 to "خاموش", 1 to "متوسط", 2 to "زیاد")
                                        shdOpts.forEach { (sVal, sName) ->
                                            val isSelected = (shadowQuality.value == sVal)
                                            GlassHudButton(
                                                text = sName,
                                                onClick = { shadowQuality.value = sVal },
                                                modifier = Modifier.weight(1f).height(38.dp),
                                                backgroundColor = if (isSelected) Color(0xFF22C55E) else Color(0x30FFFFFF)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                SettingsToggle(
                                    label = "نمایش فریم‌ریت (FPS Counter)",
                                    checked = isFpsCounter.value,
                                    onCheckedChange = { isFpsCounter.value = it }
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                SettingsToggle(
                                    label = "استایل پول کامپیوتر (PC Money Style)",
                                    checked = isPCMoney.value,
                                    onCheckedChange = { isPCMoney.value = it }
                                )
                            }
                        }
                        1 -> {
                            // 1. Chat Tab
                            SettingsSection(title = "تنظیمات چت (Chat Settings)") {
                                SettingsToggle(
                                    label = "پس زمینه چت (Glass Background)",
                                    checked = isChatBackground.value,
                                    onCheckedChange = { isChatBackground.value = it }
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                // Font Weight Selector
                                Column {
                                    Text(text = "ضخامت فونت چت (Chat Font Weight)", color = Color(0xFFF8FAFC), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        val weights = listOf("عادی (Normal)", "متوسط (Medium)", "بولد (Bold)")
                                        weights.forEachIndexed { wIndex, wName ->
                                            val isWSelected = (chatFontWeight.value == wIndex)
                                            GlassHudButton(
                                                text = wName,
                                                onClick = { chatFontWeight.value = wIndex },
                                                modifier = Modifier.weight(1f).height(38.dp),
                                                backgroundColor = if (isWSelected) Color(0xFF22C55E) else Color(0x30FFFFFF)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                SettingsSlider(label = "موقعیت افقی چت (X)", value = chatPosX.value, onValueChange = { chatPosX.value = it }, valueRange = 0f..1000f)
                                SettingsSlider(label = "موقعیت عمودی چت (Y)", value = chatPosY.value, onValueChange = { chatPosY.value = it }, valueRange = 0f..600f)
                                SettingsSlider(label = "مقیاس چت (Scale)", value = chatScale.value, onValueChange = { chatScale.value = it }, valueRange = 0.5f..1.8f)

                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider(color = Color(0xFFCBD5E1))
                                Spacer(modifier = Modifier.height(12.dp))

                                // Command Binder Macros Management
                                val context = androidx.compose.ui.platform.LocalContext.current
                                var macroLabelInput by remember { mutableStateOf("") }
                                var macroCommandInput by remember { mutableStateOf("") }
                                var currentMacrosList by remember { mutableStateOf(xyz.mr_mati.samp.launcher.util.MacroManager.getMacros(context)) }

                                SettingsSection(title = "بایندینگ دستورات سریع (Macro Command Binder)") {
                                    Text(
                                        text = "دستورات پرکاربرد خود را با یک عنوان کوتاه ثبت کنید تا روی دکمه‌های شیشه‌ای چت نمایش داده شوند.",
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
                                            placeholder = { Text("عنوان (مثلا: مدکیت)", color = Color(0xFF94A3B8), fontSize = 11.sp) },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = macroCommandInput,
                                            onValueChange = { macroCommandInput = it },
                                            placeholder = { Text("دستور (مثلا: /usemedkit)", color = Color(0xFF94A3B8), fontSize = 11.sp) },
                                            singleLine = true,
                                            modifier = Modifier.weight(1.2f)
                                        )
                                        Button(
                                            onClick = {
                                                if (macroLabelInput.isNotBlank() && macroCommandInput.isNotBlank()) {
                                                    val newItem = xyz.mr_mati.samp.launcher.util.MacroItem(
                                                        id = System.currentTimeMillis().toString(),
                                                        label = macroLabelInput.trim(),
                                                        command = macroCommandInput.trim()
                                                    )
                                                    val updated = currentMacrosList + newItem
                                                    currentMacrosList = updated
                                                    xyz.mr_mati.samp.launcher.util.MacroManager.saveMacros(context, updated)
                                                    macroLabelInput = ""
                                                    macroCommandInput = ""
                                                }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4ADE80))
                                        ) {
                                            Text("+ ثبت", color = Color(0xFF062C12), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        currentMacrosList.forEach { macro ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFFE2E8F0))
                                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(text = macro.label, color = Color(0xFF15803D), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                    Text(text = "(${macro.command})", color = Color(0xFF64748B), fontSize = 11.sp)
                                                }
                                                IconButton(
                                                    onClick = {
                                                        val updated = currentMacrosList.filter { it.id != macro.id }
                                                        currentMacrosList = updated
                                                        xyz.mr_mati.samp.launcher.util.MacroManager.saveMacros(context, updated)
                                                    },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Text("✕", color = Color(0xFFEF4444), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        2 -> {
                            // 2. HUD Tab
                            SettingsSection(title = "تنظیمات هاد اختصاصی و دکمه‌ها (HUD & Controls)") {
                                Text(text = "هاد حرفه‌ای جدید (Custom Professional HUD)", color = Color(0xFF34D399), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                SettingsToggle(
                                    label = "فعال‌سازی هاد اختصاصی (Custom HUD)",
                                    checked = isCustomHudEnabled.value,
                                    onCheckedChange = {
                                        isCustomHudEnabled.value = it
                                        xyz.mr_mati.samp.game.SAMP.getInstance()?.setCustomHudEnabled(it)
                                    }
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                SettingsSlider(label = "موقعیت افقی کل هاد (X)", value = hudPosX.value, onValueChange = { hudPosX.value = it }, valueRange = -500f..500f)
                                SettingsSlider(label = "موقعیت عمودی کل هاد (Y)", value = hudPosY.value, onValueChange = { hudPosY.value = it }, valueRange = -500f..500f)
                                SettingsSlider(label = "مقیاس کل هاد (Scale)", value = hudScale.value, onValueChange = { hudScale.value = it }, valueRange = 0.5f..1.8f)

                                Spacer(modifier = Modifier.height(14.dp))
                                Text(text = "تنظیمات مینی‌مپ (Mini-Map Settings)", color = Color(0xFF38BDF8), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                SettingsSlider(
                                    label = String.format(java.util.Locale.US, "زوم مینی‌مپ (Mini-Map Zoom): %.1fx", miniMapScale.value),
                                    value = miniMapScale.value,
                                    onValueChange = { miniMapScale.value = it },
                                    valueRange = 4.0f..14.0f
                                )

                                Spacer(modifier = Modifier.height(14.dp))
                                Text(text = "تنظیمات اختصاصی نوار HP (Health Gauge)", color = Color(0xFFF87171), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                SettingsToggle(
                                    label = "نمایش نوار HP",
                                    checked = isHpVisible.value,
                                    onCheckedChange = { isHpVisible.value = it }
                                )
                                SettingsSlider(label = "موقعیت X نوار HP", value = hpPosX.value, onValueChange = { hpPosX.value = it }, valueRange = -300f..300f)
                                SettingsSlider(label = "موقعیت Y نوار HP", value = hpPosY.value, onValueChange = { hpPosY.value = it }, valueRange = -300f..300f)
                                SettingsSlider(label = "اندازه نوار HP", value = hpScale.value, onValueChange = { hpScale.value = it }, valueRange = 0.5f..1.8f)

                                Spacer(modifier = Modifier.height(14.dp))
                                Text(text = "تنظیمات اختصاصی نوار شیلد (Shield Gauge)", color = Color(0xFF60A5FA), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                SettingsToggle(
                                    label = "نمایش نوار شیلد",
                                    checked = isShieldVisible.value,
                                    onCheckedChange = { isShieldVisible.value = it }
                                )
                                SettingsSlider(label = "موقعیت X شیلد", value = shieldPosX.value, onValueChange = { shieldPosX.value = it }, valueRange = -300f..300f)
                                SettingsSlider(label = "موقعیت Y شیلد", value = shieldPosY.value, onValueChange = { shieldPosY.value = it }, valueRange = -300f..300f)
                                SettingsSlider(label = "اندازه شیلد", value = shieldScale.value, onValueChange = { shieldScale.value = it }, valueRange = 0.5f..1.8f)

                                Spacer(modifier = Modifier.height(14.dp))
                                Text(text = "تنظیمات اکسیژن و انرژی آب (Oxygen/Breath Gauge)", color = Color(0xFF22D3EE), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                SettingsToggle(
                                    label = "نمایش نوار انرژی اکسیژن زیر آب",
                                    checked = isBreathVisible.value,
                                    onCheckedChange = { isBreathVisible.value = it }
                                )
                                SettingsSlider(label = "موقعیت X اکسیژن", value = breathPosX.value, onValueChange = { breathPosX.value = it }, valueRange = -300f..300f)
                                SettingsSlider(label = "موقعیت Y اکسیژن", value = breathPosY.value, onValueChange = { breathPosY.value = it }, valueRange = -300f..300f)
                                SettingsSlider(label = "اندازه اکسیژن", value = breathScale.value, onValueChange = { breathScale.value = it }, valueRange = 0.5f..1.8f)

                                Spacer(modifier = Modifier.height(14.dp))
                                Text(text = "تنظیمات اختصاصی کارت پول (Money Display)", color = Color(0xFF34D399), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                SettingsToggle(
                                    label = "نمایش کارت پول",
                                    checked = isMoneyVisible.value,
                                    onCheckedChange = { isMoneyVisible.value = it }
                                )
                                SettingsSlider(label = "موقعیت X پول", value = moneyPosX.value, onValueChange = { moneyPosX.value = it }, valueRange = -300f..300f)
                                SettingsSlider(label = "موقعیت Y پول", value = moneyPosY.value, onValueChange = { moneyPosY.value = it }, valueRange = -300f..300f)
                                SettingsSlider(label = "اندازه کارت پول", value = moneyScale.value, onValueChange = { moneyScale.value = it }, valueRange = 0.5f..1.8f)

                                Spacer(modifier = Modifier.height(14.dp))
                                Text(text = "تنظیمات اختصاصی اسلحه و تیر (Weapon Display)", color = Color(0xFFFBBF24), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                SettingsToggle(
                                    label = "نمایش کارت اسلحه",
                                    checked = isWeaponVisible.value,
                                    onCheckedChange = { isWeaponVisible.value = it }
                                )
                                SettingsSlider(label = "موقعیت X اسلحه", value = weaponPosX.value, onValueChange = { weaponPosX.value = it }, valueRange = -300f..300f)
                                SettingsSlider(label = "موقعیت Y اسلحه", value = weaponPosY.value, onValueChange = { weaponPosY.value = it }, valueRange = -300f..300f)
                                SettingsSlider(label = "اندازه کارت اسلحه", value = weaponScale.value, onValueChange = { weaponScale.value = it }, valueRange = 0.5f..1.8f)

                                Spacer(modifier = Modifier.height(14.dp))
                                GlassHudButton(
                                    text = "بازنشانی جابه‌جایی‌های هاد (Reset Positions)",
                                    onClick = {
                                        hudPosX.value = 0f; hudPosY.value = 0f; hudScale.value = 1f
                                        hpPosX.value = 0f; hpPosY.value = 0f; hpScale.value = 1f
                                        shieldPosX.value = 0f; shieldPosY.value = 0f; shieldScale.value = 1f
                                        breathPosX.value = 0f; breathPosY.value = 0f; breathScale.value = 1f
                                        moneyPosX.value = 0f; moneyPosY.value = 0f; moneyScale.value = 1f
                                        weaponPosX.value = 0f; weaponPosY.value = 0f; weaponScale.value = 1f
                                    },
                                    modifier = Modifier.fillMaxWidth().height(42.dp),
                                    backgroundColor = Color(0x99DC2626)
                                )

                                Spacer(modifier = Modifier.height(14.dp))
                                Text(text = "ویس چت (Voice Chat)", color = Color(0xFF38BDF8), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                SettingsToggle(
                                    label = "نمایش دکمه ویس چت (Voice Chat Button)",
                                    checked = isVoiceButtonVisible.value,
                                    onCheckedChange = { isVoiceButtonVisible.value = it }
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                SettingsSlider(label = "موقعیت افقی دکمه ویس (X)", value = voicePosX.value, onValueChange = { voicePosX.value = it }, valueRange = -500f..500f)
                                SettingsSlider(label = "موقعیت عمودی دکمه ویس (Y)", value = voicePosY.value, onValueChange = { voicePosY.value = it }, valueRange = -500f..500f)
                                SettingsSlider(label = "اندازه دکمه ویس (Scale)", value = voiceScale.value, onValueChange = { voiceScale.value = it }, valueRange = 0.5f..1.8f)

                                Spacer(modifier = Modifier.height(14.dp))
                                Text(text = "منوی اصلی SAMP MENU", color = Color(0xFF38BDF8), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                SettingsSlider(label = "موقعیت افقی منو (X)", value = sampMenuPosX.value, onValueChange = { sampMenuPosX.value = it }, valueRange = -500f..500f)
                                SettingsSlider(label = "موقعیت عمودی منو (Y)", value = sampMenuPosY.value, onValueChange = { sampMenuPosY.value = it }, valueRange = -500f..500f)
                                SettingsSlider(label = "اندازه منو (Scale)", value = sampMenuScale.value, onValueChange = { sampMenuScale.value = it }, valueRange = 0.5f..1.8f)

                                Spacer(modifier = Modifier.height(14.dp))
                                Text(text = "دکمه سوار شدن سرنشین (PASSENGER)", color = Color(0xFF38BDF8), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                SettingsSlider(label = "موقعیت افقی دکمه سرنشین (X)", value = passengerPosX.value, onValueChange = { passengerPosX.value = it }, valueRange = -500f..500f)
                                SettingsSlider(label = "موقعیت عمودی دکمه سرنشین (Y)", value = passengerPosY.value, onValueChange = { passengerPosY.value = it }, valueRange = -500f..500f)
                                SettingsSlider(label = "اندازه دکمه سرنشین (Scale)", value = passengerScale.value, onValueChange = { passengerScale.value = it }, valueRange = 0.5f..1.8f)
                            }
                        }
                        3 -> {
                            // 3. Vehicle Tab
                            SettingsSection(title = "تنظیمات پنل وسیله نقلیه (Vehicle Panel)") {
                                SettingsToggle(
                                    label = "نمایش پنل اکشن‌های ماشین (Vehicle Panel)",
                                    checked = isVehiclePanelVisible.value,
                                    onCheckedChange = { isVehiclePanelVisible.value = it }
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Engine Control
                                SettingsToggle(
                                    label = "دکمه روشن/خاموش موتور (Engine)",
                                    checked = isEngineBtnVisible.value,
                                    onCheckedChange = { isEngineBtnVisible.value = it }
                                )
                                SettingsCommandField(
                                    label = "دستور (CMD) موتور:",
                                    value = cmdEngine.value,
                                    onValueChange = { cmdEngine.value = it }
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Light Control
                                SettingsToggle(
                                    label = "دکمه چراغ‌های ماشین (Lights)",
                                    checked = isLightBtnVisible.value,
                                    onCheckedChange = { isLightBtnVisible.value = it }
                                )
                                SettingsCommandField(
                                    label = "دستور (CMD) چراغ:",
                                    value = cmdLight.value,
                                    onValueChange = { cmdLight.value = it }
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Lock Control
                                SettingsToggle(
                                    label = "دکمه قفل / کلید (Lock/Key)",
                                    checked = isLockBtnVisible.value,
                                    onCheckedChange = { isLockBtnVisible.value = it }
                                )
                                SettingsCommandField(
                                    label = "دستور (CMD) قفل:",
                                    value = cmdLock.value,
                                    onValueChange = { cmdLock.value = it }
                                )

                                Spacer(modifier = Modifier.height(14.dp))
                                Text(text = "موقعیت و اندازه پنل ماشین", color = Color(0xFF38BDF8), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))

                                SettingsSlider(label = "موقعیت افقی پنل (X)", value = vehiclePanelPosX.value, onValueChange = { vehiclePanelPosX.value = it }, valueRange = -500f..500f)
                                SettingsSlider(label = "موقعیت عمودی پنل (Y)", value = vehiclePanelPosY.value, onValueChange = { vehiclePanelPosY.value = it }, valueRange = -500f..500f)
                                SettingsSlider(label = "اندازه پنل (Scale)", value = vehiclePanelScale.value, onValueChange = { vehiclePanelScale.value = it }, valueRange = 0.5f..1.8f)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                
                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    GlassHudButton(
                        text = "ذخیره و خروج (Save & Exit)",
                        onClick = onClose,
                        modifier = Modifier.width(180.dp).height(42.dp),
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
        Text(text = title, color = Color(0xFF34D399), fontSize = 15.sp, fontWeight = FontWeight.Bold)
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
                    textStyle = TextStyle(color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                    cursorBrush = SolidColor(Color(0xFF34D399)),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun SettingsSlider(label: String, value: Float, onValueChange: (Float) -> Unit, valueRange: ClosedFloatingPointRange<Float>) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = label, color = Color(0xFFF8FAFC), fontSize = 13.sp)
            Text(text = "%.2f".format(value), color = Color(0xFF4ADE80), fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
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

@Preview(showBackground = true, widthDp = 800, heightDp = 480)
@Composable
fun PreviewSettings() {
    GlassmorphismSettingsScreen(
        isVisible = true,
        onClose = {},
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

