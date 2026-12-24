# How it works

A technical overview for contributors and curious users. The settings used on each phone are listed in [Device details](DEVICES.md).

## The engine

1. An accessibility service receives events such as taps, scrolls and window changes.
2. The engine finds the app in front and its profile. A profile overrides the global mode.
3. In Adaptive mode, real interaction raises the rate at once. A timer lowers it again after the chosen delay (2 seconds by default).
4. A vendor strategy turns "low", "high" and "system" into the setting that this phone understands.

Some details that keep it calm:

- Repeated events do not cause repeated writes.
- The keyboard and notifications belong to the app you are using and do not replace its profile.
- The lock screen and the always-on display are ignored.
- If something else changes the setting while Minimum or Maximum is active, the app puts it back.

## Touch detection with Shizuku

Apps also send accessibility events when nobody touches the screen, for example for subtitles, animations and refreshed content. With Shizuku, a small helper process reads the touchscreen directly, so the engine can tell a real touch from such changes.

The helper reports only that a touch started, moved or ended. Positions are not kept. If it stops, the app returns to accessibility events and starts it again. On foldables, both screens are monitored.

## Custom rates

Custom rates need Shizuku and a screen that reports more than two rates. The list comes from the screen itself, not from a table of models.

| Mode | What you can choose |
|---|---|
| Adaptive | One rate while touching and one while idle |
| Minimum, Maximum | One rate each |
| Per-app Minimum, Maximum | One rate each, per app |

- **Samsung:** the helper asks the display service for temporary limits. They end with the helper process.
- **HyperOS 3:** the app tries the two known settings and accepts one only when the screen really switches. It does not keep retrying a rate that the phone refuses.
- **LineageOS-based ROMs, Pixel, Nothing OS, Lenovo ZUI:** the same limits as in the normal modes.

If a custom rate cannot be applied, the normal mode is used and the app shows why.

## Giving control back

The app stores the phone's previous value before it writes one of these temporary settings:

| Setting | Put back when |
|---|---|
| Samsung custom limits | The custom rate ends, or the helper process ends for any reason |
| HyperOS 3 custom rate | The custom rate ends, the app or its helper stops, the phone starts, or the app is updated |
| Android and Lenovo limits | The app is turned off, the app or Shizuku stops, or the phone shuts down |

**Off** hands the normal modes back to the phone's own behavior. Android does not tell an app that it is being uninstalled, so turn it off first.

## Project layout

```text
app/src/main/
├── aidl/                 Interface of the Shizuku helper
├── java/.../adaptivehz/
│   ├── core/engine/      Interaction engine
│   │   └── strategy/     One class per kind of phone software
│   ├── core/system/      Refresh-rate settings, custom rates, boot recovery
│   ├── core/shizuku/     Touch detection and privileged settings
│   ├── core/service/     Accessibility, Stability Mode and tile services
│   ├── core/telemetry/   Crash reports and usage statistics
│   ├── core/...          Apps, preferences, health checks, updates, diagnostics, support emails
│   ├── ui/               Jetpack Compose screens
│   └── widget/           Home screen widget
└── res/                  Texts in four languages, layouts and icons
app/src/test/             Unit tests
```

## Adding support for a phone

1. Find the settings that change when you switch the rate in the phone's own settings. [Device details](DEVICES.md#report-your-phone) shows how.
2. Add a class in `core/engine/strategy` that implements `VendorStrategy`.
3. Recognize the software in `DeviceVendor.kt` and return the class from `VendorStrategyProvider`.
4. Add a test like those in `DisplayLimitEngineTest`. The Samsung and Xiaomi tests in `LegacyEngineContractTest` must keep passing unchanged.
5. Say in the pull request which phone and software version you tested.

The [contributing guide](../CONTRIBUTING.md) covers the rest.
