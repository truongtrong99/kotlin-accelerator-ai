package com.creative.kta.feature.game.di

import com.creative.kta.core.di.FeatureModuleInitializer
import com.creative.kta.core.di.ScopeQualifier
import com.creative.kta.feature.game.domain.lifeline.DefaultLifelineHelper
import com.creative.kta.feature.game.domain.lifeline.LifelineHelper
import com.creative.kta.feature.game.domain.manage.GameFeedbackController
import com.creative.kta.feature.game.domain.manage.GameOverlayQueueManager
import com.creative.kta.feature.game.domain.manage.GameStateMachine
import com.creative.kta.feature.game.domain.util.GameTimer
import com.creative.kta.feature.game.viewmodel.GameViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val gameFeatureModule = module {
    // Game utilities
    factory { GameTimer(get(ScopeQualifier.FACTORY)) }
    single<LifelineHelper> { DefaultLifelineHelper(get(), get()) }

    factory { GameOverlayQueueManager() }
    factory { GameFeedbackController(get(), get()) }

    // State machine
    factory { GameStateMachine() }

    viewModel {
        GameViewModel(
            reducer = get(),
            overlayQueueManager = get(),
            gameTimer = get(),
            feedbackController = get(),
            textContentRepository = get(),
            analyticsManager = get(),
            questionRepository = get(),
            lifelineHelper = get(),
            userProfileManager = get(),
            dispatchers = get(),
        )
    }
}

class GameFeatureInitializer : FeatureModuleInitializer {
    override val koinModules: List<Module> = listOf(gameFeatureModule)
}
