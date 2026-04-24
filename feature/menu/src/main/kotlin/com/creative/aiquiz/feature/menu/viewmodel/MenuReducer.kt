package com.creative.aiquiz.feature.menu.viewmodel

import com.creative.aiquiz.data.service.analytics.AnalyticsEvent
import com.creative.aiquiz.data.service.auth.AuthState
import com.creative.aiquiz.feature.menu.screen.MenuDialogState
import com.creative.aiquiz.ui.component.auth.EmailAuthMode
import dev.drekt.core.Reducer
import dev.drekt.core.ReduceResult
import kotlin.reflect.KClass

private typealias MenuReduceResult = ReduceResult<MenuState, MenuEffect, MenuAsyncOp>
private typealias ActionHandler = (MenuReducer, MenuState, MenuAction) -> MenuReduceResult

class MenuReducer : Reducer<MenuState, MenuAction, MenuEffect, MenuAsyncOp> {

    companion object {
        private val EMAIL_PATTERN = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        private const val MIN_PASSWORD_LENGTH = 6

        private val actionHandlers: Map<KClass<out MenuAction>, ActionHandler> = mapOf(
            // Navigation
            MenuAction.StartNewGame::class to { _, s, _ -> ReduceResult(s, listOf(MenuEffect.PlayButtonClick, MenuEffect.DismissDialog, MenuEffect.NavigateToGame(null, false))) },
            MenuAction.NavigateToSettings::class to { r, s, _ -> r.reduceShowDialog(s, MenuDialogState.Settings) },
            MenuAction.NavigateToLeaderboard::class to { r, s, _ -> r.reduceShowDialog(s, MenuDialogState.Leaderboard) },
            // Auth triggers
            MenuAction.OnAuthAction::class to { r, s, _ -> r.reduceOnAuthAction(s) },
            MenuAction.RequestSignInWithGoogle::class to { r, s, a -> r.reduceRequestSignInWithGoogle(s, a as MenuAction.RequestSignInWithGoogle) },
            MenuAction.RequestSignInWithEmail::class to { r, s, a -> r.reduceRequestSignInWithEmail(s, a as MenuAction.RequestSignInWithEmail) },
            MenuAction.RequestSignUpWithEmail::class to { r, s, a -> r.reduceRequestSignUpWithEmail(s, a as MenuAction.RequestSignUpWithEmail) },
            MenuAction.RequestResetPassword::class to { r, s, a -> r.reduceRequestResetPassword(s, a as MenuAction.RequestResetPassword) },
            MenuAction.RequestVerifyOtp::class to { r, s, a -> r.reduceRequestVerifyOtp(s, a as MenuAction.RequestVerifyOtp) },
            MenuAction.RequestResetPasswordAfterOtp::class to { r, s, a -> r.reduceRequestResetPasswordAfterOtp(s, a as MenuAction.RequestResetPasswordAfterOtp) },
            MenuAction.RequestUpdatePassword::class to { r, s, a -> r.reduceRequestUpdatePassword(s, a as MenuAction.RequestUpdatePassword) },
            MenuAction.RequestSignOut::class to { r, s, _ -> r.reduceRequestSignOut(s) },
            // Dialog management
            MenuAction.ShowAuthDialog::class to { _, s, _ -> ReduceResult(s, listOf(MenuEffect.EnqueueDialog(MenuDialogState.Auth))) },
            MenuAction.ShowEmailAuthDialog::class to { _, s, _ -> ReduceResult(s, listOf(MenuEffect.EnqueueDialog(MenuDialogState.EmailAuth()))) },
            MenuAction.ShowSignOutConfirmDialog::class to { r, s, _ -> r.reduceShowSignOutConfirm(s) },
            MenuAction.ShowUpdatePasswordDialog::class to { _, s, _ -> ReduceResult(s, listOf(MenuEffect.EnqueueDialog(MenuDialogState.UpdatePassword()))) },
            MenuAction.ChangeEmailAuthMode::class to { _, s, a -> ReduceResult(s, listOf(MenuEffect.UpdateDialog(MenuDialogState.EmailAuth(mode = (a as MenuAction.ChangeEmailAuthMode).mode)))) },
            MenuAction.DismissCurrentDialog::class to { _, s, _ -> ReduceResult(s, listOf(MenuEffect.DismissDialog)) },
            // External data sync
            MenuAction.ExternalDataUpdated::class to { _, s, a -> (a as MenuAction.ExternalDataUpdated).let { ReduceResult(s.copy(authState = it.authState, userProfile = it.userProfile)) } },
        )
    }

    override fun reduce(state: MenuState, action: MenuAction): MenuReduceResult {
        // AuthResult subtypes are handled by the sealed interface handler
        if (action is MenuAction.AuthResult) return reduceAuthResult(state, action)
        return actionHandlers[action::class]?.invoke(this, state, action)
            ?: error("Unhandled action: ${action::class.simpleName}")
    }

    // region Navigation reducers

    private fun reduceShowDialog(
        state: MenuState,
        dialog: MenuDialogState,
    ): ReduceResult<MenuState, MenuEffect, MenuAsyncOp> = ReduceResult(
        state = state,
        sideEffects = listOf(MenuEffect.PlayButtonClick, MenuEffect.EnqueueDialog(dialog)),
    )

    private fun reduceShowSignOutConfirm(state: MenuState): ReduceResult<MenuState, MenuEffect, MenuAsyncOp> {
        val isEmailProvider = state.authState is AuthState.Authenticated && state.authState.user.hasEmailProvider
        return ReduceResult(state, listOf(MenuEffect.EnqueueDialog(MenuDialogState.SignOutConfirm(isEmailProvider))))
    }

    // endregion

    // region Auth trigger reducers

    private fun reduceOnAuthAction(state: MenuState): ReduceResult<MenuState, MenuEffect, MenuAsyncOp> =
        when (state.authState) {
            is AuthState.Guest -> ReduceResult(state, listOf(MenuEffect.EnqueueDialog(MenuDialogState.Auth)))
            is AuthState.Authenticated -> {
                val isEmailProvider = state.authState.user.hasEmailProvider
                ReduceResult(state, listOf(MenuEffect.EnqueueDialog(MenuDialogState.SignOutConfirm(isEmailProvider))))
            }
        }

    private fun reduceRequestSignInWithGoogle(
        state: MenuState,
        action: MenuAction.RequestSignInWithGoogle,
    ): ReduceResult<MenuState, MenuEffect, MenuAsyncOp> {
        if (state.isLoading) return ReduceResult(state)
        return ReduceResult(
            state = state.copy(isLoading = true),
            sideEffects = listOf(MenuEffect.PlayButtonClick),
            asyncOp = MenuAsyncOp.SignInWithGoogle(action.context),
        )
    }

    private fun reduceRequestSignInWithEmail(
        state: MenuState,
        action: MenuAction.RequestSignInWithEmail,
    ): ReduceResult<MenuState, MenuEffect, MenuAsyncOp> {
        if (!isValidEmail(action.email)) return ReduceResult(
            state, listOf(MenuEffect.UpdateDialog(
                MenuDialogState.EmailAuth(mode = EmailAuthMode.SIGN_IN, errorMessage = "Please enter a valid email")
            ))
        )
        if (action.password.isBlank()) return ReduceResult(
            state, listOf(MenuEffect.UpdateDialog(
                MenuDialogState.EmailAuth(mode = EmailAuthMode.SIGN_IN, errorMessage = "Please enter your password")
            ))
        )
        if (state.isLoading) return ReduceResult(state)
        return ReduceResult(
            state = state.copy(isLoading = true),
            sideEffects = listOf(MenuEffect.PlayButtonClick),
            asyncOp = MenuAsyncOp.SignInWithEmail(action.email, action.password),
        )
    }

    private fun reduceRequestSignUpWithEmail(
        state: MenuState,
        action: MenuAction.RequestSignUpWithEmail,
    ): ReduceResult<MenuState, MenuEffect, MenuAsyncOp> {
        if (!isValidEmail(action.email)) return ReduceResult(
            state, listOf(MenuEffect.UpdateDialog(
                MenuDialogState.EmailAuth(mode = EmailAuthMode.SIGN_UP, errorMessage = "Please enter a valid email")
            ))
        )
        if (action.password.isBlank()) return ReduceResult(
            state, listOf(MenuEffect.UpdateDialog(
                MenuDialogState.EmailAuth(mode = EmailAuthMode.SIGN_UP, errorMessage = "Please enter your password")
            ))
        )
        if (action.password.length < MIN_PASSWORD_LENGTH) return ReduceResult(
            state, listOf(MenuEffect.UpdateDialog(
                MenuDialogState.EmailAuth(
                    mode = EmailAuthMode.SIGN_UP,
                    errorMessage = "Password must be at least $MIN_PASSWORD_LENGTH characters",
                )
            ))
        )
        if (action.password != action.confirmPassword) return ReduceResult(
            state, listOf(MenuEffect.UpdateDialog(
                MenuDialogState.EmailAuth(mode = EmailAuthMode.SIGN_UP, errorMessage = "Passwords do not match")
            ))
        )
        if (state.isLoading) return ReduceResult(state)
        return ReduceResult(
            state = state.copy(isLoading = true),
            sideEffects = listOf(MenuEffect.PlayButtonClick),
            asyncOp = MenuAsyncOp.SignUpWithEmail(action.email, action.password),
        )
    }

    private fun reduceRequestResetPassword(
        state: MenuState,
        action: MenuAction.RequestResetPassword,
    ): ReduceResult<MenuState, MenuEffect, MenuAsyncOp> {
        if (!isValidEmail(action.email)) return ReduceResult(
            state, listOf(MenuEffect.UpdateDialog(
                MenuDialogState.EmailAuth(mode = EmailAuthMode.FORGOT_PASSWORD, errorMessage = "Please enter a valid email")
            ))
        )
        if (state.isLoading) return ReduceResult(state)
        return ReduceResult(
            state = state.copy(isLoading = true),
            sideEffects = listOf(MenuEffect.PlayButtonClick),
            asyncOp = MenuAsyncOp.ResetPasswordEmail(action.email),
        )
    }

    private fun reduceRequestVerifyOtp(
        state: MenuState,
        action: MenuAction.RequestVerifyOtp,
    ): ReduceResult<MenuState, MenuEffect, MenuAsyncOp> {
        if (action.token.isBlank()) return ReduceResult(
            state, listOf(MenuEffect.UpdateDialog(
                MenuDialogState.EmailAuth(mode = EmailAuthMode.VERIFY_OTP, errorMessage = "Please enter the verification code")
            ))
        )
        if (state.isLoading) return ReduceResult(state)
        return ReduceResult(
            state = state.copy(isLoading = true),
            sideEffects = listOf(MenuEffect.PlayButtonClick),
            asyncOp = MenuAsyncOp.VerifyOtp(action.email, action.token),
        )
    }

    private fun reduceRequestResetPasswordAfterOtp(
        state: MenuState,
        action: MenuAction.RequestResetPasswordAfterOtp,
    ): ReduceResult<MenuState, MenuEffect, MenuAsyncOp> {
        if (action.newPassword.isBlank()) return ReduceResult(
            state, listOf(MenuEffect.UpdateDialog(
                MenuDialogState.EmailAuth(mode = EmailAuthMode.RESET_PASSWORD, errorMessage = "Please enter a new password")
            ))
        )
        if (action.newPassword.length < MIN_PASSWORD_LENGTH) return ReduceResult(
            state, listOf(MenuEffect.UpdateDialog(
                MenuDialogState.EmailAuth(
                    mode = EmailAuthMode.RESET_PASSWORD,
                    errorMessage = "Password must be at least $MIN_PASSWORD_LENGTH characters",
                )
            ))
        )
        if (action.newPassword != action.confirmPassword) return ReduceResult(
            state, listOf(MenuEffect.UpdateDialog(
                MenuDialogState.EmailAuth(mode = EmailAuthMode.RESET_PASSWORD, errorMessage = "Passwords do not match")
            ))
        )
        if (state.isLoading) return ReduceResult(state)
        return ReduceResult(
            state = state.copy(isLoading = true),
            sideEffects = listOf(MenuEffect.PlayButtonClick),
            asyncOp = MenuAsyncOp.UpdatePasswordOp(action.newPassword, isResetFlow = true),
        )
    }

    private fun reduceRequestUpdatePassword(
        state: MenuState,
        action: MenuAction.RequestUpdatePassword,
    ): ReduceResult<MenuState, MenuEffect, MenuAsyncOp> {
        if (action.newPassword != action.confirmPassword) return ReduceResult(
            state, listOf(MenuEffect.UpdateDialog(
                MenuDialogState.UpdatePassword(errorMessage = "Passwords do not match")
            ))
        )
        if (action.newPassword.length < MIN_PASSWORD_LENGTH) return ReduceResult(
            state, listOf(MenuEffect.UpdateDialog(
                MenuDialogState.UpdatePassword(errorMessage = "Password must be at least $MIN_PASSWORD_LENGTH characters")
            ))
        )
        if (state.isLoading) return ReduceResult(state)
        return ReduceResult(
            state = state.copy(isLoading = true),
            sideEffects = listOf(MenuEffect.PlayButtonClick),
            asyncOp = MenuAsyncOp.UpdatePasswordOp(action.newPassword, isResetFlow = false),
        )
    }

    private fun reduceRequestSignOut(state: MenuState): ReduceResult<MenuState, MenuEffect, MenuAsyncOp> {
        if (state.isLoading) return ReduceResult(state)
        return ReduceResult(
            state = state.copy(isLoading = true),
            sideEffects = listOf(MenuEffect.PlayButtonClick),
            asyncOp = MenuAsyncOp.SignOut,
        )
    }

    // endregion

    // region Auth result reducer

    private fun reduceAuthResult(
        state: MenuState,
        result: MenuAction.AuthResult,
    ): ReduceResult<MenuState, MenuEffect, MenuAsyncOp> = when (result) {
        is MenuAction.AuthResult.GoogleSignInSuccess -> ReduceResult(
            state = state.copy(isLoading = false),
            sideEffects = listOf(
                MenuEffect.DismissDialog,
                MenuEffect.LogAnalytics(AnalyticsEvent.SIGN_IN, mapOf(AnalyticsEvent.Param.AUTH_PROVIDER to "google")),
                MenuEffect.ShowMessage("Signed in successfully"),
            ),
        )

        is MenuAction.AuthResult.GoogleSignInFailure -> ReduceResult(
            state = state.copy(isLoading = false),
            sideEffects = listOf(MenuEffect.ShowMessage("Sign in failed: ${result.error}")),
        )

        is MenuAction.AuthResult.EmailSignInSuccess -> ReduceResult(
            state = state.copy(isLoading = false),
            sideEffects = listOf(
                MenuEffect.DismissDialog,
                MenuEffect.LogAnalytics(AnalyticsEvent.SIGN_IN, mapOf(AnalyticsEvent.Param.AUTH_PROVIDER to "email")),
                MenuEffect.ShowMessage("Signed in successfully"),
            ),
        )

        is MenuAction.AuthResult.EmailSignInFailure -> ReduceResult(
            state = state.copy(isLoading = false),
            sideEffects = listOf(MenuEffect.UpdateDialog(
                MenuDialogState.EmailAuth(mode = EmailAuthMode.SIGN_IN, errorMessage = result.error)
            )),
        )

        is MenuAction.AuthResult.EmailSignUpSuccess -> ReduceResult(
            state = state.copy(isLoading = false),
            sideEffects = listOf(
                MenuEffect.UpdateDialog(MenuDialogState.EmailAuth(
                    mode = EmailAuthMode.SIGN_IN,
                    successMessage = "Account created! Please check your email to verify, then sign in.",
                )),
                MenuEffect.LogAnalytics(AnalyticsEvent.SIGN_UP, mapOf(AnalyticsEvent.Param.AUTH_PROVIDER to "email")),
            ),
        )

        is MenuAction.AuthResult.EmailSignUpFailure -> ReduceResult(
            state = state.copy(isLoading = false),
            sideEffects = listOf(MenuEffect.UpdateDialog(
                MenuDialogState.EmailAuth(mode = EmailAuthMode.SIGN_UP, errorMessage = result.error)
            )),
        )

        is MenuAction.AuthResult.ResetPasswordOtpSent -> ReduceResult(
            state = state.copy(isLoading = false),
            sideEffects = listOf(MenuEffect.UpdateDialog(MenuDialogState.EmailAuth(
                mode = EmailAuthMode.VERIFY_OTP,
                successMessage = "Verification code sent to your email",
            ))),
        )

        is MenuAction.AuthResult.ResetPasswordSendFailed -> ReduceResult(
            state = state.copy(isLoading = false),
            sideEffects = listOf(MenuEffect.UpdateDialog(
                MenuDialogState.EmailAuth(mode = EmailAuthMode.FORGOT_PASSWORD, errorMessage = result.error)
            )),
        )

        is MenuAction.AuthResult.OtpVerified -> ReduceResult(
            state = state.copy(isLoading = false),
            sideEffects = listOf(MenuEffect.UpdateDialog(MenuDialogState.EmailAuth(
                mode = EmailAuthMode.RESET_PASSWORD,
                successMessage = "Code verified! Set your new password",
            ))),
        )

        is MenuAction.AuthResult.OtpVerificationFailed -> ReduceResult(
            state = state.copy(isLoading = false),
            sideEffects = listOf(MenuEffect.UpdateDialog(
                MenuDialogState.EmailAuth(mode = EmailAuthMode.VERIFY_OTP, errorMessage = result.error)
            )),
        )

        is MenuAction.AuthResult.PasswordResetCompleted -> ReduceResult(
            state = state.copy(isLoading = false),
            sideEffects = listOf(MenuEffect.UpdateDialog(MenuDialogState.EmailAuth(
                mode = EmailAuthMode.SIGN_IN,
                successMessage = "Password reset successfully! Please sign in.",
            ))),
        )

        is MenuAction.AuthResult.PasswordResetFailed -> ReduceResult(
            state = state.copy(isLoading = false),
            sideEffects = listOf(MenuEffect.UpdateDialog(
                MenuDialogState.EmailAuth(mode = EmailAuthMode.RESET_PASSWORD, errorMessage = result.error)
            )),
        )

        is MenuAction.AuthResult.PasswordUpdated -> ReduceResult(
            state = state.copy(isLoading = false),
            sideEffects = listOf(MenuEffect.DismissDialog, MenuEffect.ShowMessage("Password updated successfully")),
        )

        is MenuAction.AuthResult.PasswordUpdateFailed -> ReduceResult(
            state = state.copy(isLoading = false),
            sideEffects = listOf(MenuEffect.UpdateDialog(
                MenuDialogState.UpdatePassword(errorMessage = result.error)
            )),
        )

        is MenuAction.AuthResult.SignOutSuccess -> ReduceResult(
            state = state.copy(isLoading = false),
            sideEffects = listOf(
                MenuEffect.DismissDialog,
                MenuEffect.LogAnalytics(AnalyticsEvent.SIGN_OUT),
                MenuEffect.ShowMessage("Signed out successfully"),
            ),
        )

        is MenuAction.AuthResult.SignOutFailure -> ReduceResult(
            state = state.copy(isLoading = false),
            sideEffects = listOf(MenuEffect.ShowMessage("Sign out failed: ${result.error}")),
        )
    }

    // endregion

    // region Helpers

    private fun isValidEmail(email: String): Boolean =
        email.isNotBlank() && EMAIL_PATTERN.matches(email)

    // endregion
}
