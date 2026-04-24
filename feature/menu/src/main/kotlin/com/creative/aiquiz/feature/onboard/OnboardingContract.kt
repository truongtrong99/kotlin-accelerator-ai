package com.creative.aiquiz.feature.onboard

import android.content.Context
import dev.drekt.core.DreAction
import dev.drekt.core.DreAsyncOp
import dev.drekt.core.DreEffect
import dev.drekt.core.DreState
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

data class OnboardingState(
    val steps: PersistentList<OnboardingUiState> = persistentListOf(),
) : DreState {
    val currentStep: OnboardingUiState? get() = steps.firstOrNull()
}

sealed interface OnboardingAction : DreAction {
    data class StepsLoaded(val steps: PersistentList<OnboardingUiState>) : OnboardingAction
    data object NextStep : OnboardingAction
    data object SkipStep : OnboardingAction
    data class StartGoogleSignIn(val context: Context) : OnboardingAction
    data object SignInSuccess : OnboardingAction
    data object SignInFailed : OnboardingAction
    data class NotificationPermissionResult(val granted: Boolean) : OnboardingAction
}

sealed interface OnboardingEffect : DreEffect {
    data class LogSignInAnalytics(val provider: String) : OnboardingEffect
    data object ScheduleDailyNotification : OnboardingEffect
    data object CompleteOnboarding : OnboardingEffect
}

sealed interface OnboardingAsyncOp : DreAsyncOp {
    data class SignInWithGoogle(val context: Context) : OnboardingAsyncOp
}
