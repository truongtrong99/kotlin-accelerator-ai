package com.creative.kta.data.repo.daily

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.creative.kta.core.dispatchers.QzDispatchers
import com.creative.kta.domain.repository.daily.DailyChallengeRepository
import com.creative.kta.domain.repository.daily.DailyChallengeScore
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.time.LocalDate

private val Context.dailyChallengeStore: DataStore<Preferences> by preferencesDataStore(
    name = "daily_challenge"
)

class LocalDailyChallengeRepository(
    private val context: Context,
    private val supabaseClient: SupabaseClient,
    private val dispatchers: QzDispatchers,
) : DailyChallengeRepository {

    companion object {
        private val KEY_LAST_DATE = stringPreferencesKey("last_completed_date")
        private val KEY_LAST_SCORE = longPreferencesKey("last_score")
        private val KEY_CHALLENGE_COUNT = intPreferencesKey("challenge_count")
        private const val TABLE = "daily_challenge_scores"
        private const val TAG = "DailyChallenge"
    }

    private fun todayKey(): String = LocalDate.now().toString()

    override suspend fun hasCompletedToday(): Boolean = withContext(dispatchers.io) {
        val prefs = context.dailyChallengeStore.data.first()
        prefs[KEY_LAST_DATE] == todayKey()
    }

    override suspend fun markCompleted(score: Long, questionsCorrect: Int) {
        withContext(dispatchers.io) {
            context.dailyChallengeStore.edit { prefs ->
                prefs[KEY_LAST_DATE] = todayKey()
                prefs[KEY_LAST_SCORE] = score
                prefs[KEY_CHALLENGE_COUNT] = (prefs[KEY_CHALLENGE_COUNT] ?: 0) + 1
            }
        }
    }

    override suspend fun getLocalScore(): Long = withContext(dispatchers.io) {
        val prefs = context.dailyChallengeStore.data.first()
        if (prefs[KEY_LAST_DATE] == todayKey()) prefs[KEY_LAST_SCORE] ?: 0L else 0L
    }

    override suspend fun getDailyChallengeCount(): Int = withContext(dispatchers.io) {
        context.dailyChallengeStore.data.first()[KEY_CHALLENGE_COUNT] ?: 0
    }

    override suspend fun submitScore(
        userId: String,
        score: Long,
        questionsCorrect: Int
    ): Result<Unit> = withContext(dispatchers.io) {
        runCatching {
            supabaseClient.from(TABLE).insert(
                DailyChallengeScore(
                    userId = userId,
                    dateKey = todayKey(),
                    score = score,
                    questionsCorrect = questionsCorrect,
                )
            )
            Unit
        }.onFailure { e ->
            Timber.tag(TAG).w(e, "Failed to submit daily score")
        }
    }

    override suspend fun fetchDailyLeaderboard(limit: Int): Result<List<DailyChallengeScore>> =
        withContext(dispatchers.io) {
            runCatching {
                supabaseClient.from(TABLE)
                    .select {
                        filter { eq("date_key", todayKey()) }
                        order("score", io.github.jan.supabase.postgrest.query.Order.DESCENDING)
                        limit(limit.toLong())
                    }
                    .decodeList<DailyChallengeScore>()
            }.onFailure { e ->
                Timber.tag(TAG).w(e, "Failed to fetch daily leaderboard")
            }
        }
}
