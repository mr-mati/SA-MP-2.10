package xyz.mr_mati.MegaCity.launcher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Mega City Dark & Neon Green Palette
val MegaDarkBg = Color(0xFF0B1216)
val MegaDarkBgGradientTop = Color(0xFF111C23)
val MegaDarkSurface = Color(0xFF142127)
val MegaDarkSurfaceVariant = Color(0xFF1A2B33)
val MegaDarkBorder = Color(0xFF233742)
val MegaDarkBorderHighlight = Color(0x4000E676)

val MegaGreenPrimary = Color(0xFF00E676)      // Vibrant Neon Green
val MegaGreenSecondary = Color(0xFF10B981)    // Emerald Green
val MegaGreenDark = Color(0xFF00A852)         // Deep Green
val MegaGreenGlow = Color(0x3300E676)         // Glow Tint
val MegaGreenLightBg = Color(0xFF0D281E)      // Dark Mint Pill Container

val MegaTextWhite = Color(0xFFFFFFFF)
val MegaTextMuted = Color(0xFF94A3B8)
val MegaTextMutedDark = Color(0xFF64748B)

val AccentWarning = Color(0xFFF59E0B)
val AccentDanger = Color(0xFFEF4444)

private val MegaCityDarkColorScheme = darkColorScheme(
    primary = MegaGreenPrimary,
    secondary = MegaGreenSecondary,
    tertiary = MegaGreenDark,
    background = MegaDarkBg,
    surface = MegaDarkSurface,
    surfaceVariant = MegaDarkSurfaceVariant,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onBackground = MegaTextWhite,
    onSurface = MegaTextWhite,
    onSurfaceVariant = MegaTextMuted
)

@Composable
fun LauncherTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MegaCityDarkColorScheme,
        typography = Typography(),
        content = content
    )
}
