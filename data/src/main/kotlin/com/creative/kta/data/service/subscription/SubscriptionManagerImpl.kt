package com.creative.kta.data.service.subscription

import com.creative.kta.domain.manage.subscription.SubscriptionManager
import com.creative.kta.domain.service.subscription.SubscriptionService
import com.revenuecat.purchases.Offerings
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.interfaces.UpdatedCustomerInfoListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

class SubscriptionManagerImpl(
    private val subscriptionService: SubscriptionService,
    private val scope: CoroutineScope
) : SubscriptionManager {

    private val _isPremium = MutableStateFlow(false)
    override val isPremium: StateFlow<Boolean> = _isPremium.asStateFlow()

    private val _offerings = MutableStateFlow<Offerings?>(null)
    override val offerings: StateFlow<Offerings?> = _offerings.asStateFlow()

    init {
        if (Purchases.isConfigured) {
            Purchases.sharedInstance.updatedCustomerInfoListener =
                UpdatedCustomerInfoListener { info ->
                    _isPremium.value = subscriptionService.isEntitlementActive(info, SubscriptionManager.ENTITLEMENT_ID)
                }
            scope.launch { refresh() }
        }
    }

    override suspend fun refresh() {
        try {
            val info = subscriptionService.getCustomerInfo()
            _isPremium.value = subscriptionService.isEntitlementActive(info, SubscriptionManager.ENTITLEMENT_ID)
            _offerings.value = subscriptionService.getOfferings()
        } catch (e: Exception) {
            Timber.w(e, "SubscriptionManager refresh failed")
        }
    }
}
