package com.creative.aiquiz.data.service.config

interface RemoteConfigManager {
    suspend fun fetchAndActivate(): Boolean
    suspend fun getGameConfig(): GameConfig
    suspend fun isFeatureEnabled(key: String): Boolean
    suspend fun getGeminiConfig(): GeminiConfig
}
