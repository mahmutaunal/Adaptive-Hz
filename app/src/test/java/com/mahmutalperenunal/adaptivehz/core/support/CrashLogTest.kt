package com.mahmutalperenunal.adaptivehz.core.support

import android.app.Application
import android.content.Context
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], manifest = Config.NONE, application = Application::class)
class CrashLogTest {

    private val context: Context get() = RuntimeEnvironment.getApplication()
    private var originalHandler: Thread.UncaughtExceptionHandler? = null

    @Before
    fun rememberHandler() {
        originalHandler = Thread.getDefaultUncaughtExceptionHandler()
    }

    @After
    fun restoreHandler() {
        Thread.setDefaultUncaughtExceptionHandler(originalHandler)
    }

    @Test
    fun `saves the crash and still leaves it to the system`() {
        val error = IllegalStateException("broken")
        var handledBySystem: Throwable? = null
        Thread.setDefaultUncaughtExceptionHandler { _, received -> handledBySystem = received }

        CrashLog.install(context)
        Thread.getDefaultUncaughtExceptionHandler()!!
            .uncaughtException(Thread.currentThread(), error)

        assertEquals(error, handledBySystem)
        assertTrue(CrashLog.read(context)!!.contains("IllegalStateException: broken"))
    }

    @Test
    fun `offers every crash once and keeps it for later reports`() {
        assertNull(CrashLog.read(context))
        assertFalse(CrashLog.shouldOfferReport(context))

        repeat(2) {
            CrashLog.save(context.noBackupFilesDir, "main", RuntimeException("x"))
            assertTrue(CrashLog.shouldOfferReport(context))
            assertFalse(CrashLog.shouldOfferReport(context))
        }
        assertTrue(CrashLog.read(context)!!.contains("RuntimeException"))
    }

    @Test
    fun `a long stack trace keeps its start and its cause`() {
        val shortened = CrashLog.shorten("START" + "-".repeat(100_000) + "CAUSE")

        assertTrue(shortened.length < 5_000)
        assertTrue(shortened.startsWith("START"))
        assertTrue(shortened.endsWith("CAUSE"))
    }
}
