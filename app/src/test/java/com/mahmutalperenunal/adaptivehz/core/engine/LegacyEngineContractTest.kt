package com.mahmutalperenunal.adaptivehz.core.engine

import android.app.KeyguardManager
import android.os.PowerManager
import com.mahmutalperenunal.adaptivehz.core.engine.model.AdaptiveHzMode
import com.mahmutalperenunal.adaptivehz.core.engine.model.AppRefreshProfileMode
import com.mahmutalperenunal.adaptivehz.core.prefs.AdaptiveHzPrefs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Ignore
import org.junit.Test
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowSystemProperties

/**
 * Pins the vendor-strategy ("legacy") path to the behavior shipped in 2.3.0.
 *
 * No custom refresh rate is selected and Shizuku is absent in every test. This file uses only API
 * that also exists in 2.3.0, so it can be copied, with its harness, unchanged into that version to prove that an
 * expectation describes the released behavior instead of the current implementation.
 */
class LegacyEngineContractTest : EngineTestHarness() {

    // region Samsung

    @Test
    fun `samsung adaptive starts low rises on touch and drops after the delay`() {
        startSamsung()
        assertWrites(SAMSUNG_KEY, 0)

        send(CLICKED, APP)
        assertWrites(SAMSUNG_KEY, 0, 2)

        advance(DROP_DELAY_MS - 100)
        assertWrites(SAMSUNG_KEY, 0, 2)
        advance(200)
        assertWrites(SAMSUNG_KEY, 0, 2, 0)
    }

    @Test
    fun `samsung continuous scrolling stays high without repeated writes`() {
        startSamsung()
        repeat(20) {
            send(SCROLLED, APP)
            advance(300)
        }
        assertWrites(SAMSUNG_KEY, 0, 2)

        advance(DROP_DELAY_MS)
        assertWrites(SAMSUNG_KEY, 0, 2, 0)
    }

    @Test
    fun `samsung content changes raise the rate`() {
        startSamsung()
        send(CONTENT_CHANGED, APP)
        assertWrites(SAMSUNG_KEY, 0, 2)
    }

    @Test
    fun `samsung opening an idle app does not raise the rate`() {
        startSamsung()
        send(WINDOW_CHANGED, APP)
        advance(5_000)
        assertWrites(SAMSUNG_KEY, 0)
    }

    @Test
    fun `samsung minimum and maximum modes settle on their values`() {
        startSamsung(AdaptiveHzMode.FORCE_MIN)
        useAppFor(APP)
        assertEquals("0", FakeSecureSettings.value(SAMSUNG_KEY))

        restartIn(AdaptiveHzMode.FORCE_MAX)
        useAppFor(APP)
        assertEquals("2", FakeSecureSettings.value(SAMSUNG_KEY))
        advance(60_000)
        assertEquals("2", FakeSecureSettings.value(SAMSUNG_KEY))
    }

    @Test
    fun `samsung off mode hands control back to the system`() {
        startSamsung(AdaptiveHzMode.OFF)
        useAppFor(APP)
        assertTrue(writesTo(SAMSUNG_KEY).all { it == "1" })
        assertEquals("1", FakeSecureSettings.value(SAMSUNG_KEY))
    }

    @Test
    fun `samsung stopping the service hands control back to the system`() {
        startSamsung()
        send(CLICKED, APP)
        val running = engine!!
        val handler = running.handler()
        running.stop(restoreSystemControlled = true)
        runCatching { shadowOf(handler.looper).idle() }
        handler.looper.thread.takeIf { it !== Thread.currentThread() }?.join(2_000)
        engine = null
        assertEquals("1", FakeSecureSettings.value(SAMSUNG_KEY))
    }

    @Test
    fun `samsung app profiles override adaptive mode`() {
        profiles["app.max"] = AppRefreshProfileMode.FORCE_MAX
        profiles["app.min"] = AppRefreshProfileMode.FORCE_MIN
        profiles["app.system"] = AppRefreshProfileMode.SYSTEM_CONTROLLED
        startSamsung()

        useAppFor("app.max")
        assertEquals("2", FakeSecureSettings.value(SAMSUNG_KEY))
        useAppFor("app.min")
        assertEquals("0", FakeSecureSettings.value(SAMSUNG_KEY))
        useAppFor("app.system")
        assertEquals("1", FakeSecureSettings.value(SAMSUNG_KEY))
        useAppFor(APP)
        assertEquals("2", FakeSecureSettings.value(SAMSUNG_KEY))
        advance(5_000)
        assertEquals("0", FakeSecureSettings.value(SAMSUNG_KEY))
    }

    @Test
    fun `samsung system ui screen off and lock screen never raise the rate`() {
        startSamsung()
        send(CLICKED, SYSTEM_UI)
        val power = shadowOf(context.getSystemService(PowerManager::class.java))
        power.turnScreenOn(false)
        send(CLICKED, APP)
        power.turnScreenOn(true)
        shadowOf(context.getSystemService(KeyguardManager::class.java)).setKeyguardLocked(true)
        send(CLICKED, APP)
        assertWrites(SAMSUNG_KEY, 0)
    }

    @Test
    fun `samsung battery saver keeps the rate low unless overridden`() {
        shadowOf(context.getSystemService(PowerManager::class.java)).setIsPowerSaveMode(true)
        startSamsung()
        useAppFor(APP)
        assertFalse("2" in writesTo(SAMSUNG_KEY))

        AdaptiveHzPrefs.setKeepActiveDuringBatterySaver(context, true)
        advance(200)
        send(CLICKED, APP)
        assertEquals("2", FakeSecureSettings.value(SAMSUNG_KEY))
    }

    @Test
    fun `keyboard windows do not write while the rate is idle`() {
        startSamsung()
        FakeSecureSettings.clearWrites()
        typeOnKeyboard()
        assertWrites(SAMSUNG_KEY)
    }

    @Test
    fun `keyboard windows do not interrupt an active boost`() {
        startSamsung()
        send(CLICKED, APP)
        FakeSecureSettings.clearWrites()
        typeOnKeyboard()
        assertWrites(SAMSUNG_KEY)
    }

    @Test
    fun `keyboard does not drop an app that is pinned to maximum`() {
        profiles[APP] = AppRefreshProfileMode.FORCE_MAX
        startSamsung()
        useAppFor(APP)
        FakeSecureSettings.clearWrites()
        typeOnKeyboard()
        assertFalse("0" in writesTo(SAMSUNG_KEY))
        assertEquals("2", FakeSecureSettings.value(SAMSUNG_KEY))
    }

    @Test
    fun `notification from another app does not drop an app that is pinned to maximum`() {
        profiles[APP] = AppRefreshProfileMode.FORCE_MAX
        startSamsung()
        useAppFor(APP)
        send(NOTIFICATION, "com.example.chat")
        advance(500)
        assertEquals("2", FakeSecureSettings.value(SAMSUNG_KEY))
    }

    @Test
    fun `switching apps keeps the boost until the drop delay`() {
        startSamsung()
        send(CLICKED, APP)
        send(WINDOW_CHANGED, "com.example.other")
        advance(DROP_DELAY_MS - 100)
        assertWrites(SAMSUNG_KEY, 0, 2)
        advance(200)
        assertWrites(SAMSUNG_KEY, 0, 2, 0)
    }

    @Ignore(SELF_RECOVERY)
    @Test
    fun `persistent modes recover when the system changes the value`() {
        startSamsung(AdaptiveHzMode.FORCE_MAX)
        useAppFor(APP)
        FakeSecureSettings.changeFromOutside(SAMSUNG_KEY, 1)
        useAppFor(APP)
        assertEquals("2", FakeSecureSettings.value(SAMSUNG_KEY))

        restartIn(AdaptiveHzMode.FORCE_MIN)
        useAppFor(APP)
        FakeSecureSettings.changeFromOutside(SAMSUNG_KEY, 1)
        useAppFor(APP)
        assertEquals("0", FakeSecureSettings.value(SAMSUNG_KEY))
    }

    // endregion

    // region Xiaomi

    @Test
    fun `hyperos 1 uses physical values for adaptive and special values for fixed modes`() =
        assertXiaomi(version = "OS1.0", key = USER_KEY, minimum = "0", maximum = "1")

    @Test
    fun `hyperos 2 uses physical values`() =
        assertXiaomi(version = "OS2.0", key = MIUI_KEY, minimum = "60", maximum = "120")

    @Test
    fun `hyperos 3 uses physical values`() =
        assertXiaomi(version = "OS3.0", key = MIUI_KEY, minimum = "60", maximum = "120")

    @Test
    fun `miui uses physical values`() =
        assertXiaomi(version = null, key = MIUI_KEY, minimum = "60", maximum = "120")

    @Ignore(XIAOMI_VALUES)
    @Test
    fun `xiaomi writes 60 and 120 on a 144 Hz panel`() {
        useDisplay(30f, 60f, 90f, 120f, 144f)
        assertXiaomi(version = "OS2.0", key = MIUI_KEY, minimum = "60", maximum = "120")
    }

    @Ignore(XIAOMI_VALUES)
    @Test
    fun `xiaomi writes 60 and 120 on a 90 Hz panel`() {
        useDisplay(60f, 90f)
        assertXiaomi(version = null, key = MIUI_KEY, minimum = "60", maximum = "120")
    }

    private fun assertXiaomi(version: String?, key: String, minimum: String, maximum: String) {
        useDevice("Xiaomi")
        version?.let { ShadowSystemProperties.override("ro.mi.os.version.name", it) }

        startIn(AdaptiveHzMode.ADAPTIVE)
        send(CLICKED, APP)
        advance(5_000)
        assertWrites(key, 60, 120, 60)

        restartIn(AdaptiveHzMode.FORCE_MIN)
        useAppFor(APP)
        assertEquals(minimum, FakeSecureSettings.value(key))

        restartIn(AdaptiveHzMode.FORCE_MAX)
        useAppFor(APP)
        assertEquals(maximum, FakeSecureSettings.value(key))

        restartIn(AdaptiveHzMode.OFF)
        useAppFor(APP)
        assertEquals("0", FakeSecureSettings.value(key))

        assertEquals(setOf(key), FakeSecureSettings.writes.map { it.first }.toSet())
    }

    // endregion

    private companion object {
        // Known 2.4.0 differences from 2.3.0. Remove each marker together with its fix.
        const val XIAOMI_VALUES = "2.4.0: writes panel rates instead of 60/120"
        const val SELF_RECOVERY = "2.4.0: does not notice values changed by the system"
    }
}
