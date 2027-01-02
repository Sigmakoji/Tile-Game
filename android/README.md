# Glowstep Android APK

Native Android wrapper for the Glowstep web build. The app is a single full-screen, edge-to-edge
`WebView` activity (`app/src/main/java/com/sigmakoji/glowstep/MainActivity.java`) that loads the bundled
offline game from `file:///android_asset/www/index.html` and forwards device safe-area insets to the
page (`window.__setSafeArea(top,right,bottom,left)`). The page detects the app through the injected
`window.GlowstepAndroid` JavaScript bridge, so the asset URL carries no query string or fragment.

- Package: `com.sigmakoji.glowstep`, version 1.0.17 (18), minSdk 24 (Android 7.0+), targetSdk 34
- Permissions: none; runs completely offline from bundled assets
- Build state: the bundled assets in `app/src/main/assets/www/` and `Glowstep.apk` (1.0.17, code 18) both
  carry the current web build (phone render scale starting at 0.8 with a 1.8 MP backing-store budget and faster adaptive step-down, responsive ball control with 2400 px/s² acceleration, 0.00001 drag, 9 / 6 px steering drag thresholds, 0.17 s jump buffer, 0.12 s coyote time and 180 ms taps; plus the critically damped spring camera with no zoom from 1.0.16: still during normal jumps, tile-last-stood-on eased to the 62% screen line after landing, one guarded lift for tall power jumps, real falls tracked at that line so lower tiles scroll in with the ball, lower tiles rendered during falls, 1000 tiles / 10 powered colour worlds, green Spring auto-bounce restored,
  every lime Wind tile fast, Crumble tiles respawning after they break, strict Electric fuse with tether groups, pause-menu Exit that closes the app
  through `GlowstepAndroid.exitApp()`, persistent Water slide, 35% faster tile movement, spacing config,
  plus checkpoints, combo and the earlier touch/lag fixes). The APK is signed with the same release key as
  earlier releases, so it upgrades in place.
- Display: immersive full-screen with display-cutout support, safe-area padding for notches and gesture
  bars; requests the display's highest refresh-rate mode at native resolution
- Controls: the start / pause card offers a **Controls** choice before starting — **Touch** (default) or
  **Buttons**; the choice is remembered and can also be flipped from Settings (which pauses an active run
  first). Touch mode hides the button bar so the game fills the whole screen: hold the left or right half
  of the game surface to move, drag or swipe sideways to steer in the drag direction (the drag overrides
  the starting half), tap quickly or swipe up to jump, and a second finger tapping anywhere jumps without
  changing direction (dragging that finger sideways steers too). Steering uses a 9 px drag threshold with
  6 px release hysteresis (a small thumb nudge switches sides), reverses faster than it accelerates, and
  buffers jumps for 0.17 s (0.12 s coyote time, taps up to 180 ms, 14 px upward swipe); the text hint's side pill highlights while steering, and the old small white/edge arrows are
  removed. On Android 10+ the bottom corners along both side edges are excluded from system back-gestures
  so a thumb resting near the screen edge steers the game instead of leaving or pausing it. Buttons mode
  shows the large on-screen Left / JUMP / Right buttons (multi-touch); desktop keyboard controls work in
  either mode. Settings has Sound, Effects (shake/particles) and Controls toggles; Android Back button pauses
  an active run, and losing window focus or switching apps pauses the run.
- Performance: canvas backing store rendered at device pixel ratio capped at 2× and at a 1.8 MP pixel
  budget (touch devices), starting one quality step lower on touch devices (render factor 0.8, so a 1080p
  phone draws about 0.75 MP per frame instead of about 2.6 MP), cached background /
  ball / trail / tile sprites rebuilt only on resize or quality change, allocation-free indexed
  `requestAnimationFrame` loop, no `backdrop-filter` blur over the canvas, desynchronized opaque canvas.
  Adaptive quality: frames averaging over 19.5 ms (low-end device or screen recording) step the internal
  render scale down 1 → 0.8 → 0.64 → 0.5 after 10 slow frames (~0.2 s, 0.45 s cooldown between steps),
  the drop is remembered for the rest of the session (later runs start at the lower scale instead of
  snapping back to full quality), and frames slower than 70 ms (one-off stalls, throttled background
  tabs) are ignored; tile sprites are prewarmed in idle time for both normal and hit states so
  no shadow-blurred canvas is rasterised mid-jump. Touch steering caches the canvas rectangle, so dragging
  never forces a layout/style flush per touch sample. On displays above ~60 Hz only alternate vsyncs are
  rendered so the game runs near 60 fps at half the GPU load. The animation loop is single-flight: pause,
  loss and restart cancel any queued frame and every (re)start cancels a pending one before requesting a new
  frame, so rapid pause/resume or holding P cannot stack loops into a slowdown; key auto-repeat on P is
  ignored.
- Audio: the soundtrack is scheduled 2.0 s ahead of the audio clock on a 150 ms timer, with an extra pump
  from the frame loop at most ~10×/s; if the main thread stalls past the lookahead it skips to the next beat
  instead of scheduling missed notes in the past. Each play/resume session gets a fresh gain + echo bus (the
  old one fades out and disconnects), finished voices disconnect their nodes, a `statechange` listener
  restarts the scheduler if the audio context resumes, and the master bus runs through a high-threshold
  gentle DynamicsCompressor limiter so overlapping pads/effects do not clip or duck the music.
- Gameplay: **1000 tiles across 10 colour worlds** (100 tiles each, ending at tile 1000). Each world has
  its own colour, background and power, and the first 5 tiles of a world show that power in a gentler form.
  Every tile's power is fixed when the course is generated (`type` 1..10); the colour blend over tiles
  80–99 of a world is visual only. The ten powers: 1 Calm (none), 2 Water (persistent slide after
  landing — the slide barely fades, so an idle ball slides off the tile edge and falls; steering against it
  cancels quickly), 3 Spring (green tile; automatic bounce when it can land safely on the next tile or the
  one after), 4 Wind (lime tile; no ball effect, every tile patrols at the fast sweep range), 5 Electric (fuse always runs in real time from
  landing → short-out and drop; chained quick jumps off earn a growing bonus; each Electric run and the tile
  after it form a tether group that holds still while the ball stands on an Electric tile), 6 Crumble
  (cracks, then breaks away for good), 7 Lava (jump almost immediately or it
  erupts), 8 Bubblegum (sticky, shorter next jump), 9 Moon (higher, floatier jump; +50 one-time first-hit
  bonus) and 10 Shadow (black tile with white glowing edges, fades in when the ball is near, mixes all ten
  powers, including Wind which then also patrols fast). About 80% of tiles use the world's own power and 20%
  remix an earlier one; rare white star tiles (world 2+) charge a one-time shield that rescues the ball from
  one fall. Every special tile carries a symbol on a dark round badge (Wind uses speed streaks with a curled
  gust), and Electric/Crumble/Lava show a fuse bar.
- Fairness: clear gap = 60% of the average length of neighbouring tiles, hardest normal jump = 80% of the
  maximum jump, tiles never touch or overlap. At generation, Bubblegum gaps are capped to the short jump and
  every power's forced/shortened jump is reach-checked (next tile slid sideways or the power downgraded). At
  runtime, Crumble and Lava fuses only drain while the next tile is actually reachable from where the ball
  stands (otherwise the bar freezes and blinks, then resumes with the remaining time). Electric's fuse never
  pauses: instead the Electric run and the tile after it are tied into a rigid tether group that glides
  together and holds completely still while the ball stands on an Electric tile, so the exit stays at its
  validated, reachable offset for the whole fuse. Wind tiles need no gate because they have no ball effect:
  the ball just stands on the fast-moving tile and jumps normally.
  `N` is not bound in game; `skipLevel` remains only as a console/test hook on `__glowstepHost`.
- Pause menu: the pause overlay shows **Resume**, **Restart run** and **Exit**. In the app, **Exit** tells the
  native layer through `GlowstepAndroid.exitApp()` to close the app (the JS bridge's `exitApp()` sets
  `playing=false` and finishes the activity on the UI thread); in the browser/PWA the same button returns to
  the title card without recording a loss.
- Checkpoints, combo and persistence: tiles 10, 20, …, 990 are gold-marked blue checkpoints (every world
  start 100, 200, …, 900 included); first landing saves a resume point (`seed`, tile, points). The loss
  overlay shows best/reached tiles and offers **Resume Level L** plus **Restart run** when a checkpoint
  exists, or **Try again** otherwise; loss titles reflect the cause (Zapped!, Burned!, Crumbled!, Lost in
  the glow). Resuming rebuilds the identical seeded course from the checkpoint; winning without resuming a
  checkpoint adds +500 points. Quick new-tile landings build a combo multiplier (up to ×5) and raise chime
  pitch; Moon bonuses pay once per tile. Best score (`glowstep-best`) and the Effects toggle
  (`glowstep-fx`) persist in `localStorage`. A resize that changes screen geometry rebuilds the same course
  at the current score instead of resetting the run.

## Build

Requirements: JDK 17+ and an Android SDK with `platforms;android-34` and `build-tools;34.0.0`
(command-line tools are enough; no Gradle or Android Studio needed).

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1
# optional: -ToolsDir C:\path\to\android-tools  (expects <ToolsDir>\jdk\<jdk> and <ToolsDir>\sdk)
# optional: -OutApk C:\path\to\Glowstep.apk -VersionName 1.0.17 -VersionCode 18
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
