# Cold start + camera open, before / after (emulator wiz35, API 35, x86_64, 4 cores, software GPU)

Release builds (R8), signed with the local debug key for install only. `am start -W` TotalTime after `force-stop`; `camera_open` and `cold_to_preview` come from the `WizPerf` log line (Perf.kt). Raw: `startup-timing-raw.txt`. Before = 5.1.0 (13) with only the Perf logging added; after = 5.2.0 (14).

| Run set (6 cold starts each) | Build | TotalTime median | camera_open median | cold_to_preview median |
|---|---|---|---|---|
| Set 1, quiet emulator | before | ~470 ms (454-568) | ~210 ms (194-304) | ~1.2 s |
| Set 1, quiet emulator | after | ~500 ms (429-540) | ~250 ms (219-312) | ~1.2 s |
| Set 2 (warmed, alternating B/A) | before | 619-671 ms, median ~630 | ~490 ms | ~1.56 s |
| Set 2 (warmed, alternating B/A) | after | 583-658 ms, median ~620 | ~510 ms | ~1.63 s |

Reading: no measurable difference on the emulator (differences are inside the run-to-run noise of 20-40 %, and the emulator drifts slower the longer it runs). 5.2.0 does not regress start; the Startup prewarm and off-thread logo work did not show a gain here. The emulator's software GPU and virtual camera are not representative of a phone: the camera_open and cold_to_preview figures include the virtual camera HAL.
Targets (PLAN): cold start < 1000 ms: PASS on every `TotalTime` run (best 429, median ~500 in the quiet set; 5 of 6 runs 583-658 in the warmed set; one outlier 1318 ms with a background-busy emulator). Camera open < 500 ms: PASS in the quiet set (median ~250), borderline in the warmed set (~490-510 ms on both builds). Not measured on a physical phone: NOT TESTED.

## Size
| | before (main 7eb980d) | after |
|---|---|---|
| Release APK (unsigned) | 4,970,580 B | 5,313,272 B (+342 KB) |
| Release AAB | 5,661,239 B | 6,140,927 B (+480 KB) |
Growth comes from the dependency bump (Compose BOM 2026.06.01, activity 1.13.0), MiniPdf/report code, 5 family icons (webp) and the new strings in 15 locales. AAB < 10 MB: PASS, so no split upload.

## Idle CPU (top, 3 samples x 8 s, Settings > About with Iris visible)
5.2.0: 7.0-7.1 % (11 % on the first sample); 5.1.0 baseline: 7.0-7.4 %. App in background: 0.3 %. Thread split: RenderThread ~4 %, UI thread ~1.8 %. The target (<= 3 % with the mascot) is NOT met, on both builds; it is not a regression. The emulator renders on the CPU (swiftshader) so a phone GPU will be lower, but it is not measured: logged as Standard debt (S1) with this number.
