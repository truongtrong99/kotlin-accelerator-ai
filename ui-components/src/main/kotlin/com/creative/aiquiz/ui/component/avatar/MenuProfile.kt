package com.creative.aiquiz.ui.component.avatar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.ui.component.menu.UserProfileTier
import com.creative.aiquiz.ui.component.menu.UserProfileUiState
import com.creative.aiquiz.ui.component.text.QzDsAnimatedText
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import com.creative.aiquiz.ui.component.effect.qzdsBreathing

@Composable
fun MenuProfile(
    modifier: Modifier,
    uiState: UserProfileUiState
) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        QzdsAvatar(Modifier.size(QzdsPrimitiveIconSize.Huge).qzdsBreathing(), uiState)
        Spacer(Modifier.padding(QzdsPrimitiveSpacing.Xs))
        Column(
            Modifier.wrapContentSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            QzDsAnimatedText(
                Modifier.wrapContentSize(),
                uiState.name
            ) {
                Text(
                    it.toString(), Modifier,
                    style = QzdsTheme.typography.h3,
                    color = QzdsPrimitiveColors.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(QzdsPrimitiveSpacing.Xs))
            QzdsAvatarLevel(
                Modifier
                    .width(QzdsPrimitiveIconSize.MassivePlus)
                    .height(QzdsPrimitiveIconSize.Lg),
                uiState
            )
        }
    }
}

@Preview
@Composable
fun MenuProfilePreview() {
    MenuProfile(
        Modifier, UserProfileUiState(
            name = "TÀU HỦ ĐÁ",
            level = 12L,
            avatarUrl = null,
            tier = UserProfileTier.GOLD,
            totalMoney = "", percentile = 0.87F
        )
    )
}
