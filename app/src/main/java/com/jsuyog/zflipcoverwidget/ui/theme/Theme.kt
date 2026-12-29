package com.jsuyog.zflipcoverwidget.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.jsuyog.zflipcoverwidget.data.AppThemeMode

data class AppColorPalette(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val card: Color,
    val elevated: Color,
    val border: Color,
    val accent: Color,
    val accentLight: Color,
    val accentGlow: Color,
    val cyan: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val success: Color,
    val warning: Color = Color(0xFFF59E0B),
    val danger: Color = Color(0xFFEF4444)
)

// Exact Swiss / Dieter Rams light palette matching uploaded reference screenshot
private val LightPalette = AppColorPalette(
    isDark = false,
    bg = Color(0xFFEEEDE9),
    surface = Color(0xFFF4F3EF),
    card = Color(0xFFFFFFFF),
    elevated = Color(0xFFE2E1DB),
    border = Color(0xFFD6D5CE),
    accent = Color(0xFFF26419),
    accentLight = Color(0xFFD9520B),
    accentGlow = Color(0xFFF26419),
    cyan = Color(0xFF141414),
    textPrimary = Color(0xFF141414),
    textSecondary = Color(0xFF7B7B77),
    success = Color(0xFF141414)
)

// Sleek matte charcoal dark palette option
private val DarkPalette = AppColorPalette(
    isDark = true,
    bg = Color(0xFF0E1014),
    surface = Color(0xFF15181F),
    card = Color(0xFF1D2027),
    elevated = Color(0xFF282C35),
    border = Color(0xFF323642),
    accent = Color(0xFFF36835),
    accentLight = Color(0xFFFF8C5A),
    accentGlow = Color(0xFFFF6B35),
    cyan = Color(0xFF14B8A6),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFF9AA0AA),
    success = Color(0xFF14B8A6)
)

object ThemeState {
    var current by mutableStateOf(LightPalette)
}

val BgDark: Color get() = ThemeState.current.bg
val SurfaceDark: Color get() = ThemeState.current.surface
val SurfaceCard: Color get() = ThemeState.current.card
val SurfaceElevated: Color get() = ThemeState.current.elevated
val BorderSubtle: Color get() = ThemeState.current.border
val AccentViolet: Color get() = ThemeState.current.accent
val AccentVioletLight: Color get() = ThemeState.current.accentLight
val AccentVioletGlow: Color get() = ThemeState.current.accentGlow
val AccentCyan: Color get() = ThemeState.current.cyan
val TextPrimary: Color get() = ThemeState.current.textPrimary
val TextSecondary: Color get() = ThemeState.current.textSecondary
val SuccessGreen: Color get() = ThemeState.current.success
val WarningAmber: Color get() = ThemeState.current.warning
val DangerRed: Color get() = ThemeState.current.danger

@Composable
fun ZFlipCoverWidgetTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val palette = if (useDark) DarkPalette else LightPalette
    ThemeState.current = palette

    val colorScheme = if (useDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = Color.White,
            primaryContainer = Color(0xFF3B1E12),
            onPrimaryContainer = palette.accentLight,
            secondary = palette.cyan,
            onSecondary = palette.bg,
            background = palette.bg,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.card,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border,
            error = palette.danger
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFDE7DA),
            onPrimaryContainer = palette.accentLight,
            secondary = palette.cyan,
            onSecondary = Color.White,
            background = palette.bg,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.card,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border,
            error = palette.danger
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
