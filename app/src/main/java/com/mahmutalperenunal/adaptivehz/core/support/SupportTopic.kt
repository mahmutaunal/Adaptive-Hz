package com.mahmutalperenunal.adaptivehz.core.support

/** Parts of the technical report. Each topic includes only what helps to answer it. */
enum class ReportSection(val title: String) {
    APP("App"),
    PHONE("Phone"),
    DISPLAY("Display"),
    SETTINGS("Refresh-rate settings"),
    SETUP("Setup"),
    ENGINE("Engine"),
    STOPS("Recent stops of the app"),
    CRASH("Last crash")
}

/**
 * Reasons to write to the developer.
 *
 * The name is part of the subject in every language, so that mails can be sorted by topic.
 */
enum class SupportTopic(val sections: Set<ReportSection>) {
    ERROR(ReportSection.entries.toSet()),
    RATES(
        setOf(
            ReportSection.APP,
            ReportSection.PHONE,
            ReportSection.DISPLAY,
            ReportSection.SETTINGS,
            ReportSection.SETUP,
            ReportSection.ENGINE
        )
    ),
    SWITCHING(ReportSection.entries.toSet() - ReportSection.CRASH),
    SETUP(
        setOf(
            ReportSection.APP,
            ReportSection.PHONE,
            ReportSection.DISPLAY,
            ReportSection.SETUP
        )
    ),
    DEVICE_RESULT(
        setOf(
            ReportSection.APP,
            ReportSection.PHONE,
            ReportSection.DISPLAY,
            ReportSection.SETTINGS,
            ReportSection.SETUP,
            ReportSection.ENGINE
        )
    ),
    IDEA(setOf(ReportSection.APP)),
    TRANSLATION(setOf(ReportSection.APP)),
    OTHER(setOf(ReportSection.APP));

    /** Test results are a list to complete in the mail; everything else needs the user's words. */
    val requiresDescription: Boolean get() = this != DEVICE_RESULT
}
