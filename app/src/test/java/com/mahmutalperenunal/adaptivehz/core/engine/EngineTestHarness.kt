package com.mahmutalperenunal.adaptivehz.core.engine

import android.app.Application
import android.content.Context
import android.os.Handler
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import com.mahmutalperenunal.adaptivehz.core.engine.model.AdaptiveHzMode
import com.mahmutalperenunal.adaptivehz.core.engine.model.AppRefreshProfileMode
import com.mahmutalperenunal.adaptivehz.core.engine.strategy.VendorStrategyProvider
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowBuild
import org.robolectric.shadows.ShadowDisplayManager

/** Runs the engine with in-memory settings on a simulated device; uses only API from 2.3.0. */
@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [34],
    manifest = Config.NONE,
    application = Application::class,
    shadows = [FakeSecureSettings::class, RejectingSystemSettings::class]
)
abstract class EngineTestHarness {

    protected val context: Context get() = RuntimeEnvironment.getApplication()
    protected val profiles = mutableMapOf<String, AppRefreshProfileMode>()
    protected var mode = AdaptiveHzMode.ADAPTIVE
    protected var engine: AdaptiveHzEngine? = null

    @Before
    fun setUp() {
        FakeSecureSettings.reset()
        useDisplay(60f, 120f)
        FakeSecureSettings.changeFromOutside("default_input_method", "$KEYBOARD/.HoneyBoardService")
    }

    @After
    fun tearDown() {
        engine?.stop()
    }

    protected fun startSamsung(initialMode: AdaptiveHzMode = AdaptiveHzMode.ADAPTIVE) {
        useDevice("samsung")
        startIn(initialMode)
    }

    protected fun useDevice(name: String) {
        ShadowBuild.setManufacturer(name)
        ShadowBuild.setBrand(name)
    }

    protected fun startIn(newMode: AdaptiveHzMode) {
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

    protected fun restartIn(newMode: AdaptiveHzMode) {
        engine?.stop()
        startIn(newMode)
    }

    protected fun send(type: Int, packageName: String) {
        engine!!.onEvent(AccessibilityEvent(type).apply { this.packageName = packageName })
        idle()
    }

    /** Sent when a window or pane goes away, often after the next app is already in front. */
    protected fun closeWindowOf(packageName: String) {
        engine!!.onEvent(AccessibilityEvent(WINDOW_CHANGED).apply {
            this.packageName = packageName
            contentChangeTypes = AccessibilityEvent.CONTENT_CHANGE_TYPE_PANE_DISAPPEARED
        })
        idle()
    }

    protected fun useAppFor(packageName: String) {
        send(WINDOW_CHANGED, packageName)
        send(CLICKED, packageName)
    }

    protected fun typeOnKeyboard() = repeat(5) {
        send(WINDOW_CHANGED, KEYBOARD)
        send(TEXT_CHANGED, APP)
        advance(200)
    }

    protected fun idle() = shadowOf(engine!!.handler().looper).idle()

    protected fun advance(millis: Long) =
        shadowOf(engine!!.handler().looper).idleFor(Duration.ofMillis(millis))

    /** 2.3.0 runs on the main looper and later versions on their own thread; support both. */
    protected fun AdaptiveHzEngine.handler(): Handler =
        AdaptiveHzEngine::class.java.getDeclaredField("handler")
            .apply { isAccessible = true }
            .get(this) as Handler

    /** The first rate becomes the active mode; Robolectric's display uses mode id 0. */
    protected fun useDisplay(vararg rates: Float) {
        // The mode constructor is hidden API; Robolectric runs against the full framework.
        val constructor = Display.Mode::class.java.getDeclaredConstructor(
            Int::class.java, Int::class.java, Int::class.java, Float::class.java
        ).apply { isAccessible = true }
        val modes = rates.mapIndexed { index, rate ->
            constructor.newInstance(index, 1080, 2400, rate)
        }
        ShadowDisplayManager.setSupportedModes(Display.DEFAULT_DISPLAY, *modes.toTypedArray())
    }

    protected fun writesTo(key: String): List<String?> =
        FakeSecureSettings.writes.filter { it.first == key }.map { it.second }

    protected fun assertWrites(key: String, vararg expected: Int) =
        assertEquals(expected.map(Int::toString), writesTo(key))

    protected companion object {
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
