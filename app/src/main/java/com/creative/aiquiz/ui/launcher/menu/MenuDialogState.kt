package com.creative.aiquiz.ui.launcher.menu

/**
 * Represents the currently visible dialog in the Menu screen.
 * Enforces mutual exclusivity - only one dialog can be shown at a time.
 */
sealed class MenuDialogState {
    /** No dialog is currently shown */
    data object None : MenuDialogState()

    /** Auth sign-in dialog is shown */
    data object Auth : MenuDialogState()

    /** Sign-out confirmation dialog is shown */
    data object SignOutConfirm : MenuDialogState()
}
