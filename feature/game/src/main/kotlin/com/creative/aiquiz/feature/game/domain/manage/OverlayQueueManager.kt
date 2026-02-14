package com.creative.aiquiz.feature.game.domain.manage

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import java.util.LinkedList
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

class OverlayQueueManager {

    companion object {
        private const val TAG = "OverlayQueueManager"
    }

    private val lock = ReentrantLock()
    private val queue = LinkedList<QueuedOverlay>()
    private val _currentOverlay = MutableStateFlow<UIOverlay>(UIOverlay.None)

    val currentOverlay: StateFlow<UIOverlay> = _currentOverlay.asStateFlow()

    fun enqueue(overlay: UIOverlay) = lock.withLock {
        val queued = QueuedOverlay(overlay = overlay)
        queue.offer(queued)
        Timber.tag(TAG).d("enqueue: %s (queue size: %d)", overlay::class.simpleName, queue.size)
        publishCurrent()
    }

    fun dismissCurrent() = lock.withLock {
        val removed = queue.poll()
        Timber.tag(TAG).d(
            "dismissCurrent: %s (queue size: %d)",
            removed?.overlay?.let { it::class.simpleName } ?: "none",
            queue.size
        )
        publishCurrent()
    }

    fun clear(): Unit = lock.withLock {
        val size = queue.size
        queue.clear()
        publishCurrent()
        Timber.tag(TAG).d("clear: removed %d overlays", size)
    }

    fun replaceCurrentIfLoading(newOverlay: UIOverlay) = lock.withLock {
        val current = queue.peek()?.overlay
        if (current is UIOverlay.AIAssistantHint && current.isLoading) {
            queue.poll()
            queue.offerFirst(QueuedOverlay(overlay = newOverlay))
            Timber.tag(TAG).d("replaceCurrentIfLoading: replaced loading with %s", newOverlay::class.simpleName)
            publishCurrent()
        }
    }

    fun peek(): QueuedOverlay? = lock.withLock { queue.peek() }

    fun isEmpty(): Boolean = lock.withLock { queue.isEmpty() }

    fun size(): Int = lock.withLock { queue.size }

    private fun publishCurrent() {
        _currentOverlay.value = queue.peek()?.overlay ?: UIOverlay.None
    }
}
