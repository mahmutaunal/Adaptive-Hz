package com.mahmutalperenunal.adaptivehz.core.health

import android.os.SystemClock
import androidx.annotation.VisibleForTesting

/**
 * Last sign of life from the accessibility service, which runs in this process.
 *
 * Age is measured in uptime: beats pause while the phone sleeps, and so does this clock, so a
 * healthy service does not look dead right after waking up.
 */
object AccessibilityHeartbeat {
    private const val TIMEOUT_MS = 8_000L

    @Volatile
    private var lastBeatUptime: Long? = null

    /** Wall-clock time of the last beat for display, or 0 when there was none in this process. */
    @Volatile
    var lastBeatAt = 0L
        private set

    fun mark() {
        lastBeatUptime = SystemClock.uptimeMillis()
        lastBeatAt = System.currentTimeMillis()
    }

    fun isAlive(): Boolean {
        val last = lastBeatUptime ?: return false
        return SystemClock.uptimeMillis() - last <= TIMEOUT_MS
    }

    @VisibleForTesting
    internal fun reset() {
        lastBeatUptime = null
        lastBeatAt = 0L
    }
}
