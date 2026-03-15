package com.creative.aiquiz.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp

@Immutable
data class QzdsBorderTokens(
    val none: Dp,
    val hairline: Dp,
    val thin: Dp,
    val medium: Dp,
    val thick: Dp,
)

val defaultQzdsBorder = QzdsBorderTokens(
    none = QzdsPrimitiveBorder.None,
    hairline = QzdsPrimitiveBorder.Hairline,
    thin = QzdsPrimitiveBorder.Thin,
    medium = QzdsPrimitiveBorder.Medium,
    thick = QzdsPrimitiveBorder.Thick,
)

val LocalQzdsBorder = staticCompositionLocalOf { defaultQzdsBorder }
