package com.creative.aiquiz.feature.game.domain.util

import com.creative.aiquiz.feature.game.domain.manage.MoneyLadderLevel
import kotlin.math.max

object MoneyCalculator {

    fun walkAwayAmount(guaranteedAmount: Long, moneyEarned: Long): Long = if (guaranteedAmount > 0L) max(guaranteedAmount, moneyEarned) else 0L

    fun levelAmount(moneyLadder: List<MoneyLadderLevel>, level: Int): Long? =
        moneyLadder.getOrNull(level)?.amount

    fun isSafeHaven(moneyLadder: List<MoneyLadderLevel>, level: Int): Boolean =
        moneyLadder.getOrNull(level)?.isSafeHaven == true

    fun calculateGuaranteedAmount(
        currentGuaranteed: Long,
        levelAmount: Long,
        isSafeHaven: Boolean
    ): Long = if (isSafeHaven) levelAmount else currentGuaranteed
}
