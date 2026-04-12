package com.creative.aiquiz.feature.game.viewmodel

import com.creative.aiquiz.ui.component.game.countdown.GameCountDownTimerUiState
import com.creative.aiquiz.ui.component.game.lifeline.GameFeatureButtonType
import com.creative.aiquiz.feature.game.screen.GameScreenUiState
import com.creative.aiquiz.feature.game.dialog.GameDialogListener
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface IGameViewModel : GameDialogListener {
    val gameScreenUiState: StateFlow<GameScreenUiState>
    val timerUiState: StateFlow<GameCountDownTimerUiState?>
    val gameEvents: SharedFlow<GameEvent>

    fun startNewGame()
    fun startDailyChallenge()
    fun submitAnswer(answer: String)

    fun toggleMoneyLadder(show: Boolean)

    fun handleGameFeatureClick(type: GameFeatureButtonType)
    fun setPracticeMode(enabled: Boolean)
}