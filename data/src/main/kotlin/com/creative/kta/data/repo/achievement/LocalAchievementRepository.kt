package com.creative.kta.data.repo.achievement

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.creative.kta.domain.repository.achievement.AchievementRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.achievementStore: DataStore<Preferences> by preferencesDataStore(
    name = "achievements"
)

class LocalAchievementRepository(
    private val context: Context,
) : AchievementRepository {

    companion object {
        private val KEY_UNLOCKED_IDS = stringPreferencesKey("unlocked_ids")
        private val KEY_TIMESTAMPS = stringPreferencesKey("unlock_timestamps")
    }

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun getUnlockedIds(): Set<String> {
        val prefs = context.achievementStore.data.first()
        return parseIds(prefs[KEY_UNLOCKED_IDS])
    }

    override suspend fun unlockAchievements(ids: List<String>) {
        if (ids.isEmpty()) return
        val now = System.currentTimeMillis()
        context.achievementStore.edit { prefs ->
            val current = parseIds(prefs[KEY_UNLOCKED_IDS])
            val timestamps = parseTimestamps(prefs[KEY_TIMESTAMPS])

            val newIds = ids.filter { it !in current }
            if (newIds.isEmpty()) return@edit

            val updated = current + newIds
            val updatedTimestamps = timestamps.toMutableMap().apply {
                newIds.forEach { put(it, now) }
            }

            prefs[KEY_UNLOCKED_IDS] = json.encodeToString(updated)
            prefs[KEY_TIMESTAMPS] = json.encodeToString(updatedTimestamps)
        }
    }

    override suspend fun getUnlockTimestamp(id: String): Long? {
        val prefs = context.achievementStore.data.first()
        return parseTimestamps(prefs[KEY_TIMESTAMPS])[id]
    }

    override fun observeUnlockedIds(): Flow<Set<String>> =
        context.achievementStore.data.map { prefs ->
            parseIds(prefs[KEY_UNLOCKED_IDS])
        }

    private fun parseIds(raw: String?): Set<String> {
        if (raw.isNullOrBlank()) return emptySet()
        return try {
            json.decodeFromString<Set<String>>(raw)
        } catch (_: Exception) {
            emptySet()
        }
    }

    private fun parseTimestamps(raw: String?): Map<String, Long> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            json.decodeFromString<Map<String, Long>>(raw)
        } catch (_: Exception) {
            emptyMap()
        }
    }
}
