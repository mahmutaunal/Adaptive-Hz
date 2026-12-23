package com.mahmutalperenunal.adaptivehz.core.shizuku

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MonitorRestartPolicyTest {
    private val policy = MonitorRestartPolicy()

    @Test
    fun `restarts at once after a stable run`() {
        policy.onStarted(0)
        policy.onStopped(3_600_000)
        assertTrue(policy.canStart(3_600_000))
    }

    @Test
    fun `waits longer after every immediate stop up to five minutes`() {
        var now = 0L
        for (delay in listOf(5_000L, 10_000L, 20_000L, 40_000L, 80_000L, 160_000L, 300_000L, 300_000L)) {
            policy.onStarted(now)
            policy.onStopped(now)
            assertFalse(policy.canStart(now + delay - 1))
            now += delay
            assertTrue(policy.canStart(now))
        }
    }

    @Test
    fun `a stable run resets the waiting time`() {
        repeat(5) { policy.onStarted(0); policy.onStopped(0) }
        policy.onStarted(400_000)
        policy.onStopped(500_000)
        policy.onStarted(500_000)
        policy.onStopped(500_100)
        assertTrue(policy.canStart(505_100))
    }
}
