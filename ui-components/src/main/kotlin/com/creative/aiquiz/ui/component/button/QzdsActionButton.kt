package com.creative.aiquiz.ui.component.button

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.ui.components.R
import com.creative.aiquiz.theme.IconSizeMedium
import com.creative.aiquiz.theme.IconSizeXL
import com.creative.aiquiz.theme.RadiusFull
import com.creative.aiquiz.theme.SpaceMedium
import com.creative.aiquiz.theme.SpaceXXXS
import com.creative.aiquiz.theme.White

@Composable
fun QzdsActionButton(
    modifier: Modifier,
    iconRes: Int,
    contentDescription: String? = null,
    onClick: () -> Unit
) {
    Box(
        modifier
            .size(IconSizeXL)
            .background(
                brush = Brush.linearGradient(
                    listOf(
                        White.copy(alpha = 0.6F),
                        White.copy(alpha = 0.1F),
                    )
                ),
                shape = RoundedCornerShape(RadiusFull)
            )
            .border(SpaceXXXS, White.copy(alpha = 0.1F), RoundedCornerShape(RadiusFull))
            .clip(RoundedCornerShape(RadiusFull))
            .clickable { onClick() }
    ) {
        AsyncImage(iconRes, contentDescription, Modifier.align(Alignment.Center).size(IconSizeMedium))
    }
}

@Preview
@Composable
fun QzdsActionButtonPreview() {
    QzdsActionButton(Modifier.padding(SpaceMedium).size(42.dp, 42.dp), R.drawable.ic_trophy) {

    }
}