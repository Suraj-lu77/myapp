package com.timemate.ai.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = TimeMatePrimary,
    onPrimary = TimeMateOnPrimary,
    primaryContainer = TimeMatePrimaryContainer,
    onPrimaryContainer = TimeMateOnPrimaryContainer,
    secondary = TimeMateSecondary,
    onSecondary = TimeMateOnSecondary,
    secondaryContainer = TimeMateSecondaryContainer,
    onSecondaryContainer = TimeMateOnSecondaryContainer,
    tertiary = TimeMateTertiary,
    onTertiary = TimeMateOnTertiary,
    tertiaryContainer = TimeMateTertiaryContainer,
    onTertiaryContainer = TimeMateOnTertiaryContainer,
    background = TimeMateBackground,
    onBackground = TimeMateOnBackground,
    surface = TimeMateSurface,
    onSurface = TimeMateOnSurface,
    surfaceVariant = TimeMateSurfaceVariant,
    onSurfaceVariant = TimeMateOnSurfaceVariant,
    outline = TimeMateOutline,
)

private val DarkColorScheme = darkColorScheme(
    primary = TimeMateDarkPrimary,
    onPrimary = TimeMateDarkOnPrimary,
    primaryContainer = TimeMateDarkPrimaryContainer,
    onPrimaryContainer = TimeMateDarkOnPrimaryContainer,
    secondary = TimeMateDarkSecondary,
    onSecondary = TimeMateDarkOnSecondary,
    secondaryContainer = TimeMateDarkSecondaryContainer,
    onSecondaryContainer = TimeMateDarkOnSecondaryContainer,
    tertiary = TimeMateDarkTertiary,
    onTertiary = TimeMateDarkOnTertiary,
    tertiaryContainer = TimeMateDarkTertiaryContainer,
    onTertiaryContainer = TimeMateDarkOnTertiaryContainer,
    background = TimeMateDarkBackground,
    onBackground = TimeMateDarkOnBackground,
    surface = TimeMateDarkSurface,
    onSurface = TimeMateDarkOnSurface,
    surfaceVariant = TimeMateDarkSurfaceVariant,
    onSurfaceVariant = TimeMateDarkOnSurfaceVariant,
    outline = TimeMateDarkOutline,
)

@Composable
fun TimeMateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = TimeMateTypography,
        content = content,
    )
}
