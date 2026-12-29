package com.mahmutalperenunal.adaptivehz.core.engine

import android.content.Context
import android.os.PowerManager
import com.mahmutalperenunal.adaptivehz.core.engine.model.AdaptiveHzMode
import com.mahmutalperenunal.adaptivehz.core.engine.model.AppRefreshProfileMode
import com.mahmutalperenunal.adaptivehz.core.prefs.AdaptiveHzPrefs
import com.mahmutalperenunal.adaptivehz.core.system.CustomRefreshRateController
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.robolectric.Shadows.shadowOf

/** Behavior introduced after 2.3.0, or intentionally better than it, on the vendor path. */
class EngineBehaviorTest : EngineTestHarness() {

    @Before
    fun forgetEarlierTests() = CustomRefreshRateController.forgetRejectedRates()

    @Test
    fun `keyboard does not raise an app that is pinned to minimum`() {
        profiles[APP] = AppRefreshProfileMode.FORCE_MIN
        startSamsung()
        useAppFor(APP)
        send(WINDOW_CHANGED, KEYBOARD)
        send(CLICKED, KEYBOARD)
        send(CONTENT_CHANGED, KEYBOARD)
        engine!!.onRawTouchDown()
        idle()
        assertFalse("2" in writesTo(SAMSUNG_KEY))
    }

    @Test
    fun `keyboard touches still raise the rate in an adaptive app`() {
        startSamsung()
        send(WINDOW_CHANGED, APP)
        send(CLICKED, KEYBOARD)
        assertWrites(SAMSUNG_KEY, 0, 2)
    }

    @Test
    fun `a profile assigned to the keyboard itself is honored`() {
        profiles[KEYBOARD] = AppRefreshProfileMode.FORCE_MAX
        startSamsung()
        send(WINDOW_CHANGED, APP)
        send(WINDOW_CHANGED, KEYBOARD)
        assertEquals("2", FakeSecureSettings.value(SAMSUNG_KEY))
    }

    @Test
    fun `the profile of a notifying app does not affect the foreground app`() {
        profiles[APP] = AppRefreshProfileMode.FORCE_MAX
        profiles["com.example.chat"] = AppRefreshProfileMode.FORCE_MIN
        startSamsung()
        useAppFor(APP)
        send(NOTIFICATION, "com.example.chat")
        assertEquals("2", FakeSecureSettings.value(SAMSUNG_KEY))
    }

    @Test
    fun `touching another app during a boost extends it without a new write`() {
        startSamsung()
        send(CLICKED, APP)
        advance(1_500)
        useAppFor("com.example.other")
        advance(1_500)
        assertWrites(SAMSUNG_KEY, 0, 2)
        advance(1_000)
        assertWrites(SAMSUNG_KEY, 0, 2, 0)
    }

    @Test
    fun `leaving an app pinned to a custom rate releases it at once`() {
        profiles[APP] = AppRefreshProfileMode.FORCE_MAX
        useDisplay(60f, 90f, 120f)
        AdaptiveHzPrefs.setAppCustomMaximumRate(context, APP, 90)
        startSamsung()
        useAppFor(APP)
        assertTrue("2" in writesTo(SAMSUNG_KEY))
        send(WINDOW_CHANGED, "com.example.other")
        assertEquals("0", FakeSecureSettings.value(SAMSUNG_KEY))
    }

    @Test
    fun `the closing window of a maximum app does not keep the next app at the high rate`() {
        profiles[APP] = AppRefreshProfileMode.FORCE_MAX
        startSamsung()
        useAppFor(APP)
        send(WINDOW_CHANGED, "com.example.other")
        closeWindowOf(APP)
        advance(3_000)
        assertWrites(SAMSUNG_KEY, 0, 2, 0)
    }

    @Test
    fun `the closing window of a minimum app does not end a boost in the next app`() {
        profiles[APP] = AppRefreshProfileMode.FORCE_MIN
        startSamsung()
        useAppFor(APP)
        useAppFor("com.example.other")
        closeWindowOf(APP)
        assertEquals("2", FakeSecureSettings.value(SAMSUNG_KEY))
        advance(3_000)
        assertEquals("0", FakeSecureSettings.value(SAMSUNG_KEY))
    }

    @Test
    fun `closing a pane inside a pinned app keeps its profile`() {
        profiles[APP] = AppRefreshProfileMode.FORCE_MAX
        startSamsung()
        useAppFor(APP)
        closeWindowOf(APP)
        advance(5_000)
        assertWrites(SAMSUNG_KEY, 0, 2)
    }

    @Test
    fun `using the phone does not save anything to preferences`() {
        val preferences = context.getSharedPreferences("adaptive_hz_prefs", Context.MODE_PRIVATE)
        startSamsung()
        val before = preferences.all.toMap()
        useAppFor(APP)
        repeat(5) { send(SCROLLED, APP) }
        advance(3_000)
        assertEquals("2", writesTo(SAMSUNG_KEY)[1])
        assertEquals(before, preferences.all)
    }

    @Test
    fun `persistent modes do not repeat a value that is still in effect`() {
        startSamsung(AdaptiveHzMode.FORCE_MAX)
        useAppFor(APP)
        FakeSecureSettings.clearWrites()
        repeat(10) { send(SCROLLED, APP) }
        assertWrites(SAMSUNG_KEY)
    }

    @Test
    fun `persistent modes keep writing when the setting cannot be read`() {
        startSamsung(AdaptiveHzMode.FORCE_MAX)
        useAppFor(APP)
        FakeSecureSettings.clearWrites()
        FakeSecureSettings.makeUnreadable(SAMSUNG_KEY)
        repeat(3) { send(SCROLLED, APP) }
        assertWrites(SAMSUNG_KEY, 2, 2, 2)
    }

    @Test
    fun `a custom rate that cannot be released does not block vendor writes`() {
        leaveUnreleasableCustomRate()
        startSamsung()
        assertWrites(SAMSUNG_KEY, 0)
        send(CLICKED, APP)
        advance(5_000)
        assertWrites(SAMSUNG_KEY, 0, 2, 0)

        restartIn(AdaptiveHzMode.FORCE_MAX)
        useAppFor(APP)
        assertEquals("2", FakeSecureSettings.value(SAMSUNG_KEY))

        restartIn(AdaptiveHzMode.OFF)
        assertEquals("1", FakeSecureSettings.value(SAMSUNG_KEY))
    }

    @Test
    fun `off mode leaves a value chosen by the user alone`() {
        startSamsung(AdaptiveHzMode.OFF)
        FakeSecureSettings.changeFromOutside(SAMSUNG_KEY, 2)
        FakeSecureSettings.clearWrites()

        useAppFor(APP)
        engine!!.onRawTouchDown()
        engine!!.onRawTouchMove()
        engine!!.onRawTouchUp()
        engine!!.reapplyCurrentMode("Shizuku ready")
        idle()

        assertWrites(SAMSUNG_KEY)
        assertEquals("2", FakeSecureSettings.value(SAMSUNG_KEY))
    }

    @Test
    fun `switching off while running hands control back once`() {
        startSamsung()
        send(CLICKED, APP)
        mode = AdaptiveHzMode.OFF
        repeat(3) { send(CLICKED, APP) }
        assertWrites(SAMSUNG_KEY, 0, 2, 1)
    }

    @Test
    fun `battery saver holds low without repeated writes and recovers from changes`() {
        shadowOf(context.getSystemService(PowerManager::class.java)).setIsPowerSaveMode(true)
        for (current in listOf(AdaptiveHzMode.ADAPTIVE, AdaptiveHzMode.FORCE_MAX)) {
            startSamsung(current)
            useAppFor(APP)
            FakeSecureSettings.clearWrites()

            repeat(10) { send(SCROLLED, APP) }
            assertWrites(SAMSUNG_KEY)

            FakeSecureSettings.changeFromOutside(SAMSUNG_KEY, 2)
            repeat(3) { send(SCROLLED, APP) }
            assertWrites(SAMSUNG_KEY, 0)
            engine!!.stop()
        }
    }

    @Test
    fun `staying active in battery saver writes only the vendor setting`() {
        shadowOf(context.getSystemService(PowerManager::class.java)).setIsPowerSaveMode(true)
        AdaptiveHzPrefs.setKeepActiveDuringBatterySaver(context, true)
        for ((maker, key, low, high) in listOf(
            listOf("samsung", SAMSUNG_KEY, "0", "2"),
            listOf("Xiaomi", MIUI_KEY, "60", "120")
        )) {
            FakeSecureSettings.clearWrites()
            useDevice(maker)
            startIn(AdaptiveHzMode.ADAPTIVE)
            send(CLICKED, APP)
            advance(5_000)
            assertEquals(listOf(key to low, key to high, key to low), FakeSecureSettings.writes)
            engine!!.stop()
        }
    }

    @Test
    fun `limits left by older versions are removed and other values stay`() {
        fun startWith(minimum: String, peak: String): List<String?> {
            FakeSecureSettings.changeFromOutside("min_refresh_rate", minimum)
            FakeSecureSettings.changeFromOutside("peak_refresh_rate", peak)
            startSamsung()
            engine!!.stop()
            return listOf("min_refresh_rate", "peak_refresh_rate").map(FakeSecureSettings::value)
        }

        listOf("0.0", "60.0", "120.0").forEach { assertEquals(listOf(null, null), startWith(it, it)) }
        assertEquals(listOf("60.0", "120.0"), startWith("60.0", "120.0"))
        assertEquals(listOf("90.0", "90.0"), startWith("90.0", "90.0"))
    }

    /** Persists a snapshot whose keys the custom layer refuses to restore. */
    private fun leaveUnreleasableCustomRate() {
        assertTrue(
            AdaptiveHzPrefs.saveHyperOsCustomSettingSnapshot(
                context, "unknown_key", "60", "other_unknown_key", "60"
            )
        )
        assertFalse(CustomRefreshRateController.restoreOriginal(context))
    }
}
