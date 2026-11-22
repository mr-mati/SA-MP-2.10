package xyz.mr_mati.samp.launcher.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.res.stringResource
import xyz.mr_mati.samp.R
import xyz.mr_mati.samp.launcher.ui.theme.MegaGreenPrimary
import xyz.mr_mati.samp.launcher.ui.theme.MegaDarkSurface

@Composable
fun UpdateDialog(
    title: String,
    releaseNotes: String?,
    isForced: Boolean,
    primaryButtonText: String,
    secondaryButtonText: String?,
    supportButtonText: String? = null,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit,
    onSupportClick: (() -> Unit)? = null,
    onDismissRequest: () -> Unit
) {
    Dialog(
        onDismissRequest = {
            if (!isForced) {
                onDismissRequest()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = !isForced,
            dismissOnClickOutside = !isForced
        )
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MegaDarkSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // CONDITIONAL RELEASE NOTES DISPLAY RULE:
                    // Render release_notes ONLY IF NOT null, NOT empty, and NOT blank.
                    // If empty/null, collapse and hide entirely.
                    if (!releaseNotes.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = releaseNotes,
                            fontSize = 13.sp,
                            color = Color(0xFFCBD5E1),
                            textAlign = TextAlign.Start,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF1E293B), RoundedCornerShape(10.dp))
                                .padding(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Primary Download Button
                    Button(
                        onClick = onPrimaryClick,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MegaGreenPrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = primaryButtonText, color = Color.Black, fontWeight = FontWeight.Bold)
                    }

                    // Client Support Button (Shown when onSupportClick is supplied)
                    if (onSupportClick != null && !supportButtonText.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onSupportClick,
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, Color(0xFF38BDF8)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(text = supportButtonText, color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold)
                        }
                    }

                    // Optional Secondary Button (Shown ONLY when not forced)
                    if (!isForced && !secondaryButtonText.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        TextButton(
                            onClick = onSecondaryClick,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = secondaryButtonText, color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
