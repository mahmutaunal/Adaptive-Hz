package com.mahmutalperenunal.adaptivehz.core.engine

import com.mahmutalperenunal.adaptivehz.core.engine.model.AdaptiveHzMode
import com.mahmutalperenunal.adaptivehz.core.engine.model.AppRefreshProfileMode
import com.mahmutalperenunal.adaptivehz.core.prefs.AdaptiveHzPrefs
import com.mahmutalperenunal.adaptivehz.core.shizuku.ShizukuRefreshRateBridge
import com.mahmutalperenunal.adaptivehz.core.system.CustomRefreshRateController
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/** Runs the engine on phones that follow Android's own refresh-rate limits. */
class DisplayLimitEngineTest : EngineTestHarness() {

    private val shizuku = FakeInputMonitorService()

    @Before
    fun prepare() {
        CustomRefreshRateController.forgetRejectedRates()
        AdaptiveHzPrefs.clearDisplayLimitOriginals(context)
        shizuku.systemSettings += mapOf(PEAK to "120.0", MIN to null)
    }

    @After
    fun disconnect() = ShizukuRefreshRateBridge.detach(shizuku)

    @Test
    fun `aosp switches between the low ceiling and the pinned maximum`() {
        connect()
        useDevice("Google")
        startIn(AdaptiveHzMode.ADAPTIVE)
        assertLimits(min = "0.0", peak = "60.0")

        send(CLICKED, APP)
        assertLimits(min = "120.0", peak = "120.0")
        advance(5_000)
        assertLimits(min = "0.0", peak = "60.0")
        assertEquals(emptyList<Any>(), FakeSecureSettings.writes)
    }

    @Test
    fun `turning off puts back exactly the previous values`() {
        connect()
        useDevice("Nothing")
        startIn(AdaptiveHzMode.FORCE_MAX)
        assertLimits(min = "120.0", peak = "120.0")

        restartIn(AdaptiveHzMode.OFF)
        assertLimits(min = null, peak = "120.0")
        assertNull(AdaptiveHzPrefs.getDisplayLimitOriginals(context))
    }

    @Test
    fun `the previous values survive an app restart while a limit is held`() {
        connect()
        useDevice("Google")
        startIn(AdaptiveHzMode.FORCE_MIN)
        restartIn(AdaptiveHzMode.FORCE_MAX)
        restartIn(AdaptiveHzMode.OFF)
        assertLimits(min = null, peak = "120.0")
    }

    @Test
    fun `without shizuku nothing is written and the mode follows once it is ready`() {
        useDevice("Google")
        startIn(AdaptiveHzMode.FORCE_MIN)
        useAppFor(APP)
        assertEquals(emptyList<Any>(), shizuku.limitWrites)
        assertNull(AdaptiveHzPrefs.getDisplayLimitOriginals(context))

        connect()
        engine!!.reapplyCurrentMode("ready")
        idle()
        assertLimits(min = "0.0", peak = "60.0")
    }

    @Test
    fun `a persistent mode is not written again for every event`() {
        connect()
        useDevice("Google")
        startIn(AdaptiveHzMode.FORCE_MAX)
        repeat(5) { send(CLICKED, APP) }
        assertEquals(2, shizuku.limitWrites.size) // the start and the first app coming forward
    }

    @Test
    fun `lenovo keeps its own key, the peak and the minimum equal`() {
        shizuku.systemSettings[LENOVO] = "120.0"
        connect()
        useDisplay(120f, 60f, 144f, 30f, 90f)
        useDevice("Lenovo")
        startIn(AdaptiveHzMode.ADAPTIVE)
        assertLimits(min = "60.0", peak = "60.0", lenovo = "60.0")

        send(CLICKED, APP)
        assertLimits(min = "144.0", peak = "144.0", lenovo = "144.0")

        restartIn(AdaptiveHzMode.OFF)
        assertLimits(min = null, peak = "120.0", lenovo = "120.0")
    }

    @Test
    fun `an app profile with a custom rate is pinned and released on aosp`() {
        useDisplay(120f, 60f, 90f)
        connect()
        profiles[PINNED_APP] = AppRefreshProfileMode.FORCE_MAX
        AdaptiveHzPrefs.setAppCustomMaximumRate(context, PINNED_APP, 90)
        useDevice("Nothing")
        startIn(AdaptiveHzMode.ADAPTIVE)

        useAppFor(PINNED_APP)
        assertLimits(min = "90.0", peak = "90.0")
        send(WINDOW_CHANGED, APP)
        assertLimits(min = "0.0", peak = "60.0")
    }

    @Test
    fun `a custom idle rate is used between touches only`() {
        useDisplay(120f, 60f, 90f, 30f)
        connect()
        useDevice("Nothing")
        AdaptiveHzPrefs.setGlobalAdaptiveIdleRate(context, 30)
        startIn(AdaptiveHzMode.ADAPTIVE)
        assertLimits(min = "30.0", peak = "30.0")

        send(CLICKED, APP)
        assertLimits(min = "120.0", peak = "120.0")
        advance(5_000)
        assertLimits(min = "30.0", peak = "30.0")

        AdaptiveHzPrefs.setGlobalAdaptiveIdleRate(context, null)
        restartIn(AdaptiveHzMode.ADAPTIVE)
        assertLimits(min = "0.0", peak = "60.0")
        restartIn(AdaptiveHzMode.FORCE_MIN)
        assertLimits(min = "0.0", peak = "60.0")
    }

    @Test
    fun `an unknown phone keeps its setting and gets the limits only with shizuku`() {
        useDevice("Motorola")
        startIn(AdaptiveHzMode.ADAPTIVE)
        send(CLICKED, APP)
        advance(5_000)
        assertWrites(SAMSUNG_KEY, 0, 2, 0)
        assertEquals(emptyList<Any>(), shizuku.limitWrites)

        connect()
        send(CLICKED, APP)
        assertEquals("2", FakeSecureSettings.value(SAMSUNG_KEY))
        assertLimits(min = "120.0", peak = "120.0")
    }

    @Test
    fun `samsung and xiaomi never touch the android limits`() {
        connect()
        listOf("samsung", "Xiaomi").forEach { maker ->
            useDevice(maker)
            AdaptiveHzMode.entries.forEach { mode ->
                engine?.stop()
                startIn(mode)
                useAppFor(APP)
                advance(5_000)
            }
        }
        assertEquals(emptyList<Any>(), shizuku.limitWrites)
        assertNull(AdaptiveHzPrefs.getDisplayLimitOriginals(context))
    }

    private fun connect() = ShizukuRefreshRateBridge.attach(shizuku)

    private fun assertLimits(min: String?, peak: String?, lenovo: String? = null) = assertEquals(
        listOf(min, peak, lenovo),
        listOf(MIN, PEAK, LENOVO).map { shizuku.systemSettings[it] }
    )

    private companion object {
        const val MIN = "min_refresh_rate"
        const val PEAK = "peak_refresh_rate"
        const val LENOVO = "key_all_rates"
        const val PINNED_APP = "com.example.pinned"
    }
}
