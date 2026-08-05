# Handoff

## Safe resume point

The repository has completed host and two-device preflight. No sender or receiver application code exists yet. The immediate task is to bootstrap a project-local Java/Android/Gradle toolchain, then begin the first implementation milestone in `PROJECT_STATUS.md`.

This workspace is temporarily on Steam Deck internal storage at `/home/deck/phone-display-streaming-work` while the normal external project drive is disconnected.

## Rules to preserve

- Work inside this repository. Do not install system packages, use `sudo`, or modify SteamOS without explicit user approval.
- Put downloaded JDKs, Android SDK packages, and other tools under `.tooling/`.
- Keep Gradle user state project-local, for example with `GRADLE_USER_HOME` pointing under `.tooling/gradle-home/`.
- Never write device serials, ADB transport IDs, IP addresses, saved device lists, ADB keys, or other device identifiers to tracked files.
- Sender `minSdk` is API 29. One sender APK must support both Galaxy S21+ 5G and Galaxy S20 5G through runtime capability detection.
- Receiver `minSdk` is API 22 for the Fire HD 10 (7th Generation).
- The S20 5G is a required acceptance-test device even though it is not part of the current USB preflight.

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

## Toolchain work still required

Keep all installs local and record pinned versions/checksums when selected:

1. Install a compatible JDK under `.tooling/`.
2. Install Android SDK command-line tools under `.tooling/android-sdk/`.
3. Use `sdkmanager` with a project-local SDK root to install the selected compile platform and build-tools packages.
4. Add a Gradle wrapper to the repository; keep downloaded distributions and caches under ignored `.tooling/gradle-home/`.
5. Generate `local.properties` only as an ignored machine-local file.

## Next milestone

Implement the video-only, capability-probed sender-to-receiver vertical slice described in `PROJECT_STATUS.md`. Audio capture, synchronization, adaptive bitrate, and production hardening follow only after hardware H.264 encode/decode and API-22 receiver behavior are proven on the real devices.
