package com.creative.aiquiz.ui.component.menu

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.creative.aiquiz.core.R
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
fun TotalGamePlayed(modifier: Modifier, uiState: TotalGamePlayedUiState, onHistoryClick: () -> Unit = {}) {
    Column(verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Xs)) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Xs)
    ) {
        GamePlayedRect(
            modifier = Modifier.weight(0.5F), onHistoryClick,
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
                Text(
                    uiState.gamesPlayed.toString(),
                    style = QzdsTheme.typography.h5,
                    color = QzdsPrimitiveColors.Green
                )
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
                Text(
                    uiState.questionCount.toString(),
                    style = QzdsTheme.typography.h5,
                    color = QzdsPrimitiveColors.Purple
                )
            }
        }
    }

    AnimatedVisibility(
        visible = uiState.currentStreak > 0,
        enter = fadeIn(tween(QzdsPrimitiveMotion.LONG)) + expandVertically(tween(QzdsPrimitiveMotion.LONG)),
        exit = fadeOut(tween(QzdsPrimitiveMotion.MEDIUM)) + shrinkVertically(tween(QzdsPrimitiveMotion.MEDIUM))
    ) {
        GamePlayedRect(
            modifier = Modifier
                .fillMaxWidth()
                .height(QzdsPrimitiveSpacing.Huge),
            onClick = {}
        ) {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(horizontal = QzdsPrimitiveSpacing.Md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm)
            ) {
                val flameTransition = rememberInfiniteTransition(label = "flame")
                val flameWiggle by flameTransition.animateFloat(
                    initialValue = -5f,
                    targetValue = 5f,
                    animationSpec = infiniteRepeatable(
                        tween(600, easing = LinearEasing),
                        RepeatMode.Reverse
                    ),
                    label = "flameWiggle",
                )
                val flameScale by flameTransition.animateFloat(
                    initialValue = 1f,
                    targetValue = 1.1f,
                    animationSpec = infiniteRepeatable(
                        tween(800, easing = LinearEasing),
                        RepeatMode.Reverse
                    ),
                    label = "flameScale",
                )
                Text(
                    "\uD83D\uDD25",
                    style = QzdsTheme.typography.h4,
                    modifier = Modifier.graphicsLayer {
                        rotationZ = flameWiggle
                        scaleX = flameScale
                        scaleY = flameScale
                    }
                )
                Text(
                    "${uiState.currentStreak} DAY STREAK",
                    style = QzdsTheme.typography.body1Bold.copy(
                        shadow = Shadow(blurRadius = 8F, color = QzdsPrimitiveColors.White)
                    ),
                    color = QzdsPrimitiveColors.White
                )
            }
        }
    }

    AnimatedVisibility(
        visible = uiState.bestScore.isNotEmpty(),
        enter = fadeIn(tween(QzdsPrimitiveMotion.LONG)) + expandVertically(tween(QzdsPrimitiveMotion.LONG)),
        exit = fadeOut(tween(QzdsPrimitiveMotion.MEDIUM)) + shrinkVertically(tween(QzdsPrimitiveMotion.MEDIUM))
    ) {
        GamePlayedRect(
            modifier = Modifier
                .fillMaxWidth()
                .height(QzdsPrimitiveSpacing.Huge),
            onClick = {}
        ) {
            AsyncImage(
                model = R.drawable.ic_money,
                "Best score icon",
                modifier = Modifier
                    .size(QzdsPrimitiveIconSize.Huge)
                    .align(Alignment.CenterEnd)
                    .graphicsLayer {
                        translationX = 48F
                        rotationZ = -15F
                    }
            )
            Row(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(horizontal = QzdsPrimitiveSpacing.Md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm)
            ) {
                Text(
                    "BEST SCORE",
                    style = QzdsTheme.typography.body1Bold.copy(
                        shadow = Shadow(blurRadius = 8F, color = QzdsPrimitiveColors.White)
                    ),
                    color = QzdsPrimitiveColors.White
                )
                Text(
                    uiState.bestScore,
                    style = QzdsTheme.typography.h5,
                    color = QzdsPrimitiveColors.Yellow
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