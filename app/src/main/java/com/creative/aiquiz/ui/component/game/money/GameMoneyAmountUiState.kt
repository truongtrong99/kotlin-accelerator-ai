package com.creative.aiquiz.ui.component.game.money

import com.creative.aiquiz.R
import com.creative.aiquiz.biz.util.toMoneyDisplay

/**
 * Created by dan on 5/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

data class GameMoneyAmountUiState(
    val amount: String,
    val iconRes: Int = R.drawable.ic_money
) {
    companion object {
        val empty = GameMoneyAmountUiState(amount = 0L.toMoneyDisplay())
    }
}