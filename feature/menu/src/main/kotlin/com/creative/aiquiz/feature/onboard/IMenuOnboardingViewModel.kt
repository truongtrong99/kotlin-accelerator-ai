package com.creative.aiquiz.feature.onboard

import android.content.Context
import androidx.compose.runtime.Stable
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

@Stable
interface IMenuOnboardingViewModel {
    val onboardingState: StateFlow<OnboardingUiState?>
    fun onNextOnboardingStep()
    fun skipOnboardingStep()
    fun signInWithGoogleForOnboarding(context: Context): Job
    fun requestNotificationPermission()
    fun onNotificationPermissionResult(granted: Boolean)
}
