package com.creative.kta.feature.game.viewmodel

import com.creative.kta.feature.game.dialog.GameDialog
import com.creative.kta.feature.game.dialog.GameDialogListener
import com.creative.kta.ui.component.game.countdown.GameCountDownTimerUiState
import com.creative.kta.ui.component.game.lifeline.GameFeatureButtonType
import com.creative.kta.feature.game.screen.GameScreenUiState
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