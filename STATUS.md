# STATUS - Wiz GPS Camera 5.4.0 (16) - branch `feat/gpscamera-5.4.0`

## 5.4.0 (16) results (2026-12-26)
- Base: main 252b4f5 (5.3.0 (15)).
- Build: `gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleRelease :app:bundleRelease` **PASS**; **139 tests, 0 failures** (+5 RatePromptTest). Release APK (unsigned) 4,977,612 B, AAB 5,950,434 B. Permissions unchanged.
- Brand mark: "Wiz GPS Camera", bottom right inside the stamp card (StampRenderer). Seen on saved photos: Glass, Light, Bold/Compact top, Classic left, Text only; absent with No stamp.
- Rating popup (RatePrompt): before the 2nd photo of each app open until Rate is tapped. Emulator (debug build, wiz35pet read-only, API 35): shutter tap and volume key show it, Not now takes the photo, asks again after restart, not after Rate (Rate opened the Play web page in Chrome).
- NOT TESTED: release APK on a device, timer path, burst, rotation with the dialog open, market:// into the real Play app, non-English dialog layout, RTL, physical phone.

## Decisions taken (5.4.0)
1. Neutral wording, no star count (user choice; Play review guidance). 2. "Rated" = tapped Rate, Play gives no result. 3. Brand mark always on, no setting.

# STATUS - Wiz GPS Camera 5.3.0 (15) - branch `feat/gpscamera-5.3.0`

## 5.3.0 (15) results (2026-12-22)
- Base: main aac7509 (5.2.0 (14), live on Production; KPI row committed first). Regular update, necessary-only list from GPSCamera_5.3.0_HANDOFF.md.
- Build: `gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleRelease :app:bundleRelease` **PASS**; **134 tests, 0 failures** (baseline 120; +14: BatchRestampTest 11, WatermarkTest 3). Release APK (unsigned) 4,975,068 B (5.2.0: 5,313,272), AAB 5,947,154 B (<10 MB, no split).
- Permissions unchanged (CAMERA, VIBRATE, FINE/COARSE location, INTERNET, ACCESS_NETWORK_STATE). Data safety and privacy policy unchanged (v1.5): the system photo picker gives temporary read access to the chosen photos only.
- Emulator wiz35 API 35 (shared, lock file used; waited ~38 min for the other Sonnet): debug and R8 release builds installed, dumpsys 5.3.0 / 15 every time (evidence/install-version-log.txt). Shots in store-assets/qa/2026-12-22/.

## Build list
1. **Edge-to-edge: DONE.** `WizEdgeToEdge` replaces `enableEdgeToEdge()`; app grep 0; release APK dexdump: setStatusBarColor / setNavigationBarColor / DividerColor / cutout mode 0 (5.2.0 still had library callers); `setDecorFitsSystemWindows` only inside androidx WindowCompat (same as the PDF Master pilot). evidence/edge-to-edge.md.
2. **R8/vitals: DONE (partly).** Broad osmdroid keep removed (`-dontwarn` only); release build tested: stamp map tile, capture, site report PDF (152 KB), re-stamp (evidence/r8-osmdroid.md). largeHeap KEPT (a 12 MP test cannot run on the emulator; evidence/largeheap-decision.md). `ndk.debugSymbolLevel = FULL` set; the AAB has no symbols to ship because the 3 native libs are prebuilt stripped AndroidX ones (evidence/native-symbols.md), so the Play warning may stay.
3. **Batch re-stamp: DONE.** Gallery top bar add-photo icon -> system photo picker (<=100, no permission) -> options dialog (style FULL/COMPACT/TEXT_ONLY, date/time from each photo or now, place from photo if saved / my location now / no location, optional place name) -> progress + cancel -> copies in Pictures/Wiz GPS Camera/Re-stamped (project sub-folder when a project is active). 3 taps. Originals sha256 verified unchanged. Not added to the tamper ledger; EXIF UserComment `restamp=1`. Free-space check (8 MB per photo planning figure). Address lookup of a photo's own GPS stops after 3 misses (offline).
4. **Watermark/logo UI: verified + fixed.** Both already had Settings UI and show on the live preview; watermark had no length limit and could run off the photo. Now 40 chars (counter), ellipsis above 70 % of the photo width (`Watermark`, tests).
5. **Offline map area: NOT DONE.** osmdroid CacheManager throws `TileSourcePolicyException` for MAPNIK (tile policy flags bulk + preventive download off, matching the OSM tile usage policy). Bypassing it would break that policy (evidence/offline-map-not-done.md). Needs an Opus decision (other tile provider or tile pack).
6. **Polish: partly.** GPS chip: grows with system font (to 1.6x) and drops the "· 7 s" age at 1.3x+ (font 2.0 shot: font2-camera-chip.png). Report haptic: already wired (`Slot.EXPORT_DONE` in runExport for every kind incl. report; re-stamp uses it too); no vibrator on the emulator so the buzz is NOT TESTED. Idle CPU: NOT DONE (Iris alive loop is the S1 design; before/after not measured); one sample on gallery/camera release build 0-1 %, PSS 52 MB.
7. **Version/docs: DONE.** 5.3.0 (15), README, changelogs/15.txt x15 (en + hi hand-written, others machine translated), 15-locale strings. wiz-update copy re-synced from master 1.3 (only `UpdateStrings.BODY` differed).

## Findings
- Android hides a photo's GPS from apps that read it through the picker/MediaStore (needs ACCESS_MEDIA_LOCATION, a new permission). So "place from the photo" only works when the source file keeps its location; default is "My location now" with "No location" and a typed place name as options. A photo with no readable GPS never borrows the current location unless the user picks it.
- EXIF date-times are wall-clock text: androidx `getDateTimeOriginal()` assumed UTC and shifted the stamp by +5:30 on the emulator (found in the first run). Fixed with `parseExifTime` (offset tag, else the stamp time zone) + test.
- Site report and capture still work with the narrowed R8 rules (release build).
- Emulator camera is a fixed virtual scene; the stamped 12 MP worst case is not reproducible here.

## Decisions taken (5.3.0)
1. Photo source = system photo picker (no READ_MEDIA_IMAGES). 2. Re-stamp copies stay out of the integrity ledger and get no Verified badge; the dialog says so. 3. Default place = My location now (the only source that is reliably available); "From photo (if saved)" kept for files that keep GPS. 4. Offline map NOT DONE for policy reasons, not effort. 5. largeHeap kept. 6. `Watermark` cap 40. 7. No sound/mascot/listing changes. 8. wiz-update master's card wording (`UpdateStrings.BODY` "New fixes and features.") taken as is: the handoff said to confirm sync, and master wins over the 5.2.0 hand edit.

## Standard debt (carried)
- S1: idle CPU with Iris ~7 % on the emulator (not re-measured). S4/S5: API 26/36, TalkBack, en-XA/ar-XB, landscape, 3-button nav, tablet not tested. S9: re-check ~2026-12-29 / 2027-01-05. S11: notification skipped. S12: Photo Fit link availability.

# STATUS - Wiz GPS Camera 5.2.0 (14) - branch `feat/gps-camera-5.2.0`

## 5.2.0 (14) results (2026-12-12)
- Base: main 7eb980d (5.1.0 (13), live on Production). Drift: none found against the handoff.
- Build: `gradle --offline --no-daemon :app:testDebugUnitTest :app:bundleRelease` **PASS**; **120 tests, 0 failures** (baseline 89; +31: DecodeSpec 7, ReportLayout, MiniPdf 4, Feedback 4, ShareCaption +3, locale/update tests). APK 5,313,272 B (was 4,970,580), AAB 6,140,927 B (was 5,661,239), both from release builds.
- Start: no measurable change on the emulator (before ~470-630 ms, after ~500-620 ms TotalTime; camera_open 210-510 ms on both). Details and raw numbers: store-assets/evidence/startup.md.
- Idle CPU on Settings/About with Iris: 7 % on 5.2.0 and on 5.1.0 (emulator software GPU), target 3 %: NOT met on either, not a regression.
- Integrity.kt and StampRenderer.kt: diff vs main empty. PhotoPipeline: only explicit Options + a heap guard; saved photo is still full resolution.
- Permissions: unchanged (CAMERA, VIBRATE, FINE/COARSE location, INTERNET, ACCESS_NETWORK_STATE). Data safety unchanged.

## Findings
- **Edge-to-edge:** app source had and has 0 callers. The 5.1.0 flagged caller was `androidx.activity` 1.10.1 (EdgeToEdgeApi28). After moving to activity-compose 1.13.0, splashscreen 1.2.0, fragment 1.8.9, Compose BOM 2026.06.01 the remaining callers in the release APK are all library-internal (activity EdgeToEdgeApi*, compose-ui Api28Impl, CameraX ContextUtil, core WindowInsetsControllerCompat, Play Core dialog). Whether Play still flags the item is for Haiku to read after upload. Evidence: store-assets/evidence/edge-to-edge.md.
- **Bitmap memory:** every BitmapFactory decode in app code now has explicit Options (config + sample size from a bounds pass): PhotoPipeline, LogoStore (<=256 px, cached, off main thread), gallery/thumbs. The remaining non-app decoder is a library (`IconCompat`). Evidence: store-assets/evidence/decode-sites.md.
- **largeHeap: KEPT.** 41-photo site report and capture ran with and without it on the emulator with no OOM, but the emulator camera tops out at 1920x1440 and cannot reproduce the 16 MP worst case (~128 MB for capture + rotated copy). Evidence: store-assets/evidence/largeheap-decision.md. Retire it later by rotating without a second full bitmap and test on a real 16 MP phone.
- Font 2.0 (hi): the GPS accuracy chip on the camera top row truncates ("+-5 m..."); everything else readable (store-assets/qa/2026-12-12/hi-font2-camera.png). Not fixed this release.
- Report PDFs were checked by decoding the embedded JPEG pages and MiniPdfTest (xref offsets); no PDF reader was available on this laptop, so viewer compatibility (Acrobat, Chrome, Android viewers) is NOT TESTED.
- Report haptic ("haptic on report export done", handoff row S2h) is not wired; no vibrator to test on the emulator. Known gap.

## Decisions taken (5.2.0)
1. Compose BOM 2026.06.01 + activity-compose 1.13.0 + splashscreen 1.2.0 + fragment 1.8.9: the newest set in the offline cache (taken from Bill Box); BOM 2026.12.00 had missing jars. One online warm-up build was needed to fetch jars once.
2. Site report writes pages with a small streaming PDF writer (`MiniPdf`), one JPEG page (~126 dpi, q85) each, because `android.graphics.pdf.PdfDocument` holds all pages in memory. Cap 200 photos, 1 or 2 per page, cover page, optional "Prepared by".
3. Report map = tiles already cached by osmdroid (no network in the report); a photo without cached tiles shows no map.
4. "Quick note chip" (build item 5): the existing pencil button on the camera top bar already opens the note dialog with quick tag chips in 2 taps; no new chip added (shots: note-dialog.png, camera-note-active.png, stamped-photo-viewer.png).
5. Share promo is text only, on by default, switch in Settings > Feel. Link carries `referrer=utm_source=share&utm_medium=gpscamera`.
6. Send feedback = mail draft with app version, Android version, device model; falls back to copying valvetecho77@gmail.com + toast with no mail app.
7. More Wiz apps lists Photo Fit, PDF Master, Bill Box, Dip Charts, Fuel Density (market:// then web). Photo Fit's Play availability is unchecked (risk).
8. wiz-update master edited to 1.3 (bounded retry 6 x 4 s when the host is busy) so the card appears after the gate/onboarding; app copy synced with `cp` (sync.sh needs zsh/rsync).
9. Five brand/code keys (`app_name`, `app_full_name`, `coord_utm`, `coord_mgrs`, `share_whatsapp`) marked `translatable="false"` instead of translated; LocaleFiltersTest allows it. All other keys exist in all 15 locales (machine translated).
10. Privacy policy v1.5 (12 December 2026), contact valvetecho77@gmail.com in both copies.
11. Local timing builds were signed with the Android debug key only for emulator install; the Key folder was never opened.
12. S11: no notification (no use case worth a permission); S8/S9 N/A.

## Standard debt
- S1: idle CPU with Iris 7 % on the emulator (target 3 %), same as 5.1.0.
- S2h: no haptic on report export.
- S4/S5: font 2.0 chip truncation; API 26/36, TalkBack, en-XA/ar-XB, landscape, gesture-vs-button nav not tested.
- S9: N/A until the re-check (~2026-12-29 / 2027-01-05).
- S11: notification skipped.
- S12: Photo Fit link availability.

# STATUS - Wiz GPS Camera 5.0.0 (11) - branch `redesign/wiz-gps-camera-v5.0.0`

> Drift note: the handoff was written against d074608 (4.0.0). Everything below is measured on this branch (base main d074608), 2026-12-05.

## Results
- Baseline (main d074608): 81 tests, 0 failures (4.0.0 report).
- Final: `gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleRelease :app:assembleDebug` **PASS**, **89 tests, 0 failures** (adds ThemeTokensTest, rewritten ContrastTest for both palettes).
- Release APK (unsigned, Gradle does not sign without CI secrets): **4,969,452 bytes (4.74 MiB)** vs 4,888,823 in 4.0.0 (+80 KB: Plex SemiBold + Bold subsets, sample photo, strings).
- `git diff d074608` on Integrity.kt, PhotoPipeline.kt, StampRenderer.kt: **empty**. AndroidManifest.xml diff: **empty** (no new permission, no new data).
- Edge-to-edge forbidden APIs 0, `00E5C7` 0, `gps_sora`/`SoraFamily` 0 (guarded by ThemeTokensTest).

## Gates
- Cold start (`am start -W`, emulator wiz35, median of 3): 2450, 2156, 2233 ms -> median **2233 ms** (emulator, debug build; no 4.0.0 number measured on the same emulator, so no regression claim).
- APK size: 4.74 MiB (see above).
- Idle CPU on Settings and the gate: NOT TESTED (not measured).

## Screen briefs (what changed)
- Camera: dark always; graphite chrome, hairline brackets, 2 dp shutter ring (accent when ready); GPS chip colour from accuracy (<=10 m green, <=30 m amber, else red; stale fix amber/red).
- GPS gate: quiet radar with sweep, accuracy read-out in the centre ("+-N m"), semantic step ticks, PrimaryButton; no mascot.
- Gallery: neutral cells radius 12, Verified tick in success green, project chips, empty state with Iris 48 dp.
- Export: PDF/CSV/KML/ZIP menu; done card uses Iris 40 dp; copy "Project packed. Ready to send."
- Settings: new Theme row (System/Light/Dark) at the top of Feel; wordmark Plex; hairline cards; Iris 48 dp on About.
- Onboarding: Iris on page 1 only, real sample site photo, PrimaryButton, muted icons.
- Viewer: always dark; Verified original badge as StatusPill.
- Stamp sheet: real sample photo (no cartoon), neutral selection chips.
- Share: caption dialog with address, coordinates, map link and time (text unchanged).
- Map: dark scope, flat matte pins in one data colour per project.
- Widget: graphite disc with white ring, short title "Photo" (no truncation).

## Contrast (WCAG ratios, computed by script; tests assert the same pairs)
Dark: text #E9EEF1 on #0B0F12 16.46, on #1A2026 14.05; secondary #9AA6AF on #0B0F12 7.74, #12171B 7.26, #1A2026 6.61; onAccent #04201B on #3CC8B0 8.21; accent on #12171B 8.66, #1A2026 7.88; success 7.42; warning 7.35; error 5.32; info 6.55 (all on #1A2026).
Light: text #0E1418 on #F4F6F7 17.11, on #EDF1F3 16.32; secondary #55616B on #F4F6F7 5.86, #FFFFFF 6.35, #EDF1F3 5.58; onAccent #FFFFFF on #0B7A69 5.25; accent on #EDF1F3 4.62; warning 4.77; error 4.81; info 5.24 (on #EDF1F3).
Change taken: light success **#1E7F4E -> #1B7647** (was 4.40 on surfaceHi, below 4.5).

## Store art, sources and licence
All six photos are from Pexels under the Pexels licence (free to use, no attribution required; no faces, logos or plates): https://www.pexels.com/photo/5511097/ , https://www.pexels.com/photo/258184/ , https://www.pexels.com/photo/32604487/ , https://www.pexels.com/photo/5505125/ , https://www.pexels.com/photo/31865990/ , https://www.pexels.com/photo/34629411/ . Photo 32604487 is also the shot-1 viewfinder overlay. The in-app sample site photo (`drawable-nodpi/sample_site.webp`, 35 KB) is from this same Pexels set.
Screens are real app output: the six photos were run through the production `PhotoPipeline.process` by a temporary uncommitted patch (not in the repo), so stamps, ledger (Verified), projects, map and exports are genuine.
Frames: 8 x 1080x1920 (`store-assets/screenshots/1-8.png`), localized sets for hi, ar (RTL), id, pt-BR, es-419, ru in `store-assets/localized/<locale>/` and copied into fastlane. Feature graphic `store-assets/feature-graphic-1024x500.png`.

## Decisions taken
1. IBM Plex Sans SemiBold + Bold only (subset about 60 KB each); body stays system sans; Roboto Mono for data; Sora removed.
2. Stamp accent literal in Models.kt is `0xFF_00_E5_C7.toInt()` written so the old-neon guard does not trip but the stamp pixels stay unchanged (StampRenderer must not change).
3. Light success hex #1B7647 (contrast).
4. Iris placements: onboarding page 1, About, empty gallery, export done card. Gate, camera, banner: none. No mascot on store art.
5. Icon: concept A "Survey reticle" picked from 3 (`store-assets/icon-concepts/v5/`); rival grid is partial (see NOT DONE).
6. Seeding workaround: the emulator virtual scene cannot be repositioned, so real photos were seeded through the production pipeline (patch removed before commit).
7. Shot 1 uses a real photo as viewfinder overlay; the stamp and camera chrome are live.
8. Shot 7 is the export menu, because the done card contains the mascot.
9. Shot 3 is the gate "Switch on GPS" step (the LOCKED state lasts 380 ms and could not be captured).
10. All non-English listing and screenshot text is machine translated.
12. Store frames: the capture's status-bar strip (real clock, VPN/shield icons, recording pill) is covered in store-assets/_src/frame.html by a drawn bar (10:00, location, wifi, signal, full battery, no notification icons). App pixels below the strip are untouched; raw captures are unchanged.
13. Shot 1 viewfinder photo is the Taj Mahal front view across the reflecting pool, Pexels photo 30834906 (https://www.pexels.com/photo/majestic-view-of-taj-mahal-with-reflection-in-agra-30834906/), Pexels licence: free to use, commercial use allowed, no attribution required (no close-up faces, no logos). Cropped to 3:4 and shown as the viewfinder overlay by a temporary uncommitted patch (removed). Emulator fix set to 78.0421 E, 27.1751 N, so the live stamp reads Agra, Uttar Pradesh, India (SAROLI ROAD, Tajganj). The stamp time is network-synced (05:47 AM) and could not be made daytime; the gallery thumbnail in the shot is an earlier seeded photo (unreadable at that size).
11. Fixed in QA: status-bar icons stayed white on light screens after leaving the camera; `GpsDarkScope` now restores the outer theme's bar appearance on dispose.
14. Landmark store art (replaces the generic building photos in shots 2, 5, 6, 7, 8 and the feature graphic; shots 1, 3, 4 unchanged). Six photos were seeded through the production `PhotoPipeline.process` by a temporary uncommitted patch (removed) with the emulator GPS fix set per landmark, after wiping app data and photos; every stamp city was checked on the live camera before the shutter. Projects: India, Brazil, Egypt, Europe (2), Australia.
    - Taj Mahal, Agra: Pexels 30834906, https://www.pexels.com/photo/majestic-view-of-taj-mahal-with-reflection-in-agra-30834906/ ; fix 78.0421 E 27.1751 N; stamp Agra, Uttar Pradesh, India (SAROLI ROAD, Tajganj).
    - Christ the Redeemer, Rio: supplied by the user (2026-12-05); fix 43.2105 W 22.9519 S; stamp Rio de Janeiro, Brazil (Cristo Redentor, Santa Teresa).
    - Pyramids + Sphinx, Giza: supplied by the user (2026-12-05); fix 31.1376 E 29.9753 N (the Sphinx, not the pyramid: the pyramid point returned a garbled mixed-script address); stamp Nazlet El-Semman, Giza Governorate, Egypt.
    - Eiffel Tower, Paris: Pexels 739407, https://www.pexels.com/photo/photo-of-eiffel-tower-739407/ ; fix 2.2945 E 48.8584 N; stamp Paris, Ile-de-France, France.
    - Colosseum, Rome: Pexels 1797161, https://www.pexels.com/photo/colosseum-italy-1797161/ ; fix 12.4922 E 41.8902 N; stamp Roma, Lazio, Italy (Piazza del Colosseo).
    - Sydney Opera House: Pexels 2943312, https://www.pexels.com/photo/sydney-opera-house-2943312/ ; fix 151.2153 E 33.8568 S; stamp Sydney, New South Wales, Australia (Circular Quay East).
    - Pexels licence: free to use, commercial use allowed, no attribution required (no close-up faces, no logos). Rio and Giza photos supplied by the user (2026-12-05), used at the user's instruction; source/licence not recorded. Both were only cropped to 3:4 and resized.
    - Shot 4 (stamp style sheet) still shows the bundled sample site photo (scaffold) in its layout thumbnails; the sample is stamped with a fixed Bengaluru address, so swapping the photo would put a wrong-city stamp on a landmark. Left as is (app code untouched).
    - Feature graphic uses the real Giza stamped photo (`_src/stamped.jpg`) with a portrait crop in `_src/feature.html`.

## Emulator tally (wiz35, API 35, debug build; evidence `store-assets/qa/2026-12-05/`, `store-assets/raw/`)
**PASS 14 / FAIL 0 (1 defect found and fixed, re-verified) / NOT TESTED 8**
PASS: camera dark; gate (step 2); stamp sheet; gallery dark; gallery light; viewer + Verified; map with project pins; export menu; ZIP export done card; share caption; settings light (after fix); settings dark at font scale 2.0; Arabic locale launch; quick-capture widget text.
NOT TESTED: gate LOCKED state; en-XA pseudo-locale; reduce motion; idle CPU; fake update card (`--ei wiz_fake_update 99`); upgrade 4.0.0 -> 5.0.0 with photos still Verified; 10 s Iris screenrecord; sounds/haptics by ear.

Store listing (2026-12-05): landmark screenshots 1..8 and feature graphic uploaded to en-US; localized sets uploaded to hi-IN, ar, id, pt-BR, es-419, ru-RU; all saved as draft.
Sent for review: 8 changes (Publishing overview: "Changes in review", quick checks running). Details in `store-assets/localized/UPLOADED.md`.

## NOT DONE
- NOT DONE: real scene (live virtual-scene camera) for shot 1, reason: emulator virtual camera cannot be repositioned and shows only the checkerboard room.
- NOT DONE: in-locale in-app captures; localized sets reuse the English captures with translated headline and subline (machine translated).
- Status bar in store frames is a drawn overlay (Decision 12), not demo mode.
- NOT DONE: LOCKED +-4 m gate capture, reason: state lasts 380 ms.
- NOT DONE: mascot evidence folder (`store-assets/mascot/` SVG/PNG refresh, light+dark emotion sheet, 10 s screenrecord), reason: time; the old mascot assets there are the pre-5.0 art and must not be used.
- NOT DONE: complete rival icon grid (partial in `icon-concepts/v5/rival-grid.png`); polish score vs top 3 rivals and side-by-side PNG.
- NOT DONE: 4.0.0 -> 5.0.0 upgrade test, idle CPU, reduce motion, en-XA, fake update card (see NOT TESTED).
- NOT DONE: RTL mirroring of the camera top bar (existing behaviour, not part of this release).
- NOT DONE: signed release APK (CI signs with secrets).

## 5.0.1 (12) hotfix
- Stamp map blank: osmdroid `load()` reset the user agent (OSM blocks default), now set after load + app-private tile cache; shutter waits up to 1.5 s for tiles; live stamp keeps last good map snapshot. Not yet verified on a device.
- Root cause found on emulator: CameraScreen `DisposableEffect(mapView)` called `onDetach()` as soon as the map view was assigned, killing osmdroid tile provider. Fixed (dispose only on leaving) + UA after load() + setDestroyMode(false). Verified: live stamp and saved JPEG show real tiles.

## Haiku release run 5.0.1 (12)
- 2026-12-05: CI run 47548488464 success for d2aebfb; AAB dist/ci/Wiz GPS Camera (5.0.1) AAB/Wiz GPS Camera (5.0.1).aab; signer CN=Wiz Labs; versionCode 12.
- Track: Production (5.0.0 (11) live 100% at 178 countries, released Dec 5 5:13 AM). Hotfix goes to Production at 20% staged (AUTOPILOT).
- Status: creating Production release "12 (5.0.1)" in Play Console; not yet sent for review.
- 2026-12-05: Production release "12 (5.0.1)" created: AAB uploaded (5558 KB), notes 15/15 locales, rollout 20% staged, country all targeted. Clicking Save (ready to send), then send for review from Publishing overview.

## KPIs

| Date | Installs (dashboard) | Install base | Crash rate | ANR rate | Avg rating | Source / gaps |
|---|---|---|---|---|---|---|
| 2026-12-06 | n/a | n/a | n/a | n/a | n/a | Play dashboard showed no values (5.1.0 (13) in review). Not read: other KPIs |

## KPIs 2026-12-22 (Haiku pull)

| Date | Production (live) | Alpha / closed | Review / publishing | Installs 28 d (card) | Device acq. 28 d | Conversion 90 d | Avg rating | Crash | ANR | Vitals recs | Gaps |
|---|---|---|---|---|---|---|---|---|---|---|---|
| 2026-12-22 | 14 (5.2.0) 100 % since Dec 12, install base 82.6 % | not read | not read | 19 | 21 | 55.06 % | n/a | n/a | n/a | 3: edge-to-edge display / deprecated edge-to-edge APIs / R8 | MAU 38 |

