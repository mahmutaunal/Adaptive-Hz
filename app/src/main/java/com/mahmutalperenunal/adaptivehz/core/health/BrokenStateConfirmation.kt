package com.mahmutalperenunal.adaptivehz.core.health

/**
 * Accepts a broken service only when it is still broken [delayMs] later. A service that has just
 * been started or unfrozen by the system needs a moment before its first heartbeat.
 */
internal class BrokenStateConfirmation(private val delayMs: Long) {

    enum class Outcome { HEALTHY, FIRST_SEEN, PENDING, CONFIRMED }

    private var brokenSince: Long? = null

    @Volatile
    var isConfirmed = false
        private set

    @Synchronized
    fun observe(broken: Boolean, now: Long): Outcome {
        if (!broken) {
            brokenSince = null
            isConfirmed = false
            return Outcome.HEALTHY
        }
        if (isConfirmed) return Outcome.CONFIRMED

        val since = brokenSince
        if (since == null) {
            brokenSince = now
            return Outcome.FIRST_SEEN
        }
        if (now - since < delayMs) return Outcome.PENDING

        isConfirmed = true
        return Outcome.CONFIRMED
    }
}
