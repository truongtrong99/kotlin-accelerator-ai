package com.creative.kta.ui.component.auth

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.creative.kta.core.R
import com.creative.kta.theme.QzdsPrimitiveColors
import com.creative.kta.theme.QzdsPrimitiveIconSize
import com.creative.kta.theme.QzdsPrimitiveSpacing
import com.creative.kta.theme.QzdsTheme
import com.creative.kta.ui.component.button.QzdsGameButton
import com.creative.kta.ui.component.button.QzdsGameButtonUiState

@Composable
internal fun QzdsAuthContent(
    onSignIn: (Context) -> Unit,
    onEmailSignIn: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(top = QzdsPrimitiveSpacing.Xxl)
            .padding(top = QzdsPrimitiveSpacing.Md)
            .padding(horizontal = QzdsPrimitiveSpacing.Md)
    ) {
        Text(
            text = stringResource(R.string.sync_progress_message),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = QzdsPrimitiveSpacing.Sm),
            style = QzdsTheme.typography.body1,
            color = QzdsPrimitiveColors.Black600,
            textAlign = TextAlign.Center
        )

        QzdsAuthActions(
            onSignIn = onSignIn,
            onEmailSignIn = onEmailSignIn,
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun ColumnScope.QzdsAuthActions(
    onSignIn: (Context) -> Unit,
    onEmailSignIn: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Spacer(Modifier.height(QzdsPrimitiveSpacing.Md))
    QzdsAuthActionButton(
        modifier = Modifier.padding(horizontal = QzdsPrimitiveSpacing.Md),
        text = stringResource(R.string.sign_in_with_google).uppercase(),
        color = QzdsPrimitiveColors.Purple500,
        onClick = { onSignIn.invoke(context) }
    )

    Spacer(Modifier.height(QzdsPrimitiveSpacing.Sm))
    QzdsAuthActionButton(
        modifier = Modifier.padding(horizontal = QzdsPrimitiveSpacing.Md),
        text = stringResource(R.string.sign_in_with_email).uppercase(),
        color = QzdsPrimitiveColors.Blue500,
        onClick = onEmailSignIn
    )

    Spacer(Modifier.height(QzdsPrimitiveSpacing.Sm))
    QzdsAuthActionButton(
        modifier = Modifier.padding(horizontal = QzdsPrimitiveSpacing.Md),
        text = stringResource(R.string.continue_as_guest).uppercase(),
        color = QzdsPrimitiveColors.Grey700,
        onClick = onDismiss
    )
    Spacer(Modifier.height(QzdsPrimitiveSpacing.Md))
}

@Composable
private fun QzdsAuthActionButton(
    text: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    QzdsGameButton(
        modifier = modifier
            .fillMaxWidth()
            .height(QzdsPrimitiveIconSize.Xxl),
        uiState = QzdsGameButtonUiState(
            text = text,
            color = color,
        ),
        onClick = onClick,
        useEmphasisEffects = false
    )
}
