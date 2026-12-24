package com.mahmutalperenunal.adaptivehz.ui.support

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.SyncProblem
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahmutalperenunal.adaptivehz.R
import com.mahmutalperenunal.adaptivehz.core.support.SupportTopic
import com.mahmutalperenunal.adaptivehz.ui.settings.components.SectionTitle
import com.mahmutalperenunal.adaptivehz.ui.settings.components.SettingsRow

/** Lists the reasons to write to the developer; each one opens a finished draft. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportScreen(onBack: () -> Unit) {
    val writeMail = rememberSupportMailer()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.support_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.support_intro),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = stringResource(R.string.support_privacy),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            SectionTitle(stringResource(R.string.support_section_problem))
            TopicRow(Icons.Outlined.BugReport, SupportTopic.ERROR, writeMail)
            TopicRow(Icons.Outlined.Speed, SupportTopic.RATES, writeMail)
            TopicRow(Icons.Outlined.SyncProblem, SupportTopic.SWITCHING, writeMail)
            TopicRow(Icons.AutoMirrored.Outlined.HelpOutline, SupportTopic.SETUP, writeMail)

            SectionTitle(stringResource(R.string.support_section_feedback))
            TopicRow(Icons.Outlined.PhoneAndroid, SupportTopic.DEVICE_RESULT, writeMail)
            TopicRow(Icons.Outlined.Lightbulb, SupportTopic.IDEA, writeMail)
            TopicRow(Icons.Outlined.Translate, SupportTopic.TRANSLATION, writeMail)
            TopicRow(Icons.Outlined.Email, SupportTopic.OTHER, writeMail)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun TopicRow(
    icon: ImageVector,
    topic: SupportTopic,
    writeMail: (SupportTopic) -> Unit
) {
    SettingsRow(
        leading = icon,
        title = stringResource(topic.texts.title),
        subtitle = stringResource(topic.texts.summary),
        onClick = { writeMail(topic) }
    )
}
