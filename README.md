<p align="center">
  <img src="assets/feature-graphic-en.png" width="820" alt="Adaptive Hz: smooth on touch, efficient at rest" />
</p>

<h1 align="center">Adaptive Hz</h1>

<p align="center">
  <strong>English</strong> · <a href="README.tr.md">Türkçe</a> · <a href="README.es.md">Español</a> · <a href="README.pt-BR.md">Português (Brasil)</a>
</p>

<p align="center">
  A high refresh rate while you touch the screen, a low one while you don't.<br />
  Free, open source, no root, no ads.
</p>

<p align="center">
  <a href="https://github.com/mahmutaunal/Adaptive-Hz/releases"><img src="https://img.shields.io/github/v/release/mahmutaunal/Adaptive-Hz?include_prereleases&label=release" alt="Latest release" /></a>
  <a href="https://github.com/mahmutaunal/Adaptive-Hz/releases"><img src="https://img.shields.io/github/downloads/mahmutaunal/Adaptive-Hz/total?style=flat&label=downloads" alt="Total downloads" /></a>
  <img src="https://img.shields.io/badge/Android-12%2B-3ddc84" alt="Android 12 or newer" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-noncommercial-lightgrey" alt="PolyForm Noncommercial license" /></a>
  <a href="https://github.com/mahmutaunal/Adaptive-Hz"><img src="https://img.shields.io/github/stars/mahmutaunal/Adaptive-Hz?style=flat&label=stars" alt="GitHub stars" /></a>
</p>

<p align="center">
  <a href="https://github.com/mahmutaunal/Adaptive-Hz/releases"><strong>Download</strong></a> ·
  <a href="#install">Install</a> ·
  <a href="#will-it-work-on-my-phone">Supported phones</a> ·
  <a href="#whats-new">What's new</a> ·
  <a href="#help-the-project">Help the project</a> ·
  <a href="https://github.com/mahmutaunal/Adaptive-Hz/discussions">Discussions</a>
</p>

> **Note:** Version **2.5.0 beta** is out, and this page describes it. You can get it from the [releases page](https://github.com/mahmutaunal/Adaptive-Hz/releases). If you prefer a stable version, use [2.3.0](https://github.com/mahmutaunal/Adaptive-Hz/releases/latest), which does not have everything listed here.

## What it does

Many phones have a 90 or 120 Hz screen but run it at full speed all the time, or lower it only in some apps. Adaptive Hz raises the refresh rate when you touch or scroll and lowers it again shortly after you stop. It works in every app.

This short video (77 seconds, no sound) shows how to install, set up and use it:

https://github.com/user-attachments/assets/b622bf87-1bbb-4460-8e4a-7aafbbdf2f64

| Mode | Refresh rate |
|---|---|
| **Adaptive** | High while you touch the screen, low while you don't |
| **Minimum** | Always low, for the best battery life |
| **Maximum** | Always high, for the smoothest screen |
| **Off** | The phone decides, as if the app were not installed |

<table>
  <tr>
    <td align="center"><img src="assets/store/en/1.webp" width="190" alt="Main screen with the three modes" /><br /><sub>Main screen</sub></td>
    <td align="center"><img src="assets/store/en/3.webp" width="190" alt="List of apps with their own refresh-rate profile" /><br /><sub>Per-app profiles</sub></td>
    <td align="center"><img src="assets/store/en/4.webp" width="190" alt="List of refresh rates to choose from" /><br /><sub>Custom rates</sub></td>
    <td align="center"><img src="assets/store/en/5.webp" width="190" alt="Home screen widget, Quick Settings tile and notification" /><br /><sub>Widget, tile, notification</sub></td>
  </tr>
</table>

<details>
<summary>More images: touch and idle, adjustable delay, themes and setup</summary>
<br />
<table>
  <tr>
    <td align="center"><img src="assets/store/en/2.webp" width="190" alt="120 Hz while touching, 60 Hz while not touching" /><br /><sub>Touch and idle</sub></td>
    <td align="center"><img src="assets/store/en/6.webp" width="190" alt="Settings with the delay after a touch" /><br /><sub>Adjustable delay</sub></td>
    <td align="center"><img src="assets/store/en/7.webp" width="190" alt="Main screen, half light and half dark" /><br /><sub>Light and dark theme</sub></td>
    <td align="center"><img src="assets/store/en/8.webp" width="190" alt="Guided setup with the Grant with Shizuku button" /><br /><sub>Guided setup</sub></td>
  </tr>
</table>
</details>

<sub>The images are illustrations of the app. Details can look different on your phone.</sub>

## Features

- **Per-app profiles.** Keep a game at Maximum, a reader at Minimum, or leave an app to the system.
- **Custom rates.** If your screen has more than two rates, choose exactly which ones to use, such as 80 Hz on touch and 30 Hz at rest.
- **Adjustable delay.** Decide how long the high rate stays after you lift your finger (2 seconds by default).
- **Quick controls.** Home screen widget, Quick Settings tile and notification buttons.
- **Stability Mode.** Keeps the app running on phones that close background apps.
- **Easy reports.** Ready email drafts in your language, with the technical details filled in. Nothing is sent until you send it.
- **Four languages.** English, Türkçe, Español and Português (Brasil).

## Will it work on my phone?

You need Android 12 or newer and a screen with at least two refresh rates.

| Phone software | Modes | Custom rates | Shizuku |
|---|---|---|---|
| Samsung One UI | ✅ Working | ✅ Tested on the Galaxy S24 | Optional, needed for custom rates |
| Xiaomi HyperOS 1 and 3 | ✅ Working | 🧪 HyperOS 3 only, not on every phone | Optional, needed for custom rates |
| Xiaomi HyperOS 2 and MIUI | ⚠️ Depends on the build | — | Optional |
| Nothing OS | ✅ Tested on the Phone (3a) | 🧪 New, needs testers | **Required** |
| LineageOS-based ROMs, Pixel | 🧪 New, needs testers | 🧪 New, needs testers | **Required** |
| Lenovo ZUI | 🧪 New, needs testers | 🧪 New, needs testers | **Required** |
| Other brands | ⚠️ Best effort | — | Recommended |

[Device details](docs/DEVICES.md) lists the tested models and known limits. Is yours missing? [Tell us how it went](https://github.com/mahmutaunal/Adaptive-Hz/issues/new?template=device_support.md).

## Install

The setup takes a few minutes. You need a computer with [ADB](https://developer.android.com/tools/adb) once, or the Shizuku app on your phone. On a rooted phone, the app can do step 2 for you.

1. **Install the app.** Download the APK from the [releases page](https://github.com/mahmutaunal/Adaptive-Hz/releases) and open it on your phone.
2. **Allow it to change the refresh rate.** Choose one of the two ways:

   - **With a computer:** Turn on USB debugging, connect the phone and run:

     ```bash
     adb shell pm grant com.mahmutalperenunal.adaptivehz android.permission.WRITE_SECURE_SETTINGS
     ```

   - **Without a computer:** Install [Shizuku](https://shizuku.rikka.app/) and start it with wireless debugging; the Shizuku app shows you how. In the setup of Adaptive Hz, tap **Grant Shizuku permission**, then **Grant with Shizuku**. This needs a version newer than 2.5.0 beta.

3. **Turn on the accessibility service.** In the phone's settings, open **Accessibility → Installed apps → Adaptive Hz**. The app uses it to notice when you touch the screen.
4. **Choose a mode** in the app. On phones that close background apps, also turn on **Stability Mode**.

<details>
<summary>If something does not work</summary>

- **Android calls the accessibility setting "restricted":** open the app info page of Adaptive Hz, tap ⋮ and choose **Allow restricted settings**.
- **The ADB command or Grant with Shizuku fails on a Xiaomi phone:** also turn on **USB debugging (Security settings)** in the developer options.
- **It stops after a while on a Xiaomi phone:** set the battery saver for Adaptive Hz to **No restrictions** and allow **Autostart**.
- **Still stuck?** Ask in [Q&A](https://github.com/mahmutaunal/Adaptive-Hz/discussions/categories/q-a).

</details>

> **Important:** Turn Adaptive Hz **off** in the app before you uninstall it. Otherwise the phone can stay at the last refresh rate. If that happens, choose a rate again in the phone's display settings.

### Shizuku

[Shizuku](https://shizuku.rikka.app/) gives apps extra access without root. On Samsung and Xiaomi it is optional and adds two things:

- **Better touch detection.** Subtitles and animations no longer look like a touch, so videos stay at the low rate.
- **Custom rates.**

LineageOS-based ROMs, Pixel, Nothing OS and Lenovo ZUI need it for every mode. To use it, start Shizuku, open Adaptive Hz and grant the permission. Without root, you usually have to start Shizuku again after each restart.

## What's new

**2.5.0 beta**
- Custom refresh rates, with separate rates for touch and idle
- First support for LineageOS-based ROMs, Pixel, Nothing OS and Lenovo ZUI
- Smoother behavior: typing no longer makes the rate jump, and one app's profile no longer affects the next app
- More reliable touch detection with Shizuku, and better diagnostics

**Earlier versions**
- **2.3.0:** New design and optional update check
- **2.2.0:** Adjustable delay after a touch
- **2.1.0:** Touch detection with Shizuku
- **2.0:** Per-app profiles and diagnostics

The [changelog](CHANGELOG.md) has the full history.

## Help the project

Adaptive Hz is built by one developer who can test only on Samsung phones, so most device support comes from people who test it and report back. You don't have to write code to help.

- **Test it.** Use the app for a day, then [share your result](https://github.com/mahmutaunal/Adaptive-Hz/discussions/categories/show-and-tell). "Everything works" is useful too. LineageOS, Pixel, Lenovo and HyperOS 2 are needed most.
- **Report a bug.** [Open an issue](https://github.com/mahmutaunal/Adaptive-Hz/issues/new/choose) and add the text from **Settings → Diagnostics → Copy report**, or use **Settings → Write to the developer** for a ready email.
- **Suggest something.** Post it in [Ideas](https://github.com/mahmutaunal/Adaptive-Hz/discussions/categories/ideas).
- **Translate.** Improve a language or add a new one. The app texts are in one [strings file](app/src/main/res/values/strings.xml).
- **Write code.** Start with the [contributing guide](CONTRIBUTING.md) and [how it works](docs/HOW_IT_WORKS.md).
- **Support it.** Star the project, tell a friend, or [sponsor it](https://github.com/sponsors/mahmutaunal).

### Thanks

- [@Forero-0](https://github.com/Forero-0) for the Spanish translation
- [@odorizzioficial](https://github.com/odorizzioficial) for reviewing the Brazilian Portuguese translation and suggesting per-app rates
- [@BlankFX1](https://github.com/BlankFX1) for finding the LineageOS settings
- [@leoltl](https://github.com/leoltl) for investigating Lenovo ZUI in detail
- Everyone who reports bugs, tests betas and answers questions

## FAQ

**How much battery does it save?**
On a Galaxy A52, full days of mixed use took roughly 5–15% less battery than always using the high rate. Your result depends on the phone and how you use it.

**Is it safe?**
The app only changes Android's refresh-rate settings, not the hardware or firmware. **Off** gives control back to the phone. Not every phone accepts every rate.

**What can it see?**
The accessibility service tells the app that something was touched or changed on the screen. The app does not read or store your text, and there are no accounts.

To fix errors and see which phones need work, the app sends crash reports and usage statistics through Google Firebase. They never contain what you type, and the statistics do not say which apps you use. There are no ads and no advertising ID. You can turn this off at any time in **Settings → Privacy**, and everything works the same without it. The full list of what is sent is in the [privacy policy](PRIVACY.md) and the [list of permissions](docs/PERMISSIONS.md).

**Why does the rate sometimes differ from what I chose?**
The phone has the last word. Battery saver, heat, the lock screen or a video can lower the rate for a while.

## More

[Changelog](CHANGELOG.md) · [Device details](docs/DEVICES.md) · [How it works](docs/HOW_IT_WORKS.md) · [Permissions](docs/PERMISSIONS.md) · [Privacy](PRIVACY.md) · [Support](SUPPORT.md) · [Security](SECURITY.md) · [Code of conduct](CODE_OF_CONDUCT.md)

## License

Adaptive Hz is open source for noncommercial use, under the [PolyForm Noncommercial License 1.0.0](LICENSE). In short:

- You may use, study, change and share it for noncommercial purposes.
- You may not make money from it, for example by selling it or publishing a copy with ads, unless you have written permission.
- The same rules apply to the name "Adaptive Hz" and the logo.

For commercial use, contact [AlpWare Studio](https://www.alpwarestudio.com/en/products/adaptive-hz/). This summary does not replace the [license text](LICENSE).

Made with care by [AlpWare Studio](https://www.alpwarestudio.com/en/products/adaptive-hz/).
