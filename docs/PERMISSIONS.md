# Permissions and Privileged Access

This document explains why Adaptive Hz requests each Android permission or special-access capability. It should be reviewed whenever the manifest or privileged code changes.

## `android.permission.WRITE_SECURE_SETTINGS`

**Purpose:** Writes supported refresh-rate related values through Android settings providers.

**Grant model:** This is a protected permission and is not granted through a normal runtime dialog. It can be granted in three ways:

- **ADB:** The user runs the command below on a computer.
- **Shizuku:** When Shizuku is running and the user has given Adaptive Hz access to it, the setup shows **Grant with Shizuku**. A tap starts a short-lived helper (`PermissionGrantUserService`) through Shizuku. It runs the same `pm grant` command for the current Android user and then ends. No computer is needed. The first version with this path is the one after 2.5.0 beta.
- **Root:** On rooted devices, Adaptive Hz can optionally ask the local root manager to execute the same command.

The permission stays granted when Shizuku stops or its access is revoked. Use the command below to revoke it.

**Risk:** The permission can modify protected device settings. A coding error or unsupported OEM key could produce undesirable display behavior.

**Keys written through this permission:** `refresh_rate_mode` on Samsung and unrecognized vendors, and `user_refresh_rate` or `miui_refresh_rate` on Xiaomi. **Keep Adaptive Hz active during Battery Saver** writes no other keys. Versions up to 2.5.0 beta also wrote `min_refresh_rate` and `peak_refresh_rate` in that case, which had no effect. The app removes these two values when it finds them in the secure settings exactly as those versions left them.

**Mitigation:** Writes should be limited to known refresh-rate keys, validated, logged without private content, and restored to system-controlled behavior where appropriate.

Grant:

```bash
adb shell pm grant com.mahmutalperenunal.adaptivehz android.permission.WRITE_SECURE_SETTINGS
```

Revoke:

```bash
adb shell pm revoke com.mahmutalperenunal.adaptivehz android.permission.WRITE_SECURE_SETTINGS
```

## `android.permission.INTERNET`

**Purpose:** Sends crash reports and usage statistics to Google Firebase, and checks the GitHub Releases API for a new stable release.

**Behavior:** Crash reports and usage statistics are on in official releases and can be turned off in Settings. Builds without `google-services.json` do not send them. Automatic update checks are off until the user turns them on and run at most once every 24 hours. A manual check is available in Settings. Nothing is downloaded or installed.

**Data involved:** The [privacy policy](../PRIVACY.md#crash-reports-and-usage-statistics) lists what is sent to Firebase. `UsageReporter.kt` is the only place that adds events. The update request carries the installed app version. GitHub sees normal network metadata such as the IP address.

**Mitigation:** Do not add another network request without prior discussion and an update to `PRIVACY.md`.

## Accessibility Service

**Purpose:** Receives interaction and window/event metadata used to decide when to switch refresh rates.

**Declared capability:** The service subscribes to all Accessibility event types and declares that it can retrieve window content. The current implementation is expected to use event metadata rather than collecting text or node content.

**Risk:** Accessibility is a highly sensitive capability because Android may expose on-screen context to enabled services.

**Mitigation:** Do not read or persist text, password fields, notification/message content, screenshots, or Accessibility node trees unless a future feature is explicitly reviewed, documented, and consented to. Keep diagnostics limited to necessary metadata.

## `android.permission.QUERY_ALL_PACKAGES`

**Purpose:** Lists installed applications for per-app refresh profiles and related UI.

**Data involved:** Package name, user-visible label, system-app status, and update timestamp.

**Risk:** An installed-app list can reveal sensitive user interests or affiliations.

**Mitigation:** Process locally, store only configured package identifiers when needed, and never transmit package names. Usage statistics contain only the number of apps with a profile.

## `android.permission.PACKAGE_USAGE_STATS`

**Purpose:** Reads recent usage metadata to show recently used apps and support app-aware controls.

**Grant model:** The user enables Usage Access in system settings.

**Data involved:** Package name, last-used time, and foreground-duration metadata exposed by Android.

**Mitigation:** Use only for user-facing local functionality and degrade gracefully when access is denied.

## Shizuku permission

**Permission:** `moe.shizuku.manager.permission.API_V23`

**Purpose:** Grants `WRITE_SECURE_SETTINGS` during the setup when the user taps **Grant with Shizuku**, and enables optional advanced local input detection. On compatible Samsung firmware it also owns session-scoped DisplayManager min/max tokens used for custom refresh-rate values. On HyperOS 3 it owns a guarded, reversible lease for the runtime-verified `user_refresh_rate` or `miui_refresh_rate` secure setting. On LineageOS-based ROMs, Pixel, Nothing OS and Lenovo ZUI it writes `min_refresh_rate` and `peak_refresh_rate` (and `key_all_rates` on Lenovo) for every mode, because Android rejects these keys from normal apps. On unrecognized vendors it writes the two Android limits in addition to the vendor setting. The generic settings bridge also restores snapshots left by older Adaptive Hz versions.

**Input data:** The user service runs `getevent` on the touchscreen device, or on every touchscreen of a foldable. It reports only touch start, movement, and end to the app. Coordinates are not kept.

**Risk:** Shizuku can expose elevated Android APIs depending on how its service is started.

**Mitigation:** Request access only after an explicit user action, present it as required only on devices where no mode can work without it and as recommended elsewhere, allow the user to continue without it once set up, accept only verified custom transports, bind custom sessions to the UserService/client-Binder lifetime, and ensure the Samsung and Xiaomi modes still work without Shizuku. HyperOS writes are restricted to two exact secure keys, snapshot the previous value before mutation, require a real physical-mode transition, stop retrying a rate the phone does not accept, and restore on every exit path. Display limits are restricted to three exact system keys and numeric values. Their previous values are stored before the first write and restored on Off, app exit, Shizuku stop and device shutdown. Samsung and Xiaomi never use them for custom selections. The setup helper is separate from the input service. Its package name and permission are fixed in the code, so a caller cannot choose another app or permission. The command has a timeout, its output is capped, and only Android's own permission state counts as success.

## Root access

Root is not an Android manifest permission. Adaptive Hz attempts a local `su` command only when the user chooses the root-assisted `WRITE_SECURE_SETTINGS` setup path, or when a legacy min/peak snapshot must be restored and ordinary transports are unavailable.

**Current intended commands:** Grant this package `WRITE_SECURE_SETTINGS`, or restore/delete one of the two allowlisted min/peak values captured by a pre-token Adaptive Hz version. Root is not a fallback for applying new custom selections.

**Mitigation:** Avoid concatenating untrusted input into shell commands, use a timeout, cap captured output, and do not treat root presence as user consent.

## `android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`

**Purpose:** Opens Android's exemption flow for users who choose Stability Mode on devices that aggressively stop background services.

**Risk:** Exempt applications may consume more background resources.

**Mitigation:** Keep optional, explain the trade-off, and avoid requesting it when the normal service lifecycle is sufficient.

## Foreground service permissions

- `android.permission.FOREGROUND_SERVICE`
- `android.permission.FOREGROUND_SERVICE_SPECIAL_USE`

**Purpose:** Runs the optional stability service while showing the required persistent notification.

**Mitigation:** Start only for an enabled user-facing mode, provide a clear notification, and stop promptly when no longer needed.

## `android.permission.POST_NOTIFICATIONS`

**Purpose:** Displays stability, service-health, and recovery notifications on Android versions that require runtime notification permission.

**Mitigation:** Request in context and keep the application usable when denied, except where Android requires a foreground-service notification.

## `android.permission.RECEIVE_BOOT_COMPLETED`

**Purpose:** Restores enabled behavior after boot and handles application replacement/update events.

**Mitigation:** The receiver is not exported. It should only restore behavior the user previously enabled.

## Exported components

- `MainActivity` is exported because it is the launcher activity.
- `AdaptiveHzTileService` is exported but protected by Android's `BIND_QUICK_SETTINGS_TILE` permission.
- The Shizuku provider is exported as required by the integration and must remain configured according to Shizuku's official guidance.
- Internal receivers, Accessibility service, stability service, and widget receiver are not exported.

Any new exported component must document its caller, permission boundary, accepted inputs, and abuse cases.
