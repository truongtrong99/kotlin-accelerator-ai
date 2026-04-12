package com.creative.aiquiz.feature.menu.dialog

import androidx.compose.runtime.Composable
import com.creative.aiquiz.feature.menu.screen.MenuContentUiState
import com.creative.aiquiz.feature.menu.screen.MenuDialogState
import com.creative.aiquiz.feature.menu.viewmodel.IMenuViewModel
import com.creative.aiquiz.ui.component.auth.QzdsSignOutConfirmDialog
import com.creative.aiquiz.ui.component.auth.QzdsSignOutConfirmUiState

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
