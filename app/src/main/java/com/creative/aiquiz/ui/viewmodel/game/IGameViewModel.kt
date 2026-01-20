package com.creative.aiquiz.ui.viewmodel.game

import com.creative.aiquiz.ui.component.game.countdown.GameCountDownTimerUiState
import com.creative.aiquiz.ui.component.game.lifeline.GameFeatureButtonType
import com.creative.aiquiz.ui.launcher.game.GameScreenUiState
import com.creative.aiquiz.ui.launcher.game.dialog.GameDialogListener
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

interface IGameViewModel : GameDialogListener {
    val gameScreenUiState: StateFlow<GameScreenUiState>
    val timerUiState: StateFlow<GameCountDownTimerUiState?>
    val gameEvents: SharedFlow<GameEvent>

    fun startNewGame()
    fun submitAnswer(answer: String)

    // Dialog control
    fun toggleMoneyLadder(show: Boolean)

    // Game feature buttons (lifelines, walk away, exit)
    fun handleGameFeatureClick(type: GameFeatureButtonType)
}