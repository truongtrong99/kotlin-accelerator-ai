package com.creative.aiquiz.domain.usecase.subscription

import com.creative.aiquiz.core.usecase.UseCase
import com.creative.aiquiz.data.service.subscription.SubscriptionService
import com.creative.aiquiz.domain.manage.subscription.SubscriptionManagerImpl

class CheckPremiumStatusUseCase(
    private val service: SubscriptionService
) : UseCase<Unit, Boolean>() {
    override suspend fun invoke(input: Unit): Boolean {
        val info = service.getCustomerInfo()
        return service.isEntitlementActive(info, SubscriptionManagerImpl.ENTITLEMENT_ID)
    }
}
