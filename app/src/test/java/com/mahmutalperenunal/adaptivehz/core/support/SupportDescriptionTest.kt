package com.mahmutalperenunal.adaptivehz.core.support

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SupportDescriptionTest {

    @Test
    fun `asks the questions and leaves them out of the mail`() {
        val template = SupportTemplate("Hello,\n\nI have a problem.\n\nWhat happened:\n\n\nWhere:\n")

        assertEquals(listOf("What happened", "Where"), template.questions)
        assertEquals("Hello,\n\nI have a problem.\n\nIt stays at 60 Hz", template.fill(" It stays at 60 Hz\n"))
    }

    @Test
    fun `works for a draft that is only a greeting, also one with a colon`() {
        val template = SupportTemplate("Hola:\n\n")

        assertEquals(emptyList<String>(), template.questions)
        assertEquals("Hola:\n\nTexto", template.fill("Texto"))
    }

    @Test
    fun `refuses an empty description and accepts a short one`() {
        listOf("", "   \n ", "help", "..............").forEach {
            assertFalse(it, SupportDescription.isSufficient(it))
        }
        assertTrue(SupportDescription.isSufficient("Stays at 60 Hz"))
        assertTrue(SupportDescription.isSufficient("Hız hiç değişmiyor"))
    }

    @Test
    fun `only the list of test results opens without a description`() {
        assertEquals(
            listOf(SupportTopic.DEVICE_RESULT),
            SupportTopic.entries.filterNot { it.requiresDescription }
        )
    }
}
