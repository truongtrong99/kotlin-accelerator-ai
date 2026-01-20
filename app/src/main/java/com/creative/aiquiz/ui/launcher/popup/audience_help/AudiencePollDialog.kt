package com.creative.aiquiz.ui.launcher.popup.audience_help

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
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/**
 * Created by dan on 13/10/25
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun AudiencePollDialog(
    uiState: AudienceHelpUiState?,
    hazeState: HazeState,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = uiState != null,
        modifier = Modifier.fillMaxSize(),
        enter = fadeIn(animationSpec = tween(easing = LinearEasing)),
        exit = fadeOut(animationSpec = tween(easing = LinearEasing))
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .clickable {}
                .hazeEffect(hazeState, style = defaultHazeStyle)
        ) {
            uiState?.let {
                AudienceHelp(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(SpaceMedium),
                    uiState = it,
                    onUnderstandClick = onDismiss
                )
            }
        }
    }
}

@Preview
@Composable
fun AudiencePollDialogPreview() {
    Box(Modifier.fillMaxSize()) {
        val haze = rememberHazeState()
        UniversalBackground(Modifier
            .fillMaxSize()
            .hazeSource(haze)
        )
        AudiencePollDialog(
            uiState = AudienceHelpUiState(
                listAudienceHelps = listOf(
                    AudienceHelpItemUiState("A", "45%", 0.45f),
                    AudienceHelpItemUiState("B", "25%", 0.25f),
                    AudienceHelpItemUiState("C", "15%", 0.15f),
                    AudienceHelpItemUiState("D", "15%", 0.15f)
                )
            ),
            hazeState = haze,
            onDismiss = {}
        )
    }
}
