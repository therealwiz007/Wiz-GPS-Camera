# SONNET_TO_HAIKU — Wiz GPS Camera 4.0.0 (10)

- Branch: `redesign/wiz-gps-camera-v4.0.0`, tip = latest commit on the branch (see `git log`). Not merged. Base main b7ead1a.
- applicationId `com.wizlabs.gpscamera` · versionName 4.0.0 · versionCode 10 · minSdk 29 · target/compile 36.
- Signing: secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` (names only).

## Changes
Geotag-only layout (NONE), project ZIP export (photos, index.csv with SHA-256, KML, PDF up to 40 photos), WhatsApp quick share with caption, quick-capture widget and shortcuts, 3-page onboarding, Iris v2 (10 emotions), WizFeel sounds/haptics (sounds OFF by default), Settings in 6 groups with Rate row, wiz-update 1.1 card, new icon, in-app icon set replacing material-icons-extended. Details: STATUS.md and README.md.

## Build and tests
- `gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleRelease`: **PASS**, 81 tests, 0 failures. Release APK (unsigned) 4,888,823 bytes (4.66 MiB).
- Baseline on main failed offline (material-icons-extended not cached); fixed in the first commit.
- Emulator QA on wiz35 (API 35, debug build): 12 PASS / 0 FAIL / 6 NOT TESTED rows, evidence in `store-assets/qa/2026-12-05/`, table in STATUS.md. NOT TESTED: WhatsApp-installed share, 20-photo ZIP, fake update card and review prompt, font scale and reduce motion, upgrade from 3.0.0 / cold start / idle CPU / recording, sounds and haptics by ear.
- Integrity.kt, PhotoPipeline.kt unchanged vs b7ead1a.

## Permissions and data
- Permissions diff vs 3.0.0: none. New `<queries>` for com.whatsapp and com.whatsapp.w4b (package-visibility, not a data use). New receiver `QuickCaptureWidget`, static shortcuts.
- Data: ZIP and share are local and user-initiated; widget reads no location and makes no network call. Data safety unchanged.
- Privacy: https://therealwiz007.github.io/ (existing URL); both copies (`privacy-policy.html`, `app/src/main/assets/privacy-policy.html`) updated to v1.3, mention ZIP/share/widget. Pages go live after merge.

## Listing
- 15 locales shipped: en, hi, es (LatAm), pt-BR, in, ar, ru, tr, vi, fr, bn, de, ja, ko, th. hi and ar hand-checked; others machine translated (marked in each strings.xml). `localeFilters` and `locales_config.xml` match.
- Fastlane per locale: title, short_description, full_description, changelogs/10.txt (14 added + en-US).
- en-US art is new: 8 phone screenshots (1080x1920) and feature graphic 1024x500 in `fastlane/metadata/android/en-US/images/` (source `store-assets/_src`, captions in CAPTIONS.md).
- NOT DONE: localised screenshot sets and localised fastlane images (reason: budget; English art reused), LISTING_COUNTS.md and ASO_NOTES.md refresh, Iris SVG/PNG and emotion sheet refresh.

## Known issues
- Left English on purpose (evidentiary output, needs a product decision): photo stamp text, PDF/CSV/KML/ZIP report text, EXIF text, weather descriptions, time-zone city names.
- Widget title shows "New pho..." at the smallest 2x1 size. Machine-translated locales need a native read before marketing claims.
- Not done: baseline profile entries, light theme.
- Sounds, haptics and Iris animation not judged by ear or eye over time.

## Release
Track Production, 100 % rollout (user's choice). If Production access is missing: Closed testing Alpha + PRODUCTION_ACCESS_DRAFT.md. Release name `10 (4.0.0)`, notes `changelogs/10.txt`. Check 3.0.0 (9) review finished first.

## Decisions
See STATUS.md Decisions 1-9.
