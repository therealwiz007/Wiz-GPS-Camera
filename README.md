# Wiz GPS Camera

Wiz Labs Android GPS camera starter project.

## Identity
- Application ID: `com.wizlabs.gpscamera`
- Version: 5.4.0 (versionCode 16)
- Minimum Android: 10 / API 29
- Compile / target SDK: 36

## 5.4.0 (16) brand mark and rating popup

Every stamp card carries a faint "Wiz GPS Camera" mark at the bottom right. Before the second photo after opening the app, a dialog asks the user to rate it on Google Play, until they tap Rate.

## 5.3.0 (15) stamp existing photos
- **Stamp existing photos**: Gallery > add-photo icon > pick photos (up to 100, system photo picker, no new permission) > choose style, date/time (each photo's own or now), place (each photo's GPS or current location, optional place name) > stamped COPIES are saved to Pictures/Wiz GPS Camera/Re-stamped. Originals are never touched; copies are not added to the tamper-evidence ledger. Progress, cancel, free-space check, offline-safe address lookup.
- Edge-to-edge now goes through `WizEdgeToEdge` (no androidx `enableEdgeToEdge()`); the broad osmdroid R8 keep is gone; native debug symbol level FULL.
- Watermark text is capped at 40 characters (counter in Settings) and shortened with an ellipsis if wider than 70 % of the photo. GPS accuracy chip grows with the system font and drops the age at 1.3x+.
- Not built: offline map area download (OSM tile policy, see STATUS.md).

## 5.2.0 (14) site report, lighter start
- **Site report (PDF)**: cover page (project, date range, photo count, optional "Prepared by"), then 1 or 2 photos per page with the stamp text block and a small map when the tiles are already cached. Streamed page by page, up to 200 photos, progress and cancel. From the gallery's multi-select or a project chip.
- Sharing a photo can add "Taken with Wiz GPS Camera" and a Play link to the caption (text only, on by default, switch in Settings). Settings gains Send feedback and More Wiz apps.
- Every `BitmapFactory` decode has explicit Options; the logo decodes off the main thread; prefs and osmdroid config load on a background thread; baseline profile covers the camera path.
- Newest cached activity-compose 1.13.0, core-splashscreen 1.2.0, Compose BOM 2026.06.01, fragment 1.8.9; wiz-update 1.3. Contact email is now valvetecho77@gmail.com.
- Saved photo quality, stamp output, permissions and data collection are unchanged.

## 5.1.0 (13) icon + tags
New launcher/store icon (pin with aperture lens on a folded map, teal tile). Play store tags set to Camera, Maps & navigation, Photography, Tools.

## New in 5.0.0 - Survey Graphite design overhaul

- **Survey Graphite** identity: graphite neutrals, one calm accent (`#3CC8B0` dark / `#0B7A69` light), IBM Plex Sans SemiBold + Bold (OFL), Roboto Mono for data; the neon teal and Sora are gone
- **Light and dark themes** with a System / Light / Dark switch in Settings; camera, map and photo viewer stay dark
- **New icon**: survey reticle (launcher, monochrome, splash, widget, map pins in per-project data colours)
- **Sharper GPS status**: accuracy-based colour on the camera chip, quiet radar on the GPS gate with the accuracy read-out
- **Iris** redrawn as a minimal instrument character; fewer placements, no mascot on store art
- **Real sample photo** in the stamp preview instead of the cartoon; contrast tests for both palettes and a theme guard test
- Store listing rewritten for 15 locales (title, short, full), new real-photo screenshots and feature graphic
- Unchanged by design: `Integrity.kt`, `PhotoPipeline.kt`, `StampRenderer.kt` (proof stamps and the SHA-256 ledger), permissions, data collection
## Previously: 4.0.0

- **Geotag only** stamp layout (`StampTemplate.NONE`): the image stays clean, EXIF GPS is still written on every photo; the stamp pixels for Full, Compact and Text only are unchanged
- **Project ZIP export**: `<Project>_<date>.zip` with `photos/`, `index.csv` (with SHA-256), `photos.kml` and `report.pdf` (up to 40 photos); streamed, cancellable, low-storage check
- **Quick share to WhatsApp** (consumer and Business) with a caption of place, coordinates, map link and time; falls back to the system chooser
- **Quick-capture widget** (2x1) and app shortcuts (New photo, Export project); opens the camera, the GPS gate still applies
- **Clearer onboarding**: sample photo, pick a layout, permission explainer; Skip everywhere
- Iris v2: 10 emotions, alive loop, tap reactions, "Show Iris" toggle. WizFeel sounds and haptics (sounds off by default). Settings in 6 groups, Rate row, update card and Play review gates (wiz-update 1.1)
- `material-icons-extended` replaced by an in-app line icon set (APK size)

## Previously: 3.0.0 — Midnight Survey redesign

- New identity: midnight navy + electric-teal GPS pin on every screen (`GpsTokens.kt`, `GpsType.kt`), Sora + Roboto Mono (Latin subset, OFL, 80 KB)
- Text-free vector launcher icon + monochrome (themed) layer, animated splash with the full wordmark, new Play icon; launcher label is now "GPS Camera"
- Mascot **Iris** (code-drawn, no dependency): onboarding, GPS gate, empty gallery, export card. Never on the camera, viewer or stamp. Brain in `engine/IrisBrain.kt` with unit tests
- Camera: glass top bar (project, level, note, stamp style, settings), quick row (flash, timer, ratio, live GPS chip, grid, exposure), teal shutter ring. Behaviour is unchanged; code split into `camera/`
- GPS gate: 3 clear steps with live accuracy meter; Iris "locked" then fade to the camera
- Gallery: teal verified / amber edited badges, mono date headers, export-done card, map zoom fix for photos taken at one spot
- Settings: About with wordmark and privacy-policy link
- Ads-ready, ad-SDK-free: `wiz-ads` 0.3 (`--no-sdk`), `AdsSetup.ENABLED=false`, no ad SDK, no AD_ID. Google Play update popup (`wiz-update`), never over the camera
- Store art rebuilt from the real app: `store-assets/` (icon, feature graphic, 8 screenshots, Iris SVG/PNG), listing text in `fastlane/metadata/android/en-US`
- Unchanged on purpose: capture quality, EXIF, stamp geometry, integrity ledger and key, export formats, project folders

## Previously: 2.1 — Wiz look and motion (superseded by 3.0.0; the yellow theme is gone)

- Wiz black-and-yellow theme across every screen, new launcher icon (drawn in `tools/StoreArt.java`)
- Camera: GPS lock glyph (sonar rings while searching, reticle when locked), compass rose, viewfinder corners,
  shutter press + ring burst, capture flash, the new photo flies into the gallery slot, stamp slides in on style change
- GPS gate: satellite "locking on" hero; gallery empty-state illustration; sliding screen transitions; chips pop a check
- Performance: decorative motion runs on a throttled clock (≤30 fps, 15 fps for the GPS glyph) read only in the draw
  phase; it stops while capturing, when GPS is locked, when the window is unfocused, under Battery Saver, or with
  animations off. Measured on the emulator with the preview running and live GPS: 8–16 % CPU, ~137 MB PSS.
- Store listing and art: `fastlane/metadata/android/en-US` (title, descriptions, changelog, icon, feature graphic,
  7 framed screenshots), also copied to `store-assets/`.

## New in 2.0

**Projects and field work**
- Projects: pick or create one from the Project pill on the camera. New photos are filed under it, saved in `Pictures/Wiz GPS Camera/<Project>` and the project name is printed on the stamp
- Quick tags (Before, After, Damage…) in the note dialog; manage them in Settings
- Gallery: filter by project, search notes/addresses/IDs, select all, move photos to another project
- Map view of all photos with a location; tap a pin to open the photo
- Export the shown or selected photos as a **PDF report** (photo, address, coordinates, GPS accuracy, time, ID and integrity verdict per photo), **CSV** or **KML** (Google Earth). Files go to `Download/Wiz GPS Camera` and the share sheet opens
- Photo details show the address, project and an "Open in Maps" button

**Stamp**
- Styles: Glass, Classic, Light, Bold (accent bar), Minimal — also in the camera's stamp sheet
- Accent colour, card opacity (30–100 %) and text size (80–140 %)
- Coordinate formats: decimal, degrees/minutes/seconds, UTM, MGRS
- Metric or imperial units; 21 time zones

**Camera**
- Flash Off / Auto / On / Torch
- Exposure compensation slider (EV button in the top bar)
- Volume keys take a photo; optional shutter sound
- Live compass heading on the preview
- Option to save front-camera photos unmirrored

**Polish**
- Branded splash screen (SplashScreen API) and a first-run walkthrough
- Tapping anywhere on a settings row toggles it
- Release builds are minified and resource-shrunk (about 8 MB APK)
- Unit tests for the coordinate maths (`gradle testDebugUnitTest`)

## What's new in 1.3.0 — redesign
- **Camera:** full-width rounded preview, floating glass controls (flash, timer 3 s/10 s, aspect, grid, level, settings), live GPS chip with a pulsing dot (accuracy and place name), zoom preset pills (0.5× / 1× / 2× / 5×, depending on the lens), last-photo thumbnail that pops after each shot, springy shutter with a progress ring, spinning camera-flip button and a big animated countdown
- **Stamp sheet:** tap the layout pill on the camera to change layout, position and fields without leaving the viewfinder
- **Note:** one tap to add, edit or clear the note printed on photos
- **GPS start screen:** sonar animation, plain-language copy and a 3-step checklist (permission → GPS on → fix)
- **Settings:** live stamp preview at the top, icons on every row, pill choices instead of plain chips
- **Gallery:** photos grouped by Today / Yesterday / date, rounded tiles, clear selection marks, friendly empty state, viewer with date, "n of N", a readable verification chip and labelled actions
- Light haptic tick on every toggle, smooth fades between screens, dark launch window (no white flash)

## Features
**Core**
- The app stays closed until precise location is allowed, GPS is switched on and a fresh GPS fix has arrived (GPS gate screen)
- Vibrates when a photo is taken (switch off in Settings)
- Quality: maximize-quality capture mode, camera JPEG quality 100, saved at JPEG 98, photo size up to 16 MP
- CameraX preview and capture (photo size 5 / 8 / 12 MP), correct rotation in portrait and landscape
- Continuous high-accuracy GPS with a freshness dot ("±5 m · 3s ago") on the camera screen
- GPS, altitude, direction, time zone offset and a photo ID written into the JPEG's EXIF
- Offline-safe address: last resolved addresses are cached; if lookup fails the stamp shows coordinates
- In-app gallery: grid, full-screen viewer, multi-select, share (the saved file is sent as-is) and delete

**Stamp**
- Default stamp: frosted card, map with red pin on the left, divider, then place title, street line, Lat/Long and date/time
- Templates: Full with map, Compact, Text only; position Bottom / Top / Left; every field can be toggled
- Custom note, altitude, compass heading, speed, plus code, optional weather (Open-Meteo)
- Date format, 12/24-hour clock, time zone choice, optional GMT offset
- Logo (picked from the gallery) and watermark text
- The live preview and the saved photo use the same renderer

**Camera**
- Screen layout: header with logo, quick row (flash, aspect ratio 4:3 / 16:9 / 1:1, GPS status pin, grid), shaped preview, ring shutter
- Tap to focus, pinch to zoom, grid lines, level indicator, 3 s / 10 s timer, burst (3 or 5) — timer, burst and level are switched in Settings

**Trust and proof**
- Mock-location detection (flag on the photo, or block capture)
- Network time check: time is anchored to a server clock and a warning is printed if the phone clock is off
- Tamper evidence: SHA-256 of every saved photo is kept in a private ledger signed with an Android Keystore key; the gallery marks edited files. Verifiable only inside this app on the same phone (not after reinstall).

## Notes
- minSdk is now 29 (Android 10) so photos can be saved without a storage permission.
- The gallery lists photos this install created. After reinstalling, older photos remain in Pictures/Wiz GPS Camera but may not appear.
- Not yet done: translations (all text is English), ads, cloud backup, video with a live stamp, device testing on a range of phones.
- Photo metadata for projects, the map and exports is kept in the app's private storage; like the integrity ledger it does not survive a reinstall.

## Build
The workflow uses JDK 17 and Gradle 8.11.1:
- `gradle assembleDebug`
- `gradle assembleRelease bundleRelease` (when signing secrets are set)

## GitHub Actions signing secrets
For signed release output, configure:
- `KEYSTORE_BASE64`: base64-encoded JKS contents
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

Never commit the JKS or passwords into the repository.

## Permissions
Camera and precise location are requested at runtime. The app opens only after precise location is allowed, GPS is on and a fresh fix has arrived (see the GPS start screen).


## Brand assets
- Vector adaptive launcher icon (`res/drawable/ic_launcher_*.xml`), animated splash (`avd_splash.xml`) and wordmark branding
- Store art sources: `store-assets/_src/*.html`, `store-assets/icon.svg`, `store-assets/mascot/iris.svg`; icon concepts in `store-assets/icon-concepts/`
- Privacy policy: `privacy-policy.html` (repo root) and `app/src/main/assets/privacy-policy.html`; review the contact email before publishing

## Production builds
GitHub Actions workflow `.github/workflows/android.yml` builds a signed release APK and AAB using repository secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD`.
