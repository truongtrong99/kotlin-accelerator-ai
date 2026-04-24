package com.creative.aiquiz.feature.onboard

import dev.drekt.core.ReduceResult
import dev.drekt.core.Reducer

class OnboardingReducer : Reducer<OnboardingState, OnboardingAction, OnboardingEffect, OnboardingAsyncOp> {

    override fun reduce(
        state: OnboardingState,
        action: OnboardingAction,
    ): ReduceResult<OnboardingState, OnboardingEffect, OnboardingAsyncOp> = when (action) {
        is OnboardingAction.StepsLoaded -> ReduceResult(
            state = state.copy(steps = action.steps)
        )

        is OnboardingAction.NextStep,
        is OnboardingAction.SkipStep,
        -> advanceStep(state)

        is OnboardingAction.StartGoogleSignIn -> {
            val current = state.currentStep as? OnboardingUiState.Sync
                ?: return ReduceResult(state)
            ReduceResult(
                state = state.copy(
                    steps = state.steps.set(0, current.copy(status = SyncStatus.SIGNING_IN))
                ),
                asyncOp = OnboardingAsyncOp.SignInWithGoogle(action.context),
            )
        }

        is OnboardingAction.SignInSuccess -> {
            state.currentStep as? OnboardingUiState.Sync
                ?: return ReduceResult(state)
            val advanced = advanceStep(state)
            ReduceResult(
                state = advanced.state,
                sideEffects = advanced.sideEffects +
                    OnboardingEffect.LogSignInAnalytics("google_onboarding"),
                asyncOp = advanced.asyncOp,
            )
        }

        is OnboardingAction.SignInFailed -> {
            val current = state.currentStep as? OnboardingUiState.Sync
                ?: return ReduceResult(state)
            ReduceResult(
                state = state.copy(
                    steps = state.steps.set(0, current.copy(status = SyncStatus.IDLE))
                ),
            )
        }

        is OnboardingAction.NotificationPermissionResult -> handleNotificationPermission(
            state, action.granted
        )
    }

    private fun handleNotificationPermission(
        state: OnboardingState,
        granted: Boolean,
    ): ReduceResult<OnboardingState, OnboardingEffect, OnboardingAsyncOp> {
        val current = state.currentStep as? OnboardingUiState.Notification
            ?: return ReduceResult(state)
        if (!granted) {
            return ReduceResult(
                state = state.copy(
                    steps = state.steps.set(0, current.copy(isEnabled = false))
                ),
            )
        }
        val advanced = advanceStep(state)
        return ReduceResult(
            state = advanced.state,
            sideEffects = advanced.sideEffects + OnboardingEffect.ScheduleDailyNotification,
            asyncOp = advanced.asyncOp,
        )
    }

    private fun advanceStep(
        state: OnboardingState,
    ): ReduceResult<OnboardingState, OnboardingEffect, OnboardingAsyncOp> {
        if (state.steps.isEmpty()) return ReduceResult(state)
        val remaining = state.steps.removeAt(0)
        val effects = if (remaining.isEmpty()) {
            listOf(OnboardingEffect.CompleteOnboarding)
        } else {
            emptyList()
        }
        return ReduceResult(state = state.copy(steps = remaining), sideEffects = effects)
    }
}
