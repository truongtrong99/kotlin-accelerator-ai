package com.creative.aiquiz.core.config

/**
 * Build-time feature flag controlling Daily Challenge & Achievements.
 *
 * When [isEnabled] is false, Daily Challenge button, Achievements button,
 * and related UI should be hidden entirely from the menu.
 *
 * Backed by `BuildConfig.DAILY_CHALLENGE_ENABLED` via Koin binding in `:app`.
 */
interface DailyChallengeGateConfig {
    val isEnabled: Boolean
}
