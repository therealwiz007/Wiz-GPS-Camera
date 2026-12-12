# largeHeap decision (5.2.0): KEPT

Test (emulator wiz35, API 35, heap growth limit 192 MB, largeHeap 576 MB), release build, debug-signed for local install:
| Build | 3 photos at the camera's maximum | 41-photo site report (42 pages, 4.7 MB) | Result |
|---|---|---|---|
| largeHeap=true (5.2.0 code) | OK | OK, Java heap flat ~33 MB | PASS |
| largeHeap removed (temporary build) | OK | OK, Java heap ~30 MB | PASS |

Why it is still kept: the emulator's virtual camera tops out at 1920x1440 (2.8 MP), so neither run reaches the worst case the Settings allow (16 MP). A 16 MP capture is ~64 MB decoded, and the rotated copy doubles it to ~128 MB at the same moment, plus the app's own ~60 MB. That does not fit the 128-192 MB limit of many phones. Without largeHeap the capture would either OOM or, with the new `DecodeSpec.captureSample` guard, be saved at half resolution, which the release must never do (saved photo quality stays identical). The streamed report and the sampled decodes no longer need the big heap, so the only remaining reason is the single full-size capture.
Next step to retire it for real: capture and rotate in one pass (decode with a region decoder or rotate via the stamp canvas) so the peak is one bitmap, then re-test on a real 16 MP phone.
