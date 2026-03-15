package com.creative.aiquiz.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Shape

@Immutable
data class QzdsShapeTokens(
    val small: Shape,
    val medium: Shape,
    val large: Shape,
    val extraLarge: Shape,
    val full: Shape,
)

val defaultQzdsShapes = QzdsShapeTokens(
    small = QzdsPrimitiveShape.Sm,
    medium = QzdsPrimitiveShape.Md,
    large = QzdsPrimitiveShape.Lg,
    extraLarge = QzdsPrimitiveShape.Xl,
    full = QzdsPrimitiveShape.Full,
)

val LocalQzdsShapes = staticCompositionLocalOf { defaultQzdsShapes }
