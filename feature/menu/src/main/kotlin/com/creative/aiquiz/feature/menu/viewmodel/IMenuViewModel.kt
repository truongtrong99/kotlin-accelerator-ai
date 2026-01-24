package com.creative.aiquiz.feature.menu.viewmodel

import android.content.Context
import com.creative.aiquiz.feature.menu.screen.MenuUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface IMenuViewModel {
    val menuUiState: StateFlow<MenuUiState>
    val menuUiEvents: SharedFlow<MenuUiEvent>

    fun startNewGame(): Job
    fun navigateToSettings(): Job
    fun navigateToLeaderboard(): Job
    fun signOut(): Job

    fun signIn(context: Context): Job
    fun showAuthDialog()
    fun dismissAuthDialog()
    fun showSignOutConfirmDialog()
    fun dismissSignOutConfirmDialog()
}
