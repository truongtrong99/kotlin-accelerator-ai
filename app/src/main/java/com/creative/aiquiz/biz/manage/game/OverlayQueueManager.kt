package com.creative.aiquiz.biz.manage.game

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import java.util.LinkedList
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/**
 * Thread-safe FIFO queue for UI overlays.
 *
 * Exposes front overlay via [currentOverlay] StateFlow.
 *
 * @see UIOverlay for overlay types
 */
class OverlayQueueManager {

    companion object {
        private const val TAG = "OverlayQueueManager"
    }

    private val lock = ReentrantLock()
    private val queue = LinkedList<QueuedOverlay>()
    private val _currentOverlay = MutableStateFlow<UIOverlay>(UIOverlay.None)

    /** Current overlay to display (front of queue, or [UIOverlay.None] if empty). */
    val currentOverlay: StateFlow<UIOverlay> = _currentOverlay.asStateFlow()

    /** Enqueue an overlay at the end of the queue. */
    fun enqueue(overlay: UIOverlay) = lock.withLock {
        val queued = QueuedOverlay(overlay = overlay)
        queue.offer(queued)
        Timber.tag(TAG).d("enqueue: %s (queue size: %d)", overlay::class.simpleName, queue.size)
        publishCurrent()
    }

    /** Dismiss the front overlay and advance queue. */
    fun dismissCurrent() = lock.withLock {
        val removed = queue.poll()
        Timber.tag(TAG).d(
            "dismissCurrent: %s (queue size: %d)",
            removed?.overlay?.let { it::class.simpleName } ?: "none",
            queue.size
        )
        publishCurrent()
    }

    /** Clear all overlays from queue. */
    fun clear(): Unit = lock.withLock {
        val size = queue.size
        queue.clear()
        publishCurrent()
        Timber.tag(TAG).d("clear: removed %d overlays", size)
    }

    /** Peek at the front overlay without removing. */
    fun peek(): QueuedOverlay? = lock.withLock { queue.peek() }

    /** Check if queue is empty. */
    fun isEmpty(): Boolean = lock.withLock { queue.isEmpty() }

    /** Get current queue size. */
    fun size(): Int = lock.withLock { queue.size }

    /** Publish front overlay to StateFlow. Must be called within lock. */
    private fun publishCurrent() {
        _currentOverlay.value = queue.peek()?.overlay ?: UIOverlay.None
    }
}
