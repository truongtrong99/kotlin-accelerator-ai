package com.creative.kta.feature.menu.dialog

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.creative.kta.feature.leaderboard.screen.LeaderboardPopup
import com.creative.kta.feature.menu.screen.MenuDialogState
import com.creative.kta.feature.menu.screen.MenuDialogTransitions
import com.creative.kta.feature.menu.viewmodel.IMenuViewModel
import com.creative.kta.feature.settings.screen.SettingsPopup
import com.creative.kta.theme.QzdsPrimitiveSpacing
import com.creative.kta.ui.component.auth.QzdsAuth
import com.creative.kta.ui.component.auth.QzdsEmailAuthDialog
import com.creative.kta.ui.component.auth.QzdsEmailAuthUiState
import com.creative.kta.ui.component.auth.QzdsSignOutConfirm
import com.creative.kta.ui.component.auth.QzdsSignOutConfirmUiState
import com.creative.kta.ui.component.auth.QzdsUpdatePasswordDialog
import com.creative.kta.ui.component.auth.QzdsUpdatePasswordUiState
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
                    QzdsAuth(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight()
                            .padding(QzdsPrimitiveSpacing.Md)
                            .clickable { /* consume clicks on content */ },
                        onSignIn = viewModel::signIn,
                        onEmailSignIn = viewModel::showEmailAuthDialog,
                        onDismiss = viewModel::dismissCurrentDialog,
                    )
                }
            }

            is MenuDialogState.EmailAuth -> {
                DialogHazeBox(hazeState, onBackdropClick = viewModel::dismissCurrentDialog) {
                    QzdsEmailAuthDialog(
                        uiState = QzdsEmailAuthUiState(
                            mode = state.mode,
                            errorMessage = state.errorMessage,
                            successMessage = state.successMessage
                        ),
                        onSignIn = viewModel::signInWithEmail,
                        onSignUp = viewModel::signUpWithEmail,
                        onForgotPassword = viewModel::resetPassword,
                        onVerifyOtp = viewModel::verifyRecoveryOtp,
                        onResetPassword = viewModel::resetPasswordAfterOtp,
                        onModeChange = viewModel::changeEmailAuthMode,
                        onDismiss = viewModel::dismissCurrentDialog
                    )
                }
            }

            is MenuDialogState.SignOutConfirm -> {
                DialogHazeBox(hazeState, onBackdropClick = viewModel::dismissCurrentDialog) {
                    QzdsSignOutConfirm(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight()
                            .padding(QzdsPrimitiveSpacing.Md)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) { /* consume clicks on content */ },
                        uiState = QzdsSignOutConfirmUiState(
                            isEmailAuthenticated = state.isAuthEmailProvider
                        ),
                        onConfirm = viewModel::signOut,
                        onUpdatePassword = viewModel::showUpdatePasswordDialog,
                        onCancel = viewModel::dismissCurrentDialog
                    )
                }
            }

            is MenuDialogState.UpdatePassword -> {
                DialogHazeBox(hazeState, onBackdropClick = viewModel::dismissCurrentDialog) {
                    QzdsUpdatePasswordDialog(
                        uiState = QzdsUpdatePasswordUiState(
                            errorMessage = state.errorMessage,
                            successMessage = state.successMessage
                        ),
                        onUpdatePassword = viewModel::updatePassword,
                        onDismiss = viewModel::dismissCurrentDialog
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

        }
    }
}
