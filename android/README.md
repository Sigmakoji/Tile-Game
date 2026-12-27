# Glowstep Android APK

Native Android wrapper for the Glowstep web build. The app is a single full-screen, edge-to-edge
`WebView` activity (`app/src/main/java/com/sigmakoji/glowstep/MainActivity.java`) that loads the bundled
offline game from `file:///android_asset/www/index.html` and forwards device safe-area insets to the
page (`window.__setSafeArea(top,right,bottom,left)`). The page detects the app through the injected
`window.GlowstepAndroid` JavaScript bridge, so the asset URL carries no query string or fragment.

- Package: `com.sigmakoji.glowstep`, version 1.0.4 (5), minSdk 24 (Android 7.0+), targetSdk 34
- Permissions: none; runs completely offline from bundled assets
- Display: immersive full-screen with display-cutout support, safe-area padding for notches and gesture
  bars; requests the display's highest refresh-rate mode at native resolution
- Controls: the start / pause card offers a **Controls** choice before starting — **Touch** (default) or
  **Buttons**; the choice is remembered and can also be flipped from Settings (which pauses an active run
  first). Touch mode hides the button bar so the game fills the whole screen: hold the left or right half
  of the game surface to move, drag or swipe sideways to steer in the drag direction (the drag overrides
  the starting half), tap quickly or swipe up to jump, and a second finger tapping anywhere jumps without
  changing direction (dragging that finger sideways steers too). The active side edge and arrow light up
  while steering. On Android 10+ the bottom corners along both side edges are excluded from system
  back-gestures so a thumb resting near the screen edge steers the game instead of leaving or pausing it.
  Buttons mode shows the large on-screen Left / JUMP / Right buttons (multi-touch); desktop keyboard
  controls work in either mode. Settings sound toggle, Android Back button pauses an active run, losing
  window focus or switching apps pauses the run
- Performance: canvas backing store rendered at device pixel ratio capped at 2×, cached background /
  ball / trail / tile sprites rebuilt only on resize or quality change, allocation-free
  `requestAnimationFrame` loop, no `backdrop-filter` blur over the canvas, desynchronized opaque canvas.
  Adaptive quality: sustained slow frames (low-end device or screen recording) step the internal render
  scale down 1 → 0.8 → 0.64 → 0.5 and a new run restores full quality; on displays above ~60 Hz only
  alternate vsyncs are rendered so the game runs near 60 fps at half the GPU load.
- Gameplay: per-level tile pace follows a concave curve from 1× to Vmax (≈1.47×) at level 6 and stays
  straight at Vmax through level 10; Vmax equals the hard ceiling of half the screen width per second.
  Red tiles never hold the ball and ghost themselves plus the four tiles below (five in total); still-glowing
  tiles below catch the ball, and the home tile plus the next two tiles are never red on a new run.

## Build

Requirements: JDK 17+ and an Android SDK with `platforms;android-34` and `build-tools;34.0.0`
(command-line tools are enough; no Gradle or Android Studio needed).

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1
# optional: -ToolsDir C:\path\to\android-tools  (expects <ToolsDir>\jdk\<jdk> and <ToolsDir>\sdk)
# optional: -OutApk C:\path\to\Glowstep.apk -VersionName 1.0.4 -VersionCode 5
```

The script compiles resources with `aapt2`, compiles Java with `javac`, dexes with `d8`, adds the web
assets and `classes.dex` with `aapt add` (using forward-slash entry names), aligns with `zipalign`,
signs with `apksigner` using `glowstep-release.keystore` (created on first run) and prints the
signature verification summary plus the final APK path.

The bundled game assets live in `app/src/main/assets/www/`; copy the current `index.html`, icons and
manifest there before building after web changes.

## Load pitfalls already handled

- WebView's `file:///android_asset/` protocol opens the literal file path, so query strings or fragments
  such as `index.html?native=1` fail with `ERR_FILE_NOT_FOUND` (the asset loader logs
  `Unable to open asset URL`). App mode is therefore flagged by the `GlowstepAndroid` JavaScript bridge,
  not by the URL. `?native=1` remains supported for browser testing only.
- On Windows, `aapt2 link -A <assets dir>` writes asset zip entries with backslashes
  (`assets/www\index.html`), which Android's `AssetManager` cannot find (`ERR_FILE_NOT_FOUND`, blank
  page). `build.ps1` adds assets with `aapt add` instead and fails the build if any zip entry name
  contains a backslash or `assets/www/index.html` is missing.
- If the bundled page still fails to load, `onReceivedError` shows a readable native error message
  instead of an empty dark screen, and page console warnings/errors are logged under the `GlowstepWeb` tag.
