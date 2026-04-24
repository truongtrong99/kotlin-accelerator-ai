package com.creative.aiquiz.feature.menu.dialog

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.creative.aiquiz.feature.leaderboard.screen.LeaderboardPopup
import com.creative.aiquiz.feature.menu.screen.MenuDialogState
import com.creative.aiquiz.feature.menu.screen.MenuDialogTransitions
import com.creative.aiquiz.feature.menu.viewmodel.IMenuViewModel
import com.creative.aiquiz.feature.settings.screen.SettingsPopup
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
internal fun MenuDialogLayer(
    viewModel: IMenuViewModel,
    dialogState: MenuDialogState,
    hazeState: HazeState,
) {
    AnimatedContent(
        targetState = dialogState,
        modifier = Modifier.fillMaxSize(),
        transitionSpec = { MenuDialogTransitions.resolveTransition(initialState, targetState) },
        contentKey = { it::class },
        label = "menu_dialog"
    ) { state ->
        when (state) {
            is MenuDialogState.None -> Box(Modifier)

            is MenuDialogState.Auth -> {
                DialogHazeBox(hazeState, onBackdropClick = viewModel::dismissCurrentDialog) {
                    MenuAuthDialog(viewModel)
                }
            }

            is MenuDialogState.EmailAuth -> {
                DialogHazeBox(hazeState, onBackdropClick = viewModel::dismissCurrentDialog) {
                    MenuEmailAuthDialog(viewModel, state)
                }
            }

            is MenuDialogState.SignOutConfirm -> {
                DialogHazeBox(hazeState, onBackdropClick = viewModel::dismissCurrentDialog) {
                    MenuSignOutDialog(viewModel, state)
                }
            }

            is MenuDialogState.UpdatePassword -> {
                DialogHazeBox(hazeState, onBackdropClick = viewModel::dismissCurrentDialog) {
                    MenuUpdatePasswordDialog(viewModel, state)
                }
            }

            is MenuDialogState.Settings -> {
                DialogHazeBox(hazeState, onBackdropClick = viewModel::dismissCurrentDialog) {
                    SettingsPopup(
                        hazeState = hazeState,
                        onDismiss = viewModel::dismissCurrentDialog,
                    )
                }
            }

            is MenuDialogState.Leaderboard -> {
                DialogHazeBox(hazeState, onBackdropClick = viewModel::dismissCurrentDialog) {
                    LeaderboardPopup(
                        onDismiss = viewModel::dismissCurrentDialog,
                    )
                }
            }

        }
    }
}
