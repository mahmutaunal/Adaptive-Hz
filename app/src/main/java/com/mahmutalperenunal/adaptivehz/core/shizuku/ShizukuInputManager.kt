package com.mahmutalperenunal.adaptivehz.core.shizuku

import android.content.ComponentName
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import android.os.SystemClock
import android.util.Log
import com.mahmutalperenunal.adaptivehz.BuildConfig
import com.mahmutalperenunal.adaptivehz.core.input.InteractionSignalProvider
import rikka.shizuku.Shizuku
import rikka.shizuku.Shizuku.UserServiceArgs
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicReference

class ShizukuInputManager(
    private val monitorAllTouchscreens: Boolean = false,
    private val onPrivilegedServiceReady: (() -> Unit)? = null,
    private val onPrivilegedServiceUnavailable: (() -> Unit)? = null,
    private val onTouchDownSignal: (() -> Unit)? = null,
    private val onTouchMoveSignal: (() -> Unit)? = null,
    private val onTouchUpSignal: (() -> Unit)? = null
) : InteractionSignalProvider {

    @Volatile
    private var touchActive = false

    @Volatile
    private var lastTouchDownAt = 0L

    @Volatile
    private var lastTouchMoveAt = 0L

    @Volatile
    private var lastTouchUpAt = 0L

    @Volatile
    private var inputMonitoringActive = false

    @Volatile
    private var bindingInProgress = false

    @Volatile
    private var bound = false

    @Volatile
    private var destroyed = false

    @Volatile
    private var permissionListenerRegistered = false

    @Volatile
    private var lastBindAttemptAt = 0L

    @Volatile
    private var lastStatusCheckAt = 0L

    @Volatile
    private var statusCheckScheduled = false

    private val restartPolicy = MonitorRestartPolicy()
    private val lock = Any()
    private val controlExecutor: ExecutorService = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "AdaptiveHzShizukuControl").apply { isDaemon = true }
    }

    private val userServiceArgs: UserServiceArgs by lazy {
        UserServiceArgs(
            ComponentName(
                BuildConfig.APPLICATION_ID,
                InputMonitorUserService::class.java.name
            )
        )
            .tag(USER_SERVICE_TAG)
            .daemon(false)
            .processNameSuffix(PROCESS_NAME_SUFFIX)
            .debuggable(BuildConfig.DEBUG)
            // UserService versioning is a protocol boundary, not an APK release counter.
            // Changing it for every app update needlessly recreates the privileged process.
            .version(USER_SERVICE_PROTOCOL_VERSION)
    }

    private val inputEventCallback =
        object : IInputEventCallback.Stub() {

            override fun onTouchDown() {
                touchActive = true
                lastTouchDownAt = System.currentTimeMillis()
                Log.d(TAG, "Raw touch DOWN")
                onTouchDownSignal?.invoke()
            }

            override fun onTouchMove() {
                lastTouchMoveAt = System.currentTimeMillis()
                onTouchMoveSignal?.invoke()
            }

            override fun onTouchUp() {
                touchActive = false
                lastTouchUpAt = System.currentTimeMillis()
                Log.d(TAG, "Raw touch UP")
                onTouchUpSignal?.invoke()
            }

            override fun onMonitoringStopped() {
                Log.w(TAG, "Input monitor stopped unexpectedly")
                markMonitoringStopped()
                // A touch in progress will never report its end; let the normal drop timer run.
                onTouchUpSignal?.invoke()
            }
        }

    private var service: IInputMonitorService? = null

    private val permissionResultListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode != ShizukuAccess.UI_PERMISSION_REQUEST_CODE) {
                return@OnRequestPermissionResultListener
            }
            if (destroyed) return@OnRequestPermissionResultListener

            val granted = grantResult == PackageManager.PERMISSION_GRANTED
            Log.d(TAG, "permissionResult granted=$granted")

            if (granted) {
                executeControl(::bindUserService)
            }
        }

    private val connection = object : ServiceConnection {

        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            Log.d(TAG, "UserService connected name=$name")

            val connectedAfterDestroy = synchronized(lock) {
                if (destroyed) return@synchronized true

                service = IInputMonitorService.Stub.asInterface(binder)
                service?.let(ShizukuRefreshRateBridge::attach)
                bound = true
                bindingInProgress = false
                false
            }

            if (connectedAfterDestroy) {
                // The normal cleanup executor may already be shut down. A direct removal here is
                // the last-resort path for a connection callback that raced with destruction.
                Log.w(TAG, "Service connected after destroy")
                removeUserServiceUnlessReplaced(IInputMonitorService.Stub.asInterface(binder))
                return
            }

            executeControl {
                if (destroyed) return@executeControl
                ShizukuRefreshRateBridge.inspectSamsungRefreshRateTokenApi()?.let { report ->
                    Log.i(TAG, "Samsung refresh-rate token probe:\n$report")
                }

                detectTouchscreenDeviceAndStartMonitoring()
                onPrivilegedServiceReady?.invoke()
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            Log.d(TAG, "UserService disconnected name=$name")
            handleServiceUnavailable()
        }

        override fun onBindingDied(name: ComponentName?) {
            Log.w(TAG, "UserService binding died name=$name")
            handleServiceUnavailable()
        }

        override fun onNullBinding(name: ComponentName?) {
            Log.w(TAG, "UserService null binding name=$name")
            handleServiceUnavailable()
        }
    }

    /** Invalidates cached token state and lets the engine apply its normal vendor fallback. */
    private fun handleServiceUnavailable() {
        synchronized(lock) {
            bindingInProgress = false
            bound = false
            ShizukuRefreshRateBridge.detach(service)
            service = null
            touchActive = false
            inputMonitoringActive = false
        }
        // A touch in progress will never report its end once the service is gone.
        onTouchUpSignal?.invoke()
        onPrivilegedServiceUnavailable?.invoke()
    }

    /**
     * Validates Shizuku availability and permission state before binding the input monitor service.
     *
     * This method may be called frequently from Accessibility events, so it must be cheap and
     * must never start duplicate UserService processes.
     */
    fun checkStatus() {
        if (destroyed) return

        val now = SystemClock.elapsedRealtime()

        synchronized(lock) {
            if (service != null && inputMonitoringActive) return
            if (bindingInProgress || statusCheckScheduled) return

            if (now - lastStatusCheckAt < STATUS_CHECK_THROTTLE_MS) {
                return
            }

            lastStatusCheckAt = now
            statusCheckScheduled = true
        }

        executeControl {
            try {
                checkStatusOffMainThread()
            } finally {
                synchronized(lock) { statusCheckScheduled = false }
            }
        }
    }

    private fun checkStatusOffMainThread() {
        if (destroyed) return

        registerPermissionListenerIfNeeded()

        val binderAlive = runCatching { Shizuku.pingBinder() }
            .getOrDefault(false)

        Log.d(TAG, "binderAlive=$binderAlive")

        if (!binderAlive) {
            Log.w(TAG, "Shizuku is not running")
            return
        }

        val permissionGranted = runCatching {
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        }.getOrDefault(false)

        Log.d(TAG, "permissionGranted=$permissionGranted")

        if (!permissionGranted) {
            Log.d(TAG, "Shizuku permission is optional; waiting for an explicit UI request")
            return
        }

        if (!restartStoppedMonitoring()) bindUserService()
    }

    private fun executeControl(block: () -> Unit) {
        runCatching { controlExecutor.execute(block) }
            .onFailure { Log.w(TAG, "Shizuku control task was rejected", it) }
    }

    private fun registerPermissionListenerIfNeeded() {
        if (permissionListenerRegistered) return

        runCatching {
            Shizuku.addRequestPermissionResultListener(permissionResultListener)
            permissionListenerRegistered = true
        }.onFailure {
            Log.e(TAG, "Failed to register permission listener", it)
        }
    }

    private fun unregisterPermissionListener() {
        if (!permissionListenerRegistered) return

        runCatching {
            Shizuku.removeRequestPermissionResultListener(permissionResultListener)
        }

        permissionListenerRegistered = false
    }

    private fun bindUserService() {
        val now = SystemClock.elapsedRealtime()

        synchronized(lock) {
            if (destroyed) return
            if (service != null || bound || bindingInProgress) {
                Log.d(TAG, "bind skipped: already bound/binding")
                return
            }

            if (now - lastBindAttemptAt < BIND_RETRY_COOLDOWN_MS) {
                Log.d(TAG, "bind skipped: cooldown")
                return
            }

            lastBindAttemptAt = now
            bindingInProgress = true
            serviceOwner.set(this)
        }

        Log.d(TAG, "Binding UserService...")

        runCatching {
            Shizuku.bindUserService(userServiceArgs, connection)
            Log.d(TAG, "bindUserService called")
        }.onFailure {
            synchronized(lock) {
                bindingInProgress = false
                bound = false
                service = null
            }

            Log.e(TAG, "bindUserService failed", it)
        }
    }

    /**
     * Restarts input monitoring when the service is still bound but its monitor has stopped.
     * Returns false when there is no bound service to restart it on.
     */
    private fun restartStoppedMonitoring(): Boolean {
        val stopped = synchronized(lock) { service != null && bound && !inputMonitoringActive }
        if (!stopped) return false

        if (restartPolicy.canStart(SystemClock.elapsedRealtime())) {
            Log.i(TAG, "Restarting stopped input monitor")
            detectTouchscreenDeviceAndStartMonitoring()
        }
        return true
    }

    private fun detectTouchscreenDeviceAndStartMonitoring() {
        val remote = service
        if (remote == null) {
            Log.w(TAG, "detect skipped: service is null")
            return
        }

        restartPolicy.onStarted(SystemClock.elapsedRealtime())
        runCatching {
            val devicePaths = TouchscreenDeviceParser.parse(
                geteventOutput = remote.listInputDevices(),
                includeAll = monitorAllTouchscreens
            )
            Log.d(TAG, "detectedTouchscreenDevices=$devicePaths")
            check(devicePaths.isNotEmpty()) { "No touchscreen input device detected" }

            // Set before the call: the monitor may report that it stopped before this returns.
            inputMonitoringActive = true
            remote.startMonitoring(devicePaths.toTypedArray(), inputEventCallback)
            Log.d(TAG, "Input monitoring start requested")
        }.onFailure {
            Log.e(TAG, "Failed to start input monitoring", it)
            markMonitoringStopped()
        }
    }

    /** Without a live monitor the engine falls back to accessibility events on its own. */
    private fun markMonitoringStopped() {
        inputMonitoringActive = false
        touchActive = false
        restartPolicy.onStopped(SystemClock.elapsedRealtime())
    }

    fun destroy() {
        Log.d(TAG, "destroy")

        synchronized(lock) {
            if (destroyed) return
            destroyed = true
            serviceOwner.compareAndSet(this, null)
        }

        executeControl {
            try {
                unregisterPermissionListener()

                val remote = synchronized(lock) {
                    val current = service
                    ShizukuRefreshRateBridge.detach(current)
                    service = null
                    inputMonitoringActive = false
                    touchActive = false
                    bindingInProgress = false
                    statusCheckScheduled = false
                    bound = false
                    current
                }

                // Stop the high-volume input stream first. UserService.destroy(), invoked by
                // remove=true below, owns the authoritative display-session restoration.
                runCatching { remote?.stopMonitoring() }
                    .onFailure { Log.e(TAG, "stopMonitoring failed during destroy", it) }

                removeUserServiceUnlessReplaced(remote)
            } finally {
                // A destroyed manager must not retain an idle executor thread for the remainder
                // of the app process lifetime.
                controlExecutor.shutdown()
            }
        }
    }

    /**
     * Shizuku keeps one service per app and also reports it to connections of destroyed managers.
     * Such a manager must not end the service that a newer manager is using.
     */
    private fun removeUserServiceUnlessReplaced(remote: IInputMonitorService?) {
        if (serviceOwner.get() != null) {
            Log.d(TAG, "unbind skipped: a newer manager owns the service")
            return
        }

        runCatching {
            Shizuku.unbindUserService(userServiceArgs, connection, true)
            Log.d(TAG, "unbindUserService called")
        }.onFailure {
            Log.e(TAG, "unbindUserService failed", it)
            // The service outlives a stopped Shizuku server. The call itself never returns
            // normally, because the service process exits while handling it.
            runCatching { remote?.destroy() }
        }
    }

    override fun isTouchActive(): Boolean {
        return touchActive
    }

    override fun wasRecentlyTouched(windowMs: Long): Boolean {
        val now = System.currentTimeMillis()

        return touchActive ||
                (now - lastTouchDownAt) <= windowMs ||
                (now - lastTouchMoveAt) <= windowMs ||
                (now - lastTouchUpAt) <= windowMs
    }

    override fun isAvailable(): Boolean {
        return service != null && inputMonitoringActive && !destroyed
    }

    companion object {
        private const val TAG = "AdaptiveHzShizuku"

        /** The manager that bound the shared user service last and is still alive. */
        private val serviceOwner = AtomicReference<ShizukuInputManager?>()

        private const val USER_SERVICE_TAG = "adaptive_hz_input_monitor"
        private const val PROCESS_NAME_SUFFIX = "input_monitor"
        // Increment only when the UserService/AIDL protocol or its lifecycle contract changes.
        // Fixed versions above 4 supersede the short-lived APK-derived versions without forcing
        // another process replacement on every future app update.
        private const val USER_SERVICE_PROTOCOL_VERSION = 7

        private const val STATUS_CHECK_THROTTLE_MS = 2_000L
        private const val BIND_RETRY_COOLDOWN_MS = 10_000L
    }
}
