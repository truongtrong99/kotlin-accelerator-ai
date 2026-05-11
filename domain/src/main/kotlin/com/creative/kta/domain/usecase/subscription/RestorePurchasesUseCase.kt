package com.creative.kta.domain.usecase.subscription

import com.creative.kta.core.usecase.UseCase
import com.creative.kta.domain.manage.subscription.SubscriptionManager
import com.creative.kta.domain.service.subscription.SubscriptionService

class RestorePurchasesUseCase(
    private val service: SubscriptionService
) : UseCase<Unit, Boolean>() {
    override suspend fun invoke(input: Unit): Boolean {
        val info = service.restorePurchases()
        return service.isEntitlementActive(info, SubscriptionManager.ENTITLEMENT_ID)
    }
}
