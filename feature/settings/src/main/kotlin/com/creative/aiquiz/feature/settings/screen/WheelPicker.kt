package com.creative.aiquiz.feature.settings.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creative.aiquiz.theme.BeVietnamPro
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private const val VISIBLE_ITEM_COUNT = 5

/**
 * Vertical scroll-wheel picker with snap-to-center behavior.
 * Shows [VISIBLE_ITEM_COUNT] items with the center item highlighted.
 */
@Composable
internal fun WheelPicker(
    items: ImmutableList<String>,
    initialIndex: Int,
    onSelectedChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val halfVisible = VISIBLE_ITEM_COUNT / 2
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    val itemHeightDp = 40.dp
    val totalHeightDp = itemHeightDp * VISIBLE_ITEM_COUNT
    val density = LocalDensity.current
    val itemHeightPx = with(density) { itemHeightDp.toPx() }

    // Track center index as recomposition-triggering state
    var centerIndex by remember { mutableIntStateOf(initialIndex) }

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .map { it.coerceIn(0, items.size - 1) }
            .distinctUntilChanged()
            .collect {
                centerIndex = it
                onSelectedChanged(it)
            }
    }

    val fadeRatio = 1.5f * itemHeightPx

    Box(
        modifier
            .height(totalHeightDp)
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to QzdsPrimitiveColors.Transparent,
                            (fadeRatio / size.height) to QzdsPrimitiveColors.White,
                            (1f - fadeRatio / size.height) to QzdsPrimitiveColors.White,
                            1f to QzdsPrimitiveColors.Transparent
                        )
                    ),
                    blendMode = BlendMode.DstIn
                )
            }
    ) {
        LazyColumn(
            state = listState,
            flingBehavior = flingBehavior,
            modifier = Modifier.matchParentSize()
        ) {
            items(halfVisible) {
                Spacer(Modifier.height(itemHeightDp))
            }

            items(items.size) { index ->
                val isCenter = centerIndex == index
                val animSpec = tween<Float>(durationMillis = QzdsPrimitiveMotion.Medium)
                val colorAnimSpec = tween<Color>(durationMillis = QzdsPrimitiveMotion.Medium)
                val fontSize by animateFloatAsState(
                    targetValue = if (isCenter) 32F else 15F,
                    animationSpec = animSpec
                )
                val fontWeight by animateFloatAsState(
                    targetValue = if (isCenter) 700f else 350f,
                    animationSpec = animSpec
                )
                val color by animateColorAsState(
                    targetValue = if (isCenter) QzdsPrimitiveColors.Purple600 else QzdsPrimitiveColors.Grey400,
                    animationSpec = colorAnimSpec
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(itemHeightDp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = items[index],
                        style = TextStyle(
                            fontFamily = BeVietnamPro,
                            fontWeight = FontWeight(fontWeight.toInt()),
                            fontSize = fontSize.sp
                        ),
                        color = color,
                        textAlign = TextAlign.Center
                    )
                }
            }

            items(halfVisible) {
                Spacer(Modifier.height(itemHeightDp))
            }
        }

        // Center slot dividers
        HorizontalDivider(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(bottom = itemHeightDp),
            thickness = QzdsPrimitiveSpacing.Xxxs,
            color = QzdsPrimitiveColors.Purple100
        )
        HorizontalDivider(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(top = itemHeightDp),
            thickness = QzdsPrimitiveSpacing.Xxxs,
            color = QzdsPrimitiveColors.Purple100
        )
    }
}
