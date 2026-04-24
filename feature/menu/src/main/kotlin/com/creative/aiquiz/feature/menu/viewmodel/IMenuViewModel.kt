package com.creative.aiquiz.feature.menu.viewmodel

import android.content.Context
import androidx.compose.runtime.Stable
import com.creative.aiquiz.feature.menu.screen.MenuContentUiState
import com.creative.aiquiz.feature.menu.screen.MenuDialogState
import com.creative.aiquiz.ui.component.auth.EmailAuthMode
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

@Stable
interface IMenuViewModel {
    val contentState: StateFlow<MenuContentUiState>
    val dialogState: StateFlow<MenuDialogState>
    val menuUiEvents: SharedFlow<MenuUiEvent>

    fun startNewGame()
    fun navigateToSettings()
    fun navigateToLeaderboard()
    fun signOut()

    fun signIn(context: Context)
    fun showAuthDialog()
    fun showSignOutConfirmDialog()

    fun showEmailAuthDialog()
    fun signInWithEmail(email: String, password: String)
    fun signUpWithEmail(email: String, password: String, confirmPassword: String)
    fun resetPassword(email: String)
    fun verifyRecoveryOtp(email: String, token: String)
    fun resetPasswordAfterOtp(email: String, newPassword: String, confirmPassword: String)
    fun changeEmailAuthMode(mode: EmailAuthMode)

    fun showUpdatePasswordDialog()
    fun updatePassword(newPassword: String, confirmPassword: String)

    fun dismissCurrentDialog()

    fun onAuthAction()
}
