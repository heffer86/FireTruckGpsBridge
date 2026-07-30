# Fire Truck GPS Bridge

Two Android apps for a temporary Pixel 5 + Amazon Fire HD 10 installation.

## Architecture

- **Pixel GPS Transmitter** uses the phone's GPS and sends a small JSON/UDP broadcast once per second on port `42424`.
- **Fire Tablet GPS Receiver** listens for those broadcasts and injects them as Android's `gps` test provider.
- The Pixel's **native hotspot** remains responsible for Wi-Fi sharing and cellular fallback.

## Build

1. Install current Android Studio.
2. Open this folder.
3. Allow Gradle synchronization.
4. Build **pixel-transmitter** and **fire-receiver** using `Build > Build APK(s)`.
5. The APKs will appear under each module's `build/outputs/apk/debug/` folder.

## Pixel 5 setup

1. Install `pixel-transmitter-debug.apk`.
2. Open it and grant precise location and notifications.
3. Open hotspot settings from the app.
4. Configure a 2.4 GHz hotspot and disable automatic hotspot shutdown.
5. Keep the phone plugged in.
6. In App info > Battery, choose **Unrestricted**.
7. Start GPS Transmitter.

**Reboot note:** Android 14 restricts starting a location foreground service directly from `BOOT_COMPLETED`. After a full Pixel reboot, open the transmitter once and tap Start. Ordinary screen-off operation does not require this.

## Fire HD 10 setup

1. Install `fire-receiver-debug.apk`.
2. Enable Developer Options by tapping the serial number repeatedly under Device Options > About Fire Tablet.
3. In Developer Options choose **Select mock location app** and select **GPS Receiver**.
4. Connect the Fire tablet to the Pixel hotspot and remove/forget station Wi-Fi so it always remains on the Pixel network.
5. Open GPS Receiver and tap Start.
6. Verify the displayed coordinates update.
7. Open Google Maps and verify the blue dot moves.
8. Test IAmResponding.

## Pixel Wi-Fi sharing warning

Whether the Pixel 5 keeps its hotspot active while simultaneously using station Wi-Fi depends on its Android build, carrier configuration, and hotspot implementation. Test this before deployment. If Wi-Fi-to-hotspot repeating is unavailable, the hotspot will use cellular even at the station.

## Reliability settings

- Keep both devices on quality regulated vehicle USB power.
- Disable battery optimization for both apps.
- Disable hotspot automatic shutdown.
- Disable automatic OS updates during the one-month test window where organizational policy permits.
- Test power loss, phone reboot, tablet reboot, station departure, and station return before operational use.

## Security

UDP packets are unencrypted but remain inside the password-protected hotspot LAN. They contain only location telemetry. Do not expose UDP port 42424 through a router or public Wi-Fi.

## GitHub workflow

This repository includes `.github/workflows/android-build.yml`. Every push to `main`, every pull request, and every manual workflow run builds both debug APKs and uploads them as downloadable GitHub Actions artifacts.

To download a build:

1. Open the repository on GitHub.
2. Select **Actions**.
3. Open the latest successful **Build Android APKs** run.
4. Download the two artifacts at the bottom of the run page.

GitHub Copilot repository guidance is stored in `.github/copilot-instructions.md`.

Android Studio remains useful for USB installation, Logcat, breakpoints, emulator/device debugging, and release signing. GitHub Actions is sufficient for routine debug APK builds.
