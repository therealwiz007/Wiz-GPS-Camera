# Phone QA results: Wiz GPS Camera 4.0.0 to 5.0.0 (2026-12-05)

Device: 10BCBS0A50001LL (vivo V2207, Android 14). Emulator-5554 not touched. Gradle not run.

## Run 2 (current, device location ON, `secure location_mode` = 3)

Run 1 is kept below for reference. Run 2 is the one that counts.

| # | Check | Result | Numbers | Evidence (folder above) |
|---|-------|--------|---------|-------------------------|
| 1 | Upgrade: 4.0.0 fresh, photos Verified, `install -r` 5.0.0, photos still Verified | PASS | GPS fix ±14 m after ~3 s. 4.0.0 photos in viewer: "Verified original". After upgrade to 5.0.0 (versionName 5.0.0) gallery shows 3 photos, all with check badge; viewer shows "Verified original". Note: 4 photos total in this run (one extra shot). | r2_02_after_skip.png, r2_06_after_shot1.png, r2_08_gallery.png, r2_09_viewer.png, r2_11_v5_gallery.png, r2_12_v5_viewer.png |
| 2 | Cold start (median < 1000 ms) | Not re-run in run 2 | n/a (run 1: 604, 637, 619 ms, median 619 ms, at GPS gate) | none |
| 3 | Idle CPU, Settings and gallery | NOT TESTED | Not re-measured in run 2. Run 1 gate screen only: 0.0 / 1.0 / 0.5 %. | none |
| 4 | Memory PSS, gallery, then 5 min idle | NOT TESTED | Not re-measured in run 2. Run 1 gate screen only: 38,100 KB. | none |
| 5 | Theme Light / Dark / System, status-bar icons | PASS (Light and Dark verified; System set last, screenshot r2_17 not reviewed) | Light: Settings readable, dark status-bar icons. Dark: Settings readable, light status-bar icons. Gallery in dark readable. Theme left on System. | r2_13_settings_light.png, r2_15_theme_dark_set.png, r2_16_theme_light_set.png, r2_18_gallery_dark.png, r2_11_v5_gallery.png (light gallery) |
| 6 | Sounds OFF / Vibration ON defaults; sound on photo; haptics | PARTIAL | Default: Sounds OFF (checked=false), Vibration ON (checked=true). Sounds turned ON in Settings. One photo taken. Logcat "SoundPool"/"AudioTrack" after clearing: 0 lines. `dumpsys audio` shows a SoundPool player for app UID 10273 (usage ASSISTANCE_SONIFICATION), state idle at dump time, so playback is not confirmed. Vibrator history: 0 entries for app UID 10273 (only systemui/android entries, status ignored_for_settings). Sound and haptics by ear: NOT TESTED (cannot hear or feel from the desk). | r2_settings_sound.xml, r2_settings_sound_after.xml, r2_21_sounds_on.png, r2_22_after_shot_sounds.png |
| 7 | Reduce motion (`animator_duration_scale` 0), no crash | PASS | Gallery with scale 0 renders, 4 photos, app pid 15125 alive, crash buffer empty. Scale restored: was unset (null), now unset again (`settings delete`). | r2_23_gallery_reduced_motion.png |
| 8 | Fake update card (`wiz_fake_update` 99, `wiz_fake_reset` true) | NOT TESTED (no card seen) | Force-stop then start with extras: camera screen shown, no update text found in UI dump, no crash. Likely ignored on a release build; not confirmed. | r2_24_fake_update.png, r2_ui_fake_update.xml |
| 9 | Crash buffer (`logcat -b crash`) empty | PASS | Empty at every check, including the final one. | none |

Run 2 notes:
- Fresh 4.0.0 install (the `uninstall` before it failed with DELETE_FAILED_INTERNAL_ERROR only because the app was not present).
- Onboarding Skip passed. Location was ON, so no GPS gate. No consent dialog appeared this time.
- Shutter taps were used with screenshots between them; the app went to the home screen once during a double-tap attempt, but the process stayed alive and no crash was logged.
- Idle CPU and memory were not re-measured in run 2. Run 1 numbers are at the GPS gate only and should not be used as gallery figures.

## Phone state after run 2
- App uninstalled. `pm list packages` returns nothing.
- Test photos deleted: 4 files in `/sdcard/Pictures/Wiz GPS Camera/` (WizGPS_20261205_060107, 060139, 060150, 060503). Folder now empty. MediaStore thumbnails under `/sdcard/Pictures/.thumbnails/` are system-managed and were left.
- `secure location_mode` = 3 (left on, per your message).
- `animator_duration_scale` = unset (null), as before.
- `stay_on_while_plugged_in` = 0 (left, per your message, stay-awake not restored).
- Settings changed in-app during run 2: Theme left on System, Sounds ON (was OFF). Vibration was ON already and unchanged. Sounds is an app preference and is gone with the uninstall.
- `/sdcard/qa_ui.xml` removed.

## Run 1 (device location OFF, for reference only)
The app stopped at the "Switch on GPS" gate. I declined the Google Location Accuracy dialog and did not change location. Cold start at the gate: 604, 637, 619 ms (median 619 ms). Gate-screen idle CPU 0.0 / 1.0 / 0.5 %, PSS 38,100 KB. Those are not gallery figures.

## Opus review (2026-12-05)
- Check 6 haptics: the phone has system touch vibration OFF (`settings get system haptic_feedback_enabled` = 0). WizFeel.haptic() returns early in that case by design (PLAN §8 "follow system touch feedback"), so 0 vibrator entries is the expected result, not a defect. Sound: SoundPool player present (sonification usage); the shutter sound only plays with the separate "Shutter sound" option, so no playback during a plain capture is expected. Verdict: no defect found; by-ear/feel remains NOT TESTED.
