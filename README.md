# Mobile LAN Remote Display and Control System

Mobile LAN Remote Display and Control System is a local-first Android project for turning a compatible tablet into a low-latency remote display and touchscreen controller for games and applications running on a phone.

The phone performs the application and game processing. Its screen video and audio are captured, hardware-encoded, and transmitted over the local network to the tablet. Touches made on the tablet are mapped back to the displayed phone screen and returned to the phone as controlled input.

The system is intended to operate directly across a trusted local network without a cloud streaming service or internet relay.

## Initial Use Case

The first pilot is designed for playing touch-oriented Android games such as MTG Arena and slots applications on a larger display while continuing to run the games on a Samsung phone.

Initial devices:

- Primary sender: Samsung Galaxy S21+ 5G
- Required sender compatibility target: Samsung Galaxy S20 5G
- Primary receiver: Amazon Fire HD 10, 7th Generation
- Secondary display target: Roku Ultra through compatible built-in screen mirroring

The Fire tablet is intended to be interactive. It will display the phone's video, play its audio, and return taps, long presses, swipes, and drag gestures to the phone. Roku is initially treated as a display-only path, with control remaining on the phone or a connected Bluetooth input device.

## Planned Capabilities

- Low-latency phone screen streaming over a local network
- Hardware H.264 encoding on supported Samsung phones
- Hardware H.264 decoding on the Fire tablet
- Synchronized game-audio streaming
- Aspect-ratio-preserving scaling and letterboxing
- Touch-coordinate mapping between different screen sizes and orientations
- Tap, long-press, swipe, and drag forwarding
- Authenticated device pairing and encrypted session control
- Automatic capability detection and stream negotiation
- Connection, latency, frame-rate, bitrate, and dropped-frame diagnostics
- Automatic reconnection and clean resource recovery
- Session-aware phone awake-state management
- Explicit user controls for starting and stopping capture and remote input
- Local-only operation after required software has been installed

## Architecture

The project is divided into three primary components:

### Phone Sender

Runs the game or application, captures the selected screen content and permitted playback audio, encodes the media stream, and transmits it to the receiver. It also receives authenticated remote-control messages and maps approved gestures onto the current phone display.

### Fire Tablet Receiver

Receives and decodes the media stream, renders it fullscreen without distortion, captures touchscreen interaction relative to the visible video area, and returns normalized gestures to the phone.

### Shared Stream Protocol

Defines pairing, session state, capability negotiation, media framing, diagnostics, touch messages, orientation changes, and recovery behavior shared by the sender and receiver.

## Pilot Technical Constraints

- The phone sender targets Android 10 / API 29 or newer.
- The Fire receiver must remain compatible with Android 5.1.1 / API 22.
- The Fire hardware decoder reports a maximum H.264 coded size of 1920 x 1088.
- The first video target is approximately 1280 x 576 at 30 FPS (initial coded frame target 1280 x 720 per HANDOFF.md, with aspect ratio preserved), preserving the Samsung phone's landscape aspect ratio.
- Higher-quality modes, such as approximately 1920 x 864, will be evaluated after the initial stream is stable.
- Android requires explicit user approval for every screen-capture session.
- Applications may prohibit video capture, audio capture, or remote interaction through Android security policies.

## Security and Privacy

Remote viewing and control are powerful capabilities, so the system is designed around explicit authorization and narrow session boundaries.

The planned safeguards include:

- No cloud relay by default
- Authenticated pairing between known devices
- No unauthenticated media or control listener
- Persistent notification while capture or remote control is active
- Immediate stop controls on both devices
- No collection of accessibility text or application interface contents
- No remote input on the lock screen, password fields, permission dialogs, payment screens, or sensitive system surfaces
- Remote-control access limited to explicitly approved applications
- Wake protection acquired only during an active session and released when the session ends
- No tracked device serial numbers, transport identifiers, captured frames, or personal notifications

## Current Status

The project is in early development.

Completed:

- Steam Deck development-environment preflight
- Physical sender and receiver detection through ADB
- Hardware codec and display capability inspection
- Sender and receiver Android API constraints
- Project-local JDK, Gradle, Android Platform-Tools, and Android SDK bootstrap
- Three-module skeleton build, installation and launch acceptance on both pilot devices
- Git checkpoint and interruption-safe status documentation

Next milestone:

- Implement a video-only H.264 vertical slice from the Galaxy S21+ to the Fire HD 10
- Measure stability, latency, frame rate, bitrate, device load, and temperature

Audio synchronization and interactive touch forwarding will be added only after the video path is stable.

## Development Principles

- Local-first operation
- Explicit user authorization
- No hidden capture or control
- Runtime capability detection instead of device-specific assumptions
- Compatibility with both the Galaxy S21+ and Galaxy S20 5G
- Frequent Git checkpoints and maintained handoff documentation
- Measured performance rather than assumed performance
- Graceful failure when an application or device prohibits capture or control

## Project Maturity

This is an experimental private-development project. It is not yet production-ready, publicly distributed, or guaranteed to work with applications that restrict capture or automated interaction.
