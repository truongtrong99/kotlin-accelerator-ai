package com.creative.aiquiz.ui.launcher.popup

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun <T : Any> DialogScaffold(
    content: T?,
    hazeState: HazeState,
    onBackdropClick: () -> Unit = {},
    enter: EnterTransition = DialogTransitions.enter,
    exit: ExitTransition = DialogTransitions.exit,
    dialogContent: @Composable BoxScope.(T) -> Unit
) {
    var lastContent by remember { mutableStateOf(content) }
    LaunchedEffect(content) {
        if (content != null) {
            lastContent = content
        }
    }

    AnimatedVisibility(
        visible = content != null,
        enter = enter,
        exit = exit
    ) {
        lastContent?.let { safeContent ->
            Box(
                Modifier
                    .fillMaxSize()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { onBackdropClick() }
                    .hazeEffect(hazeState, style = defaultHazeStyle)
            ) {
                Box(Modifier.align(Alignment.Center)) {
                    dialogContent(safeContent)
                }
            }
        }
    }
}

object DialogTransitions {
    val enter: EnterTransition =
        fadeIn(animationSpec = tween(QzdsPrimitiveMotion.LONG, easing = QzdsPrimitiveMotion.EaseStandard))

    val exit: ExitTransition =
        fadeOut(animationSpec = tween(QzdsPrimitiveMotion.LONG, easing = QzdsPrimitiveMotion.EaseStandard))
}
