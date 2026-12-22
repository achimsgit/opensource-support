# Initial local validation — 0.1.0

## Executed successfully

- 20 JVM tests on the production configuration/URL/opener classes.
- 13 independent Python repository/resource/permission/license/wrapper contract tests.
- Android library and demo lint, with warnings treated as errors. Only the deliberate pinned-tool-version advisory is excluded. Library locale lint has a scoped suppression because AAB hosts must package all languages; the demo disables language splits.
- A clean build of release AAR, unsigned release demo APK, debug demo APK and instrumentation APK, with dependency downloads disabled (`--offline`), build cache disabled and Gradle deprecation warnings treated as errors (`--warning-mode fail`).
- Four real build-configuration cases: enabled placeholder rejected; provider-host confusion rejected; explicitly missing file rejected; valid-shaped enabled preview accepted. Packaged defaults were restored to disabled afterward.
- 67 native assertions on a headless Android 14 / API 34 emulator, including actual resource localization, English fallback, light/dark and large-font layouts, disabled controls, app/game variants, non-alcoholic text, explicit dialog show/close, Activity/application task handling, click-only navigation, intercepted native browser intent and missing/restricted-browser handling. No provider page or payment was opened.
- Resolved `releaseRuntimeClasspath`: **No dependencies**. Both native modules opt out of AGP's automatic Kotlin support using `android { enableKotlin = false }`; this avoids an injected Kotlin runtime without changing unrelated host modules.
- `aapt2 dump permissions` on the demo APK: package only, **no requested permissions**. Library merged manifest: browser queries only, no application component or permission.
- Packaged AAR: disabled configuration, only the module's own classes, MIT license included in classes.jar.
- Gradle 9.4.1 wrapper JAR matched the official checksum; distribution SHA-256 is pinned.
- Two separate clean release AAR builds, same toolchain/config, no build cache: **byte identical**.

## Local artifacts

Ignored development artifacts, not uploaded or committed:

| Artifact | Bytes | SHA-256 |
| --- | ---: | --- |
| opensource-support-0.1.0.aar | 30559 | 9167d9087a708151f323eec4e5091bab85ec181e2415111be7dc3fac5b3fefc3 |
| opensource-support-demo-0.1.0-debug.apk | 81403 | 6603c87e4f6d2dcc55983c001216c91f59598cded59f765a64c905a03a1b6d87 |

The demo is a local debug preview, not a production/F-Droid submission. Deterministic AAR output on the tested machine is not a cross-machine signed-APK reproducibility certification. No physical device or API 24 device was tested.

## Integration verification

A separate unpublished native Android consumer was committed locally, cloned with recursive submodule initialization, and built offline from the pinned source module. The host-owned relative config was verified in generated resources (separate studio/alias, tea icon, support still disabled). Its runtime dependency report was empty. In an isolated clone, removing one German translation key generated the actual English fallback resource successfully. The original source translation was preserved. The consumer was then updated to production-code commit e699f40d684c9c3e0800924c6efbbed2104da2b8 and built successfully again from a clean Git worktree with its pinned source submodule, offline, with build cache disabled and Gradle warnings treated as errors.

## Outstanding owner/release decisions

Approved public studio name, developer alias, production support profile and a public security contact remain outstanding. Public source repository: [https://github.com/achimsgit/opensource-support](https://github.com/achimsgit/opensource-support); source publication was explicitly authorized by the owner. Default support remains disabled. No tagged release, payment account or existing-app integration is configured.

Before enabling a real profile: finish PRIVACY.md checks for profile/redirects/checkout/confirmation/receipt/statement and required disclosures. Before a host release: real-browser return flow, TalkBack/keyboard/switch, custom fonts/logo, rotation/landscape/insets and actual device checks. Translations are complete but would benefit from native-speaker review. No anonymity or F-Droid acceptance guarantee is made.
