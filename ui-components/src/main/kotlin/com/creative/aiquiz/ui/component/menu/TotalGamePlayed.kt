package com.creative.aiquiz.ui.component.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.creative.aiquiz.ui.components.R
import com.creative.aiquiz.ui.component.text.QzDsAnimatedTextCounter
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme

@Composable
internal fun GamePlayedRect(
    modifier: Modifier,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                color = QzdsPrimitiveColors.White.copy(alpha = 0.1F),
                shape = QzdsPrimitiveShape.Lg
            )
            .border(
                QzdsPrimitiveSpacing.Xxs,
                color = QzdsPrimitiveColors.White.copy(alpha = 0.1F),
                shape = QzdsPrimitiveShape.Lg
            )
            .clip(QzdsPrimitiveShape.Lg)
            .clickable {
                onClick.invoke()
            },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun TotalGamePlayed(modifier: Modifier, uiState: TotalGamePlayedUiState) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Xs)
    ) {
        GamePlayedRect(
            modifier = Modifier.weight(0.5F), {},
        ) {
            AsyncImage(
                model =
                    R.drawable.ic_game_pad, null,
                modifier = Modifier
                    .size(QzdsPrimitiveIconSize.Huge)
                    .align(Alignment.BottomEnd)
                    .graphicsLayer {
                        translationX = 68F
                        translationY = -10F
                        rotationZ = 32F
                    }
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(QzdsPrimitiveSpacing.Md),
                verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Xs)
            ) {
                Text(
                    stringResource(R.string.game_played).uppercase(),
                    style = QzdsTheme.typography.body1Bold.copy(
                        shadow = Shadow(
                            blurRadius = 8F, color = QzdsPrimitiveColors.White
                        )
                    ),
                    color = QzdsPrimitiveColors.White
                )
                QzDsAnimatedTextCounter(
                    modifier = Modifier.wrapContentSize(),
                    count = uiState.gamesPlayed.toLong()
                ) {
                    Text(
                        it.toString(), style = QzdsTheme.typography.h5, color = QzdsPrimitiveColors.Green
                    )
                }
            }
        }

        GamePlayedRect(
            modifier = Modifier.weight(0.5F), {}
        ) {
            AsyncImage(
                model =
                    R.drawable.ic_tropy_purple, null,
                modifier = Modifier
                    .size(QzdsPrimitiveIconSize.Huge)
                    .align(Alignment.BottomEnd)
                    .graphicsLayer {
                        translationX = 68F
                        rotationZ = 25F
                    }
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(QzdsPrimitiveSpacing.Md),
                verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Xs)
            ) {
                Text(
                    stringResource(R.string.question_won).uppercase(), style = QzdsTheme.typography.body1Bold.copy(
                        shadow = Shadow(
                            blurRadius = 8F, color = QzdsPrimitiveColors.White
                        )
                    ), color = QzdsPrimitiveColors.White
                )
                QzDsAnimatedTextCounter(
                    modifier = Modifier.wrapContentSize(),
                    count = uiState.questionCount.toLong()
                ) {
                    Text(
                        it.toString(), style = QzdsTheme.typography.h5, color = QzdsPrimitiveColors.Purple
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun TotalGamePlayedPreview() {
    TotalGamePlayed(
        Modifier
            .fillMaxWidth()
            .height(QzdsPrimitiveSpacing.Massive),
        TotalGamePlayedUiState(
            gamesPlayed = 199,
            questionCount = 42
        )
    )
}