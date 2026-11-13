package xyz.mr_mati.MegaCity.game.ui.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import xyz.mr_mati.MegaCity.R
import xyz.mr_mati.MegaCity.game.SAMP
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class MapType {
    STANDARD,
    SATELLITE
}

fun getTileResId(row: Int, col: Int, mapType: MapType): Int {
    return when (mapType) {
        MapType.STANDARD -> when (row) {
            0 -> when (col) { 0 -> R.drawable.tile_map_0_0; 1 -> R.drawable.tile_map_0_1; 2 -> R.drawable.tile_map_0_2; else -> R.drawable.tile_map_0_3 }
            1 -> when (col) { 0 -> R.drawable.tile_map_1_0; 1 -> R.drawable.tile_map_1_1; 2 -> R.drawable.tile_map_1_2; else -> R.drawable.tile_map_1_3 }
            2 -> when (col) { 0 -> R.drawable.tile_map_2_0; 1 -> R.drawable.tile_map_2_1; 2 -> R.drawable.tile_map_2_2; else -> R.drawable.tile_map_2_3 }
            else -> when (col) { 0 -> R.drawable.tile_map_3_0; 1 -> R.drawable.tile_map_3_1; 2 -> R.drawable.tile_map_3_2; else -> R.drawable.tile_map_3_3 }
        }
        MapType.SATELLITE -> when (row) {
            0 -> when (col) { 0 -> R.drawable.tile_sat_0_0; 1 -> R.drawable.tile_sat_0_1; 2 -> R.drawable.tile_sat_0_2; else -> R.drawable.tile_sat_0_3 }
            1 -> when (col) { 0 -> R.drawable.tile_sat_1_0; 1 -> R.drawable.tile_sat_1_1; 2 -> R.drawable.tile_sat_1_2; else -> R.drawable.tile_sat_1_3 }
            2 -> when (col) { 0 -> R.drawable.tile_sat_2_0; 1 -> R.drawable.tile_sat_2_1; 2 -> R.drawable.tile_sat_2_2; else -> R.drawable.tile_sat_2_3 }
            else -> when (col) { 0 -> R.drawable.tile_sat_3_0; 1 -> R.drawable.tile_sat_3_1; 2 -> R.drawable.tile_sat_3_2; else -> R.drawable.tile_sat_3_3 }
        }
    }
}

@Composable
fun GlassmorphismMapDialog(
    isVisible: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    playerX: Float = 0f,
    playerY: Float = 0f,
    isSatelliteMap: MutableState<Boolean> = remember { mutableStateOf(false) },
    is3DMap: MutableState<Boolean> = remember { mutableStateOf(true) },
    targetWorldX: MutableState<Float?> = remember { mutableStateOf(null) },
    targetWorldY: MutableState<Float?> = remember { mutableStateOf(null) }
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(animationSpec = tween(280)) + scaleIn(initialScale = 0.88f, animationSpec = spring(stiffness = 380f)),
        exit = fadeOut(animationSpec = tween(200)) + scaleOut(targetScale = 0.92f, animationSpec = tween(200))
    ) {
        val coroutineScope = rememberCoroutineScope()
        val currentMapType = if (isSatelliteMap.value) MapType.SATELLITE else MapType.STANDARD

        // Configuration Change & Screen Rotation State Preservation (Center World Coords)
        var centerWorldX by rememberSaveable { mutableFloatStateOf(playerX) }
        var centerWorldY by rememberSaveable { mutableFloatStateOf(playerY) }

        // Smooth Animatable Scale and Offset for 60/120 FPS GPU transitions
        val animatableScale = remember { Animatable(2.5f) }
        val animatableOffset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }

        // Continuous pulse animation for Player & Waypoint markers
        val infiniteTransition = rememberInfiniteTransition(label = "mapPulse")
        val pulseRadius by infiniteTransition.animateFloat(
            initialValue = 10f,
            targetValue = 22f,
            animationSpec = infiniteRepeatable(
                animation = tween(1100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulseRadius"
        )

        val animatedTilt by animateFloatAsState(
            targetValue = if (is3DMap.value) 32f else 0f,
            animationSpec = spring(dampingRatio = 0.75f, stiffness = 280f),
            label = "mapTilt"
        )

        // Note: Complex road path calculation commented out as requested for initial release.

        // Outer UI Layer in RTL Layout Direction for Persian/Arabic UI Text and Badges
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color(0xE8050811)) // Semi-transparent glass backdrop
                    .clickable(enabled = false) {}
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(2.dp),
                    shape = RoundedCornerShape(22.dp),
                    backgroundColor = Color(0xF40A0F1D),
                    borderColor = Color(0x38FFFFFF)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Top Header Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0x901E293B))
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x3310B981)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Map,
                                        contentDescription = null,
                                        tint = Color(0xFF10B981),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = stringResource(R.string.map_dialog_title),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (is3DMap.value) stringResource(R.string.map_dialog_sub_3d) else stringResource(R.string.map_dialog_sub_2d),
                                        fontSize = 10.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                }
                            }

                            Surface(
                                onClick = onClose,
                                shape = CircleShape,
                                color = Color(0x33EF4444),
                                border = BorderStroke(1.dp, Color(0x66EF4444))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .padding(6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = stringResource(R.string.map_close),
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // Interactive Map Area - CRITICAL: Forced LTR Layout Direction for 1:1 Map Grid Accuracy!
                        BoxWithConstraints(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clipToBounds(),
                            contentAlignment = Alignment.Center
                        ) {
                            val baseMapDp = min(this.maxWidth, this.maxHeight)
                            val density = LocalDensity.current
                            val baseMapPx = with(density) { baseMapDp.toPx() }

                            // Synchronize map center and orientation change recalculations
                            LaunchedEffect(isVisible, baseMapPx) {
                                if (isVisible) {
                                    val normX = ((centerWorldX + 3000f) / 6000f).coerceIn(0f, 1f)
                                    val normY = ((3000f - centerWorldY) / 6000f).coerceIn(0f, 1f)
                                    val curScale = animatableScale.value
                                    val maxPan = (baseMapPx * curScale) / 2f
                                    val targetOff = Offset(
                                        x = ((0.5f - normX) * baseMapPx * curScale).coerceIn(-maxPan, maxPan),
                                        y = ((0.5f - normY) * baseMapPx * curScale).coerceIn(-maxPan, maxPan)
                                    )
                                    coroutineScope.launch {
                                        animatableOffset.snapTo(targetOff)
                                    }
                                }
                            }

                            // Center on Player position upon initial open
                            LaunchedEffect(isVisible) {
                                if (isVisible) {
                                    centerWorldX = playerX
                                    centerWorldY = playerY
                                    val normX = ((playerX + 3000f) / 6000f).coerceIn(0f, 1f)
                                    val normY = ((3000f - playerY) / 6000f).coerceIn(0f, 1f)
                                    val initialScale = 2.5f
                                    val maxPan = (baseMapPx * initialScale) / 2f
                                    val targetOff = Offset(
                                        x = ((0.5f - normX) * baseMapPx * initialScale).coerceIn(-maxPan, maxPan),
                                        y = ((0.5f - normY) * baseMapPx * initialScale).coerceIn(-maxPan, maxPan)
                                    )
                                    coroutineScope.launch {
                                        animatableScale.snapTo(initialScale)
                                        animatableOffset.snapTo(targetOff)
                                    }
                                }
                            }

                            // EXPLICIT LTR WRAPPER FOR 2D GEOGRAPHIC TILE GRID & CANVAS DRAWING
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .pointerInput(baseMapPx) {
                                            detectTransformGestures { centroid, pan, zoom, _ ->
                                                coroutineScope.launch {
                                                    val oldScale = animatableScale.value
                                                    val newScale = (oldScale * zoom).coerceIn(1.0f, 12f)
                                                    val scaleFactor = newScale / oldScale

                                                    val center = Offset(size.width / 2f, size.height / 2f)
                                                    val focal = centroid - center

                                                    val maxPan = (baseMapPx * newScale) / 2f
                                                    val curOffset = animatableOffset.value
                                                    val newOffset = Offset(
                                                        x = ((curOffset.x - focal.x) * scaleFactor + focal.x + pan.x).coerceIn(-maxPan, maxPan),
                                                        y = ((curOffset.y - focal.y) * scaleFactor + focal.y + pan.y).coerceIn(-maxPan, maxPan)
                                                    )
                                                    animatableScale.snapTo(newScale)
                                                    animatableOffset.snapTo(newOffset)

                                                    // Track center world coordinates for seamless orientation change preservation
                                                    val normCX = 0.5f - (newOffset.x / (baseMapPx * newScale))
                                                    val normCY = 0.5f - (newOffset.y / (baseMapPx * newScale))
                                                    centerWorldX = (normCX * 6000f - 3000f).coerceIn(-3000f, 3000f)
                                                    centerWorldY = (3000f - normCY * 6000f).coerceIn(-3000f, 3000f)
                                                }
                                            }
                                        }
                                        .pointerInput(baseMapPx) {
                                            detectTapGestures { tapOffset ->
                                                val curScale = animatableScale.value
                                                val curOffset = animatableOffset.value

                                                val cX = size.width / 2f + curOffset.x
                                                val cY = size.height / 2f + curOffset.y
                                                val mapDim = baseMapPx * curScale

                                                val dxScreen = tapOffset.x - cX
                                                val dyScreen = tapOffset.y - cY

                                                var dXmap = dxScreen
                                                var dYmap = dyScreen

                                                // Exact 3D Perspective Raycast Unprojection
                                                if (is3DMap.value && animatedTilt > 0f) {
                                                    val rad = Math.toRadians(animatedTilt.toDouble()).toFloat()
                                                    val cosTilt = cos(rad)
                                                    val sinTilt = sin(rad)
                                                    val camDistPx = 14f * density.density * density.density

                                                    if (cosTilt > 0.1f) {
                                                        dYmap = dyScreen / cosTilt
                                                        val perspectiveScale = 1.0f - (dYmap * sinTilt / camDistPx)
                                                        if (perspectiveScale > 0.2f) {
                                                            dXmap = dxScreen / perspectiveScale
                                                        }
                                                    }
                                                }

                                                val normX = 0.5f + (dXmap / mapDim)
                                                val normY = 0.5f + (dYmap / mapDim)

                                                if (normX in 0f..1f && normY in 0f..1f) {
                                                    val wX = (normX * 6000f - 3000f).coerceIn(-3000f, 3000f)
                                                    val wY = (3000f - normY * 6000f).coerceIn(-3000f, 3000f)

                                                    targetWorldX.value = wX
                                                    targetWorldY.value = wY

                                                    try {
                                                        SAMP.getInstance()?.setWaypoint(wX, wY)
                                                    } catch (e: Exception) {
                                                        e.printStackTrace()
                                                    }
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Unified 3D Perspective Box wrapping map tiles and route/marker Canvas!
                                    // Hardware-accelerated graphicsLayer for 60/120 FPS GPU rendering
                                    Box(
                                        modifier = Modifier
                                            .size(baseMapDp)
                                            .graphicsLayer {
                                                rotationX = animatedTilt
                                                cameraDistance = 14f * density.density
                                                scaleX = animatableScale.value
                                                scaleY = animatableScale.value
                                                translationX = animatableOffset.value.x
                                                translationY = animatableOffset.value.y
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        // Unified 4x4 Seamless Map Tile Grid in LTR order (0..3 Left to Right)
                                        Column(modifier = Modifier.fillMaxSize()) {
                                            for (r in 0..3) {
                                                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                                    for (c in 0..3) {
                                                        Image(
                                                            painter = painterResource(id = getTileResId(r, c, currentMapType)),
                                                            contentDescription = "Map Tile $r $c",
                                                            contentScale = ContentScale.FillBounds,
                                                            modifier = Modifier.weight(1f).fillMaxHeight()
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // Overlay Canvas inside exact same shared 3D parent Box!
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            fun worldToScreen(wx: Float, wy: Float): Offset {
                                                val normX = ((wx + 3000f) / 6000f).coerceIn(0f, 1f)
                                                val normY = ((3000f - wy) / 6000f).coerceIn(0f, 1f)
                                                return Offset(
                                                    x = normX * baseMapPx,
                                                    y = normY * baseMapPx
                                                )
                                            }

                                            val curScale = animatableScale.value
                                            val invScale = 1f / curScale.coerceAtLeast(1f)

                                            // Dashed Bearing Line connecting Player to Target Waypoint
                                            if (targetWorldX.value != null && targetWorldY.value != null) {
                                                val playerPoint = worldToScreen(playerX, playerY)
                                                val targetPoint = worldToScreen(targetWorldX.value!!, targetWorldY.value!!)

                                                drawLine(
                                                    color = Color(0x99EF4444),
                                                    start = playerPoint,
                                                    end = targetPoint,
                                                    strokeWidth = 3f * invScale,
                                                    cap = StrokeCap.Round,
                                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f * invScale, 8f * invScale), 0f)
                                                )
                                            }

                                            // Target Waypoint Marker (Red with subtle pulse aura - scaled to stay visually constant)
                                            if (targetWorldX.value != null && targetWorldY.value != null) {
                                                val targetPoint = worldToScreen(targetWorldX.value!!, targetWorldY.value!!)
                                                val auraR = (pulseRadius * 0.40f) * invScale
                                                val markerR = 4.5f * invScale
                                                val innerR = 1.8f * invScale

                                                drawCircle(Color(0x55EF4444), radius = auraR + (2.5f * invScale), center = targetPoint)
                                                drawCircle(Color(0x80EF4444), radius = auraR, center = targetPoint)
                                                drawCircle(Color(0xFFEF4444), radius = markerR, center = targetPoint)
                                                drawCircle(Color.White, radius = innerR, center = targetPoint)
                                            }

                                            // Current Player Marker (Emerald Green - scaled to stay visually constant)
                                            val playerPoint = worldToScreen(playerX, playerY)
                                            val auraR = (pulseRadius * 0.40f) * invScale
                                            val markerR = 4.5f * invScale
                                            val innerR = 1.8f * invScale

                                            drawCircle(Color(0x5510B981), radius = auraR + (2.5f * invScale), center = playerPoint)
                                            drawCircle(Color(0x8010B981), radius = auraR, center = playerPoint)
                                            drawCircle(Color(0xFF10B981), radius = markerR, center = playerPoint)
                                            drawCircle(Color.White, radius = innerR, center = playerPoint)
                                        }
                                    }
                                }
                            }

                            // Top Start Location & Navigation Route Badge (Aligned according to RTL/LTR UI direction)
                            Column(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xD80F172A),
                                    border = BorderStroke(1.dp, Color(0x38FFFFFF))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MyLocation,
                                            contentDescription = null,
                                            tint = Color(0xFF10B981),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.map_your_location, playerX, playerY),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }

                                if (targetWorldX.value != null && targetWorldY.value != null) {
                                    val dx = targetWorldX.value!! - playerX
                                    val dy = targetWorldY.value!! - playerY
                                    val distMeters = sqrt(dx * dx + dy * dy)

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color(0xD80F172A),
                                        border = BorderStroke(1.dp, Color(0x6638BDF8))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Navigation,
                                                contentDescription = null,
                                                tint = Color(0xFF38BDF8),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = if (distMeters > 1000f) stringResource(R.string.map_route_distance_km, distMeters / 1000f) else stringResource(R.string.map_route_distance_m, distMeters.roundToInt()),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFBAE6FD)
                                            )

                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0x33EF4444))
                                                    .clickable {
                                                        targetWorldX.value = null
                                                        targetWorldY.value = null
                                                        try {
                                                            SAMP.getInstance()?.setWaypoint(0f, 0f)
                                                        } catch (e: Exception) {
                                                            e.printStackTrace()
                                                        }
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = stringResource(R.string.map_delete_route),
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Floating Action Map Control Buttons
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FloatingMapButton(
                                    icon = Icons.Default.ViewInAr,
                                    onClick = {
                                        is3DMap.value = !is3DMap.value
                                        try {
                                            SAMP.getInstance()?.gameOverlayManager?.saveSettings()
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        }
                                    }
                                )
                                FloatingMapButton(
                                    icon = Icons.Default.Layers,
                                    onClick = {
                                        isSatelliteMap.value = !isSatelliteMap.value
                                        try {
                                            SAMP.getInstance()?.gameOverlayManager?.saveSettings()
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        }
                                    }
                                )
                                FloatingMapButton(
                                    icon = Icons.Default.Add,
                                    onClick = {
                                        coroutineScope.launch {
                                            val targetScale = (animatableScale.value + 0.9f).coerceAtMost(12f)
                                            animatableScale.animateTo(targetScale, spring(dampingRatio = 0.8f, stiffness = 300f))
                                        }
                                    }
                                )
                                FloatingMapButton(
                                    icon = Icons.Default.Remove,
                                    onClick = {
                                        coroutineScope.launch {
                                            val targetScale = (animatableScale.value - 0.9f).coerceAtLeast(1.0f)
                                            val maxPan = (baseMapPx * targetScale) / 2f
                                            val curOff = animatableOffset.value
                                            val targetOff = Offset(
                                                x = curOff.x.coerceIn(-maxPan, maxPan),
                                                y = curOff.y.coerceIn(-maxPan, maxPan)
                                            )
                                            launch { animatableScale.animateTo(targetScale, spring(dampingRatio = 0.8f, stiffness = 300f)) }
                                            launch { animatableOffset.animateTo(targetOff, spring(dampingRatio = 0.8f, stiffness = 300f)) }
                                        }
                                    }
                                )
                                FloatingMapButton(
                                    icon = Icons.Default.LocationOn,
                                    onClick = {
                                        coroutineScope.launch {
                                            centerWorldX = playerX
                                            centerWorldY = playerY
                                            val targetScale = 2.5f
                                            val normX = ((playerX + 3000f) / 6000f).coerceIn(0f, 1f)
                                            val normY = ((3000f - playerY) / 6000f).coerceIn(0f, 1f)
                                            val maxPan = (baseMapPx * targetScale) / 2f
                                            val targetOff = Offset(
                                                x = ((0.5f - normX) * baseMapPx * targetScale).coerceIn(-maxPan, maxPan),
                                                y = ((0.5f - normY) * baseMapPx * targetScale).coerceIn(-maxPan, maxPan)
                                            )
                                            launch { animatableScale.animateTo(targetScale, spring(dampingRatio = 0.82f, stiffness = 320f)) }
                                            launch { animatableOffset.animateTo(targetOff, spring(dampingRatio = 0.82f, stiffness = 320f)) }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingMapButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color(0xE80F172A),
        border = BorderStroke(1.dp, Color(0x40FFFFFF)),
        modifier = Modifier.shadow(6.dp, CircleShape)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
