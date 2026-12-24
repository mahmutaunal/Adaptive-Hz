package com.mahmutalperenunal.adaptivehz.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahmutalperenunal.adaptivehz.R
import com.mahmutalperenunal.adaptivehz.core.engine.model.DeviceVendor
import com.mahmutalperenunal.adaptivehz.core.engine.model.DeviceVendorDetector
import com.mahmutalperenunal.adaptivehz.core.shizuku.ShizukuAccessState
import com.mahmutalperenunal.adaptivehz.core.support.SupportTopic
import com.mahmutalperenunal.adaptivehz.core.system.CustomRateAvailability
import com.mahmutalperenunal.adaptivehz.core.system.CustomRefreshRateController
import com.mahmutalperenunal.adaptivehz.core.system.RefreshRateCapabilities
import com.mahmutalperenunal.adaptivehz.ui.support.rememberSupportMailer

/** Explains why no rate can be selected, or returns null while rates are selectable or unknown. */
@Composable
fun customRateUnavailableReason(capabilities: RefreshRateCapabilities): String? =
    when (capabilities.availability) {
        CustomRateAvailability.CHECKING, CustomRateAvailability.AVAILABLE -> null
        CustomRateAvailability.ONLY_STANDARD_RATES -> stringResource(
            R.string.custom_refresh_rate_only_standard,
            capabilities.supportedRates.joinToString(" / ")
        )
        CustomRateAvailability.UNSUPPORTED ->
            stringResource(R.string.custom_refresh_rate_unsupported)
    }

/** Opens a draft with every rate the display reports. */
@Composable
fun ReportRatesButton(modifier: Modifier = Modifier) {
    val writeMail = rememberSupportMailer()
    TextButton(
        onClick = { writeMail(SupportTopic.RATES) },
        modifier = modifier
    ) {
        Text(stringResource(R.string.support_report_rates))
    }
}

/** Shows whether custom rates are experimental here and why the selected one is not in effect. */
@Composable
fun CustomRateHints(
    selectedRate: Int?,
    experimental: Boolean,
    shizukuAccessState: ShizukuAccessState
) {
    if (experimental) {
        Text(
            text = stringResource(
                if (DeviceVendorDetector.detect() == DeviceVendor.XIAOMI) {
                    R.string.custom_refresh_rate_experimental
                } else {
                    R.string.custom_refresh_rate_experimental_device
                }
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    val unavailableRates by CustomRefreshRateController.unavailableRates.collectAsState()
    val reason = when {
        selectedRate == null -> null
        shizukuAccessState == ShizukuAccessState.NOT_RUNNING ->
            R.string.custom_refresh_rate_inactive_not_running
        shizukuAccessState == ShizukuAccessState.PERMISSION_REQUIRED ->
            R.string.custom_refresh_rate_inactive_permission
        selectedRate in unavailableRates -> R.string.custom_refresh_rate_inactive_rejected
        else -> null
    }
    if (reason != null && selectedRate != null) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
        ) {
            Text(
                text = stringResource(reason, selectedRate),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
        // The other reasons are steps for the user, not faults to report.
        if (reason == R.string.custom_refresh_rate_inactive_rejected) ReportRatesButton()
    }
}
