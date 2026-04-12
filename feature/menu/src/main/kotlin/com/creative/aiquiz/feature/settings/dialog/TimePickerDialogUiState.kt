package com.creative.aiquiz.feature.settings.dialog

import androidx.compose.runtime.Immutable

@Immutable
data class TimePickerDialogUiState(
    val visible: Boolean = false,
    val hour: Int = 20,
    val minute: Int = 0
)
