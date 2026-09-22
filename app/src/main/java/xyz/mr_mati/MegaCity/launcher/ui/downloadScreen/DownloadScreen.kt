package xyz.mr_mati.MegaCity.launcher.ui.downloadScreen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.mr_mati.MegaCity.launcher.ui.theme.*

@Composable
fun DownloadScreen(
    state: DownloadUiState,
    onCheckUpdateClicked: () -> Unit,
    onStartDataDownloadClicked: () -> Unit,
    onCancelDownloadClicked: () -> Unit,
    onBack: () -> Unit
) {
    // Intercept system back button and navigate back to Home screen instead of exiting app
    BackHandler {
        onBack()
    }

    val animatedProgress by animateFloatAsState(
        targetValue = (state.progressPercent.toFloat() / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "downloadProgress"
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
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // Header Bar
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
                            text = "مدیریت دیتا و دانلودها",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MegaTextWhite,
                            textAlign = TextAlign.Right
                        )
                    }
                }

                // Game Data Status Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(18.dp), spotColor = Color.Black),
                    shape = RoundedCornerShape(18.dp),
                    color = MegaDarkSurface,
                    border = BorderStroke(1.dp, MegaDarkBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Folder,
                                    contentDescription = null,
                                    tint = MegaGreenPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "وضعیت دیتای بازی",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MegaTextWhite
                                )
                            }

                            // Status Tag
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (state.isDataInstalled) MegaGreenLightBg else Color(0x33EF4444)
                            ) {
                                Text(
                                    text = if (state.isDataInstalled) "نصب شده" else "یافت نشد",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (state.isDataInstalled) MegaGreenPrimary else AccentDanger,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "مسیر بررسی شده:",
                                fontSize = 11.sp,
                                color = MegaTextMuted
                            )
                            Text(
                                text = state.installedPath,
                                fontSize = 11.sp,
                                color = MegaTextWhite,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Text(
                            text = state.statusMessage,
                            fontSize = 12.sp,
                            color = if (state.isDataInstalled) MegaGreenPrimary else MegaTextMuted,
                            fontWeight = FontWeight.Bold
                        )

                        Button(
                            onClick = onStartDataDownloadClicked,
                            enabled = !state.isDownloading && !state.isExtracting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MegaGreenPrimary)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FileDownload,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (state.isDataInstalled) "دانلود مجدد دیتای بازی" else "دانلود و نصب دیتای بازی",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }
                        }
                    }
                }

                // Launcher Update Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(18.dp), spotColor = Color.Black),
                    shape = RoundedCornerShape(18.dp),
                    color = MegaDarkSurface,
                    border = BorderStroke(1.dp, MegaDarkBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = null,
                                tint = MegaGreenPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "بررسی بروزرسانی لانچر",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MegaTextWhite
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "نسخه کنونی برنامه:",
                                fontSize = 12.sp,
                                color = MegaTextMuted
                            )
                            Text(
                                text = state.currentVersionName,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MegaTextWhite
                            )
                        }

                        Text(
                            text = state.checkUpdateStatus,
                            fontSize = 12.sp,
                            color = if (state.isUpdateAvailable) MegaGreenPrimary else MegaTextMuted,
                            fontWeight = FontWeight.SemiBold
                        )

                        OutlinedButton(
                            onClick = onCheckUpdateClicked,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MegaGreenPrimary.copy(alpha = 0.5f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = MegaGreenPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "بررسی آنلاین نسخه جدید",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MegaGreenPrimary
                                )
                            }
                        }
                    }
                }

                // Download / Extraction Detailed Progress Section
                if (state.isDownloading || state.isExtracting) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(12.dp, RoundedCornerShape(18.dp), spotColor = MegaGreenPrimary),
                        shape = RoundedCornerShape(18.dp),
                        color = MegaDarkSurfaceVariant,
                        border = BorderStroke(1.dp, MegaGreenPrimary)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (state.isExtracting) "در حال استخراج..." else "در حال دانلود...",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MegaTextWhite
                                )

                                Text(
                                    text = "${state.progressPercent}%",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MegaGreenPrimary
                                )
                            }

                            // Progress Bar
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                                color = MegaGreenPrimary,
                                trackColor = MegaDarkBg
                            )

                            // Detailed Download Stats
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                if (state.totalMb > 0) {
                                    Text(
                                        text = String.format("%.1f MB / %.1f MB", state.downloadedMb, state.totalMb),
                                        fontSize = 11.sp,
                                        color = MegaTextMuted
                                    )
                                } else {
                                    Text(
                                        text = "در حال آماده‌سازی...",
                                        fontSize = 11.sp,
                                        color = MegaTextMuted
                                    )
                                }

                                if (state.speedText.isNotEmpty()) {
                                    Text(
                                        text = "سرعت: ${state.speedText}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MegaGreenPrimary
                                    )
                                }
                            }

                            Button(
                                onClick = onCancelDownloadClicked,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = AccentDanger),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(text = "لغو دانلود", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
