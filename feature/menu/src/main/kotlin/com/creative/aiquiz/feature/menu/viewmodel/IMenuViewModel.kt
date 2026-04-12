package com.creative.aiquiz.feature.menu.viewmodel

import android.content.Context
import androidx.compose.runtime.Stable
import com.creative.aiquiz.feature.menu.screen.MenuContentUiState
import com.creative.aiquiz.feature.menu.screen.MenuDialogState
import com.creative.aiquiz.ui.component.auth.EmailAuthMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

@Stable
interface IMenuViewModel {
    val contentState: StateFlow<MenuContentUiState>
    val dialogState: StateFlow<MenuDialogState>
    val menuUiEvents: SharedFlow<MenuUiEvent>

    fun startNewGame(): Job
    fun navigateToSettings(): Job
    fun navigateToLeaderboard(): Job
    fun signOut(): Job

    fun signIn(context: Context): Job
    fun showAuthDialog()
    fun showSignOutConfirmDialog()

    fun showEmailAuthDialog()
    fun signInWithEmail(email: String, password: String): Job
    fun signUpWithEmail(email: String, password: String, confirmPassword: String): Job
    fun resetPassword(email: String): Job
    fun verifyRecoveryOtp(email: String, token: String): Job
    fun resetPasswordAfterOtp(email: String, newPassword: String, confirmPassword: String): Job
    fun changeEmailAuthMode(mode: EmailAuthMode)

    fun showUpdatePasswordDialog()
    fun updatePassword(newPassword: String, confirmPassword: String): Job

    fun dismissCurrentDialog()

    fun onAuthAction()
    fun startGameWithCategory(category: String?)
    fun startPracticeWithCategory(category: String?)
}
