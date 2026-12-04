# Screenshot captions (en-US), frames 1080x1920, real emulator captures in raw/

| # | Headline | Subline | Screen (real app capture) | Mascot |
|---|---|---|---|---|
| 1 | GPS map stamp. / On every photo. | Address, map, coordinates and time on every photo | Camera, live stamp over a real site photo | none |
| 2 | Proof that holds. / Tamper check built in. | Verified originals with a built-in tamper check | Photo viewer, Verified original badge | none |
| 3 | Fresh GPS fix. / Every shot. | Shoot only once the GPS lock is fresh | GPS gate (Switch on GPS step) | none |
| 4 | Your stamp. / Your format. | Choose layout, style and what shows on the photo | Stamp style sheet with the real photo | none |
| 5 | Sorted by site. / Ready to hand over. | Projects keep every site photo in one place | Gallery, project filters, Verified ticks | none |
| 6 | Every photo. / On the map. | See where each photo was taken, on the map | Photo map, one pin colour per project | none |
| 7 | One project. / One report. | PDF, CSV, KML or ZIP in one tap | Export menu (done card shows Iris, so the menu is used) | none |
| 8 | Send with / location link. | Address, coordinates and a map link in one caption | Share with location dialog | none |

Capture setup: debug build on the wiz35 emulator (API 35), mock GPS fix 12.9716, 77.5946 via `adb emu geo fix`.
Six real Pexels site photos were pushed to the app and run through the production PhotoPipeline by a temporary,
uncommitted seeding patch, so the stamp, ledger (Verified), projects, map and export are real app output.
Shot 1 uses a Pexels photo as a viewfinder overlay (the emulator virtual camera cannot be repositioned); the stamp
and chrome are the live app. The status bar shows the real emulator clock (demo mode not applied).
Frame HTML: `_src/frame.html?n=<1-8>&l=<locale>`; feature graphic: `_src/feature.html`.
Localized sets (hi, ar RTL, id, pt-BR, es-419, ru) reuse the English captures with machine-translated headline and subline.
