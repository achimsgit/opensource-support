# Integration

## Source submodule

Public source repository: [https://github.com/achimsgit/opensource-support](https://github.com/achimsgit/opensource-support). The local consumer test uses an absolute filesystem source path in an unpublished scratch host. Do not copy that local path into a public host: relative submodule URLs can resolve against the host remote, while filesystem paths do not work for public F-Droid builds. Use the approved public HTTPS module URL for committed host integration. Do not add a submodule to unrelated repositories without requesting that integration.

```sh
git submodule add https://github.com/achimsgit/opensource-support.git vendor/opensource-support
git -C vendor/opensource-support checkout --detach e699f40d684c9c3e0800924c6efbbed2104da2b8
git add .gitmodules vendor/opensource-support
git commit -m "Add pinned optional support module"
```

A gitlink records the exact commit, even if you selected a version tag. Never use `git submodule update --remote` in a release build.

Initialize existing/clean checkouts:

```sh
git clone --recurse-submodules YOUR_HOST_REPOSITORY_URL app
cd app
git submodule update --init --recursive
```

Update and pin a reviewed release after that release tag has actually been published (v0.1.0 is currently proposed only):

```sh
git -C vendor/opensource-support fetch --tags origin
git -C vendor/opensource-support checkout --detach v0.1.0
git add vendor/opensource-support
git commit -m "Pin support module v0.1.0"
```

Rollback: check out the earlier reviewed tag/hash inside `vendor/opensource-support`, test the host, then commit the changed gitlink. Do not move existing published tags.

## Gradle source integration

The host already owns its `settings.gradle`, plugin versions and repositories. Add:

```groovy
// settings.gradle, after pluginManagement/dependencyResolutionManagement if present
include ':opensource-support'
project(':opensource-support').projectDir = file('vendor/opensource-support/android')
```

```groovy
// Root build.gradle, alongside the host's existing plugins
plugins {
    id 'com.android.library' version '9.2.1' apply false
}
```

Do not declare a conflicting second version if the host already supplies AGP. The standalone build is tested with 9.2.1; other host plugin versions require a host build/test. Ensure `google()` and `mavenCentral()` repositories are available. No additional runtime repository is required.

```groovy
// app/build.gradle
dependencies { implementation project(':opensource-support') }
// For AAB distribution, keep fallback/default locales available offline:
android { bundle { language { enableSplit = false } } }
```

Minimum API 24. The library compiles against API 37 with Java 17 and Build Tools 37.0.0. Provide an Activity-themed Context for UI, especially dialogs. No manifest Activity/Service/Receiver, INTERNET permission or provider SDK is required. Library manifest package-visibility queries are merged for browser discovery; these are not runtime permissions and do not enumerate all packages. Keep every enabled language and English in packaged resources; do not strip them using resourceConfigurations/resConfigs. APK-only distribution includes all locales automatically unless the host filters resources. AAB hosts must disable language splitting as above so configured/default/English resources remain available offline; no Play Core language download library is used.

## Host-owned build configuration

```sh
mkdir -p config
cp vendor/opensource-support/config/support.example.json config/support.json
# Edit this local JSON: public studio/alias, exact reviewed profile URL, then enable.
./gradlew :app:assembleRelease -PopensourceSupportConfig=config/support.json
```

Or set `opensourceSupportConfig=config/support.json` in the host's `gradle.properties`. Relative paths resolve against the **host root project**, not the module directory. The host can keep reviewed public configuration in Git so F-Droid can reproduce the same build. Untracked secret/local configuration is unsuitable for a reproducible public release. The support profile URL is public, never a secret; do not put credentials in configuration.

Missing explicitly selected files fail the build. With no property, the module packages its disabled example. The resource task declares configuration, registry and translation inputs, so configuration changes invalidate the build output.

## UI

```java
import org.opensourcesupport.SupportUi;
import org.opensourcesupport.SupportStyle;

SupportUi support = SupportUi.from(this);
settingsLayout.addView(support.createCompactButton());

// In a user-selected Support menu callback, never on startup:
android.app.Dialog dialog = support.createDialog(SupportUi.ProductKind.GAME);
dialog.show();
```

For a complete host screen: `container.addView(support.createScreen(SupportUi.ProductKind.APP))`. The host provides Back/close navigation, safe-area/window-inset handling, and screen entry. Screens are scrollable; never place a fixed-height content wrapper around the full screen. The module-created dialog includes a translated Close button and system Back/dismiss support. Retain/dismiss open dialogs with the Activity lifecycle as with any native dialog.

Recreate SupportUi and its views when host locale, theme or Activity configuration changes. Do not cache an Activity/SupportUi in a static field. Use the same reviewed configuration for every entry point. The compact button opens the page directly; the full screen/dialog explains voluntary support and external privacy before its action.

`SupportUi.from(context)` loads the packaged configuration. For branding, parse the same local build configuration using `SupportConfig.parse(json, providersJson, availableLanguages)` and construct `new SupportUi(activity, config, style)`; alternatively use the public `SupportUi.from(context, style)` overload. Never retrieve configuration at runtime from a server.

## Build from a clean checkout

Initialize pinned submodules, install pinned SDK/JDK/Gradle prerequisites, then run the host's tests and assemble task. A first build may download development dependencies; use `--offline` after caches are populated to verify no further dependency downloads are needed. Runtime offline support is separate from build-cache availability.

For F-Droid the host metadata must enable `submodules: true`, include the public configuration, and pin the host commit. See FDROID.md. A library AAR may be built for inspection, but source integration is the documented path.

Browser handoff preserves an Activity host’s task for normal return navigation. When called with an application context, the gateway adds the required new-task flag. No activity-for-result, payment status or browser-return callback is used.
