package com.mahmutalperenunal.adaptivehz.core.engine.strategy

/**
 * Lenovo ZUI / ZUXOS.
 *
 * `secure/refresh_rate_mode` does nothing there. The stock modes come from `system/key_all_rates`
 * (60 Standard, 120 Intelligent, 144 Extreme). A user of a TB376FC confirmed that a rate holds
 * only while that key, the peak and the minimum all have the same value.
 */
class LenovoStrategy : AospStrategy(name = "Lenovo / ZUI", includeLenovoKey = true) {
    override fun lowFloor(lowHz: Int): Int = lowHz
}
