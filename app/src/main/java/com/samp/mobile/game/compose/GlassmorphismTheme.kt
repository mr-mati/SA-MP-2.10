package com.samp.mobile.game.ui.compose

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

// Liquid Glassmorphism Color Palette
val GlassBackground = Color(0x33101827)        // Dark Translucent Glass Surface
val GlassBackgroundLight = Color(0x2BFFFFFF)   // Light Translucent Glass Surface
val GlassBorder = Color(0x40FFFFFF)            // Glowing Glass Border
val GlassBorderHighlight = Color(0x8038BDF8)   // Vibrant Cyan Glass Highlight
val GlassAccentGreen = Color(0xFF10B981)       // Liquid Emerald Green
val GlassAccentCyan = Color(0xFF06B6D4)        // Liquid Cyan Accent
val GlassTextPrimary = Color(0xFFF8FAFC)       // Crisp Slate White Text
val GlassTextMuted = Color(0xFF94A3B8)         // Soft Muted Text

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    backgroundColor: Color = GlassBackground,
    borderColor: Color = GlassBorder,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 8.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .shadow(elevation, shape, clip = false)
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        backgroundColor,
                        backgroundColor.copy(alpha = backgroundColor.alpha * 0.6f)
                    )
                )
            )
            .border(
                border = BorderStroke(
                    borderWidth,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            borderColor,
                            borderColor.copy(alpha = 0.1f)
                        )
                    )
                ),
                shape = shape
            )
    ) {
        content()
    }
}
