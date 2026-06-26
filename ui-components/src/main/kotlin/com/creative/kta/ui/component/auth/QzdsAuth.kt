package com.creative.kta.ui.component.auth

import android.content.Context
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun QzdsAuth(
    modifier: Modifier,
    onSignIn: (Context) -> Unit = {},
    onEmailSignIn: () -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    QzdsAuthCard(modifier = modifier) {
        QzdsAuthContent(
            onSignIn = onSignIn,
            onEmailSignIn = onEmailSignIn,
            onDismiss = onDismiss
        )
    }
}

@Preview
@Composable
private fun QzdsAuthPreview() {
    QzdsAuth(
        Modifier
            .fillMaxWidth()
            .wrapContentHeight()
    )
}
