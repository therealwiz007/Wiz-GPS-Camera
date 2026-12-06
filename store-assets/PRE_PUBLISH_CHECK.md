# Pre-publish check: Wiz GPS Camera 5.1.0 (13), icon + store tags only

Release type: **fix-only style, icon-only** (no code, permission, data or UI change). Per PRE_PUBLISH_CHECKLIST: steps 1, 2, 11, 12 required; others N/A or re-checked as below. Filled by Opus 2026-12-06 (the Sonnet step was not run for this release). User authorised push + Production 100 % in chat.

| Step | Mark | Evidence / reason |
|---|---|---|
| 0 Run | PASS | Opus session; Haiku publishes; no manual hand-off. |
| 1 Repo + version | PASS | main c431d87 (parent d21494a, base b297bd7); versionCode 12 -> 13, versionName 5.0.1 -> 5.1.0 in app/build.gradle.kts; README section + fastlane changelogs/13.txt in 15 locales (48 chars); applicationId com.wizlabs.gpscamera; target/compileSdk 36 unchanged; nothing secret committed. |
| 2 Build + signing | PARTIAL | Debug build PASS (`:app:assembleDebug`, 2026-12-06). Release AAB signer CN=Wiz Labs + versionCode 13: **Haiku must verify on the CI AAB** (NOT DONE until CI runs). No dependency changes. |
| 3 Wiz Standard rows | N/A | Icon-only; S8 (icon) touched, rest unchanged, no regression expected (code diff = drawable XML only). Standard debt unchanged. |
| 4 Gates + premium bar | N/A | No UI/runtime change. |
| 5 Visual + craft | N/A | No screen change. |
| 6 Words + localisation | N/A | No string change except changelog text. |
| 7 Brand | PASS (partial) | Icon text-free, adaptive + monochrome + splash updated; concepts in store-assets/icon-concepts/v5-v7 with 48 px comparison (v7/sheet.png). NOT TESTED: real-device light/dark/themed launcher check, aperture lines may look thin. |
| 8 Store art | PARTIAL | 512 icon (store-assets/icon-512.png) and feature graphic regenerated with new icon; fastlane icon.png replaced. NOT DONE/Haiku: check the 8 screenshots for the old reticle icon and upload art to every listing. |
| 9 Growth + listing | PASS | Play store tags set 2026-12-06 to Camera, Maps & navigation, Photography, Tools (was Tools only); title/description unchanged. |
| 10 Privacy + Play forms | N/A | No permission or data change; policy unchanged. |
| 11 Testing | PASS | `:app:testDebugUnitTest` 89 tests, 0 failures. Emulator/phone checks NOT TESTED (icon-only, no behaviour change). |
| 12 Play Console | PENDING | Haiku: CI AAB, art upload, Production 100 %, report. |
| 13 After release | PENDING | Day-7 review per PLAN §5.8. |
