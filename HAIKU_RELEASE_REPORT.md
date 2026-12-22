# HAIKU_RELEASE_REPORT - Wiz GPS Camera 5.3.0 (15)

Date: 2026-12-22 (Play review sent). Release engineer: Haiku (Wiz Dev Chrome profile 0b464a84-c774-41d6-ad53-0b962fb0e7cd, inUse checked before every change).

## Version and build
- App: Wiz GPS Camera · com.wizlabs.gpscamera · versionName 5.3.0 · versionCode 15 (checked in app/build.gradle.kts on main).
- Branch feat/gpscamera-5.3.0 tip 67eb017 (code 7005730) merged --no-ff into main as ed8428d ("merge: Wiz GPS Camera 5.3.0 (15)"), pushed (origin/main 975ef0d..ed8428d).
- CI: run 51135711685 "Wiz GPS Camera - Production APK and AAB" = success (signed production build).
- AAB: "Wiz GPS Camera (5.3.0).aab", 5,974,925 B (<10 MB, single upload, no split), SHA-256 055DA2B3363085FF2A2D916DE957229426EF54554A7725976EE557E8FB6E8012.
- Signer: jarsigner -verify: X.509 CN=Wiz Labs, OU=Wiz Labs, O=Wiz Labs, L=Ambala, ST=Haryana, C=IN. Manifest contains versionName 5.3.0.
- Local copy (CI artifact download): C:\Users\theaa\AppData\Local\Temp\claude\s\853266552991\scratchpad\gpscam-ci\Wiz GPS Camera (5.3.0) AAB\Wiz GPS Camera (5.3.0).aab
- Play bundle view: version 15 (5.3.0), target SDK 36, API 29+, 4 ABIs, 10 required features.

## Play Console (Wiz Dev profile, dev account 5669646636695105274)
- Before: Production 14 (5.2.0) "Available on Google Play", 178 countries, no pending changes; last published 2026-12-12. Store contact email field = valvetecho77@gmail.com (already set; no change needed).
- Release created on Production: name "15 (5.3.0)", AAB uploaded (one file), release notes in all 15 locales (en-US, ar, bn-BD, de-DE, es-419, fr-FR, hi-IN, id, ja-JP, ko-KR, pt-BR, ru-RU, th, tr-TR, vi; "Release notes provided for 15 of 15 languages"), staged roll-out 20 % (5 installs targeted).
- Saved, then Publishing overview "Submit 1 change for review" (only item: "15 (5.3.0) - Start staged rollout at 20%") → "Send changes for review" → status "Changes in review". Sent 2026-12-22.
- Listing, screenshots, graphics, icon, title, short/full descriptions: NOT touched (by instruction). Declarations, Data safety, privacy policy: no change.
- Production now shows: "Active · Staged release 15 (5.3.0) in review". 5.2.0 (14) stays live until review ends.

## Play recommendations (read after send, verbatim)
- Release 15 (5.3.0) dashboard: "1 action recommended".
  - "Improve your app's memory and performance with R8 optimization" — "Your R8 configuration could be causing higher memory usage and lower performance. Address the following to improve your app's optimization:" — "Optimized resource shrinking isn't enabled" — "Upgrade your Android Gradle plugin to version 9.0 or higher". (Not done this release: AGP 8.9.1 kept per plan §4; optimized resource shrinking not enabled.)
- Edge-to-edge: NO edge-to-edge items on release 15. On release 14 (5.2.0) the dashboard still listed "Edge-to-edge may not display for all users" and "Your app uses deprecated APIs or parameters for edge-to-edge" (both cleared for 15 by WizEdgeToEdge).
- Bundle warning (pre-send): "This App Bundle contains native code, and you've not uploaded debug symbols" (known: prebuilt AndroidX native libs; nothing to extract, see store-assets/evidence/native-symbols.md). Did not block the send.

## Checks
- store-assets/PRE_PUBLISH_CHECK.md: no FAIL, no unmarked line (NOT TESTED / NOT DONE items are marked as such).
- Built with Sonnet: build PASS, 134/134 tests (from SONNET_TO_HAIKU.md); CI build verified by Haiku as above.
- Versions: versionCode 15 > previous Play code 14.

## Issues / not done
- Review not finished: status "in review". Production raise 20 % → 100 %: due 3 days after approval if vitals clean (approval date unknown; recorded in WIZAPPS_PUBLISHED.md). No Production access draft needed (Production already live for this app).
- Standard debt (not in this release): offline map area (OSM tile policy), idle CPU reduction, S1/S4/S9/S11/S12 items per STATUS.md.
- R8 item above (AGP 9.0 / optimized resource shrinking) not addressed in 5.3.0.
- Tooling note: the first push attempt returned a gate message without output; the identical push was retried once and succeeded (origin/main = ed8428d).

## Commits
- Wiz-GPS-Camera main: ed8428d (merge) + this report commit.
- wiz-labs-handoff main: WIZAPPS_PUBLISHED.md (GPS Camera row only; CRLF kept).