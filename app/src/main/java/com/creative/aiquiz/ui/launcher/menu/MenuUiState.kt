package com.creative.aiquiz.ui.launcher.menu

import com.creative.aiquiz.biz.manage.user.UserProfile

/**
 * Created by dan on 26/9/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

/**
 * Simplified auth status for Menu UI rendering.
 * Derived from AuthState in MenuViewModel.
 */
enum class MenuAuthStatus {
    GUEST,
    AUTHENTICATED,
}

data class MenuUiState(
    val isLoading: Boolean,
    val userProfile: UserProfile,
    // Auth status for button state rendering (sign in vs signed in)
    val authStatus: MenuAuthStatus = MenuAuthStatus.GUEST,
    // Current dialog state (enforces mutual exclusivity)
    val dialogState: MenuDialogState = MenuDialogState.None
) {
    companion object {
        val empty = MenuUiState(
            isLoading = true,
            userProfile = UserProfile.createDefault(),
            authStatus = MenuAuthStatus.GUEST
        )
    }
}
