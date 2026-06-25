package com.creative.kta.feature.game.popup.money_ladder

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.creative.kta.ui.launcher.UniversalBackground
import com.creative.kta.feature.game.dialog.content.MoneyLadderContent
import com.creative.kta.ui.launcher.popup.DialogScaffold
import com.creative.kta.ui.launcher.popup.qzdsHazeSource
import com.creative.kta.theme.QzdsPrimitiveSpacing
import dev.chrisbanes.haze.HazeState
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
        UniversalBackground(Modifier.fillMaxSize().qzdsHazeSource(haze))
        MoneyLadderDialog(
            content = MoneyLadderContent.sample,
            hazeState = haze,
            onDismiss = {}
        )
    }
}
