package com.creative.aiquiz.feature.menu.screen

import androidx.compose.runtime.Stable
import com.creative.aiquiz.ui.component.auth.EmailAuthMode

@Stable
sealed class MenuDialogState {

    @Stable
    data object None : MenuDialogState()

    @Stable
    data object Auth : MenuDialogState()

    @Stable
    data class EmailAuth(
        val mode: EmailAuthMode = EmailAuthMode.SIGN_IN,
        val errorMessage: String? = null,
        val successMessage: String? = null
    ) : MenuDialogState()

    @Stable
    data object SignOutConfirm : MenuDialogState()

    @Stable
    data class UpdatePassword(
        val errorMessage: String? = null,
        val successMessage: String? = null
    ) : MenuDialogState()
}
