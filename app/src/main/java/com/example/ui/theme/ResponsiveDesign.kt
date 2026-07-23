package com.example.ui.theme

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class ResponsiveDimensions(
    val screenWidthDp: Int,
    val screenHeightDp: Int
) {
    // We scale sizes and paddings relative to standard devices (e.g. 360dp standard width).
    // To ensure the UI does not scale excessively small or large, we clamp the factor.
    val scaleFactor: Float = (screenWidthDp / 360f).coerceIn(0.85f, 1.25f)

    // Scaled Paddings (dynamically adjusting based on screen width/height/size)
    val paddingTiny: Dp = (4 * scaleFactor).dp
    val paddingSmall: Dp = (8 * scaleFactor).dp
    val paddingMedium: Dp = (16 * scaleFactor).dp
    val paddingLarge: Dp = (24 * scaleFactor).dp
    val paddingExtraLarge: Dp = (32 * scaleFactor).dp

    // Scaled Icons
    val iconSmall: Dp = (18 * scaleFactor).dp
    val iconMedium: Dp = (24 * scaleFactor).dp
    val iconLarge: Dp = (32 * scaleFactor).dp

    // Scaled Text Sizes
    val textCaption: TextUnit = (11 * scaleFactor).sp
    val textBodySmall: TextUnit = (12 * scaleFactor).sp
    val textBodyMedium: TextUnit = (14 * scaleFactor).sp
    val textBodyLarge: TextUnit = (16 * scaleFactor).sp
    val textTitleSmall: TextUnit = (14 * scaleFactor).sp
    val textTitleMedium: TextUnit = (18 * scaleFactor).sp
    val textTitleLarge: TextUnit = (22 * scaleFactor).sp
    val textHeadlineMedium: TextUnit = (28 * scaleFactor).sp
    val textHeadlineLarge: TextUnit = (32 * scaleFactor).sp

    // Standard heights and radii
    val buttonHeight: Dp = (48 * scaleFactor).coerceIn(40f, 60f).dp
    val cardCornerRadius: Dp = (16 * scaleFactor).dp
}

val LocalResponsiveDimensions = compositionLocalOf<ResponsiveDimensions> {
    // Default fallback dimensions for typical standard screen
    ResponsiveDimensions(360, 640)
}

@Composable
fun ProvideResponsiveDimensions(content: @Composable () -> Unit) {
    val configuration = LocalConfiguration.current
    val dimensions = remember(configuration.screenWidthDp, configuration.screenHeightDp) {
        ResponsiveDimensions(configuration.screenWidthDp, configuration.screenHeightDp)
    }
    CompositionLocalProvider(LocalResponsiveDimensions provides dimensions) {
        content()
    }
}

val MaterialTheme.responsiveDimens: ResponsiveDimensions
    @Composable
    @ReadOnlyComposable
    get() = LocalResponsiveDimensions.current

/**
 * Standard spacing levels for responsive layout density consistency.
 */
enum class ResponsiveSpacingLevel {
    Tiny, Small, Medium, Large, ExtraLarge
}

/**
 * Responsive Padding Modifier that scales according to device screen dimensions.
 */
@Composable
fun Modifier.responsivePadding(
    all: Dp? = null,
    horizontal: Dp? = null,
    vertical: Dp? = null,
    start: Dp? = null,
    top: Dp? = null,
    end: Dp? = null,
    bottom: Dp? = null
): Modifier {
    val scale = MaterialTheme.responsiveDimens.scaleFactor
    return this.then(
        Modifier.padding(
            start = (start ?: horizontal ?: all ?: 0.dp) * scale,
            top = (top ?: vertical ?: all ?: 0.dp) * scale,
            end = (end ?: horizontal ?: all ?: 0.dp) * scale,
            bottom = (bottom ?: vertical ?: all ?: 0.dp) * scale
        )
    )
}

/**
 * Responsive Padding Modifier using defined [ResponsiveSpacingLevel] levels.
 */
@Composable
fun Modifier.responsivePadding(level: ResponsiveSpacingLevel): Modifier {
    val dimens = MaterialTheme.responsiveDimens
    val paddingVal = when (level) {
        ResponsiveSpacingLevel.Tiny -> dimens.paddingTiny
        ResponsiveSpacingLevel.Small -> dimens.paddingSmall
        ResponsiveSpacingLevel.Medium -> dimens.paddingMedium
        ResponsiveSpacingLevel.Large -> dimens.paddingLarge
        ResponsiveSpacingLevel.ExtraLarge -> dimens.paddingExtraLarge
    }
    return this.then(Modifier.padding(paddingVal))
}

/**
 * Responsive size modifier that automatically scales dimensions based on device size.
 */
@Composable
fun Modifier.responsiveSize(size: Dp): Modifier {
    val scale = MaterialTheme.responsiveDimens.scaleFactor
    return this.then(Modifier.size(size * scale))
}

@Composable
fun Modifier.responsiveHeight(height: Dp): Modifier {
    val scale = MaterialTheme.responsiveDimens.scaleFactor
    return this.then(Modifier.height(height * scale))
}

@Composable
fun Modifier.responsiveWidth(width: Dp): Modifier {
    val scale = MaterialTheme.responsiveDimens.scaleFactor
    return this.then(Modifier.width(width * scale))
}

/**
 * A standardized responsive spacer component that scales height and width.
 */
@Composable
fun ResponsiveSpacer(height: Dp = 0.dp, width: Dp = 0.dp) {
    val scale = MaterialTheme.responsiveDimens.scaleFactor
    Spacer(
        modifier = Modifier
            .then(if (height > 0.dp) Modifier.height(height * scale) else Modifier)
            .then(if (width > 0.dp) Modifier.width(width * scale) else Modifier)
    )
}

/**
 * Responsive Spacer using standard [ResponsiveSpacingLevel] levels.
 */
@Composable
fun ResponsiveSpacer(level: ResponsiveSpacingLevel, isVertical: Boolean = true) {
    val dimens = MaterialTheme.responsiveDimens
    val spacingVal = when (level) {
        ResponsiveSpacingLevel.Tiny -> dimens.paddingTiny
        ResponsiveSpacingLevel.Small -> dimens.paddingSmall
        ResponsiveSpacingLevel.Medium -> dimens.paddingMedium
        ResponsiveSpacingLevel.Large -> dimens.paddingLarge
        ResponsiveSpacingLevel.ExtraLarge -> dimens.paddingExtraLarge
    }
    Spacer(
        modifier = if (isVertical) {
            Modifier.height(spacingVal)
        } else {
            Modifier.width(spacingVal)
        }
    )
}

