package com.creative.aiquiz.feature.menu.screen

import com.creative.aiquiz.domain.manage.user.UserProfile

enum class MenuAuthStatus {
    GUEST,
    AUTHENTICATED,
}

data class MenuUiState(
    val isLoading: Boolean,
    val userProfile: UserProfile,
    // Auth status for button state rendering (sign in vs signed in)
    val authStatus: MenuAuthStatus = MenuAuthStatus.GUEST,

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
