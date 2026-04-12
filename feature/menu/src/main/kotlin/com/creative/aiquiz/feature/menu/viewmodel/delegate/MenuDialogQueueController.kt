package com.creative.aiquiz.feature.menu.viewmodel.delegate

import com.creative.aiquiz.feature.menu.screen.MenuDialogState
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class MenuDialogQueueController {

    private val _queue = MutableStateFlow<PersistentList<MenuDialogState>>(persistentListOf())
    val queue: StateFlow<PersistentList<MenuDialogState>> = _queue.asStateFlow()

    fun enqueue(dialog: MenuDialogState) {
        _queue.update { current ->
            if (dialog in current) current else current.add(dialog)
        }
    }

    fun dismissCurrent() {
        _queue.update { current ->
            if (current.isNotEmpty()) current.removeAt(0) else current
        }
    }

    fun updateCurrent(dialog: MenuDialogState) {
        _queue.update { current ->
            if (current.isNotEmpty()) current.set(0, dialog) else current
        }
    }
}
