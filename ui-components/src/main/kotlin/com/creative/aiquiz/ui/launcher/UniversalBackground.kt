package com.creative.aiquiz.ui.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.ui.components.R

@Composable
fun UniversalBackground(modifier: Modifier) {
    Box(
        modifier = modifier.fillMaxSize().background(
            brush = Brush.verticalGradient(
                colorStops = listOf(
                    0.0F to QzdsPrimitiveColors.BgGradient1,
                    0.14F to QzdsPrimitiveColors.BgGradient2,
                    0.30F to QzdsPrimitiveColors.BgGradient3,
                    0.38F to QzdsPrimitiveColors.BgGradient4,
                    0.45F to QzdsPrimitiveColors.BgGradient5,
                    0.73F to QzdsPrimitiveColors.BgGradient6,
                    0.85F to QzdsPrimitiveColors.BgGradient7,
                    0.92F to QzdsPrimitiveColors.BgGradient8,
                    1.0F to QzdsPrimitiveColors.BgGradient9
                ).toTypedArray()
            )
        )
    ) {
        val context = LocalContext.current
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(R.drawable.bgmobile_light_opt)
                .size(256)
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Preview
@Composable
fun UniversalBackgroundPreview() {
    UniversalBackground(Modifier)
}
