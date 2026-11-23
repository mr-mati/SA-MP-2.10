package xyz.mr_mati.samp.game.ui.compose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.mr_mati.samp.R

@Composable
fun LoadingScreen(
    progress: Float, // 0.0 to 1.0
    modifier: Modifier = Modifier,
    statusText: String = "L O A D I N G . . .",
    serverName: String = "MEGACITY SA-MP",
    subStatusText: String? = null
) {
    // Smooth progress animation from 0% upwards
    val simulatedProgress = remember { Animatable(0.01f) }

    LaunchedEffect(progress) {
        if (progress > 0f) {
            simulatedProgress.animateTo(
                targetValue = progress.coerceIn(0f, 1f),
                animationSpec = tween(durationMillis = 400, easing = LinearEasing)
            )
        } else {
            // Smoothly progress from 1% up to 95% over time
            simulatedProgress.snapTo(0.01f)
            simulatedProgress.animateTo(
                targetValue = 0.95f,
                animationSpec = tween(durationMillis = 5000, easing = FastOutSlowInEasing)
            )
        }
    }

    val currentProgress = simulatedProgress.value.coerceIn(0.01f, 1f)

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Background Image (Dark Green City Artwork - Image 1)
        Image(
            painter = painterResource(id = R.drawable.bg_loading),
            contentDescription = "Loading Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Dark overlay gradient for crisp text contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x33000000),
                            Color(0x55000000),
                            Color(0x88000000)
                        )
                    )
                )
        )

        // Center Content - "MEGA CITY", "SAMP MOBILE ROLEPLAY", "L O A D I N G . . .", Progress Bar
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Main Title
            Text(
                text = stringResource(R.string.splash_title),
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 3.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Subtitle
            Text(
                text = stringResource(R.string.splash_subtitle),
                color = Color(0xFF00E676), // Vibrant Neon Green
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Loading Status Text
            Text(
                text = subStatusText ?: if (statusText.isNotBlank()) statusText else stringResource(R.string.splash_loading),
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 3.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Custom Progress Bar Capsule
            Box(
                modifier = Modifier
                    .width(280.dp)
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color(0x50000000))
                    .border(
                        width = 1.dp,
                        color = Color(0x30FFFFFF),
                        shape = RoundedCornerShape(5.dp)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(currentProgress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(5.dp))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF00F2FE),
                                    Color(0xFF00E676),
                                    Color(0xFF10B981)
                                )
                            )
                        )
                )
            }
        }
    }
}

@Composable
fun GlassmorphismLoadingScreen(
    progress: Float,
    modifier: Modifier = Modifier,
    statusText: String = "L O A D I N G . . .",
    serverName: String = "MEGACITY SA-MP",
    subStatusText: String? = null
) {
    LoadingScreen(
        progress = progress,
        modifier = modifier,
        statusText = statusText,
        serverName = serverName,
        subStatusText = subStatusText
    )
}

