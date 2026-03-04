package com.creative.aiquiz.feature.menu.viewmodel

import android.content.Context
import com.creative.aiquiz.feature.menu.screen.MenuUiState
import com.creative.aiquiz.ui.component.auth.EmailAuthMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface IMenuViewModel {
    val menuUiState: StateFlow<MenuUiState>
    val menuUiEvents: SharedFlow<MenuUiEvent>

    fun startNewGame(): Job
    fun navigateToSettings(): Job
    fun navigateToLeaderboard(): Job
    fun signOut(): Job

    fun signIn(context: Context): Job
    fun showAuthDialog()
    fun dismissAuthDialog()
    fun showSignOutConfirmDialog()
    fun dismissSignOutConfirmDialog()

    fun showEmailAuthDialog()
    fun signInWithEmail(email: String, password: String): Job
    fun signUpWithEmail(email: String, password: String, confirmPassword: String): Job
    fun resetPassword(email: String): Job
    fun verifyRecoveryOtp(email: String, token: String): Job
    fun resetPasswordAfterOtp(email: String, newPassword: String, confirmPassword: String): Job
    fun changeEmailAuthMode(mode: EmailAuthMode)
    fun dismissEmailAuthDialog()

    fun showUpdatePasswordDialog()
    fun dismissUpdatePasswordDialog()
    fun updatePassword(newPassword: String, confirmPassword: String): Job
}
