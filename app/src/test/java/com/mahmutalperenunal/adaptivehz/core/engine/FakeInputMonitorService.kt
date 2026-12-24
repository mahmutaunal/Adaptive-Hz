package com.mahmutalperenunal.adaptivehz.core.engine

import android.os.IBinder
import com.mahmutalperenunal.adaptivehz.core.shizuku.IInputEventCallback
import com.mahmutalperenunal.adaptivehz.core.shizuku.IInputMonitorService

/** In-process stand-in for the Shizuku user service; [onRate] decides whether the panel follows. */
class FakeInputMonitorService(
    private val onRate: (Int) -> Unit = {}
) : IInputMonitorService.Stub() {

    val requestedRates = mutableListOf<Int>()
    private val originals = mutableMapOf<String, String?>()

    override fun applyHyperOsRefreshRateSetting(key: String, refreshRate: Int): Boolean {
        if (key !in originals) originals[key] = FakeSecureSettings.value(key)
        FakeSecureSettings.changeFromOutside(key, refreshRate)
        requestedRates += refreshRate
        onRate(refreshRate)
        return true
    }

    override fun releaseHyperOsRefreshRateSetting(): Boolean {
        originals.forEach { (key, value) ->
            if (value != null) FakeSecureSettings.changeFromOutside(key, value)
        }
        originals.clear()
        return true
    }

    /** `Settings.System` as the shell sees it. */
    val systemSettings = mutableMapOf<String, String?>()
    val limitWrites = mutableListOf<Map<String, String?>>()

    override fun readDisplayLimits(keys: Array<out String?>): Array<String?>? =
        keys.map { systemSettings[it] }.toTypedArray()

    override fun applyDisplayLimits(
        keys: Array<out String>,
        values: Array<out String>,
        originals: Array<out String?>
    ): Boolean {
        val written = keys.zip(values).toMap()
        systemSettings += written
        limitWrites += written
        return true
    }

    override fun releaseDisplayLimits(keys: Array<out String>, originals: Array<out String?>): Boolean {
        systemSettings += keys.zip(originals)
        return true
    }

    override fun inspectSamsungRefreshRateTokenApi(): String = ""
    override fun applySamsungRefreshRateTokenLimits(minimum: Int, maximum: Int): Boolean = false
    override fun releaseSamsungRefreshRateTokenLimits(): Boolean = true
    override fun readSamsungRefreshRateMode(): Int = -1
    override fun writeSamsungRefreshRateMode(value: Int): Boolean = false
    override fun listInputDevices(): String = ""
    override fun readRefreshRateSetting(key: String?): String = ""
    override fun writeRefreshRateSetting(key: String?, value: String?): Boolean = false
    override fun deleteRefreshRateSetting(key: String?): Boolean = false
    override fun registerDisplaySessionClient(client: IBinder?) = Unit
    override fun startMonitoring(paths: Array<out String>?, callback: IInputEventCallback?) = Unit
    override fun stopMonitoring() = Unit
    override fun destroy() = Unit
}
