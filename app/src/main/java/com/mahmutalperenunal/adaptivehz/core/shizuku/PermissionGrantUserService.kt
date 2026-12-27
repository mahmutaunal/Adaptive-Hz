package com.mahmutalperenunal.adaptivehz.core.shizuku

import android.os.Binder
import com.mahmutalperenunal.adaptivehz.BuildConfig
import java.util.concurrent.TimeUnit
import kotlin.system.exitProcess

/**
 * Runs as shell for a moment during the setup and gives this app its one privileged permission.
 *
 * Separate from [InputMonitorUserService], which belongs to the accessibility service and does not
 * exist yet while the setup is open. Neither the app nor the permission can be chosen by the caller.
 */
class PermissionGrantUserService : IPermissionGrantService.Stub() {

    override fun grantWriteSecureSettings(): String {
        val userId = Binder.getCallingUid() / UIDS_PER_USER
        return runCatching {
            val process = ProcessBuilder(
                "/system/bin/pm", "grant", "--user", userId.toString(),
                BuildConfig.APPLICATION_ID, "android.permission.WRITE_SECURE_SETTINGS"
            ).redirectErrorStream(true).start()
            try {
                // Waits before reading, so that a stuck command cannot block the caller. The
                // output is a few lines and always fits into the pipe.
                when {
                    !process.waitFor(EXIT_TIMEOUT_MS, TimeUnit.MILLISECONDS) -> "pm did not finish"
                    process.exitValue() == 0 -> ""
                    else -> process.inputStream.bufferedReader().use { it.readText() }
                        .trim().take(MAX_OUTPUT_CHARS)
                        .ifEmpty { "pm ended with ${process.exitValue()}" }
                }
            } finally {
                process.destroy()
            }
        }.getOrElse { it.toString() }
    }

    override fun destroy() {
        exitProcess(0)
    }

    private companion object {
        const val UIDS_PER_USER = 100_000
        const val MAX_OUTPUT_CHARS = 2_000
        const val EXIT_TIMEOUT_MS = 10_000L
    }
}
