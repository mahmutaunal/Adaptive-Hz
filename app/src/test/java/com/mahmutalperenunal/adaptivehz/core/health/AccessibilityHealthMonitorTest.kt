package com.mahmutalperenunal.adaptivehz.core.health

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.os.Looper
import android.provider.Settings
import com.mahmutalperenunal.adaptivehz.core.engine.AdaptiveHzRuntimeState
import com.mahmutalperenunal.adaptivehz.core.engine.AdaptiveHzRuntimeState.AccessibilityState
import com.mahmutalperenunal.adaptivehz.core.engine.model.AdaptiveHzMode
import com.mahmutalperenunal.adaptivehz.core.prefs.AdaptiveHzPrefs
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSystemClock

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class AccessibilityHealthMonitorTest {

    private val app: Application get() = RuntimeEnvironment.getApplication()

    @Before
    fun setUp() {
        AdaptiveHzPrefs.syncLegacyStateFromMode(app, AdaptiveHzMode.OFF)
        AccessibilityHealthMonitor.check(app, "reset")
        AccessibilityHeartbeat.reset()

        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        Settings.Secure.putString(
            app.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            "${app.packageName}/com.mahmutalperenunal.adaptivehz.core.service.AdaptiveHzService"
        )
        AdaptiveHzPrefs.syncLegacyStateFromMode(app, AdaptiveHzMode.ADAPTIVE)
    }

    @Test
    fun `service is healthy right after a long sleep`() {
        AccessibilityHeartbeat.mark()
        ShadowSystemClock.simulateDeepSleep(Duration.ofHours(8))

        assertEquals(AccessibilityState.WORKING, AdaptiveHzRuntimeState.getAccessibilityState(app))
        AccessibilityHealthMonitor.check(app, "test")
        idle(5)
        assertEquals(0, warnings())
    }

    @Test
    fun `a service that stays silent is reported`() {
        AccessibilityHeartbeat.mark()
        idle(9)
        assertEquals(AccessibilityState.BROKEN, AdaptiveHzRuntimeState.getAccessibilityState(app))

        AccessibilityHealthMonitor.check(app, "test")
        assertEquals("not before it is confirmed", 0, warnings())
        idle(5)
        assertEquals(1, warnings())

        AccessibilityHeartbeat.mark()
        AccessibilityHealthMonitor.check(app, "test")
        assertEquals("removed once it works again", 0, warnings())
    }

    @Test
    fun `a service that connects after the process started is not reported`() {
        AccessibilityHealthMonitor.check(app, "test")
        idle(2)
        AccessibilityHeartbeat.mark()
        idle(5)
        assertEquals(0, warnings())
    }

    @Test
    fun `a disabled service is reported at once and an unused one never`() {
        Settings.Secure.putString(
            app.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, ""
        )
        AccessibilityHealthMonitor.check(app, "test")
        assertEquals(1, warnings())

        AdaptiveHzPrefs.syncLegacyStateFromMode(app, AdaptiveHzMode.OFF)
        AccessibilityHealthMonitor.check(app, "test")
        idle(5)
        assertEquals(0, warnings())
    }

    private fun idle(seconds: Long) =
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(seconds))

    private fun warnings(): Int =
        shadowOf(app.getSystemService(NotificationManager::class.java)).size()
}
