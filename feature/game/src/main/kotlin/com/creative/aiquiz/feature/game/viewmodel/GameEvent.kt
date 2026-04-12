package com.creative.aiquiz.feature.game.viewmodel

sealed class GameEvent {
    data class ShowMessageDebug(val message: String) : GameEvent()
    data object NavigateToMenu : GameEvent()
    data class ShareResult(val text: String) : GameEvent()
    data object NavigateToPaywall : GameEvent()
}
