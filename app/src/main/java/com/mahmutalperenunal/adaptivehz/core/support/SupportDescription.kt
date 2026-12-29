package com.mahmutalperenunal.adaptivehz.core.support

/**
 * A translated draft, split into the text that stays in the mail and the questions that the app
 * asks before the mail opens. Questions are the lines that end with a colon.
 */
class SupportTemplate(draft: String) {
    private val lines = draft.lines().map(String::trim).filter(String::isNotEmpty)
    private val greeting = lines.firstOrNull().orEmpty()

    val questions: List<String> =
        lines.drop(1).filter { it.endsWith(':') }.map { it.dropLast(1).trimEnd() }

    /** The part of the mail above the technical details. */
    fun fill(description: String): String =
        (listOf(greeting) + lines.drop(1).filterNot { it.endsWith(':') } + description.trim())
            .joinToString("\n\n")
}

object SupportDescription {
    const val MAX_LENGTH = 2_000
    private const val MIN_CHARACTERS = 10

    private val addressOrLink = Regex("""\S+@\S+|(?:https?://|www\.)\S+""", RegexOption.IGNORE_CASE)

    /**
     * Keeps empty mails out, and still accepts a short answer such as "stays at 60 Hz". Addresses
     * and links do not count, because they do not describe a problem.
     */
    fun isSufficient(text: String): Boolean =
        text.replace(addressOrLink, " ").count(Char::isLetterOrDigit) >= MIN_CHARACTERS
}
