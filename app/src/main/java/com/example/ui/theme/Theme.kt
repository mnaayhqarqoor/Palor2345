package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GlassColorScheme = darkColorScheme(
    primary = LiquidCyan,
    secondary = LiquidPink,
    tertiary = LiquidViolet,
    background = DeepMidnight,
    surface = GlassNavy,
    onPrimary = DeepMidnight,
    onSecondary = Color.White,
    onBackground = GlassTextPrincipal,
    onSurface = GlassTextPrincipal,
    error = GlassAccentRed,
    surfaceVariant = GlassCardFilledBg,
    onSurfaceVariant = GlassTextSub
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = GlassColorScheme,
        typography = Typography,
        content = content
    )
}
