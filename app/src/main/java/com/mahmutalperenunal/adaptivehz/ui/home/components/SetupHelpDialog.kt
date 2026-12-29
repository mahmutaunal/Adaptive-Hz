package com.mahmutalperenunal.adaptivehz.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mahmutalperenunal.adaptivehz.R

/** A required step that still keeps the setup from finishing. */
enum class MissingSetupStep { ACCESSIBILITY, PERMISSION, SHIZUKU }

internal fun missingSetupSteps(
    accessibilityEnabled: Boolean,
    permissionGranted: Boolean,
    shizukuRequired: Boolean,
    shizukuReady: Boolean
): List<MissingSetupStep> = buildList {
    if (!accessibilityEnabled) add(MissingSetupStep.ACCESSIBILITY)
    if (shizukuRequired && !shizukuReady) add(MissingSetupStep.SHIZUKU)
    if (!permissionGranted) add(MissingSetupStep.PERMISSION)
}

/**
 * The rate of a screen that has nothing to switch between, or null.
 *
 * A single rate above 60 Hz means that the phone hides its lower ones, as some Samsung phones do,
 * so the app can still work there.
 */
internal fun onlyLowRate(supportedRates: List<Int>): Int? =
    supportedRates.singleOrNull()?.takeIf { it <= 60 }

/** Names what is missing and how to solve it, before an email to the developer is written. */
@Composable
fun SetupHelpDialog(
    missingSteps: List<MissingSetupStep>,
    shizukuReady: Boolean,
    isXiaomiDevice: Boolean,
    supportedRates: List<Int>,
    onOpenGuide: () -> Unit,
    onWriteMail: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.setup_help_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (missingSteps.isEmpty()) {
                    Text(stringResource(R.string.setup_help_ready))
                }
                missingSteps.forEach { step ->
                    when (step) {
                        MissingSetupStep.ACCESSIBILITY -> HelpStep(
                            title = stringResource(R.string.setup_accessibility_title),
                            text = stringResource(R.string.setup_help_accessibility)
                        )
                        MissingSetupStep.SHIZUKU -> HelpStep(
                            title = stringResource(R.string.setup_shizuku_title),
                            text = stringResource(R.string.setup_help_shizuku)
                        )
                        MissingSetupStep.PERMISSION -> {
                            HelpStep(
                                title = stringResource(R.string.setup_adb_title),
                                text = stringResource(
                                    if (shizukuReady) {
                                        R.string.setup_help_permission_shizuku
                                    } else {
                                        R.string.setup_help_permission
                                    }
                                )
                            )
                            if (isXiaomiDevice) {
                                Text(stringResource(R.string.setup_xiaomi_usb_hint))
                            }
                        }
                    }
                }
                TextButton(onClick = onOpenGuide) {
                    Text(stringResource(R.string.setup_help_open_guide))
                }
                onlyLowRate(supportedRates)?.let { rate ->
                    Text(
                        text = stringResource(R.string.setup_help_single_rate, rate),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) }
        },
        dismissButton = {
            TextButton(onClick = onWriteMail) { Text(stringResource(R.string.setup_help_write)) }
        }
    )
}

@Composable
private fun HelpStep(title: String, text: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = title, fontWeight = FontWeight.SemiBold)
        Text(text = text)
    }
}
