package com.creative.aiquiz.feature.game.viewmodel

import com.creative.aiquiz.feature.game.dialog.GameDialog
import com.creative.aiquiz.feature.game.dialog.GameDialogListener
import com.creative.aiquiz.ui.component.game.countdown.GameCountDownTimerUiState
import com.creative.aiquiz.ui.component.game.lifeline.GameFeatureButtonType
import com.creative.aiquiz.feature.game.screen.GameScreenUiState
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface IGameViewModel : GameDialogListener {
    val gameScreenUiState: StateFlow<GameScreenUiState>
    val dialogState: StateFlow<GameDialog>
    val timerUiState: StateFlow<GameCountDownTimerUiState?>
    val gameEvents: SharedFlow<GameEvent>

    fun startNewGame()
    fun submitAnswer(answer: String)

    fun toggleMoneyLadder(show: Boolean)

    fun handleGameFeatureClick(type: GameFeatureButtonType)
}