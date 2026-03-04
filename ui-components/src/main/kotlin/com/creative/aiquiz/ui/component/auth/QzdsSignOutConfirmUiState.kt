package com.creative.aiquiz.ui.component.auth

data class QzdsSignOutConfirmUiState(
    val title: String,
    val message: String,
    val confirmButtonText: String,
    val cancelButtonText: String,
    val isLoading: Boolean = false,
    val isEmailAuthenticated: Boolean = false
)
