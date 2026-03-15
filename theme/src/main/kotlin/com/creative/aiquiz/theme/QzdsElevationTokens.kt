package com.creative.aiquiz.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp

@Immutable
data class QzdsElevationTokens(
    val none: Dp,
    val low: Dp,
    val medium: Dp,
    val high: Dp,
    val highest: Dp,
)

val defaultQzdsElevation = QzdsElevationTokens(
    none = QzdsPrimitiveElevation.None,
    low = QzdsPrimitiveElevation.Low,
    medium = QzdsPrimitiveElevation.Medium,
    high = QzdsPrimitiveElevation.High,
    highest = QzdsPrimitiveElevation.Highest,
)

val LocalQzdsElevation = staticCompositionLocalOf { defaultQzdsElevation }
