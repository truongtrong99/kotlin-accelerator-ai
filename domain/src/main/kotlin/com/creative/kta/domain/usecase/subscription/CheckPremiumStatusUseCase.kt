package com.creative.kta.domain.usecase.subscription

import com.creative.kta.core.usecase.UseCase
import com.creative.kta.data.service.subscription.SubscriptionService
import com.creative.kta.domain.manage.subscription.SubscriptionManagerImpl

class CheckPremiumStatusUseCase(
    private val service: SubscriptionService
) : UseCase<Unit, Boolean>() {
    override suspend fun invoke(input: Unit): Boolean {
        val info = service.getCustomerInfo()
        return service.isEntitlementActive(info, SubscriptionManagerImpl.ENTITLEMENT_ID)
    }
}
