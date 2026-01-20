package com.creative.aiquiz.ui.launcher.game.dialog

/**
 * Listener interface for game dialog callbacks.
 * Implemented by GameViewModel to handle dialog interactions.
 */
interface GameDialogListener {
    /** Dismiss the current dialog (AI Assistant, AI Explanation, Money Ladder, etc.) */
    fun onDismissDialog()

    /** User confirmed walk away action */
    fun onConfirmWalkAway()

    /** User chose to go back to menu */
    fun onBackToMenu()

    /** User chose to play again after game ended/victory */
    fun onPlayAgain()

    /** User chose to watch ad to continue */
    fun onWatchAd()

    /** Watch ad dialog timed out */
    fun onWatchAdTimeout()
}
