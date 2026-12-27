package com.mahmutalperenunal.adaptivehz.core.support

import android.Manifest
import android.annotation.SuppressLint
import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.app.LocaleManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Resources
import android.hardware.display.DisplayManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.view.Display
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.mahmutalperenunal.adaptivehz.BuildConfig
import com.mahmutalperenunal.adaptivehz.core.apps.RecentAppsProvider
import com.mahmutalperenunal.adaptivehz.core.debug.CustomRateDebugState
import com.mahmutalperenunal.adaptivehz.core.debug.EngineDebugState
import com.mahmutalperenunal.adaptivehz.core.engine.AdaptiveHzRuntimeState
import com.mahmutalperenunal.adaptivehz.core.engine.model.DeviceVendorDetector
import com.mahmutalperenunal.adaptivehz.core.health.AccessibilityHeartbeat
import com.mahmutalperenunal.adaptivehz.core.prefs.AdaptiveHzPrefs
import com.mahmutalperenunal.adaptivehz.core.shizuku.ShizukuAccess
import com.mahmutalperenunal.adaptivehz.core.shizuku.ShizukuPermissionGranter
import com.mahmutalperenunal.adaptivehz.core.shizuku.ShizukuRefreshRateBridge
import com.mahmutalperenunal.adaptivehz.core.system.CustomRefreshRateController
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Reads the state of the app and the phone for a report the user asked for.
 *
 * Only reads, never changes a setting. Names of other apps, accounts and identifiers of the phone
 * are left out on purpose, because the result leaves the phone when the user sends it.
 */
object SupportReportCollector {
    private const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
    private const val MAX_MODES_PER_DISPLAY = 40
    private const val MAX_SETTINGS = 40
    private const val MAX_SETTING_VALUE_LENGTH = 60
    private const val MAX_STOPS = 5

    private val softwareProperties = listOf(
        "ro.build.version.oneui",
        "ro.mi.os.version.name",
        "ro.miui.ui.version.name",
        "ro.lineage.build.version",
        "ro.com.zui.version"
    )
    private val refreshRateSettingName =
        Regex("refresh_?rate|refresh_mode|_hz$|_fps|fps_|key_all_rates", RegexOption.IGNORE_CASE)

    /** Reads files, settings and services; call it from a background thread. */
    fun collect(context: Context, sections: Set<ReportSection>): SupportReport = SupportReport(
        sections.associateWith { section ->
            // An unusual phone is the reason for many reports, so one failure must not stop them.
            runCatching { read(context, section) }
                .getOrElse { listOf("Not readable: ${it.javaClass.simpleName}") }
        }
    )

    fun phoneName(): String {
        val manufacturer = Build.MANUFACTURER.orEmpty()
        val model = Build.MODEL.orEmpty()
        return if (model.startsWith(manufacturer, ignoreCase = true)) model else "$manufacturer $model"
    }

    private fun read(context: Context, section: ReportSection): List<String> {
        val appContext = context.applicationContext
        return when (section) {
            // Only the visible context knows the language chosen inside the app.
            ReportSection.APP -> readApp(context)
            ReportSection.PHONE -> readPhone()
            ReportSection.DISPLAY -> readDisplay(appContext)
            ReportSection.SETTINGS -> readRefreshRateSettings(appContext)
            ReportSection.SETUP -> readSetup(appContext)
            ReportSection.ENGINE -> readEngine(appContext)
            ReportSection.STOPS -> readStops(appContext)
            ReportSection.CRASH -> CrashLog.read(appContext)?.lines().orEmpty()
        }
    }

    private fun readApp(context: Context): List<String> {
        val phoneLanguage = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java)?.systemLocales?.get(0)
        } else {
            Resources.getSystem().configuration.locales[0]
        }
        return listOf(
            "Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
            "Phone: ${phoneName()}, Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            "Language: app ${context.resources.configuration.locales[0].toLanguageTag()}, " +
                "phone ${phoneLanguage?.toLanguageTag() ?: "-"}",
            "Created: ${OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS)}"
        )
    }

    private fun readPhone(): List<String> = listOf(
        "Brand: ${Build.BRAND}",
        "Device: ${Build.DEVICE} / ${Build.PRODUCT}",
        "Build: ${Build.DISPLAY}",
        "Security patch: ${Build.VERSION.SECURITY_PATCH}",
        "Handled as: ${DeviceVendorDetector.detect()}"
    ) + softwareProperties.mapNotNull { key ->
        readSystemProperty(key)?.let { "$key = $it" }
    }

    private fun readDisplay(context: Context): List<String> {
        val capabilities = CustomRefreshRateController.resolveCapabilities(context)
        val displays = context.getSystemService(DisplayManager::class.java)?.displays.orEmpty()
        val power = context.getSystemService(PowerManager::class.java)
        return listOf(
            "Rates the app uses: ${capabilities.supportedRates.joinToString(", ").ifEmpty { "-" }} Hz",
            "Custom rates: ${capabilities.availability}",
            "Battery saver: ${yesNo(power?.isPowerSaveMode)}",
            "Thermal status: ${power?.currentThermalStatus ?: "-"} (0 is normal)"
        ) + displays.flatMap(::describeDisplay)
    }

    private fun describeDisplay(display: Display): List<String> {
        val active = display.mode
        val modes = display.supportedModes
        val shown = modes.take(MAX_MODES_PER_DISPLAY).map { mode ->
            val alternatives = mode.alternativeRefreshRates
                .takeIf { it.isNotEmpty() }
                ?.joinToString(prefix = ", also ")
                .orEmpty()
            val marker = if (mode.modeId == active.modeId) " (active)" else ""
            "  ${mode.physicalWidth}x${mode.physicalHeight} ${mode.refreshRate} Hz$alternatives$marker"
        }
        val hidden = modes.size - shown.size
        return listOf("Display ${display.displayId}: ${modes.size} modes, now ${display.refreshRate} Hz") +
            shown +
            if (hidden > 0) listOf("  and $hidden more") else emptyList()
    }

    /** Lists what the phone has, because on an unknown phone the name of the setting is the question. */
    private fun readRefreshRateSettings(context: Context): List<String> {
        val tables = listOf(
            "system" to Settings.System.CONTENT_URI,
            "secure" to Settings.Secure.CONTENT_URI,
            "global" to Settings.Global.CONTENT_URI
        )
        val found = tables.flatMap { (name, uri) ->
            (queryRefreshRateSettings(context, uri) + readKnownSettings(context, name))
                .toSortedMap()
                .map { (key, value) -> "$name/$key = ${value.take(MAX_SETTING_VALUE_LENGTH)}" }
        }
        return found.take(MAX_SETTINGS).ifEmpty { listOf("None readable") }
    }

    private fun queryRefreshRateSettings(context: Context, uri: Uri): Map<String, String> =
        runCatching {
            context.contentResolver
                .query(uri, arrayOf(Settings.NameValueTable.NAME, Settings.NameValueTable.VALUE), null, null, null)
                ?.use { cursor ->
                    buildMap {
                        while (cursor.moveToNext()) {
                            val key = cursor.getString(0) ?: continue
                            if (isRefreshRateSetting(key)) put(key, cursor.getString(1) ?: "-")
                        }
                    }
                }
        }.getOrNull().orEmpty()

    /** Some systems refuse to list a table but answer when asked for one name. */
    private fun readKnownSettings(context: Context, table: String): Map<String, String> {
        val resolver = context.contentResolver
        return buildMap {
            listOf(
                "refresh_rate_mode",
                "miui_refresh_rate",
                "user_refresh_rate",
                "min_refresh_rate",
                "peak_refresh_rate",
                "key_all_rates"
            ).forEach { key ->
                val value = runCatching {
                    when (table) {
                        "system" -> Settings.System.getString(resolver, key)
                        "secure" -> Settings.Secure.getString(resolver, key)
                        else -> Settings.Global.getString(resolver, key)
                    }
                }.getOrNull()
                if (value != null) put(key, value)
            }
        }
    }

    internal fun isRefreshRateSetting(name: String): Boolean =
        refreshRateSettingName.containsMatchIn(name)

    private fun readSetup(context: Context): List<String> {
        val packages = context.packageManager
        val shizukuVersion = runCatching {
            packages.getPackageInfo(SHIZUKU_PACKAGE, 0).versionName
        }.getOrNull() ?: "not installed"
        val canWriteSettings = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_SECURE_SETTINGS
        ) == PackageManager.PERMISSION_GRANTED
        val installer = runCatching {
            packages.getInstallSourceInfo(context.packageName).installingPackageName
        }.getOrNull()
        val power = context.getSystemService(PowerManager::class.java)
        return listOf(
            "Write secure settings: ${yesNo(canWriteSettings)}",
            "Accessibility service: ${AdaptiveHzRuntimeState.getAccessibilityState(context)}",
            "Shizuku: ${ShizukuAccess.readState()}, version $shizukuVersion",
            "Shizuku helper connected: ${yesNo(ShizukuRefreshRateBridge.isAvailable())}",
            "Grant through Shizuku: ${ShizukuPermissionGranter.lastAttempt ?: "not tried"}",
            "Setup finished: ${yesNo(AdaptiveHzPrefs.isInitialSetupCompleted(context))}",
            "Stability Mode: ${yesNo(AdaptiveHzPrefs.isKeepAliveEnabled(context))}",
            "Battery restrictions removed: " +
                yesNo(power?.isIgnoringBatteryOptimizations(context.packageName)),
            "Notifications: ${yesNo(NotificationManagerCompat.from(context).areNotificationsEnabled())}",
            "Usage access: ${yesNo(RecentAppsProvider(context).hasPermission())}",
            "Installed from: ${installSource(installer)}"
        )
    }

    /** Matters because Android restricts accessibility access for apps installed from a file. */
    internal fun installSource(installer: String?): String = when {
        installer == null -> "unknown"
        installer == "com.android.vending" -> "Google Play"
        installer.endsWith(".packageinstaller") -> "file"
        else -> "another app"
    }

    private fun readEngine(context: Context): List<String> {
        val engine = EngineDebugState.snapshot
        val rejected = CustomRefreshRateController.unavailableRates.value
        fun rate(value: Int?) = value?.toString() ?: "-"
        return listOf(
            "Mode: ${AdaptiveHzPrefs.getCurrentMode(context)}",
            "Selected rates: min ${rate(AdaptiveHzPrefs.getGlobalCustomMinimumRate(context))}, " +
                "max ${rate(AdaptiveHzPrefs.getGlobalCustomMaximumRate(context))}, " +
                "touch ${rate(AdaptiveHzPrefs.getGlobalAdaptiveTargetRate(context))}, " +
                "idle ${rate(AdaptiveHzPrefs.getGlobalAdaptiveIdleRate(context))}",
            "Rates not applied: ${rejected.sorted().joinToString(", ").ifEmpty { "-" }}",
            "Drop delay: ${AdaptiveHzPrefs.getInteractionDropDelayMs(context)} ms",
            "Active during Battery Saver: " +
                yesNo(AdaptiveHzPrefs.shouldKeepActiveDuringBatterySaver(context)),
            "Last service signal: ${age(AccessibilityHeartbeat.lastBeatAt)}",
            "Last event: ${eventName(engine.lastEvent)}",
            "Last write: ${engine.lastWrite.ifBlank { "-" }}, successful: ${yesNo(engine.lastWriteSuccess)}",
            "Last activity: ${age(engine.updatedAt)}"
        ) + readLastCustomRate()
    }

    private fun readLastCustomRate(): List<String> {
        val attempt = CustomRateDebugState.lastAttempt ?: return listOf("Last custom rate: none")
        return listOf(
            "Last custom rate: ${attempt.rateHz} Hz ${attempt.outcome}, ${age(attempt.finishedAt)}"
        ) + attempt.steps.map { "  $it" }
    }

    /** The event is stored together with the app it came from, which is left out here. */
    internal fun eventName(event: String): String = event.substringBefore(" / ").ifBlank { "-" }

    /** Shows whether the phone keeps closing the app in the background. */
    private fun readStops(context: Context): List<String> {
        val stops = context.getSystemService(ActivityManager::class.java)
            ?.getHistoricalProcessExitReasons(context.packageName, 0, MAX_STOPS)
            .orEmpty()
        return stops.map { stop ->
            val time = Instant.ofEpochMilli(stop.timestamp)
                .atZone(ZoneId.systemDefault())
                .toOffsetDateTime()
                .truncatedTo(ChronoUnit.SECONDS)
            "$time ${exitReasonName(stop.reason)}"
        }.ifEmpty { listOf("None recorded") }
    }

    internal fun exitReasonName(reason: Int): String = when (reason) {
        ApplicationExitInfo.REASON_EXIT_SELF -> "EXIT_SELF"
        ApplicationExitInfo.REASON_SIGNALED -> "SIGNALED"
        ApplicationExitInfo.REASON_LOW_MEMORY -> "LOW_MEMORY"
        ApplicationExitInfo.REASON_CRASH -> "CRASH"
        ApplicationExitInfo.REASON_CRASH_NATIVE -> "CRASH_NATIVE"
        ApplicationExitInfo.REASON_ANR -> "ANR"
        ApplicationExitInfo.REASON_INITIALIZATION_FAILURE -> "INITIALIZATION_FAILURE"
        ApplicationExitInfo.REASON_PERMISSION_CHANGE -> "PERMISSION_CHANGE"
        ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE -> "EXCESSIVE_RESOURCE_USAGE"
        ApplicationExitInfo.REASON_USER_REQUESTED -> "USER_REQUESTED"
        ApplicationExitInfo.REASON_USER_STOPPED -> "USER_STOPPED"
        ApplicationExitInfo.REASON_DEPENDENCY_DIED -> "DEPENDENCY_DIED"
        ApplicationExitInfo.REASON_OTHER -> "OTHER"
        // Named here by number, because the constants are newer than the oldest supported Android.
        14 -> "FREEZER"
        15 -> "PACKAGE_STATE_CHANGE"
        16 -> "PACKAGE_UPDATED"
        else -> "REASON_$reason"
    }

    private fun yesNo(value: Boolean?): String = when (value) {
        true -> "yes"
        false -> "no"
        null -> "-"
    }

    private fun age(timestamp: Long): String =
        if (timestamp <= 0L) "none" else "${(System.currentTimeMillis() - timestamp) / 1_000} s ago"

    @SuppressLint("PrivateApi")
    private fun readSystemProperty(key: String): String? = runCatching {
        Class.forName("android.os.SystemProperties")
            .getMethod("get", String::class.java)
            .invoke(null, key)
            ?.toString()
            ?.takeIf { it.isNotBlank() }
    }.getOrNull()
}
