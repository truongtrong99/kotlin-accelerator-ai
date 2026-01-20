package com.creative.aiquiz.ui.component.radio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.R
import com.creative.aiquiz.ui.theme.Blue500
import com.creative.aiquiz.ui.theme.AppTheme
import com.creative.aiquiz.ui.theme.Purple500
import com.creative.aiquiz.ui.theme.RadiusLarge
import com.creative.aiquiz.ui.theme.SpaceLarge
import com.creative.aiquiz.ui.theme.SpaceMedium
import com.creative.aiquiz.ui.theme.SpaceSmall
import com.creative.aiquiz.ui.theme.SpaceXS
import com.creative.aiquiz.ui.theme.SpaceXXXS
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.typographyH5

/**
 * Created by dan on 28/9/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

data class TimeFilterUiState(
    val listSelectable: List<RadioSelectableItemUiState>
)

@Composable
fun TimeFilter(modifier: Modifier, uiState: TimeFilterUiState) {
    Column(
        modifier
            .background(
                brush = Brush.verticalGradient(
                    listOf(Blue500, Purple500)
                ), shape = RoundedCornerShape(RadiusLarge)
            )
            .border(
                SpaceXXXS, brush = Brush.verticalGradient(
                    listOf(White.copy(alpha = 0.3F), White.copy(alpha = 0.1F))
                ), shape = RoundedCornerShape(RadiusLarge)
            ).padding(SpaceSmall)
    ) {
        Text(
            stringResource(R.string.select_time_limit), Modifier
                .padding(start = SpaceLarge, top = SpaceMedium)
                .fillMaxWidth(),
            color = White, style = typographyH5.copy(
                shadow = Shadow(White, blurRadius = 2f)
            ),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.padding(SpaceXS))
        repeat(uiState.listSelectable.size) {
            RadioSelectableItem(
                Modifier.fillMaxWidth().wrapContentHeight().padding(SpaceXS),
                uiState.listSelectable[it]
            ) {

            }
        }
    }
}

@Preview
@Composable
fun TimeFilterPreview() {
    AppTheme {
        TimeFilter(
            Modifier.fillMaxWidth().wrapContentHeight(),
            uiState = TimeFilterUiState(
                listSelectable = listOf(
                    RadioSelectableItemUiState(true, "Weekly"),
                    RadioSelectableItemUiState(false, "Monthly"),
                    RadioSelectableItemUiState(false, "All Time"),
                )
            )
        )
    }
}