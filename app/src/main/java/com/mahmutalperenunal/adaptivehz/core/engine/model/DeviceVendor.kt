package com.mahmutalperenunal.adaptivehz.core.engine.model

import android.annotation.SuppressLint
import android.os.Build
import java.io.File
import java.util.Locale

/**
 * The software that decides which refresh-rate settings work, not the maker of the phone: a
 * Samsung or Xiaomi phone running LineageOS is [AOSP].
 */
enum class DeviceVendor(
    /** The only working settings are closed to apps, so nothing can change without Shizuku. */
    val requiresShizuku: Boolean = false
) {
    SAMSUNG,
    XIAOMI,

    /** Android's own refresh-rate limits: LineageOS-based ROMs, Pixel and Nothing OS. */
    AOSP(requiresShizuku = true),

    /** Lenovo ZUI / ZUXOS: Android's limits plus a Lenovo key that decides the stock mode. */
    LENOVO(requiresShizuku = true),

    OTHER
}

/** Everything the detection depends on, separated from the device for tests. */
internal data class DeviceIdentity(
    val manufacturer: String,
    val brand: String,
    val hasCustomRomMarker: Boolean = false,
    val hasStockSkinMarker: Boolean = false
)

// Utility responsible for detecting the device software at runtime
object DeviceVendorDetector {

    private val customRomProperties = listOf("ro.lineage.build.version", "ro.lineage.version")
    private val stockSkinProperties = listOf(
        "ro.miui.ui.version.name",
        "ro.mi.os.version.name",
        "ro.build.version.oneui"
    )

    // Installed by LineageOS and the ROMs built on it; readable by every app.
    private val customRomFiles = listOf("system", "system_ext", "product").flatMap { partition ->
        listOf(
            "/$partition/etc/permissions/org.lineageos.android.xml",
            "/$partition/framework/org.lineageos.platform.jar"
        )
    }

    // The software cannot change while the process is running.
    private val hasCustomRomMarker by lazy {
        Build.DISPLAY.orEmpty().startsWith("lineage_", ignoreCase = true) ||
            customRomProperties.any(::hasProperty) ||
            customRomFiles.any { path -> runCatching { File(path).exists() }.getOrDefault(false) }
    }

    private val hasStockSkinMarker by lazy { stockSkinProperties.any(::hasProperty) }

    // Determines the current vendor from the build fields and the installed ROM
    fun detect(): DeviceVendor = resolve(
        DeviceIdentity(
            manufacturer = Build.MANUFACTURER.orEmpty(),
            brand = Build.BRAND.orEmpty(),
            hasCustomRomMarker = hasCustomRomMarker,
            hasStockSkinMarker = hasStockSkinMarker
        )
    )

    internal fun resolve(identity: DeviceIdentity): DeviceVendor {
        // Manufacturer and brand are normalized to lowercase for reliable matching
        val names = listOf(identity.manufacturer, identity.brand).map { it.lowercase(Locale.ROOT) }
        fun isMadeBy(vararg makers: String) = names.any { name -> makers.any(name::contains) }

        return when {
            // One UI and HyperOS must never lose their own strategy, so any sign of them wins.
            identity.hasCustomRomMarker && !identity.hasStockSkinMarker -> DeviceVendor.AOSP
            // Priority: Xiaomi first (covers multiple sub-brands), then Samsung
            isMadeBy("xiaomi", "redmi", "poco") -> DeviceVendor.XIAOMI
            isMadeBy("samsung") -> DeviceVendor.SAMSUNG
            isMadeBy("lenovo") -> DeviceVendor.LENOVO
            isMadeBy("google", "nothing") -> DeviceVendor.AOSP
            else -> DeviceVendor.OTHER
        }
    }

    @SuppressLint("PrivateApi")
    private fun hasProperty(key: String): Boolean = runCatching {
        val value = Class.forName("android.os.SystemProperties")
            .getMethod("get", String::class.java)
            .invoke(null, key)
        value?.toString().orEmpty().isNotBlank()
    }.getOrDefault(false)
}
