package com.creative.aiquiz.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import com.creative.aiquiz.theme.QzdsPrimitiveMotion

/**
 * Centralized navigation transition definitions using Qzds motion tokens.
 */
object NavTransitions {

    // Forward navigation: slide in from right + fade in
    val enterTransition: EnterTransition =
        fadeIn(animationSpec = tween(QzdsPrimitiveMotion.LONG, easing = QzdsPrimitiveMotion.EaseStandard))

    // Forward navigation: current screen slides out to left + fade out
    val exitTransition: ExitTransition =
        fadeOut(animationSpec = tween(QzdsPrimitiveMotion.LONG, easing = QzdsPrimitiveMotion.EaseStandard))

    // Back navigation: previous screen slides in from left + fade in
    val popEnterTransition: EnterTransition =
        fadeIn(animationSpec = tween(QzdsPrimitiveMotion.LONG, easing = QzdsPrimitiveMotion.EaseStandard))

    // Back navigation: current screen slides out to right + fade out
    val popExitTransition: ExitTransition =
        fadeOut(animationSpec = tween(QzdsPrimitiveMotion.LONG, easing = QzdsPrimitiveMotion.EaseStandard))

    // Fade-only transitions for splash and onboarding
    val fadeEnter: EnterTransition =
        fadeIn(animationSpec = tween(QzdsPrimitiveMotion.LONG, easing = QzdsPrimitiveMotion.EaseStandard))

    val fadeExit: ExitTransition =
        fadeOut(animationSpec = tween(QzdsPrimitiveMotion.LONG, easing = QzdsPrimitiveMotion.EaseStandard))
}
