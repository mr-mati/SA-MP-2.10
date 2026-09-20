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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GlassHudButton(
    text: String,
    imageVector: ImageVector? = null,
    iconResId: Int? = null,
    isPressed: Boolean = false,
    onClick: (() -> Unit)? = null,
    onPressChanged: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier,
    backgroundColor: Color? = null,
    borderColor: Color? = null
) {
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.90f else 1.0f, label = "btnScale")
    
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
        elevation = 0.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (imageVector != null) {
                Icon(
                    imageVector = imageVector,
                    contentDescription = text,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                if (text.isNotEmpty()) Spacer(modifier = Modifier.width(4.dp))
            } else if (iconResId != null) {
                Icon(
                    painter = painterResource(id = iconResId),
                    contentDescription = text,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                if (text.isNotEmpty()) Spacer(modifier = Modifier.width(4.dp))
            }
            if (text.isNotEmpty()) {
                Text(
                    text = text,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.background(Color.Transparent)
                )
            }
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
    // Individual Position & Scale States
    sampMenuPosX: Float = 0f,
    sampMenuPosY: Float = 0f,
    sampMenuScale: Float = 1f,
    voicePosX: Float = 0f,
    voicePosY: Float = 0f,
    voiceScale: Float = 1f,
    passengerPosX: Float = 0f,
    passengerPosY: Float = 0f,
    passengerScale: Float = 1f,
    modifier: Modifier = Modifier
) {
    var isActionBarExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Bottom Center SAMP Action Bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(x = sampMenuPosX.dp, y = sampMenuPosY.dp)
                .scale(sampMenuScale)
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
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GlassHudButton(text = "TAB", onClick = { onKeyPress(0) }, modifier = Modifier.size(width = 58.dp, height = 42.dp))
                            GlassHudButton(text = "ESC", onClick = { onKeyPress(1) }, modifier = Modifier.size(width = 58.dp, height = 42.dp))
                            GlassHudButton(text = "ALT", onClick = { onKeyPress(2) }, modifier = Modifier.size(width = 58.dp, height = 42.dp))
                            GlassHudButton(text = "H", onClick = { onKeyPress(3) }, modifier = Modifier.size(width = 58.dp, height = 42.dp))
                            GlassHudButton(text = "F", onClick = { onKeyPress(4) }, modifier = Modifier.size(width = 58.dp, height = 42.dp))
                            GlassHudButton(text = "CAM", imageVector = AppIcons.Camera, onClick = { onKeyPress(10) }, modifier = Modifier.size(width = 68.dp, height = 42.dp))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GlassHudButton(text = "Y", onClick = { onKeyPress(5) }, modifier = Modifier.size(width = 58.dp, height = 42.dp))
                            GlassHudButton(text = "N", onClick = { onKeyPress(6) }, modifier = Modifier.size(width = 58.dp, height = 42.dp))
                            GlassHudButton(text = "G", onClick = { onKeyPress(7) }, modifier = Modifier.size(width = 58.dp, height = 42.dp))
                            GlassHudButton(text = "2", onClick = { onKeyPress(8) }, modifier = Modifier.size(width = 58.dp, height = 42.dp))
                            GlassHudButton(text = "SET", imageVector = AppIcons.Settings, onClick = { onKeyPress(9) }, modifier = Modifier.size(width = 68.dp, height = 42.dp))
                        }
                    }
                }
            }

            GlassHudButton(
                text = if (isActionBarExpanded) "CLOSE MENU" else "SAMP MENU",
                imageVector = if (isActionBarExpanded) AppIcons.Close else AppIcons.Menu,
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
                .offset(x = voicePosX.dp, y = voicePosY.dp)
                .scale(voiceScale)
                .padding(end = 20.dp)
        ) {
            GlassHudButton(
                text = if (isVoiceActive) "REC..." else "VOICE",
                imageVector = if (isVoiceActive) AppIcons.Mic else AppIcons.MicOff,
                isPressed = isVoiceActive,
                onPressChanged = onVoicePressChanged,
                modifier = Modifier.size(width = 110.dp, height = 56.dp)
            )
        }

        // Passenger Enter Button (Only displayed when near vehicle!)
        if (isNearVehicle) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(x = passengerPosX.dp, y = passengerPosY.dp)
                    .scale(passengerScale)
                    .padding(bottom = 160.dp, start = 300.dp)
            ) {
                GlassHudButton(
                    text = "PASSENGER",
                    imageVector = AppIcons.Car,
                    onClick = onPassengerClick,
                    modifier = Modifier.size(width = 145.dp, height = 50.dp),
                    backgroundColor = Color(0xB3D97706),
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
