package com.creative.aiquiz.ui.component.radio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme

data class RadioSelectableItemUiState(
    val isSelected: Boolean,
    val text: String
)

@Composable
fun RadioSelectableItem(
    modifier: Modifier,
    uiState: RadioSelectableItemUiState,
    onRadioClicked: (RadioSelectableItemUiState) -> Unit
) {
    Box(
        modifier.background(
            brush = Brush.verticalGradient(
                colors = listOf(QzdsPrimitiveColors.White.copy(alpha = 0.1F), QzdsPrimitiveColors.White.copy(alpha = 0.31F))
            ), shape = QzdsPrimitiveShape.Lg
        ).border(
            QzdsPrimitiveSpacing.Xxxs, brush = Brush.verticalGradient(
                colors = listOf(
                    QzdsPrimitiveColors.White.copy(alpha = 0.3F), QzdsPrimitiveColors.White.copy(alpha = 0.1F)
                )
            ), shape = QzdsPrimitiveShape.Lg
        )
    ) {
        Row(
            Modifier.align(Alignment.CenterStart)
        ) {
            RadioButton(
                uiState.isSelected, {
                    onRadioClicked(uiState)
                },
                Modifier,
                colors = RadioButtonDefaults.colors().copy(
                    selectedColor = QzdsPrimitiveColors.White,
                    unselectedColor = QzdsPrimitiveColors.White
                )
            )
            Text(
                uiState.text, Modifier
                    .wrapContentHeight()
                    .padding(end = QzdsPrimitiveSpacing.Md)
                    .align(Alignment.CenterVertically),
                color = QzdsPrimitiveColors.White, style = QzdsTheme.typography.body1
            )
        }
    }
}

@Preview
@Composable
fun RadioSelectableItemPreview() {
    RadioSelectableItem(
        Modifier
            .fillMaxWidth()
            .wrapContentHeight().padding(QzdsPrimitiveSpacing.Md),
        RadioSelectableItemUiState(true, "5 Minutes")
    ) {}
}