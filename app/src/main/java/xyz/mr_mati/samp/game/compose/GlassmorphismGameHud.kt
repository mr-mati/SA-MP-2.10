package xyz.mr_mati.samp.game.ui.compose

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.stringResource
import xyz.mr_mati.samp.R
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
    borderColor: Color? = null,
    textColor: Color? = null
) {
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.90f else 1.0f, label = "btnScale")
    
    val bg = backgroundColor ?: if (isPressed) Color(0x9010B981) else Color(0x401E293B)
    val border = borderColor ?: if (isPressed) Color(0xCC10B981) else Color(0x35FFFFFF)

    val contentColor = textColor ?: run {
        val alpha = bg.alpha
        val luminance = (bg.red * 0.299f + bg.green * 0.587f + bg.blue * 0.114f)
        if (luminance > 0.5f && alpha > 0.35f) Color(0xFF0F172A) else Color.White
    }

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
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                if (text.isNotEmpty()) Spacer(modifier = Modifier.width(4.dp))
            } else if (iconResId != null) {
                Icon(
                    painter = painterResource(id = iconResId),
                    contentDescription = text,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                if (text.isNotEmpty()) Spacer(modifier = Modifier.width(4.dp))
            }
            if (text.isNotEmpty()) {
                Text(
                    text = text,
                    color = contentColor,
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
    isInVehicle: Boolean = false,
    isVoiceButtonVisible: Boolean = true,
    isVehiclePanelVisible: Boolean = true,
    isEngineBtnVisible: Boolean = true,
    isLightBtnVisible: Boolean = true,
    isLockBtnVisible: Boolean = true,
    onVoicePressChanged: (Boolean) -> Unit,
    onPassengerClick: () -> Unit,
    onEngineClick: () -> Unit = {},
    onLightClick: () -> Unit = {},
    onKeyClick: () -> Unit = {},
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
    vehiclePanelPosX: Float = 0f,
    vehiclePanelPosY: Float = 0f,
    vehiclePanelScale: Float = 1f,
    showSampMenu: Boolean = true,
    isPreview: Boolean = false,
    modifier: Modifier = Modifier
) {
    var isActionBarExpanded by remember { mutableStateOf(false) }

    val bottomPadding = if (isPreview) 18.dp else 150.dp
    val passengerStartPadding = if (isPreview) 60.dp else 220.dp
    val vehiclePanelStartPadding = if (isPreview) 40.dp else 200.dp
    val voiceEndPadding = if (isPreview) 8.dp else 20.dp

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Bottom Center SAMP Action Bar
        if (showSampMenu) {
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
                    text = stringResource(if (isActionBarExpanded) R.string.hud_close_menu else R.string.hud_samp_menu),
                    imageVector = if (isActionBarExpanded) AppIcons.Close else AppIcons.Menu,
                    onClick = { 
                        isActionBarExpanded = !isActionBarExpanded 
                        if (isActionBarExpanded) onKeyPress(-1) 
                    },
                    modifier = Modifier.size(width = 160.dp, height = 46.dp),
                    backgroundColor = Color(0x770F172A)
                )
            }
        }

        // Voice Chat Button
        if (isVoiceButtonVisible) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = voicePosX.dp, y = voicePosY.dp)
                    .scale(voiceScale)
                    .padding(end = voiceEndPadding)
            ) {
                GlassHudButton(
                    text = stringResource(if (isVoiceActive) R.string.hud_voice_rec else R.string.hud_voice),
                    imageVector = if (isVoiceActive) AppIcons.Mic else AppIcons.MicOff,
                    isPressed = isVoiceActive,
                    onPressChanged = onVoicePressChanged,
                    modifier = Modifier.size(width = 110.dp, height = 56.dp)
                )
            }
        }

        // Passenger Enter Button (Displayed when near a vehicle and NOT inside)
        if ((isNearVehicle && !isInVehicle) || isPreview) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(x = passengerPosX.dp, y = passengerPosY.dp)
                    .scale(passengerScale)
                    .padding(bottom = bottomPadding, start = passengerStartPadding)
            ) {
                GlassHudButton(
                    text = stringResource(R.string.settings_btn_passenger),
                    imageVector = AppIcons.Car,
                    onClick = onPassengerClick,
                    modifier = Modifier.size(width = 110.dp, height = 48.dp),
                    backgroundColor = Color(0xB3D97706),
                    borderColor = Color(0x80FFFFFF)
                )
            }
        }

        // Vehicle Quick Actions Panel (Engine, Light, Key buttons - Displayed when INSIDE vehicle!)
        if ((isInVehicle && isVehiclePanelVisible) || (isPreview && isVehiclePanelVisible)) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(x = vehiclePanelPosX.dp, y = vehiclePanelPosY.dp)
                    .scale(vehiclePanelScale)
                    .padding(bottom = bottomPadding, start = vehiclePanelStartPadding)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isEngineBtnVisible) {
                        // Engine Button
                        GlassHudButton(
                            text = stringResource(R.string.settings_btn_engine),
                            imageVector = AppIcons.Engine,
                            onClick = onEngineClick,
                            modifier = Modifier.size(width = 90.dp, height = 48.dp),
                            backgroundColor = Color(0x800EA5E9),
                            borderColor = Color(0x6038BDF8)
                        )
                    }

                    if (isLightBtnVisible) {
                        // Lights Button
                        GlassHudButton(
                            text = stringResource(R.string.settings_btn_light),
                            imageVector = AppIcons.Light,
                            onClick = onLightClick,
                            modifier = Modifier.size(width = 85.dp, height = 48.dp),
                            backgroundColor = Color(0x80EAB308),
                            borderColor = Color(0x60FACC15)
                        )
                    }

                    if (isLockBtnVisible) {
                        // Key/Lock Button
                        GlassHudButton(
                            text = stringResource(R.string.settings_btn_lock),
                            imageVector = AppIcons.Key,
                            onClick = onKeyClick,
                            modifier = Modifier.size(width = 85.dp, height = 48.dp),
                            backgroundColor = Color(0x8010B981),
                            borderColor = Color(0x6034D399)
                        )
                    }
                }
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
            isNearVehicle = false,
            isInVehicle = true,
            onVoicePressChanged = {},
            onPassengerClick = {},
            onKeyPress = {}
        )
    }
}

