package com.creative.aiquiz.feature.game.domain.manage

import com.creative.aiquiz.domain.manage.achievement.AchievementDefinition
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow

interface GameManager {
    val currentSession: Flow<CurrentGameSession>
    val timerData: Flow<TimerData>
    val achievementEvents: SharedFlow<List<AchievementDefinition>>
    suspend fun startGame()
    suspend fun startDailyChallenge()
    suspend fun loadNextQuestion()
    suspend fun submitAnswer(answer: String = "")
    suspend fun recordGameEnded()
    suspend fun useFiftyFifty()
    suspend fun useAudiencePoll()
    suspend fun useAIAssistant()
    suspend fun handleDismissDialog()
    suspend fun toggleMoneyLadder(show: Boolean)
    suspend fun showConfirmWalkAway()
    suspend fun walkAway()
    suspend fun showConfirmExitGame()
    fun pauseTimer()
    fun resumeTimer()
    fun stopTimer()
    suspend fun watchAdAndContinue()
    suspend fun handleWatchAdTimeout()
}