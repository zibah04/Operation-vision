# Operation Vision

**An experimental Android computational photography camera for accessible hardware.**

Operation Vision is developed and tested across accessible Android phones, beginning with the OPPO A9 2020 and Xiaomi Redmi Note 10. The project explores practical computational photography, camera capability discovery, multi-camera operation and image fusion.

## Current build: Camera Diagnostics

The app includes:
- CameraX rear-camera preview and still capture.
- Runtime camera permission handling.
- JPEG saving to Pictures/Operation Vision.
- Camera2 metadata scan: camera IDs, facing, hardware level, RAW/manual/burst capabilities, focal lengths and sensor size.
- Logical multi-camera and physical camera ID reporting where exposed by the manufacturer.
- Android 11+ concurrent-camera combination query.
- A GitHub Actions debug APK build.

## Important limitations

The diagnostics screen reads metadata exposed by Android. A concurrent camera combination reported by Android is an advertised capability, not a guarantee that every stream size or capture configuration will work. This first diagnostic build does not yet open multiple camera streams simultaneously, and it cannot reveal sensors hidden by vendor firmware.

No root access is required. The app does not upload camera data.

## Download

Open the repository's **Actions** tab, select the latest successful **Android CI** run, and download the `operation-vision-camera-diagnostics-apk` artifact. The artifact is retained for 30 days.

## Build locally

With Android SDK and Java 17 installed:

```bash
gradle assembleDebug
```
