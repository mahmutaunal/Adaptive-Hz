package com.mahmutalperenunal.adaptivehz.core.system

import android.content.Context
import android.provider.Settings
import android.util.Log
import com.mahmutalperenunal.adaptivehz.core.engine.model.DisplayLimits
import com.mahmutalperenunal.adaptivehz.core.prefs.AdaptiveHzPrefs
import com.mahmutalperenunal.adaptivehz.core.shizuku.ShizukuRefreshRateBridge
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Applies Android's own `min_refresh_rate` / `peak_refresh_rate` limits.
 *
 * Android rejects these keys from every normal app, even with WRITE_SECURE_SETTINGS, so they are
 * written through Shizuku. The values from before the first change are stored before anything is
 * written and are put back when control returns to the system.
 */
object DisplayLimitController {
    private const val TAG = "DisplayLimits"
    private const val KEY_LENOVO_RATE = "key_all_rates"
    private const val STANDARD_LOW_HZ = 60
    private const val FALLBACK_HIGH_HZ = 120

    @Volatile
    private var held: List<Pair<String, String>>? = null

    fun isAvailable(): Boolean = ShizukuRefreshRateBridge.isAvailable()

    @Synchronized
    fun apply(context: Context, limits: DisplayLimits): Boolean {
        val appContext = context.applicationContext
        return when (limits) {
            is DisplayLimits.Hold -> hold(appContext, limits)
            DisplayLimits.Release -> release(appContext)
        }
    }

    /**
     * True when repeating [limits] would change nothing. Values that Android does not let the app
     * read count as unchanged: a check through Shizuku on every event would be too expensive.
     */
    fun isInEffect(context: Context, limits: DisplayLimits): Boolean = when (limits) {
        DisplayLimits.Release -> held == null
        is DisplayLimits.Hold -> {
            val expected = valuesFor(context, limits)
            held == expected && expected.all { (key, value) ->
                runCatching { Settings.System.getString(context.contentResolver, key) }
                    .fold(
                        onSuccess = { it == null || it.toFloatOrNull() == value.toFloat() },
                        onFailure = { true }
                    )
            }
        }
    }

    /** The normal low and high rate of this panel; rates below 60 Hz stay an explicit choice. */
    fun standardRates(context: Context): Pair<Int, Int> =
        selectStandardRates(CustomRefreshRateController.resolveCapabilities(context).supportedRates)

    internal fun selectStandardRates(supportedRates: List<Int>): Pair<Int, Int> {
        val high = supportedRates.maxOrNull() ?: FALLBACK_HIGH_HZ
        val low = supportedRates.filter { it >= STANDARD_LOW_HZ }.minOrNull()
            ?: min(STANDARD_LOW_HZ, high)
        return low to high
    }

    private fun hold(context: Context, limits: DisplayLimits.Hold): Boolean {
        if (!isAvailable()) return false

        val values = valuesFor(context, limits)
        val keys = values.map { it.first }
        val saved = AdaptiveHzPrefs.getDisplayLimitOriginals(context)
        val originals = if (saved != null && saved.keys.containsAll(keys)) {
            saved
        } else {
            val current = ShizukuRefreshRateBridge.readDisplayLimits(keys) ?: return false
            // Never change a setting whose previous value could not be stored.
            if (!AdaptiveHzPrefs.saveDisplayLimitOriginals(context, current)) return false
            current
        }

        return ShizukuRefreshRateBridge.applyDisplayLimits(values, originals).also { applied ->
            held = values.takeIf { applied }
            Log.d(TAG, "hold values=$values applied=$applied")
        }
    }

    private fun release(context: Context): Boolean {
        val originals = AdaptiveHzPrefs.getDisplayLimitOriginals(context) ?: return true
        // Without Shizuku the service has usually put them back itself before it ended.
        val released = ShizukuRefreshRateBridge.restoreDisplayLimits(originals) ||
            runCatching {
                originals.all { (key, value) ->
                    Settings.System.getString(context.contentResolver, key) == value
                }
            }.getOrDefault(false)
        Log.d(TAG, "release originals=$originals released=$released")
        if (!released) return false

        held = null
        return AdaptiveHzPrefs.clearDisplayLimitOriginals(context)
    }

    /**
     * The key that loosens the range comes first, so that minimum and peak never contradict each
     * other in between.
     */
    private fun valuesFor(context: Context, limits: DisplayLimits.Hold): List<Pair<String, String>> {
        // Some panels report 59.94 or 120.00001; a limit of 60 or 120 must still contain them.
        val exact = runCatching {
            CustomRefreshRateController.resolveDefaultDisplay(context)
                ?.supportedModes.orEmpty().map { it.refreshRate }
        }.getOrDefault(emptyList())
        fun exactRates(hz: Int) = exact.filter { it.roundToInt() == hz } + hz.toFloat()

        val peak = RefreshRateController.KEY_PEAK_REFRESH_RATE to
            exactRates(limits.peakHz).fold(0f) { a, b -> max(a, b) }.toString()
        val minimum = RefreshRateController.KEY_MIN_REFRESH_RATE to
            (limits.minHz?.let { hz -> exactRates(hz).reduce { a, b -> min(a, b) } } ?: 0f).toString()

        val lenovo = (KEY_LENOVO_RATE to limits.peakHz.toFloat().toString())
            .takeIf { limits.includeLenovoKey }
        return listOfNotNull(lenovo) +
            if (limits.minHz == null) listOf(minimum, peak) else listOf(peak, minimum)
    }
}
