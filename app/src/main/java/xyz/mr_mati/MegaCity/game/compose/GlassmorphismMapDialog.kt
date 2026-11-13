package xyz.mr_mati.MegaCity.game.ui.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import xyz.mr_mati.MegaCity.R
import xyz.mr_mati.MegaCity.game.SAMP
import kotlin.math.roundToInt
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
    playerX: Float = 0f,
    playerY: Float = 0f,
    isSatelliteMap: MutableState<Boolean> = remember { mutableStateOf(false) },
    targetWorldX: MutableState<Float?> = remember { mutableStateOf(null) },
    targetWorldY: MutableState<Float?> = remember { mutableStateOf(null) },
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        var scale by remember { mutableFloatStateOf(2.5f) }
        var offset by remember { mutableStateOf(Offset.Zero) }

        val currentMapType = if (isSatelliteMap.value) MapType.SATELLITE else MapType.STANDARD

        val roadRoute = remember(playerX, playerY, targetWorldX.value, targetWorldY.value) {
            if (targetWorldX.value != null && targetWorldY.value != null) {
                SanAndreasRoadGraph.findRoadRoute(playerX, playerY, targetWorldX.value!!, targetWorldY.value!!)
            } else {
                emptyList()
            }
        }

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFF050811)) // Fully Opaque dark background to cover any native menus
                .clickable(enabled = false) {}
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassCard(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
                shape = RoundedCornerShape(20.dp),
                backgroundColor = Color(0xF20A0F1D),
                borderColor = Color(0x35FFFFFF)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Top Header Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0x801E293B))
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
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x3310B981)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Map,
                                    contentDescription = null,
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "نقشه و مسیریابی San Andreas",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = if (currentMapType == MapType.SATELLITE) "نمای ماهواره‌ای | لمس روی نقشه برای مسیریابی" else "نمای استاندارد | لمس روی نقشه برای مسیریابی",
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
                                    contentDescription = "بستن نقشه",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Interactive Square 1:1 Map Area using BoxWithConstraints
                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clipToBounds(),
                        contentAlignment = Alignment.Center
                    ) {
                        // Exact square dimension fitting the viewport height/width without stretching
                        val baseMapDp = min(maxWidth, maxHeight)
                        val density = LocalDensity.current
                        val baseMapPx = with(density) { baseMapDp.toPx() }

                        // Automatically center map on player location at ideal initial zoom (scale = 2.5f) when opened!
                        LaunchedEffect(isVisible) {
                            if (isVisible) {
                                scale = 2.5f
                                val normX = ((playerX + 3000f) / 6000f).coerceIn(0f, 1f)
                                val normY = ((3000f - playerY) / 6000f).coerceIn(0f, 1f)
                                val maxPan = (baseMapPx * scale) / 2f
                                offset = Offset(
                                    x = ((0.5f - normX) * baseMapPx * scale).coerceIn(-maxPan, maxPan),
                                    y = ((0.5f - normY) * baseMapPx * scale).coerceIn(-maxPan, maxPan)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(baseMapPx) {
                                    detectTransformGestures { centroid, pan, zoom, _ ->
                                        val oldScale = scale
                                        val newScale = (scale * zoom).coerceIn(1.0f, 12f)
                                        val scaleFactor = newScale / oldScale

                                        val center = Offset(size.width / 2f, size.height / 2f)
                                        val focal = centroid - center

                                        val maxPan = (baseMapPx * newScale) / 2f
                                        offset = Offset(
                                            x = ((offset.x - focal.x) * scaleFactor + focal.x + pan.x).coerceIn(-maxPan, maxPan),
                                            y = ((offset.y - focal.y) * scaleFactor + focal.y + pan.y).coerceIn(-maxPan, maxPan)
                                        )
                                        scale = newScale
                                    }
                                }
                                .pointerInput(baseMapPx) {
                                    detectTapGestures { tapOffset ->
                                        val cX = size.width / 2f + offset.x
                                        val cY = size.height / 2f + offset.y
                                        val mapDim = baseMapPx * scale

                                        val normX = (tapOffset.x - (cX - mapDim / 2f)) / mapDim
                                        val normY = (tapOffset.y - (cY - mapDim / 2f)) / mapDim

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
                            val useTileGrid = scale > 1.8f

                            // 1:1 Perfect Square Map Container matching baseMapPx exactly
                            Box(
                                modifier = Modifier
                                    .size(baseMapDp)
                                    .graphicsLayer(
                                        scaleX = scale,
                                        scaleY = scale,
                                        translationX = offset.x,
                                        translationY = offset.y
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!useTileGrid) {
                                    val mapDrawableRes = if (currentMapType == MapType.SATELLITE) R.drawable.map_satellite else R.drawable.map_full
                                    Image(
                                        painter = painterResource(id = mapDrawableRes),
                                        contentDescription = "San Andreas Map Overview",
                                        contentScale = ContentScale.FillBounds,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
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
                                }
                            }

                            // Overlay Canvas using the EXACT same baseMapPx & offset
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cX = size.width / 2f + offset.x
                                val cY = size.height / 2f + offset.y
                                val mapDim = baseMapPx * scale

                                fun worldToScreen(wx: Float, wy: Float): Offset {
                                    val normX = ((wx + 3000f) / 6000f).coerceIn(0f, 1f)
                                    val normY = ((3000f - wy) / 6000f).coerceIn(0f, 1f)
                                    return Offset(
                                        x = cX - mapDim / 2f + normX * mapDim,
                                        y = cY - mapDim / 2f + normY * mapDim
                                    )
                                }

                                // Draw Navigation Route (with Quadratic Bezier curve smoothing along streets)
                                if (roadRoute.size >= 2) {
                                    val pts = roadRoute.map { worldToScreen(it.x, it.y) }
                                    val path = Path()
                                    path.moveTo(pts.first().x, pts.first().y)

                                    if (pts.size == 2) {
                                        path.lineTo(pts[1].x, pts[1].y)
                                    } else {
                                        for (i in 1 until pts.size - 1) {
                                            val curr = pts[i]
                                            val next = pts[i + 1]
                                            val midX = (curr.x + next.x) / 2f
                                            val midY = (curr.y + next.y) / 2f
                                            path.quadraticBezierTo(curr.x, curr.y, midX, midY)
                                        }
                                        path.lineTo(pts.last().x, pts.last().y)
                                    }

                                    // Glowing Neon Blue Route Line
                                    drawPath(
                                        path = path,
                                        color = Color(0x6038BDF8),
                                        style = Stroke(width = 12f * scale.coerceAtMost(2.5f), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                    )
                                    drawPath(
                                        path = path,
                                        color = Color(0xFF38BDF8),
                                        style = Stroke(width = 6f * scale.coerceAtMost(2.5f), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                    )
                                }

                                // Target Waypoint Marker (Red)
                                if (targetWorldX.value != null && targetWorldY.value != null) {
                                    val targetPoint = worldToScreen(targetWorldX.value!!, targetWorldY.value!!)
                                    drawCircle(Color(0x60EF4444), radius = 20f, center = targetPoint)
                                    drawCircle(Color(0xFFEF4444), radius = 8f, center = targetPoint)
                                    drawCircle(Color.White, radius = 3.5f, center = targetPoint)
                                }

                                // Current Player Marker (Green)
                                val playerPoint = worldToScreen(playerX, playerY)
                                drawCircle(Color(0x6010B981), radius = 18f, center = playerPoint)
                                drawCircle(Color(0xFF10B981), radius = 7.5f, center = playerPoint)
                                drawCircle(Color.White, radius = 3f, center = playerPoint)
                            }
                        }

                        // Top Left Location & Road Waypoint Distance Banner
                        Column(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xD00F172A),
                                border = BorderStroke(1.dp, Color(0x33FFFFFF))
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
                                        text = String.format("موقعیت شما: X: %.0f | Y: %.0f", playerX, playerY),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            if (targetWorldX.value != null && targetWorldY.value != null) {
                                var roadDistMeters = 0f
                                if (roadRoute.size >= 2) {
                                    for (i in 0 until roadRoute.size - 1) {
                                        val dx = roadRoute[i + 1].x - roadRoute[i].x
                                        val dy = roadRoute[i + 1].y - roadRoute[i].y
                                        roadDistMeters += sqrt(dx * dx + dy * dy)
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xD00F172A),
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
                                            text = if (roadDistMeters > 1000f) String.format("مسیر خیابانی | %.1f کیلومتر", roadDistMeters / 1000f) else String.format("مسیر خیابانی | %d متر", roadDistMeters.roundToInt()),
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
                                                contentDescription = "حذف مسیر",
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Map Control Floating Action Buttons
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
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
                                onClick = { scale = (scale + 0.8f).coerceAtMost(12f) }
                            )
                            FloatingMapButton(
                                icon = Icons.Default.Remove,
                                onClick = { scale = (scale - 0.8f).coerceAtLeast(1.0f) }
                            )
                            FloatingMapButton(
                                icon = Icons.Default.LocationOn,
                                onClick = {
                                    scale = 2.5f
                                    val normX = ((playerX + 3000f) / 6000f).coerceIn(0f, 1f)
                                    val normY = ((3000f - playerY) / 6000f).coerceIn(0f, 1f)
                                    val maxPan = (baseMapPx * scale) / 2f
                                    offset = Offset(
                                        x = ((0.5f - normX) * baseMapPx * scale).coerceIn(-maxPan, maxPan),
                                        y = ((0.5f - normY) * baseMapPx * scale).coerceIn(-maxPan, maxPan)
                                    )
                                }
                            )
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
        color = Color(0xE00F172A),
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
