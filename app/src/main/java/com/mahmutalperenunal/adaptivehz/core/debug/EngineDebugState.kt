package com.mahmutalperenunal.adaptivehz.core.debug

/**
 * Latest engine activity for the diagnostics screen.
 *
 * Kept in memory because it changes with every accessibility event; saving it would rewrite the
 * preferences file continuously while the user scrolls.
 */
object EngineDebugState {
    data class Snapshot(
        val foregroundPackage: String = "",
        val lastEvent: String = "",
        val lastWrite: String = "",
        val lastWriteSuccess: Boolean = false,
        val updatedAt: Long = 0L
    )

    @Volatile
    var snapshot = Snapshot()
        private set

    @Synchronized
    fun recordEvent(eventName: String, packageName: String?) {
        snapshot = snapshot.copy(
            foregroundPackage = packageName.orEmpty(),
            lastEvent = "$eventName / ${packageName.orEmpty()}",
            updatedAt = System.currentTimeMillis()
        )
    }

    @Synchronized
    fun recordWrite(label: String, success: Boolean) {
        snapshot = snapshot.copy(
            lastWrite = label,
            lastWriteSuccess = success,
            updatedAt = System.currentTimeMillis()
        )
    }
}
