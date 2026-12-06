# Haiku release report: Wiz GPS Camera 5.1.0 (13)

Status (latest): **SENT FOR REVIEW, 2026-12-06.** Production 13 (5.1.0) at 100 %, "Start full rollout", in Play review (Publishing overview: Changes in review, 1 change). Not live yet. 5.0.1 (12) was completed to 100 % by Opus on the user's instruction.

Earlier status: BLOCKED before Production (superseded by the entry above). Update (later in session): the user chose to complete 5.0.1 to 100 % first. The Update rollout (100 %) click was denied by the permission classifier; the dialog was cancelled and 5.0.1 is still at 20 %. Release 13 was not created and nothing was sent for review.

## Build
- Commits on main: 7eeb700 (pre-publish check), c431d87 (release), d21494a (icon). Pushed to origin/main (b297bd7..7eeb700).
- CI: run 47606827073 "Wiz GPS Camera - Production APK and AAB", success.
- AAB: `dist/ci/Wiz GPS Camera (5.1.0) AAB/Wiz GPS Camera (5.1.0).aab` (5,692,288 bytes), SHA-256 7997359f5653c03c4bff67e369cbec3023e5db19575000308cfbcfe02030af07.
- Signer: X.509 CN=Wiz Labs (jarsigner verified). Not debug-signed.
- Manifest (aapt2): com.wizlabs.gpscamera, versionCode 13, versionName 5.1.0, minSdk 29, targetSdk 36.
- Tests (from the gate, 7eeb700): 89/89 pass.

## Play Console (com.wizlabs.gpscamera, app name in Play: "Wiz GPS Map Camera: Timestamp")
- Store tags: Camera, Maps & navigation, Photography, Tools (verified in the earlier session, unchanged).
- Default listing (en-US): 512 icon replaced with the new pin + lens icon (Dec 6 file; old reticle Dec 5 removed). Feature graphic replaced with the new 1024x500 (old removed). Saved as draft.
- Translated listings (15): all show the Dec 6 icon and feature graphic, inherited from default. None has its own stale graphics.
- Phone screenshots (8): checked as a contact sheet. No reticle icon visible (a red map pin only). Left unchanged.
- Production release 13 (5.1.0): **not created.** "Create new release" is disabled because release 12 (5.0.1) is an active 20 % staged rollout on Production. Completing or halting that rollout was not in the authorised steps, so it was not done.

## What is needed to finish
1. Complete release 12 (5.0.1) rollout to 100 % (Manage rollout > Update rollout > 100). This step was denied by the permission classifier; it needs explicit permission or a manual action in Play Console.
2. Then: Production > Create new release > upload the CI AAB > name "13 (5.1.0)" > notes "New app icon: a pin with a camera lens on a map." (en-US, same text for other locales) > rollout 100 % (not staged) > Next > Save > send for review, then check the send count.
3. Check review status and the live icon on 2026-12-08.

## Files
- store-assets/PRE_PUBLISH_CHECK.md (steps 2, 8 PASS; step 12 BLOCKED)
- wiz-labs-handoff WIZAPPS_PUBLISHED.md, commit c202a2f (pushed)
- Local AAB: dist/ci/Wiz GPS Camera (5.1.0) AAB/

## Not done
- Play Production release and review submission.
- Device checks (NOT TESTED: launcher icon on real phone, light/dark/themed).
