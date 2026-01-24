package com.creative.aiquiz.feature.menu.screen

sealed class MenuDialogState {

    data object None : MenuDialogState()

    data object Auth : MenuDialogState()

    data object SignOutConfirm : MenuDialogState()
}
