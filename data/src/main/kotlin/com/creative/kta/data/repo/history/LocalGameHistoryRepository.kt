package com.creative.kta.data.repo.history

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.creative.kta.domain.repository.history.GameHistoryEntry
import com.creative.kta.domain.repository.history.GameHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import timber.log.Timber

private val Context.gameHistoryStore: DataStore<Preferences> by preferencesDataStore(
    name = "game_history"
)

class LocalGameHistoryRepository(
    private val context: Context
) : GameHistoryRepository {

    companion object {
        private val KEY_HISTORY = stringPreferencesKey("history_entries")
        private const val MAX_ENTRIES = 50
        private const val MILLIS_PER_DAY = 86_400_000L
        private const val TAG = "GameHistory"
    }

    private val json = Json { ignoreUnknownKeys = true }

    override val gameHistory: Flow<List<GameHistoryEntry>> =
        context.gameHistoryStore.data.map { prefs ->
            parseEntries(prefs[KEY_HISTORY])
        }

    override suspend fun addEntry(entry: GameHistoryEntry) {
        context.gameHistoryStore.edit { prefs ->
            val current = parseEntries(prefs[KEY_HISTORY])
            val updated = (listOf(entry) + current).take(MAX_ENTRIES)
            prefs[KEY_HISTORY] = json.encodeToString(updated)
        }
        Timber.tag(TAG).d("Recorded game: money=%d, correct=%d/%d, victory=%b",
            entry.moneyEarned, entry.questionsCorrect, entry.totalQuestions, entry.isVictory)
    }

    override suspend fun getRecentGames(limit: Int): List<GameHistoryEntry> {
        return context.gameHistoryStore.data.first().let { prefs ->
            parseEntries(prefs[KEY_HISTORY]).take(limit)
        }
    }

    override suspend fun getBestScore(): Long {
        return context.gameHistoryStore.data.first().let { prefs ->
            parseEntries(prefs[KEY_HISTORY]).maxOfOrNull { it.moneyEarned } ?: 0L
        }
    }

    override suspend fun getWinCount(): Int {
        return context.gameHistoryStore.data.first().let { prefs ->
            parseEntries(prefs[KEY_HISTORY]).count { it.isVictory }
        }
    }

    override suspend fun getCurrentStreak(): Int {
        val entries = context.gameHistoryStore.data.first().let { prefs ->
            parseEntries(prefs[KEY_HISTORY])
        }
        if (entries.isEmpty()) return 0

        val calendar = java.util.Calendar.getInstance()
        val today = calendarDay(calendar, System.currentTimeMillis())

        // Get unique play days sorted descending
        val playDays = entries
            .map { calendarDay(calendar, it.timestampMs) }
            .distinct()
            .sortedDescending()

        // Streak must include today or yesterday to be active
        if (playDays.first() < today - 1) return 0

        var streak = 1
        for (i in 1 until playDays.size) {
            if (playDays[i] == playDays[i - 1] - 1) {
                streak++
            } else {
                break
            }
        }
        return streak
    }

    private fun calendarDay(cal: java.util.Calendar, timestampMs: Long): Long {
        cal.timeInMillis = timestampMs
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        return cal.timeInMillis / MILLIS_PER_DAY
    }

    private fun parseEntries(raw: String?): List<GameHistoryEntry> {
        if (raw.isNullOrEmpty()) return emptyList()
        return try {
            json.decodeFromString<List<GameHistoryEntry>>(raw)
        } catch (e: Exception) {
            Timber.tag(TAG).w(e, "Failed to parse game history")
            emptyList()
        }
    }
}
