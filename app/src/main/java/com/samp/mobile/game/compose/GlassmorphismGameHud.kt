package com.samp.mobile.game.ui.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samp.mobile.R

@Composable
fun GlassHudButton(
    text: String,
    iconResId: Int? = null,
    isPressed: Boolean = false,
    onClick: (() -> Unit)? = null,
    onPressChanged: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier,
    backgroundColor: Color? = null,
    borderColor: Color? = null
) {
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.90f else 1.0f, label = "btnScale")
    
    // Smooth uniform background for the button card
    val bg = backgroundColor ?: if (isPressed) Color(0x9010B981) else Color(0x401E293B)
    val border = borderColor ?: if (isPressed) Color(0xCC10B981) else Color(0x35FFFFFF)

    GlassCard(
        modifier = modifier
            .scale(scale)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        onPressChanged?.invoke(true)
                        tryAwaitRelease()
                        onPressChanged?.invoke(false)
                    },
                    onTap = {
                        onClick?.invoke()
                    }
                )
            },
        shape = RoundedCornerShape(12.dp),
        backgroundColor = bg,
        borderColor = border,
        elevation = 0.dp // Flatter and cleaner
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (iconResId != null) {
                Icon(
                    painter = painterResource(id = iconResId),
                    contentDescription = text,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                // Explicitly transparent background for text to avoid "white box" effect
                modifier = Modifier.background(Color.Transparent) 
            )
        }
    }
}

@Composable
fun GameOverlayControls(
    isVoiceActive: Boolean,
    isNearVehicle: Boolean,
    onVoicePressChanged: (Boolean) -> Unit,
    onPassengerClick: () -> Unit,
    onKeyPress: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var isActionBarExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Bottom Center SAMP Action Bar (One piece, clean design)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AnimatedVisibility(
                visible = isActionBarExpanded,
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
                exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom)
            ) {
                GlassCard(
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .wrapContentSize(),
                    shape = RoundedCornerShape(24.dp),
                    backgroundColor = Color(0x600F172A),
                    borderColor = Color(0x40FFFFFF)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val row1 = listOf("TAB" to 0, "ESC" to 1, "ALT" to 2, "H" to 3, "F" to 4, "📷 CAM" to 10)
                        val row2 = listOf("Y" to 5, "N" to 6, "G" to 7, "2" to 8, "⚙ SET" to 9)

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row1.forEach { (label, keyId) ->
                                GlassHudButton(
                                    text = label,
                                    onClick = { onKeyPress(keyId) },
                                    modifier = Modifier.size(width = 58.dp, height = 42.dp)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row2.forEach { (label, keyId) ->
                                GlassHudButton(
                                    text = label,
                                    onClick = { onKeyPress(keyId) },
                                    modifier = Modifier.size(width = 58.dp, height = 42.dp)
                                )
                            }
                        }
                    }
                }
            }

            GlassHudButton(
                text = if (isActionBarExpanded) "CLOSE MENU" else "SAMP MENU",
                iconResId = if (isActionBarExpanded) null else R.drawable.ic_launcher_foreground,
                onClick = { 
                    isActionBarExpanded = !isActionBarExpanded 
                    if (isActionBarExpanded) onKeyPress(-1) 
                },
                modifier = Modifier.size(width = 160.dp, height = 46.dp),
                backgroundColor = Color(0x770F172A)
            )
        }

        // Voice Chat Button
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 20.dp)
        ) {
            GlassHudButton(
                text = if (isVoiceActive) "REC..." else "VOICE",
                iconResId = null,
                isPressed = isVoiceActive,
                onPressChanged = onVoicePressChanged,
                modifier = Modifier.size(width = 100.dp, height = 56.dp)
            )
        }

        // Passenger Enter Button
        if (isNearVehicle) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 160.dp, start = 300.dp) // Adjusted for more professional HUD look
            ) {
                GlassHudButton(
                    text = "PASSENGER",
                    iconResId = null,
                    onClick = onPassengerClick,
                    modifier = Modifier.size(width = 135.dp, height = 50.dp),
                    backgroundColor = Color(0xB3D97706), // Vivid Orange
                    borderColor = Color(0x80FFFFFF)
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 800, heightDp = 400)
@Composable
fun PreviewHud() {
    Box(modifier = Modifier.fillMaxSize().background(Color.DarkGray)) {
        GameOverlayControls(
            isVoiceActive = false,
            isNearVehicle = true,
            onVoicePressChanged = {},
            onPassengerClick = {},
            onKeyPress = {}
        )
    }
}
