package com.creative.aiquiz.feature.onboard

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.creative.aiquiz.data.local.LocalDataManager
import com.creative.aiquiz.data.service.analytics.AnalyticsEvent
import com.creative.aiquiz.data.service.analytics.AnalyticsManager
import com.creative.aiquiz.domain.notification.NotificationScheduler
import com.creative.aiquiz.domain.usecase.auth.SignInWithGoogleUseCase
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.mutate
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class MenuOnboardingViewModel(
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase,
    private val localDataManager: LocalDataManager,
    private val notificationScheduler: NotificationScheduler,
    private val analyticsManager: AnalyticsManager,
) : ViewModel(), IMenuOnboardingViewModel {

    companion object {
        private const val TAG = "MenuOnboardingVM"

        private fun initialSteps(): PersistentList<OnboardingUiState> = persistentListOf(
            OnboardingUiState.Welcome,
            OnboardingUiState.Sync(),
            OnboardingUiState.Notification(),
            OnboardingUiState.Ready,
        )
    }

    private val _steps = MutableStateFlow<PersistentList<OnboardingUiState>>(persistentListOf())

    override val onboardingState: StateFlow<OnboardingUiState?> = _steps
        .map { it.firstOrNull() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        viewModelScope.launch {
            localDataManager.onboardingCompleted.distinctUntilChanged().collectLatest { completed ->
                if (!completed) {
                    _steps.update { initialSteps() }
                } else {
                    _steps.update { persistentListOf() }
                }
            }
        }
    }

    override fun onNextOnboardingStep() {
        _steps.update { steps ->
            if (steps.isEmpty()) return
            val remaining = steps.removeAt(0)
            if (remaining.isEmpty()) {
                completeOnboarding()
            }
            remaining
        }
    }

    override fun skipOnboardingStep() {
        onNextOnboardingStep()
    }

    override fun signInWithGoogleForOnboarding(context: Context): Job = viewModelScope.launch {
        val current = _steps.value.firstOrNull() as? OnboardingUiState.Sync ?: return@launch
        updateCurrentStep(current.copy(status = SyncStatus.SIGNING_IN))
        signInWithGoogleUseCase(context).fold(
            {
                Timber.tag(TAG).d("signInWithGoogleForOnboarding: Success")
                analyticsManager.logEvent(
                    AnalyticsEvent.SIGN_IN,
                    mapOf(AnalyticsEvent.Param.AUTH_PROVIDER to "google_onboarding")
                )
                updateCurrentStep(current.copy(status = SyncStatus.SIGNED_IN))
                onNextOnboardingStep()
            },
            { e ->
                Timber.tag(TAG).e(e, "signInWithGoogleForOnboarding: Failed")
                updateCurrentStep(current.copy(status = SyncStatus.IDLE))
            }
        )
    }

    override fun requestNotificationPermission() {
    }

    override fun onNotificationPermissionResult(granted: Boolean) {
        val current = _steps.value.firstOrNull() as? OnboardingUiState.Notification ?: return
        updateCurrentStep(current.copy(isEnabled = granted))
        if (granted) {
            notificationScheduler.scheduleDaily()
            Timber.tag(TAG).d("onNotificationPermissionResult: Scheduled daily notifications")
            onNextOnboardingStep()
        }
    }

    private fun updateCurrentStep(step: OnboardingUiState) {
        _steps.update { it.mutate { list -> list[0] = step } }
    }

    private fun completeOnboarding() {
        viewModelScope.launch {
            localDataManager.setOnboardingCompleted()
        }
    }
}
