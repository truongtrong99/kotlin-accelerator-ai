package com.creative.aiquiz.feature.game.domain.manage

import com.creative.aiquiz.data.repo.question.QuizData
import com.creative.aiquiz.feature.game.domain.util.GameConfig
import com.creative.aiquiz.feature.game.domain.util.MoneyCalculator
import timber.log.Timber

class AnswerProcessor(
    private val config: GameConfig = GameConfig.Default
) {
    companion object {
        private const val TAG = "AnswerProcessor"

        const val TIMEOUT_ANSWER = ""
    }

    data class AnswerResult(
        val isCorrect: Boolean,
        val isTimeout: Boolean,
        val newMoneyEarned: Long,
        val newGuaranteedAmount: Long,
        val isSafeHaven: Boolean
    )

    fun processAnswer(
        answer: String,
        question: QuizData,
        questionIndex: Int,
        currentGuaranteed: Long
    ): AnswerResult {
        val isTimeout = answer == TIMEOUT_ANSWER
        val isCorrect = !isTimeout && answer == question.correctOption

        Timber.tag(TAG).d(
            "processAnswer: answer=%s, correct=%s, isTimeout=%s, isCorrect=%s",
            answer, question.correctOption, isTimeout, isCorrect
        )

        return if (isCorrect) {
            val moneyLadderLevel = config.moneyLadder.getOrNull(questionIndex)
            if (moneyLadderLevel == null) {
                Timber.tag(TAG).e("Invalid money ladder index: %d", questionIndex)
                AnswerResult(
                    isCorrect = false,
                    isTimeout = false,
                    newMoneyEarned = 0L,
                    newGuaranteedAmount = currentGuaranteed,
                    isSafeHaven = false
                )
            } else {
                val newGuaranteed = MoneyCalculator.calculateGuaranteedAmount(
                    currentGuaranteed = currentGuaranteed,
                    levelAmount = moneyLadderLevel.amount,
                    isSafeHaven = moneyLadderLevel.isSafeHaven
                )
                AnswerResult(
                    isCorrect = true,
                    isTimeout = false,
                    newMoneyEarned = moneyLadderLevel.amount,
                    newGuaranteedAmount = newGuaranteed,
                    isSafeHaven = moneyLadderLevel.isSafeHaven
                )
            }
        } else {
            AnswerResult(
                isCorrect = false,
                isTimeout = isTimeout,
                newMoneyEarned = 0L,
                newGuaranteedAmount = currentGuaranteed,
                isSafeHaven = false
            )
        }
    }

    fun hasMoreQuestions(currentIndex: Int, totalQuestions: Int): Boolean =
        currentIndex < totalQuestions - 1

    fun canWatchAdToContinue(watchAdCount: Int): Boolean = watchAdCount > 0
}
