package com.creative.aiquiz.biz.repo.leaderboard

/**
 * Leaderboard repository contract.
 * 
 * Created by dan on 17/11/25
 * Copyright © 2025 Dan Tech. All rights reserved.
 */
interface LeaderboardRepository {
    /**
     * Fetch top players from leaderboard.
     * @param limit Maximum entries to return (default 100)
     * @return List of leaderboard entries
     */
    suspend fun fetchLeaderboard(limit: Int = 100): List<LeaderboardEntry>
    
    /**
     * Get current user's rank.
     * @param userId User ID from users table
     * @return LeaderboardEntry or null if not found
     */
    suspend fun getUserRank(userId: String): LeaderboardEntry?
}
