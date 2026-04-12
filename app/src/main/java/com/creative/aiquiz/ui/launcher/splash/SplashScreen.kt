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
import com.creative.aiquiz.core.R
import com.creative.aiquiz.ui.component.QzdsLinearProgress
import com.creative.aiquiz.ui.component.effect.qzdsGlitchEffect
import com.creative.aiquiz.ui.launcher.UniversalBackground
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import kotlinx.coroutines.delay
import kotlin.random.Random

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
            contentDescription = stringResource(R.string.knowledge_is_power),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset(y = QzdsPrimitiveSpacing.Enormous)
                .width(300.dp)
                .align(Alignment.Center).qzdsGlitchEffect(triggerGlitchLogo)
        )
        Column(
            modifier = Modifier
                .safeGesturesPadding()
                .align(Alignment.BottomCenter)
                .padding(QzdsPrimitiveSpacing.Md)
        ) {
            Text(
                stringResource(R.string.knowledge_is_power),
                modifier = Modifier.align(Alignment.CenterHorizontally).qzdsGlitchEffect(triggerGlitchText),
                color = QzdsPrimitiveColors.White,
                style = QzdsTheme.typography.body1Bold
            )
            Spacer(modifier = Modifier.height(QzdsPrimitiveSpacing.Xs))
            QzdsLinearProgress(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(QzdsPrimitiveSpacing.Lg),
                progress = loadingProgress
            )
        }
    }
}

@Preview
@Composable
fun SplashScreenPreview() {

    SplashScreen(
        modifier = Modifier.fillMaxSize(),
        loadingProgress = 0.69F
    )
}