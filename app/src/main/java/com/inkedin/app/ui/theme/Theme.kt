package com.inkedin.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

// Todas as cores são definidas aqui para nenhum componente cair no roxo padrão do Material 3
private val InkedInColorScheme = darkColorScheme(
    primary = InkGold,
    onPrimary = InkOnGold,
    primaryContainer = InkGoldContainer,
    onPrimaryContainer = InkOnGoldContainer,
    secondary = InkGoldLight,
    onSecondary = InkOnGold,
    secondaryContainer = InkGoldContainer,
    onSecondaryContainer = InkOnGoldContainer,
    tertiary = InkGoldLight,
    onTertiary = InkOnGold,
    tertiaryContainer = InkGoldContainer,
    onTertiaryContainer = InkOnGoldContainer,
    background = InkBackground,
    onBackground = InkTextPrimary,
    surface = InkSurface,
    onSurface = InkTextPrimary,
    surfaceVariant = InkSurfaceVariant,
    onSurfaceVariant = InkTextSecondary,
    surfaceTint = InkGold,
    surfaceBright = InkSurfaceHighest,
    surfaceDim = InkBackground,
    surfaceContainerLowest = InkBackground,
    surfaceContainerLow = InkSurface,
    surfaceContainer = InkSurface,
    surfaceContainerHigh = InkSurfaceHigh, // fundo dos diálogos
    surfaceContainerHighest = InkSurfaceHighest,
    outline = InkBorder,
    outlineVariant = InkBorderSoft,
    error = InkError,
    onError = InkOnGold,
)

@Composable
fun InkedInTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = InkedInColorScheme,
        typography = Typography,
        content = content
    )
}
