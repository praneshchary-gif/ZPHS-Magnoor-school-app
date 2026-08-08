package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = LightBluePrimaryDark,
    onPrimary = Color(0xFF003258),
    primaryContainer = LightBlueContainerDark,
    onPrimaryContainer = LightBlueOnContainerDark,
    secondary = LightBlueSecondaryDark,
    onSecondary = Color(0xFF253140),
    secondaryContainer = LightBlueSecondaryContainerDark,
    onSecondaryContainer = LightBlueOnSecondaryContainerDark,
    background = LightBlueBackgroundDark,
    onBackground = LightBlueOnBackgroundDark,
    surface = LightBlueSurfaceDark,
    onSurface = LightBlueOnSurfaceDark,
    surfaceVariant = LightBlueSurfaceVariantDark,
    onSurfaceVariant = LightBlueOnSurfaceVariantDark,
    outline = LightBlueOutlineVariant,
    outlineVariant = LightBlueOutline
)

private val LightColorScheme = lightColorScheme(
    primary = LightBluePrimary,
    onPrimary = LightBlueOnPrimary,
    primaryContainer = LightBlueContainer,
    onPrimaryContainer = LightBlueOnContainer,
    secondary = LightBlueSecondary,
    onSecondary = LightBlueOnSecondary,
    secondaryContainer = LightBlueSecondaryContainer,
    onSecondaryContainer = LightBlueOnSecondaryContainer,
    tertiary = LightBlueTertiary,
    onTertiary = LightBlueOnTertiary,
    tertiaryContainer = LightBlueTertiaryContainer,
    onTertiaryContainer = LightBlueOnTertiaryContainer,
    background = LightBlueBackground,
    onBackground = LightBlueOnBackground,
    surface = LightBlueSurface,
    onSurface = LightBlueOnSurface,
    surfaceVariant = LightBlueSurfaceVariant,
    onSurfaceVariant = LightBlueOnSurfaceVariant,
    outline = LightBlueOutline,
    outlineVariant = LightBlueOutlineVariant
)

@Composable
fun EduTrackerTheme(
    darkTheme: Boolean = false, // Always force Light Blue Theme
    dynamicColor: Boolean = false, // Set false to maintain signature brand colors
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
