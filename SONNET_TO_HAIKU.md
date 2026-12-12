# SONNET_TO_HAIKU - Wiz GPS Camera 5.2.0 (14)

- Branch: `feat/gps-camera-5.2.0` (tip = latest commit; a later doc-only commit may follow the code tip `436bea0`). Not merged. Base main `7eb980d` (5.1.0 (13), live on Production).
- Repo https://github.com/therealwiz007/Wiz-GPS-Camera · local D:\Claude Code\Wiz-GPS-Camera
- applicationId `com.wizlabs.gpscamera` · versionName 5.2.0 · versionCode 14 · minSdk 29 · target/compile 36 · AGP 8.9.1 · Kotlin 2.1.10 · JDK 17.
- Signing: CI secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` (names only). Local APKs were debug-signed for the emulator only; the CI AAB must be signed CN=Wiz Labs.
- Diff vs main:  101 files changed, 2240 insertions(+), 80 deletions(-) (`git diff --stat 7eb980d...HEAD`).

## Changes
1. Play edge-to-edge finding: app code had 0 callers; libraries moved to the newest cached versions (activity-compose 1.13.0, splashscreen 1.2.0, fragment 1.8.9, Compose BOM 2026.06.01). Remaining callers are library-internal (store-assets/evidence/edge-to-edge.md).
2. Bitmap memory: explicit Options on every decode (decode-sites.md); logo off-thread + cached + <= 256 px; largeHeap KEPT (largeheap-decision.md).
3. Startup: prefs + osmdroid config preloaded on a background thread, baseline profile extended, `reportFullyDrawn()`, WizPerf log (startup.md: no measurable emulator change).
4. Site report (PDF): gallery multi-select or project chip; cover + 1 or 2 photos per page, stamp text, cached-tile map, "Unmodified original" line, up to 200 photos, progress + cancel.
5. Quick note chip: existing pencil button already opens the note dialog with quick tags; no new chip.
6. Share caption promo (Play link with referrer, Settings switch) + More Wiz apps (5 apps).
7. Send feedback (mail draft with fallback). 8. Contact email valvetecho77@gmail.com everywhere in the repo. 9. wiz-update 1.3.
10. 15-locale strings filled (machine translated). 11. 5.2.0 (14), changelogs/14.txt x15, README, STATUS, privacy v1.5.

## Assets
- New: res/drawable-nodpi/family_{bill,dip,fuel,pdf,photofit}.webp; fastlane/metadata/android/<15 locales>/changelogs/14.txt; store-assets/{POLICY_CHECK.md,PRE_PUBLISH_CHECK.md,evidence/*,qa/2026-12-12/*.png}. Replaced: privacy-policy.html (root + app/src/main/assets). Deleted: none. Listing, screenshots, graphics, icon, names: untouched.

## Build and tests
- `gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleRelease :app:bundleRelease` (Gradle 8.11.1): **PASS**, **120 tests, 0 failures** (89 on main).
- Release APK (unsigned) 5,313,272 B (5.07 MiB; main 4,970,580). AAB 6,140,927 B (main 5,661,239); under 10 MB, no split upload.
- Cold start / camera open (emulator): no measurable change; see store-assets/evidence/startup.md. Idle CPU Iris screens 7 % on both builds (target 3 %): FAIL, not a regression.

## Emulator checklist (wiz35, API 35; shots in store-assets/qa/2026-12-12/, 0.5 scale; install-version log in store-assets/evidence/install-version-log.txt, all builds read 5.2.0 / 14)
- PASS camera + note dialog + note on stamp: note-dialog.png, camera-note-active.png, stamped-photo-viewer.png
- PASS gallery multi-select -> report options: gallery-multiselect.png, report-options.png
- PASS report page 1 + photo page (embedded JPEGs checked): report-page1.png, report-photo-page.png, report-done.png; 41-photo report 4.7 MB, no OOM: report40-done.png, report41-nolargeheap.png
- PASS share caption: share-caption.png; PASS Settings feedback + More Wiz apps: settings-bottom.png, feedback-toast.png, more-wiz-apps.png; PASS update card: update-card.png
- PASS ar (RTL) report options: ar-report-menu.png; PASS hi + font 2.0 camera (GPS chip truncated, see known issues): hi-font2-camera.png
- NOT TESTED: API 26, tablet, TalkBack, en-XA/ar-XB, reduce motion, landscape, 3-button nav, physical phone, PDF in an external viewer.

## Acceptance status
PASS: items 1-11 built; tests green; install-version check logged. FAIL: idle CPU target (pre-existing). NOT DONE (Haiku): Play contact email, upload, staged release, public Pages privacy. See store-assets/PRE_PUBLISH_CHECK.md (an unticked line = not PASS) and store-assets/POLICY_CHECK.md.

## Permissions diff
None. CAMERA, VIBRATE, ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION, INTERNET, ACCESS_NETWORK_STATE; AD_ID and ADSERVICES stay removed.

## Data collected / shared
Unchanged: nothing collected by the developer, no third-party sharing, Ads No, AD_ID No. New features are on-device and user-initiated (code refs in POLICY_CHECK.md section 2). Data safety form: no change.

## Privacy
https://therealwiz007.github.io/ . Both copies (privacy-policy.html, app/src/main/assets/privacy-policy.html) updated and identical: v1.5, effective 12 December 2026, valvetecho77@gmail.com. The public Pages copy must be published by Haiku after merge.

## Listing
Not touched (S8/S9 N/A). Counts unchanged.

## Known issues
- Font 2.0: GPS accuracy chip text truncated on the camera top row.
- Photo Fit link in More Wiz apps may not be live on Play (check before release; Opus can drop the row).
- No haptic on report export; no vibrator on the emulator.
- Edge-to-edge recommendation may still show on Play because libraries call the old APIs internally; report what Play shows after upload.
- Report PDF not opened in an external PDF viewer.

## Release instructions
Track Production, name `14 (5.2.0)`, staged 20 % (13 is live). Notes: fastlane/metadata/android/<locale>/changelogs/14.txt for each locale present. Declarations: none new (permissions unchanged, Data safety unchanged). Merge --no-ff into main after CI AAB is built and verified (CN=Wiz Labs, versionCode 14).

## Decisions
See STATUS.md "Decisions taken (5.2.0)" (12 items): dependency set, MiniPdf, cached-tile report map, no new note chip, promo on by default, feedback fallback, five translatable=false keys, wiz-update 1.3.
