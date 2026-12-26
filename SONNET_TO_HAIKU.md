# SONNET_TO_HAIKU - Wiz GPS Camera 5.4.0 (16)

- Branch: `feat/gpscamera-5.4.0` (use the tip). Not merged, not pushed. Base main `252b4f5` (5.3.0 (15)).
- Repo https://github.com/therealwiz007/Wiz-GPS-Camera - local D:\Claude Code\Wiz-GPS-Camera
- applicationId `com.wizlabs.gpscamera` - 5.4.0 - versionCode 16.
- Signing: CI secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` (names only). The CI AAB must be signed CN=Wiz Labs, versionCode 16.

## Changes
1. Faint "Wiz GPS Camera" mark at the bottom of every stamp card.
2. Rating dialog before the 2nd photo after opening the app, until the user taps Rate (opens the Play page).
3. Version, 3 new strings x15, changelogs/16.txt x15 (non-English machine translated), README.

## Verification
See STATUS.md "5.4.0 (16) results": 139 tests 0 failures, emulator checks PASS, NOT TESTED list there. Shots: store-assets/qa/2026-12-26/.

## Permissions / data / privacy / listing
No change. Data safety and privacy policy unchanged. Do not touch listing or graphics.

## Release instructions
Track Production, name `16 (5.4.0)`, rollout 100 % directly (owner's instruction, 2026-12-27; no staged step). Verify live state first and report it. Notes: fastlane/metadata/android/<locale>/changelogs/16.txt. Declarations: none new. Merge --no-ff into main after the CI AAB is built and verified.
