package com.mahmutalperenunal.adaptivehz.core.prefs

import android.app.Application
import android.content.Context
import com.mahmutalperenunal.adaptivehz.core.engine.model.AdaptiveHzMode
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], manifest = Config.NONE, application = Application::class)
class DefaultModeTest {

    private val context: Context get() = RuntimeEnvironment.getApplication()

    @Test
    fun `fresh install starts adaptive and stays adaptive after an update`() {
        installedAt(first = 1_000, updated = 1_000)
        assertEquals(AdaptiveHzMode.ADAPTIVE, AdaptiveHzPrefs.getCurrentMode(context))

        installedAt(first = 1_000, updated = 2_000)
        assertEquals(AdaptiveHzMode.ADAPTIVE, AdaptiveHzPrefs.getCurrentMode(context))
    }

    @Test
    fun `updated install that never chose a mode keeps minimum`() {
        installedAt(first = 1_000, updated = 2_000)
        assertEquals(AdaptiveHzMode.FORCE_MIN, AdaptiveHzPrefs.getCurrentMode(context))
    }

    @Test
    fun `every mode chosen before is kept`() {
        installedAt(first = 1_000, updated = 1_000)
        AdaptiveHzMode.entries.forEach { mode ->
            AdaptiveHzPrefs.syncLegacyStateFromMode(context, mode)
            assertEquals(mode, AdaptiveHzPrefs.getCurrentMode(context))
        }
    }

    @Test
    fun `mode stored by very old versions is kept`() {
        installedAt(first = 1_000, updated = 1_000)
        AdaptiveHzPrefs.setAppEnabled(context, true)
        AdaptiveHzPrefs.setManualTarget(context, "maximum")
        assertEquals(AdaptiveHzMode.FORCE_MAX, AdaptiveHzPrefs.getCurrentMode(context))
    }

    private fun installedAt(first: Long, updated: Long) {
        shadowOf(context.packageManager).getInternalMutablePackageInfo(context.packageName).apply {
            firstInstallTime = first
            lastUpdateTime = updated
        }
    }
}
