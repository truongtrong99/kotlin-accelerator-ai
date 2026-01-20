package com.creative.aiquiz.ui.component.auth

/**
 * UI state for sign-out confirmation dialog.
 *
 * Created by dan on 04/01/26
 * Copyright © 2026 Dan Tech. All rights reserved.
 */

data class QzdsSignOutConfirmUiState(
    val title: String,
    val message: String,
    val confirmButtonText: String,
    val cancelButtonText: String,
    val isLoading: Boolean = false
)
