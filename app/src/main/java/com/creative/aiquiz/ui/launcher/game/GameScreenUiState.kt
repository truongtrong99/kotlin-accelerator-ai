package com.creative.aiquiz.ui.launcher.game

import androidx.compose.runtime.Immutable
import com.creative.aiquiz.ui.component.game.answer.AnswerOptionUiState
import com.creative.aiquiz.ui.component.game.lifeline.GameFeatureButtonUiState
import com.creative.aiquiz.ui.component.game.money.GameMoneyAmountUiState
import com.creative.aiquiz.ui.component.game.question.QuestionPanelUiState
import com.creative.aiquiz.ui.launcher.game.dialog.GameDialog
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * Created by dan on 9/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

@Immutable
data class GameScreenUiState(
    // Core game state
    val moneyAmountUiState: GameMoneyAmountUiState,
    val questionPanelUiState: QuestionPanelUiState,
    val answerOptions: ImmutableList<AnswerOptionUiState>,
    val gameFeatureButtons: ImmutableList<GameFeatureButtonUiState>,

    // Single dialog slot - sealed interface for type-safe dialog state
    val dialog: GameDialog = GameDialog.Hidden,

    // Loading state
    val isLoading: Boolean = false
) {
    companion object {
        val empty = GameScreenUiState(
            moneyAmountUiState = GameMoneyAmountUiState.empty,
            questionPanelUiState = QuestionPanelUiState.empty,
            answerOptions = persistentListOf<AnswerOptionUiState>(),
            gameFeatureButtons = persistentListOf<GameFeatureButtonUiState>(),
            dialog = GameDialog.Hidden,
            isLoading = false
        )
    }
}
