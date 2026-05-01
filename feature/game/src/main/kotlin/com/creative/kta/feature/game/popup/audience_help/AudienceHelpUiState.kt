package com.creative.kta.feature.game.popup.audience_help

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList

@Immutable
data class AudienceHelpUiState(
    val listAudienceHelps: ImmutableList<AudienceHelpItemUiState>
)
