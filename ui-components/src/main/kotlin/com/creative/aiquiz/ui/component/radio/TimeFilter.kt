package com.creative.aiquiz.ui.component.radio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.ui.components.R
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme

data class TimeFilterUiState(
    val listSelectable: List<RadioSelectableItemUiState>
)

@Composable
fun TimeFilter(modifier: Modifier, uiState: TimeFilterUiState) {
    Column(
        modifier
            .background(
                brush = Brush.verticalGradient(
                    listOf(QzdsPrimitiveColors.Blue500, QzdsPrimitiveColors.Purple500)
                ), shape = QzdsPrimitiveShape.Lg
            )
            .border(
                QzdsPrimitiveSpacing.Xxxs, brush = Brush.verticalGradient(
                    listOf(QzdsPrimitiveColors.White.copy(alpha = 0.3F), QzdsPrimitiveColors.White.copy(alpha = 0.1F))
                ), shape = QzdsPrimitiveShape.Lg
            ).padding(QzdsPrimitiveSpacing.Sm)
    ) {
        Text(
            stringResource(R.string.select_time_limit), Modifier
                .padding(start = QzdsPrimitiveSpacing.Lg, top = QzdsPrimitiveSpacing.Md)
                .fillMaxWidth(),
            color = QzdsPrimitiveColors.White, style = QzdsTheme.typography.h5.copy(
                shadow = Shadow(QzdsPrimitiveColors.White, blurRadius = 2f)
            ),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.padding(QzdsPrimitiveSpacing.Xs))
        repeat(uiState.listSelectable.size) {
            RadioSelectableItem(
                Modifier.fillMaxWidth().wrapContentHeight().padding(QzdsPrimitiveSpacing.Xs),
                uiState.listSelectable[it]
            ) {

            }
        }
    }
}

@Preview
@Composable
fun TimeFilterPreview() {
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