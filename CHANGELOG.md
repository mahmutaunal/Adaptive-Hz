# Changelog

The main changes in each version. Full notes and downloads are on the [releases page](https://github.com/mahmutaunal/Adaptive-Hz/releases).

## Unreleased

**New: easier setup**
- With Shizuku running, the app can grant its required permission itself. A computer is no longer needed for that step.
- The setup explains the extra Xiaomi developer option and Android's "Restricted setting" message.
- "Need help with the setup?" first shows which steps are missing and how to solve them. An email to the developer is still one tap away.
- The setup says at the top when the screen reports only one refresh rate of 60 Hz or less.

**Changed**
- The app asks for a short description before it opens an email to the developer.

**Fixed**
- With "Keep Adaptive Hz active during Battery Saver", the app no longer writes two extra settings that had no effect, and it removes the ones older versions left behind.

## 2.5.0 beta (December 2026)

**New**
- Experimental support for LineageOS-based ROMs, Pixel and Nothing OS, also on Samsung and Xiaomi phones that run such a ROM. Needs Shizuku.
- Experimental support for Lenovo ZUI. Needs Shizuku.
- On other brands, the app also uses Android's own refresh-rate limits when Shizuku is connected.
- A separate rate for when the screen is idle in Adaptive mode, on phones with more than two rates.
- The app says when a phone cannot change its refresh rate without Shizuku.
- Write to the developer: ready email drafts in your language for errors, missing refresh rates, setup help and ideas. The technical details are filled in, and nothing is sent until you send it.
- Crash reports and usage statistics through Google Firebase. They are on by default and can be turned off in Settings → Privacy. They contain no ads, no advertising ID, and not which apps you use. The [privacy policy](PRIVACY.md#crash-reports-and-usage-statistics) lists everything. If they are off, the app offers to prepare an email after a crash.

**Fixed: refresh rate**
- Opening the keyboard no longer makes the rate jump.
- Notifications and the keyboard no longer replace the profile of the app you are using.
- The profile of an app you just left no longer affects the next one.
- Minimum and Maximum are restored if something else changes the setting.
- Off no longer overwrites a rate you choose in the phone's settings.
- The normal Xiaomi modes use 60 and 120 Hz again, as in 2.3.0.

**Fixed: custom rates**
- A rate that cannot be applied no longer blocks the normal modes, and the app shows why it is not active.
- A rate that a HyperOS 3 phone refuses is no longer retried on every touch.
- Phones with only two rates no longer offer a pointless choice.
- Phones that report their rates in parts now show the complete list.

**Fixed: Shizuku and app**
- Touch detection restarts if it stops, and both screens of a foldable are monitored.
- Helper processes no longer stay in memory after the app or its service stops.
- The full app list opens without Usage Access, and bulk changes cover every listed app.
- No more false "service not working" warning after the phone sleeps.
- Diagnostics show the real rate, the supported rates and the Shizuku state.

**License**
- The license changed from MIT to PolyForm Noncommercial 1.0.0. Commercial use now needs permission. Code that was already published under MIT stays under MIT.

## 2.4.0 beta (September 2026)

- Custom rates for Adaptive, Minimum, Maximum and per-app profiles, tested on the Galaxy S24.
- Experimental custom rates on HyperOS 3.

## 2.3.0 (August 2026)

- New Material You design.
- Optional update check, off by default.
- The ADB command can be copied in the app.

## 2.2 (May to August 2026)

- **2.2.4:** Brazilian Portuguese.
- **2.2.3:** Fixed Minimum mode on HyperOS 1.
- **2.2.2:** The right setting for each HyperOS version.
- **2.2.1:** Better cleanup and fewer memory leaks.
- **2.2.0:** Adjustable delay after a touch.

## 2.1.0 (May 2026)

- Optional touch detection with Shizuku, so subtitles and animations no longer raise the rate.

## 2.0 (May 2026)

- Per-app profiles.
- Diagnostics and event inspector.
- The app notices when its accessibility service stops and offers to recover it.
- Theme and language selection.

## 1.x (November 2025 to April 2026)

- **1.2.0:** Home screen widget, Quick Settings tile and one-tap setup with root.
- **1.1.1:** Spanish.
- **1.1.0:** Better detection of touches and moving content.
- **1.0.0:** First release, tested on a Galaxy A52.
