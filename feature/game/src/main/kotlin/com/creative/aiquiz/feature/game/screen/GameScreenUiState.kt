package com.creative.aiquiz.feature.game.screen

import androidx.compose.runtime.Immutable
import com.creative.aiquiz.ui.component.game.answer.AnswerOptionUiState
import com.creative.aiquiz.ui.component.game.lifeline.GameFeatureButtonUiState
import com.creative.aiquiz.ui.component.game.money.GameMoneyAmountUiState
import com.creative.aiquiz.ui.component.game.question.QuestionPanelUiState
import com.creative.aiquiz.feature.game.dialog.GameDialog
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class GameScreenUiState(
    // Core game state
    val moneyAmountUiState: GameMoneyAmountUiState,
    val questionPanelUiState: QuestionPanelUiState,
    val answerOptions: ImmutableList<AnswerOptionUiState>,
    val gameFeatureButtons: ImmutableList<GameFeatureButtonUiState>,

    // Single dialog slot - sealed interface for type-safe dialog state
    val dialog: GameDialog = GameDialog.Hidden,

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
