package xyz.mr_mati.samp.game.ui.compose

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.mr_mati.samp.R
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CircularStatGauge(
    value: Float,
    maxValue: Float = 100f,
    icon: ImageVector,
    fillColor: Color,
    emptyColor: Color = Color(0x99000000),
    trackWidth: Dp = 6.dp,
    size: Dp = 56.dp,
    showValueText: Boolean = true,
    modifier: Modifier = Modifier
) {
    val targetRatio = (value / maxValue.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val animatedRatio by animateFloatAsState(
        targetValue = targetRatio,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "gaugeRatio"
    )
    val animatedValue by animateFloatAsState(
        targetValue = value.coerceAtLeast(0f),
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "gaugeValue"
    )

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xF5F8FAFC))
            .border(1.dp, Color(0xFFCBD5E1), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            val strokeWidthPx = trackWidth.toPx()
            val arcSize = size.toPx() - (4.dp.toPx() * 2) - strokeWidthPx
            val topLeftOffset = strokeWidthPx / 2f

            // Background Track (Black/Dark Arc)
            drawArc(
                color = emptyColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(topLeftOffset, topLeftOffset),
                size = androidx.compose.ui.geometry.Size(arcSize, arcSize),
                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
            )

            // Filled Progress Arc
            if (animatedRatio > 0f) {
                drawArc(
                    color = fillColor,
                    startAngle = -90f,
                    sweepAngle = animatedRatio * 360f,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(topLeftOffset, topLeftOffset),
                    size = androidx.compose.ui.geometry.Size(arcSize, arcSize),
                    style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                )
            }
        }

        // Center Content: Heart / Shield Icon + Number
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fillColor,
                modifier = Modifier.size(20.dp)
            )
            if (showValueText) {
                Text(
                    text = animatedValue.toInt().toString(),
                    color = Color(0xFF0F172A),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 10.sp
                )
            }
        }
    }
}

@Composable
fun MoneyDisplayCard(
    amount: Int,
    modifier: Modifier = Modifier,
    isPCMoneyStyle: Boolean = false
) {
    val animatedAmount by animateIntAsState(
        targetValue = amount,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "moneyAnim"
    )

    val formattedMoney = remember(animatedAmount) {
        NumberFormat.getNumberInstance(Locale.US).format(animatedAmount)
    }

    GlassCard(
        modifier = modifier
            .wrapContentSize()
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF4ADE80), Color(0xFF22C55E), Color(0xFFCBD5E1))
                ),
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        backgroundColor = Color(0xF5F8FAFC),
        borderColor = Color(0xFFCBD5E1),
        elevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFDCFCE7)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = AppIcons.Money,
                    contentDescription = "Money",
                    tint = Color(0xFF15803D),
                    modifier = Modifier.size(16.dp)
                )
            }

            Text(
                text = "$ $formattedMoney",
                color = if (isPCMoneyStyle) Color(0xFF16A34A) else Color(0xFF15803D),
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun getWeaponDrawableRes(weaponId: Int): Int {
    val context = LocalContext.current
    return remember(weaponId) {
        val resName = "weapon_$weaponId"
        val resId = context.resources.getIdentifier(resName, "drawable", context.packageName)
        if (resId != 0) resId else R.drawable.weapon_0
    }
}

fun getWeaponName(weaponId: Int): String {
    return when (weaponId) {
        0 -> "Fist"
        1 -> "Brass Knuckles"
        2 -> "Golf Club"
        3 -> "Nite Stick"
        4 -> "Knife"
        5 -> "Baseball Bat"
        6 -> "Shovel"
        7 -> "Pool Cue"
        8 -> "Katana"
        9 -> "Chainsaw"
        10, 11, 12, 13 -> "Melee"
        14 -> "Flowers"
        15 -> "Cane"
        16 -> "Grenade"
        17 -> "Tear Gas"
        18 -> "Molotov"
        22 -> "9mm Pistol"
        23 -> "Silenced Pistol"
        24 -> "Desert Eagle"
        25 -> "Shotgun"
        26 -> "Sawnoff Shotgun"
        27 -> "Combat Shotgun"
        28 -> "Micro UZI"
        29 -> "MP5"
        30 -> "AK-47"
        31 -> "M4"
        32 -> "TEC-9"
        33 -> "Country Rifle"
        34 -> "Sniper Rifle"
        35 -> "RPG"
        36 -> "HS Rocket"
        37 -> "Flamethrower"
        38 -> "Minigun"
        39 -> "Satchel Charge"
        40 -> "Detonator"
        41 -> "Spraycan"
        42 -> "Fire Extinguisher"
        43 -> "Camera"
        44 -> "Night Vision"
        45 -> "Thermal Goggles"
        46 -> "Parachute"
        else -> "Weapon #$weaponId"
    }
}

@Composable
fun WeaponDisplayCard(
    weaponId: Int,
    ammo: Int,
    inClip: Int,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val weaponRes = getWeaponDrawableRes(weaponId)
    val weaponName = remember(weaponId) { getWeaponName(weaponId) }
    val isMeleeOrUnlimited = (weaponId <= 15) || (weaponId == 40) || (weaponId == 46)

    GlassCard(
        modifier = modifier
            .wrapContentSize()
            .then(
                if (onClick != null) {
                    Modifier.pointerInput(Unit) {
                        detectTapGestures(onTap = { onClick() })
                    }
                } else Modifier
            ),
        shape = RoundedCornerShape(16.dp),
        backgroundColor = Color(0xF5F8FAFC),
        borderColor = Color(0xFFCBD5E1),
        elevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(id = weaponRes),
                contentDescription = weaponName,
                modifier = Modifier
                    .size(width = 48.dp, height = 32.dp)
                    .clip(RoundedCornerShape(6.dp))
            )

            Column(
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = weaponName,
                    color = Color(0xFF0F172A),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = if (isMeleeOrUnlimited) "∞" else if (inClip > 0) "$inClip / $ammo" else "$ammo",
                    color = Color(0xFF15803D),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun CustomGameHudOverlay(
    health: Float,
    maxHealth: Float = 100f,
    armour: Float,
    breath: Float = 100f,
    money: Int,
    weaponId: Int,
    ammo: Int,
    inClip: Int,
    isPCMoneyStyle: Boolean = false,
    showPreview: Boolean = false,
    // Master Offset & Scale
    hudPosX: Float = 0f,
    hudPosY: Float = 0f,
    hudScale: Float = 1f,
    // Individual HP Item Settings
    hpPosX: Float = 0f,
    hpPosY: Float = 0f,
    hpScale: Float = 1f,
    isHpVisible: Boolean = true,
    hpColor: Color = Color(0xFFEF4444),
    // Individual Shield Item Settings
    shieldPosX: Float = 0f,
    shieldPosY: Float = 0f,
    shieldScale: Float = 1f,
    isShieldVisible: Boolean = true,
    shieldColor: Color = Color(0xFF3B82F6),
    // Individual Oxygen/Breath Item Settings
    breathPosX: Float = 0f,
    breathPosY: Float = 0f,
    breathScale: Float = 1f,
    isBreathVisible: Boolean = true,
    breathColor: Color = Color(0xFF06B6D4),
    // Individual Money Item Settings
    moneyPosX: Float = 0f,
    moneyPosY: Float = 0f,
    moneyScale: Float = 1f,
    isMoneyVisible: Boolean = true,
    // Individual Weapon Item Settings
    weaponPosX: Float = 0f,
    weaponPosY: Float = 0f,
    weaponScale: Float = 1f,
    isWeaponVisible: Boolean = true,
    onWeaponClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = modifier
                .fillMaxSize() // Fill the entire screen to represent the game view accurately
        ) {
            // Box for the entire HUD content that handles master scale and offset
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(x = hudPosX.dp, y = hudPosY.dp)
                    .scale(hudScale)
            ) {
                // Top Right Container
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 10.dp, end = 16.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
            // Row 1: Weapon Display Card + Money Display Card
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isWeaponVisible) {
                    Box(
                        modifier = Modifier
                            .offset(x = weaponPosX.dp, y = weaponPosY.dp)
                            .scale(weaponScale)
                    ) {
                        WeaponDisplayCard(
                            weaponId = weaponId,
                            ammo = ammo,
                            inClip = inClip,
                            onClick = onWeaponClick
                        )
                    }
                }

                if (isMoneyVisible) {
                    Box(
                        modifier = Modifier
                            .offset(x = moneyPosX.dp, y = moneyPosY.dp)
                            .scale(moneyScale)
                    ) {
                        MoneyDisplayCard(amount = money, isPCMoneyStyle = isPCMoneyStyle)
                    }
                }
            }

            // Row 2: Circular Gauges (HP, Shield, Oxygen/Breath)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // HP Circular Gauge
                if (isHpVisible) {
                    Box(
                        modifier = Modifier
                            .offset(x = hpPosX.dp, y = hpPosY.dp)
                            .scale(hpScale)
                    ) {
                        CircularStatGauge(
                            value = health,
                            maxValue = maxHealth,
                            icon = AppIcons.Heart,
                            fillColor = hpColor,
                            emptyColor = Color(0xCC000000),
                            size = 54.dp
                        )
                    }
                }

                // Shield Circular Gauge
                if (isShieldVisible && (armour > 0f || showPreview)) {
                    Box(
                        modifier = Modifier
                            .offset(x = shieldPosX.dp, y = shieldPosY.dp)
                            .scale(shieldScale)
                    ) {
                        CircularStatGauge(
                            value = armour,
                            maxValue = 100f,
                            icon = AppIcons.Shield,
                            fillColor = shieldColor,
                            emptyColor = Color(0xCC000000),
                            size = 54.dp
                        )
                    }
                }

                // Oxygen / Breath Circular Gauge (Appears when underwater, diving, or in preview)
                if (isBreathVisible && (breath < 99f || showPreview)) {
                    Box(
                        modifier = Modifier
                            .offset(x = breathPosX.dp, y = breathPosY.dp)
                            .scale(breathScale)
                    ) {
                        CircularStatGauge(
                            value = breath,
                            maxValue = 100f,
                            icon = AppIcons.Water,
                            fillColor = breathColor,
                            emptyColor = Color(0xCC000000),
                            size = 54.dp
                        )
                    }
                }
            }
            }
        }
    }
}
}
