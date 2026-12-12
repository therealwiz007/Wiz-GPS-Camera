# POLICY_CHECK - Wiz GPS Camera 5.2.0 (14), 2026-12-12

Scope: the 5.2.0 diff against main 7eb980d. Opus clears this before Haiku. Marker words: PASS / FAIL / NOT DONE / NOT TESTED / N/A.

## 1. Permissions
- Manifest diff vs main: one line (a comment about largeHeap). Permissions are unchanged: CAMERA, VIBRATE, ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION, INTERNET, ACCESS_NETWORK_STATE. AD_ID and the three ADSERVICES permissions stay removed. PASS
- No new sensitive permission, no background location, no new declaration needed. PASS

## 2. Data flows (code references)
| Feature | Data | Leaves the device? | Code |
|---|---|---|---|
| Site report PDF | the user's selected stamped photos, their stamp text, project name, optional "Prepared by" text, a map picture built from tiles already cached on the device | No. Written to Downloads/Wiz GPS Camera (MediaStore) by the user's tap; sharing it is the user's own tap on the system share sheet | `SiteReport.kt`, `MiniPdf.kt`, `ReportLayout.kt`, `Export.kt` (Kind.REPORT) |
| Report map thumbnail | osmdroid tile cache only (`SqlTileWriter.loadTile`); no request is made by the report | No | `SiteReport.kt` (ReportMap.thumb) |
| Share caption promo | static text "Taken with Wiz GPS Camera" + the Play URL with `referrer=utm_source%3Dshare%26utm_medium%3Dgpscamera`; no user data in the link | Only inside the message the user chooses to send; on by default, switch in Settings | `Share.kt` (ShareCaption.withPromo), `Models.kt` (sharePromo) |
| Send feedback | a mail draft with app version, Android version and device model; the user reads it and sends it | Only if the user presses send in their mail app; the app sends nothing itself | `Feedback.kt` |
| More Wiz apps | five fixed package names; opens market:// or https://play.google.com | No data sent by the app | `MoreWizApps.kt` |
| wiz-update 1.3 | Play in-app update / review APIs (as 1.2); the change is a bounded retry of the first check | Same as before: Play Core only | `com/wizlabs/update/WizUpdate.java` |
| Startup preload, decode Options | on-device only | No | `Startup.kt`, `Util.kt`, `PhotoPipeline.kt` |
Result: no new data is collected by the developer or shared with a third party. The Data safety form is unchanged. PASS

## 3. Claims (every string and doc checked)
- "Unmodified original" / "N unmodified originals" on the report: true to the app's own SHA-256 ledger (`Integrity.kt`, unchanged): it says the saved file still matches the hash the app recorded when it saved the photo. The report never says the photo is proven true, tamper-proof or valid for legal use. PASS
- No claim anywhere (strings in values/strings.xml, changelogs, privacy policy, README) about the legal, court or evidential validity of timestamps or locations. Grep for court / legal / admissible / certified / authentic / evidence: 0 hits. "tamper" appears only in the pre-existing integrity status strings (`record_tampered`, `integ_tampered`). Pre-existing wording "Proof of place and time" / "Trust and proof" (onboarding, unchanged since 5.1.0) is a feature description, not a legal claim; Opus may soften it. PASS
- Changelogs 14.txt (15 locales, <= 500 chars each) contain none of: best, secure, private/privacy, offline (and translations). PASS
- The 5 family-app lines (`fam_*`) avoid "offline", "free of ads", "best", "no ads" claims. PASS
- "Prepared by" is the user's own free text, printed as typed; the app does not verify it. The cover does not say it is certified. PASS
- Map caption on the report reads "Map (c) OpenStreetMap contributors" (ODbL attribution, same text as the stamp). PASS

## 4. Third-party content and links
- Play links point only to the user's own listings (com.wizlabs.*). The Photo Fit entry (com.wizlabs.photofit) may not be live on Play yet: the link then shows "item not found"; logged as a known risk in STATUS.md. Opus: remove the row if Photo Fit is not live before this release. NOT DONE: Play availability of each of the five apps was not checked (no Play access in this task).
- Family icons are the apps' own launcher art (Wiz Labs); no third-party artwork. PASS

## 5. Privacy policy
- `privacy-policy.html` (root) and `app/src/main/assets/privacy-policy.html` are identical, Version 1.5, effective 12 December 2026, contact valvetecho77@gmail.com, new paragraph covering the site report, the share link, the feedback mail and More Wiz apps. `grep -r blazewizofficial` outside build/, .git, dist = 0. PASS
- The public Pages copy (therealwiz007.github.io) goes live after merge: Haiku pushes it. NOT DONE until merge.

## 6. Play listing and forms
- Listing, graphics, names, icon: not touched (S8, S9 N/A). Data safety unchanged. Ads: No, AD_ID: No (unchanged, AD_ID permission removed).
- Store contact email must change to valvetecho77@gmail.com in Play Console (Haiku step; handoff section 9). NOT DONE (needs Play Console).

## 7. Edge-to-edge and memory findings (Play recommendations)
- App source has 0 callers of the deprecated edge-to-edge APIs; remaining dex callers are library-internal (store-assets/evidence/edge-to-edge.md). Whether Play still lists the item after upload is for Haiku to read. NOT TESTED (needs Play).
- Bitmap findings: every app decode now has explicit Options (store-assets/evidence/decode-sites.md). Play's list may clear only after upload. NOT TESTED.

Verdict from Sonnet: no policy blocker found; the open items are the two NOT DONE lines above and the Photo Fit availability question for Opus.
