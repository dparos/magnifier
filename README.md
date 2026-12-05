# Magnifier

A minimal Android magnifier app built with Jetpack Compose and CameraX. It shows a live back-camera preview and lets you adjust the zoom level with a slider (up to the device's maximum zoom ratio).

## Run it

**Android Studio**

1. Open the project in Android Studio.
2. Select a device, then click **Run ▶**.

**Command line**

```bash
./gradlew installDebug
adb shell am start -n com.example.magnifier/.MainActivity
```

Or build a release APK with `./gradlew assembleRelease`.

## Usage

Grant the camera permission when prompted, then drag the slider below the preview to zoom in or out.

## Tech

- Kotlin + Jetpack Compose (Material 3)
- CameraX (`LifecycleCameraController` with `PreviewView`)
- minSdk 31, targetSdk 37