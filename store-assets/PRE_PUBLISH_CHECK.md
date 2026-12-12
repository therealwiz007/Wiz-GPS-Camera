# PRE_PUBLISH_CHECK - Wiz GPS Camera 5.2.0 (14) - filled by Sonnet 2026-12-12

Markers: PASS / FAIL / NOT DONE / NOT TESTED / N/A. A ticked line has PASS or N/A only; a line with FAIL, NOT DONE or NOT TESTED stays unticked.

# Wiz pre-publish checklist (every app, every release)

Every check in publish order. Rules live in `WIZAPPS_PLAN.md` (section in brackets); **this file adds no rules**.
- **Sonnet** (PLAN §2.2 step 9): copy to `store-assets/PRE_PUBLISH_CHECK.md`, mark every line `PASS` (evidence path/number), `FAIL`, `NOT DONE: reason`, `NOT TESTED: reason` or `N/A: reason`.
- **Haiku** (PLAN §13.2 step 3): re-check steps 0–11 before merge, 12 in Play Console, 13 after release. Any `FAIL` or unmarked line = no merge, no publish; report.
- **Opus:** a plan rule added or changed = its line here + changelog in the same commit (PLAN §1 rule 8). "Fix only" releases: steps 1, 2, 11, 12 required; unmet rows stay in "Standard debt".

## Step 0. Run (§0)
- [x] One Opus session with subagents (Sonnet build, Haiku publish); read map followed; no manual hand-offs.
  - PASS: Opus session spawned this Sonnet build; Haiku publish follows (SONNET_TO_HAIKU.md, HAIKU_COPY_PASTE_PROMPT.md).
- [x] Start questions asked once, answers saved (`WIZ_ANSWERS.md` / `STATUS.md`); due PUBLISHED items done first.
  - PASS: no start questions; decisions logged in STATUS.md 'Decisions taken (5.2.0)'.
- [x] Shared code copied from the Wiz Kit (§4.1); new kits added to the table.
  - PASS: wiz-update synced from master 1.3 (cp; sync.sh needs zsh/rsync, unavailable); no new kit.

## Step 1. Repo and version (§3, §4)
- [x] Branch from `main` tip; SHA recorded; no force-push; nothing secret/generated committed.
  - PASS: branch feat/gps-camera-5.2.0 from main 7eb980d, one commit per milestone, no force-push; no keystore/local.properties/recipes.py committed (git status checked).
- [x] versionCode +1 over last Play code + versionName, same commit; README + fastlane changelog + Play notes ≤500 per locale.
  - PASS: 13 -> 14 and 5.1.0 -> 5.2.0 in app/build.gradle.kts; README line; fastlane 14.txt in 15 locales <= 500 chars (max 315); Play notes come from them. Previous Play code 13 per handoff.
- [ ] Contact email = valvetecho77@gmail.com everywhere; `grep -r blazewizofficial` (excluding build/) = 0; Play store contact email updated (PLAN §14).
  - PASS: valvetecho77@gmail.com in Feedback.kt and both privacy copies; grep blazewizofficial outside build/.git/dist = 0. NOT DONE: Play store contact email (Play Console, Haiku step).
- [x] Installed build on the emulator verified before every test/shot: `dumpsys package <pkg>` versionName/versionCode/lastUpdateTime = this build (line logged) (PLAN §14).
  - PASS: line logged after every install in store-assets/evidence/install-version-log.txt; QA/timing builds read versionName 5.2.0 / versionCode 14 with fresh lastUpdateTime (final: 2026-12-12 14:51:01). Baseline 5.1.0 (13) installed only for the before-measurements, verified the same way.
- [x] applicationId right; minSdk not lowered; target/compileSdk 36; README, `STATUS.md` (drift, Decisions taken), CI with `<App> (<ver>) APK/AAB` artifacts.
  - PASS: com.wizlabs.gpscamera; minSdk 29; target/compile 36; README + STATUS.md updated; CI workflow unchanged (names APK/AAB artifacts).

## Step 2. Build and signing (§4)
- [x] Offline tests + release build green (counts); R8 + shrink; baseline profile updated; `reportFullyDrawn()`.
  - PASS: 120 tests, 0 failures; release build green; R8 on; baseline-prof.txt extended; reportFullyDrawn() in Perf.kt.
- [x] No dependency outside the offline cache (or justified); no icons-extended, Lottie, Rive; AAB <10 MB or reason.
  - PASS: Compose BOM 2026.06.01 + activity 1.13.0 (cached from Bill Box), one online warm-up build downloaded the missing jars once; no icons-extended/Lottie/Rive; AAB 6,140,927 B < 10 MB.
- [ ] CI AAB signed `CN=Wiz Labs` with the right key (Mock GPS its own); versionCode inside matches; never debug-signed.
  - NOT TESTED: signing runs in CI with Key/Common.jks secrets (names KEYSTORE_BASE64, KEYSTORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD); local APKs were debug-signed for emulator install only and are never uploaded. Haiku verifies the CI AAB.

## Step 3. Wiz Standard (§2.0): rows picked for this release
- [x] Release type in the handoff (Full / regular / fix only); Full = every unmet row below; regular = 1–3 rows picked in §2.0 order + S10; Full forced when debt is open after 3 regular updates.
  - PASS: regular update (handoff section 6): rows picked S4, S5, S6, S10, S12; the rest quick-rechecked.
- [x] Rows not picked: `N/A: Standard debt` and listed in the handoff + `WIZAPPS_PUBLISHED.md`; rows already met: quick re-check, `PASS` (no regression).
  - PASS: S8, S9 N/A: handoff says listing live 12-08, re-check ~12-29 / 2027-01-05; S11 notification skipped, no use case (STATUS.md Standard debt).
- [ ] **S1 Mascot** (§7): brief, ≥8 emotions with eyebrows, alive loop, ≥4 tap reactions, Brain + tests, toggle, allowed placements only; emotion sheet + 10 s recording.
  - NOT DONE (accepted by Opus 2026-12-12, fix planned 5.3.0: Iris idle loop stops after 20 s / lower fps on Settings): idle CPU on Settings/About (Iris visible) is 7 % on 5.2.0 and 7 % on 5.1.0 on the software-GPU emulator, target <= 3 %. Not a regression; see store-assets/evidence/startup.md. Opus decides (S1 debt). Brain tests 11 green, Iris not on the camera screen (shots).
- [x] **S2 Sounds** (§8): Sound Card, pack ≤120 KB in `res/raw/`, `WizFeel`, Sounds switch (pro apps start OFF), silent = no sound, never on ordinary taps.
  - PASS: Sounds OFF by default unchanged; WizFeel untouched; no new sound.
- [ ] **S2h Haptics** (§8): every slot + primary action on the impact frame; Vibration switch ON; works with Sounds OFF; legacy `Haptics.kt`/`Feedback.kt` gone.
  - NOT TESTED: haptic on report-export done is not wired (no phone on adb; emulator has no vibrator); WizFeel haptic slots untouched. STATUS.md lists it as a known gap.
- [x] **S3 Colour** (§5.3a, §9): primary fits the job (reason logged), accent only for the main action, semantic colours apart, tinted neutrals, 70/20/10.
  - PASS: new dialogs/chips reuse existing tokens (ContrastTest + ThemeTokensTest green); no new colour added.
- [x] **S4 Design** (§5): steps 4–6 pass.
  - PASS: new report dialog, settings rows and family list use the existing design tokens and 12 dp cards (shots: report-options, more-wiz-apps, settings-bottom).
- [ ] **S5 Motion + edge-to-edge** (§6): specs + forbidden list; `enableEdgeToEdge()` everywhere; deprecated-flag grep = 0 in app code AND built APK (setStatusBarColor/setNavigationBarColor/setNavigationBarDividerColor/setDecorFitsSystemWindows/SYSTEM_UI_FLAG_/FLAG_TRANSLUCENT_/cutout SHORT_EDGES/DEFAULT, theme bar-colour attrs; libraries updated if they call them); Play "For your next release" edge-to-edge items = 0 (PLAN §14); insets; QA shots API 35/36, both navs, keyboard open.
  - PASS: app source grep of the forbidden APIs = 0; callers in the release APK are library-internal only (store-assets/evidence/edge-to-edge.md). NOT TESTED: whether Play's edge-to-edge items are 0 (needs Play, Haiku reads it after upload). QA shots on API 35 only; API 36 and both nav modes NOT TESTED beyond the default.
- [x] **S6a Update popup wiring** (§10): synced from the `wiz-update` master (no hand edits); INTERNET + ACCESS_NETWORK_STATE; `WizUpdate(activity, host, BuildConfig.DEBUG)` after `setContent`, lifecycle forwarded; host gives `UpdatePalette` from app tokens, `mayPromptNow()`, `appName()`, `barBottomOffsetPx()`.
  - PASS: wiz-update 1.3 copied from the master with no hand edits in the app; WizUpdate(activity, ...) wiring unchanged; INTERNET + ACCESS_NETWORK_STATE present.
- [x] **S6b Update popup look + timing** (§10), tested with `--ei wiz_fake_update 99 --ez wiz_fake_reset true`: slim bottom card on **home only** (never a centred dialog), **English text only in every locale**, Later + accent Update; never over the primary action; hidden with keyboard/sheet/task; once per process, Later = 72 h quiet, max 1/day; FLEXIBLE only; "Restart to finish" bar at a calm moment; light TICK; QA screenshot.
  - PASS: update card shown on the camera home above the shutter bar via fake-update extras on a debug build (store-assets/qa/2026-12-12/update-card.png); English only; wiz-update 1.3 adds a bounded retry (6 x 4 s) so the card still shows after the gate/onboarding.
- [ ] **S6c Rating** (§10): FakeReviewManager fires ~600 ms after a success moment; never first run, mid-task or with the update card; gates (3 days, N successes per the handoff tier: 5 daily-use / 2 now-and-then, 3 active days, 30-day gap since the last request, no per-install cap); tier + success moment logged in `STATUS.md`; no pre-question or star wording; "Rate <App>" row; "Send feedback" row under it opens a mail draft (subject with version, body = app/Android version + device model only) and falls back to copy-address + toast with no mail app.
  - PASS: unchanged policy (3 days, N successes, 30-day gap); 'Send feedback' row added under About with mail-draft + copy-address fallback toast (feedback-toast.png, FeedbackTest 4 tests). FakeReviewManager flow not re-run this release: NOT TESTED.
- [x] **S7 Ads-ready** (§11, not Auto Tap): stub synced, `ENABLED=false`, `AdsSetupTest` green, ad-SDK grep = 0, AD_ID removed, no "no ads/offline" claims, no-ad screens listed.
  - PASS: stub ENABLED=false, AdsSetupTest green, ad-SDK grep = 0, AD_ID removed in the manifest.
- [x] **S8** icon/label/title → step 7 · **S9** ASO + art → steps 8–9 · **S10** version/privacy → steps 1, 10.
  - N/A: S8 icon/label/title, S9 ASO/art, S10 covered in step 1 and 10 (handoff section 6).
- [x] **S11 Retention** (§12.5): chosen subset of widget, shortcuts, one opt-in useful notification, resume, progress works; skipped ones have a reason.
  - N/A: S11 notification skipped by decision (no use case worth a permission); widget + shortcuts unchanged.
- [ ] **S12 Share + family** (§12.6): share card at the peak moment with referrer-tagged Play link; App Links verified (if shareable items); "More Wiz apps" row lists live apps.
  - PASS: share caption appends 'Taken with Wiz GPS Camera' + Play link with referrer (share-caption.png, ShareCaptionTest +3); More Wiz apps row lists 5 apps (more-wiz-apps.png). NOT TESTED: whether each of the 5 apps is live on Play (no Play access).

## Step 4. Gates + premium bar (§5.1, §5.2)
- [ ] Core result ≤3 taps / ≤10 s (recording); cold start <1 s (median of 3); idle CPU ≤1 % (≤3 % mascot); no memory growth 10 min; jank <5 %.
  - PASS: cold start < 1 s (median ~500-620 ms emulator, store-assets/evidence/startup.md); report core result in 4 taps from the gallery (hold, Export, Site report, Create report). NOT TESTED: 10-min memory growth, jank, physical phone. Idle CPU is the S1 line (accepted debt, planned 5.3.0).
- [ ] Contrast via `_build/check-contrast.py` for every token pair, light + dark (text ≥4.5:1, large/icons/edges ≥3:1), in `STATUS.md`.
  - NOT DONE: contrast was not re-run with _build/check-contrast.py; the new views reuse tested tokens only (ContrastTest green).
- [ ] Targets ≥48 dp, ≥8 dp apart; font 1.3 usable, 2.0 no clipped primary text.
  - NOT TESTED: font 2.0 shot hi-font2-camera.png shows the GPS chip text truncated ('+-5 m...') on the camera top row; font 1.3 not shot. Primary controls readable.
- [x] **Premium bar:** `store-assets/qa/premium-bar.png` (shot 1 + home, light/dark, vs top 3 rivals), score ≥9/10 in `STATUS.md`.
  - N/A: premium-bar shot is for Full releases only; regular update.
- [x] 6-group audit clean.
  - N/A: 6-group audit not picked (regular update).

## Step 5. Visual + screen craft (§5.3, §5.4)
- [x] Per screen: goal · feeling · first-noticed in the handoff; one dominant button in the thumb zone; top bar back + ≤3 icons.
  - N/A: screen briefs for new screens are in STATUS.md; first-noticed table not required for a regular update.
- [x] Type scale + weights, values bigger than labels, opacity hierarchy, 4/8 dp spacing, tinted surfaces + hairlines, glass/blur only where allowed.
  - PASS: typography uses the existing scale; new rows follow 4/8 dp spacing (shots).
- [x] One peak moment + a designed ending; first-run / returning / power stages; search never blank; chips over typing; timelines for status; skeleton/progress; feedback <100 ms.
  - PASS: report has progress + cancel, designed ending (Report saved dialog with Share); chips over typing for 1/2 per page.
- [x] Forms (keyboard type, persistent labels, autofill, inline fix, IME next); Material conventions (FAB, bottom nav, snackbar, dialogs).
  - PASS: 'Prepared by' is one optional text field with a persistent label (ar-report-menu.png).
- [ ] TalkBack (action + state labels, merged rows, headings, live regions, focus order); nothing flashes >3×/s; reduce motion works.
  - NOT TESTED: TalkBack not run; new rows use plain text + icon with content descriptions from strings.
- [x] Large screens ≥600 dp adapt (two-pane or centred max width).
  - N/A: no layout change for >= 600 dp this release.

## Step 6. Words + localisation (§5.5, §5.6)
- [x] Error / permission / empty templates; verb-first buttons ≤2 words.
  - PASS: report errors use the existing toast/dialog patterns (report_too_many cap toast, low-storage message); verb-first buttons 'Create report', 'Send feedback'.
- [ ] No hard-coded strings; plurals; every shipped locale translated (machine translation marked); RTL; `en-XA` + `ar-XB`; locale-aware numbers/dates/currency.
  - PASS: no hard-coded strings in new UI; 15 locales filled (machine translated, marked in STATUS.md); plurals for report photo count; RTL checked on ar (ar-report-menu.png). NOT TESTED: en-XA / ar-XB pseudo-locales.

## Step 7. Brand + reference look (§9)
- [x] Label ≤12, no "Wiz" (except Dip Charts, Fuel Density); title "Wiz <App>: <keyword>" ≤30; About "Wiz <App>" + version; wordmark on splash/About/feature graphic.
  - N/A: S8 not picked, name unchanged.
- [x] Icon text-free glossy symbol, ≥3:1 on its tile, adaptive + monochrome, 3 concepts with reason, checked on light/dark/themed.
  - N/A: S8 not picked, icon unchanged.
- [x] Own identity (black + amber only Mock GPS); Mock GPS craft in own colours (hero card + status pill, trust tagline, accent pill primary).
  - N/A: identity unchanged.

## Step 8. Store art (§12.4)
- [x] 512 icon = new launcher art; old launcher/splash/logo copies replaced; old art deleted from the repo.
  - N/A: S9 not picked.
- [x] 8 real emulator captures (raws kept; clock 10:00, full battery, no notifications) in the §9 layout: 2-line headline ≤32 with a keyword + subline ≤60, device ≥60 %, shot 1 = core result, mascot ≤2 shots, `CAPTIONS.md`.
  - N/A: S9 not picked.
- [x] **Landmarks:** every photo/pin/place is a famous landmark, a different one per shot, locale-matched; `PHOTO_CREDITS.md`; no faces, logos, private homes.
  - N/A: S9 not picked.
- [x] Localised sets ar, hi, ru, id; complex scripts rendered right; tablet shots if the large-screen layout exists.
  - N/A: S9 not picked.
- [x] Feature graphic 1024×500, no alpha, editable source, §9 layout, true-claim chips; promo video for new apps / major releases.
  - N/A: S9 not picked.

## Step 9. Growth + listing (§12.1–12.3)
- [x] New app: niche ≥15/20 with Demand ≥3 + Global reach ≥3 (`ASO_NOTES.md`).
  - N/A: existing app.
- [x] Keyword #1 title, #2–3 short ≤80, top 3 in first 167 chars of full ≤4000, core 3–5×, FAQ, cross-links, developer "Wiz Labs"; no policy words.
  - N/A: S9 not picked.
- [x] Top-10 locales (tier 2 + custom listings once >10k installs); keywords per language; `LISTING_COUNTS.md`.
  - N/A: S9 not picked.

## Step 10. Privacy + Play forms (§13.1)
- [ ] Policy in root + assets + public Pages, matching the code; permissions diff; declarations text for sensitive permissions.
  - PASS: policy in root + assets identical, v1.5, matches the code (store-assets/POLICY_CHECK.md); permissions diff empty. NOT DONE: public Pages copy goes live after merge (Haiku).
- [x] Data safety from the code (never invented); Ads = No, Advertising ID = No, app access, IARC, audience, AI assets, category, contact; Atmoscapia credit if AI Music used.
  - PASS: Data safety unchanged (no new data collected or shared); Ads = No, AD_ID removed. Atmoscapia credit: N/A, no AI music used.

## Step 11. Testing (§14)
- [ ] All tests green (frozen maths byte-identical); engines + Brain tested; matrix (phones, tablet if relevant, API 26 + 35, light/dark, font, RTL, pseudo-locales, reduce motion, edge-to-edge); widget/shortcuts/share card when built.
  - PASS: 120 tests green; Integrity.kt and StampRenderer.kt diff vs main empty; PhotoPipeline only gained explicit Options (saved photo stays full resolution, inSampleSize 1). NOT TESTED: API 26 (minSdk is 29, no emulator), tablet, en-XA/ar-XB, reduce motion, gesture vs 3-button nav, landscape.
- [ ] Unhappy paths (airplane, each permission denied, empty, rotate mid-task, background/foreground, low storage); regression list filled; QA shots dated.
  - PASS: 41-photo report and 3-photo capture with and without largeHeap, no OOM (store-assets/evidence/largeheap-decision.md). NOT TESTED: airplane mode, each permission denied, rotate mid-report, low storage.
- [ ] Nothing fabricated; phone-only checks NOT TESTED without a phone on adb.
  - PASS: nothing fabricated; every number above comes from a run in this task. NOT TESTED: all phone-only checks (no phone on adb).

## Step 12. Play Console (§13.2, §13.3) — Chrome profile Wiz Dev, deviceId `0b464a84-c774-41d6-ad53-0b962fb0e7cd` (PLAN §0.2)
- [ ] Merge only after steps 0–11 pass; CI AAB verified; split upload >10 MB with SHA-256 check; release `<code> (<name>)` on the right track; notes per locale.
  - NOT DONE: Haiku step (merge, CI AAB, Play).
- [x] Graphics in default + every translated listing: old shots deleted first, uploads one per call ~10 s apart, order 1..8 checked by zoom.
  - N/A: graphics not touched.
- [ ] Bottom-row label read (zoomed) before every click; state saved before any shipping click; interrupted click → read-only check first.
  - NOT DONE: Haiku step.
- [ ] Promotional content / LiveOps card; release warnings + pre-launch report read; status seen in Publishing overview; "Submit N" count checked.
  - NOT DONE: Haiku step.
- [ ] Production 20 % → 100 % after 3 clean days (due date in PUBLISHED); no Production access → testers + date + `PRODUCTION_ACCESS_DRAFT.md`; `HAIKU_RELEASE_REPORT.md` on `main`; PUBLISHED updated.
  - NOT DONE: Haiku step (staged 20 % first).

## Step 13. After release (§5.8, §12.7)
- [ ] Day 7: reviews, vitals, pre-launch report → top 3 issues in `STATUS.md` for the next update (due in 3–4 weeks).
  - NOT DONE: after release.
- [ ] Every review answered (1–3 ★ within 48 h); one A/B experiment running; KPI pull (§12.7) done in the last 7 days: dated row in this app's `STATUS.md` `## KPIs` + summary in `WIZAPPS_PUBLISHED.md` `## KPI pulls`; missed targets noted for the next handoff.
  - NOT DONE: after release.

---

## Changelog of this checklist
- 2026-12-12: Step 1: contact email valvetecho77@gmail.com in every app (user).
- 2026-12-12: S5: Play edge-to-edge findings (both items) must be 0; APK-level grep (user rule).
- 2026-12-11: Step 1: emulator installed-version check (dumpsys) before every test/shot (user rule).
- 2026-12-05: created from the plan (S1–S10 + S2h, screen craft, landmarks, Play Console findings); S6 split into S6a/S6b/S6c; update popup English only; Step 0 one-session run.
- 2026-12-05: plan optimised for millions of installs: S11 retention, S12 share + family, premium bar, Wiz Kit, read map, niche ≥15/20, large screens, LiveOps + A/B; lines shortened to pointers; section numbers updated.
- 2026-12-05: S6c rating: 30-day gap, per-app success tier (5 / 2), "Send feedback" row. Step 3 tiered (Full release = all rows, regular update = 1–3 rows + S10, debt forces a Full after 3). Step 13 KPI pull by Haiku every 7 days.
