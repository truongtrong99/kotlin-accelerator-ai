package com.creative.aiquiz.utils

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import com.creative.aiquiz.ui.theme.RadiusFull
import com.creative.aiquiz.ui.theme.SpaceXS
import kotlin.math.PI

/**
 * Draws an animated progress border around a rounded rectangle.
 * The border travels clockwise starting from the top-center point, drawing only the portion indicated by progress.
 */
fun Modifier.progressBorder(
    progress: Float,
    colors: List<Color>,
    strokeWidth: Dp = SpaceXS,
    cornerRadius: Dp = RadiusFull
): Modifier = this.drawBehind {
    // Only draw if progress is greater than 0
    if (progress > 0f) {
        val solidBrush = Brush.Companion.linearGradient(
            colors = colors,
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height)
        )

        val solidStroke = Stroke(
            width = strokeWidth.toPx(),
            cap = StrokeCap.Companion.Round
        )

        // Calculate the rounded rectangle path parameters with stroke offset
        val halfStroke = strokeWidth.toPx() / 2
        val width = size.width - strokeWidth.toPx()
        val height = size.height - strokeWidth.toPx()
        val radius = (cornerRadius.toPx() - halfStroke).coerceAtMost(height / 2)

        // Perimeter calculation for rounded rectangle
        val straightWidth = (width - 2 * radius).coerceAtLeast(0f)
        val straightHeight = (height - 2 * radius).coerceAtLeast(0f)
        val cornerCircumference = PI.toFloat() * radius / 2
        val totalPerimeter = 2 * straightWidth + 2 * straightHeight + 4 * cornerCircumference
        val progressLength = totalPerimeter * progress.coerceIn(0f, 1f)

        // Draw the progress border
        val path = Path().apply {
            var traveled = 0f

            val topCenterX = size.width / 2f
            val topY = halfStroke
            val halfTopEdgeLength = straightWidth / 2f

            moveTo(topCenterX, topY)

            fun consumeSegment(
                length: Float,
                onFull: () -> Unit,
                onPartial: (Float) -> Unit
            ): Boolean {
                if (length <= 0f) return false
                return when {
                    progressLength > traveled + length -> {
                        onFull()
                        traveled += length
                        false
                    }

                    progressLength > traveled -> {
                        val drawLength = progressLength - traveled
                        onPartial(drawLength)
                        traveled = progressLength
                        true
                    }

                    else -> false
                }
            }

            val topRightStartX = width - radius + halfStroke
            val topLeftEndX = radius + halfStroke

            if (consumeSegment(
                    halfTopEdgeLength,
                    onFull = { lineTo(topRightStartX, topY) },
                    onPartial = { drawLength ->
                        lineTo((topCenterX + drawLength).coerceAtMost(topRightStartX), topY)
                    }
                )
            ) return@apply

            if (consumeSegment(
                    cornerCircumference,
                    onFull = {
                        arcTo(
                            rect = Rect(
                                left = width - 2 * radius + halfStroke,
                                top = halfStroke,
                                right = width + halfStroke,
                                bottom = 2 * radius + halfStroke
                            ),
                            startAngleDegrees = -90f,
                            sweepAngleDegrees = 90f,
                            forceMoveTo = false
                        )
                    },
                    onPartial = { drawLength ->
                        if (cornerCircumference > 0f) {
                            val sweep = 90f * (drawLength / cornerCircumference)
                            arcTo(
                                rect = Rect(
                                    left = width - 2 * radius + halfStroke,
                                    top = halfStroke,
                                    right = width + halfStroke,
                                    bottom = 2 * radius + halfStroke
                                ),
                                startAngleDegrees = -90f,
                                sweepAngleDegrees = sweep,
                                forceMoveTo = false
                            )
                        }
                    }
                )
            ) return@apply

            if (consumeSegment(
                    straightHeight,
                    onFull = { lineTo(width + halfStroke, height - radius + halfStroke) },
                    onPartial = { drawLength ->
                        lineTo(width + halfStroke, radius + halfStroke + drawLength)
                    }
                )
            ) return@apply

            if (consumeSegment(
                    cornerCircumference,
                    onFull = {
                        arcTo(
                            rect = Rect(
                                left = width - 2 * radius + halfStroke,
                                top = height - 2 * radius + halfStroke,
                                right = width + halfStroke,
                                bottom = height + halfStroke
                            ),
                            startAngleDegrees = 0f,
                            sweepAngleDegrees = 90f,
                            forceMoveTo = false
                        )
                    },
                    onPartial = { drawLength ->
                        if (cornerCircumference > 0f) {
                            val sweep = 90f * (drawLength / cornerCircumference)
                            arcTo(
                                rect = Rect(
                                    left = width - 2 * radius + halfStroke,
                                    top = height - 2 * radius + halfStroke,
                                    right = width + halfStroke,
                                    bottom = height + halfStroke
                                ),
                                startAngleDegrees = 0f,
                                sweepAngleDegrees = sweep,
                                forceMoveTo = false
                            )
                        }
                    }
                )
            ) return@apply

            if (consumeSegment(
                    straightWidth,
                    onFull = { lineTo(topLeftEndX, height + halfStroke) },
                    onPartial = { drawLength ->
                        lineTo((topRightStartX - drawLength).coerceAtLeast(topLeftEndX), height + halfStroke)
                    }
                )
            ) return@apply

            if (consumeSegment(
                    cornerCircumference,
                    onFull = {
                        arcTo(
                            rect = Rect(
                                left = halfStroke,
                                top = height - 2 * radius + halfStroke,
                                right = 2 * radius + halfStroke,
                                bottom = height + halfStroke
                            ),
                            startAngleDegrees = 90f,
                            sweepAngleDegrees = 90f,
                            forceMoveTo = false
                        )
                    },
                    onPartial = { drawLength ->
                        if (cornerCircumference > 0f) {
                            val sweep = 90f * (drawLength / cornerCircumference)
                            arcTo(
                                rect = Rect(
                                    left = halfStroke,
                                    top = height - 2 * radius + halfStroke,
                                    right = 2 * radius + halfStroke,
                                    bottom = height + halfStroke
                                ),
                                startAngleDegrees = 90f,
                                sweepAngleDegrees = sweep,
                                forceMoveTo = false
                            )
                        }
                    }
                )
            ) return@apply

            if (consumeSegment(
                    straightHeight,
                    onFull = { lineTo(halfStroke, radius + halfStroke) },
                    onPartial = { drawLength ->
                        lineTo(halfStroke, (height - radius + halfStroke - drawLength).coerceAtLeast(radius + halfStroke))
                    }
                )
            ) return@apply

            if (consumeSegment(
                    cornerCircumference,
                    onFull = {
                        arcTo(
                            rect = Rect(
                                left = halfStroke,
                                top = halfStroke,
                                right = 2 * radius + halfStroke,
                                bottom = 2 * radius + halfStroke
                            ),
                            startAngleDegrees = 180f,
                            sweepAngleDegrees = 90f,
                            forceMoveTo = false
                        )
                    },
                    onPartial = { drawLength ->
                        if (cornerCircumference > 0f) {
                            val sweep = 90f * (drawLength / cornerCircumference)
                            arcTo(
                                rect = Rect(
                                    left = halfStroke,
                                    top = halfStroke,
                                    right = 2 * radius + halfStroke,
                                    bottom = 2 * radius + halfStroke
                                ),
                                startAngleDegrees = 180f,
                                sweepAngleDegrees = sweep,
                                forceMoveTo = false
                            )
                        }
                    }
                )
            ) return@apply

            if (consumeSegment(
                halfTopEdgeLength,
                onFull = { lineTo(topCenterX, topY) },
                onPartial = { drawLength ->
                    lineTo((topLeftEndX + drawLength).coerceAtMost(topCenterX), topY)
                }
            )
            ) return@apply
        }

        drawPath(
            path = path,
            brush = solidBrush,
            style = solidStroke
        )
    }
}