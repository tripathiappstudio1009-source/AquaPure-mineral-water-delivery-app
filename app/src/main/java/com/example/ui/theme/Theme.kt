package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = AquaPrimary,
    onPrimary = PureWhite,
    primaryContainer = DeepNavy,
    onPrimaryContainer = AquaAccent,
    secondary = AquaAccent,
    onSecondary = DeepNavy,
    background = DeepNavyDark,
    onBackground = IceWhite,
    surface = DeepNavy,
    onSurface = IceWhite,
    surfaceVariant = Color(0xFF132F52),
    onSurfaceVariant = IceWhite,
    outline = WaterBlueBorder
)

private val LightColorScheme = lightColorScheme(
    primary = AquaPrimary,
    onPrimary = PureWhite,
    primaryContainer = WaterBlueLight,
    onPrimaryContainer = DeepNavy,
    secondary = DeepNavy,
    onSecondary = PureWhite,
    background = IceWhite,
    onBackground = TextPrimary,
    surface = PureWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCardSubtle,
    onSurfaceVariant = TextSecondary,
    outline = SlateBorder
)

@Composable
fun AquaPureTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    AquaPureTheme(darkTheme = darkTheme, content = content)
}
