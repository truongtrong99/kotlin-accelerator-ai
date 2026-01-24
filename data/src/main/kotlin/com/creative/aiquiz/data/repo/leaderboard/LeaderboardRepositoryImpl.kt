package com.creative.aiquiz.data.repo.leaderboard

import timber.log.Timber
import com.creative.aiquiz.core.dispatchers.QzDispatchers
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.withContext

class LeaderboardRepositoryImpl(
    private val supabaseClient: SupabaseClient,
    private val dispatchers: QzDispatchers
) : LeaderboardRepository {

    override suspend fun fetchLeaderboard(limit: Int): List<LeaderboardEntry> =
        withContext(dispatchers.io) {
            try {
                val result = supabaseClient.from("leaderboard")
                    .select()
                    .decodeList<LeaderboardEntry>()

                result.take(limit)
            } catch (e: Exception) {
                Timber.e(e, "Failed to fetch leaderboard")
                emptyList()
            }
        }

    override suspend fun getUserRank(userId: String): LeaderboardEntry? =
        withContext(dispatchers.io) {
            try {
                supabaseClient.from("leaderboard")
                    .select {
                        filter {
                            eq("id", userId)
                        }
                    }
                    .decodeSingleOrNull<LeaderboardEntry>()
            } catch (e: Exception) {
                Timber.e(e, "Failed to fetch user rank")
                null
            }
        }

}
