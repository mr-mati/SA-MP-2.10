package xyz.mr_mati.MegaCity.game.ui.compose

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Apple iOS 18 Liquid Glassmorphism Palette
val GlassBackground = Color(0x350F172A)         // Ultra-sleek Translucent Dark Slate
val GlassBackgroundLight = Color(0x25FFFFFF)    // Translucent Light Glass
val GlassBorder = Color(0x35FFFFFF)             // Glowing iOS White Rim
val GlassBorderHighlight = Color(0x8038BDF8)    // Vibrant Cyan Glass Rim
val GlassAccentGreen = Color(0xFF10B981)        // Emerald Green Accent
val GlassAccentCyan = Color(0xFF38BDF8)         // Cyan Accent
val GlassTextPrimary = Color(0xFFF8FAFC)        // Crisp White Text
val GlassTextMuted = Color(0xFF94A3B8)          // Soft Muted Slate Text

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    backgroundColor: Color = GlassBackground,
    borderColor: Color = GlassBorder,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .then(if (elevation > 0.dp) Modifier.shadow(elevation, shape, clip = false) else Modifier)
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        backgroundColor,
                        backgroundColor.copy(alpha = backgroundColor.alpha * 0.75f)
                    )
                )
            )
            .border(
                border = BorderStroke(
                    borderWidth,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            borderColor,
                            borderColor.copy(alpha = 0.15f)
                        )
                    )
                ),
                shape = shape
            )
    ) {
        content()
    }
}

