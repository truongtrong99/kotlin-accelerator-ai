package com.creative.kta.domain.manage.subscription

import com.revenuecat.purchases.Offerings
import kotlinx.coroutines.flow.StateFlow

interface SubscriptionManager {
    val isPremium: StateFlow<Boolean>
    val offerings: StateFlow<Offerings?>
    suspend fun refresh()

    companion object {
        const val ENTITLEMENT_ID = "premium"
    }
}
