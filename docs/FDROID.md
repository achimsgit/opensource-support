# F-Droid integration

## Scope and official references

This is a reusable library; it is not intended for a standalone F-Droid app listing. The included demo is a development tool, not a submission candidate. The host app must meet all requirements independently. No inclusion or absence of anti-feature labels is guaranteed by this module.

Official documentation consulted for the initial implementation:

- [Developer FAQ](https://f-droid.org/docs/FAQ_-_App_Developers/) — donation links and source library integration.
- [Inclusion Policy](https://f-droid.org/docs/Inclusion_Policy/) — FLOSS dependencies, public source, donation-link verification and app quality.
- [Build Metadata Reference](https://f-droid.org/docs/Build_Metadata_Reference/) — Donate, submodules, build commits and Gradle configuration.

Recheck the current English policy before submitting; translations or examples may lag behind it. The current policy distinguishes application usefulness from demo apps; this library should accompany a useful host app. This repository does not submit anything automatically.

## Donation links

The FAQ permits HTTPS donation links. `Donate` in current metadata is a list of URLs. Supply a link explicitly published and verified by the upstream developer, rather than generated button code. Buy Me a Coffee is represented with the general HTTPS Donate field; no special platform field or SDK is needed. A link does not require the host app to connect to the provider in the background. Proprietary provider libraries must not be added.

After selecting and checking the real profile, add to the **host app's** metadata:

```yaml
Donate:
  - https://buymeacoffee.com/YOUR_PUBLIC_USERNAME
```

This is a disabled/example placeholder, not a usable production donation address. Replace it with the same reviewed public URL used by the app. Omit Donate entirely until the profile is real and verified. Do not copy the demo fixture. Review checkout behavior, privacy and optional recurring offerings; do not assume every configuration of a provider fits a one-time voluntary support model.

## Source integration and build example

`examples/fdroid/metadata.example.yml` is a **disabled template for a host app**, not valid submission-ready metadata. Replace repository URL, app identity, the host’s actual license, version/code and full immutable host commit hash. The template’s MIT value does not change or replace an existing host app’s license. Include the source submodule with its reviewed gitlink commit. Use a public HTTPS submodule URL; a local workstation path or authenticated SSH URL will not work for F-Droid.

```yaml
Builds:
  - versionName: '1.0.0'
    versionCode: 1
    commit: FULL_IMMUTABLE_HOST_COMMIT_HASH
    submodules: true
    gradle:
      - yes
    gradleprops:
      - opensourceSupportConfig=config/support.json
```

Keep public configuration in the host source tree. No remote config, secrets, proprietary precompiled SDKs, scan exclusions or executable downloads are needed. Do not add blanket `scanignore` to hide dependencies. Standard Gradle wrapper/toolchain handling is controlled by F-Droid's build infrastructure; library source is built with the host.

## Permissions, dependencies and privacy

Library and demo declare no permissions, including INTERNET. Only narrow browser intent visibility queries are merged. There are no external runtime dependencies, Google Play Services, Firebase, analytics, ads, account services or payment SDKs. Test-only JUnit (EPL-1.0), Hamcrest (BSD-3-Clause, transitive) and JSON-java (public domain, this pinned version) do not ship in the runtime artifact. Standard AGP/Gradle tools are FLOSS build-time dependencies. The external site remains subject to its own privacy/terms; the module cannot certify that site as free of tracking.

Whether a particular host/provider presentation needs an anti-feature is a maintainer decision. A verified voluntary donation link is supported by F-Droid documentation; do not extrapolate that into a guarantee for every external service or app feature.

## Reproducibility

Pin module and host commits, Gradle/AGP/SDK versions and the public config. Generated resources are sorted UTF-8 and contain no timestamps, absolute paths or random IDs. There are no dynamic dependency versions. The release procedure compares clean library builds; host APK reproducibility still requires controlled toolchains and signature-aware verification under F-Droid's [reproducible-build process](https://f-droid.org/docs/Reproducible_Builds/). Do not promise byte-identical signed APKs from arbitrary machines.
