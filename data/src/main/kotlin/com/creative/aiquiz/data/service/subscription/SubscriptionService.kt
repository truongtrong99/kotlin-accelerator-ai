package com.creative.aiquiz.data.service.subscription

import android.app.Activity
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.Offerings
import com.revenuecat.purchases.Package

interface SubscriptionService {
    suspend fun getOfferings(): Offerings
    suspend fun getCustomerInfo(): CustomerInfo
    suspend fun purchase(activity: Activity, pkg: Package): CustomerInfo
    suspend fun restorePurchases(): CustomerInfo
    suspend fun logIn(userId: String): CustomerInfo
    suspend fun logOut(): CustomerInfo
    fun isEntitlementActive(customerInfo: CustomerInfo, entitlementId: String): Boolean
}
