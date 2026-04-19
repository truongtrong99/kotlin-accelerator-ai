package com.creative.aiquiz.feature.game.dialog

import androidx.compose.runtime.Immutable
import com.creative.aiquiz.feature.game.dialog.content.AIAssistantContent
import com.creative.aiquiz.feature.game.dialog.content.AIExplanationContent
import com.creative.aiquiz.feature.game.dialog.content.ConfirmExitGameContent
import com.creative.aiquiz.feature.game.dialog.content.ConfirmWalkAwayContent
import com.creative.aiquiz.feature.game.dialog.content.GameEndedContent
import com.creative.aiquiz.feature.game.dialog.content.GameVictoryContent
import com.creative.aiquiz.feature.game.dialog.content.MoneyLadderContent
import com.creative.aiquiz.feature.game.popup.audience_help.AudienceHelpUiState
@Immutable
sealed interface GameDialog {

    data object Hidden : GameDialog

    data class AIAssistant(val content: AIAssistantContent) : GameDialog

    data class AIExplanation(val content: AIExplanationContent) : GameDialog

    data class GameEnded(val content: GameEndedContent) : GameDialog

    data class GameVictory(val content: GameVictoryContent) : GameDialog

    data class MoneyLadder(val content: MoneyLadderContent) : GameDialog

    data class ConfirmWalkAway(val content: ConfirmWalkAwayContent) : GameDialog

    data class ConfirmExitGame(val content: ConfirmExitGameContent) : GameDialog

    data class AudiencePoll(val content: AudienceHelpUiState) : GameDialog
}
