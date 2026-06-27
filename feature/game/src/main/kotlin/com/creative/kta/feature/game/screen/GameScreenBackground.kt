package com.creative.kta.feature.game.screen

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.creative.kta.ui.launcher.UniversalBackground
import com.creative.kta.ui.launcher.popup.qzdsHazeSource
import dev.chrisbanes.haze.HazeState

@Composable
internal fun GameScreenBackground(hazeState: HazeState) {
    UniversalBackground(
        Modifier
            .fillMaxSize()
            .qzdsHazeSource(hazeState)
    )
}
