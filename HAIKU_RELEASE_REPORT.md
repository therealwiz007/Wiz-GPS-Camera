# Haiku release report: Wiz GPS Camera 5.2.0 (14)

Status (latest, 2026-12-12): **SENT FOR REVIEW, once.** Production release "14 (5.2.0)", submit row "14 (5.2.0) | Start staged rollout at 20%". Publishing overview: "Changes in review", 1 change. 13 (5.1.0) stays live until review finishes.

## Build
- Branch feat/gps-camera-5.2.0 tip d0d6ad8 (Opus review commit), merged `--no-ff` into main as 4ac9877 and pushed (7eb980d..4ac9877).
- Local gate: `gradle --offline :app:testDebugUnitTest :app:assembleRelease` BUILD SUCCESSFUL. Unit tests 120 run, 0 failures, 0 errors (test task UP-TO-DATE, results from the same inputs). Release APK and AAB built.
- CI: run 48958404778 "Wiz GPS Camera - Production APK and AAB", success.
- CI AAB: `Wiz GPS Camera (5.2.0).aab`, 6,169,650 bytes (5.88 MiB), under 10 MB so one upload. SHA-256 a8f3e7010954306efff81abeb573fdab326f498e989039e47acc73a7218a9302. Downloaded to scratchpad, not committed.
- Signer: X.509 CN=Wiz Labs, OU=Wiz Labs, O=Wiz Labs, L=Ambala, ST=Haryana, C=IN (jarsigner verified; the chain warning is the usual self-signed notice). Not debug-signed.
- Manifest (CI APK, aapt2): com.wizlabs.gpscamera, versionCode 14, versionName 5.2.0, compileSdk 36. Play shows version 14 (5.2.0), target SDK 36, API 29+.

## Play Console (app id 4974976863500707040, Wiz Dev profile deviceId 0b464a84-c774-41d6-ad53-0b962fb0e7cd, inUse before every change click)
- Store contact email: valvetecho77@gmail.com, saved with "Change published" (Play says store-listing changes publish immediately). Changed: yes. Nothing else touched (listing, graphics, title untouched).
- Production release "14 (5.2.0)": bundle uploaded and processed. Release name "14 (5.2.0)". Release notes from fastlane changelogs/14.txt (Opus-trimmed, 3 lines) in 15 locales: "Release notes provided for 15 of 15 languages".
- Roll-out: set to 20.0 %, "Available in all targeted countries". Staged, not full.
- Save, then Publishing overview. Submit list held one change only: "14 (5.2.0) | Start staged rollout at 20%". Sent once: "Send 1 change for review?" confirmed once.
- Play warning shown on the preview step (not blocking): bundle has native code with no debug symbols uploaded. Not in the Opus review; noted here for the 5.3.0 pass.
- Recommendations after send (Production dashboard, release 14 (5.2.0)): still 3 items: "Edge-to-edge may not display for all users", "Your app uses deprecated APIs or parameters for edge-to-edge", "Improve your app's memory and performance with R8 optimization". Edge-to-edge and memory items did NOT clear; Opus had accepted this as debt (library-internal callers, largeHeap kept).

## Tests and evidence (from the Sonnet build, store-assets/PRE_PUBLISH_CHECK.md)
- 120/120 unit tests; emulator 10 PASS / 0 FAIL / 7 NOT TESTED (API 26, tablet, TalkBack, pseudo-locales, reduce motion, landscape, phone).
- Accepted debt (Opus): idle CPU 7 % on Settings/About (target 3 %), font 2.0 GPS chip truncated, haptic on report export not wired, TalkBack/tablet/phone not tested, largeHeap kept. Planned for 5.3.0.
- Privacy: https://therealwiz007.github.io/Wiz-GPS-Camera/privacy-policy.html is live and lists valvetecho77@gmail.com (matches repo copy). Data safety unchanged (Opus POLICY_CHECK).

## Not done / stops
- No stop was triggered. No password or 2-step code was entered. The Key folder was not opened.
- The send happened in the Haiku run. Review takes up to 7 days. Staged 20 % increase to 100 % after 3 clean days is still due (check Publishing overview and vitals).
- Store listing, graphics and title were not touched.

## Files
- store-assets/PRE_PUBLISH_CHECK.md (checked, every line marked; no FAIL, no unmarked line)
- wiz-labs-handoff WIZAPPS_PUBLISHED.md (GPS Camera row updated)
- Local CI AAB: scratchpad copy only (SHA-256 above)
