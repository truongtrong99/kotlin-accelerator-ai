package com.creative.kta.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

private const val VeryCompactScreenWidthDp = 320
private const val CompactScreenWidthDp = 360
private const val MediumCompactScreenWidthDp = 400
private const val VeryCompactFontScaleMultiplier = 0.92f
private const val CompactFontScaleMultiplier = 0.95f
private const val MediumCompactFontScaleMultiplier = 0.98f
private const val DefaultFontScale = 1f

// ---------- M3 Bridge ----------

fun QzdsColorTokens.toMaterial3ColorScheme(isDark: Boolean): ColorScheme =
    if (isDark) darkColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = onSecondary,
        tertiary = tertiary,
        onTertiary = onTertiary,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        outline = outline,
        outlineVariant = outlineVariant,
        scrim = scrim,
        error = error,
        onError = onError,
    ) else lightColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = onSecondary,
        tertiary = tertiary,
        onTertiary = onTertiary,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        outline = outline,
        outlineVariant = outlineVariant,
        scrim = scrim,
        error = error,
        onError = onError,
    )

// ---------- Theme Composable ----------

@Composable
fun QzdsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) darkQzdsColors else lightQzdsColors
    val gameColors = if (darkTheme) darkQzdsGameColors else lightQzdsGameColors
    val typography = defaultQzdsTypography()
    val configuration = LocalConfiguration.current
    val currentDensity = LocalDensity.current
    val textDensity = remember(
        configuration.screenWidthDp,
        currentDensity.density,
        configuration.fontScale,
    ) {
        Density(
            density = currentDensity.density,
            fontScale = compactScreenFontScale(
                screenWidthDp = configuration.screenWidthDp,
                systemFontScale = configuration.fontScale,
            ),
        )
    }

    CompositionLocalProvider(
        LocalDensity provides textDensity,
        LocalQzdsColors provides colors,
        LocalQzdsSpacing provides defaultQzdsSpacing,
        LocalQzdsShapes provides defaultQzdsShapes,
        LocalQzdsElevation provides defaultQzdsElevation,
        LocalQzdsTypography provides typography,
        LocalQzdsMotion provides defaultQzdsMotion,
        LocalQzdsOpacity provides defaultQzdsOpacity,
        LocalQzdsGameColors provides gameColors,
        LocalQzdsBorder provides defaultQzdsBorder,
        LocalQzdsIconSize provides defaultQzdsIconSize,
        LocalQzdsDialog provides defaultQzdsDialog,
        LocalQzdsBottomSheet provides defaultQzdsBottomSheet,
        LocalQzdsCard provides defaultQzdsCard,
        LocalQzdsSnackbar provides defaultQzdsSnackbar,
        LocalQzdsTooltip provides defaultQzdsTooltip,
    ) {
        MaterialTheme(
            colorScheme = colors.toMaterial3ColorScheme(darkTheme),
            typography = AppTypography,
            content = content,
        )
    }
}

internal fun compactScreenFontScale(
    screenWidthDp: Int,
    systemFontScale: Float,
): Float {
    if (systemFontScale < DefaultFontScale) return systemFontScale

    val compactMultiplier = when {
        screenWidthDp <= VeryCompactScreenWidthDp -> VeryCompactFontScaleMultiplier
        screenWidthDp <= CompactScreenWidthDp -> CompactFontScaleMultiplier
        screenWidthDp <= MediumCompactScreenWidthDp -> MediumCompactFontScaleMultiplier
        else -> DefaultFontScale
    }
    val compactFontScale = systemFontScale * compactMultiplier

    return if (systemFontScale > DefaultFontScale) {
        compactFontScale.coerceAtLeast(DefaultFontScale)
    } else {
        compactFontScale
    }
}

// ---------- Theme Accessor ----------

object QzdsTheme {
    val colors: QzdsColorTokens
        @Composable get() = LocalQzdsColors.current

    val spacing: QzdsSpacingTokens
        @Composable get() = LocalQzdsSpacing.current

    val shapes: QzdsShapeTokens
        @Composable get() = LocalQzdsShapes.current

    val elevation: QzdsElevationTokens
        @Composable get() = LocalQzdsElevation.current

    val typography: QzdsTypographyTokens
        @Composable get() = LocalQzdsTypography.current

    val motion: QzdsMotionTokens
        @Composable get() = LocalQzdsMotion.current

    val opacity: QzdsOpacityTokens
        @Composable get() = LocalQzdsOpacity.current

    val gameColors: QzdsGameColorTokens
        @Composable get() = LocalQzdsGameColors.current

    val border: QzdsBorderTokens
        @Composable get() = LocalQzdsBorder.current

    val iconSize: QzdsIconSizeTokens
        @Composable get() = LocalQzdsIconSize.current

    val dialog: QzdsDialogTokens
        @Composable get() = LocalQzdsDialog.current

    val bottomSheet: QzdsBottomSheetTokens
        @Composable get() = LocalQzdsBottomSheet.current

    val card: QzdsCardTokens
        @Composable get() = LocalQzdsCard.current

    val snackbar: QzdsSnackbarTokens
        @Composable get() = LocalQzdsSnackbar.current

    val tooltip: QzdsTooltipTokens
        @Composable get() = LocalQzdsTooltip.current
}
