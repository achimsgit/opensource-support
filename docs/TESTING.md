# Testing

## Repository contract tests (Python standard library only)

```sh
python3 -m unittest discover -s tests -v
```

Checks schema/example alignment, five complete locales, required voluntary/privacy copy, provider registry separation, matching original SVG/vector artwork, zero manifest permissions and no shipped runtime dependency declarations.

## JVM suite, lint and all artifacts

```sh
./gradlew test lint assembleRelease :android-demo:assembleDebug :android-demo:assembleAndroidTest
```

SupportTest covers valid/invalid HTTPS URLs; host confusion, credentials, parameters, fragments, local/reserved hosts and placeholders; missing/corrupt/wrong-type/unknown configuration; disabled state; provider switching; localization/region/default/override fallback; immutable data; explicit unmodified browser handoff; missing browser; no network-state dependency. The default debug JVM suite runs against the same source used by the release AAR build. No provider is contacted by tests.

Verify a deliberately enabled example configuration is rejected by the build. Use a temporary ignored copy with `supportEnabled=true`, pass its path via `-PopensourceSupportConfig=...`, expect generateSupportResources to fail, then rebuild using the default disabled configuration. Use only non-personal fixture data. Also test a valid-shaped enabled fixture at build time without opening its destination.

## Native device suite

The demo contains a dependency-free platform Instrumentation runner. On a connected API 24+ device/emulator (no actual payment or provider navigation):

```sh
adb install -r examples/android-demo/build/outputs/apk/debug/android-demo-debug.apk
adb install -r examples/android-demo/build/outputs/apk/androidTest/debug/android-demo-debug-androidTest.apk
adb shell am instrument -r -w org.opensourcesupport.demo.test/org.opensourcesupport.SupportDeviceTests
```

Expect `PASS: ... native assertions` and `INSTRUMENTATION_CODE: -1`. This custom runner reports assertion count rather than JUnit test count. Any `FAIL` or canceled instrumentation code is failure. It checks hidden disabled controls, no navigation during render, five locales plus English fallback, actual native resources, 48dp touch targets, accessible labels, app/game variants, light/dark layouts with large fonts, non-alcoholic wording, hidden humor, click-only behavior and missing/restricted browser handling. Where a browser exists, startActivity is intercepted to inspect the real resolved ACTION_VIEW and exact URL; no web page opens.

## Release inspections

`./gradlew :opensource-support:dependencies --configuration releaseRuntimeClasspath` must show no external runtime dependencies. Use Android SDK `aapt2 dump permissions` on the demo APK to verify no requested permissions, and inspect the library merged manifest. ZIP resource generation is deterministic; compare SHA-256 of two clean release AAR builds with the same pinned toolchain/config. After dependency caches are populated, repeat one build with `--offline`.

## Manual checks still required by each host

TalkBack and keyboard/switch interaction; small/large screens and landscape; large text/contrast in all locales; optional logo/custom font; host Back/rotation/insets/dialog lifecycle; opening the owner's actual reviewed page with multiple/default browsers; airplane mode and return to app after browser navigation; provider privacy/receipt/statement review. Automated tests do not confirm a real profile, payment, anonymity, all browser implementations or legal compliance.

See VALIDATION.md for the actual initial implementation results; do not equate documented commands with executed checks.

Windows helpers: `pwsh -File scripts/verify-build-config.ps1` exercises four real build-configuration cases and restores disabled defaults. `pwsh -File scripts/run-device-tests.ps1 -Serial emulator-5580` installs and runs the native test APKs on the selected device. Both require the documented SDK/JDK environment.
