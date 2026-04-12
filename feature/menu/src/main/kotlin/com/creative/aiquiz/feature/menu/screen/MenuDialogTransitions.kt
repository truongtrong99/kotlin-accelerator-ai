package com.creative.aiquiz.feature.menu.screen

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import com.creative.aiquiz.theme.QzdsPrimitiveMotion

object MenuDialogTransitions {

    private val noClipSize = SizeTransform(clip = false)

    private val crossFade = ContentTransform(
        targetContentEnter = fadeIn(tween(QzdsPrimitiveMotion.LONG, easing = QzdsPrimitiveMotion.EaseStandard)),
        initialContentExit = fadeOut(tween(QzdsPrimitiveMotion.LONG, easing = QzdsPrimitiveMotion.EaseStandard)),
        sizeTransform = noClipSize
    )

    private val dismissTransform = ContentTransform(
        targetContentEnter = fadeIn(tween(0)),
        initialContentExit = fadeOut(tween(QzdsPrimitiveMotion.LONG, easing = QzdsPrimitiveMotion.EaseStandard)),
        sizeTransform = noClipSize
    )

    private val showTransform = ContentTransform(
        targetContentEnter = fadeIn(tween(QzdsPrimitiveMotion.LONG, easing = QzdsPrimitiveMotion.EaseDecelerate)),
        initialContentExit = fadeOut(tween(0)),
        sizeTransform = noClipSize
    )

    fun resolveTransition(
        initial: MenuDialogState,
        target: MenuDialogState
    ): ContentTransform = when {
        initial is MenuDialogState.None -> showTransform
        target is MenuDialogState.None -> dismissTransform
        else -> crossFade
    }
}
