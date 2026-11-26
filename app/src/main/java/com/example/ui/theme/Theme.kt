package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = VelluneViolet,
    onPrimary = Color.White,
    primaryContainer = VelluneVioletContainer,
    onPrimaryContainer = VelluneVioletBright,
    secondary = VelluneCyan,
    onSecondary = VelluneObsidian,
    secondaryContainer = VelluneCyanContainer,
    onSecondaryContainer = VelluneCyan,
    tertiary = VelluneRose,
    background = VelluneObsidian,
    onBackground = VelluneTextPrimary,
    surface = VelluneSurface,
    onSurface = VelluneTextPrimary,
    surfaceVariant = VelluneSurfaceElevated,
    onSurfaceVariant = VelluneTextSecondary,
    outline = VelluneOutline
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8DDFF),
    onPrimaryContainer = Color(0xFF22005D),
    secondary = LightSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCF5F9),
    onSecondaryContainer = Color(0xFF00363B),
    tertiary = VelluneRose,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = Color(0xFFD2D7EC)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
