package com.creative.aiquiz.ui.component.effect

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import com.creative.aiquiz.theme.QzdsPrimitiveMotion

fun Modifier.qzdsBreathing(
    enabled: Boolean = true,
    scaleRange: Float = 0.02f,
    cycleDurationMs: Int = 3000,
): Modifier = composed {
    if (!enabled) return@composed this

    val transition = rememberInfiniteTransition(label = "qzdsBreathing")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1f + scaleRange,
        animationSpec = infiniteRepeatable(
            animation = tween(cycleDurationMs, easing = QzdsPrimitiveMotion.EaseStandard),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breathingScale",
    )

    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
