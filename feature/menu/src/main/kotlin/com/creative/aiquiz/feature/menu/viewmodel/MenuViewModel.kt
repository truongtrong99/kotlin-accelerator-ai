package com.creative.aiquiz.feature.menu.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.creative.aiquiz.data.repo.audio.AudioManager
import com.creative.aiquiz.data.repo.audio.AudioType
import com.creative.aiquiz.data.service.analytics.AnalyticsEvent
import com.creative.aiquiz.data.service.analytics.AnalyticsManager
import com.creative.aiquiz.data.service.auth.AuthState
import com.creative.aiquiz.domain.usecase.auth.EmailCredentials
import com.creative.aiquiz.domain.usecase.auth.RecoveryOtpCredentials
import com.creative.aiquiz.domain.usecase.auth.ResetPasswordUseCase
import com.creative.aiquiz.domain.usecase.auth.SignInWithEmailUseCase
import com.creative.aiquiz.domain.usecase.auth.UpdatePasswordUseCase
import com.creative.aiquiz.domain.usecase.auth.VerifyRecoveryOtpUseCase
import com.creative.aiquiz.domain.usecase.auth.mapAuthError
import com.creative.aiquiz.domain.usecase.auth.SignInWithGoogleUseCase
import com.creative.aiquiz.domain.usecase.auth.SignOutUseCase
import com.creative.aiquiz.domain.usecase.auth.SignUpWithEmailUseCase
import com.creative.aiquiz.ui.component.auth.EmailAuthMode
import com.creative.aiquiz.domain.usecase.profile.ObserveUserProfileUseCase
import com.creative.aiquiz.domain.usecase.profile.SyncUserProfileUseCase
import com.creative.aiquiz.domain.usecase.state.ObserveAuthStateUseCase
import com.creative.aiquiz.feature.menu.screen.MenuAuthStatus
import com.creative.aiquiz.feature.menu.screen.MenuDialogState
import com.creative.aiquiz.feature.menu.screen.MenuUiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber

class MenuViewModel(
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase,
    private val signInWithEmailUseCase: SignInWithEmailUseCase,
    private val signUpWithEmailUseCase: SignUpWithEmailUseCase,
    private val resetPasswordUseCase: ResetPasswordUseCase,
    private val verifyRecoveryOtpUseCase: VerifyRecoveryOtpUseCase,
    private val updatePasswordUseCase: UpdatePasswordUseCase,
    private val signOutUseCase: SignOutUseCase,
    observeUserProfileUseCase: ObserveUserProfileUseCase,
    observeAuthStateUseCase: ObserveAuthStateUseCase,
    private val syncUserProfileUseCase: SyncUserProfileUseCase,
    private val audioManager: AudioManager,
    private val analyticsManager: AnalyticsManager
) : ViewModel(), IMenuViewModel {

    companion object {
        private const val TAG = "MenuViewModel"
    }

    init {
        viewModelScope.launch {
            observeAuthStateUseCase(Unit).collect {
                if (it is AuthState.Authenticated) {
                    Timber.tag(TAG).d("init: Authenticated - syncing user profile")
                    syncUserProfileUseCase(Unit)
                }
            }
        }
    }

    private val _isLoading = MutableStateFlow(false)
    private val _dialogState = MutableStateFlow<MenuDialogState>(MenuDialogState.None)
    private val _menuUiEvents = MutableSharedFlow<MenuUiEvent>()

    private val _isEmailAuthenticated = observeAuthStateUseCase(Unit).map { authState ->
        authState is AuthState.Authenticated && authState.user.hasEmailProvider
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    override val menuUiState: StateFlow<MenuUiState> = combine(
        observeUserProfileUseCase(Unit),
        observeAuthStateUseCase(Unit),
        _isLoading,
        _dialogState,
        _isEmailAuthenticated
    ) { profile, auth, loading, dialogState, isEmailAuth ->
        Timber.tag(TAG).d("menuUiState: Combining state - profile: $profile, auth: $auth, loading: $loading, dialogState: $dialogState")
        MenuUiState(
            userProfile = profile,
            authStatus = auth.toMenuAuthStatus(),
            isEmailAuthenticated = isEmailAuth,
            dialogState = dialogState,
            isLoading = loading,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MenuUiState.empty)

    override val menuUiEvents: SharedFlow<MenuUiEvent> = _menuUiEvents.asSharedFlow()

    override fun startNewGame() = withButtonClick {
        _menuUiEvents.emit(MenuUiEvent.NavigateToGame)
    }

    override fun navigateToSettings() = withButtonClick {
        _menuUiEvents.emit(MenuUiEvent.NavigateToSettings)
    }

    override fun navigateToLeaderboard() = withButtonClick {
        _menuUiEvents.emit(MenuUiEvent.NavigateToLeaderboard)
    }

    override fun signIn(context: Context) = viewModelScope.launch {
        _isLoading.value = true
        try {
            audioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick)
            signInWithGoogleUseCase(context).fold(
                {
                    Timber.tag(TAG).d("signIn: Successfully signed in and synced profile")
                    analyticsManager.logEvent(
                        AnalyticsEvent.SIGN_IN,
                        mapOf(AnalyticsEvent.Param.AUTH_PROVIDER to "google")
                    )
                    dismissDialog()
                    _menuUiEvents.emit(MenuUiEvent.Message("Signed in successfully"))
                },
                { e ->
                    Timber.tag(TAG).e(e, "signIn: Sign-in or sync failed")
                    _menuUiEvents.emit(MenuUiEvent.Message("Sign in failed: ${e.message}"))
                }
            )
        } finally {
            _isLoading.value = false
        }
    }

    override fun signOut() = viewModelScope.launch {
        _isLoading.value = true
        try {
            audioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick)
            runCatching {
                Timber.tag(TAG).d("signOut: User signing out")
                signOutUseCase(Unit)
            }.fold(
                {
                    Timber.tag(TAG).d("signOut: Successfully signed out and reset profile")
                    analyticsManager.logEvent(AnalyticsEvent.SIGN_OUT)
                    _menuUiEvents.emit(MenuUiEvent.Message("Signed out successfully"))
                    dismissDialog()
                },
                { e ->
                    Timber.tag(TAG).e(e, "signOut: Sign-out failed")
                    _menuUiEvents.emit(MenuUiEvent.Message("Sign out failed: ${e.message}"))
                }
            )
        } finally {
            _isLoading.value = false
        }
    }

    override fun showAuthDialog() {
        _dialogState.value = MenuDialogState.Auth
    }

    override fun dismissAuthDialog() = dismissDialog()

    override fun showSignOutConfirmDialog() {
        _dialogState.value = MenuDialogState.SignOutConfirm
    }

    override fun dismissSignOutConfirmDialog() = dismissDialog()

    override fun showEmailAuthDialog() {
        _dialogState.value = MenuDialogState.EmailAuth()
    }

    override fun signInWithEmail(email: String, password: String) = viewModelScope.launch {
        if (email.isBlank() || password.isBlank()) {
            _dialogState.value = MenuDialogState.EmailAuth(
                mode = EmailAuthMode.SIGN_IN,
                errorMessage = "Please fill in all fields"
            )
            return@launch
        }
        if (!email.contains("@")) {
            _dialogState.value = MenuDialogState.EmailAuth(
                mode = EmailAuthMode.SIGN_IN,
                errorMessage = "Please enter a valid email"
            )
            return@launch
        }
        _isLoading.value = true
        try {
            audioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick)
            signInWithEmailUseCase(EmailCredentials(email, password)).fold(
                {
                    Timber.tag(TAG).d("signInWithEmail: Successfully signed in")
                    analyticsManager.logEvent(
                        AnalyticsEvent.SIGN_IN,
                        mapOf(AnalyticsEvent.Param.AUTH_PROVIDER to "email")
                    )
                    dismissDialog()
                    _menuUiEvents.emit(MenuUiEvent.Message("Signed in successfully"))
                },
                { e ->
                    Timber.tag(TAG).e(e, "signInWithEmail: Sign-in failed")
                    _dialogState.value = MenuDialogState.EmailAuth(
                        mode = EmailAuthMode.SIGN_IN,
                        errorMessage = mapAuthError(e)
                    )
                }
            )
        } finally {
            _isLoading.value = false
        }
    }

    override fun signUpWithEmail(email: String, password: String, confirmPassword: String) = viewModelScope.launch {
        if (email.isBlank() || password.isBlank()) {
            _dialogState.value = MenuDialogState.EmailAuth(
                mode = EmailAuthMode.SIGN_UP,
                errorMessage = "Please fill in all fields"
            )
            return@launch
        }
        if (!email.contains("@")) {
            _dialogState.value = MenuDialogState.EmailAuth(
                mode = EmailAuthMode.SIGN_UP,
                errorMessage = "Please enter a valid email"
            )
            return@launch
        }
        if (password.length < 6) {
            _dialogState.value = MenuDialogState.EmailAuth(
                mode = EmailAuthMode.SIGN_UP,
                errorMessage = "Password must be at least 6 characters"
            )
            return@launch
        }
        if (password != confirmPassword) {
            _dialogState.value = MenuDialogState.EmailAuth(
                mode = EmailAuthMode.SIGN_UP,
                errorMessage = "Passwords do not match"
            )
            return@launch
        }
        _isLoading.value = true
        try {
            audioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick)
            signUpWithEmailUseCase(EmailCredentials(email, password)).fold(
                {
                    Timber.tag(TAG).d("signUpWithEmail: Successfully signed up")
                    analyticsManager.logEvent(
                        AnalyticsEvent.SIGN_UP,
                        mapOf(AnalyticsEvent.Param.AUTH_PROVIDER to "email")
                    )
                    _dialogState.value = MenuDialogState.EmailAuth(
                        mode = EmailAuthMode.SIGN_IN,
                        successMessage = "Account created! Please check your email to verify, then sign in."
                    )
                },
                { e ->
                    Timber.tag(TAG).e(e, "signUpWithEmail: Sign-up failed")
                    _dialogState.value = MenuDialogState.EmailAuth(
                        mode = EmailAuthMode.SIGN_UP,
                        errorMessage = mapAuthError(e)
                    )
                }
            )
        } finally {
            _isLoading.value = false
        }
    }

    override fun resetPassword(email: String) = viewModelScope.launch {
        if (email.isBlank()) {
            _dialogState.value = MenuDialogState.EmailAuth(
                mode = EmailAuthMode.FORGOT_PASSWORD,
                errorMessage = "Please enter your email"
            )
            return@launch
        }
        if (!email.contains("@")) {
            _dialogState.value = MenuDialogState.EmailAuth(
                mode = EmailAuthMode.FORGOT_PASSWORD,
                errorMessage = "Please enter a valid email"
            )
            return@launch
        }
        _isLoading.value = true
        try {
            audioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick)
            resetPasswordUseCase(email).fold(
                {
                    Timber.tag(TAG).d("resetPassword: OTP sent to email")
                    _dialogState.value = MenuDialogState.EmailAuth(
                        mode = EmailAuthMode.VERIFY_OTP,
                        successMessage = "Verification code sent to your email",

                    )
                },
                { e ->
                    Timber.tag(TAG).e(e, "resetPassword: Reset failed")
                    _dialogState.value = MenuDialogState.EmailAuth(
                        mode = EmailAuthMode.FORGOT_PASSWORD,
                        errorMessage = mapAuthError(e)
                    )
                }
            )
        } finally {
            _isLoading.value = false
        }
    }

    override fun verifyRecoveryOtp(email: String, token: String) = viewModelScope.launch {
        if (token.isBlank()) {
            _dialogState.value = MenuDialogState.EmailAuth(
                mode = EmailAuthMode.VERIFY_OTP,
                errorMessage = "Please enter the verification code",

            )
            return@launch
        }
        _isLoading.value = true
        try {
            audioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick)
            verifyRecoveryOtpUseCase(RecoveryOtpCredentials(email, token)).fold(
                {
                    Timber.tag(TAG).d("verifyRecoveryOtp: OTP verified")
                    _dialogState.value = MenuDialogState.EmailAuth(
                        mode = EmailAuthMode.RESET_PASSWORD,
                        successMessage = "Code verified! Set your new password",

                    )
                },
                { e ->
                    Timber.tag(TAG).e(e, "verifyRecoveryOtp: Verification failed")
                    _dialogState.value = MenuDialogState.EmailAuth(
                        mode = EmailAuthMode.VERIFY_OTP,
                        errorMessage = mapAuthError(e),

                    )
                }
            )
        } finally {
            _isLoading.value = false
        }
    }

    override fun resetPasswordAfterOtp(email: String, newPassword: String, confirmPassword: String) = viewModelScope.launch {
        if (newPassword.isBlank()) {
            _dialogState.value = MenuDialogState.EmailAuth(
                mode = EmailAuthMode.RESET_PASSWORD,
                errorMessage = "Please enter a new password",

            )
            return@launch
        }
        if (newPassword.length < 6) {
            _dialogState.value = MenuDialogState.EmailAuth(
                mode = EmailAuthMode.RESET_PASSWORD,
                errorMessage = "Password must be at least 6 characters",

            )
            return@launch
        }
        if (newPassword != confirmPassword) {
            _dialogState.value = MenuDialogState.EmailAuth(
                mode = EmailAuthMode.RESET_PASSWORD,
                errorMessage = "Passwords do not match",

            )
            return@launch
        }
        _isLoading.value = true
        try {
            audioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick)
            updatePasswordUseCase(newPassword).fold(
                {
                    Timber.tag(TAG).d("resetPasswordAfterOtp: Password updated")
                    _dialogState.value = MenuDialogState.EmailAuth(
                        mode = EmailAuthMode.SIGN_IN,
                        successMessage = "Password reset successfully! Please sign in."
                    )
                },
                { e ->
                    Timber.tag(TAG).e(e, "resetPasswordAfterOtp: Update failed")
                    _dialogState.value = MenuDialogState.EmailAuth(
                        mode = EmailAuthMode.RESET_PASSWORD,
                        errorMessage = mapAuthError(e),

                    )
                }
            )
        } finally {
            _isLoading.value = false
        }
    }

    override fun changeEmailAuthMode(mode: EmailAuthMode) {
        _dialogState.value = MenuDialogState.EmailAuth(mode = mode)
    }

    override fun dismissEmailAuthDialog() = dismissDialog()

    // ============================================================
    // Update Password
    // ============================================================

    override fun showUpdatePasswordDialog() {
        _dialogState.value = MenuDialogState.UpdatePassword()
    }

    override fun dismissUpdatePasswordDialog() {
        dismissDialog()
    }

    override fun updatePassword(newPassword: String, confirmPassword: String) = viewModelScope.launch {
        if (newPassword != confirmPassword) {
            _dialogState.value = MenuDialogState.UpdatePassword(errorMessage = "Passwords do not match")
            return@launch
        }
        if (newPassword.length < 6) {
            _dialogState.value = MenuDialogState.UpdatePassword(errorMessage = "Password must be at least 6 characters")
            return@launch
        }
        _isLoading.value = true
        try {
            audioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick)
            updatePasswordUseCase(newPassword).fold(
                {
                    Timber.tag(TAG).d("updatePassword: Password updated")
                    dismissUpdatePasswordDialog()
                    _menuUiEvents.emit(MenuUiEvent.Message("Password updated successfully"))
                },
                { e ->
                    Timber.tag(TAG).e(e, "updatePassword: Update failed")
                    _dialogState.value = MenuDialogState.UpdatePassword(errorMessage = mapAuthError(e))
                }
            )
        } finally {
            _isLoading.value = false
        }
    }

    private fun dismissDialog() {
        _dialogState.value = MenuDialogState.None
    }

    private inline fun withButtonClick(crossinline block: suspend () -> Unit) = viewModelScope.launch {
        audioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick)
        block()
    }
}

private fun AuthState.toMenuAuthStatus(): MenuAuthStatus = when (this) {
    is AuthState.Guest -> MenuAuthStatus.GUEST
    is AuthState.Authenticated -> MenuAuthStatus.AUTHENTICATED
}
