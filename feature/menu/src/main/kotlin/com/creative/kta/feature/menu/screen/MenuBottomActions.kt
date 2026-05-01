package com.creative.kta.feature.menu.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.creative.kta.core.R
import com.creative.kta.theme.QzdsPrimitiveIconSize
import com.creative.kta.theme.QzdsPrimitiveSpacing
import com.creative.kta.theme.QzdsTheme
import com.creative.kta.ui.component.button.QzdsGameButton
import com.creative.kta.ui.component.button.QzdsGameButtonUiState

@Composable
internal fun MenuBottomActions(
    modifier: Modifier = Modifier,
    onStartGameClick: () -> Unit,
) {
    Column(
        modifier.fillMaxWidth().wrapContentHeight().safeContentPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        QzdsGameButton(
            Modifier
                .fillMaxWidth()
                .height(QzdsPrimitiveIconSize.Massive),
            QzdsGameButtonUiState(
                text = stringResource(R.string.start_game).uppercase(),
                color = QzdsTheme.colors.primary,
                textGlow = true,
            ),
            onClick = onStartGameClick
        )
        Spacer(Modifier.height(QzdsPrimitiveSpacing.Md))
    }
}
