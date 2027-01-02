package com.example.studivasapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = AcademicPrimaryDark,
    onPrimary = AcademicOnPrimaryDark,
    primaryContainer = AcademicPrimaryContainerDark,
    onPrimaryContainer = AcademicOnPrimaryContainerDark,
    secondary = AcademicSecondaryDark,
    onSecondary = AcademicOnSecondaryDark,
    secondaryContainer = AcademicSecondaryContainerDark,
    onSecondaryContainer = AcademicOnSecondaryContainerDark,
    background = AcademicBackgroundDark,
    onBackground = AcademicOnBackgroundDark,
    surface = AcademicSurfaceDark,
    onSurface = AcademicOnSurfaceDark,
    surfaceVariant = AcademicSurfaceVariantDark,
    onSurfaceVariant = AcademicOnSurfaceVariantDark
)

private val LightColorScheme = lightColorScheme(
    primary = AcademicPrimary,
    onPrimary = AcademicOnPrimary,
    primaryContainer = AcademicPrimaryContainer,
    onPrimaryContainer = AcademicOnPrimaryContainer,
    secondary = AcademicSecondary,
    onSecondary = AcademicOnSecondary,
    secondaryContainer = AcademicSecondaryContainer,
    onSecondaryContainer = AcademicOnSecondaryContainer,
    tertiary = AcademicTertiary,
    onTertiary = AcademicOnTertiary,
    tertiaryContainer = AcademicTertiaryContainer,
    onTertiaryContainer = AcademicOnTertiaryContainer,
    background = AcademicBackground,
    onBackground = AcademicOnBackground,
    surface = AcademicSurface,
    onSurface = AcademicOnSurface,
    surfaceVariant = AcademicSurfaceVariant,
    onSurfaceVariant = AcademicOnSurfaceVariant,
    outline = AcademicOutline,
    outlineVariant = AcademicOutlineVariant
)

@Composable
fun STUDIVASAppTheme(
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
