package com.samp.mobile.game.ui.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
    // SAMP MENU Positioning & Scale
    sampMenuPosX: MutableState<Float>,
    sampMenuPosY: MutableState<Float>,
    sampMenuScale: MutableState<Float>,
    // VOICE Button Positioning & Scale
    voicePosX: MutableState<Float>,
    voicePosY: MutableState<Float>,
    voiceScale: MutableState<Float>,
    // PASSENGER Button Positioning & Scale
    passengerPosX: MutableState<Float>,
    passengerPosY: MutableState<Float>,
    passengerScale: MutableState<Float>,
    // System Settings
    isFpsCounter: MutableState<Boolean>,
    isPCMoney: MutableState<Boolean>
) {
    if (!isVisible) return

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
            shape = RoundedCornerShape(28.dp),
            backgroundColor = Color(0xEE0F172A),
            borderColor = Color(0x50FFFFFF)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "تنظیمات پیشرفته (Advanced HUD Settings)",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onClose) {
                        Text("X", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = Color(0x20FFFFFF))
                Spacer(modifier = Modifier.height(12.dp))

                // Settings Content
                val scrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. SAMP MENU Settings
                    SettingsSection(title = "تنظیمات منوی اصلی (SAMP MENU)") {
                        SettingsSlider(label = "موقعیت افقی (X)", value = sampMenuPosX.value, onValueChange = { sampMenuPosX.value = it }, valueRange = -500f..500f)
                        SettingsSlider(label = "موقعیت عمودی (Y)", value = sampMenuPosY.value, onValueChange = { sampMenuPosY.value = it }, valueRange = -500f..500f)
                        SettingsSlider(label = "اندازه (Scale)", value = sampMenuScale.value, onValueChange = { sampMenuScale.value = it }, valueRange = 0.5f..1.8f)
                    }

                    // 2. Voice Button Settings
                    SettingsSection(title = "تنظیمات دکمه ویس (VOICE Button)") {
                        SettingsSlider(label = "موقعیت افقی (X)", value = voicePosX.value, onValueChange = { voicePosX.value = it }, valueRange = -500f..500f)
                        SettingsSlider(label = "موقعیت عمودی (Y)", value = voicePosY.value, onValueChange = { voicePosY.value = it }, valueRange = -500f..500f)
                        SettingsSlider(label = "اندازه (Scale)", value = voiceScale.value, onValueChange = { voiceScale.value = it }, valueRange = 0.5f..1.8f)
                    }

                    // 3. Passenger Button Settings
                    SettingsSection(title = "تنظیمات دکمه سوار شدن (PASSENGER Button)") {
                        SettingsSlider(label = "موقعیت افقی (X)", value = passengerPosX.value, onValueChange = { passengerPosX.value = it }, valueRange = -500f..500f)
                        SettingsSlider(label = "موقعیت عمودی (Y)", value = passengerPosY.value, onValueChange = { passengerPosY.value = it }, valueRange = -500f..500f)
                        SettingsSlider(label = "اندازه (Scale)", value = passengerScale.value, onValueChange = { passengerScale.value = it }, valueRange = 0.5f..1.8f)
                    }

                    // 4. Chat Section
                    SettingsSection(title = "تنظیمات چت (Chat Settings)") {
                        SettingsSlider(label = "موقعیت افقی چت (X)", value = chatPosX.value, onValueChange = { chatPosX.value = it }, valueRange = 0f..1000f)
                        SettingsSlider(label = "موقعیت عمودی چت (Y)", value = chatPosY.value, onValueChange = { chatPosY.value = it }, valueRange = 0f..600f)
                        SettingsSlider(label = "مقیاس چت (Scale)", value = chatScale.value, onValueChange = { chatScale.value = it }, valueRange = 0.5f..1.8f)
                    }

                    // 5. System Section
                    SettingsSection(title = "رابط کاربری (Interface)") {
                        SettingsToggle(label = "نمایش فریم‌ریت (FPS Counter)", checked = isFpsCounter.value, onCheckedChange = { isFpsCounter.value = it })
                        SettingsToggle(label = "استایل پول کامپیوتر (PC Money)", checked = isPCMoney.value, onCheckedChange = { isPCMoney.value = it })
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                
                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    GlassHudButton(
                        text = "ذخیره تغییرات (Save)",
                        onClick = onClose,
                        modifier = Modifier.width(180.dp).height(44.dp),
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
        sampMenuPosX = remember { mutableStateOf(0f) },
        sampMenuPosY = remember { mutableStateOf(0f) },
        sampMenuScale = remember { mutableStateOf(1f) },
        voicePosX = remember { mutableStateOf(0f) },
        voicePosY = remember { mutableStateOf(0f) },
        voiceScale = remember { mutableStateOf(1f) },
        passengerPosX = remember { mutableStateOf(0f) },
        passengerPosY = remember { mutableStateOf(0f) },
        passengerScale = remember { mutableStateOf(1f) },
        isFpsCounter = remember { mutableStateOf(true) },
        isPCMoney = remember { mutableStateOf(false) }
    )
}
