package com.creative.aiquiz.data.repo.leaderboard

interface LeaderboardRepository {

    suspend fun fetchLeaderboard(limit: Int = 100): List<LeaderboardEntry>

    suspend fun getUserRank(userId: String): LeaderboardEntry?
}
