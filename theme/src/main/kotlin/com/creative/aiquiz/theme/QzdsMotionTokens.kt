package com.creative.aiquiz.theme

import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

@Immutable
data class QzdsMotionTokens(
    val durationShort: Int,
    val durationMedium: Int,
    val durationLong: Int,
    val durationEmphasis: Int,
    val easeStandard: Easing,
    val easeDecelerate: Easing,
    val easeAccelerate: Easing,
)

val defaultQzdsMotion = QzdsMotionTokens(
    durationShort = QzdsPrimitiveMotion.Short,
    durationMedium = QzdsPrimitiveMotion.Medium,
    durationLong = QzdsPrimitiveMotion.Long,
    durationEmphasis = QzdsPrimitiveMotion.Emphasis,
    easeStandard = QzdsPrimitiveMotion.EaseStandard,
    easeDecelerate = QzdsPrimitiveMotion.EaseDecelerate,
    easeAccelerate = QzdsPrimitiveMotion.EaseAccelerate,
)

val LocalQzdsMotion = staticCompositionLocalOf { defaultQzdsMotion }
