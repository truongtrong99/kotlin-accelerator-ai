package com.creative.aiquiz.ui.component.game.money

import com.creative.aiquiz.ui.components.R
import com.creative.aiquiz.core.util.toMoneyDisplay

data class GameMoneyAmountUiState(
    val amount: String,
    val iconRes: Int = R.drawable.ic_money
) {
    companion object {
        val empty = GameMoneyAmountUiState(amount = 0L.toMoneyDisplay())
    }
}