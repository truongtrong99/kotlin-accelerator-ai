package com.creative.kta.data.repo.leaderboard

import com.creative.kta.core.dispatchers.QzDispatchers
import com.creative.kta.domain.repository.leaderboard.LeaderboardEntry
import com.creative.kta.domain.repository.leaderboard.LeaderboardRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.withContext

class LeaderboardRepositoryImpl(
    private val supabaseClient: SupabaseClient,
    private val dispatchers: QzDispatchers
) : LeaderboardRepository {

    @Volatile
    private var cachedEntries: List<LeaderboardEntry>? = null

    override val cachedList: List<LeaderboardEntry>?
        get() = cachedEntries

    override suspend fun fetchLeaderboard(limit: Int): Result<List<LeaderboardEntry>> =
        withContext(dispatchers.io) {
            runCatching {
                val result = supabaseClient.from("leaderboard")
                    .select()
                    .decodeList<LeaderboardEntry>()
                    .take(limit)

                cachedEntries = result
                result
            }
        }

    override suspend fun getUserRank(userId: String): Result<LeaderboardEntry?> =
        withContext(dispatchers.io) {
            runCatching {
                supabaseClient.from("leaderboard")
                    .select {
                        filter {
                            eq("auth_uuid", userId)
                        }
                    }
                    .decodeSingleOrNull<LeaderboardEntry>()
            }
        }
}
