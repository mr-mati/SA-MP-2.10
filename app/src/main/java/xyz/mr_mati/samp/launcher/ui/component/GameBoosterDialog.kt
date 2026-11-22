package xyz.mr_mati.samp.launcher.ui.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import xyz.mr_mati.samp.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import xyz.mr_mati.samp.launcher.ui.theme.*

@Composable
fun GameBoosterDialog(
    isVisible: Boolean,
    freedMb: Int,
    availRamMb: Long,
    totalRamMb: Long,
    isCleaning: Boolean
) {
    if (!isVisible) return

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            modifier = Modifier
                .width(320.dp)
                .wrapContentHeight(),
            shape = RoundedCornerShape(24.dp),
            color = MegaDarkSurface,
            border = BorderStroke(1.dp, MegaGreenPrimary.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .scale(if (isCleaning) pulseScale else 1.0f)
                        .clip(CircleShape)
                        .background(MegaGreenLightBg)
                        .border(1.5.dp, MegaGreenPrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isCleaning) Icons.Default.Memory else Icons.Default.RocketLaunch,
                        contentDescription = null,
                        tint = MegaGreenPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Text(
                    text = if (isCleaning) stringResource(R.string.booster_cleaning) else stringResource(R.string.booster_done),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MegaTextWhite
                )

                if (isCleaning) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = MegaGreenPrimary,
                        trackColor = MegaDarkSurfaceVariant
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MegaGreenLightBg
                    ) {
                        Text(
                            text = stringResource(R.string.booster_ram_info, freedMb, availRamMb),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MegaGreenDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
