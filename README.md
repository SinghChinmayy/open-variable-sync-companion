# Open Variable Sync Companion for Android

Independent Android companion for Open Wearables servers. Not affiliated with or endorsed by Open Wearables or The Momentum. The app name has not received trademark clearance.

Reads supported, permitted Health Connect data and uploads it to your HTTPS Open Wearables server using the official Android SDK. Includes connect, permission request, start, pause, status and disconnect controls. No analytics or health dashboard.

[Download Android APK](https://github.com/SinghChinmayy/open-variable-sync-companion/releases/download/v0.1.0-release/app-release.apk) · [Setup and app details](https://chinmaysingh.me/blogs/open-variable-sync-companion)

This is an independent Android client. Open Wearables also offers its own [Connect App for iOS and Android](https://openwearables.io/platform/connect-app).

## Setup

Install the [signed Android APK](https://github.com/SinghChinmayy/open-variable-sync-companion/releases/download/v0.1.0-release/app-release.apk), enter your server HTTPS URL, existing Open Wearables user ID and API key, then grant Health Connect access and start sync. Use only a trusted personal deployment: API keys can have broad privileges. Credentials are stored by the SDK in encrypted storage. Backup and cleartext traffic are disabled. Disconnect removes the local session; remove uploaded records through your server.

Android 10+; Health Connect must be available. Only SDK-supported records that other apps have written and you authorize can sync. History and background execution follow Android and SDK limits. Samsung Health is bundled by upstream but this app selects Health Connect only.

## Build

```sh
git clone --recurse-submodules https://github.com/SinghChinmayy/open-variable-sync-companion.git
cd open-variable-sync-companion
# Set JAVA_HOME to JDK 17+ and configure sdk.dir in local.properties.
./gradlew :app:assembleDebug :sdk:testDebugUnitTest
```

SDK source is pinned as a git submodule, not a floating dependency. Upstream: https://github.com/the-momentum/open_wearables_android_sdk (README declares MIT; bundled Samsung binaries have separate terms). No Pewceps code or credentials are included.

This initial version requires device/server acceptance testing before production use. GitHub publication is not a Play Store release.

## Signed release builds

Release signing uses `~/.config/open-variable-sync-companion/release.jks` (alias `release`) and a sibling `release-password` file. These are private local files, never committed. Back up both securely: future updates require the same key. Run `./gradlew :app:assembleRelease :app:lintRelease` with JDK 17+.

The release APK uses a different certificate from the initial debug preview. Existing debug installations must be uninstalled before installing the release APK; reconnect and grant permissions again. This clears local app state, not records already uploaded to your server. Release compilation does not imply end-to-end validation.
