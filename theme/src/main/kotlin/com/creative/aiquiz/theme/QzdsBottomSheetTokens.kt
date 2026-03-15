package com.creative.aiquiz.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class QzdsBottomSheetTokens(
    val containerShape: Shape,
    val containerColor: Color,
    val dragHandleWidth: Dp,
    val dragHandleHeight: Dp,
    val dragHandleColor: Color,
    val contentPadding: Dp,
    val scrimColor: Color,
)

val defaultQzdsBottomSheet = QzdsBottomSheetTokens(
    containerShape = RoundedCornerShape(
        topStart = QzdsPrimitiveSpacing.Md,
        topEnd = QzdsPrimitiveSpacing.Md,
        bottomStart = 0.dp,
        bottomEnd = 0.dp,
    ),
    containerColor = QzdsPrimitiveColors.Black900,
    dragHandleWidth = 32.dp,
    dragHandleHeight = 4.dp,
    dragHandleColor = QzdsPrimitiveColors.Grey600.copy(alpha = 0.4f),
    contentPadding = QzdsPrimitiveSpacing.Md,
    scrimColor = QzdsPrimitiveColors.Black.copy(alpha = 0.32f),
)

val LocalQzdsBottomSheet = staticCompositionLocalOf { defaultQzdsBottomSheet }
