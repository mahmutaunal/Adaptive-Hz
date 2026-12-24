package com.mahmutalperenunal.adaptivehz.core.telemetry

import android.app.Application
import android.content.Context
import com.mahmutalperenunal.adaptivehz.core.engine.model.AdaptiveHzMode
import com.mahmutalperenunal.adaptivehz.core.engine.model.AppRefreshProfileMode
import com.mahmutalperenunal.adaptivehz.core.prefs.AdaptiveHzPrefs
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
class UsageReporterTest {

    private val context: Context get() = RuntimeEnvironment.getApplication()

    @Test
    fun `is on until the user turns it off`() {
        assertTrue(AdaptiveHzPrefs.isUsageReportingEnabled(context))

        UsageReporter.setEnabled(context, false)

        assertFalse(AdaptiveHzPrefs.isUsageReportingEnabled(context))
    }

    @Test
    fun `does nothing and never fails without a Firebase project`() {
        UsageReporter.start(context)

        UsageReporter.modeSelected(AdaptiveHzMode.ADAPTIVE)
        UsageReporter.reportActiveDay(context)

        assertFalse(UsageReporter.isActive(context))
    }

    @Test
    fun `reports a day only once`() {
        assertTrue(AdaptiveHzPrefs.markUsageReportedOn(context, 100))
        assertFalse(AdaptiveHzPrefs.markUsageReportedOn(context, 100))
        assertTrue(AdaptiveHzPrefs.markUsageReportedOn(context, 101))
    }

    @Test
    fun `the daily report names no app and fits the limits of Analytics`() {
        AdaptiveHzPrefs.setAppRefreshProfileModes(
            context,
            listOf("com.example.private"),
            AppRefreshProfileMode.FORCE_MAX
        )

        val report = UsageReporter.readSetup(context)

        assertEquals(
            setOf(
                "mode", "vendor", "shizuku", "supported_rates", "custom_rates",
                "custom_rate_used", "rejected_rates", "stability_mode"
            ),
            report.keySet()
        )
        report.keySet().forEach { key ->
            val value = report.getString(key)!!
            assertTrue(key, value.length <= 100)
            assertFalse(key, "example" in value)
        }
    }

    @Test
    fun `joins rates in order`() {
        assertEquals("60-90-120", UsageReporter.joinRates(setOf(120, 60, 90)))
        assertEquals("none", UsageReporter.joinRates(emptySet()))
    }
}
