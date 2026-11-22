package xyz.mr_mati.samp.launcher.ui.downloadScreen

import android.app.Activity
import android.view.WindowManager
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import xyz.mr_mati.samp.R
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.mr_mati.samp.launcher.ui.theme.*
import java.util.Locale

@Composable
fun DownloadScreen(
    state: DownloadUiState,
    onCheckUpdateClicked: () -> Unit,
    onStartDataDownloadClicked: () -> Unit,
    onPauseDownloadClicked: () -> Unit,
    onResumeDownloadClicked: () -> Unit,
    onResumeExtractionClicked: () -> Unit,
    onDeleteDataClicked: () -> Unit,
    onCancelDownloadClicked: () -> Unit,
    onBack: () -> Unit
) {
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Keep screen awake while downloading or extracting data
    DisposableEffect(state.isDownloading, state.isExtracting) {
        val window = (context as? Activity)?.window
        if (state.isDownloading || state.isExtracting) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Intercept system back button and navigate back to Home screen instead of exiting app
    BackHandler {
        onBack()
    }

    val animatedProgress by animateFloatAsState(
        targetValue = (state.progressPercent.toFloat() / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "downloadProgress"
    )

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.download_delete_title),
                    fontWeight = FontWeight.Bold,
                    color = MegaTextWhite
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.download_delete_desc),
                    color = MegaTextMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDeleteDataClicked()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentDanger)
                ) {
                    Text(stringResource(R.string.download_delete_confirm), color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text(stringResource(R.string.dialog_btn_cancel), color = MegaTextWhite)
                }
            },
            containerColor = MegaDarkSurface,
            titleContentColor = MegaTextWhite,
            textContentColor = MegaTextMuted
        )
    }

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
                                contentDescription = stringResource(R.string.settings_back),
                                tint = MegaTextWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Text(
                            text = stringResource(R.string.download_management_title),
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
                                    text = stringResource(R.string.download_status_card_title),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MegaTextWhite
                                )
                            }

                            // Status Tag
                            val statusTagText = when {
                                state.isDataInstalled -> stringResource(R.string.download_tag_installed)
                                state.isTempZipPresent -> stringResource(R.string.download_tag_temp_zip)
                                state.isDownloading || state.isPaused -> stringResource(R.string.download_tag_downloading)
                                else -> stringResource(R.string.download_tag_missing)
                            }
                            val statusTagColor = when {
                                state.isDataInstalled -> MegaGreenPrimary
                                state.isTempZipPresent -> AccentWarning
                                state.isDownloading || state.isPaused -> MegaGreenSecondary
                                else -> AccentDanger
                            }
                            val statusTagBg = when {
                                state.isDataInstalled -> MegaGreenLightBg
                                state.isTempZipPresent -> Color(0x33F59E0B)
                                state.isDownloading || state.isPaused -> Color(0x3310B981)
                                else -> Color(0x33EF4444)
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = statusTagBg
                            ) {
                                Text(
                                    text = statusTagText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusTagColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stringResource(R.string.download_path_label),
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

                        when {
                            state.isDataInstalled -> {
                                Button(
                                    onClick = { showDeleteConfirmDialog = true },
                                    enabled = !state.isDownloading && !state.isExtracting,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentDanger)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.download_btn_delete),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                            state.isTempZipPresent && !state.isDownloading && !state.isExtracting -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = onResumeExtractionClicked,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MegaGreenPrimary)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Unarchive,
                                                contentDescription = null,
                                                tint = Color.Black,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = stringResource(R.string.download_btn_extract),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black
                                            )
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = onCancelDownloadClicked,
                                        modifier = Modifier.height(48.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, AccentDanger.copy(alpha = 0.6f))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteForever,
                                            contentDescription = stringResource(R.string.download_btn_delete),
                                            tint = AccentDanger,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                            else -> {
                                if (!state.isDownloading && !state.isPaused && !state.isExtracting) {
                                    Button(
                                        onClick = onStartDataDownloadClicked,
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
                                                text = stringResource(R.string.download_btn_start),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black
                                            )
                                        }
                                    }
                                }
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
                                text = stringResource(R.string.download_check_updates),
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
                                text = stringResource(R.string.download_check_updates),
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
                                    text = stringResource(R.string.download_check_updates),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MegaGreenPrimary
                                )
                            }
                        }
                    }
                }

                // Download / Extraction Detailed Progress Section
                if (state.isDownloading || state.isPaused || state.isExtracting) {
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
                                    text = when {
                                        state.isExtracting -> stringResource(R.string.download_extracting)
                                        state.isPaused -> stringResource(R.string.download_paused)
                                        else -> stringResource(R.string.download_downloading)
                                    },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MegaTextWhite
                                )

                                Text(
                                    text = "${state.progressPercent}%",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (state.isPaused) AccentWarning else MegaGreenPrimary
                                )
                            }

                            // Progress Bar
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                                color = if (state.isPaused) AccentWarning else MegaGreenPrimary,
                                trackColor = MegaDarkBg
                            )

                            // Detailed Download Stats
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                if (state.totalMb > 0) {
                                    Text(
                                        text = String.format(Locale.US, "%.1f MB / %.1f MB", state.downloadedMb, state.totalMb),
                                        fontSize = 11.sp,
                                        color = MegaTextMuted
                                    )
                                } else {
                                    Text(
                                        text = stringResource(R.string.download_preparing),
                                        fontSize = 11.sp,
                                        color = MegaTextMuted
                                    )
                                }

                                if (state.speedText.isNotEmpty()) {
                                    Text(
                                        text = stringResource(R.string.download_speed, state.speedText),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MegaGreenPrimary
                                    )
                                }
                            }

                            // Download Control Buttons (Pause / Resume / Cancel)
                            if (state.isDownloading) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = onPauseDownloadClicked,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = AccentWarning),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Pause,
                                                contentDescription = null,
                                                tint = Color.Black,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(text = stringResource(R.string.download_btn_pause), color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }
                                    }

                                    Button(
                                        onClick = onCancelDownloadClicked,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = AccentDanger),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(text = stringResource(R.string.download_btn_cancel), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }
                                    }
                                }
                            } else if (state.isPaused) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = onResumeDownloadClicked,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MegaGreenPrimary),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = null,
                                                tint = Color.Black,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(text = stringResource(R.string.download_btn_resume), color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }
                                    }

                                    Button(
                                        onClick = onCancelDownloadClicked,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = AccentDanger),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(text = stringResource(R.string.download_btn_cancel), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
}
