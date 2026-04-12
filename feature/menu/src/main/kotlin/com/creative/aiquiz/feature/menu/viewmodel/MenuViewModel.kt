package com.creative.aiquiz.feature.menu.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.creative.aiquiz.core.util.toMoneyDisplay
import com.creative.aiquiz.data.repo.audio.AudioManager
import com.creative.aiquiz.data.repo.audio.AudioType
import com.creative.aiquiz.data.service.analytics.AnalyticsEvent
import com.creative.aiquiz.data.service.analytics.AnalyticsManager
import com.creative.aiquiz.data.service.auth.AuthService
import com.creative.aiquiz.data.service.auth.AuthState
import com.creative.aiquiz.domain.manage.user.UserProfile
import com.creative.aiquiz.domain.manage.user.UserProfileManager
import com.creative.aiquiz.domain.usecase.auth.EmailCredentials
import com.creative.aiquiz.domain.usecase.auth.RecoveryOtpCredentials
import com.creative.aiquiz.domain.usecase.auth.ResetPasswordUseCase
import com.creative.aiquiz.domain.usecase.auth.SignInWithEmailUseCase
import com.creative.aiquiz.domain.usecase.auth.SignInWithGoogleUseCase
import com.creative.aiquiz.domain.usecase.auth.SignOutUseCase
import com.creative.aiquiz.domain.usecase.auth.SignUpWithEmailUseCase
import com.creative.aiquiz.domain.usecase.auth.UpdatePasswordUseCase
import com.creative.aiquiz.domain.usecase.auth.VerifyRecoveryOtpUseCase
import com.creative.aiquiz.domain.usecase.auth.mapAuthError
import com.creative.aiquiz.feature.menu.screen.MenuContentUiState
import com.creative.aiquiz.feature.menu.screen.MenuDialogState
import com.creative.aiquiz.feature.menu.viewmodel.delegate.MenuDialogQueueController
import com.creative.aiquiz.ui.component.auth.EmailAuthMode
import com.creative.aiquiz.ui.component.menu.MenuUserPanelUiState
import com.creative.aiquiz.ui.component.menu.TotalEarnedRewardUiState
import com.creative.aiquiz.ui.component.menu.TotalGamePlayedUiState
import com.creative.aiquiz.ui.component.menu.UserProfileTier
import com.creative.aiquiz.ui.component.menu.UserProfileUiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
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
    userProfileManager: UserProfileManager,
    authService: AuthService,
    private val audioManager: AudioManager,
    private val analyticsManager: AnalyticsManager,
) : ViewModel(), IMenuViewModel {

    companion object {
        private const val TAG = "MenuViewModel"
        private val EMAIL_PATTERN = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }

    private val dialogController = MenuDialogQueueController()

    private val bizDataFlow = combine(
        userProfileManager.userProfile,
        authService.authState,
    ) { profile, auth ->
        MenuBizData(authState = auth, userProfile = profile)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MenuBizData())

    private val _isMenuLoading = MutableStateFlow(false)

    private val _menuUiEvents = MutableSharedFlow<MenuUiEvent>()
    override val menuUiEvents: SharedFlow<MenuUiEvent> = _menuUiEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            audioManager.startBackgroundMusic(AudioType.BackgroundMusic.MenuMusic)
        }
    }

    override val contentState: StateFlow<MenuContentUiState> = combine(
        bizDataFlow, _isMenuLoading
    ) { biz, isLoading ->
        MenuContentUiState(
            userPanelUiState = biz.userProfile.toMenuUserPanelUiState(),
            isLoading = isLoading,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MenuContentUiState.empty)

    override val dialogState: StateFlow<MenuDialogState> = dialogController.queue.map { queue ->
        queue.firstOrNull() ?: MenuDialogState.None
    }.distinctUntilChanged().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), MenuDialogState.None
    )

    override fun startNewGame() = withButtonClick {
        startGameWithCategory(null)
    }

    override fun startGameWithCategory(category: String?) {
        viewModelScope.launch {
            dismissCurrentDialog()
            _menuUiEvents.emit(MenuUiEvent.NavigateToGame(category = category, isPractice = false))
        }
    }

    override fun startPracticeWithCategory(category: String?) {
        viewModelScope.launch {
            dismissCurrentDialog()
            _menuUiEvents.emit(MenuUiEvent.NavigateToGame(category = category, isPractice = true))
        }
    }

    override fun navigateToSettings() = withButtonClick {
        enqueueDialog(MenuDialogState.Settings)
    }

    override fun navigateToLeaderboard() = withButtonClick {
        enqueueDialog(MenuDialogState.Leaderboard)
    }

    override fun signIn(context: Context) = viewModelScope.launch {
        setAuthLoading(true)
        try {
            audioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick)
            signInWithGoogleUseCase(context).fold(
                {
                    Timber.tag(TAG).d("signIn: Successfully signed in and synced profile")
                    analyticsManager.logEvent(
                        AnalyticsEvent.SIGN_IN,
                        mapOf(AnalyticsEvent.Param.AUTH_PROVIDER to "google")
                    )
                    dismissCurrentDialog()
                    _menuUiEvents.emit(MenuUiEvent.Message("Signed in successfully"))
                },
                { e ->
                    Timber.tag(TAG).e(e, "signIn: Sign-in or sync failed")
                    _menuUiEvents.emit(MenuUiEvent.Message("Sign in failed: ${e.message}"))
                }
            )
        } finally {
            setAuthLoading(false)
        }
    }

    override fun signOut() = viewModelScope.launch {
        setAuthLoading(true)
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
                    dismissCurrentDialog()
                },
                { e ->
                    Timber.tag(TAG).e(e, "signOut: Sign-out failed")
                    _menuUiEvents.emit(MenuUiEvent.Message("Sign out failed: ${e.message}"))
                }
            )
        } finally {
            setAuthLoading(false)
        }
    }

    override fun onAuthAction() {
        when (bizDataFlow.value.authState) {
            is AuthState.Guest -> showAuthDialog()
            is AuthState.Authenticated -> showSignOutConfirmDialog()
        }
    }

    override fun signInWithEmail(email: String, password: String) = viewModelScope.launch {
        if (!isValidEmail(email)) {
            updateCurrentDialog(
                MenuDialogState.EmailAuth(
                    mode = EmailAuthMode.SIGN_IN, errorMessage = "Please enter a valid email"
                )
            )
            return@launch
        }
        if (password.isBlank()) {
            updateCurrentDialog(
                MenuDialogState.EmailAuth(
                    mode = EmailAuthMode.SIGN_IN, errorMessage = "Please enter your password"
                )
            )
            return@launch
        }
        setAuthLoading(true)
        try {
            audioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick)
            signInWithEmailUseCase(EmailCredentials(email, password)).fold(
                {
                    Timber.tag(TAG).d("signInWithEmail: Successfully signed in")
                    analyticsManager.logEvent(
                        AnalyticsEvent.SIGN_IN,
                        mapOf(AnalyticsEvent.Param.AUTH_PROVIDER to "email")
                    )
                    dismissCurrentDialog()
                    _menuUiEvents.emit(MenuUiEvent.Message("Signed in successfully"))
                },
                { e ->
                    Timber.tag(TAG).e(e, "signInWithEmail: Sign-in failed")
                    updateCurrentDialog(
                        MenuDialogState.EmailAuth(
                            mode = EmailAuthMode.SIGN_IN, errorMessage = mapAuthError(e)
                        )
                    )
                }
            )
        } finally {
            setAuthLoading(false)
        }
    }

    override fun signUpWithEmail(email: String, password: String, confirmPassword: String) = viewModelScope.launch {
        if (!isValidEmail(email)) {
            updateCurrentDialog(
                MenuDialogState.EmailAuth(
                    mode = EmailAuthMode.SIGN_UP, errorMessage = "Please enter a valid email"
                )
            )
            return@launch
        }
        if (password.isBlank()) {
            updateCurrentDialog(
                MenuDialogState.EmailAuth(
                    mode = EmailAuthMode.SIGN_UP, errorMessage = "Please enter your password"
                )
            )
            return@launch
        }
        if (password.length < 6) {
            updateCurrentDialog(
                MenuDialogState.EmailAuth(
                    mode = EmailAuthMode.SIGN_UP, errorMessage = "Password must be at least 6 characters"
                )
            )
            return@launch
        }
        if (password != confirmPassword) {
            updateCurrentDialog(
                MenuDialogState.EmailAuth(
                    mode = EmailAuthMode.SIGN_UP, errorMessage = "Passwords do not match"
                )
            )
            return@launch
        }
        setAuthLoading(true)
        try {
            audioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick)
            signUpWithEmailUseCase(EmailCredentials(email, password)).fold(
                {
                    Timber.tag(TAG).d("signUpWithEmail: Successfully signed up")
                    analyticsManager.logEvent(
                        AnalyticsEvent.SIGN_UP,
                        mapOf(AnalyticsEvent.Param.AUTH_PROVIDER to "email")
                    )
                    updateCurrentDialog(
                        MenuDialogState.EmailAuth(
                            mode = EmailAuthMode.SIGN_IN,
                            successMessage = "Account created! Please check your email to verify, then sign in."
                        )
                    )
                },
                { e ->
                    Timber.tag(TAG).e(e, "signUpWithEmail: Sign-up failed")
                    updateCurrentDialog(
                        MenuDialogState.EmailAuth(
                            mode = EmailAuthMode.SIGN_UP, errorMessage = mapAuthError(e)
                        )
                    )
                }
            )
        } finally {
            setAuthLoading(false)
        }
    }

    override fun resetPassword(email: String) = viewModelScope.launch {
        if (!isValidEmail(email)) {
            updateCurrentDialog(
                MenuDialogState.EmailAuth(
                    mode = EmailAuthMode.FORGOT_PASSWORD, errorMessage = "Please enter a valid email"
                )
            )
            return@launch
        }
        setAuthLoading(true)
        try {
            audioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick)
            resetPasswordUseCase(email).fold(
                {
                    Timber.tag(TAG).d("resetPassword: OTP sent to email")
                    updateCurrentDialog(
                        MenuDialogState.EmailAuth(
                            mode = EmailAuthMode.VERIFY_OTP,
                            successMessage = "Verification code sent to your email"
                        )
                    )
                },
                { e ->
                    Timber.tag(TAG).e(e, "resetPassword: Reset failed")
                    updateCurrentDialog(
                        MenuDialogState.EmailAuth(
                            mode = EmailAuthMode.FORGOT_PASSWORD, errorMessage = mapAuthError(e)
                        )
                    )
                }
            )
        } finally {
            setAuthLoading(false)
        }
    }

    override fun verifyRecoveryOtp(email: String, token: String) = viewModelScope.launch {
        if (token.isBlank()) {
            updateCurrentDialog(
                MenuDialogState.EmailAuth(
                    mode = EmailAuthMode.VERIFY_OTP, errorMessage = "Please enter the verification code"
                )
            )
            return@launch
        }
        setAuthLoading(true)
        try {
            audioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick)
            verifyRecoveryOtpUseCase(RecoveryOtpCredentials(email, token)).fold(
                {
                    Timber.tag(TAG).d("verifyRecoveryOtp: OTP verified")
                    updateCurrentDialog(
                        MenuDialogState.EmailAuth(
                            mode = EmailAuthMode.RESET_PASSWORD,
                            successMessage = "Code verified! Set your new password"
                        )
                    )
                },
                { e ->
                    Timber.tag(TAG).e(e, "verifyRecoveryOtp: Verification failed")
                    updateCurrentDialog(
                        MenuDialogState.EmailAuth(
                            mode = EmailAuthMode.VERIFY_OTP, errorMessage = mapAuthError(e)
                        )
                    )
                }
            )
        } finally {
            setAuthLoading(false)
        }
    }

    override fun resetPasswordAfterOtp(email: String, newPassword: String, confirmPassword: String) = viewModelScope.launch {
        if (newPassword.isBlank()) {
            updateCurrentDialog(
                MenuDialogState.EmailAuth(
                    mode = EmailAuthMode.RESET_PASSWORD, errorMessage = "Please enter a new password"
                )
            )
            return@launch
        }
        if (newPassword.length < 6) {
            updateCurrentDialog(
                MenuDialogState.EmailAuth(
                    mode = EmailAuthMode.RESET_PASSWORD, errorMessage = "Password must be at least 6 characters"
                )
            )
            return@launch
        }
        if (newPassword != confirmPassword) {
            updateCurrentDialog(
                MenuDialogState.EmailAuth(
                    mode = EmailAuthMode.RESET_PASSWORD, errorMessage = "Passwords do not match"
                )
            )
            return@launch
        }
        setAuthLoading(true)
        try {
            audioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick)
            updatePasswordUseCase(newPassword).fold(
                {
                    Timber.tag(TAG).d("resetPasswordAfterOtp: Password updated")
                    updateCurrentDialog(
                        MenuDialogState.EmailAuth(
                            mode = EmailAuthMode.SIGN_IN,
                            successMessage = "Password reset successfully! Please sign in."
                        )
                    )
                },
                { e ->
                    Timber.tag(TAG).e(e, "resetPasswordAfterOtp: Update failed")
                    updateCurrentDialog(
                        MenuDialogState.EmailAuth(
                            mode = EmailAuthMode.RESET_PASSWORD, errorMessage = mapAuthError(e)
                        )
                    )
                }
            )
        } finally {
            setAuthLoading(false)
        }
    }

    override fun updatePassword(newPassword: String, confirmPassword: String) = viewModelScope.launch {
        if (newPassword != confirmPassword) {
            updateCurrentDialog(MenuDialogState.UpdatePassword(errorMessage = "Passwords do not match"))
            return@launch
        }
        if (newPassword.length < 6) {
            updateCurrentDialog(MenuDialogState.UpdatePassword(errorMessage = "Password must be at least 6 characters"))
            return@launch
        }
        setAuthLoading(true)
        try {
            audioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick)
            updatePasswordUseCase(newPassword).fold(
                {
                    Timber.tag(TAG).d("updatePassword: Password updated")
                    dismissCurrentDialog()
                    _menuUiEvents.emit(MenuUiEvent.Message("Password updated successfully"))
                },
                { e ->
                    Timber.tag(TAG).e(e, "updatePassword: Update failed")
                    updateCurrentDialog(MenuDialogState.UpdatePassword(errorMessage = mapAuthError(e)))
                }
            )
        } finally {
            setAuthLoading(false)
        }
    }

    override fun showAuthDialog() = enqueueDialog(MenuDialogState.Auth)
    override fun showEmailAuthDialog() = enqueueDialog(MenuDialogState.EmailAuth())
    override fun showSignOutConfirmDialog() = enqueueDialog(
        MenuDialogState.SignOutConfirm(
        isAuthEmailProvider = bizDataFlow.value.authState.let {
            it is AuthState.Authenticated && it.user.hasEmailProvider
        }
    ))

    override fun showUpdatePasswordDialog() = enqueueDialog(MenuDialogState.UpdatePassword())
    override fun changeEmailAuthMode(mode: EmailAuthMode) =
        updateCurrentDialog(MenuDialogState.EmailAuth(mode = mode))

    override fun dismissCurrentDialog() = dialogController.dismissCurrent()

    private fun enqueueDialog(dialog: MenuDialogState) = dialogController.enqueue(dialog)
    private fun updateCurrentDialog(dialog: MenuDialogState) = dialogController.updateCurrent(dialog)

    private fun setAuthLoading(loading: Boolean) {
        _isMenuLoading.update { loading }
    }

    private fun isValidEmail(email: String): Boolean =
        email.isNotBlank() && EMAIL_PATTERN.matches(email)

    private inline fun withButtonClick(crossinline block: suspend () -> Unit) = viewModelScope.launch {
        audioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick)
        block()
    }
}

private fun UserProfile.toMenuUserPanelUiState() = MenuUserPanelUiState(
    userProfile = UserProfileUiState(
        name = name,
        level = level,
        avatarUrl = avatarUrl,
        tier = UserProfileTier.MY_PROFILE,
        percentile = percentage,
        totalMoney = totalMoneyWon.toMoneyDisplay(),
        badgeType = rank.badgeType
    ),
    totalReward = TotalEarnedRewardUiState(moneyAmount = totalMoneyWon),
    totalGamesPlayed = TotalGamePlayedUiState(
        gamesPlayed = totalGamesPlayed.toInt(),
        questionCount = totalQuestionCount.toInt(),
    )
)
