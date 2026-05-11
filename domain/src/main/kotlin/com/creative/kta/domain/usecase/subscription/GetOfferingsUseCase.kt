package com.creative.kta.domain.usecase.subscription

import com.creative.kta.core.usecase.UseCase
import com.creative.kta.domain.service.subscription.SubscriptionService
import com.revenuecat.purchases.Offerings

class GetOfferingsUseCase(
    private val service: SubscriptionService
) : UseCase<Unit, Offerings>() {
    override suspend fun invoke(input: Unit): Offerings = service.getOfferings()
}
