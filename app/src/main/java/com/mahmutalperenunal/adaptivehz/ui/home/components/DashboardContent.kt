package com.mahmutalperenunal.adaptivehz.ui.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Factory
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mahmutalperenunal.adaptivehz.core.shizuku.ShizukuAccessState
import com.mahmutalperenunal.adaptivehz.core.system.RefreshRateCapabilities
import com.mahmutalperenunal.adaptivehz.ui.components.CustomRateHints
import com.mahmutalperenunal.adaptivehz.ui.components.ReportRatesButton
import com.mahmutalperenunal.adaptivehz.ui.components.customRateUnavailableReason
import com.mahmutalperenunal.adaptivehz.R
import com.mahmutalperenunal.adaptivehz.core.apps.InstalledAppInfo
import com.mahmutalperenunal.adaptivehz.core.engine.model.AppRefreshProfileMode
import com.mahmutalperenunal.adaptivehz.core.engine.model.AdaptiveHzMode
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Main dashboard content for current state, quick actions and per-app shortcuts.
 */
@Composable
fun DashboardComponent(
    appEnabled: Boolean,
    accessibilityWorking: Boolean,
    accessibilityBroken: Boolean,
    vendorLabel: String,
    currentMode: AdaptiveHzMode,
    currentModeLabel: String,
    targetLabel: String,
    interactionLabel: String,
    usagePermissionGranted: Boolean,
    onGrantUsageAccessClick: () -> Unit,
    recentApps: List<InstalledAppInfo>,
    onPerAppClick: () -> Unit,
    onAppProfileClick: (InstalledAppInfo) -> Unit,
    onAppEnabledChange: (Boolean) -> Unit,
    onAdaptiveClick: () -> Unit,
    onMinimumClick: () -> Unit,
    onMaximumClick: () -> Unit,
    refreshRateCapabilities: RefreshRateCapabilities,
    shizukuAccessState: ShizukuAccessState,
    shizukuRequired: Boolean,
    customMinimumRate: Int?,
    customMaximumRate: Int?,
    adaptiveTargetRate: Int?,
    adaptiveIdleRate: Int?,
    onCustomMinimumRateSelected: (Int?) -> Unit,
    onCustomMaximumRateSelected: (Int?) -> Unit,
    onAdaptiveTargetRateSelected: (Int?) -> Unit,
    onAdaptiveIdleRateSelected: (Int?) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = if (appEnabled) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = if (appEnabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Speed,
                            contentDescription = null,
                            tint = if (appEnabled) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .padding(start = 14.dp)
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (appEnabled) {
                            stringResource(id = R.string.adaptive_hz_enabled)
                        } else {
                            stringResource(id = R.string.settings_enable_adaptive_hz)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "$currentModeLabel · $targetLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (appEnabled) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                Switch(
                    checked = appEnabled,
                    onCheckedChange = onAppEnabledChange,
                    thumbContent = null,
                    colors = SwitchDefaults.colors()
                )
            }

            if (appEnabled) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusChip(
                        icon = Icons.Outlined.Bolt,
                        text = interactionLabel,
                        modifier = Modifier.weight(1f)
                    )
                    StatusChip(
                        icon = Icons.Outlined.Factory,
                        text = vendorLabel,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(id = R.string.status_mode),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ModeButton(
                text = stringResource(id = R.string.mode_adaptive),
                icon = Icons.Outlined.Speed,
                selected = currentMode == AdaptiveHzMode.ADAPTIVE,
                enabled = appEnabled && accessibilityWorking,
                onClick = onAdaptiveClick,
                modifier = Modifier.weight(1f)
            )
            ModeButton(
                text = stringResource(id = R.string.minimum),
                icon = Icons.Outlined.Eco,
                selected = currentMode == AdaptiveHzMode.FORCE_MIN,
                enabled = appEnabled,
                onClick = onMinimumClick,
                modifier = Modifier.weight(1f)
            )
            ModeButton(
                text = stringResource(id = R.string.maximum),
                icon = Icons.Outlined.Bolt,
                selected = currentMode == AdaptiveHzMode.FORCE_MAX,
                enabled = appEnabled,
                onClick = onMaximumClick,
                modifier = Modifier.weight(1f)
            )
        }

        if (accessibilityBroken) {
            Text(
                text = stringResource(id = R.string.accessibility_broken_adaptive_disabled),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (shizukuRequired && appEnabled && shizukuAccessState != ShizukuAccessState.READY) {
            Text(
                text = stringResource(id = R.string.shizuku_required_inactive),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        GlobalRefreshRateControls(
            currentMode = currentMode,
            controlsEnabled = appEnabled && currentMode != AdaptiveHzMode.OFF,
            capabilities = refreshRateCapabilities,
            shizukuAccessState = shizukuAccessState,
            customMinimumRate = customMinimumRate,
            customMaximumRate = customMaximumRate,
            adaptiveTargetRate = adaptiveTargetRate,
            adaptiveIdleRate = adaptiveIdleRate,
            onCustomMinimumRateSelected = onCustomMinimumRateSelected,
            onCustomMaximumRateSelected = onCustomMaximumRateSelected,
            onAdaptiveTargetRateSelected = onAdaptiveTargetRateSelected,
            onAdaptiveIdleRateSelected = onAdaptiveIdleRateSelected
        )

    }

    Spacer(modifier = Modifier.height(20.dp))

    // Shows recent app profiles when Usage Access is available.
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = if (appEnabled) {
                MaterialTheme.colorScheme.surfaceContainerLow
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.GridView,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .padding(start = 14.dp)
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.per_app_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = stringResource(id = R.string.per_app_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!usagePermissionGranted) {
                OutlinedButton(
                    onClick = onGrantUsageAccessClick,
                    enabled = appEnabled,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = stringResource(id = R.string.enable_recent_apps_access))
                }
            } else {
                if (recentApps.isEmpty()) {
                    Text(
                        text = stringResource(id = R.string.no_recent_apps_found),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    recentApps.forEach { app ->
                        DashboardAppProfileRow(
                            app = app,
                            enabled = appEnabled,
                            onClick = {
                                if (appEnabled) {
                                    onAppProfileClick(app)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // The full list does not depend on Usage Access.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .clickable(enabled = appEnabled, onClick = onPerAppClick)
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = R.string.view_all_apps),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (appEnabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun GlobalRefreshRateControls(
    currentMode: AdaptiveHzMode,
    controlsEnabled: Boolean,
    capabilities: RefreshRateCapabilities,
    shizukuAccessState: ShizukuAccessState,
    customMinimumRate: Int?,
    customMaximumRate: Int?,
    adaptiveTargetRate: Int?,
    adaptiveIdleRate: Int?,
    onCustomMinimumRateSelected: (Int?) -> Unit,
    onCustomMaximumRateSelected: (Int?) -> Unit,
    onAdaptiveTargetRateSelected: (Int?) -> Unit,
    onAdaptiveIdleRateSelected: (Int?) -> Unit
) {
    val supported = capabilities.customRateSelectionSupported
    val supportedRates = capabilities.supportedRates
    val unavailableReason = customRateUnavailableReason(capabilities)
    val cardEnabled = controlsEnabled && unavailableReason == null

    Spacer(modifier = Modifier.height(12.dp))
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (controlsEnabled) 1f else 0.6f),
        shape = MaterialTheme.shapes.extraLarge,
        color = if (cardEnabled) {
            MaterialTheme.colorScheme.surfaceContainerLow
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = if (cardEnabled) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = if (cardEnabled) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.custom_refresh_rate_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = unavailableReason
                            ?: stringResource(R.string.custom_refresh_rate_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            // Without anything to select, the card only explains why.
            if (unavailableReason != null) {
                ReportRatesButton()
                return@Column
            }

            if (supported) {
                CustomRateHints(
                    selectedRate = when (currentMode) {
                        AdaptiveHzMode.FORCE_MIN -> customMinimumRate
                        AdaptiveHzMode.FORCE_MAX -> customMaximumRate
                        AdaptiveHzMode.ADAPTIVE -> adaptiveTargetRate ?: adaptiveIdleRate
                        AdaptiveHzMode.OFF -> null
                    },
                    experimental = capabilities.customRateExperimental,
                    shizukuAccessState = shizukuAccessState
                )
            }

            when (currentMode) {
                AdaptiveHzMode.FORCE_MIN -> RefreshRatePickerRow(
                    label = stringResource(R.string.custom_refresh_rate_label),
                    value = customMinimumRate,
                    rates = supportedRates,
                    enabled = controlsEnabled && supported,
                    onSelected = onCustomMinimumRateSelected
                )
                AdaptiveHzMode.FORCE_MAX -> RefreshRatePickerRow(
                    label = stringResource(R.string.custom_refresh_rate_label),
                    value = customMaximumRate,
                    rates = supportedRates,
                    enabled = controlsEnabled && supported,
                    onSelected = onCustomMaximumRateSelected
                )
                AdaptiveHzMode.ADAPTIVE -> {
                    RefreshRatePickerRow(
                        label = stringResource(R.string.custom_adaptive_target_label),
                        value = adaptiveTargetRate,
                        rates = supportedRates,
                        enabled = controlsEnabled && supported,
                        onSelected = onAdaptiveTargetRateSelected
                    )
                    RefreshRatePickerRow(
                        label = stringResource(R.string.custom_adaptive_idle_label),
                        value = adaptiveIdleRate,
                        rates = supportedRates,
                        enabled = controlsEnabled && supported,
                        onSelected = onAdaptiveIdleRateSelected
                    )
                }
                AdaptiveHzMode.OFF -> RefreshRatePickerRow(
                    label = stringResource(R.string.custom_refresh_rate_label),
                    value = null,
                    rates = emptyList(),
                    enabled = false,
                    onSelected = {}
                )
            }
        }
    }
}

@Composable
private fun RefreshRatePickerRow(
    label: String,
    value: Int?,
    rates: List<Int>,
    enabled: Boolean,
    onSelected: (Int?) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { showDialog = true },
        shape = MaterialTheme.shapes.large,
        color = if (enabled) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value?.let { stringResource(R.string.custom_refresh_rate_hz, it) }
                        ?: stringResource(R.string.custom_refresh_rate_default),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (enabled) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Outlined.ExpandMore,
                contentDescription = null,
                tint = if (enabled) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            icon = { Icon(Icons.Outlined.Speed, contentDescription = null) },
            title = { Text(label) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (listOf<Int?>(null) + rates).forEach { rate ->
                        val selected = value == rate
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelected(rate)
                                    showDialog = false
                                },
                            shape = MaterialTheme.shapes.large,
                            color = if (selected) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selected, onClick = null)
                                Text(
                                    text = rate?.let {
                                        stringResource(R.string.custom_refresh_rate_hz, it)
                                    } ?: stringResource(R.string.custom_refresh_rate_default),
                                    modifier = Modifier.padding(start = 4.dp),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(stringResource(R.string.close))
                }
            }
        )
    }
}

@Composable
private fun StatusChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.42f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ModeButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .selectable(
                selected = selected,
                enabled = enabled,
                onClick = onClick
            ),
        shape = MaterialTheme.shapes.large,
        color = when {
            !enabled -> MaterialTheme.colorScheme.surfaceContainerLow
            selected -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.surfaceContainerHigh
        },
        contentColor = when {
            !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            selected -> MaterialTheme.colorScheme.onPrimary
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun DashboardAppProfileRow(
    app: InstalledAppInfo,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DashboardAppIconImage(
            packageName = app.packageName,
            modifier = Modifier.size(44.dp)
        )

        Column(
            modifier = Modifier
                .padding(start = 14.dp)
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = app.label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = app.packageName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        ModePill(
            text = profileModeLabel(app.profileMode),
            enabled = enabled,
            selected = app.profileMode != AppRefreshProfileMode.DEFAULT,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}



/**
 * Loads app icons off the main thread and falls back to a generic icon.
 */
@Composable
private fun DashboardAppIconImage(
    packageName: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current.applicationContext

    val iconBitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = packageName
    ) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.packageManager
                    .getApplicationIcon(packageName)
                    .toBitmap(width = 48, height = 48)
                    .asImageBitmap()
            }.getOrNull()
        }
    }

    if (iconBitmap != null) {
        Image(
            painter = BitmapPainter(iconBitmap!!),
            contentDescription = null,
            modifier = modifier
        )
    } else {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.Apps,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun ModePill(
    text: String,
    enabled: Boolean,
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = when {
            !enabled -> MaterialTheme.colorScheme.surfaceVariant
            selected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
            else -> MaterialTheme.colorScheme.surfaceContainerHigh
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = when {
                    !enabled -> MaterialTheme.colorScheme.onSurfaceVariant
                    selected -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1
            )
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = when {
                    !enabled -> MaterialTheme.colorScheme.onSurfaceVariant
                    selected -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}


/**
 * Maps stored profile modes to localized labels.
 */
@Composable
private fun profileModeLabel(mode: AppRefreshProfileMode): String {
    return when (mode) {
        AppRefreshProfileMode.DEFAULT -> stringResource(id = R.string.profile_mode_default)
        AppRefreshProfileMode.SYSTEM_CONTROLLED -> stringResource(id = R.string.profile_mode_respect)
        AppRefreshProfileMode.FORCE_MIN -> stringResource(id = R.string.profile_mode_minimum)
        AppRefreshProfileMode.FORCE_MAX -> stringResource(id = R.string.profile_mode_maximum)
    }
}
