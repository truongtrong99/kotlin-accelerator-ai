package com.creative.aiquiz.feature.onboard

import android.content.Context
import androidx.compose.runtime.Stable
import kotlinx.coroutines.flow.StateFlow

@Stable
interface IMenuOnboardingViewModel {
    val onboardingState: StateFlow<OnboardingUiState?>
    fun onNextOnboardingStep()
    fun skipOnboardingStep()
    fun signInWithGoogleForOnboarding(context: Context)
    fun requestNotificationPermission()
    fun onNotificationPermissionResult(granted: Boolean)
}
