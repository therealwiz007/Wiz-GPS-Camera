# HAIKU release report: Wiz GPS Camera 5.0.0 (11)

Date: 2026-12-05. App: `com.wizlabs.gpscamera`. Play developer account 5669646636695105274, app id 4974976863500707040.

## Status summary

- Merge: `e3ef921` on main (from `redesign/wiz-gps-camera-v5.0.0` @ `0137d49`), pushed.
- CI: run `47433650631`, success. Artifact "Wiz GPS Camera (5.0.0) AAB" used for upload.
- Build: versionCode 11, versionName 5.0.0, applicationId `com.wizlabs.gpscamera`, targetSdk 36.
- Play Production: release 11 (5.0.0) staged at 100% full rollout, release notes in 15 locales from `fastlane/metadata/android/<locale>/changelogs/11.txt`.
- Play store listing: default (en-US) listing updated (app name, short description, full description, icon, phone screenshots 1-8, feature graphic). Store listing changes saved with "Don't label assets" (AI asset declaration).
- Play Publishing overview: "Submit 21 changes for review" then dialog "Send 21 changes for review?" then "Send changes for review". Toast: "21 changes sent for review". Section now reads "Changes in review". 21 = 1 production rollout + 14 language additions + 6 en-US listing changes.
- Review result: not yet known at time of writing. Do not assume approval.

## Play changes sent (21)

- Production: 11 (5.0.0), start full rollout.
- Store listings, 14 added languages with app name, text and release info: ar, bn-BD, de-DE, fr-FR, hi-IN, id, ja-JP, ko-KR, pt-BR, es-419, ru-RU, th, tr-TR, vi.
- Store listing edits on en-US (default): app name, short description, full description, app icon, phone screenshots, feature graphic.

## Not done / gaps

- Localized phone screenshot sets (`store-assets/localized/{hi,ar,id,pt-BR,es-419,ru}/1-8.png`) were NOT uploaded. The translated listings show the inherited English default screenshots. Reason: the translated listing UI showed a fallback asset view with no per-item Remove control, and Upload stayed disabled at 8 of 8 assets. The same applies to the other translated locales, so only en-US has new art.
- Translated listings' icon and feature graphic were not replaced (they fall back to the default).
- The "Import a file" bulk zip (`scratchpad translations`) was abandoned: the import did not persist literal filenames into fields. Text was entered field by field instead.
- Release warning (advisory, not blocking): "This App Bundle contains native code, and you've not uploaded debug symbols". Not uploaded.

## Repo notes

- `SONNET_TO_HAIKU.md` diff stat says 279 files; the actual diff is 281 files. Reported, not fixed.
- A stray zero-byte `Models.kt` exists at the repo root (tracked, commit 1984388), not on main. Reported, not removed.
- STATUS.md NOT TESTED / NOT DONE items still open: mascot evidence, rival grid, LOCKED gate capture, upgrade test, RTL, signed APK via CI (AAB signed by CI, not sideloaded).
