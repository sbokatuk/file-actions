# Changelog

## Unreleased

- Add PDF-to-PNG and PDF-to-JPEG actions with per-page exports to Downloads, progress, bounded bitmap memory and cleanup on failure.
- Extend the unified HyperOS-style menu to a two-row grid for PDFs and preserve chooser mode on upgrades.

- Replace the unified action dialog with a translucent HyperOS-inspired bottom sheet, four one-tap actions, rounded corners, dimming and optional Android window blur.

- Add launcher settings and explicit unified/individual chooser modes using component enablement, avoiding unreliable caller detection.

- Add a unified FileActions handler and action menu for third-party Open with choosers; preserve direct actions in the system resolver.

- Run CI for pull requests, separate release publishing, group Dependabot updates and guard automatic minor/patch merges.

- Redesign all four action icons with light rounded tiles and consistent blue-gray outlines inspired by HyperOS.

- Brand as FileActions; add documentation and project logo.
- Fix Java compilation: call Intent.setClipData separately because it returns void.
- Run unit tests before publishing preview APKs.
- Add issue templates and dependency updates.

## Initial prototype

- Four Android file actions and automatic APK build workflow.
