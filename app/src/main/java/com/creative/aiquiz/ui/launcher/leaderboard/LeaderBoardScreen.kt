package com.creative.aiquiz.ui.launcher.leaderboard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.R
import com.creative.aiquiz.ui.component.dialog.QzdsInfoDialog
import com.creative.aiquiz.ui.component.dialog.QzdsInfoDialogContent
import com.creative.aiquiz.ui.component.leaderboard.LeaderBoardTopbar
import com.creative.aiquiz.ui.launcher.UniversalBackground
import com.creative.aiquiz.ui.theme.SpaceGiant
import com.creative.aiquiz.ui.theme.SpaceMedium
import com.creative.aiquiz.ui.theme.SpaceSmall
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/**
 * Created by dan on 27/9/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */
 
@Composable
fun LeaderBoardScreen(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {},
) {
    val hazeState = rememberHazeState()
    var showUnderDevDialog by remember { mutableStateOf(true) }

    Box(modifier.hazeSource(hazeState)) {
        UniversalBackground(Modifier.fillMaxWidth())
        Column(
            modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().wrapContentHeight()
        ) {
            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            LeaderBoardTopbar(
                Modifier.fillMaxWidth().padding(horizontal = SpaceSmall),
                onNavigateBack
            )
        }

        AsyncImage(
            model = R.drawable.leader_board_mini,
            null,
            Modifier.safeContentPadding().width(256.dp)
                .align(Alignment.TopCenter),
            contentScale = ContentScale.Inside
        )
        Column(
            modifier = Modifier.fillMaxWidth().fillMaxHeight()
        ) {
            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            LeaderBoardList(
                Modifier
                    .padding(top = SpaceGiant, bottom = SpaceMedium)
                    .padding(horizontal = SpaceSmall),
                sampleLeaderBoardListUiState
            )
        }
    }
    // Under development info dialog
    QzdsInfoDialog(
        content = if (showUnderDevDialog) {
            QzdsInfoDialogContent(
                title = "Coming Soon",
                message = "The Leaderboard feature is currently under development. Stay tuned!",
                buttonText = "Got it"
            )
        } else null,
        hazeState = hazeState,
        onDismiss = onNavigateBack
    )
}

@Preview
@Composable
fun LeaderBoardScreenPreview() {
    LeaderBoardScreen(modifier = Modifier.fillMaxSize())
}