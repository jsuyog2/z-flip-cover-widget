package com.jsuyog.zflipcoverwidget.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDark = Color(0xFF0E1014)
val SurfaceDark = Color(0xFF15181F)
val SurfaceCard = Color(0xFF1D2027)
val SurfaceElevated = Color(0xFF282C35)
val BorderSubtle = Color(0xFF323642)
val AccentViolet = Color(0xFFF36835)
val AccentVioletLight = Color(0xFFFF8C5A)
val AccentVioletGlow = Color(0xFFFF6B35)
val AccentCyan = Color(0xFF14B8A6)
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFF9AA0AA)
val SuccessGreen = Color(0xFF14B8A6)
val WarningAmber = Color(0xFFF59E0B)
val DangerRed = Color(0xFFEF4444)

private val AppDarkColorScheme = darkColorScheme(
    primary = AccentViolet,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3B1E12),
    onPrimaryContainer = AccentVioletLight,
    secondary = AccentCyan,
    onSecondary = BgDark,
    background = BgDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    error = DangerRed
)

@Composable
fun ZFlipCoverWidgetTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppDarkColorScheme,
        content = content
    )
}
