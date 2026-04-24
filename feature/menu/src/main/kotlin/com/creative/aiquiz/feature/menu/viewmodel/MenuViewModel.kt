package com.creative.aiquiz.feature.menu.viewmodel

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.creative.aiquiz.core.util.toMoneyDisplay
import com.creative.aiquiz.data.repo.audio.AudioManager
import com.creative.aiquiz.data.repo.audio.AudioType
import com.creative.aiquiz.data.service.analytics.AnalyticsManager
import com.creative.aiquiz.data.service.auth.AuthService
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
import com.creative.aiquiz.feature.menu.viewmodel.handler.MenuAnalyticsSideEffectHandler
import com.creative.aiquiz.feature.menu.viewmodel.handler.MenuAudioSideEffectHandler
import com.creative.aiquiz.feature.menu.viewmodel.handler.MenuDialogSideEffectHandler
import com.creative.aiquiz.feature.menu.viewmodel.handler.MenuNavigationSideEffectHandler
import com.creative.aiquiz.ui.component.auth.EmailAuthMode
import com.creative.aiquiz.ui.component.menu.MenuUserPanelUiState
import com.creative.aiquiz.ui.component.menu.TotalEarnedRewardUiState
import com.creative.aiquiz.ui.component.menu.TotalGamePlayedUiState
import com.creative.aiquiz.ui.component.menu.UserProfileTier
import com.creative.aiquiz.ui.component.menu.UserProfileUiState
import dev.drekt.android.DreStoreViewModel
import dev.drekt.core.SideEffectHandler
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber

class MenuViewModel(
    reducer: MenuReducer,
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase,
    private val signInWithEmailUseCase: SignInWithEmailUseCase,
    private val signUpWithEmailUseCase: SignUpWithEmailUseCase,
    private val resetPasswordUseCase: ResetPasswordUseCase,
    private val verifyRecoveryOtpUseCase: VerifyRecoveryOtpUseCase,
    private val updatePasswordUseCase: UpdatePasswordUseCase,
    private val signOutUseCase: SignOutUseCase,
    userProfileManager: UserProfileManager,
    authService: AuthService,
    audioManager: AudioManager,
    analyticsManager: AnalyticsManager,
) : DreStoreViewModel<MenuState, MenuAction, MenuEffect, MenuAsyncOp>(
    reducer = reducer,
), IMenuViewModel {

    companion object {
        private const val TAG = "MenuViewModel"
    }

    // region ViewModel-owned state (not part of DRE state)

    private val dialogController = MenuDialogQueueController()
    private val _menuUiEvents = MutableSharedFlow<MenuUiEvent>()
    override val menuUiEvents: SharedFlow<MenuUiEvent> = _menuUiEvents.asSharedFlow()

    // endregion

    // region DreStoreViewModel overrides

    override val initialState: MenuState = MenuState.initial

    override val sideEffectHandlers: List<SideEffectHandler<MenuEffect>> = listOf(
        MenuDialogSideEffectHandler(dialogController),
        MenuAudioSideEffectHandler(audioManager),
        MenuAnalyticsSideEffectHandler(analyticsManager),
        MenuNavigationSideEffectHandler(_menuUiEvents),
    )

    // endregion

    // region External flow observation

    init {
        viewModelScope.launch {
            audioManager.startBackgroundMusic(AudioType.BackgroundMusic.MenuMusic)
        }
        viewModelScope.launch {
            combine(
                userProfileManager.userProfile,
                authService.authState,
            ) { profile, auth ->
                MenuAction.ExternalDataUpdated(authState = auth, userProfile = profile)
            }.collect { action -> dispatch(action) }
        }
    }

    // endregion

    // region Derived UI states

    override val contentState: StateFlow<MenuContentUiState> = state.map { menuState ->
        MenuContentUiState(
            userPanelUiState = menuState.userProfile.toMenuUserPanelUiState(),
            isLoading = menuState.isLoading,
        )
    }.distinctUntilChanged().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), MenuContentUiState.empty
    )

    override val dialogState: StateFlow<MenuDialogState> = dialogController.queue.map { queue ->
        queue.firstOrNull() ?: MenuDialogState.None
    }.distinctUntilChanged().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), MenuDialogState.None
    )

    // endregion

    // region Async operations

    override suspend fun executeAsyncOp(op: MenuAsyncOp, stateSnapshot: MenuState) {
        Timber.tag(TAG).d("executeAsyncOp: %s", op::class.simpleName)
        when (op) {
            is MenuAsyncOp.SignInWithGoogle -> {
                signInWithGoogleUseCase(op.context).fold(
                    { dispatch(MenuAction.AuthResult.GoogleSignInSuccess) },
                    { e ->
                        Timber.tag(TAG).e(e, "signIn: Sign-in failed")
                        dispatch(MenuAction.AuthResult.GoogleSignInFailure(e.message ?: "Unknown error"))
                    },
                )
            }

            is MenuAsyncOp.SignInWithEmail -> {
                signInWithEmailUseCase(EmailCredentials(op.email, op.password)).fold(
                    { dispatch(MenuAction.AuthResult.EmailSignInSuccess) },
                    { e ->
                        Timber.tag(TAG).e(e, "signInWithEmail: Sign-in failed")
                        dispatch(MenuAction.AuthResult.EmailSignInFailure(mapAuthError(e)))
                    },
                )
            }

            is MenuAsyncOp.SignUpWithEmail -> {
                signUpWithEmailUseCase(EmailCredentials(op.email, op.password)).fold(
                    { dispatch(MenuAction.AuthResult.EmailSignUpSuccess) },
                    { e ->
                        Timber.tag(TAG).e(e, "signUpWithEmail: Sign-up failed")
                        dispatch(MenuAction.AuthResult.EmailSignUpFailure(mapAuthError(e)))
                    },
                )
            }

            is MenuAsyncOp.ResetPasswordEmail -> {
                resetPasswordUseCase(op.email).fold(
                    { dispatch(MenuAction.AuthResult.ResetPasswordOtpSent) },
                    { e ->
                        Timber.tag(TAG).e(e, "resetPassword: Reset failed")
                        dispatch(MenuAction.AuthResult.ResetPasswordSendFailed(mapAuthError(e)))
                    },
                )
            }

            is MenuAsyncOp.VerifyOtp -> {
                verifyRecoveryOtpUseCase(RecoveryOtpCredentials(op.email, op.token)).fold(
                    { dispatch(MenuAction.AuthResult.OtpVerified) },
                    { e ->
                        Timber.tag(TAG).e(e, "verifyRecoveryOtp: Verification failed")
                        dispatch(MenuAction.AuthResult.OtpVerificationFailed(mapAuthError(e)))
                    },
                )
            }

            is MenuAsyncOp.UpdatePasswordOp -> {
                updatePasswordUseCase(op.newPassword).fold(
                    {
                        if (op.isResetFlow) dispatch(MenuAction.AuthResult.PasswordResetCompleted)
                        else dispatch(MenuAction.AuthResult.PasswordUpdated)
                    },
                    { e ->
                        Timber.tag(TAG).e(e, "updatePassword: Update failed")
                        if (op.isResetFlow) dispatch(MenuAction.AuthResult.PasswordResetFailed(mapAuthError(e)))
                        else dispatch(MenuAction.AuthResult.PasswordUpdateFailed(mapAuthError(e)))
                    },
                )
            }

            is MenuAsyncOp.SignOut -> {
                runCatching { signOutUseCase(Unit) }.fold(
                    { dispatch(MenuAction.AuthResult.SignOutSuccess) },
                    { e ->
                        Timber.tag(TAG).e(e, "signOut: Sign-out failed")
                        dispatch(MenuAction.AuthResult.SignOutFailure(e.message ?: "Unknown error"))
                    },
                )
            }
        }
    }

    // endregion

    // region IMenuViewModel delegation

    override fun startNewGame() = dispatch(MenuAction.StartNewGame)
    override fun navigateToSettings() = dispatch(MenuAction.NavigateToSettings)
    override fun navigateToLeaderboard() = dispatch(MenuAction.NavigateToLeaderboard)

    override fun signIn(context: Context) = dispatch(MenuAction.RequestSignInWithGoogle(context))
    override fun signInWithEmail(email: String, password: String) =
        dispatch(MenuAction.RequestSignInWithEmail(email, password))

    override fun signUpWithEmail(email: String, password: String, confirmPassword: String) =
        dispatch(MenuAction.RequestSignUpWithEmail(email, password, confirmPassword))

    override fun resetPassword(email: String) = dispatch(MenuAction.RequestResetPassword(email))
    override fun verifyRecoveryOtp(email: String, token: String) = dispatch(MenuAction.RequestVerifyOtp(email, token))
    override fun resetPasswordAfterOtp(email: String, newPassword: String, confirmPassword: String) =
        dispatch(MenuAction.RequestResetPasswordAfterOtp(email, newPassword, confirmPassword))

    override fun updatePassword(newPassword: String, confirmPassword: String) =
        dispatch(MenuAction.RequestUpdatePassword(newPassword, confirmPassword))

    override fun signOut() = dispatch(MenuAction.RequestSignOut)
    override fun onAuthAction() = dispatch(MenuAction.OnAuthAction)

    override fun showAuthDialog() = dispatch(MenuAction.ShowAuthDialog)
    override fun showEmailAuthDialog() = dispatch(MenuAction.ShowEmailAuthDialog)
    override fun showSignOutConfirmDialog() = dispatch(MenuAction.ShowSignOutConfirmDialog)
    override fun showUpdatePasswordDialog() = dispatch(MenuAction.ShowUpdatePasswordDialog)
    override fun changeEmailAuthMode(mode: EmailAuthMode) = dispatch(MenuAction.ChangeEmailAuthMode(mode))
    override fun dismissCurrentDialog() = dispatch(MenuAction.DismissCurrentDialog)

    // endregion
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
