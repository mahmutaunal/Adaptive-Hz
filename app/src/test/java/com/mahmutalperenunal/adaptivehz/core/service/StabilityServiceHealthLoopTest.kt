package com.mahmutalperenunal.adaptivehz.core.service

import android.app.Application
import android.content.Context
import android.os.Looper
import com.mahmutalperenunal.adaptivehz.core.engine.model.AdaptiveHzMode
import com.mahmutalperenunal.adaptivehz.core.prefs.AdaptiveHzPrefs
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class StabilityServiceHealthLoopTest {

    private val context: Context get() = RuntimeEnvironment.getApplication()

    @Test
    fun `health checks resume when turned off and on again`() {
        AdaptiveHzPrefs.setKeepAliveEnabled(context, true)
        AdaptiveHzPrefs.syncLegacyStateFromMode(context, AdaptiveHzMode.ADAPTIVE)
        val service = Robolectric.buildService(StabilityForegroundService::class.java).create()
        service.startCommand(0, 1)
        assertEquals("while on", true, checkedWithin(6))

        AdaptiveHzPrefs.syncLegacyStateFromMode(context, AdaptiveHzMode.OFF)
        checkedWithin(12)
        assertEquals("while off", false, checkedWithin(12))

        AdaptiveHzPrefs.syncLegacyStateFromMode(context, AdaptiveHzMode.ADAPTIVE)
        service.startCommand(0, 2)
        assertEquals("on again", true, checkedWithin(6))
        assertEquals("keeps running", true, checkedWithin(6))
    }

    private fun checkedWithin(seconds: Long): Boolean {
        AdaptiveHzPrefs.setAccessibilityLastHealthState(context, "")
        shadowOf(Looper.getMainLooper()).idleFor(seconds, TimeUnit.SECONDS)
        return AdaptiveHzPrefs.getAccessibilityLastHealthState(context).isNotEmpty()
    }
}
