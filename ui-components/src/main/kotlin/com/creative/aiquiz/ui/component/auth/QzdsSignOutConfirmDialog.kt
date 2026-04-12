package com.creative.aiquiz.ui.component.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing

@Composable
fun QzdsSignOutConfirmDialog(
    modifier: Modifier = Modifier,
    uiState: QzdsSignOutConfirmUiState,
    onConfirm: () -> Unit,
    onUpdatePassword: () -> Unit = {},
    onDismiss: () -> Unit,
) {
    QzdsSignOutConfirm(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(QzdsPrimitiveSpacing.Md)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { /* consume clicks on content */ },
        uiState = uiState,
        onConfirm = onConfirm,
        onUpdatePassword = onUpdatePassword,
        onCancel = onDismiss
    )
}

@Preview
@Composable
private fun QzdsSignOutConfirmDialogPreview() {
    QzdsSignOutConfirmDialog(
        uiState = QzdsSignOutConfirmUiState(),
        onConfirm = {},
        onDismiss = {},
        modifier = Modifier.padding(QzdsPrimitiveSpacing.Md)
    )
}
