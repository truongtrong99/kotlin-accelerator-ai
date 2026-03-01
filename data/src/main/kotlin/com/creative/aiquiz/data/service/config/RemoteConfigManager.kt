package com.creative.aiquiz.data.service.config

interface RemoteConfigManager {
    fun fetchAndActivate()
    suspend fun getGameConfig(): GameConfig
    suspend fun isFeatureEnabled(key: String): Boolean
    suspend fun getGeminiConfig(): GeminiConfig
}
