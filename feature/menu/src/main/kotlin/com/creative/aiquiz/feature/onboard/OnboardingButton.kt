package com.creative.aiquiz.feature.onboard

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState

@Composable
internal fun OnboardingButton(
    text: String,
    color: Color,
    textGlow: Boolean = false,
    onClick: () -> Unit
) {
    QzdsGameButton(
        modifier = Modifier.fillMaxWidth().height(QzdsPrimitiveIconSize.Xxl),
        uiState = QzdsGameButtonUiState(
            text = text.uppercase(),
            color = color,
            textGlow = textGlow
        ),
        onClick = onClick
    )
}