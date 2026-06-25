package com.creative.kta.feature.menu.viewmodel

import com.creative.kta.feature.menu.screen.MenuDialogState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class MenuDialogQueueController {

    private val _queue = MutableStateFlow<ImmutableList<MenuDialogState>>(persistentListOf())
    val queue: StateFlow<ImmutableList<MenuDialogState>> = _queue.asStateFlow()

    fun enqueue(dialog: MenuDialogState) {
        _queue.update { current ->
            if (dialog in current) {
                current
            } else {
                current.toMutableList().apply { add(dialog) }.toImmutableList()
            }
        }
    }

    fun showNow(dialog: MenuDialogState) {
        _queue.update { current ->
            if (current.isNotEmpty()) {
                mutableListOf(dialog).apply {
                    addAll(current.drop(1).filterNot { it == dialog })
                }.toImmutableList()
            } else {
                persistentListOf(dialog)
            }
        }
    }

    fun dismissCurrent() {
        _queue.update { current ->
            if (current.isNotEmpty()) {
                current.toMutableList().apply {
                    removeAt(0)
                }.toImmutableList()
            } else {
                current
            }
        }
    }

    fun updateCurrent(dialog: MenuDialogState) {
        _queue.update { current ->
            if (current.isNotEmpty()) {
                current.toMutableList().apply {
                    set(0, dialog)
                }.toImmutableList()
            } else {
                current
            }
        }
    }
}
