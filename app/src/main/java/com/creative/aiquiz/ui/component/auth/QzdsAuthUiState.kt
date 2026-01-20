package com.creative.aiquiz.ui.component.auth

/**
 * UI state for authentication dialog.
 *
 * Created by dan on 04/01/26
 * Copyright © 2026 Dan Tech. All rights reserved.
 */

data class QzdsAuthUiState(
    val title: String,
    val message: String,
    val signInButtonText: String,
    val dismissButtonText: String,
    val isAuthenticating: Boolean = false,
    val errorMessage: String? = null
)
