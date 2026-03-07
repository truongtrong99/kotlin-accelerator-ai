package com.creative.aiquiz.data.repo.leaderboard

interface LeaderboardRepository {

    suspend fun fetchLeaderboard(limit: Int = 100): Result<List<LeaderboardEntry>>

    suspend fun getUserRank(userId: String): Result<LeaderboardEntry?>

    fun getCachedLeaderboard(): List<LeaderboardEntry>?
}
