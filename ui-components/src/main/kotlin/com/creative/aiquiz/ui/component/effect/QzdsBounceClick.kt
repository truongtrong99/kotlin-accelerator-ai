package com.creative.aiquiz.ui.component.effect

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.creative.aiquiz.ui.component.effect.motion.QzdsMotionPresets

fun Modifier.qzdsBounceClick(
    enabled: Boolean = true,
    onClick: () -> Unit,
): Modifier = composed {
    if (!enabled) return@composed this.then(Modifier)

    val scale = remember { Animatable(1f) }
    val haptic = LocalHapticFeedback.current

    this
        .semantics {
            role = Role.Button
            onClick(label = null, action = { onClick(); true })
        }
        .graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        }
        .pointerInput(enabled) {
            detectTapGestures(
                onPress = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    scale.animateTo(0.95f, QzdsMotionPresets.ButtonPress)
                    val released = tryAwaitRelease()
                    if (released) {
                        onClick()
                    }
                    scale.animateTo(1f, QzdsMotionPresets.Bouncy)
                },
            )
        }
}
