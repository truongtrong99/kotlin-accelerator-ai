package com.creative.aiquiz.ui.viewmodel.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.creative.aiquiz.biz.manage.game.GameManager
import com.creative.aiquiz.biz.repo.audio.AudioManager
import com.creative.aiquiz.biz.repo.audio.AudioType
import com.creative.aiquiz.biz.repo.message.TextContentRepository
import com.creative.aiquiz.ui.component.game.countdown.GameCountDownTimerUiState
import com.creative.aiquiz.ui.component.game.lifeline.GameFeatureButtonType
import com.creative.aiquiz.ui.launcher.game.GameScreenUiState
import com.creative.aiquiz.ui.launcher.game.toGameScreenUiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

class GameViewModel(
    private val gameManager: GameManager,
    private val textContentRepository: TextContentRepository,
    private val audioManager: AudioManager,
) : ViewModel(), IGameViewModel {

    companion object {
        private const val TAG = "GameViewModel"
    }

    private val _isLoading = MutableStateFlow(false)
    private val _gameEvents = MutableSharedFlow<GameEvent>()
    override val gameEvents: SharedFlow<GameEvent> = _gameEvents.asSharedFlow()

    override val gameScreenUiState: StateFlow<GameScreenUiState> = combine(
        gameManager.currentSession,
        _isLoading
    ) { session, isLoading ->
        session.toGameScreenUiState(textContentRepository, isLoading)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GameScreenUiState.empty
    )

    // Separate timer flow for 60fps updates without triggering full screen recomposition
    override val timerUiState: StateFlow<GameCountDownTimerUiState?> = gameManager.timerData
        .map { timerData ->
            if (timerData.isInitialized()) {
                GameCountDownTimerUiState(
                    totalTime = timerData.totalTime,
                    remainingTime = timerData.timeRemaining
                )
            } else {
                null
            }
        }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    private inline fun withButtonClick(crossinline block: suspend () -> Unit) {
        viewModelScope.launch {
            audioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick)
            block()
        }
    }

    override fun startNewGame() {
        Timber.tag(TAG).d("startNewGame()")
        viewModelScope.launch {
            gameManager.startGame()
        }
    }

    override fun submitAnswer(answer: String) {
        Timber.tag(TAG).d("submitAnswer: $answer")
        viewModelScope.launch {
            audioManager.playSoundEffect(AudioType.SoundEffect.AnswerSelected)
            gameManager.submitAnswer(answer)
        }
    }

    fun useFiftyFifty() {
        Timber.tag(TAG).d("useFiftyFifty()")
        viewModelScope.launch {
            audioManager.playSoundEffect(AudioType.SoundEffect.LifelineUsed)
            gameManager.useFiftyFifty()
        }
    }

    fun useAudiencePoll() {
        Timber.tag(TAG).d("useAudiencePoll()")
        viewModelScope.launch {
            audioManager.playSoundEffect(AudioType.SoundEffect.LifelineUsed)
            gameManager.useAudiencePoll()
        }
    }

    fun useAIAssistant() {
        Timber.tag(TAG).d("useAIAssistant()")
        viewModelScope.launch {
            audioManager.playSoundEffect(AudioType.SoundEffect.LifelineUsed)
            gameManager.useAIAssistant()
        }
    }

    fun showConfirmWalkAway() = withButtonClick {
        gameManager.showConfirmWalkAway()
    }

    fun showConfirmExitGame() = withButtonClick {
        gameManager.showConfirmExitGame()
    }

    override fun toggleMoneyLadder(show: Boolean) = withButtonClick {
        gameManager.toggleMoneyLadder(show)
    }

    override fun handleGameFeatureClick(type: GameFeatureButtonType) {
        Timber.tag(TAG).d("handleGameFeatureClick: $type")
        viewModelScope.launch {
            when (type) {
                GameFeatureButtonType.LIFELINE_FIFTY_FIFTY -> useFiftyFifty()
                GameFeatureButtonType.LIFELINE_AUDIENCE_POLL -> useAudiencePoll()
                GameFeatureButtonType.LIFELINE_AI_ASSISTANT -> useAIAssistant()
                GameFeatureButtonType.WALK_AWAY -> showConfirmWalkAway()
                GameFeatureButtonType.EXIT_GAME -> showConfirmExitGame()
            }
        }
    }

    // ==================== GameDialogListener Implementation ====================

    override fun onDismissDialog() {
        Timber.tag(TAG).d("onDismissDialog")
        viewModelScope.launch {
            gameManager.handleDismissDialog()
        }
    }

    override fun onConfirmWalkAway() {
        Timber.tag(TAG).d("onConfirmWalkAway()")
        viewModelScope.launch {
            gameManager.walkAway()
        }
    }

    override fun onBackToMenu() {
        Timber.tag(TAG).d("onBackToMenu()")
        viewModelScope.launch {
            gameManager.recordGameEnded()
            _gameEvents.emit(GameEvent.NavigateToMenu)
        }
    }

    override fun onPlayAgain() {
        Timber.tag(TAG).d("onPlayAgain()")
        viewModelScope.launch {
            gameManager.recordGameEnded()
            gameManager.startGame()
        }
    }

    override fun onWatchAd() {
        Timber.tag(TAG).d("onWatchAd()")
        viewModelScope.launch {
            gameManager.watchAdAndContinue()
        }
    }

    override fun onWatchAdTimeout() {
        Timber.tag(TAG).d("onWatchAdTimeout()")
        viewModelScope.launch {
            gameManager.handleWatchAdTimeout()
        }
    }

    override fun onCleared() {
        super.onCleared()
        gameManager.stopTimer()
        Timber.tag(TAG).d("onCleared()")
    }
}
