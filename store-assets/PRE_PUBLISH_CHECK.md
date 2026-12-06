# Pre-publish check: Wiz GPS Camera 5.1.0 (13), icon + store tags only

Release type: **fix-only style, icon-only** (no code, permission, data or UI change). Per PRE_PUBLISH_CHECKLIST: steps 1, 2, 11, 12 required; others N/A or re-checked as below. Filled by Opus 2026-12-06 (the Sonnet step was not run for this release). User authorised push + Production 100 % in chat.

| Step | Mark | Evidence / reason |
|---|---|---|
| 0 Run | PASS | Opus session; Haiku publishes; no manual hand-off. |
| 1 Repo + version | PASS | main c431d87 (parent d21494a, base b297bd7); versionCode 12 -> 13, versionName 5.0.1 -> 5.1.0 in app/build.gradle.kts; README section + fastlane changelogs/13.txt in 15 locales (48 chars); applicationId com.wizlabs.gpscamera; target/compileSdk 36 unchanged; nothing secret committed. |
| 2 Build + signing | PASS | Debug build PASS (`:app:assembleDebug`). CI run 47606827073 (Wiz GPS Camera - Production APK and AAB, main 7eeb700) success. AAB `dist/ci/Wiz GPS Camera (5.1.0) AAB/Wiz GPS Camera (5.1.0).aab`, SHA-256 7997359f5653c03c4bff67e369cbec3023e5db19575000308cfbcfe02030af07, jarsigner: X.509 CN=Wiz Labs (verified), aapt2 badging: com.wizlabs.gpscamera versionCode 13 versionName 5.1.0 targetSdk 36 minSdk 29. No dependency changes. |
| 3 Wiz Standard rows | N/A | Icon-only; S8 (icon) touched, rest unchanged, no regression expected (code diff = drawable XML only). Standard debt unchanged. |
| 4 Gates + premium bar | N/A | No UI/runtime change. |
| 5 Visual + craft | N/A | No screen change. |
| 6 Words + localisation | N/A | No string change except changelog text. |
| 7 Brand | PASS (partial) | Icon text-free, adaptive + monochrome + splash updated; concepts in store-assets/icon-concepts/v5-v7 with 48 px comparison (v7/sheet.png). NOT TESTED: real-device light/dark/themed launcher check, aperture lines may look thin. |
| 8 Store art | PASS | 512 icon and feature graphic uploaded to Play default listing (Store listings > Default, saved as draft; "1 of 1 assets", old Dec 5 files removed). All 15 translated listings checked: they show the Dec 6 icon and feature graphic, none has own stale graphics. 8 phone screenshots (store-assets/screenshots/1-8.png, contact sheet checked): no reticle icon visible (only a map pin in-app), left unchanged. |
| 9 Growth + listing | PASS | Play store tags set 2026-12-06 to Camera, Maps & navigation, Photography, Tools (was Tools only); title/description unchanged. |
| 10 Privacy + Play forms | N/A | No permission or data change; policy unchanged. |
| 11 Testing | PASS | `:app:testDebugUnitTest` 89 tests, 0 failures. Emulator/phone checks NOT TESTED (icon-only, no behaviour change). |
| 12 Play Console | PASS | 5.0.1 (12) rollout completed to 100 % (Opus, "Staged rollout updated"). Release "13 (5.1.0)" created on Production: CI AAB uploaded (SHA-256 7997359f5653c03c4bff67e369cbec3023e5db19575000308cfbcfe02030af07, targetSdk 36), release notes "New app icon: a pin with a camera lens on a map." for 15 of 15 languages, rollout 100 % all countries (not staged). Saved, then sent via Publishing overview: "Submit 1 change for review" (Start full rollout, 13 (5.1.0)); now "Changes in review" 2026-12-06. Only warning: no debug symbols uploaded for native code (non-blocking, not changed). Listing art draft: no separate pending change appeared in Publishing overview. |
| 13 After release | PENDING | Day-7 review per PLAN §5.8. |
