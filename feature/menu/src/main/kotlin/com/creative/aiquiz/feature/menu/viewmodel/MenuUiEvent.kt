package com.creative.aiquiz.feature.menu.viewmodel

sealed class MenuUiEvent {
    data object NavigateToGame : MenuUiEvent()
    data object NavigateToSettings : MenuUiEvent()
    data object NavigateToLeaderboard : MenuUiEvent()
    data class Message(val message: String) : MenuUiEvent()
}
