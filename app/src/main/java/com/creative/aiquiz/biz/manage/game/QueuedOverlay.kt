package com.creative.aiquiz.biz.manage.game

/**
 * Wrapper for queued overlay with tracking metadata.
 * Used by [OverlayQueueManager] for FIFO queue management.
 *
 * @property overlay The actual overlay to display
 * @property timestamp When this overlay was enqueued (for debugging/ordering verification)
 */

data class QueuedOverlay(
    val overlay: UIOverlay,
    val timestamp: Long = System.currentTimeMillis()
)
