# Initial local validation — 0.1.0

## Executed successfully

- 20 JVM tests on the production configuration/URL/opener classes.
- 13 independent Python repository/resource/permission/license/wrapper contract tests.
- Android library and demo lint, with warnings treated as errors. Only the deliberate pinned-tool-version advisory is excluded. Library locale lint has a scoped suppression because AAB hosts must package all languages; the demo disables language splits.
- A clean build of release AAR, unsigned release demo APK, debug demo APK and instrumentation APK, with dependency downloads disabled (`--offline`), build cache disabled and Gradle deprecation warnings treated as errors (`--warning-mode fail`).
- Four real build-configuration cases: enabled placeholder rejected; provider-host confusion rejected; explicitly missing file rejected; valid-shaped enabled preview accepted. Packaged defaults were restored to disabled afterward.
- 64 native assertions on a headless Android 14 / API 34 emulator, including actual resource localization, English fallback, light/dark and large-font layouts, disabled controls, app/game variants, non-alcoholic text, explicit dialog show/close, click-only navigation, intercepted native browser intent and missing/restricted-browser handling. No provider page or payment was opened.
- Resolved `releaseRuntimeClasspath`: **No dependencies**. Both native modules opt out of AGP's automatic Kotlin support using `android { enableKotlin = false }`; this avoids an injected Kotlin runtime without changing unrelated host modules.
- `aapt2 dump permissions` on the demo APK: package only, **no requested permissions**. Library merged manifest: browser queries only, no application component or permission.
- Packaged AAR: disabled configuration, only the module's own classes, MIT license included in classes.jar.
- Gradle 9.4.1 wrapper JAR matched the official checksum; distribution SHA-256 is pinned.
- Two separate clean release AAR builds, same toolchain/config, no build cache: **byte identical**.

## Local artifacts

Ignored development artifacts, not uploaded or committed:

| Artifact | Bytes | SHA-256 |
| --- | ---: | --- |
| opensource-support-0.1.0.aar | 30403 | 8e3cce93000607c38a6a61eef0ca1f03d1025c930c6457eeaafe92cf9388f70e |
| opensource-support-demo-0.1.0-debug.apk | 81323 | Recorded in local artifacts/SHA256SUMS |

The demo is a local debug preview, not a production/F-Droid submission. Deterministic AAR output on the tested machine is not a cross-machine signed-APK reproducibility certification. No physical device or API 24 device was tested.

## Integration verification

A separate local consumer/submodule build is checked before the final handoff; its result is recorded here when complete.

## Outstanding owner/release decisions

Approved public studio name, developer alias, public repository URL/approval, production support profile and a public security contact. Default support remains disabled. No remote, public release, payment account or existing-app integration is configured.

Before enabling a real profile: finish PRIVACY.md checks for profile/redirects/checkout/confirmation/receipt/statement and required disclosures. Before a host release: real-browser return flow, TalkBack/keyboard/switch, custom fonts/logo, rotation/landscape/insets and actual device checks. Translations are complete but would benefit from native-speaker review. No anonymity or F-Droid acceptance guarantee is made.
