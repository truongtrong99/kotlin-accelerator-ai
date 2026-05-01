package com.creative.kta.feature.onboard

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.creative.kta.theme.QzdsPrimitiveColors
import com.creative.kta.theme.QzdsPrimitiveIconSize
import com.creative.kta.ui.component.button.QzdsGameButton
import com.creative.kta.ui.component.button.QzdsGameButtonUiState

@Composable
internal fun OnboardingSkipButton(
    text: String,
    isEnable: Boolean,
    onClick: () -> Unit
) {
    QzdsGameButton(
        modifier = Modifier.fillMaxWidth().height(QzdsPrimitiveIconSize.Xxl),
        uiState = QzdsGameButtonUiState(
            text = text.uppercase(),
            color = QzdsPrimitiveColors.Grey600,
            isEnable = isEnable
        ),
        onClick = onClick
    )
}