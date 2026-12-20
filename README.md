<img src="docs/icon.png" alt="Chettriz APK Extractor icon" width="96" align="right">

# Chettriz APK Extractor

**Free, offline, ad-free Android app to pull the APK of any installed app — in seconds.**

> Formerly published as *APK Extractor*.

[![Build](https://github.com/Binoy6969/APK-Extractor/actions/workflows/build.yml/badge.svg)](https://github.com/Binoy6969/APK-Extractor/actions/workflows/build.yml)
[![Release](https://img.shields.io/github/v/release/Binoy6969/APK-Extractor)](https://github.com/Binoy6969/APK-Extractor/releases/latest)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

- **Package:** `com.apkextractor.app`
- **Version:** 1.3 (versionCode 4) · Android 8.0+ (API 26) · targetSdk 37
- **Tech:** Kotlin + Jetpack Compose (Material 3), single module, no ads/analytics/network libraries
- **Download:** [Releases](https://github.com/Binoy6969/APK-Extractor/releases/latest) — signed APK, ready to sideload
- **Privacy:** [PRIVACY_POLICY.md](PRIVACY_POLICY.md) — zero data collected, no internet permission
- **License:** [MIT](LICENSE)

> **Disclaimer:** This is an unofficial, clean-room reimplementation inspired by the feature set of
> the "APK Extractor" app by tora labs (`com.toralabs.apkextractor`). It is not affiliated with,
> endorsed by, or derived from tora labs' code or assets. The original app's ads, billing and
> analytics are intentionally not included.

## Features

- **Installed apps list** — every app (user + system) with icon, name, package name and size
  (KB / MB / GB), loaded off the main thread with a loading state.
- **Search & filter** — search by app name or package name; filter All apps / User apps / System apps.
- **App details dialog** — icon, name, package, version name, version code, target SDK, min SDK,
  size, UID, split APK count and requested permissions, with **Cancel / Extract**.
- **Show details before extracting** — on by default; switch it off to extract with a single tap.
- **Single & batch extraction** — tap a row or its menu to extract one app. Long-press to enter
  multi-select mode: contextual bar with `n/total` counter, Select All / Deselect All and Extract.
- **Storage folder you choose** — Android's system folder picker (SAF) with persisted read/write
  access. If no folder is set, the "Important!" prompt appears first and the pending extraction
  resumes automatically once you pick a folder.
- **Naming convention dialog** — combine App name, Package name, Version name and Version code
  (prefixed `V`) with `_`, with live preview. Example:
  `Chrome_com.android.chrome_120.0.1_V120.apk`. At least one part is always enabled.
- **Row menu** — Extract, App Info (system app-info screen), Save Icon (PNG into the chosen folder),
  View on Play Store (market:// with web fallback), Share (copies to cache and opens the share sheet).
- **Snackbars** — "Extracted Apk Saved. ✔" with a Share action, "Extracted N Apps" for batches,
  and clear failure messages.
- **Themes** — System / Light / Dark, plus the original's 15-colour accent palette (default
  `#0063B3`); all combinations are contrast-checked for readability.
- **Extract as `.apks` bundle** *(extra)* — for apps installed as split bundles (Chrome, YouTube, …),
  packs `base.apk` + all `split_*.apk` into one `.apks` file (SAI-compatible). Off by default, so the
  default output is the same single `base.apk` as the original. Toggle it in **Settings**.

## How it works

1. **Scan** — `PackageManager.getInstalledApplications` + `getPackageInfo(GET_PERMISSIONS)` reads each
   app's `sourceDir`, `splitSourceDirs`, size, versions, UID, permissions and icon. No root needed.
2. **Extract** — the chosen name is built from your naming rules, then
   `DocumentsContract.createDocument` creates the file in your SAF folder and the APK bytes are
   streamed into it (base only, or a `.apks` zip of base + splits).
3. **Save icon** — renders the app icon to a 192×192 PNG and writes it into the same folder.
4. **Share** — copies the file to `cache/share/<timestamp>/` and hands out a `FileProvider` URI to
   the app you pick in the system share sheet. Old cache copies are cleaned up automatically.

## Install

1. Open [Releases](https://github.com/Binoy6969/APK-Extractor/releases/latest) and download the latest `Chettriz-APK-Extractor-v*.apk`.
2. Tap the file and allow **Install unknown apps** for your browser/file manager if prompted.
3. Launch **Chettriz APK Extractor**. The first time you extract, pick a folder (for example
   `Download/Apk Extractor`).

Requires Android 8.0 or newer. No root, Shizuku or ADB needed.

## Build from source

Requirements: **JDK 21** (JDK 17+ should work), Android SDK with **API 37** platform, Gradle wrapper
included (Gradle 9.9.0).

```sh
./gradlew assembleDebug        # debug APK -> app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease      # release APK -> app/build/outputs/apk/release/app-release.apk
```

### Signing a release

By default `assembleRelease` is signed with the local debug key so the APK is installable for
sideloading. For a proper release key, create `keystore.properties` in the project root (git-ignored):

```properties
storeFile=keystore/upload.jks
storePassword=...
keyAlias=upload
keyPassword=...
```

Never commit a keystore or its passwords. Without `keystore.properties`, release builds fall back to
the debug key — fine for GitHub releases and personal use, but not for Play Store uploads.

## Project layout

```
app/src/main/java/com/apkextractor/app/
  MainActivity.kt          Compose root: state, SAF folder picker, extraction orchestration
  Theme.kt                 Material 3 light/dark schemes generated from the accent colour
  data/Models.kt           InstalledApp, NamingRules
  data/Prefs.kt            SharedPreferences (accent, theme, naming, folder, switches, filter)
  data/AppScanner.kt       PackageManager scan of installed apps
  extract/Extractor.kt     SAF writes, .apks zipping, icon export, share, Play Store / app-info intents
  util/Formats.kt          Size formatting + safe file names
  ui/AppListScreen.kt      Toolbar, search, list, selection action bar, row menus
  ui/Dialogs.kt            App details, Important!, progress, theme, colour picker, naming
  ui/SettingsScreen.kt     Settings UI
  ui/Components.kt         Lazy icon loader, colour dot, info row
```

## Permissions & privacy

- **Only permission:** `QUERY_ALL_PACKAGES` — needed on Android 11+ to see every installed app.
- **No internet permission** — the app cannot send or receive anything.
- **No ads, no analytics, no billing, no device identifiers.**

See [PRIVACY_POLICY.md](PRIVACY_POLICY.md) for details.

## Changelog

See [CHANGELOG.md](CHANGELOG.md).

## Contributing

Issues and pull requests are welcome. Please keep the app offline and free of ads, trackers and
unnecessary permissions.

## License

[MIT](LICENSE) © 2026 Binoy6969
