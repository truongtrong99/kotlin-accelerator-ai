package com.creative.kta.ui.component.auth

import androidx.compose.runtime.Immutable

@Immutable
data class QzdsUpdatePasswordUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)
