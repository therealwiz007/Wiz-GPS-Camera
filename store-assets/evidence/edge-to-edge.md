# Edge-to-edge callers: before / after (5.2.0, 2026-12-12)

Method: release APK (R8), `dexdump -d` on every classes*.dex, caller class resolved through that build's `mapping.txt`.
Play finding (5.1.0): `Window.setStatusBarColor`, `Window.setNavigationBarColor`, `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES`, starting in `b.q.ab.p.b`.
`b.p.b` in the 5.1.0 mapping = `androidx.activity.EdgeToEdgeApi28.adjustLayoutInDisplayCutoutMode` (activity-compose 1.10.1).

## App source (`grep -rnE ... app/src`): 0 hits before and after
Only `MainActivity.kt` calls `enableEdgeToEdge(...)` (before `setContent`, one activity in the manifest).

## Before (5.1.0 code, activity-compose 1.10.1, splashscreen 1.0.1, BOM 2025.02.00, fragment 1.8.6)
| Call | Owning class (mapping) | Library |
|---|---|---|
| setStatusBarColor + setNavigationBarColor | b.o EdgeToEdgeApi26, b.q EdgeToEdgeApi29 | androidx.activity 1.10.1 |
| layoutInDisplayCutoutMode (SHORT_EDGES) | b.p EdgeToEdgeApi28, b.r EdgeToEdgeApi30 | androidx.activity 1.10.1 |
| setDecorFitsSystemWindows | O1.G WindowCompat$Api30Impl | androidx.core |
| setSystemUiVisibility | O1.c0/e0 WindowInsetsControllerCompat$Impl26/30, x.c, PlayCoreDialogWrapperActivity | androidx.core, Play core |

## After (activity-compose 1.13.0, splashscreen 1.2.0, BOM 2026.06.01, fragment 1.8.9)
| Call | Owning class | Library |
|---|---|---|
| setStatusBarColor + setNavigationBarColor | b.q EdgeToEdgeApi26, b.s EdgeToEdgeApi29, b.u EdgeToEdgeApi35 | androidx.activity 1.13.0 (newest cached) |
| layoutInDisplayCutoutMode | b.r EdgeToEdgeApi28, b.t EdgeToEdgeApi30, R1.u compose-ui window Api28Impl (Dialog/Popup) | androidx.activity 1.13.0, androidx.compose.ui |
| setDecorFitsSystemWindows, setSystemUiVisibility | B.e ContextUtil$Api30Impl (CameraX), g2.j0/k0 WindowInsetsControllerCompat | camera-core 1.4.2, androidx.core |
| setSystemUiVisibility | PlayCoreDialogWrapperActivity | Play core (app-update/review) |

LIBRARY-INTERNAL: EdgeToEdgeApi26/28/29/30/35 from androidx.activity 1.13.0 (this IS `enableEdgeToEdge`'s own implementation, the call Google tells apps to use; guarded by API level)
LIBRARY-INTERNAL: Api28Impl from androidx.compose.ui (Dialog/Popup window)
LIBRARY-INTERNAL: ContextUtil$Api30Impl from androidx.camera:camera-core 1.4.2 (newest cached; no newer in the offline cache)
LIBRARY-INTERNAL: WindowInsetsControllerCompat$Impl26/Impl30 from androidx.core
LIBRARY-INTERNAL: PlayCoreDialogWrapperActivity from com.google.android.play (app-update 2.1.0 / review 2.0.2, newest cached)

Result: the app's own code has no caller; the libraries were moved to the newest versions in the offline cache. Remaining callers are library-internal and cannot be removed without dropping `enableEdgeToEdge`. Haiku reads the Play recommendation after upload and reports whether the item remains.
