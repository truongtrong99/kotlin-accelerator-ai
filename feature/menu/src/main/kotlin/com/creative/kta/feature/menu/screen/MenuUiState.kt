package com.creative.kta.feature.menu.screen

import androidx.compose.runtime.Stable
import com.creative.kta.ui.component.menu.MenuUserPanelUiState

@Stable
data class MenuContentUiState(
    val userPanelUiState: MenuUserPanelUiState = MenuUserPanelUiState.DEFAULT,
    val isLoading: Boolean = false,
) {
    companion object {
        val empty = MenuContentUiState(
            isLoading = true,
        )
    }
}
