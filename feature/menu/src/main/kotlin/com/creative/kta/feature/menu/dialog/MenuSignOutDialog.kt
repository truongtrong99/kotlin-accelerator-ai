package com.creative.kta.feature.menu.dialog

import androidx.compose.runtime.Composable
import com.creative.kta.feature.menu.screen.MenuDialogState
import com.creative.kta.feature.menu.viewmodel.IMenuViewModel
import com.creative.kta.ui.component.auth.QzdsSignOutConfirmDialog
import com.creative.kta.ui.component.auth.QzdsSignOutConfirmUiState

@Composable
internal fun MenuSignOutDialog(
    viewModel: IMenuViewModel,
    contentState: MenuDialogState.SignOutConfirm,
) {
    QzdsSignOutConfirmDialog(
        uiState = QzdsSignOutConfirmUiState(
            isEmailAuthenticated = contentState.isAuthEmailProvider
        ),
        onConfirm = viewModel::signOut,
        onUpdatePassword = viewModel::showUpdatePasswordDialog,
        onDismiss = viewModel::dismissCurrentDialog
    )
}
