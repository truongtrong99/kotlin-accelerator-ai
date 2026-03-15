package com.creative.aiquiz.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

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

    CompositionLocalProvider(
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
