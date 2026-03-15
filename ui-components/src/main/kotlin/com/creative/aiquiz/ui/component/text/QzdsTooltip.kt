package com.creative.aiquiz.ui.component.text

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.theme.QzdsTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QzdsTooltip(
    text: String,
    modifier: Modifier = Modifier,
    anchor: @Composable () -> Unit,
) {
    val tokens = QzdsTheme.tooltip

    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = {
            PlainTooltip(
                shape = tokens.containerShape,
                containerColor = tokens.containerColor,
                contentColor = tokens.contentColor,
                shadowElevation = tokens.elevation,
            ) {
                Text(
                    text = text,
                    modifier = Modifier
                        .widthIn(max = tokens.maxWidth)
                        .padding(tokens.contentPadding),
                    style = QzdsTheme.typography.body2Bold,
                )
            }
        },
        state = rememberTooltipState(),
        modifier = modifier,
    ) {
        anchor()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun QzdsTooltipPreview() {
    QzdsTooltip(text = "Tap to start the quiz") {
        Text("Hover me")
    }
}
