package com.creative.aiquiz.domain.usecase.subscription

import android.app.Activity
import com.creative.aiquiz.core.usecase.UseCase
import com.creative.aiquiz.data.service.subscription.SubscriptionService
import com.creative.aiquiz.domain.manage.subscription.SubscriptionManagerImpl
import com.revenuecat.purchases.Package

data class PurchaseInput(val activity: Activity, val pkg: Package)

class PurchasePackageUseCase(
    private val service: SubscriptionService
) : UseCase<PurchaseInput, Boolean>() {
    override suspend fun invoke(input: PurchaseInput): Boolean {
        val info = service.purchase(input.activity, input.pkg)
        return service.isEntitlementActive(info, SubscriptionManagerImpl.ENTITLEMENT_ID)
    }
}
