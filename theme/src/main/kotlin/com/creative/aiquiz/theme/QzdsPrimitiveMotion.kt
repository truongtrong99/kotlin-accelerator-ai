package com.creative.aiquiz.theme

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing

object QzdsPrimitiveMotion {
    // Durations (ms)
    val Instant = 0
    val Short = 100
    val Medium = 200
    val Long = 300
    val Emphasis = 400
    val Slow = 500
    val VerySlow = 1200

    // Easings
    val EaseStandard = FastOutSlowInEasing
    val EaseDecelerate = LinearOutSlowInEasing
    val EaseAccelerate = FastOutLinearInEasing
    val EaseLinear = LinearEasing
}
