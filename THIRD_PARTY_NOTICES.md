# Third-party notices and provenance

Original module source, documentation, translations, demo and the four hand-authored icons are licensed under MIT (LICENSE). No provider artwork or logo is included. Provider names identify optional external destinations; they do not imply endorsement.

The shipped Android library has no third-party runtime dependencies. Android platform APIs, including the platform JSON parser, are supplied by the device; Android/AOSP is principally Apache-2.0 and includes its own notices.

Build/test tools, not bundled into the support runtime:

| Component | Pinned version | License / source |
| --- | --- | --- |
| Gradle wrapper/distribution | 9.4.1 | Apache-2.0; https://github.com/gradle/gradle |
| Android Gradle Plugin | 9.2.1 | Apache-2.0; https://android.googlesource.com/platform/tools/base/ |
| JUnit | 4.13.2, tests only | EPL-1.0; https://github.com/junit-team/junit4 |
| Hamcrest Core | 1.3, JUnit test transitive | BSD-3-Clause; https://github.com/hamcrest/JavaHamcrest |
| JSON-java | 20240303, JVM tests only | Public domain; https://github.com/stleary/JSON-java/tree/20240303 |

Gradle's LICENSE and NOTICE are preserved in gradle/. Standard wrapper launch scripts retain their original license headers. The wrapper is a FLOSS build bootstrap binary, not a proprietary SDK, and is verified against the [official Gradle checksums](https://gradle.org/release-checksums/). The distribution checksum is pinned in gradle-wrapper.properties. No personal data is embedded in wrapper configuration.

AGP/Gradle bring additional FLOSS build-tool dependencies from Google Maven/Maven Central; these stay in development caches and do not become app runtime SDKs. Review the resolved dependency tree and licenses when changing tool versions. A host app remains responsible for all of its own runtime dependencies and notices. No other Android framework adapter or package is included.
