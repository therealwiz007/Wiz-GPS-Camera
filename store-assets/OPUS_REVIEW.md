# Opus review: Wiz GPS Camera 5.2.0 (14), 2026-12-12

Verdict: **CLEARED for Haiku publish** (Production, staged 20 %).

Checked:
- POLICY_CHECK.md: no new permission, the Data safety form is **unchanged**, the report and share are on-device and user-initiated, and the report map uses cached tiles only. Integrity wording ("Unmodified original") is backed by the unchanged SHA-256 ledger. No legal/court claims. PASS.
- Report page shot: stamp, coordinates and the OSM attribution are shown. Share caption shot: the Play link carries no user data. PASS.
- wiz-update master 1.3: diffed against the Bill Box 1.2 copy. The only change is a bounded retry (≤6 × 4 s) when the host is busy. Safe. Other apps pick it up at their next release.
- **Changelog edit by Opus:** dropped the line "Faster start and lighter memory use" in all 15 locales. Cold start showed no measurable change, so the claim had no evidence.

Accepted debt (fix planned):
- Idle CPU 7 % on Settings/About with Iris (same on 5.1.0, software-GPU emulator): planned 5.3.0. The Iris loop will stop after 20 s or run at lower fps.
- Play edge-to-edge item may persist. App code has 0 callers; the remaining ones are library-internal (androidx.activity, compose-ui, CameraX, core, Play Core). Re-check after processing.
- largeHeap kept: the 16 MP case can't be tested on the emulator. Planned for the 5.3.0 phone pass.
- More Wiz apps lists Photo Fit, whose first Production release is still in review. Until approval the link shows "not found". This is not a policy issue; leave it.
- Haptic on report export not wired, and contrast was not re-run (new views reuse tested tokens). Font 2.0 truncates the hi accuracy chip. TalkBack, API 26/36, tablet and phone are NOT TESTED. All planned 5.3.0.

Haiku: verify the CI AAB (CN=Wiz Labs, versionCode 14). Change the Play store contact email.
