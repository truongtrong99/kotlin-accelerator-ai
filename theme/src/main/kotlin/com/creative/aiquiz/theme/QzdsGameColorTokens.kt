package com.creative.aiquiz.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class QzdsGameColorTokens(
    // Answer states
    val correct: Color,
    val correctVariant: Color,
    val onCorrect: Color,
    val incorrect: Color,
    val incorrectVariant: Color,
    val onIncorrect: Color,
    val selected: Color,
    val onSelected: Color,
    // Milestone / money
    val milestone: Color,
    val milestoneVariant: Color,
    val milestoneGold: Color,
    val milestoneGoldVariant: Color,
    val moneyAmount: Color,
    val moneyAmountHighlight: Color,
    // Safe haven
    val safeHaven: Color,
    val onSafeHaven: Color,
    // Lifeline / features
    val lifeline: Color,
    val lifelineVariant: Color,
    // Timer
    val timerNormal: Color,
    val timerWarning: Color,
    val timerDanger: Color,
)

val darkQzdsGameColors = QzdsGameColorTokens(
    correct = QzdsPrimitiveColors.Green500,
    correctVariant = QzdsPrimitiveColors.Green700,
    onCorrect = QzdsPrimitiveColors.White,
    incorrect = QzdsPrimitiveColors.Red500,
    incorrectVariant = QzdsPrimitiveColors.Red700,
    onIncorrect = QzdsPrimitiveColors.White,
    selected = QzdsPrimitiveColors.Yellow400,
    onSelected = QzdsPrimitiveColors.Black900,
    milestone = QzdsPrimitiveColors.MilestoneOrange,
    milestoneVariant = QzdsPrimitiveColors.MilestoneOrangeLight,
    milestoneGold = QzdsPrimitiveColors.MilestoneGold,
    milestoneGoldVariant = QzdsPrimitiveColors.MilestoneGoldLight,
    moneyAmount = QzdsPrimitiveColors.Yellow500,
    moneyAmountHighlight = QzdsPrimitiveColors.Yellow800,
    safeHaven = QzdsPrimitiveColors.Blue400,
    onSafeHaven = QzdsPrimitiveColors.White,
    lifeline = QzdsPrimitiveColors.Blue400,
    lifelineVariant = QzdsPrimitiveColors.Mint500,
    timerNormal = QzdsPrimitiveColors.White,
    timerWarning = QzdsPrimitiveColors.Yellow500,
    timerDanger = QzdsPrimitiveColors.Red500,
)

val lightQzdsGameColors = QzdsGameColorTokens(
    correct = QzdsPrimitiveColors.Green600,
    correctVariant = QzdsPrimitiveColors.Green800,
    onCorrect = QzdsPrimitiveColors.White,
    incorrect = QzdsPrimitiveColors.Red600,
    incorrectVariant = QzdsPrimitiveColors.Red800,
    onIncorrect = QzdsPrimitiveColors.White,
    selected = QzdsPrimitiveColors.Yellow600,
    onSelected = QzdsPrimitiveColors.Black900,
    milestone = QzdsPrimitiveColors.MilestoneOrange,
    milestoneVariant = QzdsPrimitiveColors.MilestoneOrangeLight,
    milestoneGold = QzdsPrimitiveColors.MilestoneGold,
    milestoneGoldVariant = QzdsPrimitiveColors.MilestoneGoldLight,
    moneyAmount = QzdsPrimitiveColors.Yellow800,
    moneyAmountHighlight = QzdsPrimitiveColors.Yellow900,
    safeHaven = QzdsPrimitiveColors.Blue600,
    onSafeHaven = QzdsPrimitiveColors.White,
    lifeline = QzdsPrimitiveColors.Blue600,
    lifelineVariant = QzdsPrimitiveColors.Mint700,
    timerNormal = QzdsPrimitiveColors.Black900,
    timerWarning = QzdsPrimitiveColors.Yellow700,
    timerDanger = QzdsPrimitiveColors.Red600,
)

val LocalQzdsGameColors = staticCompositionLocalOf { darkQzdsGameColors }
