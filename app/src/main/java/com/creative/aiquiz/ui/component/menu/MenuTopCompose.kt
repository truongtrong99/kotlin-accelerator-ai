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
import com.creative.aiquiz.R
import com.creative.aiquiz.ui.component.button.QzdsActionButton
import com.creative.aiquiz.ui.theme.IconSizeXL

/**
 * Created by dan on 26/9/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

@Composable
fun MenuTopCompose(
    modifier: Modifier,
    onLeaderboardClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    Box(modifier) {
        // Left: Leaderboard button
        QzdsActionButton(
            Modifier.size(IconSizeXL),
            iconRes = R.drawable.ic_trophy
        ) {
            onLeaderboardClick()
        }

        // Right: Settings only (auth moved to MenuUserPanel)
        QzdsActionButton(
            Modifier.align(Alignment.TopEnd).size(IconSizeXL),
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
