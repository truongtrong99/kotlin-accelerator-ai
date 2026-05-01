package com.creative.aiquiz.feature.leaderboard.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.creative.aiquiz.core.R
import com.creative.aiquiz.ui.component.leaderboard.LeaderBoardProfile
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme

@Composable
fun LeaderBoardFrame(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val borderBrush = remember {
        Brush.verticalGradient(
            listOf(
                QzdsPrimitiveColors.White.copy(alpha = 0.3F),
                QzdsPrimitiveColors.White.copy(alpha = 0.9F),
                QzdsPrimitiveColors.White.copy(alpha = 0.3F),
            )
        )
    }
    Column(
        modifier, verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LeaderBoardTitle(
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp)
        )
        Spacer(Modifier.size(QzdsPrimitiveSpacing.Xs))
        Box(
            Modifier
                .fillMaxSize()
                .weight(1F)
                .border(
                    QzdsPrimitiveSpacing.Xxs,
                    brush = borderBrush,
                    QzdsPrimitiveShape.Lg
                ),
            content = content
        )
    }
}

@Composable
private fun LeaderBoardTitle(modifier: Modifier = Modifier) {
    val decorationModifier = remember {
        Modifier
            .clip(QzdsPrimitiveShape.Lg)
            .background(color = QzdsPrimitiveColors.Yellow500)
            .innerShadow(
                shape = QzdsPrimitiveShape.Lg,
                shadow = Shadow(
                    radius = QzdsPrimitiveSpacing.Md,
                    spread = 4.dp,
                    color = QzdsPrimitiveColors.Yellow50.copy(alpha = 0.88F),
                )
            )
            .wrapContentSize(Alignment.Center)
    }
    Text(
        stringResource(R.string.leaderboard).uppercase(),
        modifier = modifier.then(decorationModifier),
        style = QzdsTheme.typography.h5.copy(
            shadow = androidx.compose.ui.graphics.Shadow(
                blurRadius = 12F, color = QzdsPrimitiveColors.Yellow50
            )
        ),
        color = QzdsPrimitiveColors.White,
    )
}

@Composable
fun LeaderBoardList(
    modifier: Modifier,
    uiState: LeaderBoardListUiState
) {
    LeaderBoardFrame(modifier) {
        AnimatedVisibility(
            visible = uiState.topProfiles.isNotEmpty(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxSize(),
            enter = fadeIn(animationSpec = tween(QzdsPrimitiveMotion.MEDIUM)) +
                slideInVertically(initialOffsetY = { it / 8 }),
            exit = fadeOut(animationSpec = tween(QzdsPrimitiveMotion.SHORT)),
        ) {
            LazyColumn(
                Modifier
                    .padding(QzdsPrimitiveSpacing.Sm)
                    .padding(bottom = QzdsPrimitiveSpacing.Enormous + QzdsPrimitiveSpacing.Sm).clip(
                        QzdsPrimitiveShape.Lg
                    ),
                verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Xs),
                horizontalAlignment = Alignment.Start
            ) {
                items(
                    uiState.topProfiles.size, key = {
                        it
                    },
                    contentType = {
                        0
                    }) { index ->
                    LeaderBoardProfile(
                        Modifier.fillMaxWidth().animateItem(),
                        uiState = uiState.topProfiles[index]
                    )
                }
            }
        }

        LeaderBoardProfile(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(QzdsPrimitiveSpacing.Sm)
                .fillMaxWidth()
                .height(QzdsPrimitiveSpacing.Enormous)
                .animateContentSize(
                    animationSpec = tween(
                        durationMillis = QzdsPrimitiveMotion.MEDIUM,
                        easing = QzdsPrimitiveMotion.EaseStandard,
                    )
                ),
            uiState = uiState.myProfile,
        )
    }
}

@Preview
@Composable
fun LeaderBoardListPreview() {
    LeaderBoardList(
        Modifier
            .fillMaxSize()
            .padding(QzdsPrimitiveSpacing.Md),
        uiState = sampleLeaderBoardListUiState
    )
}
