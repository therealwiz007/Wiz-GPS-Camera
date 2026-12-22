# Native debug symbols (5.3.0)

`ndk { debugSymbolLevel = "FULL" }` set on the release build type. The AAB has no `BUNDLE-METADATA/com.android.tools.build.debugsymbols` entry because the only native libs are prebuilt, already-stripped AndroidX ones (libimage_processing_util_jni, libsurface_util_jni, libandroidx.graphics.path); `extractReleaseNativeDebugMetadata` has nothing to extract. Nothing to upload to Play; if the Play warning stays after upload it is about those AndroidX libs and cannot be fixed from this repo.
