# Haiku release report: Wiz GPS Map Camera 5.0.1 (12)

Date: 2026-12-05. Fix-only hotfix. Source commit d2aebfb (main), already pushed. No store art or listing changes.

## Release facts
- App: Wiz GPS Map Camera: Timestamp (com.wizlabs.gpscamera), Play app id 4974976863500707040
- Version: 5.0.1 (versionCode 12). Previous Play: 5.0.0 (11), live on Production at 100% (178 countries, released Dec 5 5:13 AM)
- Track: Production (same track as 5.0.0)
- Release name: "12 (5.0.1)"
- Release notes: en-US "Fixed the stamp map sometimes showing blank.", set for 15 of 15 locales (from fastlane changelogs/12.txt)
- Rollout: 20% staged, all targeted countries (AUTOPILOT limit). Not raised.

## Build and signing
- CI: "Wiz GPS Camera - Production APK and AAB", run 47548488464, success for d2aebfb. Job "Build Signed Production APK and AAB" success.
- AAB: dist/ci/Wiz GPS Camera (5.0.1) AAB/Wiz GPS Camera (5.0.1).aab (5,691,209 bytes, under 10 MB, no split upload)
- Signer: CN=Wiz Labs, OU=Wiz Labs, O=Wiz Labs, L=Ambala, ST=Haryana, C=IN (keytool)
- versionCode: 12 (read from base/manifest/AndroidManifest.xml in the AAB, protobuf value)
- Diff vs 4c63215: STATUS.md, app/build.gradle.kts, CameraScreen.kt, MainActivity.kt, 15 changelogs/12.txt. AndroidManifest.xml untouched. targetSdk 36, minSdk 29.

## Track status
- Production release "12 (5.0.1)" saved, then "Submit 1 change for review" with confirmation "Send 1 change for review?", then "Send changes for review". Publishing overview now shows it under "Changes in review": "12 (5.0.1) Start staged rollout at 20%".
- Not yet approved. Google review status not seen beyond "in review".

## Checklist (PRE_PUBLISH_CHECKLIST.md, fix-only lines)
- Step 1 (repo/version): PASS. versionCode 12 > 11, versionName 5.0.1, applicationId correct, targetSdk 36, minSdk 29 not lowered, changelogs in all 15 locales.
- Step 2 (build/signing): PASS for CI signing and versionCode (above). Local tests and assembleDebug were verified by Opus (per brief), not re-run here. Release R8 build: built by CI, smoke test NOT TESTED (no device or emulator run in this session).
- Step 4 (gates): NOT TESTED in this run (no new measurements). Opus verified the map fix on the wiz35 emulator.
- Step 5 (visual, screen craft): N/A: fix only, no UI change beyond the stamp map.
- Step 6 (words and localisation): N/A: no new strings (fix only, changelog text only).
- Step 8 (store art): N/A: no art change (listing rule).
- Step 9 (growth and listing): N/A: no listing change.
- Step 11 (testing): PARTIAL. Unit tests and assemble passed per Opus; offline fallback, release build smoke, gallery map NOT TESTED.
- Step 12 (Play Console): PASS for release creation, notes for 15 locales, 20% rollout, Save, Submit with count "1 change". Release warnings: one WARNING only, "native code, no debug symbols uploaded" (non-blocking). Pre-launch report NOT READ in this run. Edge-to-edge warning: not present in the release page messages.
- Step 13 (after release): pending. Rollout due date below.

## Issues and findings
- Production 5.0.0 (11) shows "Live" in the dashboard, but WIZAPPS_PUBLISHED.md says "Production 100% (in review)". Opus should check that entry. This run did not change 5.0.0.
- Release notes box: the form uses a tagged format (<en-US>...</en-US>, <ar>...), the field was filled for all 15 locales with the same English line (the changelog files are English-only).
- Release page: the previous release's app bundle (11 (5.0.0)) is listed as "Not included" in the new release, which is expected: only 12 (5.0.1) is in the release.
- Hard stops: none hit. No password or 2-step code typed. No key mismatch.

## Production status and rollout due date
- Production: 20% staged, awaiting Google review (sent 2026-12-05).
- Once approved and clean: raise to 100% after 3 days if vitals show no new crash/ANR spike. Due date: 3 days after the Google approval date (approval not yet seen). Write the due date into WIZAPPS_PUBLISHED.md after approval.
- PUBLISHED entry update: not done in this run (lives in wiz-labs-handoff, Opus to update).
