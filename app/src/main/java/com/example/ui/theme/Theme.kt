package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Emerald
private val EmeraldLight = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = EmeraldOnPrimaryLight,
    primaryContainer = EmeraldPrimaryContainerLight,
    onPrimaryContainer = EmeraldOnPrimaryContainerLight,
    background = EmeraldBackgroundLight,
    surface = EmeraldSurfaceLight,
    onBackground = EmeraldOnBackgroundLight,
    onSurface = EmeraldOnSurfaceLight
)
private val EmeraldDark = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = EmeraldOnPrimaryDark,
    primaryContainer = EmeraldPrimaryContainerDark,
    onPrimaryContainer = EmeraldOnPrimaryContainerDark,
    background = EmeraldBackgroundDark,
    surface = EmeraldSurfaceDark,
    onBackground = EmeraldOnBackgroundDark,
    onSurface = EmeraldOnSurfaceDark
)

// Cosmic Slate
private val SlateLight = lightColorScheme(
    primary = SlatePrimaryLight,
    onPrimary = SlateOnPrimaryLight,
    primaryContainer = SlatePrimaryContainerLight,
    onPrimaryContainer = SlateOnPrimaryContainerLight,
    background = SlateBackgroundLight,
    surface = SlateSurfaceLight,
    onBackground = SlateOnBackgroundLight,
    onSurface = SlateOnSurfaceLight
)
private val SlateDark = darkColorScheme(
    primary = SlatePrimaryDark,
    onPrimary = SlateOnPrimaryDark,
    primaryContainer = SlatePrimaryContainerDark,
    onPrimaryContainer = SlateOnPrimaryContainerDark,
    background = SlateBackgroundDark,
    surface = SlateSurfaceDark,
    onBackground = SlateOnBackgroundDark,
    onSurface = SlateOnSurfaceDark
)

// Calming Lavender
private val LavenderLight = lightColorScheme(
    primary = LavenderPrimaryLight,
    onPrimary = LavenderOnPrimaryLight,
    primaryContainer = LavenderPrimaryContainerLight,
    onPrimaryContainer = LavenderOnPrimaryContainerLight,
    background = LavenderBackgroundLight,
    surface = LavenderSurfaceLight,
    onBackground = LavenderOnBackgroundLight,
    onSurface = LavenderOnSurfaceLight
)
private val LavenderDark = darkColorScheme(
    primary = LavenderPrimaryDark,
    onPrimary = LavenderOnPrimaryDark,
    primaryContainer = LavenderPrimaryContainerDark,
    onPrimaryContainer = LavenderOnPrimaryContainerDark,
    background = LavenderBackgroundDark,
    surface = LavenderBackgroundDark, // Uses LavenderBackgroundDark as fallback
    onBackground = LavenderOnBackgroundDark,
    onSurface = LavenderOnSurfaceDark
)

// Sunset Coral
private val CoralLight = lightColorScheme(
    primary = CoralPrimaryLight,
    onPrimary = CoralOnPrimaryLight,
    primaryContainer = CoralPrimaryContainerLight,
    onPrimaryContainer = CoralOnPrimaryContainerLight,
    background = CoralBackgroundLight,
    surface = CoralSurfaceLight,
    onBackground = CoralOnBackgroundLight,
    onSurface = CoralOnSurfaceLight
)
private val CoralDark = darkColorScheme(
    primary = CoralPrimaryDark,
    onPrimary = CoralOnPrimaryDark,
    primaryContainer = CoralPrimaryContainerDark,
    onPrimaryContainer = CoralOnPrimaryContainerDark,
    background = CoralBackgroundDark,
    surface = CoralSurfaceDark,
    onBackground = CoralOnBackgroundDark,
    onSurface = CoralOnSurfaceDark
)

@Composable
fun ExpenseFlowTheme(
    themeMode: String = "SYSTEM",
    themeAccent: String = "EMERALD",
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        "LIGHT" -> false
        "DARK" -> true
        else -> isSystemInDarkTheme()
    }

    val colorScheme = when (themeAccent) {
        "COSMIC_SLATE" -> if (isDark) SlateDark else SlateLight
        "LAVENDER" -> if (isDark) LavenderDark else LavenderLight
        "SUNSET_CORAL" -> if (isDark) CoralDark else CoralLight
        else -> if (isDark) EmeraldDark else EmeraldLight // Default is Classic Emerald
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
