package com.mahmutalperenunal.adaptivehz.core.service

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.mahmutalperenunal.adaptivehz.core.engine.AdaptiveHzEngine
import com.mahmutalperenunal.adaptivehz.core.engine.strategy.VendorStrategyProvider
import com.mahmutalperenunal.adaptivehz.core.health.AccessibilityHealthMonitor
import com.mahmutalperenunal.adaptivehz.core.health.AccessibilityHeartbeat
import com.mahmutalperenunal.adaptivehz.core.prefs.AdaptiveHzPrefs
import com.mahmutalperenunal.adaptivehz.core.shizuku.ShizukuInputManager
import com.mahmutalperenunal.adaptivehz.core.telemetry.UsageReporter

/**
 * Accessibility bridge between the Android system and AdaptiveHzEngine.
 *
 * Responsibilities:
 * - Select the correct VendorStrategy at runtime.
 * - Forward only relevant interaction events to the engine.
 * - Forward events only while the app is in ADAPTIVE mode.
 * - Re-apply the selected Adaptive Hz mode when Battery Saver state changes.
 */
@SuppressLint("AccessibilityPolicy")
class AdaptiveHzService : AccessibilityService() {

    private lateinit var engine: AdaptiveHzEngine
    private var started = false

    private val heartbeatHandler by lazy { Handler(Looper.getMainLooper()) }

    private val shizukuInputManager by lazy {
        ShizukuInputManager(
            monitorAllTouchscreens = packageManager.hasSystemFeature(
                PackageManager.FEATURE_SENSOR_HINGE_ANGLE
            ),
            onPrivilegedServiceReady = {
                if (::engine.isInitialized) {
                    engine.reapplyCurrentMode("Shizuku privileged settings service ready")
                }
            },
            onPrivilegedServiceUnavailable = {
                if (::engine.isInitialized) {
                    engine.reapplyCurrentMode("Shizuku privileged settings service unavailable")
                }
            },
            onTouchDownSignal = {
                if (::engine.isInitialized) engine.onRawTouchDown()
            },
            onTouchMoveSignal = {
                if (::engine.isInitialized) engine.onRawTouchMove()
            },
            onTouchUpSignal = {
                if (::engine.isInitialized) engine.onRawTouchUp()
            }
        )
    }

    private var lastShizukuRetryAt = 0L
    private var batterySaverReceiverRegistered = false

    /**
     * Listens for Battery Saver state changes and device shutdown while the accessibility service is active.
     *
     * This is intentionally registered dynamically instead of via manifest because
     * it only matters while AdaptiveHzService and the engine are running.
     */
    private val batterySaverReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (!::engine.isInitialized) return
            if (intent?.action == Intent.ACTION_SHUTDOWN) {
                // Limits written through Shizuku would survive the restart, and nothing could
                // remove them until the user starts Shizuku again.
                if (AdaptiveHzPrefs.getDisplayLimitOriginals(applicationContext) != null) {
                    engine.stop(restoreSystemControlled = true)
                }
                return
            }
            if (intent?.action != PowerManager.ACTION_POWER_SAVE_MODE_CHANGED) return

            engine.reapplyCurrentMode(
                reason = "Battery Saver changed"
            )
        }
    }

    /**
     * Periodically updates the runtime heartbeat state.
     */
    private val heartbeatRunnable = object : Runnable {
        override fun run() {
            AccessibilityHeartbeat.mark()
            UsageReporter.reportActiveDay(applicationContext)
            heartbeatHandler.postDelayed(this, HEARTBEAT_INTERVAL_MS)
        }
    }

    /**
     * Called when the accessibility service is fully connected.
     * Initializes the engine with the proper vendor strategy.
     */
    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d(TAG, "Service connected")

        val appContext = applicationContext

        AccessibilityHeartbeat.mark()
        startHeartbeat()
        registerBatterySaverReceiver()

        // Some OEM builds can deliver onServiceConnected more than once for the same
        // AccessibilityService instance. The engine owns a HandlerThread, so replacing an
        // already-running instance would orphan that thread and its scheduled callbacks.
        // Keep the existing engine and only refresh the optional privileged connection.
        if (started && ::engine.isInitialized) {
            Log.d(TAG, "Service already initialized; reusing the active engine")
            shizukuInputManager.checkStatus()
            return
        }

        // Selects vendor-specific refresh rate behavior.
        val strategy = VendorStrategyProvider.provide()

        engine = AdaptiveHzEngine(
            context = appContext,
            strategy = strategy,
            getGlobalMode = { AdaptiveHzPrefs.getCurrentMode(appContext) },
            shouldIgnorePackage = { pkg ->
                pkg == null || pkg == "com.android.systemui"
            },
            getAppProfileMode = { pkg ->
                AdaptiveHzPrefs.getAppRefreshProfileMode(appContext, pkg)
            },
            interactionSignalProvider = shizukuInputManager,
            tag = "AdaptiveHzEngine"
        )

        engine.start()
        shizukuInputManager.checkStatus()
        started = true
    }

    /**
     * Entry point for Accessibility events.
     * Performs lightweight filtering before delegating to the engine.
     */
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        AccessibilityHeartbeat.mark()
        ensureShizukuReady()

        Log.d("AdaptiveHzRaw", "rawEvent=${event.eventType}")
        engine.onEvent(event)
    }

    /**
     * Triggered when the system temporarily interrupts accessibility feedback.
     */
    override fun onInterrupt() = Unit

    override fun onDestroy() {
        val appContext = applicationContext

        stopHeartbeat()
        heartbeatHandler.removeCallbacksAndMessages(null)
        unregisterBatterySaverReceiver()

        try {
            // Accessibility can be disabled independently of the in-app toggle. Never leave the
            // last adaptive/fixed target active after the component that owns it has stopped.
            if (::engine.isInitialized) engine.stop(restoreSystemControlled = true)
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to stop engine", t)
        }

        try {
            shizukuInputManager.destroy()
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to destroy Shizuku input manager", t)
        }

        try {
            AccessibilityHealthMonitor.cancelRecoveryNotification(appContext)
        } catch (_: Throwable) { }

        started = false
        super.onDestroy()
    }

    /**
     * Starts periodic accessibility health updates.
     */
    private fun startHeartbeat() {
        heartbeatHandler.removeCallbacks(heartbeatRunnable)
        heartbeatHandler.post(heartbeatRunnable)
    }

    /**
     * Stops periodic accessibility health updates.
     */
    private fun stopHeartbeat() {
        heartbeatHandler.removeCallbacks(heartbeatRunnable)
    }

    private fun registerBatterySaverReceiver() {
        if (batterySaverReceiverRegistered) return

        try {
            val filter = IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
            filter.addAction(Intent.ACTION_SHUTDOWN)
            registerReceiver(batterySaverReceiver, filter)
            batterySaverReceiverRegistered = true

            Log.d(TAG, "Battery Saver receiver registered")
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to register Battery Saver receiver", t)
        }
    }

    private fun unregisterBatterySaverReceiver() {
        if (!batterySaverReceiverRegistered) return

        try {
            unregisterReceiver(batterySaverReceiver)
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to unregister Battery Saver receiver", t)
        } finally {
            batterySaverReceiverRegistered = false
        }
    }

    private fun ensureShizukuReady() {
        val now = System.currentTimeMillis()

        if (shizukuInputManager.isAvailable()) return
        if (now - lastShizukuRetryAt < 5_000L) return

        lastShizukuRetryAt = now
        shizukuInputManager.checkStatus()
    }

    companion object {
        private const val TAG = "AdaptiveHzService"
        private const val HEARTBEAT_INTERVAL_MS = 2_500L
    }
}
