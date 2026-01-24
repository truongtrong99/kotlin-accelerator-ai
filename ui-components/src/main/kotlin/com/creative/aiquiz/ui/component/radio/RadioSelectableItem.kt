package com.creative.aiquiz.ui.component.radio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.theme.RadiusLarge
import com.creative.aiquiz.theme.SpaceMedium
import com.creative.aiquiz.theme.SpaceXXXS
import com.creative.aiquiz.theme.White
import com.creative.aiquiz.theme.typographyBody1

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
                colors = listOf(White.copy(alpha = 0.1F), White.copy(alpha = 0.31F))
            ), shape = RoundedCornerShape(RadiusLarge)
        ).border(
            SpaceXXXS, brush = Brush.verticalGradient(
                colors = listOf(
                    White.copy(alpha = 0.3F), White.copy(alpha = 0.1F)
                )
            ), shape = RoundedCornerShape(RadiusLarge)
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
                    selectedColor = White,
                    unselectedColor = White
                )
            )
            Text(
                uiState.text, Modifier
                    .wrapContentHeight()
                    .padding(end = SpaceMedium)
                    .align(Alignment.CenterVertically),
                color = White, style = typographyBody1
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
            .wrapContentHeight().padding(SpaceMedium),
        RadioSelectableItemUiState(true, "5 Minutes")
    ) {}
}