# osmdroid: R8 keeps nothing broad (PLAN 4). Map tiles, the tile cache and Configuration use plain calls, no reflection.
# Verified on a release build: camera map, stamp map tile, site-report PDF (store-assets/evidence/r8-osmdroid.md).
-dontwarn org.osmdroid.**
