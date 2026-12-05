<div align="center">

# PadBridge TV

**Your controller. Your browser. Your cloud gaming service.**

![Version](https://img.shields.io/badge/version-1.1-67e7d0?style=flat-square)
![Platform](https://img.shields.io/badge/platform-Android%20TV-3DDC84?style=flat-square)
![Root](https://img.shields.io/badge/root-not%20required-64748b?style=flat-square)
![Price](https://img.shields.io/badge/price-free-67e7d0?style=flat-square)

[Features](#features) · [Installation](#installation) · [Build](#build-from-source) · [Compatibility](#compatibility) · [Русский](#по-русски)

</div>

---

PadBridge TV is a lightweight gamepad tester and browser launcher for Android TV and Google TV, designed for cloud gaming from the couch. Pair a controller, check your inputs, and open the gaming website of your choice.

**No subscription to PadBridge. No mandatory account. No root. No hard-coded cloud gaming provider.**

## Why PadBridge?

A controller can work perfectly in Android's settings yet behave differently inside a browser. PadBridge makes it easier to see what the controller is reporting and offers an alternative embedded browser with a standard Gamepad API-style input bridge.

## Features

| | |
| :--- | :--- |
| **Live controller tester** | Visual button feedback, two stick plots, four axes and a live stick-position grid. |
| **DualSense-first** | PlayStation-style controls and independent analog triggers in the underlying input model. |
| **Provider-neutral** | Play opens a blank browser screen; enter your own HTTPS address. |
| **Browser choice** | Launch installed Chromium/Chrome or use the embedded Android System WebView fallback. |
| **TV-first experience** | Remote-friendly interface and immersive mode in the embedded browser. |

## How the browser works

After you select Play and enter a website address, PadBridge automatically chooses a browser in this order:

1. If Chromium is installed on the TV, PadBridge launches it.
2. Otherwise, if Google Chrome is installed, PadBridge launches Chrome.
3. If neither browser can be launched, PadBridge uses the built-in browser powered by Android System WebView (Chromium-based).

**You do not need to install or build a separate browser to use PadBridge's built-in mode.**

## Installation

1. Build the APK using the instructions below, or check [Releases](https://github.com/encento/PadBridge/releases) for an available build.
2. Copy the APK to your Android TV using a USB drive or trusted local file-transfer app.
3. Open the file with a file manager and allow installation from that source if requested.
4. For DualSense, hold **PS + Create** until the light flashes, then select the controller in Android Bluetooth settings.
5. Launch PadBridge TV and test the controller.
6. Select **Играть** (Play), enter the HTTPS address of your service, and select **Открыть** (Open).

## Build from source

**Windows:** extract or clone the repository and run `build.cmd`. The included PowerShell builder downloads the required JDK, Android SDK and Gradle when necessary. Review the SDK licenses. Output: `PadBridge-TV-FullBrowser.apk` (the launcher, not a bundled Chromium browser).

**Linux / macOS:** install JDK 17, Gradle 8.9, Android SDK Platform 35 and Build Tools 35.0.0, set `ANDROID_HOME`, then run:

```sh
gradle --no-daemon assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`.

Debug builds are signed with a development key. Updating an APK signed with a different key may require uninstalling the old version first, which removes app data.

### Architecture

```text
Android controller input → PadState → live tester
                                    → JavaScript bridge → WebView

Play → blank browser → user-entered HTTPS address
                    ├─ installed Chromium / Chrome
                    └─ embedded WebView fallback
```

External Chrome/Chromium uses its own native controller support. The JavaScript bridge operates only inside PadBridge's embedded WebView; this is not a system-wide virtual controller.

### Optional full Chromium build

This is an optional developer feature, not a requirement for ordinary use. The experimental `chromium/` scripts build a separate browser from upstream sources on an x86-64 Linux host with sufficient storage (100 GiB or more). See the [upstream build instructions](https://chromium.googlesource.com/chromium/src/+/main/docs/android_build_instructions.md).

```sh
bash chromium/build-full-chromium.sh arm64
```

The optional patches are experimental and may need adaptation to a particular upstream revision.

## Compatibility

- Android TV / Google TV or a compatible Android box (minimum API 23; actual controller support varies).
- DualSense over Bluetooth/USB is the primary target. Other Android-recognized gamepads may work.
- Samsung Tizen and LG webOS do not install Android APKs.
- Cloud gaming compatibility depends on browser version, codecs, WebRTC, DRM and the provider's requirements.
- The embedded bridge exposes gamepad state to loaded pages; only open websites you trust.
- Vibration and adaptive trigger effects are not implemented. The position grid is not a calibrated latency or drift test.
- An earlier private version was reported working on a physical TV. The provider-neutral public v1.1 still requires device QA.

## Tests

```sh
node tests/bridge.test.js
mkdir -p /tmp/padbridge-tests
javac -d /tmp/padbridge-tests app/src/main/java/io/padbridge/tv/PadState.java tests/PadStateTest.java
java -ea -cp /tmp/padbridge-tests io.padbridge.tv.PadStateTest
```

These tests cover the input model and browser bridge, not streaming performance or hardware compatibility.

## Feedback

Found an issue? [Open an issue](https://github.com/encento/PadBridge/issues/new) with your TV model, Android version, controller, connection type, browser mode and steps to reproduce. Please omit account details and other private information.

## Credits

<div align="center">

**Encento & an unreasonable amount of artificial imagination.**

A small independent project made for people who just want to play.

</div>

PadBridge TV is free of charge. A separate source-code license has not yet been selected; public source visibility does not itself grant redistribution rights. Third-party dependencies remain subject to their own licenses. [Chromium license](https://chromium.googlesource.com/chromium/src/+/main/LICENSE). Android, Chrome, PlayStation and DualSense are names of their respective owners; this project is independent and not affiliated with them.

---

## По-русски

PadBridge TV — бесплатный тестер геймпада и браузерный лаунчер для Android TV. Подключите DualSense (PS + Create), проверьте кнопки и стики, нажмите «Играть», введите адрес своего облачного сервиса. Приложение не привязано к конкретному провайдеру. APK собирается через `build.cmd`. Совместимость зависит от телевизора, контроллера и сервиса.

### Как работает браузер

После нажатия «Играть» и ввода адреса сайта PadBridge автоматически выбирает браузер:

- Если на телевизоре установлен Chromium — запускает его.
- Если Chromium недоступен, но установлен Google Chrome — запускает Chrome.
- Если ни один из них не удаётся запустить — использует встроенный браузер на базе Android System WebView (Chromium).

**Для работы встроенного браузера отдельно устанавливать или собирать Chromium не требуется.**
