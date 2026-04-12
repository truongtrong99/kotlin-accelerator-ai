package com.creative.aiquiz.feature.menu.dialog

import androidx.compose.runtime.Composable
import com.creative.aiquiz.feature.menu.screen.MenuDialogState
import com.creative.aiquiz.feature.menu.viewmodel.IMenuViewModel
import com.creative.aiquiz.ui.component.auth.QzdsUpdatePasswordDialog
import com.creative.aiquiz.ui.component.auth.QzdsUpdatePasswordUiState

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
