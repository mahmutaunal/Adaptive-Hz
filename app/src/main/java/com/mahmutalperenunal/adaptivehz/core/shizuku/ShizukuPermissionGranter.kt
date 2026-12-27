package com.mahmutalperenunal.adaptivehz.core.shizuku

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.os.IBinder
import android.util.Log
import com.mahmutalperenunal.adaptivehz.BuildConfig
import com.mahmutalperenunal.adaptivehz.core.prefs.AdaptiveHzPrefs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import rikka.shizuku.Shizuku

enum class ShizukuGrantResult {
    GRANTED,

    /** The phone does not let the shell grant permissions, as Xiaomi does by default. */
    BLOCKED,

    /** Shizuku did not start the helper, for example because it has just stopped. */
    NOT_CONNECTED,
    FAILED
}

/** Grants WRITE_SECURE_SETTINGS through Shizuku, so that the setup needs no computer. */
object ShizukuPermissionGranter {
    private const val TAG = "ShizukuPermissionGrant"
    private const val SERVICE_TAG = "adaptive_hz_permission_grant"
    private const val PROCESS_NAME_SUFFIX = "permission_grant"
    private const val SERVICE_VERSION = 1
    // Starting a process through Shizuku can take several seconds on a slow phone.
    private const val TIMEOUT_MS = 20_000L

    /** Result of the last attempt since the app started; part of the support report. */
    @Volatile
    var lastAttempt: String? = null
        private set

    suspend fun grant(context: Context): ShizukuGrantResult {
        val appContext = context.applicationContext
        val answer = withContext(Dispatchers.IO) { requestGrant() }
        // Only Android's own permission state counts, whatever the command answered.
        val result = resolve(AdaptiveHzPrefs.isAdbGranted(appContext), answer)
        lastAttempt = if (result == ShizukuGrantResult.FAILED || result == ShizukuGrantResult.BLOCKED) {
            "$result, ${summarize(answer)}"
        } else {
            result.name
        }
        Log.w(TAG, "Grant through Shizuku: $lastAttempt")
        return result
    }

    internal fun resolve(permissionGranted: Boolean, answer: String?): ShizukuGrantResult = when {
        permissionGranted -> ShizukuGrantResult.GRANTED
        answer == null -> ShizukuGrantResult.NOT_CONNECTED
        answer.contains("SecurityException") -> ShizukuGrantResult.BLOCKED
        else -> ShizukuGrantResult.FAILED
    }

    /** The line with the reason; `pm` can print a whole stack trace. */
    internal fun summarize(answer: String?): String {
        val lines = answer.orEmpty().lines().map(String::trim).filter(String::isNotEmpty)
        val reason = lines.firstOrNull { "SecurityException" in it } ?: lines.firstOrNull()
        return reason?.take(200) ?: "no message"
    }

    /** Null when the helper did not answer. */
    private suspend fun requestGrant(): String? {
        val connected = CompletableDeferred<IPermissionGrantService?>()
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                connected.complete(IPermissionGrantService.Stub.asInterface(binder))
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                connected.complete(null)
            }
        }
        val args = Shizuku.UserServiceArgs(
            ComponentName(BuildConfig.APPLICATION_ID, PermissionGrantUserService::class.java.name)
        )
            .tag(SERVICE_TAG)
            .daemon(false)
            .processNameSuffix(PROCESS_NAME_SUFFIX)
            .debuggable(BuildConfig.DEBUG)
            .version(SERVICE_VERSION)

        return try {
            withTimeoutOrNull(TIMEOUT_MS) {
                Shizuku.bindUserService(args, connection)
                connected.await()?.grantWriteSecureSettings()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Shizuku helper failed", e)
            null
        } finally {
            runCatching { Shizuku.unbindUserService(args, connection, true) }
        }
    }
}
