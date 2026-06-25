package com.creative.kta.feature.game.popup.audience_help

import androidx.compose.animation.AnimatedVisibility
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
import com.creative.kta.ui.launcher.UniversalBackground
import com.creative.kta.ui.launcher.popup.DialogTransitions
import com.creative.kta.ui.launcher.popup.defaultHazeStyle
import com.creative.kta.ui.launcher.popup.qzdsHazeEffectOrDim
import com.creative.kta.ui.launcher.popup.qzdsHazeSource
import com.creative.kta.theme.QzdsPrimitiveSpacing
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import kotlinx.collections.immutable.persistentListOf
import dev.chrisbanes.haze.rememberHazeState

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
        enter = DialogTransitions.enter,
        exit = DialogTransitions.exit
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .clickable {}
                .qzdsHazeEffectOrDim(hazeState, style = defaultHazeStyle)
        ) {
            uiState?.let {
                AudienceHelp(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(QzdsPrimitiveSpacing.Md),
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
            .qzdsHazeSource(haze)
        )
        AudiencePollDialog(
            uiState = AudienceHelpUiState(
                listAudienceHelps = persistentListOf(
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
