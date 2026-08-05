# Handoff

## Safe resume point

The repository has completed host/device preflight, project-local toolchain bootstrap, the empty three-module build, and physical install/launch acceptance on both assigned devices. Video implementation has not started. Resume with the authenticated, capability-probed video-only milestone only when requested.

This workspace is temporarily on Steam Deck internal storage at `/home/deck/phone-display-streaming-work` while the normal external project drive is disconnected.

## Rules to preserve

- Work inside this repository. Do not install system packages, use `sudo`, or modify SteamOS without explicit user approval.
- Put downloaded JDKs, Android SDK packages, and other tools under `.tooling/`.
- Keep Gradle user state project-local, for example with `GRADLE_USER_HOME` pointing under `.tooling/gradle-home/`.
- Never write device serials, ADB transport IDs, IP addresses, saved device lists, ADB keys, or other device identifiers to tracked files.
- Sender `minSdk` is API 29. One sender APK must support both Galaxy S21+ 5G and Galaxy S20 5G through runtime capability detection.
- Receiver `minSdk` is API 22 for the Fire HD 10 (7th Generation).
- The S20 5G is a required acceptance-test device even though it is not part of the current USB preflight.
- Do not implement audio, AccessibilityService, or gesture injection during the video-only milestone.

## Local ADB

The ignored Platform-Tools installation is at `.tooling/android-sdk/platform-tools/`. Use the tracked wrapper so ADB state stays under `.tooling/`:

```bash
scripts/adb-local devices -l
```

In a restricted execution environment, USB access and ADB's local daemon socket may require approval/escalation. The wrapper itself does not use `sudo` and does not write to the normal `/home/deck/.android` directory.

If either device is `unauthorized`, unlock it, accept the USB-debugging fingerprint prompt, and rerun the command. Do not copy raw output into tracked documentation.

If `.tooling/` is missing after moving or recloning the repository, download Google's current Linux SDK Platform-Tools ZIP to `.tooling/downloads/`, verify the archive, and extract it so the executable is at `.tooling/android-sdk/platform-tools/adb`.

## Device preflight result

The S21+ pilot is Android 15 / API 35 with a QTI hardware H.264 encoder and 1080×2400 display modes from 48 through 120 Hz. The Fire receiver is Android 5.1.1 / API 22 with a MediaTek hardware H.264 decoder, a 1200×1920 60 Hz panel, and a 48 kHz stereo output path. Full details are in `PROJECT_STATUS.md`.

The critical receiver constraint is that the hardware decoder declares a maximum of 1920×1088 even though the panel is 1200×1920. The sender must not transmit raw phone dimensions. Normalize, rotate, scale, or letterbox into decoder-safe coded dimensions, starting with 1280×720. Runtime codec queries remain mandatory because static codec XML is only a preflight indication.

Playback audio capture on API 29+ also depends on the captured app's policy and usage type; platform availability alone does not guarantee that every game permits capture.

## Project-local toolchain

Installed under ignored `.tooling/`:

- Temurin JDK 17.0.20+8;
- Gradle wrapper 8.11.1;
- Android Gradle Plugin 8.9.2;
- Android command-line tools package 15859902 / `sdkmanager` 22.0;
- Android API 35 platform revision 2;
- Build Tools 35.0.0;
- Platform-Tools 37.0.1.

The user explicitly reviewed and accepted the Android SDK License Agreement. Do not run blanket or automatic license-acceptance commands for any future package.

Build and lint only through the local wrapper helper:

```bash
scripts/gradle-local --no-daemon clean assembleDebug
scripts/gradle-local --no-daemon lintDebug
```

The restricted execution environment may require approval for Gradle's loopback daemon socket even with `--no-daemon`, because Gradle uses a single-use daemon. All Gradle state remains under `.tooling/gradle-home/`.

The newest command-line tools cause a non-fatal SDK XML v4 versus AGP parser v3 warning. Both assembly and lint pass; do not churn tool versions solely to hide the warning.

## Skeleton acceptance result

- Sender debug APK: installed on the Galaxy S21+ and launched successfully; the user confirmed the expected skeleton text, responsiveness, and no unexpected prompt.
- Receiver debug APK: installed on the Fire HD 10 and launched successfully; the user confirmed the expected skeleton text, responsiveness, and no unexpected prompt.
- ADB also confirmed both processes and application windows remained present after launch.
- Toolchain/skeleton build checkpoint: `379a5f9`.
- The acceptance documentation checkpoint follows this update; video code is intentionally absent.

## Transport and future control

The initial transport is a dependency-free, framed `TCP_NODELAY` session over Java/Android platform sockets. This avoids unproven API-22/armeabi-v7a native artifacts. Authenticate with a fresh receiver nonce and HMAC-SHA-256 proof derived from the ephemeral pairing code/token before accepting capabilities, media, or control messages; compare proofs in constant time and enforce payload limits and timeouts. Manual IP entry is acceptable and no cloud/relay path is allowed.

Future Fire-side interaction will capture taps, long presses, swipes, and drag gestures, normalize coordinates to the actual video rectangle excluding letterboxing, and send them over the authenticated low-latency control channel. The phone will reproduce only approved gestures using a narrowly configured mechanism. The S21+ is the pilot and the S20 5G is the acceptance device. Do not add AccessibilityService or gesture injection in this milestone.

## Required sender wake and lock behavior

This is a future implementation requirement; no wake or lock code exists at this checkpoint.

- During an authenticated active streaming session, prevent automatic sleep, automatic lock, capture suspension, and network interruption caused by inactivity.
- Accepted remote touches from the Fire reset applicable session and inactivity tracking.
- Acquire wake protection only after authentication succeeds and while the session remains active.
- Release all wake protection on stop, disconnect, failure, or a bounded session timeout.
- Never change the user's global screen-timeout setting.
- Never inject periodic fake touches as a keep-awake mechanism.
- Preserve manual power-button locking; session wake protection must not defeat it.
- Never automatically wake or unlock a phone that the user deliberately locked.
- The final acceptance test must run past the configured automatic screen timeout while streaming, verify uninterrupted capture/network delivery, then stop streaming and verify normal automatic timeout behavior resumes.

## Next milestone

Implement the video-only, capability-probed sender-to-receiver slice described in `PROJECT_STATUS.md`. Begin near 1280×576 at 30 fps for the S21+ landscape aspect ratio and stay within the Fire decoder's 1920×1088 limit. Audio capture, gesture injection, synchronization, adaptive bitrate, and production hardening follow only after hardware H.264 encode/decode and API-22 receiver behavior are proven on the real devices.
