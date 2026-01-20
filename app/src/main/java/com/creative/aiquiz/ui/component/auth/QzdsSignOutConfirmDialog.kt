package com.creative.aiquiz.ui.component.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.ui.launcher.UniversalBackground
import com.creative.aiquiz.ui.launcher.popup.defaultHazeStyle
import com.creative.aiquiz.ui.theme.SpaceMedium
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.rememberHazeState

/**
 * Confirmation dialog for sign-out action with Haze glassmorphism effect.
 * Follows the established design pattern from ConfirmExitGameDialog.
 *
 * Created by dan on 13/12/25
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun QzdsSignOutConfirmDialog(
    uiState: QzdsSignOutConfirmUiState?,
    hazeState: HazeState,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = uiState != null,
        modifier = Modifier,
        enter = fadeIn(animationSpec = tween(easing = LinearEasing)),
        exit = fadeOut(animationSpec = tween(easing = LinearEasing))
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .hazeEffect(hazeState, style = defaultHazeStyle)
        ) {
            uiState?.let {
                QzdsSignOutConfirm(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(SpaceMedium)
                        .clickable { /* Prevent backdrop click propagation */ },
                    uiState = it,
                    onConfirm = onConfirm,
                    onCancel = onDismiss
                )
            }
        }
    }
}

@Preview
@Composable
private fun QzdsSignOutConfirmDialogPreview() {
    Box(Modifier.fillMaxSize()) {
        val haze = rememberHazeState()
        UniversalBackground(
            Modifier
                .fillMaxSize()
                .hazeSource(haze)
        )
        QzdsSignOutConfirmDialog(
            uiState = QzdsSignOutConfirmUiState(
                title = "Sign Out?",
                message = "Your game progress is saved. You can sign in again anytime.",
                confirmButtonText = "Sign Out",
                cancelButtonText = "Cancel"
            ),
            hazeState = haze,
            onConfirm = {},
            onDismiss = {}
        )
    }
}
