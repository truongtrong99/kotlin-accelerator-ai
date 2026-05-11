package com.creative.kta.data.service.subscription

import android.app.Activity
import com.creative.kta.domain.service.subscription.SubscriptionService
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.Offerings
import com.revenuecat.purchases.Package
import com.revenuecat.purchases.PurchaseParams
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.awaitCustomerInfo
import com.revenuecat.purchases.awaitOfferings
import com.revenuecat.purchases.awaitPurchase
import com.revenuecat.purchases.awaitLogIn
import com.revenuecat.purchases.awaitLogOut
import com.revenuecat.purchases.awaitRestore

class RevenueCatSubscriptionService : SubscriptionService {

    private val rc get() = Purchases.sharedInstance

    override suspend fun getOfferings(): Offerings = rc.awaitOfferings()

    override suspend fun getCustomerInfo(): CustomerInfo = rc.awaitCustomerInfo()

    override suspend fun purchase(activity: Activity, pkg: Package): CustomerInfo {
        val result = rc.awaitPurchase(PurchaseParams.Builder(activity, pkg).build())
        return result.customerInfo
    }

    override suspend fun restorePurchases(): CustomerInfo = rc.awaitRestore()

    override suspend fun logIn(userId: String): CustomerInfo = rc.awaitLogIn(userId).customerInfo

    override suspend fun logOut(): CustomerInfo = rc.awaitLogOut()

    override fun isEntitlementActive(customerInfo: CustomerInfo, entitlementId: String): Boolean =
        customerInfo.entitlements[entitlementId]?.isActive == true
}
