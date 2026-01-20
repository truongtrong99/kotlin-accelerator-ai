package com.creative.aiquiz.ui.viewmodel.menu

import android.content.Context
import com.creative.aiquiz.ui.launcher.menu.MenuUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

interface IMenuViewModel {
    val menuUiState: StateFlow<MenuUiState>
    val menuUiEvents: SharedFlow<MenuUiEvent>

    fun startNewGame(): Job
    fun navigateToSettings(): Job
    fun navigateToLeaderboard(): Job
    fun signOut(): Job

    // Auth dialog control
    fun signIn(context: Context): Job
    fun showAuthDialog()
    fun dismissAuthDialog()
    fun showSignOutConfirmDialog()
    fun dismissSignOutConfirmDialog()
}