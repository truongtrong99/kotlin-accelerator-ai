package com.creative.aiquiz.feature.game.di

import com.creative.aiquiz.core.di.FeatureModuleInitializer
import com.creative.aiquiz.core.di.ScopeQualifier
import com.creative.aiquiz.feature.game.domain.lifeline.DefaultLifelineHelper
import com.creative.aiquiz.feature.game.domain.lifeline.LifelineHelper
import com.creative.aiquiz.feature.game.domain.manage.AnswerProcessor
import com.creative.aiquiz.feature.game.domain.manage.GameManager
import com.creative.aiquiz.feature.game.domain.manage.GameManagerImpl
import com.creative.aiquiz.feature.game.domain.manage.OverlayController
import com.creative.aiquiz.feature.game.domain.manage.OverlayQueueManager
import com.creative.aiquiz.feature.game.domain.util.GameTimer
import com.creative.aiquiz.feature.game.viewmodel.GameViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val gameFeatureModule = module {
    // Game utilities
    factory { GameTimer(get(ScopeQualifier.FACTORY)) }
    single<LifelineHelper> { DefaultLifelineHelper(get(), get()) }

    factory { AnswerProcessor() }
    factory { OverlayQueueManager() }
    factory { OverlayController(get()) }
    factory<GameManager> {
        GameManagerImpl(
            questionRepository = get(),
            lifelineHelper = get(),
            answerProcessor = get(),
            overlayController = get(),
            dispatchers = get(),
            gameTimer = get(),
            userProfileManager = get(),
            gameHistoryRepository = get(),
            subscriptionManager = get(),
            premiumGateConfig = get(),
            achievementManager = get(),
            dailyChallengeRepository = get()
        )
    }

    viewModel {
        GameViewModel(
            gameManager = get(),
            textContentRepository = get(),
            audioManager = get(),
            analyticsManager = get(),
            hapticManager = get(),
            subscriptionManager = get(),
            premiumGateConfig = get()
        )
    }
}

class GameFeatureInitializer : FeatureModuleInitializer {
    override val koinModules: List<Module> = listOf(gameFeatureModule)
}
