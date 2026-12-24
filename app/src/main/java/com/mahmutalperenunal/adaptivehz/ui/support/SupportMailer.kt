package com.mahmutalperenunal.adaptivehz.ui.support

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import com.mahmutalperenunal.adaptivehz.R
import com.mahmutalperenunal.adaptivehz.core.support.SupportDraft
import com.mahmutalperenunal.adaptivehz.core.support.SupportDraftBuilder
import com.mahmutalperenunal.adaptivehz.core.support.SupportReportCollector
import com.mahmutalperenunal.adaptivehz.core.support.SupportTopic
import com.mahmutalperenunal.adaptivehz.core.telemetry.UsageReporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Returns an action that opens the mail app with a finished draft for a topic.
 *
 * The app itself never sends anything. Without a mail app, the draft can be copied instead.
 */
@Composable
fun rememberSupportMailer(): (SupportTopic) -> Unit {
    // The activity knows the language selected inside the app; the application context may not.
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var preparing by remember { mutableStateOf(false) }
    var draftWithoutMailApp by remember { mutableStateOf<SupportDraft?>(null) }

    draftWithoutMailApp?.let { draft ->
        NoMailAppDialog(
            draft = draft,
            onCopy = {
                copyDraft(context, draft)
                draftWithoutMailApp = null
            },
            onDismiss = { draftWithoutMailApp = null }
        )
    }

    return { topic ->
        if (!preparing) {
            preparing = true
            UsageReporter.supportTopicOpened(topic)
            scope.launch {
                try {
                    val draft = withContext(Dispatchers.IO) { prepareDraft(context, topic) }
                    if (!openMailApp(context, draft)) draftWithoutMailApp = draft
                } finally {
                    preparing = false
                }
            }
        }
    }
}

internal fun prepareDraft(context: Context, topic: SupportTopic): SupportDraft {
    val texts = topic.texts
    return SupportDraftBuilder.build(
        address = context.getString(R.string.settings_developer_email),
        topic = topic,
        topicTitle = context.getString(texts.title),
        phone = SupportReportCollector.phoneName(),
        userText = context.getString(texts.draft),
        reportNote = context.getString(R.string.support_report_note),
        report = SupportReportCollector.collect(context, topic.sections)
    )
}

/**
 * Mail apps differ in where they look for the text, so it is in the link and in the extras.
 */
internal fun mailIntent(draft: SupportDraft): Intent {
    val link = "mailto:${draft.address}" +
        "?subject=${Uri.encode(draft.subject)}" +
        "&body=${Uri.encode(draft.body.replace("\n", "\r\n"))}"
    return Intent(Intent.ACTION_SENDTO, link.toUri())
        .putExtra(Intent.EXTRA_SUBJECT, draft.subject)
        .putExtra(Intent.EXTRA_TEXT, draft.body)
}

private fun openMailApp(context: Context, draft: SupportDraft): Boolean = try {
    context.startActivity(mailIntent(draft))
    true
} catch (_: ActivityNotFoundException) {
    false
} catch (_: SecurityException) {
    false
}

private fun copyDraft(context: Context, draft: SupportDraft) {
    context.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(
        ClipData.newPlainText(draft.subject, "${draft.subject}\n\n${draft.body}")
    )
    Toast.makeText(context, R.string.support_draft_copied, Toast.LENGTH_SHORT).show()
}

@Composable
private fun NoMailAppDialog(
    draft: SupportDraft,
    onCopy: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.support_no_email_title)) },
        text = { Text(stringResource(R.string.support_no_email_message, draft.address)) },
        confirmButton = {
            TextButton(onClick = onCopy) { Text(stringResource(R.string.support_copy_draft)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) }
        }
    )
}

/** Offers to report the crash that ended the previous session. */
@Composable
fun CrashReportDialog(
    onSend: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.crash_report_title)) },
        text = { Text(stringResource(R.string.crash_report_message)) },
        confirmButton = {
            TextButton(onClick = onSend) { Text(stringResource(R.string.crash_report_send)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.crash_report_dismiss)) }
        }
    )
}
