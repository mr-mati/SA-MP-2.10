package xyz.mr_mati.MegaCity.game.ui.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
    shadowQuality: MutableState<Int>
) {
    if (!isVisible) return

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabTitles = listOf("عمومی و عملکرد", "چت", "رابط کاربری (HUD)", "ماشین")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA000000))
            .clickable { onClose() },
        contentAlignment = Alignment.Center
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .fillMaxHeight(0.88f)
                .clickable(enabled = false) {},
            shape = RoundedCornerShape(24.dp),
            backgroundColor = Color(0xEE0F172A),
            borderColor = Color(0x50FFFFFF)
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
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onClose) {
                        Text("✕", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Tab Navigation Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x22FFFFFF))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tabTitles.forEachIndexed { index, title ->
                        val isSelected = selectedTab == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) Color(0x6010B981) else Color.Transparent)
                                .clickable { selectedTab = index },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.6f),
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = Color(0x20FFFFFF))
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
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 11.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                // FPS Limit Option
                                Column {
                                    Text(text = "حد فریم (FPS Limit):", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        val fpsOpts = listOf(30 to "30 FPS (خنک و خنثی)", 60 to "60 FPS (عادی)", 90 to "90 FPS (حداکثر)")
                                        fpsOpts.forEach { (fpsVal, fpsName) ->
                                            val isSelected = (fpsLimit.value == fpsVal)
                                            GlassHudButton(
                                                text = fpsName,
                                                onClick = { fpsLimit.value = fpsVal },
                                                modifier = Modifier.weight(1f).height(38.dp),
                                                backgroundColor = if (isSelected) Color(0x8010B981) else Color(0x25FFFFFF)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Draw Distance Option
                                Column {
                                    Text(text = "فاصله رندر اشیاء (Draw Distance):", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        val drawOpts = listOf(0 to "پایین (بدون لگ)", 1 to "متوسط", 2 to "زیاد")
                                        drawOpts.forEach { (dVal, dName) ->
                                            val isSelected = (drawDistance.value == dVal)
                                            GlassHudButton(
                                                text = dName,
                                                onClick = { drawDistance.value = dVal },
                                                modifier = Modifier.weight(1f).height(38.dp),
                                                backgroundColor = if (isSelected) Color(0x8010B981) else Color(0x25FFFFFF)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Shadow Quality Option
                                Column {
                                    Text(text = "کیفیت سایه‌ها (Shadow Quality):", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        val shdOpts = listOf(0 to "خاموش (روان‌تر)", 1 to "متوسط", 2 to "زیاد")
                                        shdOpts.forEach { (sVal, sName) ->
                                            val isSelected = (shadowQuality.value == sVal)
                                            GlassHudButton(
                                                text = sName,
                                                onClick = { shadowQuality.value = sVal },
                                                modifier = Modifier.weight(1f).height(38.dp),
                                                backgroundColor = if (isSelected) Color(0x8010B981) else Color(0x25FFFFFF)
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
                                    Text(text = "ضخامت فونت چت (Chat Font Weight)", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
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
                                                backgroundColor = if (isWSelected) Color(0x8010B981) else Color(0x25FFFFFF)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                SettingsSlider(label = "موقعیت افقی چت (X)", value = chatPosX.value, onValueChange = { chatPosX.value = it }, valueRange = 0f..1000f)
                                SettingsSlider(label = "موقعیت عمودی چت (Y)", value = chatPosY.value, onValueChange = { chatPosY.value = it }, valueRange = 0f..600f)
                                SettingsSlider(label = "مقیاس چت (Scale)", value = chatScale.value, onValueChange = { chatScale.value = it }, valueRange = 0.5f..1.8f)
                            }
                        }
                        2 -> {
                            // 2. HUD Tab
                            SettingsSection(title = "تنظیمات ویس چت و منو (HUD & Voice)") {
                                SettingsToggle(
                                    label = "نمایش دکمه ویس چت (Voice Chat Button)",
                                    checked = isVoiceButtonVisible.value,
                                    onCheckedChange = { isVoiceButtonVisible.value = it }
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                SettingsSlider(label = "موقعیت افقی دکمه ویس (X)", value = voicePosX.value, onValueChange = { voicePosX.value = it }, valueRange = -500f..500f)
                                SettingsSlider(label = "موقعیت عمودی دکمه ویس (Y)", value = voicePosY.value, onValueChange = { voicePosY.value = it }, valueRange = -500f..500f)
                                SettingsSlider(label = "اندازه دکمه ویس (Scale)", value = voiceScale.value, onValueChange = { voiceScale.value = it }, valueRange = 0.5f..1.8f)

                                Spacer(modifier = Modifier.height(12.dp))
                                Text(text = "منوی اصلی SAMP MENU", color = Color(0xFF38BDF8), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                SettingsSlider(label = "موقعیت افقی منو (X)", value = sampMenuPosX.value, onValueChange = { sampMenuPosX.value = it }, valueRange = -500f..500f)
                                SettingsSlider(label = "موقعیت عمودی منو (Y)", value = sampMenuPosY.value, onValueChange = { sampMenuPosY.value = it }, valueRange = -500f..500f)
                                SettingsSlider(label = "اندازه منو (Scale)", value = sampMenuScale.value, onValueChange = { sampMenuScale.value = it }, valueRange = 0.5f..1.8f)

                                Spacer(modifier = Modifier.height(12.dp))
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
                        backgroundColor = Color(0x8010B981)
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(text = title, color = Color(0xFF38BDF8), fontSize = 15.sp, fontWeight = FontWeight.Bold)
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
        Text(text = label, color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp)
        GlassCard(
            modifier = Modifier
                .width(160.dp)
                .height(36.dp),
            shape = RoundedCornerShape(8.dp),
            backgroundColor = Color(0x33FFFFFF),
            borderColor = Color(0x30FFFFFF)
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
                    cursorBrush = SolidColor(Color(0xFF38BDF8)),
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
            Text(text = label, color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
            Text(text = "%.2f".format(value), color = Color.White, fontSize = 13.sp)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(thumbColor = Color(0xFF38BDF8), activeTrackColor = Color(0xFF38BDF8))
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
        Text(text = label, color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF10B981))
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
        shadowQuality = remember { mutableStateOf(1) }
    )
}

