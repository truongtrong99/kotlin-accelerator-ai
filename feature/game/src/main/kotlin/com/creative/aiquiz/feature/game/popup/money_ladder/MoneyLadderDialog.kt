package com.creative.aiquiz.feature.game.popup.money_ladder

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.ui.launcher.UniversalBackground
import com.creative.aiquiz.feature.game.dialog.content.MoneyLadderContent
import com.creative.aiquiz.ui.launcher.popup.DialogScaffold
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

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
                .padding(QzdsPrimitiveSpacing.Md),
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
