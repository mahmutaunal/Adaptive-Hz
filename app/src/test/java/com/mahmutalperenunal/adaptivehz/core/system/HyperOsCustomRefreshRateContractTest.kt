package com.mahmutalperenunal.adaptivehz.core.system

import com.mahmutalperenunal.adaptivehz.core.engine.model.DeviceVendor
import com.mahmutalperenunal.adaptivehz.core.system.CustomRateAvailability.AVAILABLE
import com.mahmutalperenunal.adaptivehz.core.system.CustomRateAvailability.ONLY_STANDARD_RATES
import com.mahmutalperenunal.adaptivehz.core.system.CustomRateAvailability.UNSUPPORTED
import org.junit.Assert.assertEquals
import org.junit.Test

class HyperOsCustomRefreshRateContractTest {
    @Test
    fun `observed active value wins over nominal HyperOS key`() {
        val ordered = HyperOsCustomRefreshRateContract.orderCandidates(
            candidates = listOf(
                HyperOsCustomRefreshRateContract.Candidate("miui_refresh_rate", 60),
                HyperOsCustomRefreshRateContract.Candidate("user_refresh_rate", 120)
            ),
            activeRefreshRate = 120
        )

        assertEquals("user_refresh_rate", ordered.first().key)
    }

    @Test
    fun `active lease wins to avoid cross-key orphan`() {
        val ordered = HyperOsCustomRefreshRateContract.orderCandidates(
            candidates = listOf(
                HyperOsCustomRefreshRateContract.Candidate("miui_refresh_rate", 60),
                HyperOsCustomRefreshRateContract.Candidate("user_refresh_rate", 120)
            ),
            activeRefreshRate = 120,
            activeLeaseKey = "miui_refresh_rate"
        )

        assertEquals("miui_refresh_rate", ordered.first().key)
    }

    @Test
    fun `custom selection is isolated to Samsung and HyperOS 3`() {
        assertEquals(AVAILABLE, availability(DeviceVendor.SAMSUNG, null, 3))
        assertEquals(AVAILABLE, availability(DeviceVendor.XIAOMI, 3, 4))
        assertEquals(UNSUPPORTED, availability(DeviceVendor.XIAOMI, 2, 4))
        assertEquals(UNSUPPORTED, availability(DeviceVendor.OTHER, null, 4))
    }

    @Test
    fun `a panel with only the standard rates has nothing to select`() {
        assertEquals(ONLY_STANDARD_RATES, availability(DeviceVendor.SAMSUNG, null, 1))
        assertEquals(ONLY_STANDARD_RATES, availability(DeviceVendor.SAMSUNG, null, 2))
        assertEquals(ONLY_STANDARD_RATES, availability(DeviceVendor.XIAOMI, 3, 2))
    }

    private fun availability(vendor: DeviceVendor, hyperOsMajor: Int?, rateCount: Int) =
        CustomRefreshRateController.resolveAvailability(vendor, hyperOsMajor, rateCount)
}
