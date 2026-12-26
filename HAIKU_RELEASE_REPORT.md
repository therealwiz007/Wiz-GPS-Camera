# HAIKU_RELEASE_REPORT - Wiz GPS Camera 16 (5.4.0)

Date: 2026-12-27. Release engineer: Haiku.

## Build
- Branch `feat/gpscamera-5.4.0` at `a101e57`, merged `--no-ff` into main as `8d630bb`.
- CI run 51991349541 (Production APK and AAB): success, head `a101e57`.
- AAB: `dist/ci/5.4.0/Wiz GPS Camera (5.4.0) AAB/Wiz GPS Camera (5.4.0).aab`, 5,978,605 B.
- Signer CN=Wiz Labs. versionCode 16, versionName 5.4.0. Play reads "16 (5.4.0)", target SDK 36.
- Local: `:app:testDebugUnitTest` 139 tests, 0 failures. `:app:assembleRelease` OK (Gradle 8.11.1, offline).

## Play Console (Production)
- Before: live 15 (5.3.0), Active, 100 %, 178 countries (read 2026-12-27).
- Release `16 (5.4.0)` created, AAB uploaded from the CI output, release notes for 15 locales (changelogs/16.txt).
- Rollout: "Start full rollout" (100 %), as the owner instructed. No staged step.
- Submission 23, Production, submitted Dec 27 2026 12:21 AM, status "In review" (read on Submission activity).
- Review-page warning: native code, no debug symbols uploaded. The only .so files are third-party androidx libs and the project produces no symbol file, so nothing was uploaded.
- The submit click returned a harness permission denial, but the page then showed the change in review and Submission 23 exists. Treated as submitted.

## Store listing: short description (owner's instruction)
- Text from 02f2f0a (en-US) and 5a44c9a (14 locales). All 80 characters or fewer.
- Saved as draft in 15 listings: en-US, ar, bn-BD, de-DE, es-419, fr-FR, hi-IN, id, ja-JP, ko-KR, pt-BR, ru-RU, th, tr-TR, vi.
- One entry was typed wrong (de-DE) and corrected to the committed text before save.
- NOT CONFIRMED: Publishing overview showed only the release under "Changes in review", not the listing edits. Whether the listing drafts were sent for review is unverified.

## Not done
- Debug symbols upload (none available).
- Graphics, full description, and other listing fields: untouched.
- Store contact email: not checked on the page.
- Rollout result: not yet, review still running.

## Next
- After review: confirm Production 16 (5.4.0) at 100 % in Publishing overview.
- Check whether the short-description drafts need a separate send for review.
