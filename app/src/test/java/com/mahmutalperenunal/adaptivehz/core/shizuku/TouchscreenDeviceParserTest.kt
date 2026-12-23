package com.mahmutalperenunal.adaptivehz.core.shizuku

import org.junit.Assert.assertEquals
import org.junit.Test

class TouchscreenDeviceParserTest {

    @Test
    fun `selects only the first direct touchscreen by default`() {
        assertEquals(listOf("/dev/input/event4"), parse(BUTTONS + inner + cover, all = false))
    }

    @Test
    fun `selects both panels of a foldable`() {
        assertEquals(
            listOf("/dev/input/event4", "/dev/input/event7"),
            parse(BUTTONS + inner + cover, all = true)
        )
    }

    @Test
    fun `falls back to a node named touchscreen`() {
        val named = touch(5, "vendor_touchscreen", direct = false)
        assertEquals(listOf("/dev/input/event5"), parse(BUTTONS + named, all = false))
        assertEquals(listOf("/dev/input/event5"), parse(BUTTONS + named, all = true))
    }

    @Test
    fun `ignores devices that are not touchscreens`() {
        assertEquals(emptyList<String>(), parse(BUTTONS, all = true))
        assertEquals(emptyList<String>(), parse(touch(6, "touchpad", direct = false), all = true))
        assertEquals(emptyList<String>(), parse("", all = false))
    }

    private fun parse(output: String, all: Boolean) = TouchscreenDeviceParser.parse(output, all)

    private val inner = touch(4, "sec_touchscreen", direct = true)
    private val cover = touch(7, "sec_touchscreen2", direct = true)

    private fun touch(id: Int, name: String, direct: Boolean) = """
        |add device $id: /dev/input/event$id
        |  name:     "$name"
        |  events:
        |    KEY (0001): BTN_TOUCH
        |    ABS (0003): ABS_MT_POSITION_X : value 0, min 0, max 4095
        |                ABS_MT_POSITION_Y : value 0, min 0, max 4095
        |  input props:
        |    ${if (direct) "INPUT_PROP_DIRECT" else "<none>"}
        |""".trimMargin()

    private companion object {
        const val BUTTONS = "add device 1: /dev/input/event0\n  name: \"gpio-keys\"\n    KEY_POWER\n"
    }
}
