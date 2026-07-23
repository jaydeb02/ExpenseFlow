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
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp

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

// Midnight Royal
private val MidnightLight = lightColorScheme(
    primary = MidnightPrimaryLight,
    onPrimary = MidnightOnPrimaryLight,
    primaryContainer = MidnightPrimaryContainerLight,
    onPrimaryContainer = MidnightOnPrimaryContainerLight,
    background = MidnightBackgroundLight,
    surface = MidnightSurfaceLight,
    onBackground = MidnightOnBackgroundLight,
    onSurface = MidnightOnSurfaceLight
)
private val MidnightDark = darkColorScheme(
    primary = MidnightPrimaryDark,
    onPrimary = MidnightOnPrimaryDark,
    primaryContainer = MidnightPrimaryContainerDark,
    onPrimaryContainer = MidnightOnPrimaryContainerDark,
    background = MidnightBackgroundDark,
    surface = MidnightSurfaceDark,
    onBackground = MidnightOnBackgroundDark,
    onSurface = MidnightOnSurfaceDark
)

// Ocean Breeze
private val OceanLight = lightColorScheme(
    primary = OceanPrimaryLight,
    onPrimary = OceanOnPrimaryLight,
    primaryContainer = OceanPrimaryContainerLight,
    onPrimaryContainer = OceanOnPrimaryContainerLight,
    background = OceanBackgroundLight,
    surface = OceanSurfaceLight,
    onBackground = OceanOnBackgroundLight,
    onSurface = OceanOnSurfaceLight
)
private val OceanDark = darkColorScheme(
    primary = OceanPrimaryDark,
    onPrimary = OceanOnPrimaryDark,
    primaryContainer = OceanPrimaryContainerDark,
    onPrimaryContainer = OceanOnPrimaryContainerDark,
    background = OceanBackgroundDark,
    surface = OceanSurfaceDark,
    onBackground = OceanOnBackgroundDark,
    onSurface = OceanOnSurfaceDark
)

// Rose Blossom
private val RoseLight = lightColorScheme(
    primary = RosePrimaryLight,
    onPrimary = RoseOnPrimaryLight,
    primaryContainer = RosePrimaryContainerLight,
    onPrimaryContainer = RoseOnPrimaryContainerLight,
    background = RoseBackgroundLight,
    surface = RoseSurfaceLight,
    onBackground = RoseOnBackgroundLight,
    onSurface = RoseOnSurfaceLight
)
private val RoseDark = darkColorScheme(
    primary = RosePrimaryDark,
    onPrimary = RoseOnPrimaryDark,
    primaryContainer = RosePrimaryContainerDark,
    onPrimaryContainer = RoseOnPrimaryContainerDark,
    background = RoseBackgroundDark,
    surface = RoseSurfaceDark,
    onBackground = RoseOnBackgroundDark,
    onSurface = RoseOnSurfaceDark
)

// Yellow (Amber Gold) Color Scheme
private val YellowLight = lightColorScheme(
    primary = YellowPrimaryLight,
    onPrimary = YellowOnPrimaryLight,
    primaryContainer = YellowPrimaryContainerLight,
    onPrimaryContainer = YellowOnPrimaryContainerLight,
    background = YellowBackgroundLight,
    surface = YellowSurfaceLight,
    onBackground = YellowOnBackgroundLight,
    onSurface = YellowOnSurfaceLight
)
private val YellowDark = darkColorScheme(
    primary = YellowPrimaryDark,
    onPrimary = YellowOnPrimaryDark,
    primaryContainer = YellowPrimaryContainerDark,
    onPrimaryContainer = YellowOnPrimaryContainerDark,
    background = YellowBackgroundDark,
    surface = YellowSurfaceDark,
    onBackground = YellowOnBackgroundDark,
    onSurface = YellowOnSurfaceDark
)

@Composable
fun ExpenseFlowTheme(
    themeMode: String = "SYSTEM",
    themeAccent: String = "EMERALD",
    amoledBlack: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        "LIGHT" -> false
        "DARK" -> true
        else -> isSystemInDarkTheme()
    }

    val context = LocalContext.current
    val baseScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> when (themeAccent) {
            "COSMIC_SLATE" -> if (isDark) SlateDark else SlateLight
            "LAVENDER" -> if (isDark) LavenderDark else LavenderLight
            "SUNSET_CORAL" -> if (isDark) CoralDark else CoralLight
            "MIDNIGHT_ROYAL" -> if (isDark) MidnightDark else MidnightLight
            "OCEAN_BREEZE" -> if (isDark) OceanDark else OceanLight
            "ROSE_BLOSSOM" -> if (isDark) RoseDark else RoseLight
            "YELLOW" -> if (isDark) YellowDark else YellowLight
            else -> if (isDark) EmeraldDark else EmeraldLight // Default is Classic Emerald
        }
    }

    val colorScheme = if (isDark && amoledBlack) {
        baseScheme.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceContainer = Color.Black,
            surfaceContainerHigh = Color(0xFF121212),
            surfaceContainerLow = Color(0xFF080808),
            surfaceContainerLowest = Color.Black,
            surfaceVariant = Color(0xFF161616)
        )
    } else {
        baseScheme
    }

    ProvideResponsiveDimensions {
        val scaleFactor = MaterialTheme.responsiveDimens.scaleFactor
        val scaleStyle = { style: TextStyle ->
            if (style.fontSize.isSp) {
                style.copy(
                    fontSize = (style.fontSize.value * scaleFactor).sp,
                    lineHeight = if (style.lineHeight.isSp) (style.lineHeight.value * scaleFactor).sp else style.lineHeight
                )
            } else {
                style
            }
        }
        val scaledTypography = Typography(
            displayLarge = scaleStyle(Typography.displayLarge),
            displayMedium = scaleStyle(Typography.displayMedium),
            displaySmall = scaleStyle(Typography.displaySmall),
            headlineLarge = scaleStyle(Typography.headlineLarge),
            headlineMedium = scaleStyle(Typography.headlineMedium),
            headlineSmall = scaleStyle(Typography.headlineSmall),
            titleLarge = scaleStyle(Typography.titleLarge),
            titleMedium = scaleStyle(Typography.titleMedium),
            titleSmall = scaleStyle(Typography.titleSmall),
            bodyLarge = scaleStyle(Typography.bodyLarge),
            bodyMedium = scaleStyle(Typography.bodyMedium),
            bodySmall = scaleStyle(Typography.bodySmall),
            labelLarge = scaleStyle(Typography.labelLarge),
            labelMedium = scaleStyle(Typography.labelMedium),
            labelSmall = scaleStyle(Typography.labelSmall)
        )

        MaterialTheme(
            colorScheme = colorScheme,
            typography = scaledTypography,
            content = content
        )
    }
}
