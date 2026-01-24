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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.creative.aiquiz.ui.component.QzdsLinearProgress
import com.creative.aiquiz.theme.Black
import com.creative.aiquiz.theme.Purple50
import com.creative.aiquiz.theme.SpaceSmall
import com.creative.aiquiz.theme.typographyBody1Bold

data class AudienceHelpItemUiState(
    val option: String,
    val percentage: String,
    val progress: Float
)

@Composable
fun AudienceHelpItem(modifier: Modifier, uiState: AudienceHelpItemUiState) {
    Row(
        modifier = modifier.padding(horizontal = SpaceSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Text(
            uiState.option,
            modifier = Modifier.wrapContentSize(),
            style = typographyBody1Bold,
            textAlign = TextAlign.Center,
            color = Black
        )
        QzdsLinearProgress(
            Modifier.weight(1F).fillMaxHeight().padding(horizontal = SpaceSmall),
            uiState.progress
        )
        Text(
            uiState.percentage,
            modifier = Modifier.wrapContentSize(),
            style = typographyBody1Bold,
            textAlign = TextAlign.Center,
            color = Black
        )
    }
}

@Preview
@Composable
fun AudienceHelpItemPreview() {
    AudienceHelpItem(
        Modifier.background(color = Purple50).fillMaxWidth().height(69.dp).padding(vertical = SpaceSmall),
        AudienceHelpItemUiState("A", "30%", 0.3F)
    )
}