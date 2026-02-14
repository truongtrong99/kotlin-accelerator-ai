package com.creative.aiquiz.feature.menu.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.creative.aiquiz.data.repo.audio.AudioManager
import com.creative.aiquiz.data.repo.audio.AudioType
import com.creative.aiquiz.data.service.analytics.AnalyticsEvent
import com.creative.aiquiz.data.service.analytics.AnalyticsManager
import com.creative.aiquiz.data.service.auth.AuthState
import com.creative.aiquiz.domain.usecase.auth.SignInWithGoogleUseCase
import com.creative.aiquiz.domain.usecase.auth.SignOutUseCase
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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber

class MenuViewModel(
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase,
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

    override val menuUiState: StateFlow<MenuUiState> = combine(
        observeUserProfileUseCase(Unit),
        observeAuthStateUseCase(Unit),
        _isLoading,
        _dialogState
    ) { profile, auth, loading, dialogState ->
        Timber.tag(TAG).d("menuUiState: Combining state - profile: $profile, auth: $auth, loading: $loading, dialogState: $dialogState")
        MenuUiState(
            userProfile = profile,
            authStatus = auth.toMenuAuthStatus(),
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
        _isLoading.value = false
    }

    override fun signOut() = viewModelScope.launch {
        _isLoading.value = true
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
        _isLoading.value = false
    }

    override fun showAuthDialog() {
        _dialogState.value = MenuDialogState.Auth
    }

    override fun dismissAuthDialog() = dismissDialog()

    override fun showSignOutConfirmDialog() {
        _dialogState.value = MenuDialogState.SignOutConfirm
    }

    override fun dismissSignOutConfirmDialog() = dismissDialog()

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
