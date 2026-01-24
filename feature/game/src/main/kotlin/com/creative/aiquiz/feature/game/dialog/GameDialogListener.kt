package com.creative.aiquiz.feature.game.dialog

interface GameDialogListener {

    fun onDismissDialog()

    fun onConfirmWalkAway()

    fun onBackToMenu()

    fun onPlayAgain()

    fun onWatchAd()

    fun onWatchAdTimeout()
}
