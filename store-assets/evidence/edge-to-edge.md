# Edge-to-edge 5.3.0

- `MainActivity` no longer calls androidx `enableEdgeToEdge()`; `WizEdgeToEdge.apply()` (copied from PDF Master) is called before `setContent`. Icon colours still come from `GpsThemeHost`.
- App source grep (setStatusBarColor, setNavigationBarColor, setNavigationBarDividerColor, SYSTEM_UI_FLAG_, FLAG_TRANSLUCENT_, LAYOUT_IN_DISPLAY_CUTOUT_MODE, enableEdgeToEdge(, statusBarColor, navigationBarColor, windowTranslucent): only a comment line in MainActivity matches; calls = 0.
- Release APK (`dexdump -d` of every classes*.dex, R8 output): setStatusBarColor 0, setNavigationBarColor 0, setNavigationBarDividerColor 0, LAYOUT_IN_DISPLAY_CUTOUT_MODE 0. `Window.setDecorFitsSystemWindows` appears twice: both inside androidx.core `WindowCompat` (Api30Impl, the same one the PDF Master pilot ships). 5.2.0 still had library callers of the bar-colour setters; those are gone now.
- Emulator API 35, gesture navigation: camera, onboarding, gallery, settings, dialogs padded correctly (no content under bars). API 26-34 and 3-button nav: NOT TESTED.
- Play side: Haiku reads "For your next release" after upload.
