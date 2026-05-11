package com.creative.kta.domain.repository.daily

interface DailyChallengeRepository {
    suspend fun hasCompletedToday(): Boolean
    suspend fun markCompleted(score: Long, questionsCorrect: Int)
    suspend fun getLocalScore(): Long
    suspend fun getDailyChallengeCount(): Int
    suspend fun submitScore(userId: String, score: Long, questionsCorrect: Int): Result<Unit>
    suspend fun fetchDailyLeaderboard(limit: Int = 20): Result<List<DailyChallengeScore>>
}
