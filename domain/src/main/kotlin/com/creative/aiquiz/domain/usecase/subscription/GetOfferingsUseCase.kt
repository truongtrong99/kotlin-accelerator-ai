package com.creative.aiquiz.domain.usecase.subscription

import com.creative.aiquiz.core.usecase.UseCase
import com.creative.aiquiz.data.service.subscription.SubscriptionService
import com.revenuecat.purchases.Offerings

class GetOfferingsUseCase(
    private val service: SubscriptionService
) : UseCase<Unit, Offerings>() {
    override suspend fun invoke(input: Unit): Offerings = service.getOfferings()
}
