package com.mahmutalperenunal.adaptivehz.core.engine.strategy

import android.content.Context
import com.mahmutalperenunal.adaptivehz.core.engine.model.DisplayLimits
import com.mahmutalperenunal.adaptivehz.core.engine.model.SettingWrite
import com.mahmutalperenunal.adaptivehz.core.engine.model.SettingsNamespace
import com.mahmutalperenunal.adaptivehz.core.engine.model.VendorStrategy
import com.mahmutalperenunal.adaptivehz.core.engine.model.VendorTuning
import com.mahmutalperenunal.adaptivehz.core.system.DisplayLimitController
import com.mahmutalperenunal.adaptivehz.core.system.RefreshRateController

/**
 * Android's own refresh-rate limits, reported to work on LineageOS and Nothing OS.
 *
 * LOW only lowers the ceiling, so panels that can idle below 60 Hz keep doing that. HIGH also
 * raises the floor; otherwise Android would still pick a lower rate by itself.
 */
open class AospStrategy(
    override val name: String = "Android / AOSP",
    private val includeLenovoKey: Boolean = false
) : VendorStrategy {

    override fun desiredLow(context: Context): SettingWrite {
        val (lowHz, _) = DisplayLimitController.standardRates(context)
        return limitWrite(lowHz, DisplayLimits.Hold(lowFloor(lowHz), lowHz, includeLenovoKey), "Low")
    }

    override fun desiredHigh(context: Context): SettingWrite {
        val (_, highHz) = DisplayLimitController.standardRates(context)
        return limitWrite(highHz, DisplayLimits.Hold(highHz, highHz, includeLenovoKey), "High")
    }

    override fun desiredSystemControlled(context: Context): SettingWrite =
        limitWrite(0, DisplayLimits.Release, "System")

    /** The floor held together with the low ceiling; null leaves it to the panel. */
    protected open fun lowFloor(lowHz: Int): Int? = null

    private fun limitWrite(hz: Int, limits: DisplayLimits, state: String) = SettingWrite(
        namespace = SettingsNamespace.SYSTEM,
        key = RefreshRateController.KEY_PEAK_REFRESH_RATE,
        intValue = hz,
        label = when (limits) {
            is DisplayLimits.Hold -> "system/peak_refresh_rate=$hz ($state, $name)"
            DisplayLimits.Release -> "previous refresh-rate limits ($state, $name)"
        },
        displayLimits = limits,
        limitsOnly = true
    )

    override fun tuning(): VendorTuning = VendorTuning(
        interactionIdleTimeoutMs = 2_000L,
        eventCoalescingWindowMs = 60L,
        allowContentChangeBoost = true,
        allowScrollBoost = true,
        extendBoostOnWindowChange = true
    )
}
