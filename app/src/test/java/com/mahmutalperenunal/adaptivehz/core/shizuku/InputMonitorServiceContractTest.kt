package com.mahmutalperenunal.adaptivehz.core.shizuku

import org.junit.Assert.assertEquals
import org.junit.Test

class InputMonitorServiceContractTest {

    /** Shizuku ends a user service with this code; it is fixed by the Shizuku server. */
    @Test
    fun `shizuku can end the input monitor process`() {
        val destroyCode = IInputMonitorService.Stub::class.java
            .getDeclaredField("TRANSACTION_destroy")
            .apply { isAccessible = true }
            .getInt(null)

        assertEquals(16_777_115, destroyCode)
    }
}
