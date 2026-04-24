package com.creative.aiquiz.feature.menu

import android.content.Context
import com.creative.aiquiz.data.service.auth.AuthState
import com.creative.aiquiz.data.service.auth.AuthUser
import com.creative.aiquiz.feature.menu.screen.MenuDialogState
import com.creative.aiquiz.feature.menu.viewmodel.MenuAction
import com.creative.aiquiz.feature.menu.viewmodel.MenuAsyncOp
import com.creative.aiquiz.feature.menu.viewmodel.MenuEffect
import com.creative.aiquiz.feature.menu.viewmodel.MenuReducer
import com.creative.aiquiz.feature.menu.viewmodel.MenuState
import com.creative.aiquiz.ui.component.auth.EmailAuthMode
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MenuReducerTest {

    private val reducer = MenuReducer()

    private val authenticatedUser = AuthUser(uid = "1", email = "a@b.com", displayName = "Test", photoUrl = "")
    private val authenticatedState = MenuState(authState = AuthState.Authenticated(authenticatedUser))
    private val loadingState = MenuState(isLoading = true)

    // region Navigation

    @Test
    fun `StartNewGame emits dismiss and navigate effects with button click`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.StartNewGame)

        assertTrue(result.sideEffects.any { it is MenuEffect.PlayButtonClick })
        assertTrue(result.sideEffects.any { it is MenuEffect.DismissDialog })
        val nav = result.sideEffects.filterIsInstance<MenuEffect.NavigateToGame>().single()
        assertNull(nav.category)
        assertFalse(nav.isPractice)
    }

    @Test
    fun `NavigateToSettings emits enqueue dialog effect with button click`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.NavigateToSettings)

        val enqueue = result.sideEffects.filterIsInstance<MenuEffect.EnqueueDialog>().single()
        assertEquals(MenuDialogState.Settings, enqueue.dialog)
        assertTrue(result.sideEffects.any { it is MenuEffect.PlayButtonClick })
        assertNull(result.asyncOp)
    }

    @Test
    fun `NavigateToLeaderboard emits enqueue dialog effect`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.NavigateToLeaderboard)
        val enqueue = result.sideEffects.filterIsInstance<MenuEffect.EnqueueDialog>().single()
        assertEquals(MenuDialogState.Leaderboard, enqueue.dialog)
    }

    @Test
    fun `navigation actions do not mutate state`() {
        val state = MenuState(isLoading = true, authState = AuthState.Authenticated(authenticatedUser))
        val result = reducer.reduce(state, MenuAction.NavigateToSettings)
        assertEquals(state, result.state)
    }

    // endregion

    // region Dialog management

    @Test
    fun `ShowAuthDialog emits enqueue Auth dialog`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.ShowAuthDialog)
        val enqueue = result.sideEffects.filterIsInstance<MenuEffect.EnqueueDialog>().single()
        assertEquals(MenuDialogState.Auth, enqueue.dialog)
    }

    @Test
    fun `ShowEmailAuthDialog emits enqueue EmailAuth dialog`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.ShowEmailAuthDialog)
        val enqueue = result.sideEffects.filterIsInstance<MenuEffect.EnqueueDialog>().single()
        assertTrue(enqueue.dialog is MenuDialogState.EmailAuth)
    }

    @Test
    fun `ShowSignOutConfirmDialog with email provider sets isAuthEmailProvider true`() {
        val emailUser = authenticatedUser.copy(hasEmailProvider = true)
        val state = MenuState(authState = AuthState.Authenticated(emailUser))
        val result = reducer.reduce(state, MenuAction.ShowSignOutConfirmDialog)
        val enqueue = result.sideEffects.filterIsInstance<MenuEffect.EnqueueDialog>().single()
        val dialog = enqueue.dialog as MenuDialogState.SignOutConfirm
        assertTrue(dialog.isAuthEmailProvider)
    }

    @Test
    fun `ShowSignOutConfirmDialog without email provider sets isAuthEmailProvider false`() {
        val result = reducer.reduce(authenticatedState, MenuAction.ShowSignOutConfirmDialog)
        val enqueue = result.sideEffects.filterIsInstance<MenuEffect.EnqueueDialog>().single()
        val dialog = enqueue.dialog as MenuDialogState.SignOutConfirm
        assertFalse(dialog.isAuthEmailProvider)
    }

    @Test
    fun `ShowSignOutConfirmDialog for guest sets isAuthEmailProvider false`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.ShowSignOutConfirmDialog)
        val enqueue = result.sideEffects.filterIsInstance<MenuEffect.EnqueueDialog>().single()
        val dialog = enqueue.dialog as MenuDialogState.SignOutConfirm
        assertFalse(dialog.isAuthEmailProvider)
    }

    @Test
    fun `ShowUpdatePasswordDialog emits enqueue UpdatePassword dialog`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.ShowUpdatePasswordDialog)
        val enqueue = result.sideEffects.filterIsInstance<MenuEffect.EnqueueDialog>().single()
        assertTrue(enqueue.dialog is MenuDialogState.UpdatePassword)
    }

    @Test
    fun `DismissCurrentDialog emits dismiss effect`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.DismissCurrentDialog)
        assertTrue(result.sideEffects.any { it is MenuEffect.DismissDialog })
    }

    @Test
    fun `ChangeEmailAuthMode emits update dialog effect`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.ChangeEmailAuthMode(EmailAuthMode.SIGN_UP))
        val update = result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single()
        assertEquals(EmailAuthMode.SIGN_UP, (update.dialog as MenuDialogState.EmailAuth).mode)
    }

    @Test
    fun `dialog actions do not mutate state`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.ShowAuthDialog)
        assertEquals(MenuState.initial, result.state)
    }

    // endregion

    // region Email validation edge cases

    @Test
    fun `empty email is invalid`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestSignInWithEmail("", "pass"))
        assertTrue(result.sideEffects.any { it is MenuEffect.UpdateDialog })
        assertNull(result.asyncOp)
    }

    @Test
    fun `email without domain is invalid`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestSignInWithEmail("user@", "pass"))
        assertTrue(result.sideEffects.any { it is MenuEffect.UpdateDialog })
    }

    @Test
    fun `email without TLD is invalid`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestSignInWithEmail("user@domain", "pass"))
        assertTrue(result.sideEffects.any { it is MenuEffect.UpdateDialog })
    }

    @Test
    fun `valid email with plus addressing accepted`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestSignInWithEmail("user+tag@test.com", "password"))
        assertTrue(result.asyncOp is MenuAsyncOp.SignInWithEmail)
    }

    // endregion

    // region Auth triggers - validation and loading guards

    @Test
    fun `RequestSignInWithEmail with invalid email emits error`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestSignInWithEmail("invalid", "pass"))
        val update = result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single()
        val dialog = update.dialog as MenuDialogState.EmailAuth
        assertEquals("Please enter a valid email", dialog.errorMessage)
        assertEquals(MenuState.initial, result.state)
    }

    @Test
    fun `RequestSignInWithEmail with blank password emits error`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestSignInWithEmail("test@test.com", ""))
        val update = result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single()
        val dialog = update.dialog as MenuDialogState.EmailAuth
        assertEquals("Please enter your password", dialog.errorMessage)
    }

    @Test
    fun `RequestSignInWithEmail while loading is rejected`() {
        val result = reducer.reduce(loadingState, MenuAction.RequestSignInWithEmail("test@test.com", "pass"))
        assertNull(result.asyncOp)
        assertTrue(result.state.isLoading)
    }

    @Test
    fun `RequestSignInWithEmail with valid input sets loading and async op`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestSignInWithEmail("test@test.com", "password"))
        assertTrue(result.state.isLoading)
        val op = result.asyncOp as MenuAsyncOp.SignInWithEmail
        assertEquals("test@test.com", op.email)
        assertEquals("password", op.password)
        assertTrue(result.sideEffects.any { it is MenuEffect.PlayButtonClick })
    }

    @Test
    fun `RequestSignInWithGoogle while loading is rejected`() {
        val result = reducer.reduce(loadingState, MenuAction.RequestSignInWithGoogle(mockk<Context>()))
        assertNull(result.asyncOp)
    }

    @Test
    fun `RequestSignInWithGoogle sets loading and produces async op`() {
        val ctx = mockk<Context>()
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestSignInWithGoogle(ctx))
        assertTrue(result.state.isLoading)
        val op = result.asyncOp as MenuAsyncOp.SignInWithGoogle
        assertEquals(ctx, op.context)
    }

    @Test
    fun `RequestSignUpWithEmail with invalid email emits error`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestSignUpWithEmail("bad", "pass12", "pass12"))
        val dialog = (result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single().dialog) as MenuDialogState.EmailAuth
        assertEquals(EmailAuthMode.SIGN_UP, dialog.mode)
    }

    @Test
    fun `RequestSignUpWithEmail with blank password emits error`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestSignUpWithEmail("a@b.com", "", ""))
        val dialog = (result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single().dialog) as MenuDialogState.EmailAuth
        assertEquals("Please enter your password", dialog.errorMessage)
    }

    @Test
    fun `RequestSignUpWithEmail with short password emits error`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestSignUpWithEmail("a@b.com", "12345", "12345"))
        val dialog = (result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single().dialog) as MenuDialogState.EmailAuth
        assertTrue(dialog.errorMessage!!.contains("at least 6"))
    }

    @Test
    fun `RequestSignUpWithEmail with mismatched passwords emits error`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestSignUpWithEmail("a@b.com", "password", "different"))
        val dialog = (result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single().dialog) as MenuDialogState.EmailAuth
        assertEquals("Passwords do not match", dialog.errorMessage)
    }

    @Test
    fun `RequestSignUpWithEmail valid input sets loading and async op`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestSignUpWithEmail("a@b.com", "password", "password"))
        assertTrue(result.state.isLoading)
        val op = result.asyncOp as MenuAsyncOp.SignUpWithEmail
        assertEquals("a@b.com", op.email)
    }

    @Test
    fun `RequestSignUpWithEmail while loading is rejected`() {
        val result = reducer.reduce(loadingState, MenuAction.RequestSignUpWithEmail("a@b.com", "password", "password"))
        assertNull(result.asyncOp)
    }

    @Test
    fun `RequestResetPassword with invalid email emits error`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestResetPassword("bad"))
        val dialog = (result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single().dialog) as MenuDialogState.EmailAuth
        assertEquals(EmailAuthMode.FORGOT_PASSWORD, dialog.mode)
    }

    @Test
    fun `RequestResetPassword valid email sets loading and async op`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestResetPassword("a@b.com"))
        assertTrue(result.state.isLoading)
        assertTrue(result.asyncOp is MenuAsyncOp.ResetPasswordEmail)
    }

    @Test
    fun `RequestResetPassword while loading is rejected`() {
        val result = reducer.reduce(loadingState, MenuAction.RequestResetPassword("a@b.com"))
        assertNull(result.asyncOp)
    }

    @Test
    fun `RequestVerifyOtp with blank token emits error`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestVerifyOtp("a@b.com", ""))
        val dialog = (result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single().dialog) as MenuDialogState.EmailAuth
        assertEquals(EmailAuthMode.VERIFY_OTP, dialog.mode)
    }

    @Test
    fun `RequestVerifyOtp valid input sets loading and async op`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestVerifyOtp("a@b.com", "123456"))
        assertTrue(result.state.isLoading)
        val op = result.asyncOp as MenuAsyncOp.VerifyOtp
        assertEquals("a@b.com", op.email)
        assertEquals("123456", op.token)
    }

    @Test
    fun `RequestVerifyOtp while loading is rejected`() {
        val result = reducer.reduce(loadingState, MenuAction.RequestVerifyOtp("a@b.com", "123456"))
        assertNull(result.asyncOp)
    }

    @Test
    fun `RequestResetPasswordAfterOtp with blank password emits error`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestResetPasswordAfterOtp("a@b.com", "", ""))
        val dialog = (result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single().dialog) as MenuDialogState.EmailAuth
        assertEquals("Please enter a new password", dialog.errorMessage)
    }

    @Test
    fun `RequestResetPasswordAfterOtp with short password emits error`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestResetPasswordAfterOtp("a@b.com", "12345", "12345"))
        assertTrue(result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single().dialog is MenuDialogState.EmailAuth)
    }

    @Test
    fun `RequestResetPasswordAfterOtp with mismatched passwords emits error`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestResetPasswordAfterOtp("a@b.com", "newpass", "diff"))
        val dialog = (result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single().dialog) as MenuDialogState.EmailAuth
        assertEquals("Passwords do not match", dialog.errorMessage)
    }

    @Test
    fun `RequestResetPasswordAfterOtp valid produces async op with isResetFlow true`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestResetPasswordAfterOtp("a@b.com", "newpass", "newpass"))
        val op = result.asyncOp as MenuAsyncOp.UpdatePasswordOp
        assertTrue(op.isResetFlow)
        assertEquals("newpass", op.newPassword)
    }

    @Test
    fun `RequestUpdatePassword with mismatched passwords emits error`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestUpdatePassword("newpass", "diff"))
        val dialog = (result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single().dialog) as MenuDialogState.UpdatePassword
        assertEquals("Passwords do not match", dialog.errorMessage)
    }

    @Test
    fun `RequestUpdatePassword with short password emits error`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestUpdatePassword("12345", "12345"))
        val dialog = (result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single().dialog) as MenuDialogState.UpdatePassword
        assertTrue(dialog.errorMessage!!.contains("at least 6"))
    }

    @Test
    fun `RequestUpdatePassword valid produces async op with isResetFlow false`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestUpdatePassword("newpass", "newpass"))
        val op = result.asyncOp as MenuAsyncOp.UpdatePasswordOp
        assertFalse(op.isResetFlow)
    }

    @Test
    fun `RequestUpdatePassword while loading is rejected`() {
        val result = reducer.reduce(loadingState, MenuAction.RequestUpdatePassword("newpass", "newpass"))
        assertNull(result.asyncOp)
    }

    @Test
    fun `RequestSignOut sets loading and produces async op`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.RequestSignOut)
        assertTrue(result.state.isLoading)
        assertEquals(MenuAsyncOp.SignOut, result.asyncOp)
    }

    @Test
    fun `RequestSignOut while loading is rejected`() {
        val result = reducer.reduce(loadingState, MenuAction.RequestSignOut)
        assertNull(result.asyncOp)
    }

    @Test
    fun `validation errors do not mutate state`() {
        val state = MenuState(isLoading = false, authState = AuthState.Authenticated(authenticatedUser))
        val result = reducer.reduce(state, MenuAction.RequestSignInWithEmail("bad", "pass"))
        assertEquals(state, result.state)
    }

    // endregion

    // region Auth results

    @Test
    fun `GoogleSignInSuccess clears loading, emits dismiss, analytics, message`() {
        val result = reducer.reduce(loadingState, MenuAction.AuthResult.GoogleSignInSuccess)
        assertFalse(result.state.isLoading)
        assertTrue(result.sideEffects.any { it is MenuEffect.DismissDialog })
        assertTrue(result.sideEffects.any { it is MenuEffect.LogAnalytics })
        assertTrue(result.sideEffects.any { it is MenuEffect.ShowMessage })
    }

    @Test
    fun `GoogleSignInFailure clears loading and shows error message`() {
        val result = reducer.reduce(loadingState, MenuAction.AuthResult.GoogleSignInFailure("timeout"))
        assertFalse(result.state.isLoading)
        val msg = result.sideEffects.filterIsInstance<MenuEffect.ShowMessage>().single()
        assertTrue(msg.message.contains("timeout"))
        assertFalse(result.sideEffects.any { it is MenuEffect.DismissDialog })
    }

    @Test
    fun `EmailSignInSuccess clears loading, emits dismiss, analytics, message`() {
        val result = reducer.reduce(loadingState, MenuAction.AuthResult.EmailSignInSuccess)
        assertFalse(result.state.isLoading)
        assertTrue(result.sideEffects.any { it is MenuEffect.DismissDialog })
        val analytics = result.sideEffects.filterIsInstance<MenuEffect.LogAnalytics>().single()
        assertTrue(analytics.params.values.contains("email"))
    }

    @Test
    fun `EmailSignInFailure clears loading and updates dialog with error`() {
        val result = reducer.reduce(loadingState, MenuAction.AuthResult.EmailSignInFailure("bad creds"))
        assertFalse(result.state.isLoading)
        val dialog = (result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single().dialog) as MenuDialogState.EmailAuth
        assertEquals(EmailAuthMode.SIGN_IN, dialog.mode)
        assertEquals("bad creds", dialog.errorMessage)
    }

    @Test
    fun `EmailSignUpSuccess clears loading, updates dialog to SIGN_IN mode with success message, logs analytics`() {
        val result = reducer.reduce(loadingState, MenuAction.AuthResult.EmailSignUpSuccess)
        assertFalse(result.state.isLoading)
        val dialog = (result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single().dialog) as MenuDialogState.EmailAuth
        assertEquals(EmailAuthMode.SIGN_IN, dialog.mode)
        assertTrue(dialog.successMessage!!.contains("check your email"))
        assertTrue(result.sideEffects.any { it is MenuEffect.LogAnalytics })
    }

    @Test
    fun `EmailSignUpFailure clears loading and updates dialog with error`() {
        val result = reducer.reduce(loadingState, MenuAction.AuthResult.EmailSignUpFailure("exists"))
        val dialog = (result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single().dialog) as MenuDialogState.EmailAuth
        assertEquals(EmailAuthMode.SIGN_UP, dialog.mode)
        assertEquals("exists", dialog.errorMessage)
    }

    @Test
    fun `ResetPasswordOtpSent transitions dialog to VERIFY_OTP mode`() {
        val result = reducer.reduce(loadingState, MenuAction.AuthResult.ResetPasswordOtpSent)
        assertFalse(result.state.isLoading)
        val dialog = (result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single().dialog) as MenuDialogState.EmailAuth
        assertEquals(EmailAuthMode.VERIFY_OTP, dialog.mode)
        assertTrue(dialog.successMessage!!.contains("sent"))
    }

    @Test
    fun `ResetPasswordSendFailed shows error in FORGOT_PASSWORD mode`() {
        val result = reducer.reduce(loadingState, MenuAction.AuthResult.ResetPasswordSendFailed("not found"))
        val dialog = (result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single().dialog) as MenuDialogState.EmailAuth
        assertEquals(EmailAuthMode.FORGOT_PASSWORD, dialog.mode)
        assertEquals("not found", dialog.errorMessage)
    }

    @Test
    fun `OtpVerified transitions dialog to RESET_PASSWORD mode`() {
        val result = reducer.reduce(loadingState, MenuAction.AuthResult.OtpVerified)
        val dialog = (result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single().dialog) as MenuDialogState.EmailAuth
        assertEquals(EmailAuthMode.RESET_PASSWORD, dialog.mode)
        assertTrue(dialog.successMessage!!.contains("verified"))
    }

    @Test
    fun `OtpVerificationFailed shows error in VERIFY_OTP mode`() {
        val result = reducer.reduce(loadingState, MenuAction.AuthResult.OtpVerificationFailed("wrong code"))
        val dialog = (result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single().dialog) as MenuDialogState.EmailAuth
        assertEquals(EmailAuthMode.VERIFY_OTP, dialog.mode)
        assertEquals("wrong code", dialog.errorMessage)
    }

    @Test
    fun `PasswordResetCompleted transitions dialog to SIGN_IN with success`() {
        val result = reducer.reduce(loadingState, MenuAction.AuthResult.PasswordResetCompleted)
        val dialog = (result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single().dialog) as MenuDialogState.EmailAuth
        assertEquals(EmailAuthMode.SIGN_IN, dialog.mode)
        assertTrue(dialog.successMessage!!.contains("reset successfully"))
    }

    @Test
    fun `PasswordResetFailed shows error in RESET_PASSWORD mode`() {
        val result = reducer.reduce(loadingState, MenuAction.AuthResult.PasswordResetFailed("weak"))
        val dialog = (result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single().dialog) as MenuDialogState.EmailAuth
        assertEquals(EmailAuthMode.RESET_PASSWORD, dialog.mode)
    }

    @Test
    fun `PasswordUpdated clears loading, dismisses dialog, shows message`() {
        val result = reducer.reduce(loadingState, MenuAction.AuthResult.PasswordUpdated)
        assertFalse(result.state.isLoading)
        assertTrue(result.sideEffects.any { it is MenuEffect.DismissDialog })
        val msg = result.sideEffects.filterIsInstance<MenuEffect.ShowMessage>().single()
        assertTrue(msg.message.contains("updated"))
    }

    @Test
    fun `PasswordUpdateFailed shows error in UpdatePassword dialog`() {
        val result = reducer.reduce(loadingState, MenuAction.AuthResult.PasswordUpdateFailed("too weak"))
        val dialog = (result.sideEffects.filterIsInstance<MenuEffect.UpdateDialog>().single().dialog) as MenuDialogState.UpdatePassword
        assertEquals("too weak", dialog.errorMessage)
    }

    @Test
    fun `SignOutSuccess clears loading, dismisses, logs analytics, shows message`() {
        val result = reducer.reduce(loadingState, MenuAction.AuthResult.SignOutSuccess)
        assertFalse(result.state.isLoading)
        assertTrue(result.sideEffects.any { it is MenuEffect.DismissDialog })
        assertTrue(result.sideEffects.any { it is MenuEffect.LogAnalytics })
        assertTrue(result.sideEffects.any { it is MenuEffect.ShowMessage })
    }

    @Test
    fun `SignOutFailure clears loading and shows error without dismiss`() {
        val result = reducer.reduce(loadingState, MenuAction.AuthResult.SignOutFailure("network"))
        assertFalse(result.state.isLoading)
        val msg = result.sideEffects.filterIsInstance<MenuEffect.ShowMessage>().single()
        assertTrue(msg.message.contains("network"))
        assertFalse(result.sideEffects.any { it is MenuEffect.DismissDialog })
    }

    // endregion

    // region OnAuthAction

    @Test
    fun `OnAuthAction for guest emits enqueue Auth dialog`() {
        val result = reducer.reduce(MenuState.initial, MenuAction.OnAuthAction)
        val enqueue = result.sideEffects.filterIsInstance<MenuEffect.EnqueueDialog>().single()
        assertEquals(MenuDialogState.Auth, enqueue.dialog)
    }

    @Test
    fun `OnAuthAction for authenticated emits enqueue SignOutConfirm`() {
        val result = reducer.reduce(authenticatedState, MenuAction.OnAuthAction)
        val enqueue = result.sideEffects.filterIsInstance<MenuEffect.EnqueueDialog>().single()
        assertTrue(enqueue.dialog is MenuDialogState.SignOutConfirm)
    }

    @Test
    fun `OnAuthAction for authenticated with email provider passes flag`() {
        val emailUser = authenticatedUser.copy(hasEmailProvider = true)
        val state = MenuState(authState = AuthState.Authenticated(emailUser))
        val result = reducer.reduce(state, MenuAction.OnAuthAction)
        val dialog = result.sideEffects.filterIsInstance<MenuEffect.EnqueueDialog>().single().dialog as MenuDialogState.SignOutConfirm
        assertTrue(dialog.isAuthEmailProvider)
    }

    // endregion

    // region External data sync

    @Test
    fun `ExternalDataUpdated updates authState and userProfile`() {
        val newAuth = AuthState.Authenticated(authenticatedUser)
        val newProfile = com.creative.aiquiz.domain.manage.user.UserProfile.createDefault()
        val result = reducer.reduce(MenuState.initial, MenuAction.ExternalDataUpdated(newAuth, newProfile))
        assertEquals(newAuth, result.state.authState)
        assertEquals(newProfile, result.state.userProfile)
        assertNull(result.asyncOp)
        assertTrue(result.sideEffects.isEmpty())
    }

    @Test
    fun `ExternalDataUpdated does not affect loading state`() {
        val result = reducer.reduce(loadingState, MenuAction.ExternalDataUpdated(AuthState.Guest, com.creative.aiquiz.domain.manage.user.UserProfile.createDefault()))
        assertTrue(result.state.isLoading)
    }

    // endregion
}
