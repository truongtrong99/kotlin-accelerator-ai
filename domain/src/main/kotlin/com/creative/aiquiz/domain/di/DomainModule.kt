package com.creative.aiquiz.domain.di

import com.creative.aiquiz.core.di.ScopeQualifier
import com.creative.aiquiz.domain.manage.achievement.AchievementManager
import com.creative.aiquiz.domain.manage.achievement.AchievementManagerImpl
import com.creative.aiquiz.domain.manage.subscription.SubscriptionManager
import com.creative.aiquiz.domain.manage.subscription.SubscriptionManagerImpl
import com.creative.aiquiz.domain.manage.user.UserProfileManager
import com.creative.aiquiz.domain.manage.user.UserProfileManagerImpl
import com.creative.aiquiz.domain.usecase.achievement.CheckAchievementsUseCase
import com.creative.aiquiz.domain.usecase.achievement.GetAchievementsUseCase
import com.creative.aiquiz.domain.usecase.auth.ResetPasswordUseCase
import com.creative.aiquiz.domain.usecase.auth.SignInWithEmailUseCase
import com.creative.aiquiz.domain.usecase.auth.SignInWithGoogleUseCase
import com.creative.aiquiz.domain.usecase.auth.SignOutUseCase
import com.creative.aiquiz.domain.usecase.auth.SignUpWithEmailUseCase
import com.creative.aiquiz.domain.usecase.auth.UpdatePasswordUseCase
import com.creative.aiquiz.domain.usecase.auth.VerifyRecoveryOtpUseCase
import com.creative.aiquiz.domain.usecase.daily.GetDailyChallengeStatusUseCase
import com.creative.aiquiz.domain.usecase.daily.GetDailyLeaderboardUseCase
import com.creative.aiquiz.domain.usecase.daily.SubmitDailyChallengeUseCase
import com.creative.aiquiz.domain.usecase.subscription.CheckPremiumStatusUseCase
import com.creative.aiquiz.domain.usecase.subscription.GetOfferingsUseCase
import com.creative.aiquiz.domain.usecase.subscription.PurchasePackageUseCase
import com.creative.aiquiz.domain.usecase.subscription.RestorePurchasesUseCase
import org.koin.dsl.module

val domainModule = module {
    // User management
    single<UserProfileManager> { UserProfileManagerImpl(get()) }

    // Subscription management
    single<SubscriptionManager> { SubscriptionManagerImpl(get(), get(ScopeQualifier.SINGLETON)) }

    // Achievement management
    single<AchievementManager> { AchievementManagerImpl(get(), get(), get()) }

    // Auth UseCases
    factory { SignInWithGoogleUseCase(get(), get(), get()) }
    factory { SignInWithEmailUseCase(get(), get()) }
    factory { SignUpWithEmailUseCase(get()) }
    factory { ResetPasswordUseCase(get()) }
    factory { VerifyRecoveryOtpUseCase(get()) }
    factory { UpdatePasswordUseCase(get()) }
    factory { SignOutUseCase(get(), get()) }

    // Daily challenge use cases
    factory { GetDailyChallengeStatusUseCase(get()) }
    factory { SubmitDailyChallengeUseCase(get()) }
    factory { GetDailyLeaderboardUseCase(get()) }

    // Achievement use cases
    factory { GetAchievementsUseCase(get()) }
    factory { CheckAchievementsUseCase(get()) }

    // Subscription UseCases
    factory { GetOfferingsUseCase(get()) }
    factory { CheckPremiumStatusUseCase(get()) }
    factory { PurchasePackageUseCase(get()) }
    factory { RestorePurchasesUseCase(get()) }
}
