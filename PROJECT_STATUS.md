# Project Status

Last updated: 2026-08-05 (America/Phoenix)

## Current phase

Environment and device preflight. Full application implementation has not started.

The target is a local-first, local-network Android streaming system with two roles:

- Sender: Samsung Galaxy S21+ 5G pilot device, with the same APK required to support the Samsung Galaxy S20 5G.
- Receiver: Amazon Fire HD 10 (7th Generation), compatible with Fire OS 5 / Android API 22.

No device serial numbers, ADB transport IDs, IP addresses, or other device identifiers may be committed. Transient device data belongs only under ignored paths such as `.tooling/`, `.devices/`, or `device-data/`.

## Product constraints

- Sender `minSdk`: Android 10 / API 29 unless a documented device finding forces a change.
- Receiver `minSdk`: Android 5.1 / API 22.
- Do not hardcode behavior for the S21+.
- Detect display dimensions, refresh rate, orientation, hardware encoders, playback-audio capture support, and network capabilities at runtime.
- The S21+ is the development and pilot-test sender.
- The S20 5G is a required compatibility and acceptance-test sender before the sender application is complete.
- Transport must work over the local network and must not depend on a cloud service.
- Receiver video must use available hardware H.264 decoding, with fullscreen rendering and audio playback.

## Host preflight

| Item | Result |
| --- | --- |
| Host | Steam Deck, x86_64, SteamOS 3.8.16 (holo) |
| Kernel | Linux 6.16.12-valve24.5-1-neptune-616-gb2f7cfe85e45 |
| Workspace filesystem | `/dev/nvme0n1p8` |
| Free space at preflight | 751,379,415,040 bytes (about 700 GiB) |
| Git | Repository already initialized on `main`; preflight checkpoint created after this document was validated |
| System Java / `javac` | Not installed or not on `PATH` |
| System Gradle | Not installed or not on `PATH` |
| System Android SDK CLI | `sdkmanager` and `avdmanager` not installed or not on `PATH` |
| System ADB | Not installed or not on `PATH` |
| Android environment variables | `ANDROID_HOME`, `ANDROID_SDK_ROOT`, and `JAVA_HOME` unset |
| Project-local ADB | Android SDK Platform-Tools 37.0.1 under ignored `.tooling/android-sdk/platform-tools/` |
| Platform-Tools archive | Valid ZIP; downloaded from Google's stable Linux Platform-Tools URL; SHA-256 `d230f13842f60f782a8645f9c813f8f845bf36089ea7289f28c48f17979313f1` |
| Host modifications | None; no `sudo` and no SteamOS system-file changes |

The full build toolchain is not installed yet. Java, Android SDK command-line tools/platform packages, and a Gradle wrapper should be bootstrapped project-locally in the next phase. Gradle distributions and caches must remain in ignored project-local storage.

## Connected-device preflight

USB vendor enumeration and authorized ADB queries confirm one Amazon/Lab126 Fire device and one Samsung Galaxy device. Exactly two devices were visible and authorized during preflight. Their serial numbers and ADB transport IDs were used only transiently and were not written to tracked files.

| Role | Identity | OS / API | Relevant detected capabilities | Status |
| --- | --- | --- | --- | --- |
| Sender pilot | Samsung Galaxy S21+ 5G, model SM-G996U (`t2q`) | Android 15 / API 35 | Snapdragon 888 / QTI SM8350; arm64-v8a plus 32-bit ABIs; about 7.2 GiB RAM; 1080×2400 panel; declared 48/60/96/120 Hz modes; OpenGL ES 3.2; hardware QTI H.264 encoder; 48 kHz stereo audio path; Wi-Fi, Wi-Fi Direct, Aware, Passpoint, and RTT feature flags | Authorized and inspected |
| Receiver | Amazon Fire HD 10 (7th Generation), model KFSUWI (`suez`) | Fire OS based on Android 5.1.1 / API 22 | MediaTek MT8173; armeabi-v7a; about 1.77 GiB RAM; 1200×1920 panel at 60 Hz; OpenGL ES 3.1; hardware MediaTek H.264 decoder; 48 kHz stereo output; Wi-Fi, Wi-Fi Direct, and Ethernet feature flags | Authorized and inspected |
| Sender acceptance | Samsung Galaxy S20 5G | Minimum supported sender is API 29 | Must be detected at runtime | Not part of the current USB preflight; required before sender completion |

### Codec and audio findings

- The S21+ exposes the hardware `c2.qti.avc.encoder` / `OMX.qcom.video.encoder.avc` path. Its device codec declarations cover H.264 sizes through 4096×4096 and include performance points well above the intended 1080p/60 ceiling. These are declarations, not a sustained thermal or latency benchmark; the app must query `MediaCodecList`/`VideoCapabilities` and run real encode tests.
- The Fire exposes the hardware `OMX.MTK.VIDEO.DECODER.AVC` path with adaptive playback and a declared size range of 64×64 through 1920×1088. Its performance file reports a measured 1920×1080 range of 50–100 fps. Real 1080p/60 stability and latency still require an app-level test.
- The Fire panel's 1200×1920 native dimensions exceed the decoder's 1088-pixel declared height. Streams must stay inside 1920×1088. Portrait and S21/S20 aspect ratios require runtime rotation/scaling or letterboxing; directly encoding raw display dimensions is not compatible with the receiver.
- Both devices expose AAC-LC software codec components; the S21+ also declares a Samsung C2 AAC encoder. The Fire audio output reports 48 kHz, stereo, with a 768-frame normal buffer and 384-frame HAL buffer.
- The S21+ is platform-eligible for Android playback-audio capture because it is running API 35 and exposes MediaProjection/audio-policy services. Actual game audio remains conditional on the source app's capture policy, audio usage, profile, and any protected-content restrictions, so per-game validation is required.

## Decisions and blockers

- Platform-Tools is project-local because the host has no ADB installation.
- `scripts/adb-local` keeps ADB keys, logs, and other state inside ignored `.tooling/` paths. It uses `bwrap` because ADB 37 initializes the normal per-user `.android` directory before processing commands.
- No device-preflight blocker remains. Both attached devices were authorized and inspected.
- The missing Java, SDK command-line/build packages, and Gradle tooling block compilation until a project-local toolchain is bootstrapped.
- The Fire decoder's 1920×1088 limit is a design constraint, not a blocker; the first video milestone must enforce decoder-safe dimensions.
- The S20 5G is not currently attached. It is not a blocker for initial development, but it remains a mandatory acceptance gate.
- No application modules or streaming implementation have been created.

## Recommended first implementation milestone

After toolchain bootstrap, build a capability-probed, video-only local vertical slice:

1. Create separate sender and receiver app modules with sender `minSdk 29` and receiver `minSdk 22`.
2. On the sender, report runtime display/orientation/refresh-rate, network, and `MediaCodec` H.264 encoder capabilities; obtain `MediaProjection` consent and encode a conservative H.264 stream without S21-specific assumptions. Normalize output to a Fire-safe ceiling, initially 1280×720 at 30 or 60 fps, before attempting 1920×1080.
3. Send the stream over a simple local-network transport with explicit framing and reconnect behavior.
4. On the Fire tablet, report H.264 decoder capabilities, decode through `MediaCodec` to a fullscreen `Surface`, and measure startup latency, sustained frame delivery, and thermal stability.
5. Keep game-audio capture out of this first slice, but validate the sender's API-29 playback-capture eligibility and codec support before designing the synchronized audio path.

This milestone de-risks the API-22 receiver and hardware codec path before audio synchronization and production transport complexity are added.
