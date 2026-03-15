package com.creative.aiquiz.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp

@Immutable
data class QzdsIconSizeTokens(
    val xs: Dp,
    val sm: Dp,
    val md: Dp,
    val lg: Dp,
    val xl: Dp,
    val xxl: Dp,
)

val defaultQzdsIconSize = QzdsIconSizeTokens(
    xs = QzdsPrimitiveIconSize.Xs,
    sm = QzdsPrimitiveIconSize.Sm,
    md = QzdsPrimitiveIconSize.Md,
    lg = QzdsPrimitiveIconSize.Lg,
    xl = QzdsPrimitiveIconSize.Xl,
    xxl = QzdsPrimitiveIconSize.Xxl,
)

val LocalQzdsIconSize = staticCompositionLocalOf { defaultQzdsIconSize }
