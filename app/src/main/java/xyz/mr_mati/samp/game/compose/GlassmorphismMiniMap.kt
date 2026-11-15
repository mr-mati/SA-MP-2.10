package xyz.mr_mati.samp.game.ui.compose

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.mr_mati.samp.R
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun GlassmorphismMiniMap(
    playerX: Float,
    playerY: Float,
    onMapClick: () -> Unit,
    modifier: Modifier = Modifier,
    playerHeading: Float = 0f,
    isSatelliteMap: Boolean = false,
    is3DMap: Boolean = true,
    miniMapScale: Float = 8.5f,
    targetWorldX: Float? = null,
    targetWorldY: Float? = null
) {
    val mapBoxSize = 140.dp
    val density = LocalDensity.current
    val mapBoxSizePx = with(density) { mapBoxSize.toPx() }

    // Direct distance to target waypoint
    val directDistance = remember(playerX, playerY, targetWorldX, targetWorldY) {
        if (targetWorldX != null && targetWorldY != null) {
            val dx = targetWorldX - playerX
            val dy = targetWorldY - playerY
            sqrt(dx * dx + dy * dy)
        } else null
    }

    val northTextPaint = remember {
        Paint().apply {
            color = android.graphics.Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
    }

    Box(
        modifier = modifier
            .size(mapBoxSize)
            .shadow(14.dp, CircleShape)
            .clip(CircleShape)
            .background(Color(0xF5F8FAFC))
            .border(1.5.dp, Color(0xFF4ADE80), CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onMapClick() },
        contentAlignment = Alignment.Center
    ) {
        // Layer 1: Enhanced 3D Perspective Tilt Layer (GTA 5 Style)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .graphicsLayer(
                    rotationX = if (is3DMap) 50f else 0f,
                    scaleX = if (is3DMap) 1.38f else 1f,
                    scaleY = if (is3DMap) 1.38f else 1f,
                    cameraDistance = 6.5f * density.density
                ),
            contentAlignment = Alignment.Center
        ) {
            // Layer 2: Inner Map Rotation Layer (Rotation Z = playerHeading)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(rotationZ = playerHeading),
                contentAlignment = Alignment.Center
            ) {
                val normX = ((playerX + 3000f) / 6000f).coerceIn(0f, 1f)
                val normY = ((3000f - playerY) / 6000f).coerceIn(0f, 1f)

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
                                        contentDescription = "Mini Map Tile $r $c",
                                        contentScale = ContentScale.FillBounds,
                                        modifier = Modifier.weight(1f).fillMaxHeight()
                                    )
                                }
                            }
                        }
                    }
                }

                // Bearing Line & Ground Target Marker Inside Mini-Map
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)

                    if (targetWorldX != null && targetWorldY != null) {
                        val dxNorm = (targetWorldX - playerX) / 6000f
                        val dyNorm = (playerY - targetWorldY) / 6000f
                        val rawTarget = Offset(
                            x = center.x + dxNorm * mapBoxSizePx * miniMapScale,
                            y = center.y + dyNorm * mapBoxSizePx * miniMapScale
                        )

                        val dx = rawTarget.x - center.x
                        val dy = rawTarget.y - center.y
                        val distFromCenter = sqrt(dx * dx + dy * dy)
                        val maxRadius = (size.width / 2f) - 14f

                        val lineEnd = if (distFromCenter > maxRadius && distFromCenter > 0.001f) {
                            Offset(
                                x = center.x + (dx / distFromCenter) * maxRadius,
                                y = center.y + (dy / distFromCenter) * maxRadius
                            )
                        } else {
                            rawTarget
                        }

                        // 1. Dashed Directional Line from Center (Player) toward Destination
                        drawLine(
                            color = Color(0x99EF4444),
                            start = center,
                            end = lineEnd,
                            strokeWidth = 3f,
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                        )

                        // 2. Red Ground Marker when Destination is inside Mini-Map Viewport
                        if (distFromCenter <= maxRadius) {
                            drawCircle(Color(0x66EF4444), radius = 11f, center = rawTarget)
                            drawCircle(Color(0xFFEF4444), radius = 6f, center = rawTarget)
                            drawCircle(Color.White, radius = 2.5f, center = rawTarget)
                        }
                    }
                }
            }

            // Green Directional Arrow for Player in Center
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val arrowPath = Path().apply {
                    moveTo(center.x, center.y - 9f)
                    lineTo(center.x + 7f, center.y + 7f)
                    lineTo(center.x, center.y + 3.5f)
                    lineTo(center.x - 7f, center.y + 7f)
                    close()
                }
                drawPath(arrowPath, color = Color(0x99000000), style = Stroke(width = 3.5f))
                drawPath(arrowPath, color = Color(0xFF10B981))
                drawPath(arrowPath, color = Color.White, style = Stroke(width = 1.5f))
            }
        }

        // Outer Ring Canvas (Non-tilted for clear rim indicators & North pointer)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)

            if (is3DMap) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xBB070B14), Color(0x22070B14), Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.38f
                    )
                )
            }

            // Target Direction Chevron Pointer on Circular Border Ring when Destination is far away
            if (targetWorldX != null && targetWorldY != null) {
                val dxNorm = (targetWorldX - playerX) / 6000f
                val dyNorm = (playerY - targetWorldY) / 6000f
                val rawDx = dxNorm * mapBoxSizePx * miniMapScale
                val rawDy = dyNorm * mapBoxSizePx * miniMapScale
                val distFromCenter = sqrt(rawDx * rawDx + rawDy * rawDy)
                val ringRadius = (size.width / 2f) - 10f

                if (distFromCenter > ringRadius - 6f) {
                    val baseAngleRad = atan2(rawDy, rawDx)
                    val rotatedAngleRad = baseAngleRad + Math.toRadians(playerHeading.toDouble()).toFloat()
                    val rotatedAngleDeg = Math.toDegrees(rotatedAngleRad.toDouble()).toFloat()

                    val edgePos = Offset(
                        x = center.x + cos(rotatedAngleRad) * ringRadius,
                        y = center.y + sin(rotatedAngleRad) * ringRadius
                    )

                    rotate(degrees = rotatedAngleDeg + 90f, pivot = edgePos) {
                        val pointerPath = Path().apply {
                            moveTo(edgePos.x, edgePos.y - 9f)      // Tip points outward toward destination
                            lineTo(edgePos.x + 6f, edgePos.y + 5f)
                            lineTo(edgePos.x, edgePos.y + 2f)
                            lineTo(edgePos.x - 6f, edgePos.y + 5f)
                            close()
                        }
                        drawPath(pointerPath, color = Color(0xCC000000), style = Stroke(width = 3.5f))
                        drawPath(pointerPath, color = Color(0xFFEF4444))
                        drawPath(pointerPath, color = Color.White, style = Stroke(width = 1.5f))
                    }
                }
            }

            // North Compass Badge with "N"
            val northAngleRad = Math.toRadians((playerHeading - 90f).toDouble()).toFloat()
            val northRadius = (size.width / 2f) - 11f
            val northPos = Offset(
                x = center.x + cos(northAngleRad) * northRadius,
                y = center.y + sin(northAngleRad) * northRadius
            )

            drawCircle(Color(0xEE0F172A), radius = 10.5f, center = northPos)
            drawCircle(Color(0xFFEF4444), radius = 9f, center = northPos, style = Stroke(width = 1.8f))

            val textOffsetY = (northTextPaint.descent() + northTextPaint.ascent()) / 2f
            drawContext.canvas.nativeCanvas.drawText(
                "N",
                northPos.x,
                northPos.y - textOffsetY,
                northTextPaint
            )
        }

        // Circular Glassmorphic Border Ring
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = CircleShape,
            color = Color.Transparent,
            border = BorderStroke(2.dp, Color(0x80FFFFFF))
        ) {}

        // Location & Distance Badge at Bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 5.dp)
                .clip(CircleShape)
                .background(Color(0xE6090D16))
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (directDistance != null) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(10.dp)
                    )
                    Text(
                        text = if (directDistance > 1000f) String.format("%.1f km", directDistance / 1000f) else String.format("%d m", directDistance.roundToInt()),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFCA5A5)
                    )
                } else {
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
}
