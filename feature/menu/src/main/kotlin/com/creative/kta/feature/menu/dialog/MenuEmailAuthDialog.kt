package com.creative.kta.feature.menu.dialog

import androidx.compose.runtime.Composable
import com.creative.kta.feature.menu.screen.MenuDialogState
import com.creative.kta.feature.menu.viewmodel.IMenuViewModel
import com.creative.kta.ui.component.auth.QzdsEmailAuthDialog
import com.creative.kta.ui.component.auth.QzdsEmailAuthUiState

@Composable
internal fun MenuEmailAuthDialog(
    viewModel: IMenuViewModel,
    state: MenuDialogState.EmailAuth,
) {
    QzdsEmailAuthDialog(
        uiState = QzdsEmailAuthUiState(
            mode = state.mode,
            errorMessage = state.errorMessage, successMessage = state.successMessage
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
