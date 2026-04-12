package com.creative.aiquiz.feature.menu.dialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.creative.aiquiz.feature.menu.viewmodel.IMenuViewModel
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.ui.component.auth.QzdsAuth

@Composable
internal fun MenuAuthDialog(
    viewModel: IMenuViewModel,
) {
    QzdsAuth(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(QzdsPrimitiveSpacing.Md)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { /* consume clicks on content */ },
        onSignIn = viewModel::signIn,
        onEmailSignIn = viewModel::showEmailAuthDialog,
        onDismiss = viewModel::dismissCurrentDialog,
    )
}
