package com.creative.aiquiz.ui.component.effect

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import com.creative.aiquiz.theme.QzdsPrimitiveMotion

@Immutable
data class QzdsPulseConfig(
    val scaleRange: Float = 0.05f,
    val alphaRange: Float = 0.3f,
)

fun Modifier.qzdsPulse(
    enabled: Boolean,
    config: QzdsPulseConfig = QzdsPulseConfig(),
): Modifier = composed {
    if (!enabled) return@composed this

    val transition = rememberInfiniteTransition(label = "qzdsPulse")

    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1f + config.scaleRange,
        animationSpec = infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(
                durationMillis = QzdsPrimitiveMotion.LONG,
                easing = QzdsPrimitiveMotion.EaseStandard,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseScale",
    )

    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1f - config.alphaRange,
        animationSpec = infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(
                durationMillis = QzdsPrimitiveMotion.LONG,
                easing = QzdsPrimitiveMotion.EaseStandard,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseAlpha",
    )

    graphicsLayer {
        scaleX = scale
        scaleY = scale
        this.alpha = alpha
    }
}
