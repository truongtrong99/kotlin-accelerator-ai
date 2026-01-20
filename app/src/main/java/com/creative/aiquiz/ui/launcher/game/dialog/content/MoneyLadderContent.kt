package com.creative.aiquiz.ui.launcher.game.dialog.content

import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * Individual item in the money ladder.
 *
 * @param index Question level (1-15)
 * @param amount Prize amount displayed (e.g., "$1,000,000")
 * @param isCurrent True if this is the current question level
 * @param isSpecial True if this is a safe haven level (5, 10, 15)
 */
data class MoneyLadderItemContent(
    val index: Int,
    val amount: String,
    val isCurrent: Boolean,
    val isSpecial: Boolean
)

/**
 * Content for Money Ladder overlay.
 * Shows all 15 prize levels with current position highlighted.
 */
data class MoneyLadderContent(
    val items: ImmutableList<MoneyLadderItemContent>
) {
    companion object {
        val sample = MoneyLadderContent(
            items = persistentListOf(
                MoneyLadderItemContent(15, "$1,000,000", isCurrent = false, isSpecial = true),
                MoneyLadderItemContent(14, "$500,000", isCurrent = false, isSpecial = false),
                MoneyLadderItemContent(13, "$250,000", isCurrent = false, isSpecial = false),
                MoneyLadderItemContent(12, "$125,000", isCurrent = false, isSpecial = false),
                MoneyLadderItemContent(11, "$64,000", isCurrent = false, isSpecial = false),
                MoneyLadderItemContent(10, "$32,000", false, isSpecial = true),
                MoneyLadderItemContent(9, "$16,000", isCurrent = false, isSpecial = false),
                MoneyLadderItemContent(8, "$8,000", isCurrent = false, isSpecial = false),
                MoneyLadderItemContent(7, "$4,000", isCurrent = false, isSpecial = false),
                MoneyLadderItemContent(6, "$2,000", isCurrent = false, isSpecial = false),
                MoneyLadderItemContent(5, "$1,000", isCurrent = true, isSpecial = true),
                MoneyLadderItemContent(4, "$500", isCurrent = false, isSpecial = false),
                MoneyLadderItemContent(3, "$300", isCurrent = false, isSpecial = false),
                MoneyLadderItemContent(2, "$200", isCurrent = false, isSpecial = false),
                MoneyLadderItemContent(1, "$100", isCurrent = false, isSpecial = false)
            )
        )
    }
}
