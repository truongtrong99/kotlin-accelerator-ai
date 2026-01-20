package com.creative.aiquiz.ui.launcher.popup

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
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
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi

/**
 * Generic dialog scaffold that handles:
 * - AnimatedVisibility with fade animations
 * - Preserving last non-null content during exit animation
 * - Haze backdrop with optional click handling
 * - Center-aligned content
 *
 * @param content The nullable content data. Dialog shows when non-null.
 * @param hazeState The haze state for backdrop blur effect.
 * @param onBackdropClick Optional callback when backdrop is clicked. Pass empty lambda to block clicks.
 * @param enter Enter animation, defaults to fade in.
 * @param exit Exit animation, defaults to fade out.
 * @param dialogContent The composable content to display, receives non-null content.
 */
@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun <T : Any> DialogScaffold(
    content: T?,
    hazeState: HazeState,
    onBackdropClick: () -> Unit = {},
    enter: EnterTransition = fadeIn(animationSpec = tween(easing = LinearEasing)),
    exit: ExitTransition = fadeOut(animationSpec = tween(easing = LinearEasing)),
    dialogContent: @Composable BoxScope.(T) -> Unit
) {
    // Preserve last non-null content for exit animation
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
                    .clickable { onBackdropClick() }
                    .hazeEffect(hazeState, style = defaultHazeStyle)
            ) {
                Box(Modifier.align(Alignment.Center)) {
                    dialogContent(safeContent)
                }
            }
        }
    }
}
