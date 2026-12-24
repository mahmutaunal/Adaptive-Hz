# Device details

What works where, and why. For a short overview, see the [README](../README.md#will-it-work-on-my-phone).

A phone counts as **tested** only when someone used the app on it. Everything else is marked as experimental, even if the settings are known to exist.

## Support by phone software

| Software | Setting the app changes | Status |
|---|---|---|
| Samsung One UI | `refresh_rate_mode` | ✅ Working |
| Samsung One UI, custom rates | Temporary display limits through Shizuku | ✅ Tested on the Galaxy S24. Other models need a compatible One UI version. |
| HyperOS 1 | `user_refresh_rate` | ✅ Reported working by the community |
| HyperOS 2 | `miui_refresh_rate` | ⚠️ Some builds override it or treat the launcher differently |
| HyperOS 3 | `miui_refresh_rate` | ✅ Reported working by the community |
| HyperOS 3, custom rates | `user_refresh_rate` or `miui_refresh_rate`, whichever really changes the screen | 🧪 Does not work on every phone |
| MIUI and unknown Xiaomi builds | `miui_refresh_rate` | ⚠️ Best effort |
| LineageOS-based ROMs, on any brand | `peak_refresh_rate` and `min_refresh_rate` | 🧪 Not tested on a real device yet |
| Nothing OS | `peak_refresh_rate` and `min_refresh_rate` | ✅ Reported working on the Phone (3a). Custom rates are not tested there yet. |
| Pixel | `peak_refresh_rate` and `min_refresh_rate` | 🧪 Not tested on a real device yet |
| Lenovo ZUI / ZUXOS | `key_all_rates`, `peak_refresh_rate` and `min_refresh_rate` | 🧪 A TB376FC owner confirmed these settings by hand. The app itself is not tested there yet. |
| Other brands | `refresh_rate_mode`, plus `peak_refresh_rate` and `min_refresh_rate` with Shizuku | ⚠️ Best effort. Without Shizuku it usually has no effect. |

## Tested phones

| Phone | Software | Result |
|---|---|---|
| Samsung Galaxy A52 | Android 14, One UI 6 | All modes work |
| Samsung Galaxy S24 | Android 17, One UI 9 | All modes work, and so do custom rates. The screen offers 10, 24, 30, 48, 60, 80 and 120 Hz. |
| Redmi Note 14 Pro 5G | HyperOS 3 | All modes work (community report) |
| Poco X8 Pro Max | HyperOS 3.0.303 | All modes work. Custom 30 and 90 Hz did not work with 2.4.0 beta (community report) |
| Poco F3 | HyperOS 1 | All modes work (community report) |
| Nothing Phone (3a) | Android 17, Nothing OS | Adaptive, Minimum and Maximum work with 2.5.0 beta. Off is not confirmed yet (community report) |

## Known limits

- **Shizuku stops when the phone restarts.** On LineageOS-based ROMs, Pixel, Nothing OS and Lenovo ZUI, the phone uses its own behavior until you start Shizuku again. Elsewhere only custom rates pause, and the normal modes continue.
- **Phones with two rates** have no custom rates to choose from. Minimum, Adaptive and Maximum already use both.
- **The phone can overrule the app.** Battery saver, heat, the lock screen, the always-on display, the resolution or a video can lower the rate.
- **Force-stopping the app** turns off its accessibility service. Turn it on again in the phone's settings.
- **Keep Adaptive Hz active during Battery Saver** also writes Android's general minimum and peak rates. On Samsung and Xiaomi these are not reset automatically.
- **Android 17 and Shizuku 13.6.0:** Shizuku can show 0 authorized apps although Adaptive Hz has access. If custom rates do not start after you start Shizuku, open Adaptive Hz once.
- **Without Shizuku**, moving content such as a video subtitle or a widget can raise the rate without a touch.

## Report your phone

The quickest way is **Settings → Write to the developer → How it works on my phone** in the app. In a GitHub issue, a short report is enough: phone model, software version, whether Adaptive, Minimum, Maximum and Off work, and the text from **Settings → Diagnostics → Copy report**.

- It works: post it in [Show and tell](https://github.com/mahmutaunal/Adaptive-Hz/discussions/categories/show-and-tell).
- It does not work: open a [device support request](https://github.com/mahmutaunal/Adaptive-Hz/issues/new?template=device_support.md).

For an unsupported brand, this helps most: change the refresh rate in the phone's own settings, and run these commands after each change to see which value moves.

```bash
adb shell settings list system | grep -i -E "refresh|rate"
adb shell settings list secure | grep -i -E "refresh|rate"
adb shell settings list global | grep -i -E "refresh|rate"
```
