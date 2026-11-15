package xyz.mr_mati.samp.launcher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Persian SA-MP Modern High-Contrast Theme Palette
val MegaDarkBg = Color(0xFFF8FAFC)            // Soft Off-White Background
val MegaDarkBgGradientTop = Color(0xFFF1F5F9)
val MegaDarkSurface = Color(0xFFFFFFFF)       // Crisp White Card Surface
val MegaDarkSurfaceVariant = Color(0xFFF1F5F9)
val MegaDarkBorder = Color(0xFFCBD5E1)         // Soft Slate Gray Border
val MegaDarkBorderHighlight = Color(0xFF16A34A) // Vibrant Emerald Green Border

val MegaGreenPrimary = Color(0xFF16A34A)      // Vibrant Emerald Green (Primary Action)
val MegaGreenSecondary = Color(0xFF22C55E)    // Mint Green Accent
val MegaGreenDark = Color(0xFF15803D)         // Deep Forest Green (High-Contrast Text on Light BG)
val MegaGreenGlow = Color(0x3322C55E)         // Glow Tint
val MegaGreenLightBg = Color(0xFFDCFCE7)      // Soft Pastel Mint Pill Container
val MegaGreenLightText = Color(0xFF14532D)    // Deep Forest Text (inside Light Mint Containers)
val MegaTextOnGreen = Color(0xFF0F172A)       // Dark Charcoal Text on Green Buttons (100% Contrast)

val MegaTextWhite = Color(0xFF0F172A)         // Deep Charcoal Primary Text
val MegaTextMuted = Color(0xFF475569)         // Muted Dark Slate Text (High Contrast)
val MegaTextMutedDark = Color(0xFF64748B)

val AccentWarning = Color(0xFFD97706)
val AccentDanger = Color(0xFFDC2626)

private val PersianSampLightColorScheme = lightColorScheme(
    primary = MegaGreenPrimary,
    secondary = MegaGreenSecondary,
    tertiary = MegaGreenDark,
    background = MegaDarkBg,
    surface = MegaDarkSurface,
    surfaceVariant = MegaDarkSurfaceVariant,
    onPrimary = MegaTextOnGreen,
    onSecondary = Color.Black,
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
        colorScheme = PersianSampLightColorScheme,
        typography = Typography(),
        content = content
    )
}
