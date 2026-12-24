package com.mahmutalperenunal.adaptivehz.core.shizuku

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DisplayLimitLeaseTest {
    private val settings = mutableMapOf<String, String?>("peak_refresh_rate" to "120.0")
    private val rejected = mutableSetOf<String>()
    private val lease = DisplayLimitLease { key, value ->
        (key !in rejected).also { if (it) settings[key] = value }
    }
    private val originals = mapOf("peak_refresh_rate" to "120.0", "min_refresh_rate" to null)
    private val low = listOf("min_refresh_rate" to "0.0", "peak_refresh_rate" to "60.0")

    @Test
    fun `restores present and missing settings`() {
        assertTrue(lease.apply(low, originals))
        assertEquals("60.0", settings["peak_refresh_rate"])
        assertTrue(lease.restore())
        assertEquals("120.0", settings["peak_refresh_rate"])
        assertEquals(null, settings["min_refresh_rate"])
    }

    @Test
    fun `a failed restore is retried and nothing is written without a lease`() {
        assertTrue(lease.restore())
        lease.apply(low, originals)
        rejected += "peak_refresh_rate"
        assertFalse(lease.restore())
        rejected.clear()
        assertTrue(lease.restore())
        assertEquals("120.0", settings["peak_refresh_rate"])
    }

    @Test
    fun `refuses a change without a known original`() {
        assertFalse(lease.apply(low, mapOf("peak_refresh_rate" to "120.0")))
        assertEquals("120.0", settings["peak_refresh_rate"])
    }

    @Test
    fun `accepts only numeric or missing values`() {
        listOf(null, "0", "59.94").forEach { assertTrue(DisplayLimitLease.isValidValue(it)) }
        listOf("", "-1", "NaN", "60; reboot").forEach {
            assertFalse(DisplayLimitLease.isValidValue(it))
        }
    }
}
