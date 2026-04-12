package com.creative.aiquiz.feature.settings.screen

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
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.creative.aiquiz.theme.BeVietnamPro
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged

private const val VISIBLE_ITEM_COUNT = 5
val itemHeightDp = 40.dp

@Composable
internal fun WheelPicker(
    items: ImmutableList<String>,
    initialIndex: Int,
    onSelectedChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val halfVisible = remember { VISIBLE_ITEM_COUNT / 2 }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    val totalHeightDp = remember { itemHeightDp * VISIBLE_ITEM_COUNT }
    val itemHeightPx = remember { with(density) { itemHeightDp.toPx() } }
    val fadeRatio = remember { 1.5f * itemHeightPx }

    val baseTextStyle = remember {
        TextStyle(
            fontFamily = BeVietnamPro,
            fontWeight = FontWeight.Black,
            fontSize = 32.sp,
            textAlign = TextAlign.Center
        )
    }

    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }
            .distinctUntilChanged()
            .collectLatest { scrolling ->
                if (!scrolling) {
                    val settled = listState.firstVisibleItemIndex.coerceIn(0, items.size - 1)
                    onSelectedChanged(settled)
                }
            }
    }

    Box(
        modifier.height(totalHeightDp)
    ) {
        LazyColumn(
            state = listState,
            flingBehavior = flingBehavior,
            modifier = Modifier.matchParentSize()
        ) {
            items(halfVisible) {
                Spacer(Modifier.height(itemHeightDp))
            }

            items(items.size, key = { it }, contentType = {0}) { index ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(itemHeightDp)
                        .graphicsLayer {
                            val info = listState.layoutInfo
                            val viewportCenter = info.viewportStartOffset + info.viewportSize.height / 2f
                            val itemInfo = info.visibleItemsInfo.firstOrNull { it.index == index + halfVisible }
                            val itemCenter = itemInfo?.let { it.offset + it.size / 2f } ?: viewportCenter

                            val signedDistance = ((itemCenter - viewportCenter) / itemHeightPx).coerceIn(-2f, 2f)
                            val absDistance = kotlin.math.abs(signedDistance)
                            val easedFraction = absDistance * absDistance * 0.25f

                            val scaleAndAlpha = lerp(1f, 0.3f, easedFraction)
                            scaleX = scaleAndAlpha
                            scaleY = scaleAndAlpha
                            alpha = scaleAndAlpha

                            rotationX = signedDistance * -18f
                            translationY = signedDistance * 2f
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = items[index],
                        style = baseTextStyle,
                        color = QzdsPrimitiveColors.Purple600
                    )
                }
            }

            items(halfVisible) {
                Spacer(Modifier.height(itemHeightDp))
            }
        }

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

        Box(
            Modifier
                .matchParentSize()
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(QzdsPrimitiveColors.White, Color.Transparent),
                            startY = 0f,
                            endY = fadeRatio
                        )
                    )
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, QzdsPrimitiveColors.White),
                            startY = size.height - fadeRatio,
                            endY = size.height
                        )
                    )
                }
        )
    }
}
