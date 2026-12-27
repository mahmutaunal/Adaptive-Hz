package com.mahmutalperenunal.adaptivehz.core.shizuku

import org.junit.Assert.assertEquals
import org.junit.Test

class ShizukuPermissionGranterTest {

    private val xiaomiAnswer = """

        Exception occurred while executing 'grant':
        java.lang.SecurityException: Neither user 2000 nor current process has android.permission.GRANT_RUNTIME_PERMISSIONS.
        	at android.app.ContextImpl.enforce(ContextImpl.java:2243)
    """.trimIndent()

    @Test
    fun `the permission state decides, not the command`() {
        assertEquals(ShizukuGrantResult.GRANTED, ShizukuPermissionGranter.resolve(true, null))
        assertEquals(ShizukuGrantResult.FAILED, ShizukuPermissionGranter.resolve(false, ""))
    }

    @Test
    fun `tells a phone that refuses from a helper that did not start`() {
        assertEquals(ShizukuGrantResult.BLOCKED, ShizukuPermissionGranter.resolve(false, xiaomiAnswer))
        assertEquals(ShizukuGrantResult.NOT_CONNECTED, ShizukuPermissionGranter.resolve(false, null))
        assertEquals(ShizukuGrantResult.FAILED, ShizukuPermissionGranter.resolve(false, "pm ended with 1"))
    }

    @Test
    fun `the report names the reason in one line`() {
        assertEquals(
            "java.lang.SecurityException: Neither user 2000 nor current process has " +
                "android.permission.GRANT_RUNTIME_PERMISSIONS.",
            ShizukuPermissionGranter.summarize(xiaomiAnswer)
        )
        assertEquals("no message", ShizukuPermissionGranter.summarize(""))
    }

    /** Shizuku ends a user service with this code; it is fixed by the Shizuku server. */
    @Test
    fun `shizuku can end the permission helper`() {
        val destroyCode = IPermissionGrantService.Stub::class.java
            .getDeclaredField("TRANSACTION_destroy")
            .apply { isAccessible = true }
            .getInt(null)

        assertEquals(16_777_115, destroyCode)
    }
}
