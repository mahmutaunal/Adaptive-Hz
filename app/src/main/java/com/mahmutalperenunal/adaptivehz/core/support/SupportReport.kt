package com.mahmutalperenunal.adaptivehz.core.support

/**
 * Technical part of a mail or a copied report.
 *
 * It is always in English, whatever language the app uses: reports from different phones can then
 * be compared line by line.
 */
class SupportReport(private val sections: Map<ReportSection, List<String>>) {

    fun format(): String = ReportSection.entries
        .mapNotNull { section ->
            sections[section]
                ?.takeIf { it.isNotEmpty() }
                ?.let { lines -> "[${section.title}]\n${lines.joinToString("\n")}" }
        }
        .joinToString("\n\n")
}

/** A mail that is ready to be opened in the user's mail app. */
data class SupportDraft(
    val address: String,
    val subject: String,
    val body: String
)

object SupportDraftBuilder {

    /** Mail apps receive the draft inside a link, and some of them cut very long ones. */
    internal const val MAX_REPORT_LENGTH = 9_000

    private const val SEPARATOR = "--------------------"

    /**
     * @param topicTitle and the other texts come in the language of the user.
     * @param userText the part that the user completes, placed above the technical part.
     */
    fun build(
        address: String,
        topic: SupportTopic,
        topicTitle: String,
        phone: String,
        userText: String,
        reportNote: String,
        report: SupportReport
    ): SupportDraft {
        val formatted = report.format()
        val technicalPart = if (formatted.length > MAX_REPORT_LENGTH) {
            formatted.take(MAX_REPORT_LENGTH) + "\n(shortened)"
        } else {
            formatted
        }
        return SupportDraft(
            address = address,
            subject = "Adaptive Hz [${topic.name}] $topicTitle ($phone)",
            body = listOf(userText.trimEnd() + "\n\n", SEPARATOR, reportNote, "", technicalPart)
                .joinToString("\n")
        )
    }
}
