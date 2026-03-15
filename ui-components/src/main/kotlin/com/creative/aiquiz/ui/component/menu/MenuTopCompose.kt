package com.creative.aiquiz.ui.component.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.ui.components.R
import com.creative.aiquiz.ui.component.button.QzdsActionButton
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize

@Composable
fun MenuTopCompose(
    modifier: Modifier,
    onLeaderboardClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    Box(modifier) {

        QzdsActionButton(
            Modifier.size(QzdsPrimitiveIconSize.Xl),
            iconRes = R.drawable.ic_trophy
        ) {
            onLeaderboardClick()
        }

        QzdsActionButton(
            Modifier.align(Alignment.TopEnd).size(QzdsPrimitiveIconSize.Xl),
            iconRes = R.drawable.ic_setting
        ) {
            onSettingsClick()
        }
    }
}

@Preview
@Composable
fun MenuTopComposePreview() {
    MenuTopCompose(
        Modifier.fillMaxWidth().background(Color.DarkGray)
    )
}
