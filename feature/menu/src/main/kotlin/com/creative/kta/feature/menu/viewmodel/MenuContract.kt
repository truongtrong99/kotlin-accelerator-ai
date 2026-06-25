package com.creative.kta.feature.menu.viewmodel

import android.content.Context
import com.creative.kta.domain.service.auth.AuthState
import com.creative.kta.domain.manage.user.UserProfile
import com.creative.kta.feature.menu.screen.MenuDialogState
import com.creative.kta.ui.component.auth.EmailAuthMode
import dev.drekt.core.DreAction
import dev.drekt.core.DreAsyncOp
import dev.drekt.core.DreEffect
import dev.drekt.core.DreState

// region State (business only — no UI orchestration)

data class MenuState(
    val isLoading: Boolean = false,
    val authState: AuthState = AuthState.Guest,
    val userProfile: UserProfile = UserProfile.createDefault(),
) : DreState {
    companion object {
        val initial = MenuState()
    }
}

// endregion

// region Actions

sealed interface MenuAction : DreAction {

    // Navigation
    data object StartNewGame : MenuAction
    data object NavigateToSettings : MenuAction
    data object NavigateToLeaderboard : MenuAction

    // Auth triggers
    data object OnAuthAction : MenuAction
    data class RequestSignInWithGoogle(val context: Context) : MenuAction
    data class RequestSignInWithEmail(val email: String, val password: String) : MenuAction
    data class RequestSignUpWithEmail(
        val email: String,
        val password: String,
        val confirmPassword: String,
    ) : MenuAction

    data class RequestResetPassword(val email: String) : MenuAction
    data class RequestVerifyOtp(val email: String, val token: String) : MenuAction
    data class RequestResetPasswordAfterOtp(
        val email: String,
        val newPassword: String,
        val confirmPassword: String,
    ) : MenuAction

    data class RequestUpdatePassword(
        val newPassword: String,
        val confirmPassword: String,
    ) : MenuAction

    data object RequestSignOut : MenuAction

    // Auth results
    sealed interface AuthResult : MenuAction {
        data object GoogleSignInSuccess : AuthResult
        data class GoogleSignInFailure(val error: String) : AuthResult
        data object EmailSignInSuccess : AuthResult
        data class EmailSignInFailure(val error: String) : AuthResult
        data object EmailSignUpSuccess : AuthResult
        data class EmailSignUpFailure(val error: String) : AuthResult
        data object ResetPasswordOtpSent : AuthResult
        data class ResetPasswordSendFailed(val error: String) : AuthResult
        data object OtpVerified : AuthResult
        data class OtpVerificationFailed(val error: String) : AuthResult
        data object PasswordResetCompleted : AuthResult
        data class PasswordResetFailed(val error: String) : AuthResult
        data object PasswordUpdated : AuthResult
        data class PasswordUpdateFailed(val error: String) : AuthResult
        data object SignOutSuccess : AuthResult
        data class SignOutFailure(val error: String) : AuthResult
    }

    // Dialog management
    data object ShowAuthDialog : MenuAction
    data object ShowEmailAuthDialog : MenuAction
    data object ShowSignOutConfirmDialog : MenuAction
    data object ShowUpdatePasswordDialog : MenuAction
    data class ChangeEmailAuthMode(val mode: EmailAuthMode) : MenuAction
    data object DismissCurrentDialog : MenuAction

    // External data sync
    data class ExternalDataUpdated(
        val authState: AuthState,
        val userProfile: UserProfile,
    ) : MenuAction
}

// endregion

// region Effects

sealed interface MenuEffect : DreEffect {
    // Audio
    data object PlayButtonClick : MenuEffect
    data object StartBackgroundMusic : MenuEffect

    // Analytics
    data class LogAnalytics(val event: String, val params: Map<String, String> = emptyMap()) : MenuEffect

    // Navigation & messages
    data class NavigateToGame(val category: String?, val isPractice: Boolean) : MenuEffect
    data class ShowMessage(val message: String) : MenuEffect

    // Dialog queue operations (ViewModel-owned state)
    data class EnqueueDialog(val dialog: MenuDialogState) : MenuEffect
    data class ShowDialogNow(val dialog: MenuDialogState) : MenuEffect
    data object DismissDialog : MenuEffect
    data class UpdateDialog(val dialog: MenuDialogState) : MenuEffect
}

// endregion

// region Async Operations

sealed interface MenuAsyncOp : DreAsyncOp {
    data class SignInWithGoogle(val context: Context) : MenuAsyncOp
    data class SignInWithEmail(val email: String, val password: String) : MenuAsyncOp
    data class SignUpWithEmail(val email: String, val password: String) : MenuAsyncOp
    data class ResetPasswordEmail(val email: String) : MenuAsyncOp
    data class VerifyOtp(val email: String, val token: String) : MenuAsyncOp
    data class UpdatePasswordOp(val newPassword: String, val isResetFlow: Boolean) : MenuAsyncOp
    data object SignOut : MenuAsyncOp
}

// endregion
