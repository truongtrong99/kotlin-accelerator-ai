package com.creative.aiquiz.ui.component.effect

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.ui.component.effect.motion.QzdsMotionPresets

@Immutable
data class QzdsShakeConfig(
    val intensity: Dp = QzdsPrimitiveSpacing.Sm2,
    val spec: AnimationSpec<Float> = QzdsMotionPresets.WrongAnswerShake,
)

fun Modifier.qzdsShake(
    trigger: Int,
    config: QzdsShakeConfig = QzdsShakeConfig(),
): Modifier = composed {
    val offsetX = remember { Animatable(0f) }

    LaunchedEffect(trigger) {
        if (trigger > 0) {
            offsetX.animateTo(
                targetValue = 0f,
                animationSpec = config.spec,
                initialVelocity = config.intensity.value,
            )
        }
    }

    graphicsLayer { translationX = offsetX.value * config.intensity.value }
}
