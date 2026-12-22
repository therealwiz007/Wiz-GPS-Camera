# R8: osmdroid keep narrowed (5.3.0)

Before: `-keep class org.osmdroid.** { *; }` + `-dontwarn`. Now: `-dontwarn org.osmdroid.**` only (nothing kept by hand).
Why it is safe: the app uses osmdroid through plain calls (MapView, TileSourceFactory.MAPNIK, Configuration.load, SqlTileWriter.loadTile); no tile source or config is looked up by name.

Test (release build, R8 + shrink, signed with the Android debug key only for emulator install, emulator wiz35 API 35, package com.wizlabs.gpscamera 5.3.0 (15)):
- camera map thumbnail in the stamp loads an OSM tile: PASS (store-assets/qa/2026-12-22/font2-camera-chip.png is the debug build; release shot r2 showed the same map tile)
- photo capture (stamp + map): PASS (first photo saved, gallery "First proof captured")
- site report PDF (Gallery > PDF): PASS, 152,190 B, header `%PDF-1.4`
- batch re-stamp: PASS (1 copy saved from the release build)
- no crash in `logcat AndroidRuntime:E` during the run.
Release APK (unsigned) 4,970,752 B -> before 5.3.0 changes 5,313,272 B (5.2.0).
