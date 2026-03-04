package com.creative.aiquiz.ui.component.auth

data class QzdsAuthUiState(
    val title: String,
    val message: String,
    val signInButtonText: String,
    val emailSignInButtonText: String,
    val dismissButtonText: String,
    val isAuthenticating: Boolean = false,
    val errorMessage: String? = null
)
