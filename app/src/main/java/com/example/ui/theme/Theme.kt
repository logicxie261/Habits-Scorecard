package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class OneUiExtendedColors(
    val isDark: Boolean,
    val surfaceCard: Color,
    val surfaceMuted: Color,
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val positiveText: Color,
    val negativeText: Color,
    val neutralText: Color,
    val completedText: Color
)

private val LightExtendedColors = OneUiExtendedColors(
    isDark = false,
    surfaceCard = OneUiLightCard,
    surfaceMuted = OneUiLightSurface,
    divider = OneUiLightDivider,
    textPrimary = OneUiLightTextPrimary,
    textSecondary = OneUiLightTextSecondary,
    textMuted = OneUiLightTextMuted,
    positiveText = PositiveEmeraldTextLight,
    negativeText = NegativeRoseTextLight,
    neutralText = NeutralSlateTextLight,
    completedText = CompletedAmberTextLight
)

private val DarkExtendedColors = OneUiExtendedColors(
    isDark = true,
    surfaceCard = OneUiDarkCard,
    surfaceMuted = OneUiDarkSurface,
    divider = OneUiDarkDivider,
    textPrimary = OneUiDarkTextPrimary,
    textSecondary = OneUiDarkTextSecondary,
    textMuted = OneUiDarkTextMuted,
    positiveText = PositiveEmeraldTextDark,
    negativeText = NegativeRoseTextDark,
    neutralText = NeutralSlateTextDark,
    completedText = CompletedAmberTextDark
)

val LocalOneUiColors = staticCompositionLocalOf { LightExtendedColors }

private val OneUiLightColorScheme = lightColorScheme(
    primary = OneUiBlue,
    onPrimary = Color.White,
    primaryContainer = OneUiBlue.copy(alpha = 0.12f),
    onPrimaryContainer = OneUiBlue,
    secondary = NeutralSlate,
    onSecondary = Color.White,
    background = OneUiLightBg,
    onBackground = OneUiLightTextPrimary,
    surface = OneUiLightCard,
    onSurface = OneUiLightTextPrimary,
    surfaceVariant = OneUiLightSurface,
    onSurfaceVariant = OneUiLightTextSecondary,
    outline = Color(0xFFE2E8F0),
    error = NegativeRose,
    onError = Color.White
)

private val OneUiDarkColorScheme = darkColorScheme(
    primary = OneUiBlue,
    onPrimary = Color.White,
    primaryContainer = OneUiBlue.copy(alpha = 0.18f),
    onPrimaryContainer = OneUiBlue,
    secondary = NeutralSlateTextDark,
    onSecondary = Color.Black,
    background = OneUiDarkBg,
    onBackground = OneUiDarkTextPrimary,
    surface = OneUiDarkCard,
    onSurface = OneUiDarkTextPrimary,
    surfaceVariant = OneUiDarkSurface,
    onSurfaceVariant = OneUiDarkTextSecondary,
    outline = Color(0xFF27272A),
    error = NegativeRose,
    onError = Color.White
)

val OneUiShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HabitScorecardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) OneUiDarkColorScheme else OneUiLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalOneUiColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = OneUiTypography,
            shapes = OneUiShapes,
            content = content
        )
    }
}
