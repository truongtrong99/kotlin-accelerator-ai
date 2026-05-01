package com.creative.kta.ui.component.game.money

import androidx.compose.runtime.Immutable
import com.creative.kta.core.util.toMoneyDisplay

@Immutable
data class GameMoneyAmountUiState(
    val amount: String
) {
    companion object {
        val empty = GameMoneyAmountUiState(amount = 0L.toMoneyDisplay())
    }
}