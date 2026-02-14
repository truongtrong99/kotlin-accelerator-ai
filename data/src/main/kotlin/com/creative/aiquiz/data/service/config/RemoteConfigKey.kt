package com.creative.aiquiz.data.service.config

object RemoteConfigKey {
    // Feature flags
    const val FEATURE_AI_HINTS = "feature_ai_hints"
    const val FEATURE_LEADERBOARD = "feature_leaderboard"
    const val FEATURE_AUDIO = "feature_audio"

    // Game config (JSON object)
    const val GAME_CONFIG = "game_config"

    // AI config
    const val GEMINI_API_TIMEOUT_MS = "gemini_api_timeout_ms"

    // Gemini provider configuration (JSON object)
    const val GEMINI_HINT_CONFIG = "gemini_hint_config"

    // App config
    const val MINIMUM_APP_VERSION = "minimum_app_version"
    const val FORCE_UPDATE_MESSAGE = "force_update_message"
}
