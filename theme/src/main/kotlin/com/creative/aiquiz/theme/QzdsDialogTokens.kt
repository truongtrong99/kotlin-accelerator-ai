package com.creative.aiquiz.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class QzdsDialogTokens(
    val containerShape: Shape,
    val headerShape: Shape,
    val containerColor: Color,
    val headerInnerShadowRadius: Dp,
    val contentPadding: Dp,
    val outerPadding: Dp,
    val headerHeight: Dp,
    val scrimColor: Color,
)

val defaultQzdsDialog = QzdsDialogTokens(
    containerShape = QzdsPrimitiveShape.Lg,
    headerShape = RoundedCornerShape(
        topStart = QzdsPrimitiveSpacing.Md,
        topEnd = QzdsPrimitiveSpacing.Md,
        bottomStart = 0.dp,
        bottomEnd = 0.dp,
    ),
    containerColor = QzdsPrimitiveColors.White,
    headerInnerShadowRadius = QzdsPrimitiveSpacing.Md,
    contentPadding = QzdsPrimitiveSpacing.Md,
    outerPadding = QzdsPrimitiveSpacing.Sm,
    headerHeight = QzdsPrimitiveSpacing.Xxl,
    scrimColor = QzdsPrimitiveColors.Black.copy(alpha = 0.32f),
)

val LocalQzdsDialog = staticCompositionLocalOf { defaultQzdsDialog }
