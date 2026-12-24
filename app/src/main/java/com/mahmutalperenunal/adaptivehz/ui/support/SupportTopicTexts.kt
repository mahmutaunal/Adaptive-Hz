package com.mahmutalperenunal.adaptivehz.ui.support

import androidx.annotation.StringRes
import com.mahmutalperenunal.adaptivehz.R
import com.mahmutalperenunal.adaptivehz.core.support.SupportTopic

internal data class SupportTopicTexts(
    @param:StringRes val title: Int,
    @param:StringRes val summary: Int,
    /** What the user completes in the mail. */
    @param:StringRes val draft: Int
)

internal val SupportTopic.texts: SupportTopicTexts
    get() = when (this) {
        SupportTopic.ERROR -> SupportTopicTexts(
            R.string.support_topic_error_title,
            R.string.support_topic_error_summary,
            R.string.support_topic_error_draft
        )
        SupportTopic.RATES -> SupportTopicTexts(
            R.string.support_topic_rates_title,
            R.string.support_topic_rates_summary,
            R.string.support_topic_rates_draft
        )
        SupportTopic.SWITCHING -> SupportTopicTexts(
            R.string.support_topic_switching_title,
            R.string.support_topic_switching_summary,
            R.string.support_topic_switching_draft
        )
        SupportTopic.SETUP -> SupportTopicTexts(
            R.string.support_topic_setup_title,
            R.string.support_topic_setup_summary,
            R.string.support_topic_setup_draft
        )
        SupportTopic.DEVICE_RESULT -> SupportTopicTexts(
            R.string.support_topic_device_title,
            R.string.support_topic_device_summary,
            R.string.support_topic_device_draft
        )
        SupportTopic.IDEA -> SupportTopicTexts(
            R.string.support_topic_idea_title,
            R.string.support_topic_idea_summary,
            R.string.support_topic_idea_draft
        )
        SupportTopic.TRANSLATION -> SupportTopicTexts(
            R.string.support_topic_translation_title,
            R.string.support_topic_translation_summary,
            R.string.support_topic_translation_draft
        )
        SupportTopic.OTHER -> SupportTopicTexts(
            R.string.support_topic_other_title,
            R.string.support_topic_other_summary,
            R.string.support_topic_other_draft
        )
    }
