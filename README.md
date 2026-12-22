# opensource-support

**Free games. Free code. Optional beer.**

A small reusable voluntary-support component for free, open-source Android apps and games. No advertising, tracking, subscriptions, premium features, pay-to-win or payment processing. Every feature remains available to everyone, offline too.

Native Android implementation: compact button, full support screen and dialog; English, German, French, Italian and Spanish; light/dark mode; custom colors, typography and local studio logo. Beer, coffee, tea and heart icons are included. MIT licensed source, translations and original icons. The Android library has **zero external runtime dependencies** and declares **no permissions**.

## Status

Source repository: [https://github.com/achimsgit/opensource-support](https://github.com/achimsgit/opensource-support). Version **0.1.0** is prepared for its first release; no release tag, production support profile or F-Droid submission is configured. Support is **disabled by default**, and enabled placeholder URLs fail the build. The demo has an explicitly selected offline preview that cannot open a website. Do not copy its fictional profile URL into a real app.

## Quick start

Requirements: Git, JDK 17+ (tested with OpenJDK 21), Android SDK platform 37.0, Build Tools 37.0.0. Gradle 9.4.1 is pinned by the wrapper; AGP 9.2.1 is pinned in the standalone build. Install SDK components with Android Studio or `sdkmanager "platforms;android-37.0" "build-tools;37.0.0"`. Set `JAVA_HOME` and `ANDROID_HOME` locally; do not commit local paths. First build downloads FLOSS build/test dependencies.

From a checkout of this repository:

```sh
./gradlew test lint :opensource-support:assembleRelease :android-demo:assembleDebug :android-demo:assembleAndroidTest
python3 -m unittest discover -s tests -v
adb install -r examples/android-demo/build/outputs/apk/debug/android-demo-debug.apk
```

Windows: use `.\gradlew.bat` and `python` instead. Python 3.9+ is only needed for independent repository contract tests, not the Android build.

Outputs: `android/build/outputs/aar/opensource-support-release.aar` and `examples/android-demo/build/outputs/apk/debug/android-demo-debug.apk`. The library is normally integrated **from source**, not by committing the AAR.

## Native Android integration

Add the public repository as a pinned submodule:

```sh
git submodule add https://github.com/achimsgit/opensource-support.git vendor/opensource-support
git -C vendor/opensource-support checkout --detach e699f40d684c9c3e0800924c6efbbed2104da2b8
git add .gitmodules vendor/opensource-support
```

This pins the validated production-code commit. `v0.1.0` is the proposed first release tag and is not published yet; continue pinning a reviewed full commit hash until a release is approved. In the host's `settings.gradle`:

```groovy
include ':opensource-support'
project(':opensource-support').projectDir = file('vendor/opensource-support/android')
```

The host provides `com.android.library` through its root build/plugin management. Add to the host app's dependencies:

```groovy
implementation project(':opensource-support')
```

Mount the button in an existing About/Settings screen:

```java
SupportUi support = SupportUi.from(this); // Activity context
aboutLayout.addView(support.createCompactButton()); // hidden while disabled
// Alternative, in an explicit user menu click:
support.createDialog(SupportUi.ProductKind.GAME).show();
// Or mount support.createScreen(SupportUi.ProductKind.APP) in a host screen.
```

Imports are `org.opensourcesupport.SupportUi` and related public classes. Do not show the dialog during startup or gameplay. The library does not register activities or alter app navigation. Follow [INTEGRATION](docs/INTEGRATION.md) for a complete build/configuration example and lifecycle details.

## Configure your own public profile

Copy `config/support.example.json` into the **host repository**, edit only approved public branding/profile data, and select it with the Gradle property `opensourceSupportConfig`. Configuration is packaged at build time; nothing is fetched remotely. Do not store credentials in it. Set `supportEnabled` to true only after the [privacy checklist](docs/PRIVACY.md) is complete. See [CONFIGURATION](docs/CONFIGURATION.md).

Initial provider: Buy Me a Coffee, using an original beer icon and custom copy. Ko-fi, Liberapay, Open Collective, Stripe links, PayPal, itch.io and custom HTTPS pages can be selected in configuration. All open an external browser; no provider SDK is included. This module does not claim that provider checkout is anonymous or that external sites have no cookies/tracking.

## Guides

- [Architecture](docs/ARCHITECTURE.md) and [implementation plan](docs/IMPLEMENTATION_PLAN.md)
- [Integration and pinned submodules](docs/INTEGRATION.md)
- [Configuration](docs/CONFIGURATION.md), [branding and localization](docs/BRANDING.md)
- [Providers](docs/SUPPORT_PROVIDERS.md), [privacy checklist](docs/PRIVACY.md)
- [F-Droid](docs/FDROID.md), [release process](docs/RELEASE_PROCESS.md)
- [Testing](docs/TESTING.md), [third-party notices](THIRD_PARTY_NOTICES.md)

Future framework adapters can reuse JSON configuration, translations and SVG icons. Godot, Unity, Flutter and React Native adapters are **not implemented**. This standalone module has not been integrated into any existing application yet.
