package com.mahmutalperenunal.adaptivehz.core.telemetry

import android.content.Context
import android.os.Bundle
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.mahmutalperenunal.adaptivehz.BuildConfig
import com.mahmutalperenunal.adaptivehz.core.engine.model.AdaptiveHzMode
import com.mahmutalperenunal.adaptivehz.core.engine.model.DeviceVendorDetector
import com.mahmutalperenunal.adaptivehz.core.prefs.AdaptiveHzPrefs
import com.mahmutalperenunal.adaptivehz.core.shizuku.ShizukuAccess
import com.mahmutalperenunal.adaptivehz.core.support.SupportTopic
import com.mahmutalperenunal.adaptivehz.core.system.CustomRefreshRateController
import java.time.LocalDate
import java.util.concurrent.Executors

/**
 * Sends crash reports and usage statistics to Firebase.
 *
 * On by default; the user can turn it off in the settings. Everything that is sent goes through
 * this file, and PRIVACY.md lists it. Never pass anything here that comes from an accessibility
 * event, a touch, or the list of installed apps, not even a package name.
 *
 * Builds without app/google-services.json have no Firebase project, and debug builds stay silent.
 * In both cases every call does nothing. A failure here must never reach the refresh-rate engine.
 */
object UsageReporter {
    private val executor by lazy {
        Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "AdaptiveHzUsage").apply { isDaemon = true }
        }
    }

    @Volatile
    private var analytics: FirebaseAnalytics? = null

    /** Remembered here, because the service asks again at every heartbeat. */
    @Volatile
    private var lastReportedDay = 0L

    /** Call once when the process starts. */
    fun start(context: Context) = applyChoice(context.applicationContext)

    /** False in builds that cannot send anything, whatever the user has chosen. */
    fun isAvailable(context: Context): Boolean = !BuildConfig.DEBUG &&
        runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

    fun isActive(context: Context): Boolean =
        isAvailable(context) && AdaptiveHzPrefs.isUsageReportingEnabled(context)

    fun setEnabled(context: Context, enabled: Boolean) {
        val appContext = context.applicationContext
        AdaptiveHzPrefs.setUsageReportingEnabled(appContext, enabled)
        applyChoice(appContext)
    }

    fun screenOpened(name: String) = log(FirebaseAnalytics.Event.SCREEN_VIEW) {
        putString(FirebaseAnalytics.Param.SCREEN_NAME, name)
    }

    fun modeSelected(mode: AdaptiveHzMode) = log("mode_selected") { putString("mode", mode.name) }

    fun customRateSelected(slot: String, rateHz: Int?) = log("custom_rate_selected") {
        putString("slot", slot)
        putString("rate", rateHz?.toString() ?: "default")
    }

    /** Counts profile changes; the apps they belong to stay on the phone. */
    fun appProfilesChanged(mode: String, count: Int) = log("app_profile_selected") {
        putString("mode", mode)
        putLong("app_count", count.toLong())
    }

    fun setupFinished() = log("setup_finished") {}

    fun supportTopicOpened(topic: SupportTopic) = log("support_topic_opened") {
        putString("topic", topic.name)
    }

    /**
     * Reports once a day that the service is running and how it is set up.
     *
     * Most people open the app once and then only use the service, so without this they would look
     * like people who left.
     */
    fun reportActiveDay(context: Context) {
        if (analytics == null) return
        val today = LocalDate.now().toEpochDay()
        if (lastReportedDay == today) return
        lastReportedDay = today
        val appContext = context.applicationContext
        executor.execute {
            runCatching {
                if (AdaptiveHzPrefs.markUsageReportedOn(appContext, today)) {
                    log("service_active") { putAll(readSetup(appContext)) }
                }
            }
        }
    }

    internal fun readSetup(context: Context): Bundle {
        val capabilities = CustomRefreshRateController.resolveCapabilities(context)
        val customRates = listOf(
            AdaptiveHzPrefs.getGlobalCustomMinimumRate(context),
            AdaptiveHzPrefs.getGlobalCustomMaximumRate(context),
            AdaptiveHzPrefs.getGlobalAdaptiveTargetRate(context),
            AdaptiveHzPrefs.getGlobalAdaptiveIdleRate(context)
        )
        return Bundle().apply {
            putString("mode", AdaptiveHzPrefs.getCurrentMode(context).name)
            putString("vendor", DeviceVendorDetector.detect().name)
            putString("shizuku", ShizukuAccess.readState().name)
            putString("supported_rates", joinRates(capabilities.supportedRates))
            putString("custom_rates", capabilities.availability.name)
            putString("custom_rate_used", customRates.any { it != null }.toString())
            putString(
                "rejected_rates",
                joinRates(CustomRefreshRateController.unavailableRates.value)
            )
            putString("stability_mode", AdaptiveHzPrefs.isKeepAliveEnabled(context).toString())
        }
    }

    /** Analytics refuses values longer than 100 characters. */
    internal fun joinRates(rates: Collection<Int>): String =
        rates.sorted().joinToString("-").ifEmpty { "none" }.take(100)

    private fun applyChoice(appContext: Context) {
        runCatching {
            if (!isAvailable(appContext)) return
            val enabled = AdaptiveHzPrefs.isUsageReportingEnabled(appContext)
            val firebase = FirebaseAnalytics.getInstance(appContext)
            val crashlytics = FirebaseCrashlytics.getInstance()
            // The manifest keeps both off, so nothing is collected before this line.
            firebase.setAnalyticsCollectionEnabled(enabled)
            crashlytics.setCrashlyticsCollectionEnabled(enabled)
            if (enabled) {
                analytics = firebase
                crashlytics.setCustomKey("vendor", DeviceVendorDetector.detect().name)
            } else {
                analytics = null
                firebase.resetAnalyticsData()
                crashlytics.deleteUnsentReports()
            }
        }
    }

    private inline fun log(event: String, parameters: Bundle.() -> Unit) {
        val target = analytics ?: return
        runCatching { target.logEvent(event, Bundle().apply(parameters)) }
    }
}
