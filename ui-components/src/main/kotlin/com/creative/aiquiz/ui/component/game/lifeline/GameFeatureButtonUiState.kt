package com.creative.aiquiz.ui.component.game.lifeline

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import kotlinx.collections.immutable.ImmutableList

@Immutable
data class GameFeatureButtonUiState(
    val iconUrl: String? = null,
    val iconRes: Int? = null,
    val gradientColors: ImmutableList<Color>? = null,
    val isEnable: Boolean = true,
    val type: GameFeatureButtonType = GameFeatureButtonType.LIFELINE_FIFTY_FIFTY,
    val contentDescription: String? = null,
)

@Stable
enum class GameFeatureButtonType {
    LIFELINE_FIFTY_FIFTY,
    LIFELINE_AUDIENCE_POLL,
    LIFELINE_AI_ASSISTANT,
    WALK_AWAY,
    EXIT_GAME
}