package com.creative.aiquiz.feature.menu.dialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.creative.aiquiz.ui.launcher.popup.defaultHazeStyle
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
internal fun DialogHazeBox(
    hazeState: HazeState,
    onBackdropClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        Modifier.Companion
            .fillMaxSize()
            .hazeEffect(hazeState, style = defaultHazeStyle)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onBackdropClick() },
        contentAlignment = Alignment.Center,
        content = content
    )
}