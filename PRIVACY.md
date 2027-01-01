# Privacy Policy

**Effective date:** December 24, 2026  
**Project:** Adaptive Hz  
**Package name:** `com.mahmutalperenunal.adaptivehz`

Adaptive Hz is an open-source Android utility that adjusts supported display refresh-rate settings in response to device interaction. Refresh-rate control runs entirely on the user's device. Crash reports and usage statistics are sent to the developer through Google Firebase unless the user turns them off.

## Summary

- Official releases send crash reports and usage statistics through Google Firebase. This is on by default and can be turned off at any time in **Settings → Privacy**.
- There are no ads. The advertising ID is not collected, and the permission to read it is removed from the app.
- Typed text, screen content, touches, and the names of installed or used apps are not part of these reports.
- Refresh-rate control works offline. The internet connection is used for crash reports and usage statistics, and for checking GitHub for a new stable release. Automatic update checks are off by default.
- The application does not create an account or operate a project-controlled backend service.
- App configuration and diagnostic state are stored locally on the device.
- Some optional Android privileges expose sensitive device context; they are used to provide the requested refresh-rate behavior and related configuration screens.

## Data processed on the device

Depending on enabled features and permissions, Adaptive Hz may process:

### Accessibility event metadata

The Accessibility service receives Android Accessibility events to detect interaction and app/window changes. The implementation uses event metadata such as event type, package name, content-change type, and scroll deltas.

Adaptive Hz does not intentionally collect or transmit typed text, passwords, message contents, form values, screenshots, or the Accessibility node tree. A built-in diagnostics inspector may temporarily keep up to 50 recent event-metadata records in memory. These records are cleared when the process ends or when the user clears them.

### Installed application information

To display per-app refresh-rate controls, Adaptive Hz may read installed application package names, display labels, system-app status, and update timestamps. Per-app refresh preferences are stored locally by package name.

### App usage information

When the user grants Usage Access, Adaptive Hz may read recent app usage timestamps and foreground-duration metadata to show recently used apps and support app-aware behavior. This information is processed locally.

### Interaction signals through Shizuku

When the user explicitly enables the optional Shizuku integration, Adaptive Hz uses a Shizuku user service to improve input detection and to apply custom refresh rates. The service reads raw events from the touchscreen (both touchscreens on foldables) and passes on only that a touch started, moved, or ended. Touch positions are not stored or sent anywhere. The integration is local to the device and depends on the separate Shizuku application and its permission model.

### Granting the permission through Shizuku

During the setup, the user may tap **Grant with Shizuku** to grant `WRITE_SECURE_SETTINGS` without a computer. A short-lived helper then runs one local command through Shizuku, and the app reads its answer to see whether it worked. The result stays on the device unless the user shares a diagnostics report or sends an email to the developer. Both can contain it.

### Root command results

On rooted devices, the user may choose an optional root-assisted path to grant `WRITE_SECURE_SETTINGS`. Adaptive Hz runs narrowly scoped local shell commands and may process their exit code, standard output, and error output to determine success. This information is not intentionally transmitted by Adaptive Hz.

### Update checks

If the user turns on automatic update checks, the app sends an HTTPS request to the GitHub Releases API at most once every 24 hours. A manual check in Settings sends the same request. The request contains the installed app version and no app data, device identifier, or account. GitHub receives normal network metadata, such as the IP address, under its own privacy policy. Updates are never downloaded or installed automatically.

### Crash reports and usage statistics

Official releases contain Firebase Crashlytics and Google Analytics for Firebase, services of Google. They are on by default. They show how many people use the app, on which phones, in which countries, which features are used, and what goes wrong.

Sent with a crash: the technical error message with the state of the app's threads, time, app version, phone model, Android version, free memory and storage, screen orientation, whether the phone is rooted, and the kind of phone software the app detected. An error message written by Android can in rare cases name another app.

Sent as usage statistics:

- first start, app updates, sessions, and which screen of Adaptive Hz is opened;
- phone model, Android version, language, and app version;
- approximate location, such as country, region, and city, which Google derives from the IP address;
- selected mode, selected custom rates, how many apps received a profile and which mode it uses, but not which apps they are;
- that the setup was finished, and which topic was chosen under Write to the developer, but not what was written;
- once a day while the service runs: mode, kind of phone software, Shizuku state, supported rates, whether custom rates are available and used, rates the phone refused, and whether Stability Mode is on.

Both services use random IDs that stand for the installation. They contain no name, account, phone number, or serial number. The app does not use the data for advertising and does not allow Google to use it for personalized ads.

When the user turns off **Settings → Privacy → Crash reports and usage statistics**, nothing more is sent, unsent crash reports are deleted, and the analytics ID is reset. Refresh-rate control works the same either way. Data that was already sent stays with Google for the retention period of the service. Google processes it as described in [Privacy and Security in Firebase](https://firebase.google.com/support/privacy).

Anyone who builds the app from the source code gets a version without a Firebase project. It sends neither crash reports nor usage statistics, and the setting is not shown.

### Settings and diagnostics

Adaptive Hz stores local preferences such as selected refresh mode, per-app profiles, feature toggles, timing values, setup state, the last known service health state, and the number and last date of local usage sessions, used to decide when to show a support prompt. The latest engine activity shown on the diagnostics screen is kept in memory only.

The diagnostics report is created on the device and copied to the clipboard only when the user taps the copy button. It contains the details listed in the next section. Review it before sharing it.

### Email to the developer

When the user chooses a topic under **Settings → Write to the developer**, taps a report button, or accepts the offer after a crash, the app opens the user's email app with a draft. The app does not send it. Nothing leaves the device unless the user sends the email, and every line can be read and deleted before that.

Depending on the topic, the draft contains:

- app version, app and phone language, phone model, and the time the draft was created;
- brand, device and build name, Android version, security patch, and One UI, HyperOS or ROM version;
- every display mode the phone reports, battery saver, and thermal status;
- system settings whose names concern the refresh rate, with their values;
- which permissions and options are on, the Shizuku state and version, the result of granting the permission through Shizuku, and whether the app was installed from Google Play or a file;
- selected mode and rates, the last engine action, and the type of the last Accessibility event, without the app it came from;
- the times and reasons of the last five stops of Adaptive Hz, as recorded by Android;
- the last crash of Adaptive Hz, if there was one.

The app does not add the user's name, accounts, phone number, device serial numbers, or the list of installed or used apps. A technical error message written by Android can in rare cases name another app; it is visible in the draft. A sent email shows the developer the sender's address, like any other email, and is used only to answer and to fix the problem.

### Crash details

If Adaptive Hz crashes, the technical error message is saved in the app's private storage. If crash reports are turned off or not available, the app asks once, the next time it opens, whether to prepare an email. The file stays on the device until a newer crash replaces it, or the app's storage is cleared or the app is uninstalled.

Android log output may contain technical state such as event types, setting-write results, or package names. Users should review and redact logs before sharing them publicly.

## Permissions and special access

Adaptive Hz may request or direct the user to grant:

- **Internet:** sends crash reports and usage statistics, and contacts the GitHub Releases API for the optional update check.
- **Accessibility Service:** detects interaction-related events used by the adaptive engine.
- **Write Secure Settings:** changes supported system refresh-rate settings; granted using ADB, through Shizuku, or with an optional root-assisted path.
- **Usage Access:** reads recent usage metadata for app-aware controls.
- **Query All Packages:** lists installed apps for per-app refresh profiles.
- **Shizuku permission:** enables optional advanced local input detection and custom refresh rates, and can grant Write Secure Settings during the setup.
- **Notification permission:** shows service status, health, or recovery notifications on supported Android versions.
- **Ignore battery optimizations:** optional stability feature for devices that aggressively stop background work.
- **Run at startup:** restores user-selected behavior after boot or app update.
- **Foreground service:** keeps the optional stability service active with a persistent system notification.

See `docs/PERMISSIONS.md` for a technical explanation of each privilege.

## Storage, backup, and retention

Application preferences remain in the app's private storage until changed, cleared, or the app is uninstalled. The manifest disables Android application backup (`android:allowBackup="false"`). Apart from the values listed under crash reports and usage statistics, preferences are not uploaded.

In-memory diagnostic events are limited to the current process lifetime. Android system logs are controlled by the operating system and development/debugging tools rather than by a project server.

## Data sharing

Adaptive Hz does not sell or rent user data and contains no advertising. Crash reports and usage statistics are processed by Google on behalf of the project, as described above. There is no cloud synchronization.

Optional integrations are separate components:

- Android and the device manufacturer provide system settings, Accessibility, Usage Access, notifications, and package-management services.
- Shizuku is a separately installed third-party project with its own behavior and policies.
- Root-management software is separately installed and controls root authorization.
- Google Firebase receives crash reports and usage statistics while they are turned on.
- GitHub answers the optional update check.
- The email app chosen by the user sends an email to the developer only if the user sends it.
- Opening GitHub or Google Play links leaves the app and is subject to those services' policies.

## User choices and controls

Users can:

- turn off crash reports and usage statistics in Settings;
- leave automatic update checks off, or turn them off in Settings;
- disable the Adaptive Hz Accessibility service in Android Settings;
- revoke Usage Access;
- revoke Shizuku authorization;
- disable notifications or battery-optimization exemptions;
- remove per-app profiles or clear app storage;
- revoke `WRITE_SECURE_SETTINGS` through ADB;
- uninstall Adaptive Hz to remove its private local data. Turn the app off first so that the system refresh-rate setting is returned to the phone.

Example ADB revocation command:

```bash
adb shell pm revoke com.mahmutalperenunal.adaptivehz android.permission.WRITE_SECURE_SETTINGS
```

## Children

Adaptive Hz is a device utility and is not directed to children. The project does not knowingly collect personal information from children.

## Security

Adaptive Hz limits network access to crash reports, usage statistics, and the optional update check. However, elevated permissions can affect device behavior. Install releases only from sources you trust, review source changes, and grant only features you intend to use.

Security reports should follow `SECURITY.md` and should not be submitted as public issues.

## Changes to this policy

This policy may change when features, permissions, dependencies, or distribution methods change. Material changes should be recorded in the repository history and reflected by an updated effective date.

## Contact

For privacy questions, write to contact@alpwarestudio.com or use the repository's GitHub Discussions or issue tracker. Do not post sensitive logs or personal information publicly. For suspected vulnerabilities, use GitHub private vulnerability reporting as described in `SECURITY.md`.
