package com.mahmutalperenunal.adaptivehz.core.support

import android.content.Context
import com.mahmutalperenunal.adaptivehz.BuildConfig
import java.io.File
import java.time.OffsetDateTime
import java.time.temporal.ChronoUnit

/**
 * Keeps the last crash of the app in a private file, so that the user can choose to report it.
 *
 * Nothing is sent from here. The system still handles the crash exactly as it would without it.
 */
object CrashLog {
    private const val FILE_NAME = "last_crash.txt"
    private const val OFFERED_FILE_NAME = "last_crash_offered"
    private const val HEAD_LENGTH = 2_500
    private const val TAIL_LENGTH = 1_500

    fun install(context: Context) {
        val directory = context.noBackupFilesDir
        val systemHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching { save(directory, thread.name, error) }
            systemHandler?.uncaughtException(thread, error)
        }
    }

    fun read(context: Context): String? = runCatching {
        File(context.noBackupFilesDir, FILE_NAME).takeIf { it.exists() }?.readText()
    }.getOrNull()

    /** True once for every crash. */
    fun shouldOfferReport(context: Context): Boolean = runCatching {
        val directory = context.noBackupFilesDir
        File(directory, FILE_NAME).exists() && File(directory, OFFERED_FILE_NAME).createNewFile()
    }.getOrDefault(false)

    internal fun save(directory: File, threadName: String, error: Throwable) {
        val time = OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS)
        File(directory, FILE_NAME).writeText(
            "$time, version ${BuildConfig.VERSION_NAME}, thread $threadName\n" +
                shorten(error.stackTraceToString())
        )
        File(directory, OFFERED_FILE_NAME).delete()
    }

    /** The start names the error and the end names its cause; the middle is mostly framework. */
    internal fun shorten(stackTrace: String): String {
        val text = stackTrace.trim()
        if (text.length <= HEAD_LENGTH + TAIL_LENGTH) return text
        return text.take(HEAD_LENGTH) + "\n...\n" + text.takeLast(TAIL_LENGTH)
    }
}
