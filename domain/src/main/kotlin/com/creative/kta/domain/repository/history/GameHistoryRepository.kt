package com.creative.kta.domain.repository.history

import kotlinx.coroutines.flow.Flow

interface GameHistoryRepository {
    val gameHistory: Flow<List<GameHistoryEntry>>
    suspend fun addEntry(entry: GameHistoryEntry)
    suspend fun getRecentGames(limit: Int = 20): List<GameHistoryEntry>
    suspend fun getBestScore(): Long
    suspend fun getWinCount(): Int
    suspend fun getCurrentStreak(): Int
}
