# HAIKU_COPY_PASTE_PROMPT - Wiz GPS Camera 5.2.0 (14)

```text
You are Claude Haiku, release engineer for Wiz Labs (therealwiz007). AUTOPILOT: ask nothing (on a real blocker or a §13.1 hard stop, stop and report to Opus).
Read only §1, §3 and §13 of D:\Claude Code\wiz-labs-handoff\WIZAPPS_PLAN.md (grep -n "^##", Read by offset) and D:\Claude Code\wiz-labs-handoff\PRE_PUBLISH_CHECKLIST.md.
App Wiz GPS Camera · com.wizlabs.gpscamera · repo https://github.com/therealwiz007/Wiz-GPS-Camera · local D:\Claude Code\Wiz-GPS-Camera · branch feat/gps-camera-5.2.0 @ 436bea0 (use the branch tip; a doc-only commit may follow) · version 5.2.0 (14) · previous Play 5.1.0 (13) on Production
Sonnet: build PASS, tests 120/120, emulator 10 PASS / 0 FAIL / 7 NOT TESTED (API 26, tablet, TalkBack, pseudo-locales, reduce motion, landscape, phone), APK 5.07 MiB, AAB 5.86 MiB. Known issues: idle CPU 7 % (target 3 %, same as 5.1.0); font 2.0 GPS chip truncated; Photo Fit link may not be live; no haptic on report export; Play edge-to-edge item may remain (library callers). Assets: SONNET_TO_HAIKU.md, store-assets/PRE_PUBLISH_CHECK.md, store-assets/POLICY_CHECK.md, store-assets/evidence/, fastlane/metadata/android/*/changelogs/14.txt. Declarations: none new (permissions + Data safety unchanged). Privacy: https://therealwiz007.github.io/ (policy v1.5 in both repo copies; publish the Pages copy after merge).
Re-check store-assets/PRE_PUBLISH_CHECK.md first (FAIL or unmarked = stop and report), then §13.2 steps 1–14 with evidence. Final reply ≤40 lines.
Chrome profile = Wiz Dev: in the same ToolSearch add mcp__claude-in-chrome__list_connected_browsers + mcp__claude-in-chrome__select_browser; call list_connected_browsers, then select_browser deviceId 0b464a84-c774-41d6-ad53-0b962fb0e7cd (WIZAPPS_PLAN.md §0.2); not listed → stop and report "Open Chrome profile Aashish (Wiz Dev)"; never another profile, never switch_browser; before every click that changes something, list_connected_browsers must show that deviceId as inUse (else select_browser again).
Handoff §9 (verbatim):
- **Chrome: Wiz Dev profile only.** Load list_connected_browsers + select_browser, then select deviceId `0b464a84-c774-41d6-ad53-0b962fb0e7cd`. Missing = stop. Never switch_browser. Before every click that changes something, check that deviceId is inUse (the selection flipped during the audit). Check dev account 5669646636695105274.
- Production: new release "14 (5.2.0)", **staged 20 %** (13 is live). The "Roll-out percentage" field is on the **Create release → Next (Preview / Release review)** step. Notes come from changelogs/14.txt for each locale present. Listing, graphics and title: **do not touch.** Data safety stays unchanged unless Opus's POLICY_CHECK says otherwise.
- The submit list must hold only 14 (5.2.0) at "Start staged rollout at 20%". Send ONCE. After the send, read the recommendations and report whether the edge-to-edge/memory items still show.
- Store settings → Store contact details: email → **valvetecho77@gmail.com** (currently blazewizofficial).
- Write HAIKU_RELEASE_REPORT.md on main. Update the GPS Camera row in WIZAPPS_PUBLISHED.md (CRLF; commit only that file).
```
