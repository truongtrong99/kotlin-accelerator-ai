package com.creative.kta.domain.usecase.subscription

import android.app.Activity
import com.creative.kta.core.usecase.UseCase
import com.creative.kta.data.service.subscription.SubscriptionService
import com.creative.kta.domain.manage.subscription.SubscriptionManagerImpl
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
