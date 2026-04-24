package com.creative.aiquiz.feature.onboard

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.creative.aiquiz.data.local.LocalDataManager
import com.creative.aiquiz.domain.usecase.auth.SignInWithGoogleUseCase
import dev.drekt.android.DreStoreViewModel
import dev.drekt.core.SideEffectHandler
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber

class MenuOnboardingViewModel(
    reducer: OnboardingReducer,
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase,
    private val localDataManager: LocalDataManager,
    private val onboardingSideEffectHandler: OnboardingSideEffectHandler,
) : DreStoreViewModel<OnboardingState, OnboardingAction, OnboardingEffect, OnboardingAsyncOp>(
    reducer = reducer,
), IMenuOnboardingViewModel {

    companion object {
        private const val TAG = "MenuOnboardingVM"

        private fun initialSteps() = persistentListOf(
            OnboardingUiState.Welcome,
            OnboardingUiState.Sync(),
            OnboardingUiState.Notification(),
            OnboardingUiState.Ready,
        )
    }

    // region DreStoreViewModel overrides

    override val initialState: OnboardingState = OnboardingState()

    override val sideEffectHandlers: List<SideEffectHandler<OnboardingEffect>> = listOf(
        onboardingSideEffectHandler,
    )

    // endregion

    // region Derived UI states

    override val onboardingState: StateFlow<OnboardingUiState?> = state
        .map { it.currentStep }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // endregion

    // region External flow observation

    init {
        viewModelScope.launch {
            localDataManager.onboardingCompleted.distinctUntilChanged().collectLatest { completed ->
                if (!completed) {
                    dispatch(OnboardingAction.StepsLoaded(initialSteps()))
                } else {
                    dispatch(OnboardingAction.StepsLoaded(persistentListOf()))
                }
            }
        }
    }

    // endregion

    // region Async operations

    override suspend fun executeAsyncOp(op: OnboardingAsyncOp, stateSnapshot: OnboardingState) {
        when (op) {
            is OnboardingAsyncOp.SignInWithGoogle -> {
                signInWithGoogleUseCase(op.context).fold(
                    {
                        Timber.tag(TAG).d("signInWithGoogle: Success")
                        dispatch(OnboardingAction.SignInSuccess)
                    },
                    { e ->
                        Timber.tag(TAG).e(e, "signInWithGoogle: Failed")
                        dispatch(OnboardingAction.SignInFailed)
                    },
                )
            }
        }
    }

    // endregion

    // region Public dispatch methods

    override fun onNextOnboardingStep() = dispatch(OnboardingAction.NextStep)

    override fun skipOnboardingStep() = dispatch(OnboardingAction.SkipStep)

    override fun signInWithGoogleForOnboarding(context: Context) {
        dispatch(OnboardingAction.StartGoogleSignIn(context))
    }

    override fun requestNotificationPermission() {
        // No-op — handled by Compose permission launcher
    }

    override fun onNotificationPermissionResult(granted: Boolean) {
        dispatch(OnboardingAction.NotificationPermissionResult(granted))
    }

    // endregion
}
