# HAIKU release report: Wiz GPS Camera 4.0.0 (10)

Date: 2026-12-05. App: `com.wizlabs.gpscamera`. Play developer account 5669646636695105274, app id 4974976863500707040.

## Status summary
- Branch `redesign/wiz-gps-camera-v4.0.0` (tip 4ad7ca6) merged into `main` as merge commit `ad36237` (`--no-ff`), pushed to origin (`b7ead1a..ad36237`).
- CI `Wiz GPS Camera - Production APK and AAB` run `47411566342` on `main`: success.
- Play: release `10 (4.0.0)` created on **Production**, 178 countries/regions, rollout **Start full rollout** (100 %), sent for review.
- Publishing overview status text after sending: **"Changes in review"** with "Running quick checks for commonly found issues ... Up to 14 minutes remaining. Changes will be sent for review as soon as checks complete successfully." Google review typically up to 7 days. Not yet approved.
- Hard stops hit: none.

## Version
- applicationId `com.wizlabs.gpscamera`, versionName `4.0.0`, versionCode `10`, minSdk 29, targetSdk 36 (`app/build.gradle.kts`).

## Build and tests (local, offline, branch tip 4ad7ca6)
- `gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleRelease`: BUILD SUCCESSFUL (1m 35s).
- Unit tests: 81 run, 0 failures, 0 errors, 0 skipped (JUnit XML in `app/build/test-results/testDebugUnitTest`).
- Release APK (unsigned, local): 4,888,823 bytes.
- Gradle used: 8.11.1 from the user-profile wrapper cache (no `gradlew` in repo; `gradle` not on PATH).
- Environment note: the tracked-ignored `local.properties` points at a Mac SDK path (`/Users/aashish/...`). For the local build it was temporarily set to `C\:/Users/theaa/tools/sdk` and then restored byte-for-byte from a backup. Not committed.

## CI build and signing
- Run `47411566342` (`Build Signed Production APK and AAB`): success.
- Artifacts downloaded to `dist/ci/` (gitignored):
  - `dist/ci/Wiz GPS Camera (4.0.0).aab`: 5,592,904 bytes (under 10 MB, uploaded directly, no split).
  - `dist/ci/Wiz GPS Camera (4.0.0).apk`: 4,897,007 bytes.
- `jarsigner -verify -certs` on the AAB: `jar verified.` Signer `CN=Wiz Labs, OU=Wiz Labs, O=Wiz Labs, L=Ambala, ST=Haryana, C=IN`.
- AAB manifest carries versionCode `10`. Play Console reads `10 (4.0.0)`, API levels 29+, target SDK 36, 4 ABIs.
- Secret values were never read or printed.

## Play Console: Production
- Production access: no "Apply for production" form or blocker appeared on the Production track page or in release creation. Production was used directly. `PRODUCTION_ACCESS_DRAFT.md` was NOT written (not needed).
- Release name `10 (4.0.0)`. Release notes en-US from `fastlane/metadata/android/en-US/changelogs/10.txt` (the notes field requires the `<en-US>...</en-US>` wrapper; it was added).
- Saved as draft, then Next, then Save. Preview showed one warning only: "native code, no debug symbols uploaded" (non-blocking; a symbol file could be uploaded later).
- Countries/regions: 178 added (the first Next attempt failed with "No countries or regions have been selected"; fixed by selecting all).
- Publishing overview change list: `10 (4.0.0) Start full rollout`, plus two country-availability changes ("Add 177 countries/regions" and "Add rest of world"). "Submit 3 changes for review", then "Send changes for review" (confirmed).

## Play Console: 3.0.0 (9) status (step 5)
- Submission activity: submissions 12 (`Closed testing - Alpha, App Content`, Nov 26) and 13 (`Store Listing`, Nov 26) both show **Published**. No 3.0.0 change is pending. Closed testing Alpha shows the 3.0.0 (9) review as finished, but I did not open the track page to confirm the current Alpha version label (NOT VERIFIED beyond submission status).

## Store listing (step 7)
- Default listing (en-US) phone screenshots: 7 old 3.0.0 screenshots were removed one by one; the 8 new ones uploaded from `store-assets/screenshots/1.png` to `8.png`. Console shows "8 of 8 assets" (all Dec 5 2026, 1080x1920).
- **Order issue:** the grid order after upload is 2, 7, 5, 6, 3, 4, 1, 8 (parallel upload did not keep sequence). The set is correct; the order needs a manual drag reorder to 1-8 in Console (NOT DONE).
- Feature graphic: old removed; new `store-assets/screenshots/feature-graphic-1024x500.png` (1024x500) uploaded. Console shows 1 of 1, Dec 5 2026.
- App icon (512): NOT re-uploaded. The `fastlane/metadata/android/en-US/images/icon.png` file is unchanged since Nov 26 and the Play icon was not part of this release's art set (NOT CHANGED).
- Default listing draft saved ("Draft saved").
- Store-listing text (title, short, full description) for en-US: NOT re-entered. It was not in the change queue; the 3.0.0 text is still live (NOT VERIFIED whether the 4.0.0 `fastlane` text differs; it was not compared).
- **Store-listing changes are not in the Publishing overview change queue**; the queue held only Production items. So the default-listing graphic changes may still be a draft and not part of this submission. NOT VERIFIED: needs a check in Store presence > Store listings after the review finishes or on the Publishing overview page.
- Translated listings (14 locales: hi, es-419, pt-BR, in, ar, ru, tr, vi, fr, bn, de, ja, ko, th): NOT DONE. Reason: time-bounded run; the per-locale text import (zip of .md files) and per-locale screenshot sets were not attempted. Localised fastlane images were not made either (per the Sonnet handover).

## App content (step 8)
- Not re-opened in Console this run. Per `SONNET_TO_HAIKU.md`: Ads = No, Data safety unchanged (ZIP and share are local and user-initiated, the widget reads no location and makes no network call), Permissions diff vs 3.0.0: none (new `<queries>` for WhatsApp packages is package visibility, not a data use). Recorded as NOT VERIFIED in Console.

## Compliance and manifest
- Permissions vs 3.0.0: none added (per Sonnet handover; not re-diffed here).
- Privacy policy: `privacy-policy.html` (v1.3) in repo root and `app/src/main/assets`. Live Pages copy after merge: NOT VERIFIED in this run.

## Track status after sending
- Production: 10 (4.0.0), "Start full rollout", 178 countries/regions, **Changes in review** (quick checks running, then Google review).
- The earlier wish for a staged 20 % was overridden by the user's instruction of 100 %; the release is full rollout as requested.

## Not done / not verified (summary)
- Translated store listings (14 locales): NOT DONE.
- Screenshot order 1-8 in Console: NOT DONE (order scrambled, set correct).
- en-US listing text re-entry and comparison with `fastlane` text: NOT VERIFIED.
- Store-listing changes absent from the review queue: NOT VERIFIED.
- App content page check: NOT VERIFIED.
- Google review outcome: pending (not approved).
- Debug symbols not uploaded (warning only).
- Production track showed "23 installs" in the track summary before this release. Not investigated.
- On-device QA items from STATUS.md (WhatsApp share path, 20-photo ZIP, update card, font scale, cold start, sounds and haptics) were not run in this release step.

## Files
- Report: `HAIKU_RELEASE_REPORT.md` (this file; it replaces the 3.0.0 report from the previous release, which remains in git history).
- AAB: `D:\Claude Code\Wiz-GPS-Camera\dist\ci\Wiz GPS Camera (4.0.0).aab`
