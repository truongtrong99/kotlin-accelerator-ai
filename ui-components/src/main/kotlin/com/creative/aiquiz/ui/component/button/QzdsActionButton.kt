package com.creative.aiquiz.ui.component.button

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.ui.components.R
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.ui.component.effect.qzdsBounceClick

@Composable
fun QzdsActionButton(
    modifier: Modifier,
    iconRes: Int,
    contentDescription: String? = null,
    onClick: () -> Unit
) {
    Box(
        modifier
            .size(QzdsPrimitiveIconSize.Xl)
            .background(
                brush = Brush.linearGradient(
                    listOf(
                        QzdsPrimitiveColors.White.copy(alpha = 0.6F),
                        QzdsPrimitiveColors.White.copy(alpha = 0.1F),
                    )
                ),
                shape = QzdsPrimitiveShape.Full
            )
            .border(QzdsPrimitiveSpacing.Xxxs, QzdsPrimitiveColors.White.copy(alpha = 0.1F), QzdsPrimitiveShape.Full)
            .clip(QzdsPrimitiveShape.Full)
            .qzdsBounceClick(onClick = onClick)
    ) {
        AsyncImage(iconRes, contentDescription, Modifier.align(Alignment.Center).size(QzdsPrimitiveIconSize.Md))
    }
}

@Preview
@Composable
fun QzdsActionButtonPreview() {
    QzdsActionButton(Modifier.padding(QzdsPrimitiveSpacing.Md).size(42.dp, 42.dp), R.drawable.ic_trophy) {
    }
}
