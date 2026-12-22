# Glowstep — 100 Tiles

A responsive, touch-friendly neon platformer that runs in any modern desktop or mobile browser. When served over HTTPS it can be installed as a Progressive Web App (PWA).

## Play online

- Live game (desktop + mobile): https://sigmakoji.github.io/Tile-Game/
- Source: https://github.com/Sigmakoji/Tile-Game

## Play locally

Open `index.html` in a modern browser. For PWA/offline installation testing, serve this folder over HTTP locally, or deploy it to GitHub Pages.

## Controls

Choose the control scheme under **Controls** on the start card (or in Settings) before starting a run. The choice is saved and can be changed on the pause screen before resuming.

- Touch (default on phones and in the Android app): hold the left or right half of the game surface to move, drag or swipe sideways to steer (the drag direction overrides the half you started in, so swiping left or right works anywhere), and tap quickly or swipe up to jump. A second finger tapping anywhere jumps without changing direction, so two-thumb play works naturally; dragging that second finger sideways steers too. The active side edge lights up with a ◀/▶ arrow while you steer, and a short on-screen hint shows the gestures at the start of a run.
- Buttons (optional, default on desktop browsers): use the on-screen Left, Jump, and Right buttons.
- Desktop keyboard (always available): Left/Right arrows or A/D to move; Space, W, or Up Arrow to jump; P to pause.

## Rules

- Cross 100 tiles to complete the run.
- Every 10 tiles advances a level, gently increasing the sideways tile pace (up to 40% faster at level 10, eased in so a level-up never snaps the speed).
- Tiles sweep continuously from one side of the screen to the other, carrying the ball while it stands on them. Their speed is relative to the screen width and capped at half a screen per second at any level, so even the fastest tiles stay readable; they ease into a soft turnaround at each wall instead of bouncing abruptly.
- Purple tiles give 50 points and three higher/faster boosted jumps. Every landing on a purple tile refreshes the boost and plays a bonus sparkle.
- Red tiles are trapdoors: they never hold the ball. Touching one plays the warning tone, makes the red tile and the four tiles below it fade into shadow (the ghost effect), and the ball falls straight through them and out of the run, so you start over.
- Some longer tiles sweep faster across the course, adding timing challenges without exceeding the speed cap.

## Sound

- Blue tile landings play soft marimba-style chimes that climb a pentatonic scale with each tile.
- Purple tile landings trigger a sparkling bonus arpeggio.
- Red tile landings play a low warning tone.
- Jump, start, pause, win and lose moments have their own soft effects.
- A gentle ambient soundtrack (warm pads, mellow keys and quiet bass) plays during a run.
- Sound effects and music can be toggled together in Settings.

## Mobile (Android / iOS)

- The page scales to fit both portrait and landscape phone screens, keeping the title card and control chooser visible inside mobile browser toolbars.
- Touch mode needs no buttons: hold the left/right half of the game area to steer, drag or swipe sideways to steer in the drag direction, and tap or swipe up to jump. On-screen Left / JUMP / Right buttons remain available as an option chosen on the start card before starting.
- Controls use touch-friendly handling with no zoom, scroll or pull-to-refresh interference (`touch-action:none` on the game surface).
- PWA manifest and 192px/512px icons are included, so Android Chrome / Samsung Internet can install Glowstep to the home screen from the browser menu.

## Android APK

- File: `Glowstep.apk` (also attached to the GitHub release). Package `com.sigmakoji.glowstep`, version 1.0.3, Android 7.0+ (API 24), no permissions, fully offline.
- The APK is a thin native Android shell (`android/` in the repository; see `android/README.md`) that runs the bundled web build from `file:///android_asset/www/index.html` in a hardware-accelerated, edge-to-edge full-screen WebView. The page spots the app through the injected `GlowstepAndroid` bridge, so no `?query` is appended (Android WebView's asset loader cannot open asset URLs with queries or fragments).
- Controls: the start/pause card lets you pick **Touch** (default: hold left/right half of the game surface to move, drag or swipe sideways to steer in that direction, tap or swipe up to jump, second-finger tap jumps without changing direction; the button bar is hidden so the game uses the full screen) or **Buttons** (large on-screen Left / JUMP / Right buttons) before starting. The choice is saved and can also be toggled in Settings. On Android 10+, the bottom corners along the left and right display edges (where thumbs rest) are excluded from system back-gestures so an edge hold steers the game instead of triggering Back.
- Display: the game fills the entire screen (the title bar is removed; in Touch mode the game surface fills everything, in Buttons mode the controls dock at the bottom). Safe-area insets for notches, punch-holes, rounded corners and gesture bars are passed from Android to the page through `window.__setSafeArea(...)`, so the HUD, title card, chooser and buttons never sit under system UI.
- Bigger screens get bigger spacing: the logical world is derived from the real canvas size in CSS pixels (`W = cssW / u`, `H = cssH / u` with a 400x540 minimum design frame), tile gaps grow with height (`max(64, H/11)` logic units), and jump, boost-jump and sideways-run speeds scale with that gap so the game stays fair on phones, foldables and tablets. Tile sweep speed is relative to the world width (base 20% of the width per second at level 1, +4.5% per level capped at +40%, hard cap 50% of the width per second) with soft eased turnarounds at the walls, so tiles glide at the same readable pace on every screen size.
- Resolution and smoothness: the canvas backing store is rendered at the device pixel ratio (capped at roughly 2400x2600 px for stable frame rate), the background, ball, trail and tile sprites are pre-rendered once per resize, the frame loop is allocation-light variable-dt `requestAnimationFrame`, and the activity asks for the display's highest refresh-rate mode at native resolution. The game is fully playable in both portrait and landscape.
- System integration: the Android back button (or losing window focus / switching apps) pauses the run instead of exiting mid-jump; the sound toggle and all gameplay rules are unchanged; audio and music start from the Start tap.
- Rebuild: `android/build.ps1` (or `work/android/build.ps1` in the local workspace) compiles resources with `aapt2`, Java with `javac`, dexes with `d8`, adds assets/`classes.dex` with `aapt add` so zip entry names use forward slashes (a Windows `aapt2 -A` bug writes backslashes and breaks asset loading), aligns with `zipalign`, signs with `apksigner` and writes `Glowstep.apk`.
