package com.creative.aiquiz.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp

@Immutable
data class QzdsTooltipTokens(
    // Container
    val containerShape: Shape,
    val containerColor: Color,
    val contentColor: Color,
    val contentPadding: Dp,
    val elevation: Dp,
    val maxWidth: Dp,
    // Arrow
    val arrowWidth: Dp,
    val arrowHeight: Dp,
    // Motion
    val enterDurationMs: Int,
    val exitDurationMs: Int,
    val showDurationMs: Long,
)

val defaultQzdsTooltip = QzdsTooltipTokens(
    containerShape = QzdsPrimitiveShape.Sm,
    containerColor = QzdsPrimitiveColors.Black800,
    contentColor = QzdsPrimitiveColors.White,
    contentPadding = QzdsPrimitiveSpacing.Sm2,
    elevation = QzdsPrimitiveElevation.Low,
    maxWidth = QzdsPrimitiveSpacing.Massive,
    arrowWidth = QzdsPrimitiveSpacing.Sm,
    arrowHeight = QzdsPrimitiveSpacing.Xs2,
    enterDurationMs = QzdsPrimitiveMotion.SHORT,
    exitDurationMs = QzdsPrimitiveMotion.SHORT,
    showDurationMs = 3000L,
)

val LocalQzdsTooltip = staticCompositionLocalOf { defaultQzdsTooltip }
