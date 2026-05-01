package com.creative.kta.feature.menu.dialog

import androidx.compose.runtime.Composable
import com.creative.kta.feature.menu.screen.MenuDialogState
import com.creative.kta.feature.menu.viewmodel.IMenuViewModel
import com.creative.kta.ui.component.auth.QzdsUpdatePasswordDialog
import com.creative.kta.ui.component.auth.QzdsUpdatePasswordUiState

@Composable
internal fun MenuUpdatePasswordDialog(
    viewModel: IMenuViewModel,
    state: MenuDialogState.UpdatePassword,
) {
    QzdsUpdatePasswordDialog(
        uiState = QzdsUpdatePasswordUiState(
            errorMessage = state.errorMessage, successMessage = state.successMessage
        ),
        onUpdatePassword = viewModel::updatePassword,
        onDismiss = viewModel::dismissCurrentDialog
    )
}
