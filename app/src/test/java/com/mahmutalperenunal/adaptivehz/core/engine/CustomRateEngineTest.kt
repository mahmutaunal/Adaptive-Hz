package com.mahmutalperenunal.adaptivehz.core.engine

import com.mahmutalperenunal.adaptivehz.core.debug.CustomRateDebugState
import com.mahmutalperenunal.adaptivehz.core.debug.EngineDebugState
import com.mahmutalperenunal.adaptivehz.core.engine.model.AdaptiveHzMode
import com.mahmutalperenunal.adaptivehz.core.engine.model.AppRefreshProfileMode
import com.mahmutalperenunal.adaptivehz.core.prefs.AdaptiveHzPrefs
import com.mahmutalperenunal.adaptivehz.core.shizuku.ShizukuRefreshRateBridge
import com.mahmutalperenunal.adaptivehz.core.system.CustomRefreshRateController
import com.mahmutalperenunal.adaptivehz.core.system.isSuccess
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        CustomRateDebugState.clear()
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
        showRate(60)
        AdaptiveHzPrefs.setGlobalCustomMaximumRate(context, 90)
        startSamsung(AdaptiveHzMode.FORCE_MAX)
        useAppFor(APP)
        assertEquals("2", FakeSecureSettings.value(SAMSUNG_KEY))

        FakeSecureSettings.changeFromOutside(SAMSUNG_KEY, 1)
        useAppFor(APP)
        assertEquals("2", FakeSecureSettings.value(SAMSUNG_KEY))
    }

    @Test
    fun `a phone with two rates ignores saved custom rates and stays on the vendor path`() {
        val shizuku = connect(FakeInputMonitorService())
        AdaptiveHzPrefs.setGlobalAdaptiveTargetRate(context, 60)
        AdaptiveHzPrefs.setGlobalAdaptiveIdleRate(context, 120)
        AdaptiveHzPrefs.setAppCustomMaximumRate(context, PINNED_APP, 60)
        profiles[PINNED_APP] = AppRefreshProfileMode.FORCE_MAX
        startSamsung()
        repeat(2) { touchAndWait() }
        assertWrites(SAMSUNG_KEY, 0, 2, 0, 2, 0)

        useAppFor(PINNED_APP)
        assertEquals("2", FakeSecureSettings.value(SAMSUNG_KEY))
        assertEquals(emptyList<Any>(), shizuku.requestedRates)
        assertEquals(emptySet<Int>(), CustomRefreshRateController.unavailableRates.value)
        assertEquals(60, AdaptiveHzPrefs.getGlobalAdaptiveTargetRate(context))
    }

    @Test
    fun `a saved rate is used once the display reports all of its rates`() {
        AdaptiveHzPrefs.setGlobalAdaptiveTargetRate(context, 90)
        startSamsung()
        assertFalse(CustomRefreshRateController.isSelectionAvailable(context))

        showRate(60)
        CustomRefreshRateController.resolveCapabilities(context)
        assertTrue(CustomRefreshRateController.isSelectionAvailable(context))

        useDisplay(80f)
        val pinned = CustomRefreshRateController.resolveCapabilities(context)
        assertEquals(listOf(60, 80, 90, 120), pinned.supportedRates)
        assertTrue(pinned.customRateSelectionSupported)
    }

    @Test
    fun `the report names the vendor write when the custom rate failed`() {
        connect(FakeInputMonitorService())
        startHyperOs3(adaptiveTarget = 90)
        repeat(4) { send(CLICKED, APP) }

        val lastWrite = EngineDebugState.snapshot.lastWrite
        assertTrue(lastWrite, lastWrite.startsWith("HIGH secure/miui_refresh_rate=120"))
        assertTrue(lastWrite, lastWrite.endsWith("instead of custom 90Hz"))

        val attempt = CustomRateDebugState.lastAttempt!!
        assertEquals(90, attempt.rateHz)
        assertEquals("not applied (Unsupported)", attempt.outcome)
        assertEquals(
            setOf(
                "secure/miui_refresh_rate=90: written, but the screen stayed at 60 Hz",
                "secure/user_refresh_rate=90: written, but the screen stayed at 60 Hz"
            ),
            attempt.steps.toSet()
        )
    }

    @Test
    fun `the report tells a missing helper from a rate the phone refuses`() {
        startHyperOs3(adaptiveTarget = 90)
        touchAndWait()
        val missing = CustomRateDebugState.lastAttempt!!
        assertEquals("not tried, the Shizuku helper is not connected", missing.outcome)
        assertEquals(emptyList<String>(), missing.steps)

        connect(FakeInputMonitorService(onRate = ::showRate))
        CustomRefreshRateController.applyFixedRate(context, 90)
        val applied = CustomRateDebugState.lastAttempt!!
        assertEquals("applied", applied.outcome)
        assertEquals("secure/miui_refresh_rate=90: screen followed", applied.steps.last())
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

    private companion object {
        const val PINNED_APP = "com.example.pinned"
    }

    /** The first mode is the active one, so the requested rate is listed first. */
    private fun showRate(rate: Int) {
        val others = listOf(60, 90, 120).filter { it != rate }
        useDisplay(*(listOf(rate) + others).map(Int::toFloat).toFloatArray())
    }
}
