package xyz.mr_mati.samp.launcher.ui.settingsScreen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.mr_mati.samp.launcher.ui.theme.*

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onEvent: (SettingsUiEvent) -> Unit,
    onBack: () -> Unit
) {
    // Intercept system back button and navigate back to Home screen instead of exiting app
    BackHandler {
        onBack()
    }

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
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // Header Bar with Back Button & Title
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
                                contentDescription = "بازگشت",
                                tint = MegaTextWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Text(
                            text = "تنظیمات لانچر",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MegaTextWhite,
                            textAlign = TextAlign.Right
                        )
                    }
                }

                // Section 1 Header
                Text(
                    text = "تنظیمات عمومی",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MegaTextMuted,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.padding(top = 8.dp)
                )

                // Switches List
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DarkSwitchTile(
                        icon = Icons.Default.Mic,
                        title = "ویس چت (Voice Chat)",
                        subtitle = "فضای گفتگوی صوتی در بازی",
                        checked = state.isVoiceEnabled,
                        onCheckedChange = { onEvent(SettingsUiEvent.ToggleVoice(it)) }
                    )

                    DarkSwitchTile(
                        icon = Icons.Default.FlashOn,
                        title = "اتصال سریع (Fast Connect)",
                        subtitle = "کاهش تاخیر اتصال مجدد به سرور",
                        checked = state.isFastConnectEnabled,
                        onCheckedChange = { onEvent(SettingsUiEvent.ToggleFastConnect(it)) }
                    )

                    DarkSwitchTile(
                        icon = Icons.Default.Speed,
                        title = "نمایش شمارشگر فریم (FPS Counter)",
                        subtitle = "نمایش زنده فریم ریت در بالای صفحه",
                        checked = state.isFpsCounterEnabled,
                        onCheckedChange = { onEvent(SettingsUiEvent.ToggleFpsCounter(it)) }
                    )

                    DarkSwitchTile(
                        icon = Icons.Default.Refresh,
                        title = "اتصال مجدد خودکار (Auto Reconnect)",
                        subtitle = "تلاش مجدد خودکار در صورت قطعی",
                        checked = state.isAutoReconnectEnabled,
                        onCheckedChange = { onEvent(SettingsUiEvent.ToggleAutoReconnect(it)) }
                    )

                    DarkSwitchTile(
                        icon = Icons.Default.AspectRatio,
                        title = "اصلاح صفحه عریض (Widescreen Fix)",
                        subtitle = "تنظیم نسبت تصویر برای ناچ و صفحه‌های کشیده",
                        checked = state.isWidescreenFixEnabled,
                        onCheckedChange = { onEvent(SettingsUiEvent.ToggleWidescreenFix(it)) }
                    )

                    DarkSwitchTile(
                        icon = Icons.Default.VideoCameraFront,
                        title = "حالت استریمر / یوتیوبر (Streamer Mode)",
                        subtitle = "پنهان‌سازی آی‌پی و رمز عبور سرورها هنگام ضبط فیلم و استریم",
                        checked = state.isStreamerMode,
                        onCheckedChange = { onEvent(SettingsUiEvent.ToggleStreamerMode(it)) }
                    )
                }

                // Section 2: FPS Limit Selector
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "محدودیت فریم (FPS Limit): ${state.fpsLimit}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MegaTextMuted,
                        textAlign = TextAlign.Right
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(30, 60, 90, 120).forEach { fps ->
                            val isSelected = (state.fpsLimit == fps)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) MegaGreenPrimary else MegaDarkSurface)
                                    .border(
                                        1.dp,
                                        if (isSelected) MegaGreenPrimary else MegaDarkBorder,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onEvent(SettingsUiEvent.ChangeFpsLimit(fps)) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$fps",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.Black else MegaTextWhite
                                )
                            }
                        }
                    }
                }

                // Section 3: Graphics Quality
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "کیفیت گرافیک",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MegaTextMuted,
                        textAlign = TextAlign.Right
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("کم", "متوسط", "بالا", "فوق العاده").forEach { quality ->
                            val isSelected = (state.graphicQuality == quality)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) MegaGreenPrimary else MegaDarkSurface)
                                    .border(
                                        1.dp,
                                        if (isSelected) MegaGreenPrimary else MegaDarkBorder,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onEvent(SettingsUiEvent.ChangeGraphicQuality(quality)) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = quality,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.Black else MegaTextWhite
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom Save & Back Button
                Button(
                    onClick = {
                        onEvent(SettingsUiEvent.SaveSettings)
                        onBack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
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
                            text = "ذخیره و بازگشت",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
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
            .clip(RoundedCornerShape(16.dp))
            .clickable { onCheckedChange(!checked) },
        shape = RoundedCornerShape(16.dp),
        color = MegaDarkSurface,
        border = BorderStroke(1.dp, MegaDarkBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MegaGreenLightBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MegaGreenDark,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
