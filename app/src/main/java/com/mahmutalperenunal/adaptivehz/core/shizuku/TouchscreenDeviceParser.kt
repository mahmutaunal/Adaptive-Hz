package com.mahmutalperenunal.adaptivehz.core.shizuku

/** Finds touchscreen nodes in `getevent -lp` output. */
internal object TouchscreenDeviceParser {

    /**
     * Returns the first touchscreen, or every direct touchscreen when [includeAll] is set.
     * Foldables expose one node per panel; other devices keep using the first match only.
     */
    fun parse(geteventOutput: String, includeAll: Boolean): List<String> {
        val touchBlocks = geteventOutput
            .split(Regex("(?=add device \\d+: /dev/input/event\\d+)"))
            .map { it.trim() }
            .filter { block ->
                block.startsWith("add device") &&
                    block.contains("BTN_TOUCH") &&
                    block.contains("ABS_MT_POSITION_X") &&
                    block.contains("ABS_MT_POSITION_Y")
            }

        val direct = touchBlocks.filter { it.contains("INPUT_PROP_DIRECT") }
        val selected = when {
            direct.isNotEmpty() -> if (includeAll) direct else direct.take(1)
            else -> touchBlocks.filter { it.contains("touchscreen", ignoreCase = true) }.take(1)
        }
        return selected
            .mapNotNull { Regex("/dev/input/event\\d+").find(it)?.value }
            .distinct()
    }
}
