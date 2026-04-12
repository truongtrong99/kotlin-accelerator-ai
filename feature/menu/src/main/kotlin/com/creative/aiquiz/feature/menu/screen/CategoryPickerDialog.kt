package com.creative.aiquiz.feature.menu.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.creative.aiquiz.ui.launcher.popup.defaultHazeStyle
import com.creative.aiquiz.core.R
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState
import com.creative.aiquiz.ui.component.dialog.QzdsDialogCard
import kotlinx.collections.immutable.ImmutableList

@Composable
fun CategoryPickerDialog(
    categories: ImmutableList<String>,
    hazeState: HazeState,
    onCategorySelected: (String?) -> Unit,
    onPracticeSelected: (String?) -> Unit = {},
    onDismiss: () -> Unit
) {
    Box(
        Modifier
            .fillMaxSize()
            .hazeEffect(hazeState, style = defaultHazeStyle)
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        CategoryPickerContent(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(QzdsPrimitiveSpacing.Md)
                .clickable { },
            categories = categories,
            onCategorySelected = onCategorySelected,
            onPracticeSelected = onPracticeSelected,
        )
    }
}

@Composable
private fun CategoryPickerContent(
    modifier: Modifier,
    categories: ImmutableList<String>,
    onCategorySelected: (String?) -> Unit,
    onPracticeSelected: (String?) -> Unit,
) {
    QzdsDialogCard(
        headerTitle = stringResource(R.string.choose_category),
        headerColor = QzdsPrimitiveColors.Purple500,
        headerGlowColor = QzdsPrimitiveColors.Purple100,
        headerIconRes = R.drawable.ic_filter,
        modifier = modifier,
    ) {
        // Highlighted: All Categories
        QzdsGameButton(
            modifier = Modifier
                .fillMaxWidth()
                .height(QzdsPrimitiveSpacing.Xxl),
            uiState = QzdsGameButtonUiState(
                text = stringResource(R.string.all_categories).uppercase(),
                color = QzdsPrimitiveColors.Purple500,
                textGlow = true,
                iconRes = R.drawable.ic_sparkle,
            ),
            onClick = { onCategorySelected(null) }
        )

        Spacer(Modifier.height(QzdsPrimitiveSpacing.Sm))

        // Category grid (2 columns)
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.heightIn(max = QzdsPrimitiveSpacing.MassivePlus * 2),
            horizontalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Xs),
            verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Xs),
        ) {
            items(categories.size) { index ->
                val category = categories[index]
                QzdsGameButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(QzdsPrimitiveSpacing.Xxl),
                    uiState = QzdsGameButtonUiState(
                        text = category.uppercase(),
                        color = QzdsPrimitiveColors.Blue500.copy(alpha = 0.8f),
                    ),
                    onClick = { onCategorySelected(category) }
                )
            }
        }

        Spacer(Modifier.height(QzdsPrimitiveSpacing.Sm))

        // Highlighted: Practice Mode
        QzdsGameButton(
            modifier = Modifier
                .fillMaxWidth()
                .height(QzdsPrimitiveSpacing.Xxl),
            uiState = QzdsGameButtonUiState(
                text = stringResource(R.string.practice_mode).uppercase(),
                color = QzdsPrimitiveColors.Green500,
                textGlow = true,
                iconRes = R.drawable.ic_game_pad,
            ),
            onClick = { onPracticeSelected(null) }
        )
    }
}
