package com.mahmutalperenunal.adaptivehz.core.engine.model

import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceVendorDetectorTest {

    @Test
    fun `stock phones keep their vendor`() {
        assertEquals(DeviceVendor.SAMSUNG, resolve("samsung"))
        assertEquals(DeviceVendor.XIAOMI, resolve("Xiaomi", "Redmi"))
        assertEquals(DeviceVendor.XIAOMI, resolve("Xiaomi", "POCO"))
        assertEquals(DeviceVendor.OTHER, resolve("OnePlus"))
        assertEquals(DeviceVendor.OTHER, resolve("motorola"))
    }

    @Test
    fun `a custom rom replaces the vendor of the phone`() {
        listOf("samsung", "Xiaomi", "OnePlus", "motorola").forEach { maker ->
            assertEquals(DeviceVendor.AOSP, resolve(maker, customRom = true))
        }
    }

    @Test
    fun `any sign of the stock skin wins over a custom rom marker`() {
        assertEquals(
            DeviceVendor.SAMSUNG,
            resolve("samsung", customRom = true, stockSkin = true)
        )
        assertEquals(DeviceVendor.XIAOMI, resolve("Xiaomi", customRom = true, stockSkin = true))
    }

    @Test
    fun `phones known to follow the android limits`() {
        assertEquals(DeviceVendor.AOSP, resolve("Google"))
        assertEquals(DeviceVendor.AOSP, resolve("Nothing"))
        assertEquals(DeviceVendor.LENOVO, resolve("LENOVO", "Lenovo"))
    }

    private fun resolve(
        manufacturer: String,
        brand: String = manufacturer,
        customRom: Boolean = false,
        stockSkin: Boolean = false
    ) = DeviceVendorDetector.resolve(
        DeviceIdentity(manufacturer, brand, customRom, stockSkin)
    )
}
