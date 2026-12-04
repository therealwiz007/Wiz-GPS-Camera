# SONNET_TO_HAIKU - Wiz GPS Camera 5.0.0 (11)

- Branch: `redesign/wiz-gps-camera-v5.0.0` (tip = latest commit, see `git log`). Not merged. Base main d074608.
- applicationId `com.wizlabs.gpscamera` · versionName 5.0.0 · versionCode 11 · minSdk 29 · target/compile 36.
- Signing: secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` (names only). The local release APK is unsigned.
- Diff vs main:  279 files changed, 1366 insertions(+), 1031 deletions(-) (`git diff --stat d074608...HEAD` for the file list).

## Changes
Survey Graphite design overhaul: graphite neutrals + one accent (#3CC8B0 dark, #0B7A69 light), IBM Plex Sans, System/Light/Dark theme, new reticle icon, splash, widget and map pins, quiet GPS gate radar with accuracy read-out, accuracy-coloured GPS chip, redrawn minimal Iris, real sample photo in the stamp preview. Proof pipeline untouched. Details: STATUS.md, README.md.

## Build and tests
- `gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleRelease`: **PASS**, **89 tests, 0 failures**. Release APK (unsigned) **4,969,452 bytes (4.74 MiB)**.
- Integrity.kt, PhotoPipeline.kt, StampRenderer.kt: empty diff vs d074608. AndroidManifest.xml diff: empty.
- Emulator (wiz35, API 35, debug): **14 PASS / 0 FAIL / 8 NOT TESTED**. Evidence: `store-assets/qa/2026-12-05/` and `store-assets/raw/`. NOT TESTED: gate LOCKED state, en-XA, reduce motion, idle CPU, fake update card, upgrade 4.0.0 -> 5.0.0, Iris screenrecord, sounds/haptics. Cold start median 2233 ms (emulator).

## Permissions and data
- Permissions diff: **empty**. No new data collected; Data safety unchanged (Ads = No).
- Privacy: https://therealwiz007.github.io/ (existing URL); both copies (`privacy-policy.html`, `app/src/main/assets/privacy-policy.html`) now v1.4, effective 5 December 2026. Pages go live after merge.

## Listing
- 15 locales: title.txt, short_description.txt, full_description.txt, changelogs/11.txt in `fastlane/metadata/android/<locale>/` (counts in `store-assets/LISTING_COUNTS.md`, all within limits). en-US title "Wiz GPS Map Camera: Timestamp" (fallback "Wiz GPS Camera: Map Timestamp"). All non-English text machine translated; ASO notes in `store-assets/ASO_NOTES.md` (re-check 2027-01-05).
- Art: 512 icon `store-assets/icon-512.png` (also fastlane en-US icon.png), feature graphic `store-assets/feature-graphic-1024x500.png` (fastlane en-US featureGraphic.png), 8 screenshots `store-assets/screenshots/1-8.png` (fastlane en-US phoneScreenshots), localized sets `store-assets/localized/{hi,ar,id,pt-BR,es-419,ru}/` (also in fastlane hi-IN, ar, id, pt-BR, es-419, ru-RU phoneScreenshots).

## Known issues
- NOT DONE items are listed in STATUS.md (real-scene capture, in-locale captures, mascot evidence refresh, rival grid, several QA rows).
- Store frames show a drawn status bar (10:00); raw captures keep the real clock.
- Camera top bar does not mirror in RTL (pre-existing).

## Release
Track Production, 100 % rollout. Release name `11 (5.0.0)`, notes `changelogs/11.txt` per locale. If 4.0.0 is still in review, proceed; Play queues the new submission.

## Decisions
See STATUS.md Decisions 1-11.
