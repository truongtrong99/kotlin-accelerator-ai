package com.creative.aiquiz.ui.launcher.popup.money_ladder

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.ui.launcher.UniversalBackground
import com.creative.aiquiz.ui.launcher.game.dialog.content.MoneyLadderContent
import com.creative.aiquiz.ui.launcher.popup.DialogScaffold
import com.creative.aiquiz.ui.theme.SpaceMedium
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/**
 * Created by dan on 07/11/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

@Composable
internal fun MoneyLadderDialog(
    content: MoneyLadderContent?,
    hazeState: HazeState,
    onDismiss: () -> Unit
) {
    DialogScaffold(
        content = content,
        hazeState = hazeState,
        onBackdropClick = onDismiss
    ) { safeContent ->
        MoneyLadderPopupContent(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(SpaceMedium),
            content = safeContent
        )
    }
}

@Preview
@Composable
private fun MoneyLadderDialogPreview() {
    Box(Modifier.fillMaxSize()) {
        val haze = rememberHazeState()
        UniversalBackground(Modifier.fillMaxSize().hazeSource(haze))
        MoneyLadderDialog(
            content = MoneyLadderContent.sample,
            hazeState = haze,
            onDismiss = {}
        )
    }
}
