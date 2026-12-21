# Glowstep Android APK

Native Android wrapper for the Glowstep web build. The app is a single full-screen, edge-to-edge
`WebView` activity (`app/src/main/java/com/sigmakoji/glowstep/MainActivity.java`) that loads the bundled
offline game (`app/src/main/assets/www/index.html?native=1`) and forwards device safe-area insets to the
page (`window.__setSafeArea(top,right,bottom,left)`).

- Package: `com.sigmakoji.glowstep`, version 1.0.0 (1), minSdk 24 (Android 7.0+), targetSdk 34
- Permissions: none; runs completely offline from bundled assets
- Display: immersive full-screen with display-cutout support, safe-area padding for notches and gesture
  bars; requests the display's highest refresh-rate mode at native resolution
- Input: on-screen Left / JUMP / Right touch buttons (multi-touch), Settings sound toggle, Android Back
  button pauses an active run, losing window focus or switching apps pauses the run
- Performance: canvas backing store rendered at device pixel ratio (capped at 2400x2600 px), cached
  background / ball / trail / tile sprites rebuilt only on resize, allocation-light `requestAnimationFrame` loop

## Build

Requirements: JDK 17+ and an Android SDK with `platforms;android-34` and `build-tools;34.0.0`
(command-line tools are enough; no Gradle or Android Studio needed).

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1
# optional: -ToolsDir C:\path\to\android-tools  (expects <ToolsDir>\jdk\<jdk> and <ToolsDir>\sdk)
# optional: -OutApk C:\path\to\Glowstep.apk -VersionName 1.0.1 -VersionCode 2
```

The script compiles resources with `aapt2`, compiles Java with `javac`, dexes with `d8`, aligns with
`zipalign`, signs with `apksigner` using `glowstep-release.keystore` (created on first run) and prints the
signature verification summary plus the final APK path.

The bundled game assets live in `app/src/main/assets/www/`; copy the current `index.html`, icons and
manifest there before building after web changes.
