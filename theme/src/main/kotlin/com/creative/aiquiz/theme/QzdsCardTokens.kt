package com.creative.aiquiz.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp

@Immutable
data class QzdsCardTokens(
    val containerShape: Shape,
    val containerColor: Color,
    val contentPadding: Dp,
    val elevation: Dp,
    val borderWidth: Dp,
    val borderColor: Color,
    val itemShape: Shape,
    val itemColor: Color,
    val itemBorderColor: Color,
)

val defaultQzdsCard = QzdsCardTokens(
    containerShape = QzdsPrimitiveShape.Lg,
    containerColor = QzdsPrimitiveColors.White,
    contentPadding = QzdsPrimitiveSpacing.Md,
    elevation = QzdsPrimitiveElevation.None,
    borderWidth = QzdsPrimitiveSpacing.Xxxs,
    borderColor = QzdsPrimitiveColors.White.copy(alpha = 0.2f),
    itemShape = QzdsPrimitiveShape.Md,
    itemColor = QzdsPrimitiveColors.Grey100.copy(alpha = 0.5f),
    itemBorderColor = QzdsPrimitiveColors.Purple100.copy(alpha = 0.3f),
)

val LocalQzdsCard = staticCompositionLocalOf { defaultQzdsCard }
