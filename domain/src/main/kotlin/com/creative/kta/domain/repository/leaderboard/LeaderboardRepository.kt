package com.creative.kta.domain.repository.leaderboard

interface LeaderboardRepository {

    suspend fun fetchLeaderboard(limit: Int = 100): Result<List<LeaderboardEntry>>

    suspend fun getUserRank(userId: String): Result<LeaderboardEntry?>

    val cachedList: List<LeaderboardEntry>?
}
