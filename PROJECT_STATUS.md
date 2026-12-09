# Project Status

Last updated: 2026-08-05 (America/Phoenix)

## Current phase

Toolchain bootstrap and empty project skeleton acceptance are complete. Both empty apps build, install, launch, and remain responsive on their assigned devices. The video transport, capture, and decode implementation has not started.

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
- Audio and remote-touch injection are out of scope for the video-only milestone.
- Future touch control must use an authenticated channel and coordinates normalized to the displayed video rectangle, excluding letterboxing.

## Host preflight

| Item | Result |
| --- | --- |
| Host | Steam Deck, x86_64, SteamOS 3.8.16 (holo) |
| Kernel | Linux 6.16.12-valve24.5-1-neptune-616-gb2f7cfe85e45 |
| Workspace filesystem | `/dev/nvme0n1p8` |
| Free space at preflight | 751,379,415,040 bytes (about 700 GiB) |
| Git | Preflight checkpoint `6216884` and toolchain/skeleton build checkpoint `379a5f9` preserved |
| System Java / `javac` | Not installed or not on `PATH` |
| System Gradle | Not installed or not on `PATH` |
| System Android SDK CLI | `sdkmanager` and `avdmanager` not installed or not on `PATH` |
| System ADB | Not installed or not on `PATH` |
| Android environment variables | `ANDROID_HOME`, `ANDROID_SDK_ROOT`, and `JAVA_HOME` unset |
| Project-local ADB | Android SDK Platform-Tools 37.0.1 under ignored `.tooling/android-sdk/platform-tools/` |
| Platform-Tools archive | Valid ZIP; downloaded from Google's stable Linux Platform-Tools URL; SHA-256 `d230f13842f60f782a8645f9c813f8f845bf36089ea7289f28c48f17979313f1` |
| Host modifications | None; no `sudo` and no SteamOS system-file changes |

## Project-local toolchain

All installed tools, downloads, SDK licenses, caches, and generated artifacts are under ignored `.tooling/` or build-output paths. SteamOS was not modified and `sudo` was not used.

| Component | Pinned version / details |
| --- | --- |
| JDK | Eclipse Temurin 17.0.20+8; SHA-256 `be7668bc030d578b83d6d5ef9221d6d6729bbbca8cf94a7d52e16ac68b5a5a35` |
| Gradle | Wrapper and local bootstrap distribution 8.11.1; SHA-256 `f397b287023acdba1e9f6fc5ea72d22dd63669d59ed4a289a29b1a76eee151c6` |
| Android Gradle Plugin | 8.9.2 |
| Android command-line tools | Linux package 15859902; `sdkmanager` 22.0; SHA-256 `4e4c464f145a7512b57d088ac6c278c03c9eea610886b35a5e0804e74eedf583` |
| Compile SDK | Android API 35, platform revision 2 |
| SDK Build Tools | 35.0.0 |
| SDK Platform-Tools | 37.0.1 |
| App source/target bytecode | Java 8 for API-22 compatibility; Gradle runs on JDK 17 |

The user reviewed and explicitly accepted the Android SDK License Agreement before command-line tools and SDK packages were installed. No license was accepted automatically.

Build with `scripts/gradle-local`, which sets the JDK, SDK, Android user state, and Gradle user home to project-local paths. `local.properties` is generated locally and ignored.

The current command-line tools write SDK repository XML v4 while AGP 8.9.2's parser reports support through XML v3. Both `assembleDebug` and `lintDebug` complete successfully; retain this as a known warning and revisit only if SDK discovery becomes unreliable.

## Project skeleton

- `sender-phone`: Android application, `minSdk 29`, classic platform Views, no Compose or AndroidX dependency.
- `receiver-fire`: Android application, `minSdk 22`, classic platform Views, no Compose or AndroidX dependency.
- `stream-protocol`: Android library with `minSdk 22` and shared Java-only version, capability, frame-header, and control-message constants.
- The shared protocol reserves a gesture message type but contains no gesture capture, AccessibilityService, or injection implementation.
- `scripts/gradle-local --no-daemon clean assembleDebug` succeeds for all modules.
- `scripts/gradle-local --no-daemon lintDebug` succeeds for all modules.
- APK manifest validation confirms sender API 29 and receiver API 22 minimums.

### Skeleton device acceptance

- The sender debug APK installed on the manufacturer-detected Samsung device and launched with Android Activity Manager status `ok` (cold-launch total time approximately 667 ms).
- The receiver debug APK installed on the manufacturer-detected Amazon device and launched with Android Activity Manager status `ok` (launch total time approximately 429 ms).
- ADB process/window checks confirmed both expected application packages remained running after launch.
- The user physically verified the S21+ displayed “Sender skeleton ready / Video capture is not started.”
- The user physically verified the Fire displayed “Receiver skeleton ready / Waiting for video implementation.”
- Both applications were visually confirmed responsive with no crash or unexpected permission prompt.
- APKs, build reports, local configuration, ADB state, and all device identifiers remain ignored and untracked.

## Initial transport decision

No WebRTC or other native transport dependency is adopted. API-22 and armeabi-v7a compatibility has not been proven for a suitable current WebRTC artifact, and adding it would increase first-slice risk.

The first vertical slice will use Android/Java platform TCP sockets, which require no external library or native ABI artifact and are available on API 22. One `TCP_NODELAY` framed session will carry authentication, capabilities, codec configuration, video access units, keyframe requests, and health messages. This is intentionally minimal; head-of-line behavior will be measured before choosing a later media transport.

The receiver will display a fresh ephemeral pairing code/session token and listen only while the user starts a session. A fresh receiver nonce and HMAC-SHA-256 proof derived from the pairing token will authenticate the sender without transmitting the raw token. The receiver must reject all other messages until a constant-time proof check succeeds, impose strict frame-size/time limits, and close failed sessions. Manual local-IP entry is acceptable. No cloud service, relay, or unauthenticated media/control processing is allowed.

## Future interactive control

- The Fire receiver will eventually capture taps, long presses, swipes, and drag gestures on the displayed video.
- It will normalize gesture coordinates relative to the actual fitted video rectangle, excluding letterboxing.
- It will send gestures over the authenticated low-latency control channel.
- The phone will reproduce only approved gestures through a narrowly configured mechanism.
- The S21+ is the primary pilot sender, and the S20 5G remains required for compatibility acceptance.
- AccessibilityService and gesture injection must not be implemented during the video-only milestone.

## Sender session wake and lock policy

The following behavior is required for the future implementation but is documentation-only at this checkpoint:

- An authenticated active streaming session must prevent the sender phone from automatically sleeping, locking, suspending capture, or interrupting its network connection.
- An accepted remote touch from the Fire must reset applicable session and inactivity tracking.
- Wake protection must be acquired only while a session is authenticated and active.
- Wake protection must be released on stop, disconnect, failure, or a bounded session timeout.
- The implementation must not change the user's global screen-timeout setting.
- The implementation must not inject periodic fake touches to keep the device awake.
- Manual power-button locking must continue to work and must not be overridden by session wake protection.
- The application must not automatically wake or unlock a phone that the user deliberately locked.
- Final acceptance must prove that streaming continues beyond the phone's configured automatic screen timeout and that normal automatic timeout behavior resumes after streaming stops.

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
- The project-local Java/Android/Gradle toolchain is installed and the skeleton builds successfully.
- Empty sender and receiver applications are installed, launched, and physically accepted on their assigned devices.
- The Fire decoder's 1920×1088 limit is a design constraint, not a blocker; the first video milestone must enforce decoder-safe dimensions.
- The S20 5G is not currently attached. It is not a blocker for initial development, but it remains a mandatory acceptance gate.
- Empty application modules and the shared protocol skeleton are accepted. Streaming implementation has not started.

## Recommended first implementation milestone

Build a capability-probed, video-only local vertical slice:

1. Extend the accepted sender and receiver modules while preserving sender `minSdk 29`, receiver `minSdk 22`, and shared protocol API-22 compatibility.
2. On the sender, report runtime display/orientation/refresh-rate, network, and `MediaCodec` H.264 encoder capabilities; obtain `MediaProjection` consent and encode a conservative H.264 stream without S21-specific assumptions. Normalize output to a Fire-safe ceiling, initially near 1280×576 at 30 fps for the S21+ landscape aspect ratio, before attempting 1920×1080.
3. Send the stream over the authenticated framed local-network transport with explicit configuration, keyframe, limit, timeout, and reconnect behavior.
4. On the Fire tablet, report H.264 decoder capabilities, decode through `MediaCodec` to a fullscreen `Surface`, preserve aspect ratio, and measure startup latency, sustained frame delivery, and thermal stability.
5. Keep game-audio capture and remote-touch injection out of this slice.

This milestone de-risks the API-22 receiver and hardware codec path before audio synchronization and production transport complexity are added.

## Repository audit — 2026-12-08

Static review of the main branch and existing documentation. No runtime tests or local-device verification performed; historical acceptance records remain unchanged.

The tracked sender and receiver activities and shared protocol types remain consistent with the documented skeleton checkpoint. Video transport, capture and decode are not yet established. README updated to reflect historical skeleton acceptance; next milestone remains video-only, with S20 compatibility acceptance pending.
