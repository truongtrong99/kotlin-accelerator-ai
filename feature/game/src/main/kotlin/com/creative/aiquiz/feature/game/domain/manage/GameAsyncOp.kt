package com.creative.aiquiz.feature.game.domain.manage

import dev.drekt.core.DreAsyncOp

/**
 * Async I/O operations returned by [GameStateMachine.reduce].
 * Max 1 per reduce call. Executed and orchestrated solely by ViewModel.
 */
sealed interface GameAsyncOp : DreAsyncOp {
    data object LoadGame : GameAsyncOp
    data class ProcessAnswer(val answer: String) : GameAsyncOp
    data class ShowExplanation(val isCorrect: Boolean, val wrongAnswer: String?) : GameAsyncOp
    data object LoadNextQuestion : GameAsyncOp
    data object RequestFiftyFifty : GameAsyncOp
    data object RequestAudiencePoll : GameAsyncOp
    data object RequestAIAssistant : GameAsyncOp
}
