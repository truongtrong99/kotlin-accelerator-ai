package com.creative.aiquiz.feature.menu.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.feature.menu.viewmodel.IMenuViewModel
import com.creative.aiquiz.feature.menu.viewmodel.MenuUiEvent
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.ui.component.menu.MenuTopCompose
import com.creative.aiquiz.ui.component.menu.MenuUserPanel
import com.creative.aiquiz.ui.launcher.UniversalBackground
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
internal fun MenuScreenContent(
    modifier: Modifier = Modifier,
    contentState: MenuContentUiState,
    viewModel: IMenuViewModel,
) {
    Box(modifier) {
        UniversalBackground(Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.align(Alignment.TopCenter)) {
                Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                MenuTopCompose(
                    Modifier.fillMaxWidth().padding(horizontal = QzdsPrimitiveSpacing.Lg),
                    onLeaderboardClick = viewModel::navigateToLeaderboard,
                    onSettingsClick = viewModel::navigateToSettings
                )
            }

            MenuUserPanel(
                Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = QzdsPrimitiveSpacing.Lg)
                    .offset(y = -QzdsPrimitiveSpacing.Xxxl),
                contentState.userPanelUiState,
                onAuthClick = viewModel::onAuthAction,
            )

            MenuBottomActions(
                modifier = Modifier.align(Alignment.BottomCenter),
                onStartGameClick = viewModel::startNewGame,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MenuScreenContentPreview() {
    MenuScreenContent(
        modifier = Modifier.fillMaxSize(),
        contentState = MenuContentUiState(),
        viewModel = PreviewMenuViewModel(),
    )
}

@Preview(showBackground = true)
@Composable
private fun MenuScreenContentLoadingPreview() {
    MenuScreenContent(
        modifier = Modifier.fillMaxSize(),
        contentState = MenuContentUiState.empty,
        viewModel = PreviewMenuViewModel(),
    )
}

private val NoOpJob = Job().apply { complete() }

private class PreviewMenuViewModel : IMenuViewModel {
    override val contentState = MutableStateFlow(MenuContentUiState.empty.copy(isLoading = false))
    override val dialogState = MutableStateFlow<MenuDialogState>(MenuDialogState.None)
    override val menuUiEvents = MutableSharedFlow<MenuUiEvent>()
    override fun startNewGame() = NoOpJob
    override fun navigateToSettings() = NoOpJob
    override fun navigateToLeaderboard() = NoOpJob
    override fun signOut() = NoOpJob
    override fun signIn(context: android.content.Context) = NoOpJob
    override fun showAuthDialog() {}
    override fun showSignOutConfirmDialog() {}
    override fun showEmailAuthDialog() {}
    override fun signInWithEmail(email: String, password: String) = NoOpJob
    override fun signUpWithEmail(email: String, password: String, confirmPassword: String) = NoOpJob
    override fun resetPassword(email: String) = NoOpJob
    override fun verifyRecoveryOtp(email: String, token: String) = NoOpJob
    override fun resetPasswordAfterOtp(email: String, newPassword: String, confirmPassword: String) = NoOpJob
    override fun changeEmailAuthMode(mode: com.creative.aiquiz.ui.component.auth.EmailAuthMode) {}
    override fun showUpdatePasswordDialog() {}
    override fun updatePassword(newPassword: String, confirmPassword: String) = NoOpJob
    override fun dismissCurrentDialog() {}
    override fun onAuthAction() {}
    override fun startGameWithCategory(category: String?) {}
    override fun startPracticeWithCategory(category: String?) {}
}
