package com.creative.aiquiz.feature.game.popup.audience_help

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.creative.aiquiz.ui.component.QzdsLinearProgress
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme

@Immutable
data class AudienceHelpItemUiState(
    val option: String,
    val percentage: String,
    val progress: Float
)

@Composable
fun AudienceHelpItem(modifier: Modifier, uiState: AudienceHelpItemUiState) {
    Row(
        modifier = modifier.padding(horizontal = QzdsPrimitiveSpacing.Sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Text(
            uiState.option,
            modifier = Modifier.wrapContentSize(),
            style = QzdsTheme.typography.body1Bold,
            textAlign = TextAlign.Center,
            color = QzdsPrimitiveColors.Black
        )
        QzdsLinearProgress(
            Modifier.weight(1F).fillMaxHeight().padding(horizontal = QzdsPrimitiveSpacing.Sm),
            uiState.progress
        )
        Text(
            uiState.percentage,
            modifier = Modifier.wrapContentSize(),
            style = QzdsTheme.typography.body1Bold,
            textAlign = TextAlign.Center,
            color = QzdsPrimitiveColors.Black
        )
    }
}

@Preview
@Composable
fun AudienceHelpItemPreview() {
    AudienceHelpItem(
        Modifier.background(color = QzdsPrimitiveColors.Purple50).fillMaxWidth().height(69.dp).padding(vertical = QzdsPrimitiveSpacing.Sm),
        AudienceHelpItemUiState("A", "30%", 0.3F)
    )
}
