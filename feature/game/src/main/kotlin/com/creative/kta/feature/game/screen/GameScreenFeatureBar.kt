package com.creative.kta.feature.game.screen

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.safeGesturesPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.creative.kta.theme.QzdsPrimitiveIconSize
import com.creative.kta.theme.QzdsPrimitiveSpacing
import com.creative.kta.ui.component.game.lifeline.GameFeatureButton
import com.creative.kta.ui.component.game.lifeline.GameFeatureButtonType
import com.creative.kta.ui.component.game.lifeline.GameFeatureButtonUiState
import kotlinx.collections.immutable.ImmutableList
import com.creative.kta.feature.game.R as GameR

@Composable
internal fun BoxScope.GameScreenFeatureBar(
    gameFeatureButtons: ImmutableList<GameFeatureButtonUiState>,
    onGameFeatureClick: (GameFeatureButtonType) -> Unit
) {
    Row(
        modifier = Modifier.wrapContentWidth().wrapContentHeight()
            .align(Alignment.BottomCenter).safeGesturesPadding()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                alignment = Alignment.Center
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm)
    ) {
        gameFeatureButtons.forEach { buttonState ->
            key(buttonState.type) {
                val description = buttonState.type.toContentDescription()
                GameFeatureButton(
                    modifier = Modifier.size(QzdsPrimitiveIconSize.Xxl),
                    uiState = buttonState.copy(contentDescription = description),
                    onClick = { onGameFeatureClick(buttonState.type) }
                )
            }
        }
    }
}

@Composable
private fun GameFeatureButtonType.toContentDescription(): String = when (this) {
    GameFeatureButtonType.LIFELINE_FIFTY_FIFTY -> stringResource(GameR.string.fifty_fifty)
    GameFeatureButtonType.LIFELINE_AUDIENCE_POLL -> stringResource(GameR.string.audience_help)
    GameFeatureButtonType.LIFELINE_AI_ASSISTANT -> stringResource(GameR.string.ai_assistant)
    GameFeatureButtonType.WALK_AWAY -> stringResource(GameR.string.walk_away)
    GameFeatureButtonType.EXIT_GAME -> stringResource(GameR.string.exit_game)
}
