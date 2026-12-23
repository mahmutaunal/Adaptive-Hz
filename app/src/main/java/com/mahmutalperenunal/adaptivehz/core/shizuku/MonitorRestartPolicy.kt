package com.mahmutalperenunal.adaptivehz.core.shizuku

/**
 * Spaces out restarts of an input monitor that keeps stopping, so that a device which refuses it
 * is not asked again every few seconds. A monitor that ran for a while restarts immediately.
 */
internal class MonitorRestartPolicy {
    private var startedAt = 0L
    private var failures = 0
    private var nextStartAt = 0L

    @Synchronized
    fun canStart(now: Long): Boolean = now >= nextStartAt

    @Synchronized
    fun onStarted(now: Long) {
        startedAt = now
    }

    @Synchronized
    fun onStopped(now: Long) {
        if (now - startedAt >= STABLE_RUN_MS) {
            failures = 0
            nextStartAt = now
            return
        }
        val delay = (BASE_DELAY_MS shl failures.coerceAtMost(MAX_SHIFT)).coerceAtMost(MAX_DELAY_MS)
        failures++
        nextStartAt = now + delay
    }

    private companion object {
        const val STABLE_RUN_MS = 60_000L
        const val BASE_DELAY_MS = 5_000L
        const val MAX_DELAY_MS = 5 * 60_000L
        const val MAX_SHIFT = 6
    }
}
