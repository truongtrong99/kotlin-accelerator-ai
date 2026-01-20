package com.creative.aiquiz.biz.util

import com.creative.aiquiz.biz.manage.game.MoneyLadderLevel
import kotlin.math.max

/**
 * Single source of truth for money calculations in the quiz game.
 * Eliminates duplication of max(guaranteed, earned) logic.
 *
 * All money-related calculations should go through this object
 * to ensure consistent behavior.
 */
object MoneyCalculator {

    /**
     * Calculate walk away amount - max of guaranteed and earned.
     * Used when player walks away or finishes the game.
     *
     * @param guaranteedAmount The safe haven amount (won't lose)
     * @param moneyEarned The current earned amount (may lose if wrong)
     * @return The amount player takes home
     */
    fun walkAwayAmount(guaranteedAmount: Long, moneyEarned: Long): Long = if (guaranteedAmount > 0L) max(guaranteedAmount, moneyEarned) else 0L

    /**
     * Get money amount for specific level from ladder.
     *
     * @param moneyLadder The list of money levels
     * @param level The question level (0-indexed)
     * @return The amount for that level, or null if invalid
     */
    fun levelAmount(moneyLadder: List<MoneyLadderLevel>, level: Int): Long? =
        moneyLadder.getOrNull(level)?.amount

    /**
     * Check if level is a safe haven (guaranteed money point).
     *
     * @param moneyLadder The list of money levels
     * @param level The question level (0-indexed)
     * @return true if this level is a safe haven
     */
    fun isSafeHaven(moneyLadder: List<MoneyLadderLevel>, level: Int): Boolean =
        moneyLadder.getOrNull(level)?.isSafeHaven == true

    /**
     * Calculate guaranteed amount after answering correctly.
     * If player is at safe haven, guaranteed becomes the level amount.
     *
     * @param currentGuaranteed Current guaranteed amount
     * @param levelAmount Amount for the current level
     * @param isSafeHaven Whether current level is a safe haven
     * @return New guaranteed amount
     */
    fun calculateGuaranteedAmount(
        currentGuaranteed: Long,
        levelAmount: Long,
        isSafeHaven: Boolean
    ): Long = if (isSafeHaven) levelAmount else currentGuaranteed
}
