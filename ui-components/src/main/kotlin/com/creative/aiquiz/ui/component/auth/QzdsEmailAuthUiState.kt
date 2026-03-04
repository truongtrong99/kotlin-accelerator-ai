package com.creative.aiquiz.ui.component.auth

enum class EmailAuthMode {
    SIGN_IN,
    SIGN_UP,
    FORGOT_PASSWORD,
    VERIFY_OTP,
    RESET_PASSWORD
}

data class QzdsEmailAuthUiState(
    val mode: EmailAuthMode = EmailAuthMode.SIGN_IN,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)
