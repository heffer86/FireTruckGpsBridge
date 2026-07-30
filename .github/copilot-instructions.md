# Copilot instructions — FireTruckGpsBridge

This repository contains two Kotlin Android applications:

- `pixel-transmitter`: Runs on a Google Pixel 5. It reads device location and broadcasts a compact location packet over the phone's native Wi-Fi hotspot.
- `fire-receiver`: Runs on an Amazon Fire HD 10. It receives location packets and injects them through Android's mock-location APIs.

## Engineering constraints

- Keep the Pixel's native hotspot responsible for tethering. Do not attempt privileged tethering control from the app.
- Support Android 8.0/API 26 and later unless a change explicitly requires otherwise.
- Use Kotlin, AndroidX, Java 17, and foreground services for continuous location/network work.
- Preserve clear ongoing notifications for foreground services.
- Avoid Google Play Services dependencies in the Fire receiver unless strictly necessary; Fire OS compatibility is important.
- Treat location data as local-network-only. Do not add cloud logging, analytics, advertising, or remote tracking.
- Maintain automatic reconnection after temporary network loss.
- Validate packet timestamps and reject stale or malformed packets.
- Keep permissions minimal and explain newly added permissions in the README.
- Never commit signing keys, passwords, hotspot credentials, device identifiers, or precise recorded location data.

## Testing expectations

- Run both module debug builds before proposing a change.
- Add unit tests for packet encoding/decoding and stale-packet validation when changing the protocol.
- Clearly identify behavior that requires testing on the Pixel 5 or Fire HD 10 hardware.
