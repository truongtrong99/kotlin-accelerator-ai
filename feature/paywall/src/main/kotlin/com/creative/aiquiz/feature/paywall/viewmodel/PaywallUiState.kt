package com.creative.aiquiz.feature.paywall.viewmodel

import androidx.compose.runtime.Immutable
import com.revenuecat.purchases.Offerings

@Immutable
data class PaywallUiState(
    val isLoading: Boolean = true,
    val isPurchasing: Boolean = false,
    val isPremium: Boolean = false,
    val offerings: Offerings? = null,
    val errorMessage: String? = null,
    val selectedTier: SubscriptionTier = SubscriptionTier.YEARLY
)

enum class SubscriptionTier { MONTHLY, YEARLY }
