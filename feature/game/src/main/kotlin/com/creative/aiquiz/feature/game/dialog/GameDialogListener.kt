package com.creative.aiquiz.feature.game.dialog

import androidx.compose.runtime.Stable

@Stable
interface GameDialogListener {

    fun onDismissDialog()

    fun onConfirmWalkAway()

    fun onBackToMenu()

    fun onPlayAgain()

    fun onShareResult(text: String)
}
