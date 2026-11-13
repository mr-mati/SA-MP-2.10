package xyz.mr_mati.MegaCity.game.ui.compose

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.mr_mati.MegaCity.R
import kotlin.math.sqrt

@Composable
fun GlassmorphismMiniMap(
    playerX: Float,
    playerY: Float,
    playerHeading: Float = 0f,
    onMapClick: () -> Unit,
    isSatelliteMap: Boolean = false,
    is3DMap: Boolean = true,
    targetWorldX: Float? = null,
    targetWorldY: Float? = null,
    modifier: Modifier = Modifier
) {
    val mapBoxSize = 135.dp
    val density = LocalDensity.current
    val mapBoxSizePx = with(density) { mapBoxSize.toPx() }
    val context = LocalContext.current

    val animatedTilt by animateFloatAsState(
        targetValue = if (is3DMap) 40f else 0f,
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "miniMapTilt"
    )
    val animatedScale by animateFloatAsState(
        targetValue = if (is3DMap) 1.22f else 1.0f,
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "miniMapScale"
    )

    Box(
        modifier = modifier
            .size(mapBoxSize)
            .shadow(12.dp, CircleShape)
            .clip(CircleShape)
            .background(Color(0xE00F172A))
            .clickable { onMapClick() },
        contentAlignment = Alignment.Center
    ) {
        // Outer 3D Perspective Tilt Layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .graphicsLayer {
                    rotationX = animatedTilt
                    scaleX = animatedScale
                    scaleY = animatedScale
                    cameraDistance = 10f * density.density
                },
            contentAlignment = Alignment.Center
        ) {
            // Inner Rotation Layer (Rotation Z = playerHeading)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationZ = playerHeading
                    },
                contentAlignment = Alignment.Center
            ) {
                // World bounds: -3000 to +3000 -> normX in [0..1], normY in [0..1]
                val normX = ((playerX + 3000f) / 6000f).coerceIn(0f, 1f)
                val normY = ((3000f - playerY) / 6000f).coerceIn(0f, 1f)

                // Zoomed in close to nearby streets and buildings (8.5x scale)
                val miniMapScale = 8.5f
                val transX = (0.5f - normX) * mapBoxSizePx * miniMapScale
                val transY = (0.5f - normY) * mapBoxSizePx * miniMapScale

                val miniMapType = if (isSatelliteMap) MapType.SATELLITE else MapType.STANDARD

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = miniMapScale,
                            scaleY = miniMapScale,
                            translationX = transX,
                            translationY = transY
                        )
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        for (r in 0..3) {
                            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                for (c in 0..3) {
                                    Image(
                                        painter = painterResource(id = getTileResId(r, c, miniMapType)),
                                        contentDescription = "MiniMap Tile $r $c",
                                        contentScale = ContentScale.FillBounds,
                                        modifier = Modifier.weight(1f).fillMaxHeight()
                                    )
                                }
                            }
                        }
                    }
                }

                // Center Green Player Marker, GPS Route & Waypoint Blip
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)

                    // Render GPS Route Line on Mini-Map
                    if (targetWorldX != null && targetWorldY != null) {
                        val routePoints = SanAndreasRoadGraph.findRoadRoute(
                            playerX, playerY,
                            targetWorldX, targetWorldY,
                            context
                        )
                        if (routePoints.size >= 2) {
                            val miniMapPts = routePoints.map { pt ->
                                val ptNormX = ((pt.x + 3000f) / 6000f).coerceIn(0f, 1f)
                                val ptNormY = ((3000f - pt.y) / 6000f).coerceIn(0f, 1f)
                                val ptTransX = (ptNormX - normX) * mapBoxSizePx * miniMapScale
                                val ptTransY = (ptNormY - normY) * mapBoxSizePx * miniMapScale
                                Offset(center.x + ptTransX, center.y + ptTransY)
                            }

                            val routePath = Path()
                            routePath.moveTo(miniMapPts.first().x, miniMapPts.first().y)
                            for (i in 1 until miniMapPts.size) {
                                routePath.lineTo(miniMapPts[i].x, miniMapPts[i].y)
                            }

                            // Dark 3D Drop-Shadow Ribbon Stroke
                            drawPath(
                                path = routePath,
                                color = Color(0xAA000000),
                                style = Stroke(width = 12f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            // Glowing Neon Blue Route Line
                            drawPath(
                                path = routePath,
                                color = Color(0x6038BDF8),
                                style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            drawPath(
                                path = routePath,
                                color = Color(0xFF38BDF8),
                                style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }

                    // Render Red Waypoint Target Blip on Mini-Map if present
                    if (targetWorldX != null && targetWorldY != null) {
                        val tNormX = ((targetWorldX + 3000f) / 6000f).coerceIn(0f, 1f)
                        val tNormY = ((3000f - targetWorldY) / 6000f).coerceIn(0f, 1f)

                        val tTransX = (tNormX - normX) * mapBoxSizePx * miniMapScale
                        val tTransY = (tNormY - normY) * mapBoxSizePx * miniMapScale

                        val distFromCenter = sqrt(tTransX * tTransX + tTransY * tTransY)
                        val maxRadius = size.width / 2f - 12f

                        if (distFromCenter <= maxRadius) {
                            val targetMiniMapOffset = Offset(center.x + tTransX, center.y + tTransY)
                            drawCircle(Color(0x60EF4444), radius = 12f, center = targetMiniMapOffset)
                            drawCircle(Color(0xFFEF4444), radius = 6f, center = targetMiniMapOffset)
                            drawCircle(Color.White, radius = 2f, center = targetMiniMapOffset)
                        } else {
                            // Edge indicator on mini-map boundary
                            val clampedOffset = Offset(
                                x = center.x + (tTransX / distFromCenter) * maxRadius,
                                y = center.y + (tTransY / distFromCenter) * maxRadius
                            )
                            drawCircle(Color(0xFFEF4444), radius = 7f, center = clampedOffset)
                            drawCircle(Color.White, radius = 2.5f, center = clampedOffset)
                        }
                    }

                    drawCircle(Color(0x5010B981), radius = 14f, center = center)
                    drawCircle(Color(0xFF10B981), radius = 5.5f, center = center)
                    drawCircle(Color.White, radius = 2.2f, center = center)
                }
            }
        }

        // Top Horizon Depth Gradient for True 3D Horizon Effect (Visible when in 3D Mode)
        if (is3DMap) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xDD050811),
                                Color(0x66050811),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // Circular Glassmorphic Border Ring
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = CircleShape,
            color = Color.Transparent,
            border = BorderStroke(2.dp, Color(0x60FFFFFF))
        ) {}

        // Small Location Badge at Bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 6.dp)
                .clip(CircleShape)
                .background(Color(0xCC090D16))
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CompassCalibration,
                    contentDescription = null,
                    tint = Color(0xFF10B981),
                    modifier = Modifier.size(10.dp)
                )
                Text(
                    text = String.format("X: %.0f Y: %.0f", playerX, playerY),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
