package xyz.mr_mati.samp.launcher.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import xyz.mr_mati.samp.R
import xyz.mr_mati.samp.launcher.ui.theme.*

@Composable
fun CrashReportDialog(
    crashType: String,
    crashTime: String,
    deviceInfo: String,
    isUploading: Boolean,
    onSendReport: (userDescription: String) -> Unit,
    onDismiss: () -> Unit
) {
    var userDescription by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = { if (!isUploading) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isUploading,
            dismissOnClickOutside = !isUploading
        )
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MegaDarkSurface),
                border = BorderStroke(1.dp, MegaDarkBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header Icon
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(Color(0x22EF4444), RoundedCornerShape(18.dp))
                            .border(1.dp, Color(0x44EF4444), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BugReport,
                            contentDescription = null,
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    // Title
                    Text(
                        text = stringResource(R.string.crash_dialog_title),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MegaTextWhite,
                        textAlign = TextAlign.Center
                    )

                    // Subtitle / Prompt
                    Text(
                        text = stringResource(R.string.crash_dialog_desc),
                        fontSize = 12.sp,
                        color = MegaTextMuted,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )

                    // Crash Info Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MegaDarkSurfaceVariant, RoundedCornerShape(12.dp))
                            .border(1.dp, MegaDarkBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "نوع خطا: $crashType",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF59E0B)
                            )
                            if (crashTime.isNotBlank()) {
                                Text(
                                    text = "زمان وقوع: $crashTime",
                                    fontSize = 10.sp,
                                    color = MegaTextMuted
                                )
                            }
                            Text(
                                text = "دستگاه: $deviceInfo",
                                fontSize = 10.sp,
                                color = MegaTextMuted
                            )
                        }
                    }

                    // User Description Field
                    OutlinedTextField(
                        value = userDescription,
                        onValueChange = { userDescription = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp),
                        placeholder = {
                            Text(
                                text = stringResource(R.string.crash_dialog_input_hint),
                                fontSize = 11.sp,
                                color = MegaTextMuted
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MegaDarkBg,
                            unfocusedContainerColor = MegaDarkBg,
                            focusedBorderColor = MegaGreenPrimary,
                            unfocusedBorderColor = MegaDarkBorder,
                            focusedTextColor = MegaTextWhite,
                            unfocusedTextColor = MegaTextWhite
                        ),
                        maxLines = 3,
                        enabled = !isUploading
                    )

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            enabled = !isUploading,
                            border = BorderStroke(1.dp, MegaDarkBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MegaTextMuted)
                        ) {
                            Text(
                                text = stringResource(R.string.crash_dialog_cancel),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Button(
                            onClick = { onSendReport(userDescription) },
                            modifier = Modifier
                                .weight(1.3f)
                                .height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            enabled = !isUploading,
                            colors = ButtonDefaults.buttonColors(containerColor = MegaGreenPrimary)
                        ) {
                            if (isUploading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.Black,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = null,
                                        tint = Color.Black,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.crash_dialog_send),
                                        fontSize = 12.sp,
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
    }
}
