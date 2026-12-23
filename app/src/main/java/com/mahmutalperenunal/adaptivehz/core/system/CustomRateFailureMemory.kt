package com.mahmutalperenunal.adaptivehz.core.system

import java.util.concurrent.ConcurrentHashMap

/**
 * Remembers rates the device did not accept. Verifying a rate can take seconds, so a rate that
 * never works must not be tried again on every touch. One failure is tolerated as a hiccup.
 */
internal class CustomRateFailureMemory(private val maxFailures: Int = 2) {
    private val failures = ConcurrentHashMap<Int, Int>()

    fun isRejected(refreshRateHz: Int): Boolean = (failures[refreshRateHz] ?: 0) >= maxFailures

    fun recordFailure(refreshRateHz: Int) {
        failures[refreshRateHz] = (failures[refreshRateHz] ?: 0) + 1
    }

    fun recordSuccess(refreshRateHz: Int) {
        failures.remove(refreshRateHz)
    }

    fun clear() = failures.clear()
}
