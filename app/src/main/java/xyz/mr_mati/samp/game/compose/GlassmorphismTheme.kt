package xyz.mr_mati.samp.game.ui.compose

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

// Modern High-Contrast Palette for In-Game Glass Overlays
val GlassBackground = Color(0xF20F172A)          // Sleek Slate Dark Glass (High Contrast Overlay)
val GlassBackgroundLight = Color(0xFFFFFFFF)     // Crisp White Surface
val GlassBorder = Color(0x5038BDF8)              // Soft Sky Blue Rim
val GlassBorderHighlight = Color(0xFF4ADE80)     // Vibrant Mint Rim
val GlassAccentGreen = Color(0xFF4ADE80)         // Soft Mint Primary Accent
val GlassAccentGreenDark = Color(0xFF15803D)     // Deep Forest Green for Light Backgrounds
val GlassAccentCyan = Color(0xFF34D399)          // Soft Emerald Mint
val GlassTextPrimary = Color(0xFFF8FAFC)         // Crisp Light Primary Text (for Dark Cards)
val GlassTextDarkPrimary = Color(0xFF0F172A)     // Dark Charcoal Primary Text (for Light Cards/Buttons)
val GlassTextMuted = Color(0xFF94A3B8)           // Muted Slate Text
val GlassTextGreenOnLight = Color(0xFF15803D)    // High-Contrast Green Text on Light BG
val GlassTextOnGreenButton = Color(0xFF0F172A)   // High-Contrast Dark Text on Green Buttons

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    backgroundColor: Color = GlassBackground,
    borderColor: Color = GlassBorder,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 6.dp,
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
                        backgroundColor.copy(alpha = (backgroundColor.alpha * 0.95f).coerceAtMost(1f))
                    )
                )
            )
            .border(
                border = BorderStroke(
                    borderWidth,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            borderColor,
                            borderColor.copy(alpha = 0.4f)
                        )
                    )
                ),
                shape = shape
            )
    ) {
        content()
    }
}
