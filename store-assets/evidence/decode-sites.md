# BitmapFactory decode sites (Play "BitmapFactory without downsampling": 4 sites)

Play's obfuscated sites, resolved through the 5.1.0 release mapping (R8 inlines small helpers into the caller):
| Play site | Resolves to | Source decode | Fix in 5.2.0 |
|---|---|---|---|
| R2.p3.a (inSampleSize not set) | `PhotoPipeline.process` | `PhotoPipeline.kt` full-resolution capture decode | explicit `ImageUtil.options(...)`, deliberate `inSampleSize = 1` for the saved file (comment in code), bounds pass first that only steps the sample up if capture + rotated copy cannot fit the heap |
| R2.S0.d (missing Options) | `CameraScreenKt` (inlined `LogoStore.load`) | `Util.kt` `decodeFile(path)` with no Options, run during composition | `LogoStore.load` = bounds pass + `ImageUtil.options(sample for 256 px)`, decoded on `Dispatchers.IO` via `rememberLogo`, cached |
| R2.T3.c (missing Options) | `SettingsScreenKt` (inlined `LogoStore.load`, stamp preview) | same | same (`rememberLogo`) |
| G1.b.c (missing Options) | `androidx.core.graphics.drawable.IconCompat$Api23Impl` | library code (androidx.core); no app source calls it | none in app code; log as library-internal |

Every `BitmapFactory.decode*` in `app/src` now passes explicit Options built by `ImageUtil.options(sample, bounds)` (config ARGB_8888 explicit):
- `ImageUtil.decodeSampled` (gallery viewer 2048 px, export 1400 px, logo save 256 px): bounds pass, `DecodeSpec.sampleSize`
- `ImageUtil.decodeFileSampled` (logo, 256 px)
- `PhotoPipeline.process` (saved photo, sample 1 on purpose)
Thumbnails use `ContentResolver.loadThumbnail` (system-sampled). No decode happens only to lay out or preview at full size.
Unit tests: `DecodeSpecTest` (7).
