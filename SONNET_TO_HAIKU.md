# SONNET_TO_HAIKU - Wiz GPS Camera 5.3.0 (15)

- Branch: `feat/gpscamera-5.3.0` (code tip `7005730`; later commits are docs only). Not merged. Base main `aac7509` (5.2.0 (14), live on Production).
- Repo https://github.com/therealwiz007/Wiz-GPS-Camera · local D:\Claude Code\Wiz-GPS-Camera
- applicationId `com.wizlabs.gpscamera` · versionName 5.3.0 · versionCode 15 · minSdk 29 · target/compile 36 · AGP 8.9.1 · Kotlin 2.1.10 · JDK 17.
- Signing: CI secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` (names only). Local APKs were signed with the Android debug key for the emulator only; the CI AAB must be signed CN=Wiz Labs, versionCode 15.
- Diff vs main (`git diff --stat main...HEAD`, at code tip): 56 files changed, 1165 insertions(+), 62 deletions(-); app/src only: 29 files, +1080/-17.

## Changes
1. Edge-to-edge through `WizEdgeToEdge` (no androidx `enableEdgeToEdge()`); release APK has 0 setStatusBarColor/NavigationBarColor/cutout callers (evidence/edge-to-edge.md).
2. R8: broad osmdroid keep removed (tested on a release build); largeHeap kept (evidence); `ndk.debugSymbolLevel=FULL` set, nothing to upload (evidence/native-symbols.md).
3. NEW batch re-stamp: Gallery > add-photo icon > system photo picker (<=100) > options > stamped copies in Pictures/Wiz GPS Camera/Re-stamped; originals untouched; no new permission.
4. Watermark text capped at 40 chars with a counter, shortened on the photo if too wide.
5. GPS chip readable at large system fonts.
6. wiz-update copy synced to master 1.3 (UpdateStrings body "New fixes and features. Takes a few seconds.").
7. 5.3.0 (15), README, changelogs/15.txt x15, 15-locale strings for the new dialog.
NOT DONE: offline map area (OSM tile policy, evidence/offline-map-not-done.md); idle CPU reduction.

## Assets
New: store-assets/qa/2026-12-22/*.png, store-assets/evidence/{r8-osmdroid,native-symbols,offline-map-not-done}.md, fastlane/metadata/android/<15 locales>/changelogs/15.txt, BatchRestamp.kt, RestampUi.kt, WizEdgeToEdge.kt, tests. Replaced: evidence/{edge-to-edge,largeheap-decision}.md, install-version-log.txt. Deleted: none. Listing, screenshots, graphics, icon, names: untouched (by instruction).

## Build and tests
- `gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleRelease :app:bundleRelease` (Gradle 8.11.1): **PASS**, **134 tests, 0 failures** (120 on main).
- Release APK (unsigned) 4,975,068 B; AAB 5,947,154 B (<10 MB, upload as one file).

## Emulator checklist (wiz35 API 35; shots in store-assets/qa/2026-12-22/; dumpsys log in evidence/install-version-log.txt, every install read 5.3.0 / 15)
- PASS re-stamp options dialog + done dialog (debug and release build): restamp-options.png, restamp-done.png, restamp-results-sitename-vs-current.png; EXIF time/orientation of copies checked with PIL; originals sha256 unchanged.
- PASS font 2.0 camera chip: font2-camera-chip.png. PASS watermark cap in the Settings live preview.
- PASS R8 release build: camera stamp map tile, capture, site report PDF (152 KB), re-stamp, no crash in logcat.
- PASS edge-to-edge insets on onboarding, camera, gallery, settings (gesture nav, API 35).
- NOT TESTED: API 26-34, 3-button nav, tablet, TalkBack, en-XA/ar-XB/RTL for the new dialog, reduce motion, airplane/offline re-stamp, cancel mid-batch, low storage, haptic buzz (no vibrator), update card look, physical phone.

## Acceptance status
PASS: build items 1, 2 (minus symbols), 3, 4, 7 and the chip part of 6. NOT DONE: 5, idle CPU. store-assets/PRE_PUBLISH_CHECK.md has no FAIL; unticked lines = NOT TESTED / NOT DONE. Haiku: Play contact email check, upload, staged release.

## Permissions diff
None (CAMERA, VIBRATE, ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION, INTERNET, ACCESS_NETWORK_STATE).

## Data collected / shared
Unchanged: nothing collected by the developer, no third-party sharing, Ads No, AD_ID No. Re-stamp runs on the device on photos the user picks (temporary read access through the system photo picker). Data safety: no change.

## Privacy
https://therealwiz007.github.io/ . Both copies (root + app/src/main/assets) unchanged from 5.2.0: v1.5, valvetecho77@gmail.com. No republish needed.

## Listing
Not touched (user instruction: ASO/screens re-check later). Counts unchanged.

## Known issues
- "Place from photo" rarely has data: Android hides photo GPS from apps without ACCESS_MEDIA_LOCATION. Default is My location now; No location and a typed place name are options.
- Re-stamp copies show no map unless OSM tiles for that spot are already cached.
- Native-symbols Play warning may stay (prebuilt AndroidX libs).
- Play edge-to-edge item: report what Play shows after upload.
- Idle CPU with Iris about 7 % on the emulator (carried debt).
- Machine-translated strings (all locales except en/hi) and changelogs.

## Release instructions
Track Production, name `15 (5.3.0)`, staged 20 % then 100 % after 3 clean days (verify live state first). Notes: fastlane/metadata/android/<locale>/changelogs/15.txt per locale. Declarations: none new. Merge --no-ff into main after the CI AAB is built and verified (CN=Wiz Labs, versionCode 15).

## Decisions
See STATUS.md "Decisions taken (5.3.0)": system photo picker, copies outside the ledger, default place My location now, offline map not done for policy reasons, largeHeap kept.
