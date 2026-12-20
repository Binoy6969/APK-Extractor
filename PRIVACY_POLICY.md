# Privacy Policy — Chettriz APK Extractor

**Last updated: 20 December 2026**

Chettriz APK Extractor (`com.apkextractor.app`) is a fully offline Android app. It collects, transmits and
shares **no personal data**.

## What the app accesses

- **Installed applications list** — the app reads the list of installed apps (icons, names, package
  names, versions, sizes, SDK levels, UID and requested permissions) to show them on screen and let
  you choose what to extract. This is done through Android's `PackageManager` and requires the
  `QUERY_ALL_PACKAGES` permission on Android 11+. The information never leaves your device.
- **Storage folder you choose** — when you extract an APK, save an app icon, or share an app, the
  app writes files only into the folder you pick with Android's system folder picker (Storage Access
  Framework). The app keeps read/write access to that folder across restarts so extraction works
  next time; you can change the folder at any time in **Settings → Storage Folder**.
- **Temporary cache** — when you use Share, a copy of the APK (or its icon bundle) is placed in the
  app's private cache directory and handed to the app you choose in Android's share sheet. The
  cache is cleared by Android when storage is low; older share copies are removed automatically.

## What the app does NOT do

- No internet permission and no network access of any kind.
- No analytics, crash reporting, advertising, tracking or device identifiers.
- No accounts, no cloud sync, no data collection.
- No access to contacts, location, camera, microphone, SMS, call logs or photos.

## Permissions

| Permission | Why |
|---|---|
| `QUERY_ALL_PACKAGES` | To list all installed apps so you can extract them. |

All file access uses the Storage Access Framework folder you explicitly approve. The app does not
request legacy storage permissions.

## Sharing

Files are only shared when you tap **Share** and confirm in Android's system share sheet. What
happens to them afterwards is governed by the app you share them with.

## Children's privacy

The app does not knowingly collect any information from anyone, including children.

## Changes

If this policy changes, the updated version will be posted in this repository with a new date.

## Contact

Questions or issues: open an issue on GitHub at
<https://github.com/Binoy6969/APK-Extractor/issues>.
