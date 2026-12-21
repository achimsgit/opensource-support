# Architecture and decisions

## Boundaries

`config/`, `translations/` and `assets/icons/` form the framework-neutral contract. `android/` is the only implemented adapter. Future Godot, Unity or Flutter adapters should consume the same schema and reproduce its URL/privacy rules; none is implemented or promised as working today.

The Android adapter is a source Gradle library, not a downloaded binary SDK. Java 17 and framework Views avoid AndroidX, Compose, Kotlin and third-party runtime dependencies. Both native modules set `android { enableKotlin = false }` so AGP 9 does not inject Kotlin stdlib; this does not change Kotlin settings in a host's other modules. Minimum Android API 24; compile SDK 37. The standalone build pins AGP 9.2.1, Gradle 9.4.1 and Build Tools 37.0.0. Consumers provide the Android Gradle plugin through their own build.

## Flow

Local JSON + provider registry + translations -> deterministic Gradle resource task -> packaged raw configuration and Android strings -> immutable validated SupportConfig -> explicit UI click -> SupportOpener -> external browser.

No services, receivers, background jobs, startup hooks, persistence, network client, WebView, payment results, callbacks or account state. An OPENED result means only that browser handoff succeeded, never that a contribution occurred. The app does not check connectivity; its support UI works offline. Loading an external page requires connectivity supplied by the browser.

## Configuration and resources

Configuration has a strict versioned schema. Gradle rejects malformed configuration and enabled placeholder URLs; runtime loading independently fails closed. Missing/unreadable config disables support without blocking the host app. Provider hosts live in a separate registry. Standard providers constrain their host; `custom` permits another public-looking HTTPS hostname. DNS, redirect destinations and ownership cannot be proven offline and must be reviewed by the publisher.

All UI copy comes from JSON translations. The build merges missing individual keys with English and writes sorted UTF-8 native resources. System/app language is selected from enabled languages; unsupported languages use the configured default (English by default). English remains the per-key fallback. Adding a language requires its JSON file and enabling it, without editing UI logic.

Branding is injected by SupportStyle (colors, Typeface and optional local logo), not payment/provider code. Configuration selects beer, coffee, tea or heart and optional localized text overrides. Choosing a non-beer icon changes the default headline, appeal and humorous footer so the content remains consistent.

## Packaging

The repository root is a standalone demo/build harness; integrating applications include only `android/` as a Gradle source module. They do not include the demo, tests or a second app. This adapts the requested structure by adding `scripts/`, Gradle wrapper files and native test directories. Framework-neutral contract tests are in `tests/`; JVM and device tests live beside their corresponding Android modules.

## Privacy and reproducibility

No URL parameters, fragments, credentials, referrer, app/device data or custom browser extras are sent. The browser/provider can still observe ordinary web metadata (including IP, browser headers and existing cookies); the module cannot prevent this or guarantee anonymity. No financial or identity details belong in this repository. Local builds may contain machine paths in tool metadata; do not distribute intermediate build reports. Reproducible app verification remains a host-app release concern, not a certification this module can grant.
