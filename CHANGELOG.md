# Changelog

## v1.3 — 20 December 2026

- **New app icon** — an adaptive launcher icon (background + foreground + monochrome for Android 13+
  themed icons): a violet-to-cyan chip with a download arrow, white pins, colour-coded circuit
  traces and a subtle technical grid on a deep blue gradient. Works with every launcher mask
  (circle, squircle, rounded square) and includes a themed-icon variant.
- Version bumped to 1.3 (versionCode 4).

## v1.2 — 20 December 2026

- Renamed the app to **Chettriz APK Extractor** (launcher label, home toolbar, share text, README
  and privacy policy). Package ID `com.apkextractor.app` is unchanged, so v1.2 installs as an
  in-place update over v1.1.
- Toolbar title sized to fit the longer name on narrow screens.
- Version bumped to 1.2 (versionCode 3).

## v1.1 — 20 December 2026

Bug-fix release found during a full code audit.

### Fixed

- **Theme contrast** — accent colours used as text/icons on dark surfaces could be nearly invisible;
  all 15 palette colours are now calibrated per theme, and the top bar uses the true accent with an
  automatically chosen dark/white foreground and matching status-bar icon colour.
- **Android 8.0/8.1 crash risk** — replaced `PackageInfo.longVersionCode` (API 28+) with
  `PackageInfoCompat.getLongVersionCode`.
- **Long / non-Latin app names** — file names are now truncated by UTF-8 bytes (180), staying inside
  SAF's 255-byte limit.
- **Search + keyboard** — list now pads for the IME; the keyboard's Search action clears focus.
- **Back button** — closes search and clears the query when search is open.
- **Share cache race** — each share uses its own cache folder (old ones cleaned after 10 minutes),
  so a second share can't delete a file a share target is still reading; the chooser explicitly
  carries the read-grant flag.
- **Stale storage folder** — folder access is validated on startup, so a revoked/deleted folder
  triggers the folder prompt again instead of repeated failures.
- **Icon thread-safety** — shared icon `Drawable` access is synchronized between the background
  loader and Save Icon.
- **System dark mode** — removed `uiMode` from `configChanges`, so toggling the system theme applies
  immediately.
- **About → App Version** now reads the installed package version instead of a hardcoded string.

### Added

- Optional release signing via a git-ignored `keystore.properties` (falls back to debug key).
- GitHub Actions build workflow, MIT license, privacy policy and this changelog.

## v1.0 — 20 December 2026

First release. Clean-room Kotlin + Jetpack Compose clone of APK Extractor with:

- Installed apps list (user + system) with icons, packages and sizes
- Search and All / User / System filter
- App details dialog, optional "Show details before extracting"
- Single extraction and multi-select batch extraction
- SAF folder picker with persisted access and the "Important!" folder prompt
- Naming convention builder with live preview
- Row menu: Extract, App Info, Save Icon, View on Play Store, Share
- Extract as `.apks` bundle (base + splits) option
- System / Light / Dark themes + 15-colour accent palette
- No ads, no billing, no analytics, no internet permission
