package com.creative.kta.domain.service.haptic

sealed class HapticType {
    data object ButtonClick : HapticType()
    data object AnswerSelected : HapticType()
    data object AnswerCorrect : HapticType()
    data object AnswerWrong : HapticType()
    data object LifelineUsed : HapticType()
    data object LevelUp : HapticType()
    data object Victory : HapticType()
    data object GameOver : HapticType()
    data object TimerWarning : HapticType()
    data object TimerCritical : HapticType()
    data object CorrectAnswerReveal : HapticType()
    data object WatchAdContinue : HapticType()
    data object WalkAwayConfirm : HapticType()
    data object MilestoneReached : HapticType()
}
