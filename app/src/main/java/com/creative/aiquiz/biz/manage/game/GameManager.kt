package com.creative.aiquiz.biz.manage.game

import kotlinx.coroutines.flow.Flow

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

interface GameManager {
    val currentSession: Flow<CurrentGameSession>
    val timerData: Flow<TimerData>
    suspend fun startGame()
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