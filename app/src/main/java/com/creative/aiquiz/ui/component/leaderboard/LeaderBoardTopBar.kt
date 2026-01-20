package com.creative.aiquiz.ui.component.leaderboard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.R
import com.creative.aiquiz.ui.component.button.QzdsActionButton

/**
 * Created by dan on 27/9/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */
 
@Composable
fun LeaderBoardTopbar(modifier: Modifier, requestBack : () -> Unit = {}) {
    Box(modifier) {
        QzdsActionButton(
            Modifier.align(Alignment.CenterStart),
            R.drawable.ic_back
        ) {
            requestBack.invoke()
        }
    }
}

@Preview
@Composable
fun LeaderBoardTopbarPreview() {
    LeaderBoardTopbar(Modifier.fillMaxWidth())
}