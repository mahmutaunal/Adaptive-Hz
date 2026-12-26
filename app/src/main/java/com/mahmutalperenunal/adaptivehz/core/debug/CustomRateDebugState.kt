package com.mahmutalperenunal.adaptivehz.core.debug

/**
 * What happened when a custom rate was last tried, for the report the user can send.
 *
 * Only describes; nothing in the app may decide anything based on it.
 */
object CustomRateDebugState {
    data class Attempt(
        val rateHz: Int,
        val outcome: String,
        /** What the phone did with each setting that was tried, in order. */
        val steps: List<String>,
        val finishedAt: Long
    )

    @Volatile
    var lastAttempt: Attempt? = null
        private set

    fun record(rateHz: Int, outcome: String, steps: List<String>) {
        lastAttempt = Attempt(rateHz, outcome, steps.toList(), System.currentTimeMillis())
    }

    fun clear() {
        lastAttempt = null
    }
}
