# SONNET_TO_HAIKU — Wiz GPS Camera 4.0.0 (10)

- Branch: `redesign/wiz-gps-camera-v4.0.0`, code commit `36827d8` (docs commit follows on the same branch). Not merged. Base main b7ead1a.
- applicationId `com.wizlabs.gpscamera` · versionName 4.0.0 · versionCode 10 · minSdk 29 · target/compile 36.
- Signing: secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` (names only).

## Changes
Geotag-only layout (NONE), project ZIP export (photos, index.csv with SHA-256, KML, PDF up to 40 photos), WhatsApp quick share with caption, quick-capture widget and shortcuts, 3-page onboarding, Iris v2 (10 emotions), WizFeel sounds/haptics (sounds OFF by default), Settings in 6 groups with Rate row, wiz-update 1.1 card, new icon, in-app icon set replacing material-icons-extended. Details: STATUS.md and README.md.

## Build and tests
- `gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleRelease`: **PASS**, 74 tests, 0 failures. Release APK (unsigned) 4,569,951 bytes (4.36 MiB).
- Baseline on main failed offline (material-icons-extended not cached); fixed in the first commit.
- Emulator checklist: **NOT TESTED** (0 PASS / 0 FAIL / all NOT TESTED). See STATUS.md NOT TESTED list. Re-run the emulator checks before release.
- Integrity.kt, PhotoPipeline.kt unchanged vs b7ead1a.

## Permissions and data
- Permissions diff vs 3.0.0: none. New `<queries>` for com.whatsapp and com.whatsapp.w4b (package-visibility, not a data use). New receiver `QuickCaptureWidget`, static shortcuts.
- Data: ZIP and share are local and user-initiated; widget reads no location and makes no network call. Data safety unchanged.
- Privacy: https://therealwiz007.github.io/ (existing URL); both copies (`privacy-policy.html`, `app/src/main/assets/privacy-policy.html`) updated to v1.3, mention ZIP/share/widget. Pages go live after merge.

## Listing
Only `fastlane/metadata/android/en-US/changelogs/10.txt` (433 chars) was added. NOT DONE: new screenshots, feature graphic, 16 listings, localisation (see STATUS.md). Old 3.0.0 art is still in store-assets; Haiku must NOT upload it as the 4.0.0 art without a flag to the user.

## Known issues
- App UI is English only (older literals not extracted); locale-specific listings cannot honestly be uploaded as translated apps.
- Sounds, haptics, widget layout and Iris animation not seen on a device.

## Release
Track Production, 100 % rollout (user's choice). If Production access is missing: Closed testing Alpha + PRODUCTION_ACCESS_DRAFT.md. Release name `10 (4.0.0)`, notes `changelogs/10.txt`. Check 3.0.0 (9) review finished first.

## Decisions
See STATUS.md Decisions 1-9.
