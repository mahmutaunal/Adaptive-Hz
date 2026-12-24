package com.mahmutalperenunal.adaptivehz.core.shizuku

/**
 * Holds changed display settings together with the values they had before, so that they can be
 * put back when the app disappears. The caller supplies the original values, because this process
 * may start while an earlier limit is still in place and would then mistake it for the original.
 */
internal class DisplayLimitLease(
    private val write: (key: String, value: String?) -> Boolean
) {
    private var originals: Map<String, String?> = emptyMap()

    fun apply(values: List<Pair<String, String>>, originalValues: Map<String, String?>): Boolean {
        if (values.isEmpty() || values.any { (key, _) -> key !in originalValues }) return false
        originals = originalValues
        // A failed write must not keep the remaining ones from being tried.
        return values.map { (key, value) -> write(key, value) }.all { it }
    }

    /** [knownOriginals] come from the app and also cover limits set before this process started. */
    fun restore(knownOriginals: Map<String, String?> = originals): Boolean {
        originals = knownOriginals
        originals = originals.filterNot { (key, value) -> write(key, value) }
        return originals.isEmpty()
    }

    companion object {
        val KEYS = setOf("min_refresh_rate", "peak_refresh_rate", "key_all_rates")

        fun isValidValue(value: String?): Boolean =
            value == null || value.toFloatOrNull()?.let { it.isFinite() && it >= 0f } == true
    }
}
