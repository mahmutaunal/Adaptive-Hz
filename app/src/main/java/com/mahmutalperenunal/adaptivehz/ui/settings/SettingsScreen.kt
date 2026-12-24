package com.mahmutalperenunal.adaptivehz.ui.settings

import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Accessibility
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.BatterySaver
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Scoreboard
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mahmutalperenunal.adaptivehz.BuildConfig
import com.mahmutalperenunal.adaptivehz.R
import com.mahmutalperenunal.adaptivehz.core.engine.AdaptiveHzRuntimeState
import com.mahmutalperenunal.adaptivehz.core.engine.model.DeviceVendor
import com.mahmutalperenunal.adaptivehz.core.engine.model.DeviceVendorDetector
import com.mahmutalperenunal.adaptivehz.core.prefs.AdaptiveHzPrefs
import com.mahmutalperenunal.adaptivehz.core.telemetry.UsageReporter
import com.mahmutalperenunal.adaptivehz.core.prefs.AdaptiveHzPrefs.getInteractionDropDelayMs
import com.mahmutalperenunal.adaptivehz.core.prefs.AppLanguage
import com.mahmutalperenunal.adaptivehz.core.prefs.AppThemeMode
import com.mahmutalperenunal.adaptivehz.core.shizuku.ShizukuAccess
import com.mahmutalperenunal.adaptivehz.core.shizuku.ShizukuAccessState
import com.mahmutalperenunal.adaptivehz.core.update.GitHubUpdateChecker
import com.mahmutalperenunal.adaptivehz.core.update.StableRelease
import com.mahmutalperenunal.adaptivehz.core.update.UpdateCheckResult
import com.mahmutalperenunal.adaptivehz.ui.components.UpdateAvailableDialog
import com.mahmutalperenunal.adaptivehz.ui.components.rememberShizukuAccessState
import com.mahmutalperenunal.adaptivehz.ui.settings.components.DialogOptionRow
import com.mahmutalperenunal.adaptivehz.ui.settings.components.LegalDialog
import com.mahmutalperenunal.adaptivehz.ui.settings.components.QuickAccessOptions
import com.mahmutalperenunal.adaptivehz.ui.settings.components.SectionTitle
import com.mahmutalperenunal.adaptivehz.ui.settings.components.SettingsHeroCard
import com.mahmutalperenunal.adaptivehz.ui.settings.components.SettingsRow
import com.mahmutalperenunal.adaptivehz.ui.settings.components.SettingsSliderRow
import com.mahmutalperenunal.adaptivehz.ui.settings.components.SettingsSwitchRow
import com.mahmutalperenunal.adaptivehz.ui.settings.components.UpdateCheckUiState
import com.mahmutalperenunal.adaptivehz.ui.settings.components.formatDropDelay
import com.mahmutalperenunal.adaptivehz.ui.settings.components.openPlayStoreApp
import com.mahmutalperenunal.adaptivehz.ui.settings.components.openUrl
import com.mahmutalperenunal.adaptivehz.ui.settings.components.shareText
import kotlinx.coroutines.launch

/**
 * Settings route for setup actions, diagnostics, support links and legal notices.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    accessibilityState: AdaptiveHzRuntimeState.AccessibilityState,
    adbGranted: Boolean,
    usageAccessGranted: Boolean,
    rootAvailable: Boolean,
    onOpenAccessibilitySettings: () -> Unit,
    onVerifyAdb: () -> Unit,
    onGrantWithRoot: () -> Unit,
    onOpenUsageAccessSettings: () -> Unit,
    keepAliveEnabled: Boolean,
    onKeepAliveChanged: (Boolean) -> Unit,
    batteryOptimizationsIgnored: Boolean,
    notificationsGranted: Boolean,
    onRequestIgnoreBatteryOptimizations: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenEventInspector: () -> Unit,
    onOpenSupport: () -> Unit,
    themeMode: AppThemeMode,
    onThemeModeChanged: (AppThemeMode) -> Unit,
    appLanguage: AppLanguage,
    onAppLanguageChanged: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
    appName: String? = null,
    appTagline: String? = null,
    developerName: String? = null,
    websiteUrl: String? = null,
    githubRepoUrl: String = "https://github.com/mahmutaunal/Adaptive-Hz",
    githubIssuesUrl: String = "https://github.com/mahmutaunal/Adaptive-Hz/issues",
    playStoreDeveloperUrl: String = "https://play.google.com/store/apps/dev?id=5245599652065968716",
) {
    val context = LocalContext.current
    val appContext = context.applicationContext

    val appNameText = appName ?: stringResource(R.string.settings_app_name)
    val appTaglineText = appTagline ?: stringResource(R.string.settings_app_tagline)
    val developerNameText = developerName ?: stringResource(R.string.settings_developer_name)
    val websiteUrlText = websiteUrl ?: stringResource(R.string.settings_website_url)

    val shareTitle = stringResource(R.string.settings_share_title, appNameText)
    val shareBody = stringResource(R.string.settings_share_text, appNameText, githubRepoUrl)

    val dialog = remember { mutableStateOf<LegalDialog?>(null) }
    val themeDialogOpen = remember { mutableStateOf(false) }
    val languageDialogOpen = remember { mutableStateOf(false) }
    val batterySaverOverrideDialogOpen = remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    var automaticUpdateChecks by remember {
        mutableStateOf(AdaptiveHzPrefs.isAutomaticUpdateCheckEnabled(appContext))
    }
    val usageReportingAvailable = remember { UsageReporter.isAvailable(appContext) }
    var usageReporting by remember {
        mutableStateOf(AdaptiveHzPrefs.isUsageReportingEnabled(appContext))
    }
    var updateCheckState by remember { mutableStateOf(UpdateCheckUiState.Idle) }
    var availableRelease by remember { mutableStateOf<StableRelease?>(null) }
    val shizukuAccessState = rememberShizukuAccessState()

    val scrollState = rememberScrollState()
    val topBarState = rememberTopAppBarState()

    val isXiaomiDevice = remember { DeviceVendorDetector.detect() == DeviceVendor.XIAOMI }
    var interactionDropDelayMs by remember { mutableLongStateOf(getInteractionDropDelayMs(appContext)) }
    var keepActiveDuringBatterySaver by remember {
        mutableStateOf(AdaptiveHzPrefs.shouldKeepActiveDuringBatterySaver(appContext))
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    scrolledContainerColor = MaterialTheme.colorScheme.surface
                ),
                scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(topBarState)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SettingsHeroCard(
                title = appNameText,
                subtitle = appTaglineText
            )

            SectionTitle(stringResource(R.string.quick_access_section))
            QuickAccessOptions(modifier = Modifier.fillMaxWidth())

            SectionTitle(stringResource(R.string.settings_section_updates))
            SettingsSwitchRow(
                leading = Icons.Outlined.SystemUpdate,
                title = stringResource(R.string.settings_item_automatic_update_checks),
                subtitle = stringResource(R.string.settings_value_automatic_update_checks_summary),
                checked = automaticUpdateChecks,
                onCheckedChange = { enabled ->
                    automaticUpdateChecks = enabled
                    AdaptiveHzPrefs.setAutomaticUpdateChecksEnabled(appContext, enabled)
                    updateCheckState = UpdateCheckUiState.Idle
                }
            )
            SettingsRow(
                leading = Icons.Outlined.Sync,
                title = stringResource(R.string.settings_item_check_for_updates),
                subtitle = when (updateCheckState) {
                    UpdateCheckUiState.Idle -> stringResource(R.string.settings_value_stable_updates_summary)
                    UpdateCheckUiState.Checking -> stringResource(R.string.update_checking)
                    UpdateCheckUiState.UpToDate -> stringResource(R.string.update_up_to_date)
                    UpdateCheckUiState.Failed -> stringResource(R.string.update_check_failed)
                    UpdateCheckUiState.InvalidResponse -> stringResource(R.string.update_invalid_release)
                },
                onClick = if (updateCheckState == UpdateCheckUiState.Checking) {
                    null
                } else {
                    {
                        updateCheckState = UpdateCheckUiState.Checking
                        coroutineScope.launch {
                            AdaptiveHzPrefs.markUpdateCheckAttempt(appContext)
                            when (val result = GitHubUpdateChecker.check()) {
                                is UpdateCheckResult.Available -> {
                                    updateCheckState = UpdateCheckUiState.Idle
                                    AdaptiveHzPrefs.markReleasePrompted(
                                        appContext,
                                        result.release.tagName
                                    )
                                    availableRelease = result.release
                                }

                                UpdateCheckResult.UpToDate -> {
                                    updateCheckState = UpdateCheckUiState.UpToDate
                                }

                                UpdateCheckResult.InvalidResponse -> {
                                    updateCheckState = UpdateCheckUiState.InvalidResponse
                                }

                                is UpdateCheckResult.Failed -> {
                                    updateCheckState = UpdateCheckUiState.Failed
                                }
                            }
                        }
                    }
                }
            )

            SectionTitle(stringResource(R.string.settings_section_behavior))

            SettingsRow(
                leading = Icons.Outlined.Accessibility,
                title = stringResource(R.string.setup_accessibility_title),
                subtitle = if (accessibilityState == AdaptiveHzRuntimeState.AccessibilityState.WORKING) {
                    stringResource(R.string.settings_accessibility_working_summary)
                } else {
                    stringResource(R.string.settings_accessibility_required_summary)
                },
                onClick = onOpenAccessibilitySettings
            )

            SettingsRow(
                leading = Icons.Outlined.Terminal,
                title = stringResource(R.string.setup_adb_title),
                subtitle = if (adbGranted) {
                    stringResource(R.string.settings_adb_granted_summary)
                } else if (rootAvailable) {
                    stringResource(R.string.settings_adb_or_root_summary)
                } else {
                    stringResource(R.string.settings_adb_required_summary)
                },
                onClick = onVerifyAdb
            )

            if (!adbGranted && rootAvailable) {
                SettingsRow(
                    leading = Icons.Outlined.AdminPanelSettings,
                    title = stringResource(R.string.setup_root_grant_button),
                    subtitle = stringResource(R.string.setup_root_detected_desc),
                    onClick = onGrantWithRoot
                )
            }

            SettingsRow(
                leading = Icons.Outlined.History,
                title = stringResource(R.string.setup_usage_access_title),
                subtitle = if (usageAccessGranted) {
                    stringResource(R.string.settings_usage_access_granted_summary)
                } else {
                    stringResource(R.string.settings_usage_access_recommended_summary)
                },
                onClick = onOpenUsageAccessSettings
            )

            SettingsRow(
                leading = Icons.Outlined.TouchApp,
                title = stringResource(R.string.setup_shizuku_title),
                subtitle = if (shizukuAccessState == ShizukuAccessState.READY) {
                    stringResource(R.string.settings_shizuku_ready_summary)
                } else if (DeviceVendorDetector.detect().requiresShizuku) {
                    stringResource(R.string.settings_shizuku_required_summary)
                } else {
                    stringResource(R.string.settings_shizuku_recommended_summary)
                },
                onClick = {
                    if (shizukuAccessState != ShizukuAccessState.PERMISSION_REQUIRED ||
                        !ShizukuAccess.requestPermission()) {
                        if (shizukuAccessState != ShizukuAccessState.READY) {
                            Toast.makeText(
                                appContext,
                                R.string.toast_shizuku_not_running,
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            )

            SettingsRow(
                leading = Icons.Outlined.BatterySaver,
                title = stringResource(R.string.settings_item_battery_optimization),
                subtitle = if (batteryOptimizationsIgnored) {
                    stringResource(R.string.settings_battery_optimizations_disabled_summary)
                } else {
                    stringResource(R.string.settings_battery_optimization_recommended_summary)
                },
                onClick = onRequestIgnoreBatteryOptimizations
            )

            if (Build.VERSION.SDK_INT >= 33) {
                SettingsRow(
                    leading = Icons.Outlined.Notifications,
                    title = stringResource(R.string.settings_item_notification_permission),
                    subtitle = if (notificationsGranted) {
                        stringResource(R.string.settings_notifications_enabled_summary)
                    } else {
                        stringResource(R.string.settings_notifications_required_summary)
                    },
                    onClick = onRequestNotificationPermission
                )
            }

            SettingsSwitchRow(
                leading = Icons.Outlined.Sync,
                title = stringResource(R.string.settings_item_stability_mode),
                subtitle = stringResource(R.string.settings_value_stability_mode_summary),
                checked = keepAliveEnabled,
                onCheckedChange = { next ->
                    // Stability mode requires foreground notifications on Android 13+.
                    if (
                        next &&
                        Build.VERSION.SDK_INT >= 33 &&
                        !notificationsGranted
                    ) {
                        Toast.makeText(
                            appContext,
                            R.string.settings_toast_notification_required_for_stability,
                            Toast.LENGTH_LONG
                        ).show()

                        onRequestNotificationPermission()
                    } else {
                        onKeepAliveChanged(next)
                    }
                }
            )

            if (isXiaomiDevice) {
                SettingsRow(
                    leading = Icons.Outlined.BatterySaver,
                    title = stringResource(R.string.xiaomi_stability_title),
                    subtitle = stringResource(R.string.xiaomi_stability_settings_summary),
                    subtitleMaxLines = 6,
                    trailing = Icons.AutoMirrored.Outlined.OpenInNew,
                    onClick = onRequestIgnoreBatteryOptimizations
                )
            }

            SettingsSwitchRow(
                leading = Icons.Outlined.BatterySaver,
                title = stringResource(R.string.settings_item_keep_active_during_battery_saver),
                subtitle = stringResource(R.string.settings_value_keep_active_during_battery_saver_summary),
                checked = keepActiveDuringBatterySaver,
                onCheckedChange = { next ->
                    if (next) {
                        batterySaverOverrideDialogOpen.value = true
                    } else {
                        keepActiveDuringBatterySaver = false
                        AdaptiveHzPrefs.setKeepActiveDuringBatterySaver(
                            context = appContext,
                            enabled = false
                        )
                    }
                }
            )

            SettingsSliderRow(
                leading = Icons.Outlined.Speed,
                title = stringResource(R.string.settings_item_drop_delay),
                subtitle = stringResource(
                    R.string.settings_value_drop_delay_summary,
                    formatDropDelay(interactionDropDelayMs)
                ),
                options = AdaptiveHzPrefs.INTERACTION_DROP_DELAY_OPTIONS_MS,
                selectedValue = interactionDropDelayMs,
                onValueSelected = { delay ->
                    interactionDropDelayMs = delay
                    AdaptiveHzPrefs.setInteractionDropDelayMs(appContext, delay)
                }
            )

            SectionTitle(stringResource(R.string.settings_section_appearance))
            SettingsRow(
                leading = Icons.Outlined.DarkMode,
                title = stringResource(R.string.settings_item_theme),
                subtitle = when (themeMode) {
                    AppThemeMode.SYSTEM -> stringResource(R.string.settings_value_theme_system)
                    AppThemeMode.LIGHT -> stringResource(R.string.settings_value_theme_light)
                    AppThemeMode.DARK -> stringResource(R.string.settings_value_theme_dark)
                },
                onClick = { themeDialogOpen.value = true }
            )

            SettingsRow(
                leading = Icons.Outlined.Language,
                title = stringResource(R.string.settings_item_language),
                subtitle = when (appLanguage) {
                    AppLanguage.SYSTEM -> stringResource(R.string.settings_value_language_system)
                    AppLanguage.EN -> stringResource(R.string.settings_value_language_english)
                    AppLanguage.TR -> stringResource(R.string.settings_value_language_turkish)
                    AppLanguage.ES -> stringResource(R.string.settings_value_language_spanish)
                    AppLanguage.PT_BR -> stringResource(R.string.settings_value_language_portuguese_brazil)
                },
                onClick = { languageDialogOpen.value = true }
            )

            // Builds without a Firebase project send nothing, so there is nothing to turn off.
            if (usageReportingAvailable) {
                SectionTitle(stringResource(R.string.usage_reporting_section))
                SettingsSwitchRow(
                    leading = Icons.Outlined.Insights,
                    title = stringResource(R.string.usage_reporting_title),
                    subtitle = stringResource(R.string.usage_reporting_summary),
                    checked = usageReporting,
                    onCheckedChange = { enabled ->
                        usageReporting = enabled
                        UsageReporter.setEnabled(appContext, enabled)
                    }
                )
            }

            SectionTitle(stringResource(R.string.support_section))
            SettingsRow(
                leading = Icons.Outlined.Email,
                title = stringResource(R.string.support_title),
                subtitle = stringResource(R.string.support_summary),
                onClick = onOpenSupport
            )

            SectionTitle(stringResource(R.string.settings_section_debug))
            SettingsRow(
                leading = Icons.Outlined.BugReport,
                title = stringResource(R.string.diagnostics_title),
                subtitle = stringResource(R.string.settings_diagnostics_summary),
                onClick = onOpenDiagnostics
            )
            SettingsRow(
                leading = Icons.Outlined.BugReport,
                title = stringResource(R.string.accessibility_event_inspector_title),
                subtitle = stringResource(R.string.settings_event_inspector_summary),
                onClick = onOpenEventInspector
            )

            SectionTitle(stringResource(R.string.settings_section_about))
            SettingsRow(
                leading = Icons.Outlined.Info,
                title = stringResource(R.string.settings_item_version),
                subtitle = BuildConfig.VERSION_NAME,
                onClick = null
            )
            SettingsRow(
                leading = Icons.Outlined.Language,
                title = stringResource(R.string.settings_item_repository),
                subtitle = githubRepoUrl,
                subtitleMaxLines = 1,
                trailing = Icons.AutoMirrored.Outlined.OpenInNew,
                onClick = { openUrl(context, githubRepoUrl) }
            )

            SectionTitle(stringResource(R.string.settings_section_other_apps))
            SettingsRow(
                leading = Icons.Outlined.Password,
                title = stringResource(R.string.other_app_password_book_title),
                subtitle = stringResource(R.string.other_app_password_book_summary),
                trailing = Icons.AutoMirrored.Outlined.OpenInNew,
                onClick = {
                    openPlayStoreApp(context, "com.mahmutalperenunal.passwordsbook")
                }
            )
            SettingsRow(
                leading = Icons.Outlined.QrCode2,
                title = stringResource(R.string.other_app_kodex_title),
                subtitle = stringResource(R.string.other_app_kodex_summary),
                trailing = Icons.AutoMirrored.Outlined.OpenInNew,
                onClick = {
                    openPlayStoreApp(context, "com.mahmutalperenunal.kodex")
                }
            )
            SettingsRow(
                leading = Icons.Outlined.Scoreboard,
                title = stringResource(R.string.other_app_score_book_title),
                subtitle = stringResource(R.string.other_app_score_book_summary),
                trailing = Icons.AutoMirrored.Outlined.OpenInNew,
                onClick = {
                    openPlayStoreApp(context, "com.mahmutalperenunal.skordefteri")
                }
            )
            SettingsRow(
                leading = Icons.Outlined.Storefront,
                title = stringResource(R.string.settings_item_all_apps),
                subtitle = "$developerNameText · ${stringResource(R.string.settings_value_other_apps)}",
                trailing = Icons.AutoMirrored.Outlined.OpenInNew,
                onClick = { openUrl(context, playStoreDeveloperUrl) }
            )

            SectionTitle(stringResource(R.string.settings_section_developer))
            SettingsRow(
                leading = Icons.Outlined.Language,
                title = stringResource(R.string.settings_item_website),
                subtitle = websiteUrlText,
                trailing = Icons.AutoMirrored.Outlined.OpenInNew,
                onClick = { openUrl(context, websiteUrlText) }
            )

            SectionTitle(stringResource(R.string.settings_section_support))
            SettingsRow(
                leading = Icons.Outlined.FavoriteBorder,
                title = stringResource(R.string.settings_item_star_github),
                subtitle = stringResource(R.string.settings_value_star_github),
                trailing = Icons.AutoMirrored.Outlined.OpenInNew,
                onClick = { openUrl(context, githubRepoUrl) }
            )
            SettingsRow(
                leading = Icons.Outlined.BugReport,
                title = stringResource(R.string.settings_item_report_issue),
                subtitle = stringResource(R.string.settings_value_github_issues),
                trailing = Icons.AutoMirrored.Outlined.OpenInNew,
                onClick = { openUrl(context, githubIssuesUrl) }
            )
            SettingsRow(
                leading = Icons.Outlined.Share,
                title = stringResource(R.string.settings_item_share_app),
                subtitle = stringResource(R.string.settings_value_send_github_link),
                trailing = Icons.AutoMirrored.Outlined.OpenInNew,
                onClick = {
                    shareText(
                        context,
                        title = shareTitle,
                        text = shareBody
                    )
                }
            )

            SectionTitle(stringResource(R.string.settings_section_legal))
            SettingsRow(
                leading = Icons.Outlined.PrivacyTip,
                title = stringResource(R.string.settings_item_privacy_policy),
                subtitle = stringResource(R.string.settings_value_privacy_short),
                onClick = { dialog.value = LegalDialog.PrivacyPolicy }
            )
            SettingsRow(
                leading = Icons.Outlined.Description,
                title = stringResource(R.string.settings_item_open_source_notices),
                subtitle = stringResource(R.string.settings_value_third_party_licenses),
                onClick = { dialog.value = LegalDialog.OpenSourceNotices }
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
    }

    val d = dialog.value
    if (d != null) {
        AlertDialog(
            onDismissRequest = { dialog.value = null },
            confirmButton = {
                Text(
                    text = stringResource(R.string.action_close),
                    modifier = Modifier
                        .padding(PaddingValues(12.dp))
                        .clickable { dialog.value = null },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                )
            },
            dismissButton = {
                Text(
                    text = stringResource(R.string.settings_action_view_on_github),
                    modifier = Modifier
                        .padding(PaddingValues(12.dp))
                        .clickable {
                            dialog.value = null
                            openUrl(context, githubRepoUrl)
                        },
                    style = MaterialTheme.typography.labelLarge
                )
            },
            title = { Text(text = stringResource(d.titleRes)) },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = stringResource(d.bodyRes),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        )
    }

    if (themeDialogOpen.value) {
        AlertDialog(
            onDismissRequest = { themeDialogOpen.value = false },
            confirmButton = {},
            title = { Text(stringResource(R.string.settings_dialog_theme_title)) },
            text = {
                Column {
                    DialogOptionRow(
                        text = stringResource(R.string.settings_value_theme_system),
                        selected = themeMode == AppThemeMode.SYSTEM,
                        onClick = {
                            onThemeModeChanged(AppThemeMode.SYSTEM)
                            themeDialogOpen.value = false
                        }
                    )
                    DialogOptionRow(
                        text = stringResource(R.string.settings_value_theme_light),
                        selected = themeMode == AppThemeMode.LIGHT,
                        onClick = {
                            onThemeModeChanged(AppThemeMode.LIGHT)
                            themeDialogOpen.value = false
                        }
                    )
                    DialogOptionRow(
                        text = stringResource(R.string.settings_value_theme_dark),
                        selected = themeMode == AppThemeMode.DARK,
                        onClick = {
                            onThemeModeChanged(AppThemeMode.DARK)
                            themeDialogOpen.value = false
                        }
                    )
                }
            }
        )
    }

    if (languageDialogOpen.value) {
        AlertDialog(
            onDismissRequest = { languageDialogOpen.value = false },
            confirmButton = {},
            title = { Text(stringResource(R.string.settings_dialog_language_title)) },
            text = {
                Column {
                    DialogOptionRow(
                        text = stringResource(R.string.settings_value_language_system),
                        selected = appLanguage == AppLanguage.SYSTEM,
                        onClick = {
                            onAppLanguageChanged(AppLanguage.SYSTEM)
                            languageDialogOpen.value = false
                        }
                    )
                    DialogOptionRow(
                        text = stringResource(R.string.settings_value_language_english),
                        selected = appLanguage == AppLanguage.EN,
                        onClick = {
                            onAppLanguageChanged(AppLanguage.EN)
                            languageDialogOpen.value = false
                        }
                    )
                    DialogOptionRow(
                        text = stringResource(R.string.settings_value_language_turkish),
                        selected = appLanguage == AppLanguage.TR,
                        onClick = {
                            onAppLanguageChanged(AppLanguage.TR)
                            languageDialogOpen.value = false
                        }
                    )
                    DialogOptionRow(
                        text = stringResource(R.string.settings_value_language_spanish),
                        selected = appLanguage == AppLanguage.ES,
                        onClick = {
                            onAppLanguageChanged(AppLanguage.ES)
                            languageDialogOpen.value = false
                        }
                    )
                    DialogOptionRow(
                        text = stringResource(R.string.settings_value_language_portuguese_brazil),
                        selected = appLanguage == AppLanguage.PT_BR,
                        onClick = {
                            onAppLanguageChanged(AppLanguage.PT_BR)
                            languageDialogOpen.value = false
                        }
                    )
                }
            }
        )
    }

    availableRelease?.let { release ->
        UpdateAvailableDialog(
            release = release,
            onViewRelease = {
                openUrl(context, release.htmlUrl)
                availableRelease = null
            },
            onDismiss = { availableRelease = null }
        )
    }

    if (batterySaverOverrideDialogOpen.value) {
        AlertDialog(
            onDismissRequest = {
                batterySaverOverrideDialogOpen.value = false
            },
            confirmButton = {
                Text(
                    text = stringResource(R.string.action_enable),
                    modifier = Modifier
                        .padding(PaddingValues(12.dp))
                        .clickable {
                            batterySaverOverrideDialogOpen.value = false
                            keepActiveDuringBatterySaver = true
                            AdaptiveHzPrefs.setKeepActiveDuringBatterySaver(
                                context = appContext,
                                enabled = true
                            )
                        },
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.SemiBold
                    )
                )
            },
            dismissButton = {
                Text(
                    text = stringResource(R.string.action_cancel),
                    modifier = Modifier
                        .padding(PaddingValues(12.dp))
                        .clickable {
                            batterySaverOverrideDialogOpen.value = false
                        },
                    style = MaterialTheme.typography.labelLarge
                )
            },
            title = {
                Text(
                    text = stringResource(
                        R.string.settings_dialog_battery_saver_override_title
                    )
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.settings_dialog_battery_saver_override_body
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        )
    }
}
