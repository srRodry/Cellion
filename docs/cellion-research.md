# Cellion research alpha 1 — Pixel Code

Upstream: ARMSX3 / RPCS3, base 972fbd2a5aacb6e3c5602b07e8d6abfd3287f7ee. Preserve upstream copyright and GPL-2.0-only terms. No firmware or games are distributed. Android package com.pixelcode.cellion; internal JNI names remain unchanged for compatibility. This is a diagnostic baseline, not a claimed performance improvement. Frame generation and upstream in-app updater are disabled for the research build. The inherited release signing falls back to a debug key; CI keys may differ between runs. Do not use this alpha for production data.

## Army of Two: The Devil's Cartel benchmark
- Device: Snapdragon 8+ Gen 1 / Adreno 730, Android 15. Record game serial, game update, firmware, driver version, resolution scale, configuration, device temperature and power mode.
- Use owned PS3 game and firmware. Run the same reproducible mission/checkpoint, with identical settings on upstream and Cellion. Start with Vulkan and no frame generation. Compare system driver vs Turnip in separate runs.
- Capture 2 minutes after warm-up and at least 15 minutes sustained; distinguish cold shader/SPU cache runs from warm ones. Compare native/50% resolution and record actual output resolution.
- Export RPCS3 log or collect adb logcat (filter CELLION_FRAME_WINDOW). Record Android thermal status, audio, visual correctness, and game speed. Pause/menu/background transitions contaminate flip timing; exclude those windows and state why.
- Each five-second window reports actual guest flip callback rate, interval count, longest interval and counts above 33.334, 50 and 100 ms. These are not GPU timestamps or proof of unique rendered frames; do not confuse with display refresh or generated frames. Counts overlap.
- A 30 FPS target requires 33.33 ms average frame budget; evaluate sustained windows and tail latency, not a peak.
- For bottleneck attribution use upstream profileable Android build with simpleperf, PPU/SPU/RSX thread traces and existing ARMSX3 PGO modes (generate/use). Profile in a separate run and compare non-instrumented builds. Do not apply unsafe SPU timing or graphics accuracy hacks before confirming their effects.

## Build
The Android-only workflow uses the upstream pinned toolchain and dependency commits, disables ZeroFG, and stages an APK artifact. Enable Actions on the fork if necessary. Build status and runtime compatibility must be verified before claiming a release. Preserve master and work on research/army-tdc-optimization.
