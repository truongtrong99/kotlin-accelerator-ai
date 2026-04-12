package com.creative.aiquiz.feature.menu.viewmodel

sealed class MenuUiEvent {
    data class NavigateToGame(val category: String? = null, val isPractice: Boolean = false) : MenuUiEvent()

    data class Message(val message: String) : MenuUiEvent()
    data object NavigateToPaywall : MenuUiEvent()
    data object NavigateToDailyGame : MenuUiEvent()
}
