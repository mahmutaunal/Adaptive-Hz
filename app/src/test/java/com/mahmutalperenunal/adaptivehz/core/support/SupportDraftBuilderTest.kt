package com.mahmutalperenunal.adaptivehz.core.support

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SupportDraftBuilderTest {

    @Test
    fun `puts the text of the user above the technical part`() {
        val draft = draft(SupportReport(mapOf(ReportSection.APP to listOf("Version: 1"))))

        assertEquals("Adaptive Hz [RATES] Hızlar eksik (Phone 1)", draft.subject)
        assertEquals(
            "Merhaba,\n\n\n--------------------\nNot\n\n[App]\nVersion: 1",
            draft.body
        )
    }

    @Test
    fun `keeps the order of the sections and leaves out empty ones`() {
        val report = SupportReport(
            linkedMapOf(
                ReportSection.CRASH to emptyList(),
                ReportSection.PHONE to listOf("b"),
                ReportSection.APP to listOf("a")
            )
        )

        assertEquals("[App]\na\n\n[Phone]\nb", report.format())
    }

    @Test
    fun `cuts a report that mail apps could refuse`() {
        val draft = draft(SupportReport(mapOf(ReportSection.CRASH to listOf("x".repeat(50_000)))))

        assertTrue(draft.body.length < SupportDraftBuilder.MAX_REPORT_LENGTH + 200)
        assertTrue(draft.body.endsWith("(shortened)"))
    }

    @Test
    fun `ideas and translations carry no details about the phone`() {
        listOf(SupportTopic.IDEA, SupportTopic.TRANSLATION, SupportTopic.OTHER).forEach { topic ->
            assertEquals(setOf(ReportSection.APP), topic.sections)
        }
        assertFalse(ReportSection.CRASH in SupportTopic.RATES.sections)
        assertTrue(ReportSection.CRASH in SupportTopic.ERROR.sections)
    }

    private fun draft(report: SupportReport) = SupportDraftBuilder.build(
        address = "a@example.com",
        topic = SupportTopic.RATES,
        topicTitle = "Hızlar eksik",
        phone = "Phone 1",
        userText = "Merhaba,\n\n",
        reportNote = "Not",
        report = report
    )
}
