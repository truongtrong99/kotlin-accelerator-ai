package com.creative.aiquiz.ui.viewmodel.menu

/**
 * One-time UI gameEvents emitted by MenuViewModel.
 * Consumed by UI layer for navigation and messages.
 */
sealed class MenuUiEvent {
    data object NavigateToGame : MenuUiEvent()
    data object NavigateToSettings : MenuUiEvent()
    data object NavigateToLeaderboard : MenuUiEvent()
    data class Message(val message: String) : MenuUiEvent()
}
