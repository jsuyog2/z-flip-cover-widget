package com.jsuyog.zflipcoverwidget.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDark = Color(0xFF0D0F18)
val SurfaceDark = Color(0xFF151824)
val SurfaceCard = Color(0xFF1B1F30)
val SurfaceElevated = Color(0xFF23283D)
val BorderSubtle = Color(0xFF2A3046)
val AccentViolet = Color(0xFF7C3AED)
val AccentVioletLight = Color(0xFFA78BFA)
val AccentVioletGlow = Color(0xFF8B5CF6)
val AccentCyan = Color(0xFF22D3EE)
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFF9CA3AF)
val SuccessGreen = Color(0xFF22C55E)
val WarningAmber = Color(0xFFF59E0B)
val DangerRed = Color(0xFFEF4444)

private val AppDarkColorScheme = darkColorScheme(
    primary = AccentViolet,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF2E1065),
    onPrimaryContainer = AccentVioletLight,
    secondary = AccentVioletLight,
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
