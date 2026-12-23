package com.mahmutalperenunal.adaptivehz.core.engine

import com.mahmutalperenunal.adaptivehz.core.engine.model.AdaptiveHzMode
import com.mahmutalperenunal.adaptivehz.core.prefs.AdaptiveHzPrefs
import com.mahmutalperenunal.adaptivehz.core.shizuku.ShizukuRefreshRateBridge
import com.mahmutalperenunal.adaptivehz.core.system.CustomRefreshRateController
import com.mahmutalperenunal.adaptivehz.core.system.isSuccess
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.robolectric.shadows.ShadowSystemProperties

/** Runs the engine with a custom rate selected, against a simulated Shizuku service. */
class CustomRateEngineTest : EngineTestHarness() {

    private var service: FakeInputMonitorService? = null

    @Before
    fun forgetEarlierTests() {
        CustomRefreshRateController.forgetRejectedRates()
        CustomRefreshRateController.restoreOriginal(context)
    }

    @After
    fun disconnect() {
        ShizukuRefreshRateBridge.detach(service)
    }

    // Robolectric can change the simulated panel only from the main thread, so rates that work are
    // verified on the controller and rates that do not work through the whole engine.

    @Test
    fun `hyperos 3 applies a working custom rate and restores the previous value`() {
        startHyperOs3(adaptiveTarget = 90)
        connect(FakeInputMonitorService(onRate = ::showRate))

        assertTrue(CustomRefreshRateController.applyFixedRate(context, 90).isSuccess)
        assertEquals("90", FakeSecureSettings.value(MIUI_KEY))
        assertTrue(CustomRefreshRateController.restoreOriginal(context))
        assertEquals("60", FakeSecureSettings.value(MIUI_KEY))
    }

    @Test
    fun `hyperos 3 stops trying a rate the panel ignores and keeps the vendor path working`() {
        val ignoring = connect(FakeInputMonitorService())
        startHyperOs3(adaptiveTarget = 90)

        repeat(2) { touchAndWait() }
        val attempts = ignoring.requestedRates.size
        assertTrue(attempts > 0)

        repeat(5) {
            send(CLICKED, APP)
            assertEquals("120", FakeSecureSettings.value(MIUI_KEY))
            advance(5_000)
            assertEquals("60", FakeSecureSettings.value(MIUI_KEY))
        }
        assertEquals(attempts, ignoring.requestedRates.size)
        assertEquals(setOf(90), CustomRefreshRateController.unavailableRates.value)

        CustomRefreshRateController.forgetRejectedRates()
        touchAndWait()
        assertTrue(ignoring.requestedRates.size > attempts)
    }

    @Test
    fun `a missing shizuku is not held against the rate`() {
        startHyperOs3(adaptiveTarget = 90)
        repeat(5) { touchAndWait() }
        assertEquals(emptySet<Int>(), CustomRefreshRateController.unavailableRates.value)

        connect(FakeInputMonitorService(onRate = ::showRate))
        assertTrue(CustomRefreshRateController.applyFixedRate(context, 90).isSuccess)
    }

    @Test
    fun `without shizuku a custom maximum falls back and still recovers from changes`() {
        AdaptiveHzPrefs.setGlobalCustomMaximumRate(context, 90)
        startSamsung(AdaptiveHzMode.FORCE_MAX)
        useAppFor(APP)
        assertEquals("2", FakeSecureSettings.value(SAMSUNG_KEY))

        FakeSecureSettings.changeFromOutside(SAMSUNG_KEY, 1)
        useAppFor(APP)
        assertEquals("2", FakeSecureSettings.value(SAMSUNG_KEY))
    }

    private fun touchAndWait() {
        send(CLICKED, APP)
        advance(5_000)
    }

    private fun startHyperOs3(adaptiveTarget: Int) {
        useDevice("Xiaomi")
        ShadowSystemProperties.override("ro.mi.os.version.name", "OS3.0")
        showRate(60)
        AdaptiveHzPrefs.setGlobalAdaptiveTargetRate(context, adaptiveTarget)
        startIn(AdaptiveHzMode.ADAPTIVE)
    }

    private fun connect(fake: FakeInputMonitorService): FakeInputMonitorService {
        service = fake
        ShizukuRefreshRateBridge.attach(fake)
        return fake
    }

    /** The first mode is the active one, so the requested rate is listed first. */
    private fun showRate(rate: Int) {
        val others = listOf(60, 90, 120).filter { it != rate }
        useDisplay(*(listOf(rate) + others).map(Int::toFloat).toFloatArray())
    }
}
