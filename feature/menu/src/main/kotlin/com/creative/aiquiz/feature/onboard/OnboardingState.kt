package com.creative.aiquiz.feature.onboard

import androidx.compose.runtime.Immutable

@Immutable
enum class SyncStatus {
    IDLE,
    SIGNING_IN,
    SIGNED_IN,
}

@Immutable
sealed class OnboardingUiState {

    @Immutable
    data object Welcome : OnboardingUiState()

    @Immutable
    data class Sync(
        val status: SyncStatus = SyncStatus.IDLE,
    ) : OnboardingUiState()

    @Immutable
    data class Notification(
        val isEnabled: Boolean = false,
    ) : OnboardingUiState()

    @Immutable
    data object Ready : OnboardingUiState()

    companion object {
        val steps = listOf(Welcome::class, Sync::class, Notification::class, Ready::class)
    }
}
