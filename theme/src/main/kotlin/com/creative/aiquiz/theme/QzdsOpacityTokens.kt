package com.creative.aiquiz.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

@Immutable
data class QzdsOpacityTokens(
    val disabled: Float,
    val scrim: Float,
    val hover: Float,
    val pressed: Float,
    val dragged: Float,
)

val defaultQzdsOpacity = QzdsOpacityTokens(
    disabled = QzdsPrimitiveOpacity.Disabled,
    scrim = QzdsPrimitiveOpacity.Scrim,
    hover = QzdsPrimitiveOpacity.Hint,
    pressed = 0.12f,
    dragged = 0.16f,
)

val LocalQzdsOpacity = staticCompositionLocalOf { defaultQzdsOpacity }
