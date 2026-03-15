package com.creative.aiquiz.ui.component.game.question

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.creative.aiquiz.ui.components.R
import com.creative.aiquiz.theme.QzdsPrimitiveBorder
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme

private val QuestPanelRoundedCornerShape = QzdsPrimitiveShape.Xl

@Composable
fun QuestionPanel(modifier: Modifier, uiState: QuestionPanelUiState) {
    Box(modifier.padding(QzdsPrimitiveSpacing.Md)) {
        Box(
            Modifier
                .padding(bottom = QzdsPrimitiveSpacing.Md)
                .dropShadow(
                    QuestPanelRoundedCornerShape,
                    shadow = Shadow(
                        radius = QzdsPrimitiveSpacing.Sm,
                        color = QzdsPrimitiveColors.Black.copy(alpha = 0.5F),
                    )
                )
                .border(
                    width = QzdsPrimitiveSpacing.Xxs,
                    brush = Brush.verticalGradient(
                        0.0f to QzdsPrimitiveColors.White.copy(alpha = 0.68f),
                        0.9f to QzdsPrimitiveColors.White.copy(alpha = 0.2f),
                        1f to QzdsPrimitiveColors.White.copy(alpha = 0.01f),
                    ),
                    shape = QuestPanelRoundedCornerShape
                )
                .background(
                    brush = Brush.verticalGradient(colors = listOf(QzdsPrimitiveColors.Blue900, QzdsPrimitiveColors.Purple900)),
                    shape = QuestPanelRoundedCornerShape
                )
                .fillMaxWidth()
                .wrapContentHeight()
                .heightIn(min = QzdsPrimitiveSpacing.MassivePlus)
                .align(Alignment.TopCenter)
        ) {
            Text(
                uiState.questionText,
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .wrapContentSize()
                    .padding(QzdsPrimitiveSpacing.Md),
                color = QzdsPrimitiveColors.White,
                style = QzdsTheme.typography.subtitle2
            )
        }

        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .dropShadow(
                    QzdsPrimitiveShape.Lg,
                    shadow = Shadow(
                        radius = QzdsPrimitiveSpacing.Sm,
                        color = QzdsPrimitiveColors.White.copy(alpha = 0.1F),
                    )
                )
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            QzdsPrimitiveColors.Purple900,
                            QzdsPrimitiveColors.Purple400,
                        )
                    ), shape = QzdsPrimitiveShape.Lg
                )
                .border(
                    width = QzdsPrimitiveBorder.Medium,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            QzdsPrimitiveColors.White.copy(alpha = 0.1f),
                            QzdsPrimitiveColors.White.copy(alpha = 0.2f),
                            QzdsPrimitiveColors.White.copy(alpha = 0.3f),
                            QzdsPrimitiveColors.White.copy(alpha = 0.5f),
                        )
                    ),
                    shape = QzdsPrimitiveShape.Lg
                )
                .padding(QzdsPrimitiveSpacing.Xs)
                .padding(horizontal = QzdsPrimitiveSpacing.Sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = R.drawable.ic_lightning,
                null,
                colorFilter = ColorFilter.tint(color = QzdsPrimitiveColors.Yellow600),
                modifier = Modifier.size(QzdsPrimitiveIconSize.Md)
            )
            Text(
                "${uiState.currentQuestionIndex + 1}/${uiState.totalQuestions}",
                color = QzdsPrimitiveColors.White,
                style = QzdsTheme.typography.subtitle1,
                modifier = Modifier.padding(horizontal = QzdsPrimitiveSpacing.Xs)
            )
            AsyncImage(
                model = R.drawable.ic_lightning, null,
                colorFilter = ColorFilter.tint(color = QzdsPrimitiveColors.Yellow600),
                modifier = Modifier.size(QzdsPrimitiveIconSize.Md)
            )
        }
    }
}

@Preview
@Composable
fun QuestionPanelPreview() {
    QuestionPanel(
        modifier = Modifier.fillMaxWidth().wrapContentHeight(),
        uiState = QuestionPanelUiState(
            questionText = "Who is the president of the United States?",
            currentQuestionIndex = 1,
            totalQuestions = 15
        )
    )
}
