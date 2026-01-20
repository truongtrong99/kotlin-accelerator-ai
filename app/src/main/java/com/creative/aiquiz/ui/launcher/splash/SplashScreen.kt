package com.creative.aiquiz.ui.launcher.splash

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeGesturesPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.creative.aiquiz.R
import com.creative.aiquiz.ui.component.QzdsLinearProgress
import com.creative.aiquiz.ui.component.effect.qzdsGlitchEffect
import com.creative.aiquiz.ui.launcher.UniversalBackground
import com.creative.aiquiz.ui.theme.SpaceLarge
import com.creative.aiquiz.ui.theme.SpaceMedium
import com.creative.aiquiz.ui.theme.SpaceXS
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.typographyBody1Bold
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Created by dan on 26/9/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */
 
@Composable
internal fun SplashScreen(
    modifier: Modifier,
    loadingProgress: Float
) {
    val context = LocalContext.current
    var triggerGlitchLogo by remember { mutableIntStateOf(0) }
    var triggerGlitchText by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        delay(500L)
        triggerGlitchLogo++
        triggerGlitchText++
        delay(Random.nextLong(2000, 3001))
        triggerGlitchText++
        triggerGlitchLogo++
    }

    Box(modifier.fillMaxSize()) {
        UniversalBackground(modifier.fillMaxSize())
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(R.drawable.logo_splash_vector)
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset(y = 100.dp)
                .width(300.dp)
                .align(Alignment.Center).qzdsGlitchEffect(triggerGlitchLogo)
        )
        Column(
            modifier = Modifier
                .safeGesturesPadding()
                .align(Alignment.BottomCenter)
                .padding(SpaceMedium)
        ) {
            Text(
                stringResource(R.string.knowledge_is_power),
                modifier = Modifier.align(Alignment.CenterHorizontally).qzdsGlitchEffect(triggerGlitchText),
                color = White,
                style = typographyBody1Bold
            )
            Spacer(modifier = Modifier.height(SpaceXS))
            QzdsLinearProgress(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(SpaceLarge),
                progress = loadingProgress
            )
        }
    }
}

@Preview
@Composable
fun SplashScreenPreview() {
    // Preview with static progress using pure composable
    SplashScreen(
        modifier = Modifier.fillMaxSize(),
        loadingProgress = 0.69F
    )
}