package com.creative.aiquiz.feature.menu.dialog

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.creative.aiquiz.feature.leaderboard.screen.LeaderboardPopup
import com.creative.aiquiz.feature.menu.achievement.AchievementPopup
import com.creative.aiquiz.feature.menu.achievement.DailyChallengePopup
import com.creative.aiquiz.feature.menu.achievement.GameHistoryDialog
import com.creative.aiquiz.feature.menu.screen.CategoryPickerDialog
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

            is MenuDialogState.CategoryPicker -> {
                DialogHazeBox(hazeState, onBackdropClick = { viewModel.dismissCurrentDialog() }) {
                    CategoryPickerDialog(
                        categories = state.categories,
                        hazeState = hazeState,
                        onCategorySelected = { category -> viewModel.startGameWithCategory(category) },
                        onPracticeSelected = { category -> viewModel.startPracticeWithCategory(category) },
                        onDismiss = { viewModel.dismissCurrentDialog() }
                    )
                }
            }

            is MenuDialogState.GameHistory -> {
                DialogHazeBox(hazeState, onBackdropClick = { viewModel.dismissCurrentDialog() }) {
                    GameHistoryDialog(
                        entries = state.entries,
                        hazeState = hazeState,
                        onDismiss = { viewModel.dismissCurrentDialog() }
                    )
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

            is MenuDialogState.DailyChallenge -> {
                DialogHazeBox(hazeState, onBackdropClick = { viewModel.dismissCurrentDialog() }) {
                    DailyChallengePopup(
                        state = state,
                        hazeState = hazeState,
                        onPlay = { },
                        onDismiss = { viewModel.dismissCurrentDialog() },
                    )
                }
            }

            is MenuDialogState.Achievements -> {
                DialogHazeBox(hazeState, onBackdropClick = { viewModel.dismissCurrentDialog() }) {
                    AchievementPopup(
                        badges = state.badges,
                        hazeState = hazeState,
                        onDismiss = { viewModel.dismissCurrentDialog() },
                    )
                }
            }
        }
    }
}
