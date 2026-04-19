package com.creative.aiquiz.ui.component.game.money

import androidx.compose.runtime.Immutable
import com.creative.aiquiz.core.util.toMoneyDisplay

@Immutable
data class GameMoneyAmountUiState(
    val amount: String
) {
    companion object {
        val empty = GameMoneyAmountUiState(amount = 0L.toMoneyDisplay())
    }
}