package com.creative.aiquiz.ui.viewmodel.game

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

sealed class GameEvent {
    data class ShowMessageDebug(val message: String) : GameEvent()
    data object NavigateToMenu : GameEvent()
}
