package com.creative.aiquiz.feature.paywall.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.feature.paywall.R
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import com.creative.aiquiz.feature.paywall.viewmodel.PaywallUiState
import com.creative.aiquiz.feature.paywall.viewmodel.SubscriptionTier
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState

@Composable
fun PaywallScreen(
    modifier: Modifier = Modifier,
    uiState: PaywallUiState,
    onTierSelected: (SubscriptionTier) -> Unit = {},
    onSubscribeClick: () -> Unit = {},
    onRestoreClick: () -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    Box(
        modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(QzdsPrimitiveSpacing.Md)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            QzdsPrimitiveColors.Purple600,
                            QzdsPrimitiveColors.Purple50
                        )
                    ),
                    shape = QzdsPrimitiveShape.Lg
                )
                .border(
                    QzdsPrimitiveSpacing.Xxxs,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            QzdsPrimitiveColors.White.copy(alpha = 0.3f),
                            QzdsPrimitiveColors.White.copy(alpha = 0.1f)
                        )
                    ),
                    QzdsPrimitiveShape.Lg
                )
                .padding(QzdsPrimitiveSpacing.Md)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Md)
            ) {
                Text(
                    stringResource(R.string.unlock_premium),
                    style = QzdsTheme.typography.h3,
                    color = QzdsPrimitiveColors.White,
                    textAlign = TextAlign.Center
                )

                FeatureList()

                AnimatedContent(
                    targetState = uiState.isLoading,
                    transitionSpec = { fadeIn(tween(QzdsPrimitiveMotion.MEDIUM)) togetherWith fadeOut(tween(QzdsPrimitiveMotion.SHORT)) },
                    label = "paywall_loading"
                ) { isLoading ->
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = QzdsPrimitiveColors.White,
                            modifier = Modifier.size(QzdsPrimitiveSpacing.Xl)
                        )
                    } else {
                        PricingCards(
                            selectedTier = uiState.selectedTier,
                            onTierSelected = onTierSelected
                        )
                    }
                }

                if (uiState.errorMessage != null) {
                    Text(
                        uiState.errorMessage,
                        style = QzdsTheme.typography.caption1,
                        color = QzdsPrimitiveColors.Red400,
                        textAlign = TextAlign.Center
                    )
                }

                AnimatedContent(
                    targetState = uiState.isPurchasing,
                    transitionSpec = { fadeIn(tween(QzdsPrimitiveMotion.MEDIUM)) togetherWith fadeOut(tween(QzdsPrimitiveMotion.SHORT)) },
                    label = "paywall_purchasing"
                ) { isPurchasing ->
                    if (isPurchasing) {
                        CircularProgressIndicator(
                            color = QzdsPrimitiveColors.Yellow500,
                            modifier = Modifier.size(QzdsPrimitiveSpacing.Xl)
                        )
                    } else {
                        QzdsGameButton(
                            Modifier
                                .fillMaxWidth()
                                .height(QzdsPrimitiveIconSize.Xxl),
                            QzdsGameButtonUiState(
                                text = stringResource(
                                    if (uiState.selectedTier == SubscriptionTier.YEARLY)
                                        R.string.start_free_trial
                                    else R.string.subscribe
                                ).uppercase(),
                                iconUrl = null,
                                iconRes = null,
                                color = QzdsPrimitiveColors.Yellow500,
                                textGlow = true
                            )
                        ) { onSubscribeClick() }
                    }
                }

                TextButton(onClick = onRestoreClick) {
                    Text(
                        stringResource(R.string.restore_purchases),
                        style = QzdsTheme.typography.caption1,
                        color = QzdsPrimitiveColors.White.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureList() {
    val features = listOf(
        R.string.feature_ad_free,
        R.string.feature_unlimited_lifelines,
        R.string.feature_exclusive_categories,
        R.string.feature_priority_ai
    )
    Column(verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm)) {
        features.forEach { resId ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm)
            ) {
                Text("✓", style = QzdsTheme.typography.subtitle1, color = QzdsPrimitiveColors.Green400)
                Text(
                    stringResource(resId),
                    style = QzdsTheme.typography.body1,
                    color = QzdsPrimitiveColors.White
                )
            }
        }
    }
}

@Composable
private fun PricingCards(
    selectedTier: SubscriptionTier,
    onTierSelected: (SubscriptionTier) -> Unit
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm)
    ) {
        PricingCard(
            modifier = Modifier.weight(1f),
            title = stringResource(R.string.monthly),
            price = "$4.99",
            period = stringResource(R.string.per_month),
            isSelected = selectedTier == SubscriptionTier.MONTHLY,
            badge = null
        ) { onTierSelected(SubscriptionTier.MONTHLY) }

        PricingCard(
            modifier = Modifier.weight(1f),
            title = stringResource(R.string.yearly),
            price = "$29.99",
            period = stringResource(R.string.per_year),
            isSelected = selectedTier == SubscriptionTier.YEARLY,
            badge = stringResource(R.string.best_value)
        ) { onTierSelected(SubscriptionTier.YEARLY) }
    }
}

@Composable
private fun PricingCard(
    modifier: Modifier,
    title: String,
    price: String,
    period: String,
    isSelected: Boolean,
    badge: String?,
    onClick: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) QzdsPrimitiveColors.Yellow500 else QzdsPrimitiveColors.White.copy(alpha = 0.3f),
        animationSpec = tween(QzdsPrimitiveMotion.MEDIUM, easing = QzdsPrimitiveMotion.EaseStandard),
        label = "pricingBorder"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) QzdsPrimitiveColors.White.copy(alpha = 0.15f) else QzdsPrimitiveColors.White.copy(alpha = 0.05f),
        animationSpec = tween(QzdsPrimitiveMotion.MEDIUM, easing = QzdsPrimitiveMotion.EaseStandard),
        label = "pricingBg"
    )

    Column(
        modifier
            .clip(QzdsPrimitiveShape.Lg)
            .border(QzdsPrimitiveSpacing.Xxxs, borderColor, QzdsPrimitiveShape.Lg)
            .background(bgColor)
            .clickable { onClick() }
            .padding(QzdsPrimitiveSpacing.Md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Xs)
    ) {
        if (badge != null) {
            Text(
                badge,
                Modifier
                    .clip(QzdsPrimitiveShape.Full)
                    .background(QzdsPrimitiveColors.Yellow500, QzdsPrimitiveShape.Full)
                    .padding(horizontal = QzdsPrimitiveSpacing.Sm, vertical = QzdsPrimitiveSpacing.Xxs),
                style = QzdsTheme.typography.caption1,
                color = QzdsPrimitiveColors.White
            )
        }
        Text(title, style = QzdsTheme.typography.subtitle2, color = QzdsPrimitiveColors.White)
        Text(price, style = QzdsTheme.typography.h4, color = QzdsPrimitiveColors.Yellow400)
        Text(period, style = QzdsTheme.typography.caption1, color = QzdsPrimitiveColors.White.copy(alpha = 0.7f))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun PaywallScreenPreview() {
    PaywallScreen(
        uiState = PaywallUiState(isLoading = false)
    )
}
