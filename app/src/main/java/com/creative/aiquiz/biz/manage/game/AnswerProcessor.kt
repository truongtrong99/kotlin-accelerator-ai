package com.creative.aiquiz.biz.manage.game

import com.creative.aiquiz.biz.repo.question.QuizData
import com.creative.aiquiz.biz.util.GameConfig
import com.creative.aiquiz.biz.util.MoneyCalculator
import timber.log.Timber

/**
 * Handles answer validation and outcome determination.
 * Single responsibility: Process submitted answers.
 *
 * ## Usage
 * ```kotlin
 * val processor = AnswerProcessor(config)
 * val result = processor.processAnswer(answer, question, index, guaranteed)
 * when {
 *     result.isCorrect -> handleCorrectAnswer(result)
 *     result.isTimeout -> handleTimeout()
 *     else -> handleWrongAnswer()
 * }
 * ```
 */
class AnswerProcessor(
    private val config: GameConfig = GameConfig.Default
) {
    companion object {
        private const val TAG = "AnswerProcessor"
        /** Empty string indicates timer timeout */
        const val TIMEOUT_ANSWER = ""
    }

    /**
     * Result of processing an answer.
     *
     * @property isCorrect Whether answer matched correct option
     * @property isTimeout Whether this was a timeout (empty answer)
     * @property newMoneyEarned Amount earned for this question (0 if wrong)
     * @property newGuaranteedAmount Updated guaranteed amount (changes at safe havens)
     * @property isSafeHaven Whether this level is a safe haven
     */
    data class AnswerResult(
        val isCorrect: Boolean,
        val isTimeout: Boolean,
        val newMoneyEarned: Long,
        val newGuaranteedAmount: Long,
        val isSafeHaven: Boolean
    )

    /**
     * Process submitted answer against current question.
     *
     * @param answer The submitted answer text (empty = timeout)
     * @param question Current question
     * @param questionIndex Current question index (0-based)
     * @param currentGuaranteed Current guaranteed amount
     * @return AnswerResult with outcome details
     */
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

    /**
     * Determine if player has more questions after current.
     */
    fun hasMoreQuestions(currentIndex: Int, totalQuestions: Int): Boolean =
        currentIndex < totalQuestions - 1

    /**
     * Check if player can use "Watch Ad" to continue.
     */
    fun canWatchAdToContinue(watchAdCount: Int): Boolean = watchAdCount > 0
}
