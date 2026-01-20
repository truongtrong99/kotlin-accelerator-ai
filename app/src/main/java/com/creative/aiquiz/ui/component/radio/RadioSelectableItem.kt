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
import com.creative.aiquiz.ui.theme.RadiusLarge
import com.creative.aiquiz.ui.theme.SpaceMedium
import com.creative.aiquiz.ui.theme.SpaceXXXS
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.typographyBody1

/**
 * Created by dan on 28/9/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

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