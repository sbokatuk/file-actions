# Device test checklist

Target: Xiaomi MIX Flip 2, Android 17 / HyperOS 4. Results pending.

- [ ] Install APK and verify all four actions appear for a PDF content URI.
- [ ] Copy a synthetic PDF; paste into a compatible app and compare bytes.
- [ ] Save to Downloads and verify filename and contents.
- [ ] Save as and cancel destination selection.
- [ ] Share to a trusted receiving app.
- [ ] Check light/dark modes and folding/unfolding.
- [ ] Try duplicate filenames, large files and revoked URI permissions.
- [ ] Capture screenshots without personal information.

## PDF export

- [ ] Export a single-page PDF as PNG and JPEG; verify filename, image type and white background.
- [ ] Export a multi-page PDF and verify every numbered image in Downloads.
- [ ] Try a password-protected PDF and confirm no incomplete output remains.
- [ ] Verify non-PDF files retain four actions and PDFs show six.
- [ ] Upgrade while unified mode is selected and verify only the unified handler remains enabled.
