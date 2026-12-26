package com.mahmutalperenunal.adaptivehz.core.support

import android.app.Application
import android.content.Context
import android.provider.Settings
import com.mahmutalperenunal.adaptivehz.core.debug.CustomRateDebugState
import com.mahmutalperenunal.adaptivehz.core.debug.EngineDebugState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], manifest = Config.NONE, application = Application::class)
class SupportReportCollectorTest {

    private val context: Context get() = RuntimeEnvironment.getApplication()

    @Test
    fun `every topic produces a report without failing sections`() {
        SupportTopic.entries.forEach { topic ->
            val report = SupportReportCollector.collect(context, topic.sections).format()

            assertTrue(topic.name, report.startsWith("[App]\nVersion: "))
            assertFalse("${topic.name}\n$report", report.contains("Not readable"))
        }
    }

    @Test
    fun `lists every mode of the display and the vendor settings`() {
        Settings.Secure.putInt(context.contentResolver, "refresh_rate_mode", 2)

        val report = SupportReportCollector.collect(context, SupportTopic.RATES.sections).format()

        assertTrue(report, report.contains("Display 0:"))
        assertTrue(report, report.contains("(active)"))
        assertTrue(report, report.contains("secure/refresh_rate_mode = 2"))
    }

    @Test
    fun `never names the app the user was in`() {
        EngineDebugState.recordEvent("TYPE_VIEW_CLICKED", "com.example.private")

        val report = SupportReportCollector.collect(context, ReportSection.entries.toSet()).format()

        assertTrue(report, report.contains("Last event: TYPE_VIEW_CLICKED"))
        assertFalse(report, report.contains("com.example.private"))
    }

    @Test
    fun `shows what happened to the last custom rate`() {
        CustomRateDebugState.record(90, "not applied (Unsupported)", listOf("secure/x=90: write failed"))

        val report = SupportReportCollector.collect(context, ReportSection.entries.toSet()).format()
        CustomRateDebugState.clear()

        assertTrue(report, report.contains("Last custom rate: 90 Hz not applied (Unsupported), 0 s ago"))
        assertTrue(report, report.contains("\n  secure/x=90: write failed"))
        assertTrue(report, report.contains("Shizuku helper connected: no"))
    }

    @Test
    fun `recognizes refresh rate settings and nothing else`() {
        listOf("peak_refresh_rate", "miui_refresh_rate", "refresh_rate_mode", "key_all_rates")
            .forEach { assertTrue(it, SupportReportCollector.isRefreshRateSetting(it)) }
        listOf("android_id", "bluetooth_name", "default_input_method", "device_name", "sync_refresh")
            .forEach { assertFalse(it, SupportReportCollector.isRefreshRateSetting(it)) }
    }

    @Test
    fun `keeps only the name of an event`() {
        assertEquals("TYPE_X", SupportReportCollector.eventName("TYPE_X / com.example"))
        assertEquals("-", SupportReportCollector.eventName(""))
    }

    @Test
    fun `does not name the app that installed it`() {
        assertEquals("file", SupportReportCollector.installSource("com.google.android.packageinstaller"))
        assertEquals("another app", SupportReportCollector.installSource("com.example.store"))
        assertEquals("unknown", SupportReportCollector.installSource(null))
    }
}
