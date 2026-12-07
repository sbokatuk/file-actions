<div align="center">
<img src="assets/logo.svg" width="96" alt="FileActions logo">

# FileActions

**Your files. Your actions.**

Copy, save and share files directly from Android's Open with menu.

[![Build](https://github.com/sbokatuk/file-actions/actions/workflows/build.yml/badge.svg)](https://github.com/sbokatuk/file-actions/actions)
[![Android](https://img.shields.io/badge/Android-10%2B-34A853)](https://developer.android.com/)
[![License](https://img.shields.io/badge/license-MIT-blue)](LICENSE)
[![Releases](https://img.shields.io/github/v/release/sbokatuk/file-actions?include_prereleases)](https://github.com/sbokatuk/file-actions/releases)

[Download APK](https://github.com/sbokatuk/file-actions/releases) · [Report an issue](https://github.com/sbokatuk/file-actions/issues) · [Privacy](PRIVACY.md)

</div>

## Features

| Action | What it does |
| --- | --- |
| Copy file | Copies a readable file URI to the Android clipboard |
| Save to Downloads | Saves a copy in the public Downloads folder |
| Save as | Opens the system destination picker |
| Share file | Opens the Android share sheet |
| Save as PNG | Renders PDF pages to lossless PNG images in Downloads |
| Save as JPEG | Renders PDF pages to JPEG (quality 95) in Downloads |

Separate action icons, light and dark themes, no root, no ads, and no Internet permission.

## Installation

Download the APK from Releases (once a successful build is published). Check its SHA-256 against the accompanying checksum. Allow installation from your chosen installer if prompted. Preview builds are debug-signed; signing keys may differ between builds.

## Usage

1. Open a PDF or another supported file in its source app.
2. Choose a FileActions action in **Open with** or **Share**.
3. For copying, paste into an app that accepts file URI clipboard items. For saving, check Downloads or your chosen folder.

For third-party choosers that group actions by package, select **FileActions** to open the internal action menu. Open with (`com.openwith.app`) is also recognized when Android supplies the caller/referrer. Some choosers omit this information and may select an individual action instead.

### Chooser modes

Launch FileActions from the home screen and select **Unified menu** for third-party Open with apps that group handlers by package. Tap Apply, then reopen the chooser and clear its saved rule if necessary. Select **Individual actions** to restore separate entries (six for PDFs). This mode is global, not per caller.

The unified menu uses a translucent HyperOS-inspired bottom sheet with one-tap actions and optional system background blur (Android 12+; device support varies).

### PDF to images

Each PDF page is rendered offline using Android PdfRenderer at up to 200 DPI, limited to 4096 pixels per side and 12 megapixels per page. Single-page PDFs keep the base filename; multi-page PDFs use `-page-001`, `-page-002`, etc. PNG and JPEG use a white page background. Encrypted or unreadable PDFs may fail. Temporary source copies are deleted after conversion. No root or network needed.

## Compatibility

Minimum Android 10 (API 29), target API 35. Android 17 / Xiaomi MIX Flip 2 / HyperOS 4 is the intended test device; actual device testing is pending. The system controls chooser ordering and Once/Always buttons. Single content-URI files only.

## Screenshots

Real device screenshots will be added after testing. See [test checklist](docs/TESTING.md).

## Privacy and limitations

No network permission. Copies used for clipboard and sharing are stored in app-private storage until app data is cleared. The clipboard contains a URI, not raw file bytes; receiving apps may not support pasting PDFs. See [privacy notes](PRIVACY.md).

## Build from source

Install JDK 17, Gradle 8.9 and Android SDK 35, then run:

```sh
gradle :app:testDebugUnitTest :app:assembleDebug
```

GitHub Actions builds and publishes preview APKs with checksums. A permanent release signing key is not yet configured.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md), [CHANGELOG.md](CHANGELOG.md) and [SECURITY.md](SECURITY.md).

## License

[MIT](LICENSE). AndroidX dependencies retain their own licenses.
