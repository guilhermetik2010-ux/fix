package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = AccentBlue,
    onPrimary = Color.White,
    primaryContainer = AccentBlueDark,
    onPrimaryContainer = Color.White,
    secondary = DarkTextSecondary,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onBackground = DarkTextPrimary,
    onSurface = DarkTextPrimary,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = DarkBorder
)

private val LightColorScheme = lightColorScheme(
    primary = AccentBlue,
    onPrimary = Color.White,
    primaryContainer = AccentBlueLight,
    onPrimaryContainer = AccentBlueDark,
    secondary = LightTextSecondary,
    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = LightSurfaceVariant,
    onBackground = LightTextPrimary,
    onSurface = LightTextPrimary,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = LightBorder
)

@Composable
fun FixTechTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val targetColors = if (darkTheme) DarkColorScheme else LightColorScheme

    // Smooth 300ms transition between themes
    val animatedBg = animateColorAsState(targetColors.background, animationSpec = tween(300), label = "bg")
    val animatedSurface = animateColorAsState(targetColors.surface, animationSpec = tween(300), label = "surface")
    val animatedOnBg = animateColorAsState(targetColors.onBackground, animationSpec = tween(300), label = "onBg")
    val animatedOnSurface = animateColorAsState(targetColors.onSurface, animationSpec = tween(300), label = "onSurface")
    val animatedOutline = animateColorAsState(targetColors.outline, animationSpec = tween(300), label = "outline")

    val animatedColorScheme = targetColors.copy(
        background = animatedBg.value,
        surface = animatedSurface.value,
        onBackground = animatedOnBg.value,
        onSurface = animatedOnSurface.value,
        outline = animatedOutline.value
    )

    MaterialTheme(
        colorScheme = animatedColorScheme,
        typography = Typography,
        content = content
    )
}
