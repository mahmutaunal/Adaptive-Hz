package com.mahmutalperenunal.adaptivehz.core.engine

import android.app.Application
import android.app.KeyguardManager
import android.content.Context
import android.os.Handler
import android.os.PowerManager
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import com.mahmutalperenunal.adaptivehz.core.engine.model.AdaptiveHzMode
import com.mahmutalperenunal.adaptivehz.core.engine.model.AppRefreshProfileMode
import com.mahmutalperenunal.adaptivehz.core.engine.strategy.VendorStrategyProvider
import com.mahmutalperenunal.adaptivehz.core.prefs.AdaptiveHzPrefs
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Ignore
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowBuild
import org.robolectric.shadows.ShadowDisplayManager
import org.robolectric.shadows.ShadowSystemProperties

/**
 * Pins the vendor-strategy ("legacy") path to the behavior shipped in 2.3.0.
 *
 * No custom refresh rate is selected and Shizuku is absent in every test. This file uses only API
 * that also exists in 2.3.0, so it can be copied unchanged into that version to prove that an
 * expectation describes the released behavior instead of the current implementation.
 */
@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [34],
    manifest = Config.NONE,
    application = Application::class,
    shadows = [FakeSecureSettings::class, RejectingSystemSettings::class]
)
class LegacyEngineContractTest {

    private val context: Context get() = RuntimeEnvironment.getApplication()
    private val profiles = mutableMapOf<String, AppRefreshProfileMode>()
    private var mode = AdaptiveHzMode.ADAPTIVE
    private var engine: AdaptiveHzEngine? = null

    @Before
    fun setUp() {
        FakeSecureSettings.reset()
        useDisplay(60f, 120f)
    }

    @After
    fun tearDown() {
        engine?.stop()
    }

    // region Samsung

    @Ignore(FOREGROUND)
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

    @Ignore(FOREGROUND)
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

    @Ignore(FOREGROUND)
    @Test
    fun `samsung content changes raise the rate`() {
        startSamsung()
        send(CONTENT_CHANGED, APP)
        assertWrites(SAMSUNG_KEY, 0, 2)
    }

    @Ignore(FOREGROUND)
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

    @Ignore(FOREGROUND)
    @Test
    fun `keyboard windows do not write while the rate is idle`() {
        startSamsung()
        FakeSecureSettings.clearWrites()
        typeOnKeyboard()
        assertWrites(SAMSUNG_KEY)
    }

    @Ignore(FOREGROUND)
    @Test
    fun `keyboard windows do not interrupt an active boost`() {
        startSamsung()
        send(CLICKED, APP)
        FakeSecureSettings.clearWrites()
        typeOnKeyboard()
        assertWrites(SAMSUNG_KEY)
    }

    @Ignore(FOREGROUND)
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

    @Ignore(FOREGROUND)
    @Test
    fun `notification from another app does not drop an app that is pinned to maximum`() {
        profiles[APP] = AppRefreshProfileMode.FORCE_MAX
        startSamsung()
        useAppFor(APP)
        send(NOTIFICATION, "com.example.chat")
        advance(500)
        assertEquals("2", FakeSecureSettings.value(SAMSUNG_KEY))
    }

    @Ignore(FOREGROUND)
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

    @Ignore(FOREGROUND)
    @Test
    fun `hyperos 1 uses physical values for adaptive and special values for fixed modes`() =
        assertXiaomi(version = "OS1.0", key = USER_KEY, minimum = "0", maximum = "1")

    @Ignore(FOREGROUND)
    @Test
    fun `hyperos 2 uses physical values`() =
        assertXiaomi(version = "OS2.0", key = MIUI_KEY, minimum = "60", maximum = "120")

    @Ignore(FOREGROUND)
    @Test
    fun `hyperos 3 uses physical values`() =
        assertXiaomi(version = "OS3.0", key = MIUI_KEY, minimum = "60", maximum = "120")

    @Ignore(FOREGROUND)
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

    // region Harness

    private fun startSamsung(initialMode: AdaptiveHzMode = AdaptiveHzMode.ADAPTIVE) {
        useDevice("samsung")
        startIn(initialMode)
    }

    private fun useDevice(name: String) {
        ShadowBuild.setManufacturer(name)
        ShadowBuild.setBrand(name)
    }

    private fun startIn(newMode: AdaptiveHzMode) {
        mode = newMode
        engine = AdaptiveHzEngine(
            context = context,
            strategy = VendorStrategyProvider.provide(),
            getGlobalMode = { mode },
            shouldIgnorePackage = { it == null || it == SYSTEM_UI },
            getAppProfileMode = { profiles[it] ?: AppRefreshProfileMode.DEFAULT },
            getInteractionDropDelayMs = { DROP_DELAY_MS }
        ).also { it.start() }
        idle()
    }

    private fun restartIn(newMode: AdaptiveHzMode) {
        engine?.stop()
        startIn(newMode)
    }

    private fun send(type: Int, packageName: String) {
        engine!!.onEvent(AccessibilityEvent(type).apply { this.packageName = packageName })
        idle()
    }

    private fun useAppFor(packageName: String) {
        send(WINDOW_CHANGED, packageName)
        send(CLICKED, packageName)
    }

    private fun typeOnKeyboard() = repeat(5) {
        send(WINDOW_CHANGED, KEYBOARD)
        send(TEXT_CHANGED, APP)
        advance(200)
    }

    private fun idle() = shadowOf(engine!!.handler().looper).idle()

    private fun advance(millis: Long) =
        shadowOf(engine!!.handler().looper).idleFor(Duration.ofMillis(millis))

    /** 2.3.0 runs on the main looper and later versions on their own thread; support both. */
    private fun AdaptiveHzEngine.handler(): Handler =
        AdaptiveHzEngine::class.java.getDeclaredField("handler")
            .apply { isAccessible = true }
            .get(this) as Handler

    private fun useDisplay(vararg rates: Float) {
        // The mode constructor is hidden API; Robolectric runs against the full framework.
        val constructor = Display.Mode::class.java.getDeclaredConstructor(
            Int::class.java, Int::class.java, Int::class.java, Float::class.java
        ).apply { isAccessible = true }
        val modes = rates.mapIndexed { index, rate ->
            constructor.newInstance(index + 1, 1080, 2400, rate)
        }
        ShadowDisplayManager.setSupportedModes(Display.DEFAULT_DISPLAY, *modes.toTypedArray())
    }

    private fun writesTo(key: String): List<String?> =
        FakeSecureSettings.writes.filter { it.first == key }.map { it.second }

    private fun assertWrites(key: String, vararg expected: Int) =
        assertEquals(expected.map(Int::toString), writesTo(key))

    // endregion

    private companion object {
        // Known 2.4.0 differences from 2.3.0. Remove each marker together with its fix.
        const val FOREGROUND = "2.4.0: any event from another package forces LOW"
        const val XIAOMI_VALUES = "2.4.0: writes panel rates instead of 60/120 (also needs FOREGROUND)"
        const val SELF_RECOVERY = "2.4.0: does not notice values changed by the system"

        const val DROP_DELAY_MS = 2_000L
        const val SAMSUNG_KEY = "refresh_rate_mode"
        const val MIUI_KEY = "miui_refresh_rate"
        const val USER_KEY = "user_refresh_rate"
        const val APP = "com.example.reader"
        const val KEYBOARD = "com.samsung.android.honeyboard"
        const val SYSTEM_UI = "com.android.systemui"

        const val CLICKED = AccessibilityEvent.TYPE_VIEW_CLICKED
        const val SCROLLED = AccessibilityEvent.TYPE_VIEW_SCROLLED
        const val CONTENT_CHANGED = AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        const val WINDOW_CHANGED = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
        const val NOTIFICATION = AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED
        const val TEXT_CHANGED = AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED
    }
}
