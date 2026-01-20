package com.creative.aiquiz.ui.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.creative.aiquiz.R

/**
 * Created by dan on 26/9/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */
 
@Composable
fun UniversalBackground(modifier: Modifier) {
    Box(
        modifier = modifier.fillMaxSize().background(
            brush = Brush.verticalGradient(
                colorStops = listOf(
                    0.0F to Color(0xFF030611),
                    0.14F to Color(0xFF03081F),
                    0.30F to Color(0xFF060F4D),
                    0.38F to Color(0xFF000E8E),
                    0.45F to Color(0xFF0014EB),
                    0.73F to Color(0xFF0A1A90),
                    0.85F to Color(0xFF061130),
                    0.92F to Color(0xFF030A3F),
                    1.0F to Color(0xFF040913)
                ).toTypedArray()
            )
        )
    ) {
        val context = LocalContext.current
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(R.drawable.bgmobile_light_opt)
                .size(256) // Set the target size to load the image at.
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