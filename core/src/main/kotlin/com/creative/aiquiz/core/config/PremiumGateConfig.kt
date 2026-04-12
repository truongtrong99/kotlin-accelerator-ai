package com.creative.aiquiz.core.config

/**
 * Build-time feature flag controlling premium subscription features.
 *
 * When [isEnabled] is false, all premium UI, paywall, and gating logic
 * should be hidden entirely. Consumers must check this flag before
 * rendering premium-related UI or executing premium-gated code paths.
 *
 * Backed by `BuildConfig.PREMIUM_GATE_ENABLED` via Koin binding in `:app`.
 */
interface PremiumGateConfig {
    val isEnabled: Boolean
}
