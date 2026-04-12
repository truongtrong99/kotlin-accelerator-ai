package com.creative.aiquiz.feature.onboard

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import com.creative.aiquiz.theme.QzdsPrimitiveMotion

object OnboardingOverlayTransitions {
    val enter: EnterTransition =
        fadeIn(animationSpec = tween(QzdsPrimitiveMotion.SLOW, easing = QzdsPrimitiveMotion.EaseStandard))
    val exit: ExitTransition =
        fadeOut(animationSpec = tween(QzdsPrimitiveMotion.SLOW, easing = QzdsPrimitiveMotion.EaseStandard))
}
