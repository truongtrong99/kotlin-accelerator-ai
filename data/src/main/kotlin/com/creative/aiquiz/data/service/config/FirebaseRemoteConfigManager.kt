package com.creative.aiquiz.data.service.config

import com.creative.aiquiz.core.dispatchers.QzDispatchers
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import timber.log.Timber

class FirebaseRemoteConfigManager(
    private val remoteConfig: FirebaseRemoteConfig,
    private val dispatchers: QzDispatchers,
    private val json: Json,
    private val appScope: CoroutineScope
) : RemoteConfigManager {

    companion object {
        private const val TAG = "RemoteConfig"
    }

    init {
        fetchAndActivate()
    }

    override fun fetchAndActivate() {
        appScope.launch(dispatchers.io) {
            runCatching { remoteConfig.fetchAndActivate().await() }
                .onSuccess {
                    Timber.tag(TAG).d("fetchAndActivate: updated=%s", it)
                    remoteConfig.all.forEach { (key, value) ->
                        Timber.tag(TAG).d("  %s = %s", key, value.asString())
                    }
                }
                .onFailure { Timber.tag(TAG).e(it, "fetchAndActivate failed") }
                .getOrDefault(false)
        }
    }

    private fun getString(key: String): String = remoteConfig.getString(key)
    private fun getBoolean(key: String): Boolean = remoteConfig.getBoolean(key)

    override suspend fun getGameConfig(): GameConfig = withContext(dispatchers.io) {
        val raw = getString(RemoteConfigKey.GAME_CONFIG)
        if (raw.isBlank()) return@withContext GameConfig()
        runCatching { json.decodeFromString<GameConfig>(raw) }
            .onFailure { Timber.tag(TAG).w(it, "Failed to parse game_config, using defaults") }
            .getOrDefault(GameConfig())
    }

    override suspend fun isFeatureEnabled(key: String): Boolean = withContext(dispatchers.io) {
        getBoolean(key)
    }

    override suspend fun getGeminiConfig(): GeminiConfig = withContext(dispatchers.io) {
        val raw = getString(RemoteConfigKey.GEMINI_HINT_CONFIG)
        if (raw.isBlank()) return@withContext GeminiConfig()
        runCatching { json.decodeFromString<GeminiConfig>(raw) }
            .onFailure { Timber.tag(TAG).w(it, "Failed to parse gemini_config, using defaults") }
            .getOrDefault(GeminiConfig())
    }
}
