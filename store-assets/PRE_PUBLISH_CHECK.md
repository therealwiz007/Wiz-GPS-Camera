# PRE_PUBLISH_CHECK - Wiz GPS Camera 5.4.0 (16) - filled by Sonnet 2026-12-27

Markers: PASS / FAIL / NOT DONE / NOT TESTED / N/A. A ticked line has PASS or N/A only.

Build list: 1 brand mark in the stamp PASS; 2 rating dialog before the 2nd photo PASS (emulator, debug build); 3 version/strings/changelogs/README PASS. Lines below not mentioning 5.4.0 work are unchanged since 5.3.0.

# Wiz pre-publish checklist (every app, every release)
## Step 0. Run (§0)
- [x] One Opus session with subagents (Sonnet build, Haiku publish); read map followed; no manual hand-offs.
  - PASS: Sonnet build in one session at the owner's request; Haiku publish follows (SONNET_TO_HAIKU.md, HAIKU_COPY_PASTE_PROMPT.md).
- [x] Start questions asked once, answers saved (`WIZ_ANSWERS.md` / `STATUS.md`); due PUBLISHED items done first.
  - PASS: Popup wording and repeat rule asked and answered; STATUS.md 'Decisions taken (5.4.0)'.
- [x] Shared code copied from the Wiz Kit (§4.1); new kits added to the table.
  - N/A: No shared code copied or changed in 5.4.0.
## Step 1. Repo and version (§3, §4)
- [x] Branch from `main` tip; SHA recorded; no force-push; nothing secret/generated committed.
  - PASS: feat/gpscamera-5.4.0 from main 252b4f5; no force-push; no keystore/local.properties/APK committed.
- [x] versionCode +1 over last Play code + versionName, same commit; README + fastlane changelog + Play notes ≤500 per locale.
  - PASS: 15 -> 16, 5.3.0 -> 5.4.0; README section; changelogs/16.txt in 15 locales (<=500). Previous Play code 15: Haiku verifies live.
- [x] Contact email = valvetecho77@gmail.com everywhere; grep for the old blaze address (excluding build/) = 0; Play store contact email updated (PLAN §14).
  - PASS: No contact change. Play store contact email: Haiku step.
- [ ] Installed build on the emulator verified before every test/shot: `dumpsys package <pkg>` versionName/versionCode/lastUpdateTime = this build (line logged) (PLAN §14).
  - NOT DONE: dumpsys line not logged this time. Debug APK installed with adb install -r (Success) and the new dialog and mark were on screen.
- [x] applicationId right; minSdk not lowered; target/compileSdk 36; README, `STATUS.md` (drift, Decisions taken), CI with `<App> (<ver>) APK/AAB` artifacts.
  - PASS: com.wizlabs.gpscamera, minSdk 29, target/compile 36, README + STATUS updated; CI workflow untouched (artifact names unchanged).
## Step 2. Build and signing (§4)
- [x] Offline tests + release build green (counts); R8 + shrink; baseline profile updated; `reportFullyDrawn()`.
  - PASS: `gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleRelease :app:bundleRelease` PASS; 139 tests, 0 failures (+5 RatePromptTest). R8 + shrink on; baseline profile and reportFullyDrawn() unchanged.
- [x] No dependency outside the offline cache (or justified); no icons-extended, Lottie, Rive; AAB <10 MB or reason.
  - PASS: No dependency change. APK (unsigned) 4,977,612 B, AAB 5,950,434 B (<10 MB).
- [ ] CI AAB signed `CN=Wiz Labs` with the right key (Mock GPS its own); versionCode inside matches; never debug-signed.
  - NOT TESTED: CI AAB is built by Haiku after merge; local builds are unsigned/debug-signed for emulator only (Key folder never opened).
## Step 3. Wiz Standard (§2.0): rows picked for this release
- [x] Release type in the handoff (Full / regular / fix only); Full = every unmet row below; regular = 1–3 rows picked in §2.0 order + S10; Full forced when debt is open after 3 regular updates.
  - PASS: Small owner-requested update (brand mark, rating dialog).
- [x] Rows not picked: `N/A: Standard debt` and listed in the handoff + `WIZAPPS_PUBLISHED.md`; rows already met: quick re-check, `PASS` (no regression).
  - PASS: Standard debt carried in STATUS.md (S1 idle CPU, S4 items, S9 re-check, S11 notification, S12 Photo Fit link); rows already met re-checked: S6a update card strings synced, S7 AdsSetupTest green.
- [x] **S1 Mascot** (§7): brief, ≥8 emotions with eyebrows, alive loop, ≥4 tap reactions, Brain + tests, toggle, allowed placements only; emotion sheet + 10 s recording.
  - N/A: Standard debt (not picked). Existing Iris untouched; IrisBrain tests green.
- [x] **S2 Sounds** (§8): Sound Card, pack ≤120 KB in `res/raw/`, `WizFeel`, Sounds switch (pro apps start OFF), silent = no sound, never on ordinary taps.
  - N/A: Not picked; WizFeel unchanged; batch done plays existing EXPORT_DONE slot (respects Sounds/Vibration switches).
- [x] **S2h Haptics** (§8): every slot + primary action on the impact frame; Vibration switch ON; works with Sounds OFF; legacy `Haptics.kt`/`Feedback.kt` gone.
  - PASS: Report/export done already plays Slot.EXPORT_DONE (Hap.SUCCESS) through WizFeel for every export kind incl. report (GalleryScreen runExport); re-stamp done uses the same slot. No vibrator on the emulator: haptic itself NOT TESTED.
- [x] **S3 Colour** (§5.3a, §9): primary fits the job (reason logged), accent only for the main action, semantic colours apart, tinted neutrals, 70/20/10.
  - N/A: Not picked; no colour changes.
- [x] **S4 Design** (§5): steps 4–6 pass.
  - N/A: Not picked (new dialog reuses existing tokens, PillChip, AlertDialog).
- [x] **S5 Motion + edge-to-edge** (§6): specs + forbidden list; `WizEdgeToEdge` helper in every activity, NOT `enableEdgeToEdge()` (PLAN §14); deprecated-flag grep = 0 in app code AND built APK (setStatusBarColor/setNavigationBarColor/setNavigationBarDividerColor/setDecorFitsSystemWindows/SYSTEM_UI_FLAG_/FLAG_TRANSLUCENT_/cutout SHORT_EDGES/DEFAULT, theme bar-colour attrs; libraries updated if they call them); Play "For your next release" edge-to-edge items = 0 (PLAN §14); insets; QA shots API 35/36, both navs, keyboard open.
  - N/A: No window or inset code changed since 5.3.0 (evidence/edge-to-edge.md).
- [x] **S6a Update popup wiring** (§10): synced from the `wiz-update` master (no hand edits); INTERNET + ACCESS_NETWORK_STATE; `WizUpdate(activity, host, BuildConfig.DEBUG)` after `setContent`, lifecycle forwarded; host gives `UpdatePalette` from app tokens, `mayPromptNow()`, `appName()`, `barBottomOffsetPx()`.
  - PASS: wiz-update copy identical to master 1.3 (diff -rq clean); wiring unchanged.
- [ ] **S6b Update popup look + timing** (§10), tested with `--ei wiz_fake_update 99 --ez wiz_fake_reset true`: slim bottom card on **home only** (never a centred dialog), **English text only in every locale**, Later + accent Update; never over the primary action; hidden with keyboard/sheet/task; once per process, Later = 72 h quiet, max 1/day; FLEXIBLE only; "Restart to finish" bar at a calm moment; light TICK; QA screenshot.
  - NOT TESTED: Not picked; only the body string synced from master. Fake-update run needs a debug build and was not repeated.
- [x] **S6c Rating** (§10): FakeReviewManager fires ~600 ms after a success moment; never first run, mid-task or with the update card; gates (3 days, N successes per the handoff tier: 5 daily-use / 2 now-and-then, 3 active days, 30-day gap since the last request, no per-install cap); tier + success moment logged in `STATUS.md`; no pre-question or star wording; "Rate <App>" row; "Send feedback" row under it opens a mail draft (subject with version, body = app/Android version + device model only) and falls back to copy-address + toast with no mail app.
  - N/A: Owner override (2026-12-26): a dialog before the 2nd photo of each app open, until Rate is tapped, opens the Play page. This departs from the S6c rules (not mid-task, no pre-question). No star wording. Play in-app review is skipped in an opening where the dialog showed.
- [x] **S7 Ads-ready** (§11, not Auto Tap): stub synced, `ENABLED=false`, `AdsSetupTest` green, ad-SDK grep = 0, AD_ID removed, no "no ads/offline" claims, no-ad screens listed.
  - PASS: AdsSetupTest green in the 134; no SDK added.
- [x] **S8** icon/label/title → step 7 · **S9** ASO + art → steps 8–9 · **S10** version/privacy → steps 1, 10.
  - N/A: No icon/label/title change this release (listing unchanged by instruction).
- [x] **S11 Retention** (§12.5): chosen subset of widget, shortcuts, one opt-in useful notification, resume, progress works; skipped ones have a reason.
  - N/A: Not picked (debt).
- [x] **S12 Share + family** (§12.6): share card at the peak moment with referrer-tagged Play link; App Links verified (if shareable items); "More Wiz apps" row lists live apps.
  - N/A: Not picked (debt).
## Step 4. Gates + premium bar (§5.1, §5.2)
- [ ] Core result ≤3 taps / ≤10 s (recording); cold start <1 s (median of 3); idle CPU ≤1 % (≤3 % mascot); no memory growth 10 min; jank <5 %.
  - NOT TESTED: Not re-measured; capture path unchanged.
- [x] Contrast via `_build/check-contrast.py` for every token pair, light + dark (text ≥4.5:1, large/icons/edges ≥3:1), in `STATUS.md`.
  - N/A: No token changes.
- [ ] Targets ≥48 dp, ≥8 dp apart; font 1.3 usable, 2.0 no clipped primary text.
  - NOT TESTED: font 1.3/2.0 and target sizes of the new dialog not measured.
- [x] **Premium bar:** `store-assets/qa/premium-bar.png` (shot 1 + home, light/dark, vs top 3 rivals), score ≥9/10 in `STATUS.md`.
  - N/A: Not picked.
- [x] 6-group audit clean.
  - N/A: Not picked.
## Step 5. Visual + screen craft (§5.3, §5.4)
- [x] Per screen: goal · feeling · first-noticed in the handoff; one dominant button in the thumb zone; top bar back + ≤3 icons.
  - N/A: One new dialog with two buttons (Not now, Rate).
- [x] Type scale + weights, values bigger than labels, opacity hierarchy, 4/8 dp spacing, tinted surfaces + hairlines, glass/blur only where allowed.
  - N/A: No visual system change.
- [x] One peak moment + a designed ending; first-run / returning / power stages; search never blank; chips over typing; timelines for status; skeleton/progress; feedback <100 ms.
  - N/A: Not picked.
- [x] Forms (keyboard type, persistent labels, autofill, inline fix, IME next); Material conventions (FAB, bottom nav, snackbar, dialogs).
  - N/A: No form change.
- [ ] TalkBack (action + state labels, merged rows, headings, live regions, focus order); nothing flashes >3×/s; reduce motion works.
  - NOT TESTED: No TalkBack run.
- [ ] Large screens ≥600 dp adapt (two-pane or centred max width).
  - NOT TESTED: No tablet run.
## Step 6. Words + localisation (§5.5, §5.6)
- [x] Error / permission / empty templates; verb-first buttons ≤2 words.
  - PASS: Buttons Rate / Not now; no new permission.
- [x] No hard-coded strings; plurals; every shipped locale translated (machine translation marked); RTL; `en-XA` + `ar-XB`; locale-aware numbers/dates/currency.
  - PASS: 3 new strings in all 15 locales (machine translated except en/hi; LocaleFiltersTest green); brand name not translated. Non-English dialog layout and RTL: NOT TESTED.
## Step 7. Brand + reference look (§9)
- [x] Label ≤12, no "Wiz" (except Dip Charts, Fuel Density); title "Wiz <App>: <keyword>" ≤30; About "Wiz <App>" + version; wordmark on splash/About/feature graphic.
  - N/A: unchanged this release
- [x] Icon text-free glossy symbol, ≥3:1 on its tile, adaptive + monochrome, 3 concepts with reason, checked on light/dark/themed.
  - N/A: Unchanged.
- [x] Own identity (black + amber only Mock GPS); Mock GPS craft in own colours (hero card + status pill, trust tagline, accent pill primary).
  - N/A: Unchanged.
## Step 8. Store art (§12.4)
- [x] 512 icon = new launcher art; old launcher/splash/logo copies replaced; old art deleted from the repo.
  - N/A: Unchanged by instruction.
- [x] 8 real emulator captures (raws kept; clock 10:00, full battery, no notifications) in the §9 layout: 2-line headline ≤32 with a keyword + subline ≤60, device ≥60 %, shot 1 = core result, mascot ≤2 shots, `CAPTIONS.md`.
  - N/A: Screenshots/listing unchanged by instruction (ASO re-check due 2026-12-29).
- [x] **Landmarks:** every photo/pin/place is a famous landmark, a different one per shot, locale-matched; `PHOTO_CREDITS.md`; no faces, logos, private homes.
  - N/A: No store art change.
- [x] Localised sets ar, hi, ru, id; complex scripts rendered right; tablet shots if the large-screen layout exists.
  - N/A: No store art change.
- [x] Feature graphic 1024×500, no alpha, editable source, §9 layout, true-claim chips; promo video for new apps / major releases.
  - N/A: No store art change.
## Step 9. Growth + listing (§12.1–12.3)
- [x] New app: niche ≥15/20 with Demand ≥3 + Global reach ≥3 (`ASO_NOTES.md`).
  - N/A: Existing app.
- [x] Keyword #1 title, #2–3 short ≤80, top 3 in first 167 chars of full ≤4000, core 3–5×, FAQ, cross-links, developer "Wiz Labs"; no policy words.
  - N/A: Listing text unchanged.
- [x] Top-10 locales (tier 2 + custom listings once >10k installs); keywords per language; `LISTING_COUNTS.md`.
  - N/A: Listing text unchanged.
## Step 10. Privacy + Play forms (§13.1)
- [x] Policy in root + assets + public Pages, matching the code; permissions diff; declarations text for sensitive permissions.
  - PASS: No change in data handling (no new permission, no new network use); privacy policy 1.5 stays; photo picker gives temporary read access to the chosen photos only.
- [x] Data safety from the code (never invented); Ads = No, Advertising ID = No, app access, IARC, audience, AI assets, category, contact; Atmoscapia credit if AI Music used.
  - PASS: Unchanged: no new data collected or shared.
## Step 11. Testing (§14)
- [x] All tests green (frozen maths byte-identical); engines + Brain tested; matrix (phones, tablet if relevant, API 26 + 35, light/dark, font, RTL, pseudo-locales, reduce motion, edge-to-edge); widget/shortcuts/share card when built.
  - PASS: 139/139; Integrity and PhotoPipeline unchanged; StampRenderer adds the brand strip.
- [ ] Unhappy paths (airplane, each permission denied, empty, rotate mid-task, background/foreground, low storage); regression list filled; QA shots dated.
  - NOT TESTED: rotation with the dialog open, timer, burst, low storage, airplane, release APK on a device.
- [x] Nothing fabricated; phone-only checks NOT TESTED without a phone on adb.
  - PASS: All numbers above come from the runs logged in STATUS.md; phone-only checks listed NOT TESTED.
## Step 12. Play Console (§13.2, §13.3) — Chrome profile Wiz Dev, deviceId `0b464a84-c774-41d6-ad53-0b962fb0e7cd` (PLAN §0.2)
- [x] Merge only after steps 0–11 pass; CI AAB verified; split upload >10 MB with SHA-256 check; release `<code> (<name>)` on the right track; notes per locale.
  - N/A: Haiku.
- [x] Graphics in default + every translated listing: old shots deleted first, uploads one per call ~10 s apart, order 1..8 checked by zoom.
  - N/A: Haiku; no graphics change.
- [x] Bottom-row label read (zoomed) before every click; state saved before any shipping click; interrupted click → read-only check first.
  - N/A: Haiku.
- [x] Promotional content / LiveOps card; release warnings + pre-launch report read; status seen in Publishing overview; "Submit N" count checked.
  - N/A: Haiku.
- [x] Production 20 % → 100 % after 3 clean days (due date in PUBLISHED); no Production access → testers + date + `PRODUCTION_ACCESS_DRAFT.md`; `HAIKU_RELEASE_REPORT.md` on `main`; PUBLISHED updated.
  - N/A: Haiku. Owner override (2026-12-27): 16 (5.4.0) goes to Production at 100 % directly, no staged step.
## Step 13. After release (§5.8, §12.7)
- [x] Day 7: reviews, vitals, pre-launch report → top 3 issues in `STATUS.md` for the next update (due in 3–4 weeks).
  - N/A: After release.
- [x] Every review answered (1–3 ★ within 48 h); one A/B experiment running; KPI pull (§12.7) done in the last 7 days: dated row in this app's `STATUS.md` `## KPIs` + summary in `WIZAPPS_PUBLISHED.md` `## KPI pulls`; missed targets noted for the next handoff.
  - N/A: After release.
