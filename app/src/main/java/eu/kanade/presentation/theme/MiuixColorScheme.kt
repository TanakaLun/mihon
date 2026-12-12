package eu.kanade.presentation.theme

import androidx.compose.ui.graphics.Color
import tachiyomi.presentation.core.theme.AppColorScheme
import top.yukonga.miuix.kmp.theme.Colors

internal fun Colors.toAppColorScheme(): AppColorScheme = AppColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryVariant,
    onPrimaryContainer = onPrimaryVariant,
    inversePrimary = primary,
    secondary = secondary,
    onSecondary = onSecondary,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = onSecondaryContainer,
    tertiary = secondary,
    onTertiary = onSecondary,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = onSecondaryContainer,
    background = background,
    onBackground = onBackground,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = surfaceVariant,
    onSurfaceVariant = onSurfaceVariantSummary,
    surfaceTint = primary,
    inverseSurface = surfaceContainerHigh,
    inverseOnSurface = onSurface,
    error = error,
    onError = onError,
    errorContainer = errorContainer,
    onErrorContainer = onErrorContainer,
    outline = outline,
    outlineVariant = dividerLine,
    scrim = Color.Black,
    surfaceContainerLowest = surfaceContainer,
    surfaceContainerLow = surfaceContainer,
    surfaceContainer = surfaceContainer,
    surfaceContainerHigh = surfaceContainerHigh,
    surfaceContainerHighest = surfaceContainerHighest,
    surfaceDim = surface,
    surfaceBright = surfaceContainerHigh,
)
