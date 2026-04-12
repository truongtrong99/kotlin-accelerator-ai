package com.creative.aiquiz.domain.manage.subscription

import com.revenuecat.purchases.Offerings
import kotlinx.coroutines.flow.StateFlow

interface SubscriptionManager {
    val isPremium: StateFlow<Boolean>
    val offerings: StateFlow<Offerings?>
    suspend fun refresh()
}
