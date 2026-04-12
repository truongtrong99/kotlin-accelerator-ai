package com.creative.aiquiz.ui.component.auth

import androidx.annotation.StringRes
import com.creative.aiquiz.core.R

enum class EmailAuthMode(@param:StringRes val titleRes: Int) {
    SIGN_IN(R.string.sign_in),
    SIGN_UP(R.string.create_account),
    FORGOT_PASSWORD(R.string.reset_password),
    VERIFY_OTP(R.string.verify_code),
    RESET_PASSWORD(R.string.new_password)
}

data class QzdsEmailAuthUiState(
    val mode: EmailAuthMode = EmailAuthMode.SIGN_IN,
    val errorMessage: String? = null,
    val successMessage: String? = null
)
