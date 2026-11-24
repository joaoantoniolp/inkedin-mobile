package com.inkedin.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val InkedInColorScheme = darkColorScheme(
    primary = InkGold,
    onPrimary = InkBackground,
    secondary = InkGoldLight,
    background = InkBackground,
    onBackground = InkTextPrimary,
    surface = InkSurface,
    onSurface = InkTextPrimary,
    surfaceVariant = InkSurfaceVariant,
    onSurfaceVariant = InkTextSecondary,
    outline = InkBorder,
    error = InkError,
)

@Composable
fun InkedInTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = InkedInColorScheme,
        typography = Typography,
        content = content
    )
}