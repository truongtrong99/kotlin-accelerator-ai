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
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.R
import com.creative.aiquiz.ui.theme.Black
import com.creative.aiquiz.ui.theme.Blue900
import com.creative.aiquiz.ui.theme.IconSizeMedium
import com.creative.aiquiz.ui.theme.Purple400
import com.creative.aiquiz.ui.theme.Purple900
import com.creative.aiquiz.ui.theme.RadiusLarge
import com.creative.aiquiz.ui.theme.RadiusXL
import com.creative.aiquiz.ui.theme.SpaceMassivePlus
import com.creative.aiquiz.ui.theme.SpaceMedium
import com.creative.aiquiz.ui.theme.SpaceSmall
import com.creative.aiquiz.ui.theme.SpaceXS
import com.creative.aiquiz.ui.theme.SpaceXXS
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.Yellow600
import com.creative.aiquiz.ui.theme.typographySubtitle1
import com.creative.aiquiz.ui.theme.typographySubtitle2

/**
 * Created by dan on 9/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

private val QuestPanelRoundedCornerShape = RoundedCornerShape(RadiusXL)

@Composable
fun QuestionPanel(modifier: Modifier, uiState: QuestionPanelUiState) {
    Box(modifier.padding(SpaceMedium)) {
        Box(
            Modifier
                .padding(bottom = SpaceMedium)
                .dropShadow(
                    QuestPanelRoundedCornerShape,
                    shadow = Shadow(
                        radius = SpaceSmall,
                        color = Black.copy(alpha = 0.5F),
                    )
                )
                .border(
                    width = SpaceXXS,
                    brush = Brush.verticalGradient(
                        0.0f to White.copy(alpha = 0.68f),
                        0.9f to White.copy(alpha = 0.2f),
                        1f to White.copy(alpha = 0.01f),
                    ),
                    shape = QuestPanelRoundedCornerShape
                )
                .background(
                    brush = Brush.verticalGradient(colors = listOf(Blue900, Purple900)),
                    shape = QuestPanelRoundedCornerShape
                )
                .fillMaxWidth()
                .wrapContentHeight()
                .heightIn(min = SpaceMassivePlus)
//                .innerShadow(
//                    shape = RoundedCornerShape(RadiusXL),
//                    shadow = Shadow(
//                        radius = 8.dp,
//                        spread = 8.dp,
//                        color = Purple500.copy(alpha = 0.4F),
//                    )
//                )

                .align(Alignment.TopCenter)
        ) {
            Text(
                uiState.questionText,
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .wrapContentSize()
                    .padding(SpaceMedium),
                color = White,
                style = typographySubtitle2
            )
        }

        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .dropShadow(
                    RoundedCornerShape(RadiusLarge),
                    shadow = Shadow(
                        radius = SpaceSmall,
                        color = White.copy(alpha = 0.1F),
                    )
                )
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Purple900,
                            Purple400,
                        )
                    ), shape = RoundedCornerShape(RadiusLarge)
                )
//                .innerShadow(
//                    shape = RoundedCornerShape(RadiusLarge),
//                    shadow = Shadow(
//                        radius = 8.dp,
//                        spread = 2.dp,
//                        color = White.copy(alpha = 0.4F),
//                    )
//                )
                .border(
                    width = 2.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            White.copy(alpha = 0.1f),
                            White.copy(alpha = 0.2f),
                            White.copy(alpha = 0.3f),
                            White.copy(alpha = 0.5f),
                        )
                    ),
                    shape = RoundedCornerShape(RadiusLarge)
                )
                .padding(SpaceXS)
                .padding(horizontal = SpaceSmall),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = R.drawable.ic_lightning,
                null,
                colorFilter = ColorFilter.tint(color = Yellow600),
                modifier = Modifier.size(IconSizeMedium)
            )
            Text(
                "${uiState.currentQuestionIndex + 1}/${uiState.totalQuestions}",
                color = White,
                style = typographySubtitle1,
                modifier = Modifier.padding(horizontal = SpaceXS)
            )
            AsyncImage(
                model = R.drawable.ic_lightning, null,
                colorFilter = ColorFilter.tint(color = Yellow600),
                modifier = Modifier.size(IconSizeMedium)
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