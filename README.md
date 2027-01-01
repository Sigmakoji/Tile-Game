# Glowstep — 1000 Tiles

A responsive, touch-friendly neon platformer that runs in any modern desktop or mobile browser. When served over HTTPS it can be installed as a Progressive Web App (PWA).

## Play online

- Live game (desktop + mobile): https://sigmakoji.github.io/Tile-Game/
- Source: https://github.com/Sigmakoji/Tile-Game

## Play locally

Open `index.html` in a modern browser. For PWA/offline installation testing, serve this folder over HTTP locally, or deploy it to GitHub Pages.

## Controls

Choose the control scheme under **Controls** on the start card (or in Settings) before starting a run. The choice is saved and can be changed on the pause screen before resuming.

- Touch (default on phones and in the Android app): hold the left or right half of the game surface to move, drag or swipe sideways to steer (the drag direction overrides the half you started in, so swiping left or right works anywhere), and tap quickly or swipe up to jump. A second finger tapping anywhere jumps without changing direction, so two-thumb play works naturally; dragging that second finger sideways steers too. Steering uses a tighter 14 px drag threshold with 9 px release hysteresis, reverses faster than it accelerates, and buffers jump presses for 0.14 s (plus 0.10 s of coyote time after leaving a tile) so touch timing feels responsive. A short text hint (“Hold or drag left / Tap or swipe up to jump / Hold or drag right”) shows the gestures at the start of a run; the small white/edge steering arrows are gone, so nothing covers the playfield while you move.
- Buttons (optional, default on desktop browsers): use the on-screen Left, Jump, and Right buttons.
- Desktop keyboard (always available): Left/Right arrows or A/D to move; Space, W, or Up Arrow to jump; P to pause. Holding P to pause/resume no longer flickers.
- **Pause menu:** P or the pause button opens the pause overlay with **Resume**, **Restart run** and **Exit**. **Exit** leaves the run without recording a loss: in the browser/PWA it returns to the title card, and in the Android app it closes the app.

## Rules

- **Cross 1000 tiles through 10 colour worlds to complete the run.** Each world is 100 tiles long and has its own colour, background and power. You guide a royal-blue ball with a white glowing ring.
- **Checkpoints every 10 tiles:** tiles 10, 20, …, 990 are gold-marked and always safe blue — so every world start (100, 200, …, 900) is a checkpoint too. The first time you land on one it saves your progress, points and course. If you fall, the loss screen shows `Best: N. You reached M.` and lets you jump straight back in: **Resume Level L** restarts from the last checkpoint on the identical course, while **Try again** / **Restart run** starts a fresh run. Finish without ever resuming a checkpoint for a **+500 point** bonus. Your best score is remembered between sessions.
- **Combos:** landing on new tiles in quick succession (within 2 seconds of each other) builds a combo. The multiplier rises every two quick landings — ×1, ×2, ×3, ×4 up to ×5 — and multiplies tile points, Moon bonuses and Electric chain bonuses. Landing chimes rise in pitch as the combo climbs (up to an octave). The combo badge appears while a streak is live; stop landing on new tiles for 2 seconds and it lapses. Re-landing on tiles you already crossed never pays again, so bonuses cannot be farmed.
- **Scoring:** a first landing on a new tile pays 10 × the combo multiplier. Moon tiles pay a one-time +50 × multiplier on first landing. Electric chains, the +500 no-checkpoint bonus and the saved best score are on top.
- **Speed:** every 10 tiles the level pace rises along a smooth curve (about +14%, +13%, +10%, +7% and +2% from level 1 to level 6, reaching ≈1.47× the starting pace at level 6) and stays at Vmax for the rest of the run; changes ease in so a level-up never snaps the speed.
- **Tiles sweep continuously** from one side of the screen to the other, carrying the ball while it stands on them. Their speed is relative to the screen width: a `sweep = 1` tile crosses 27% of the screen per second at level 1, and Vmax is tied to the hard ceiling of 67.5% of the screen per second, so the fastest tile reaches the ceiling exactly and no tile can ever exceed it. Both numbers were raised together in 1.0.8, so every level's tiles move 35% faster while the pace curve and its rate of increase stay exactly the same. Tiles ease into a soft turnaround at each wall instead of bouncing abruptly.

### Spacing and fairness

- **One spacing config:** tile lengths, the clear gap, jump reach, sideways speed and patrol sweeps all live in one `SPACING` object at the top of the script.
- **Clear gap = 60% of tile length:** the empty space between the underside of the upper tile and the top of the tile below is 60% of the average length of the two neighbours (±5% jitter, narrowed by the level's `gapSpread`, floor 10). Moving tiles never touch or overlap.
- **Every jump is possible, none is too hard:** jump height is solved per course so the hardest gap uses exactly 80% of the maximum jump, and gravity is solved from a 0.58 s airtime for that jump.
- **Power fairness is checked twice:** when the course is generated, every tile whose power forces, shortens or boosts a jump (Spring, Bubblegum, Moon, Lava…) is checked for reach and the next tile is slid sideways (or the power is dropped) if needed. During play, Crumble and Lava pause their fuse while the next tile has patrolled out of reach; Wind (the lime tile) has no ball effect, so it needs no gate. Electric is different: its fuse never pauses, so every Electric run and the tile right after it are linked into a **tether group** that glides together and holds still while you stand on an Electric tile — the way out always stays at its validated, reachable offset while the fuse burns.

### The ten tile powers

Every tile has a fixed power decided when the course is generated; the colour blend near the end of a world is only visual. A small symbol on a dark round badge shows the power on every special tile, so it stays readable on any colour and while colours blend.

| # | World | Tile look | Symbol | What it does |
| --- | --- | --- | --- | --- |
| 1 | **Blue Calm** | Blue | none | Safe tile, no effect. All of World 1 is Calm. |
| 2 | **Water** | Blue-green | wave | You slide after landing. The slide barely fades, so it keeps carrying you: stand still for too long and you slide off the tile edge and fall. Steer against the slide to cancel it quickly. |
| 3 | **Spring** | Green | up arrow | Automatically bounces you over one tile when the bounce can land safely on the next tile or the one after it. If both are out of reach, the ball stays grounded and can still jump off normally. |
| 4 | **Wind** | Lime | wind streaks | No ball effect: land, ride it and jump off normally. Every lime Wind tile patrols at the fast sweep range, including the first 5 of World 4. |
| 5 | **Electric** | Yellow | lightning | A fuse starts when you land and always runs in real time. Stay too long and the tile shorts out and drops you. Jump off in time and each chained Electric jump pays a growing bonus. An Electric run and the tile after it move and hold still together, so the next jump is always there while the fuse burns. |
| 6 | **Crumble** | Orange | crack | Cracks when you land, then breaks and falls away for good after a moment. |
| 7 | **Lava** | Red | flame | Jump almost immediately or the tile erupts and drops you. |
| 8 | **Bubblegum** | Pink | dot | Sticky: sideways speed is cut on landing and your next jump is shorter. The gap above it is always capped so the short jump still reaches. |
| 9 | **Moon** | Purple | crescent | Floaty: your next jump goes higher and gravity is lower until you land. First landing pays +50 × multiplier. |
| 10 | **Shadow** | Black with white glowing edges | eye | Black tiles stay dark until you get close. Each Shadow tile mixes in one of the other ten powers. |

- **80 / 20 mix:** in World 2 and later, about 80% of tiles use that world's own power and about 20% remix a power from an earlier world. Shadow tiles remix any of the ten powers.
- **First 5 tiles of each world** are always the world's own power and gentler (wider, slower, smaller sideways steps, longer fuses).
- **Rare white star tile** (World 2+): a white tile with a gold star. Landing on it charges a one-time shield: the next time you would fall off the bottom of the screen, the ball is put back on the last tile it stood on instead of ending the run.
- **Fuse bars:** Electric, Crumble and Lava tiles show a thin bar along their bottom edge. The Electric bar always drains. On Crumble and Lava, if the next tile has patrolled out of reach while you stand there, the bar freezes and blinks slowly, then resumes with the remaining time as soon as the jump is possible.
- **Level colours and blending:** tiles 80–99 of each world blend the tiles and background into the next world's colour as you climb.

### Worlds

| World | Name | Tiles look / feel |
| --- | --- | --- |
| 1 | Blue Calm | Wide, slow, gentle start; every tile is safe Calm blue. |
| 2 | Water | Blue-green; the colour starts blending to green over tiles 80–99. |
| 3 | Spring | Green auto-bounce tiles (gentler intro tiles). |
| 4 | Wind | Lime, fast-patrolling tiles; a little faster and narrower; blends toward yellow. |
| 5 | Electric | Yellow. |
| 6 | Crumble | Orange. |
| 7 | Lava | Red, slightly narrower lanes. |
| 8 | Bubblegum | Pink, wider catches; blends toward purple. |
| 9 | Moon | Purple, calmer, slower sweep. |
| 10 | Shadow | Black world with white glowing tile edges; the last 100 tiles, ending at tile 1000. |

- The home tile is always Calm blue. Some longer tiles sweep faster across the course, adding timing challenges without exceeding the speed cap.
- **Feel and effects:** the ball squashes and stretches on jumps and landings, landings and checkpoints give a subtle screen shake, and landings throw a small burst of sparks in the tile's power colour. You can turn screen shake and particles off under **Settings → Effects** without affecting scoring.

## Sound

- Tile landings play soft marimba-style chimes that climb a pentatonic scale with each tile and rise in pitch with your combo (one semitone per combo step, up to an octave); Moon landings add a sparkling bonus arpeggio. Powers have their own accents (water splash, spring boing, wind whoosh, electric zap/chain chime, crumble break, lava burn, shield chime).
- Jump, start, pause, win and lose moments have their own soft effects.
- A gentle ambient soundtrack (warm pads, mellow keys and quiet bass) plays during a run.
- Music is queued two seconds ahead of the audio clock on a light 150 ms timer (the game loop also nudges the scheduler about ten times a second), so steering, drawing or touch-processing hitches do not starve it or make it play a burst of late notes; after a longer stall it skips to the next beat instead of dumping missed notes. Pausing/resuming starts a fresh, isolated music bus so notes queued before the pause never overlap the resumed track, finished voices disconnect their audio nodes, the soundtrack restarts automatically if the device suspends and resumes audio, and a gentle high-threshold limiter protects the output from clipping when pads and effects overlap without ducking the music under sound effects.
- **Settings** has **Sound** (effects and music together, saved), **Effects** (screen shake and particles, saved) and **Controls** (Touch/Buttons, saved).

## Mobile (Android / iOS)

- The page scales to fit both portrait and landscape phone screens, keeping the title card and control chooser visible inside mobile browser toolbars.
- Touch mode needs no buttons: hold the left/right half of the game area to steer, drag or swipe sideways to steer in the drag direction, and tap or swipe up to jump. On-screen Left / JUMP / Right buttons remain available as an option chosen on the start card before starting. No arrow overlays are drawn over the playfield while you steer.
- Controls use touch-friendly handling with no zoom, scroll or pull-to-refresh interference (`touch-action:none` on the game surface). Jump presses are buffered briefly, there is a short coyote window after leaving a tile, and steering reverses faster than it accelerates so quick corrections respond.
- Resizing or rotating the device keeps your run: the same course is rebuilt at your current tile with your score, points and checkpoint intact.
- Smooth motion while moving the ball, screen recording and on low-end devices: the render resolution adapts automatically. The canvas backing store is capped at 2× pixel density, the heavy blur filter behind the HUD was removed, the frame loop does no per-frame allocations, and if frames average over 19.5 ms the internal render scale steps down (1 → 0.8 → 0.64 → 0.5) after about 0.4 s of slow frames instead of waiting a second; a new run restores full quality. Only tiles near the player are drawn, prewarmed or given power updates (the course is 1000 tiles long), and their shadow-blurred sprites are rasterised ahead of time in idle slices, so a tile entering the screen or taking its first hit does not stall a frame mid-jump. Touch steering caches the canvas rectangle, so dragging never forces a layout/style flush on every touch sample and the side hysteresis stops flicker at the drag threshold. On 120 Hz+ phones the game renders alternate vsyncs (~60 fps) instead of paying for twice the frames.
- **Lag fixes:** the animation loop is single-flight — starting, resuming, restarting or resizing cancels any previously queued frame before requesting a new one — so rapid pause/resume toggles or holding P can never stack multiple loops and slow the game down. Key auto-repeat on P is ignored (one press = one pause toggle), and the music scheduler's frame-loop pump runs at most about ten times a second. Pausing or ending a run cancels the pending frame completely.
- PWA manifest and 192px/512px icons are included (cache `glowstep-v22`), so Android Chrome / Samsung Internet can install Glowstep to the home screen from the browser menu.

## Android APK

- File: `Glowstep.apk` (also attached to the GitHub release). Package `com.sigmakoji.glowstep`, version 1.0.16 (version code 17), Android 7.0+ (API 24), no permissions, fully offline. Version 1.0.16 bundles the current web build (critically damped spring camera with no zoom: the view is perfectly still during normal jumps, eases the tile the ball last stood on to the lower-middle of the screen after each landing, lifts once for tall power jumps that would leave the top of the screen, and tracks real falls at that line so the tiles below and the landing tile arrive on screen with the ball, plus 1000 tiles, 10 powered worlds, fall camera/culling that keeps lower tiles landable, faster music scheduling, themed readable buttons, non-overlapping UI, and Crumble tiles that restore after about 2 seconds or immediately once the ball falls below them) and is signed with the same release key as earlier releases, so it installs as an in-place upgrade.
- The APK is a thin native Android shell (`android/` in the repository; see `android/README.md`) that runs the bundled web build from `file:///android_asset/www/index.html` in a hardware-accelerated, edge-to-edge full-screen WebView. The page spots the app through the injected `GlowstepAndroid` bridge, so no `?query` is appended (Android WebView's asset loader cannot open asset URLs with queries or fragments).
- Controls: the start/pause card lets you pick **Touch** (default: hold left/right half of the game surface to move, drag or swipe sideways to steer in that direction, tap or swipe up to jump, second-finger tap jumps without changing direction; the button bar is hidden so the game uses the full screen) or **Buttons** (large on-screen Left / JUMP / Right buttons) before starting. The choice is saved and can also be toggled in Settings. On Android 10+, the bottom corners along the left and right display edges (where thumbs rest) are excluded from system back-gestures so an edge hold steers the game instead of triggering Back.
- Display: the game fills the entire screen (the title bar is removed; in Touch mode the game surface fills everything, in Buttons mode the controls dock at the bottom). Safe-area insets for notches, punch-holes, rounded corners and gesture bars are passed from Android to the page through `window.__setSafeArea(...)`, so the HUD, title card, chooser and buttons never sit under system UI.
- Bigger screens get bigger tiles: the logical world is derived from the real canvas size in CSS pixels (`W = cssW / u`, `H = cssH / u` with a 400x540 minimum design frame). The clear gap between tiles is 60% of their length, and every jump, power jump and sideways speed is solved from the generated course on that screen size, so the game stays fair on phones, foldables and tablets. Tile sweep speed is relative to the world width (base 27% of the width per second at level 1, rising every level along a concave curve to ≈1.47× at level 6 and then straight at Vmax; hard cap 67.5% of the width per second, which Vmax reaches exactly) with soft eased turnarounds at the walls, so tiles glide at the same readable pace on every screen size.
- Resolution and smoothness: the canvas backing store is rendered at the device pixel ratio capped at 2× (and at a maximum texture size), the background, ball, trail and tile sprites are pre-rendered and cached (sprites are rebuilt at each quality step or colour-blend step and prewarmed in idle slices), and the frame loop is an allocation-free variable-dt `requestAnimationFrame` loop with indexed tile loops. To stay smooth while moving the ball and screen recording, the HUD blur was removed, draws use a desynchronized opaque canvas, high-refresh panels are capped near 60 fps, drag steering uses a cached canvas rectangle (no layout reads per touch sample), and frames averaging over 19.5 ms step the internal render scale down (1 → 0.8 → 0.64 → 0.5) within about half a second, with a new run restoring full quality; the activity also asks for the display's highest refresh-rate mode at native resolution. Music is scheduled two seconds ahead on a 150 ms timer (plus a throttled pump from the frame loop), uses an isolated gain/echo bus per play session, cleans up finished voices and passes through a high-threshold limiter so the soundtrack stays in time and free of crackle/static. The animation loop is single-flight, so rapid pause/resume toggles cannot stack loops. The game is fully playable in both portrait and landscape.
- System integration: the Android back button (or losing window focus / switching apps) pauses the run instead of exiting mid-jump; **Exit** on the pause overlay closes the app through the native bridge (`GlowstepAndroid.exitApp()`); the sound toggle and all gameplay rules are unchanged; audio and music start from the Start tap.
- Rebuild: `android/build.ps1` (or `work/android/build.ps1` in the local workspace) compiles resources with `aapt2`, Java with `javac`, dexes with `d8`, adds assets/`classes.dex` with `aapt add` so zip entry names use forward slashes (a Windows `aapt2 -A` bug writes backslashes and breaks asset loading), aligns with `zipalign`, signs with `apksigner` and writes `Glowstep.apk`.

## Version history

- **1.0.16** (web + Android): truly steady camera — the view is now driven by a critically damped spring instead of per-jump stops and kicks. Normal jumps and landings never move it while the ball is in the air; after each landing it eases the tile the ball last stood on to the 62% line of the screen. Tall power jumps (Moon, Spring) whose predicted apex would leave the top of the screen get one smooth guarded lift and then glide back down with the ball. Real falls below the last safe tile are tracked down at the 62% line so the tiles underneath and the landing tile are rendered and on screen with the ball, and the camera brakes to a stop on landing instead of overshooting. No zoom. PWA cache is `glowstep-v22`.
- **1.0.15** (web + Android): fixed the bouncing camera — the old velocity-following camera is replaced with a fixed-frame dead-zone camera that does not move during a normal jump or landing; it scrolls once when the ball lands near the top edge and follows real drops to keep lower tiles and the landing spot on screen. No zoom. PWA cache is `glowstep-v21`.
- **1.0.14** (web + Android): removed the fall-triggered zoom and the jump camera dead zone; the dynamic follow camera is back while lower tiles stay rendered during a fall so the ball can land on them instead of floating at the bottom edge. PWA cache is `glowstep-v20`.
- **1.0.13** (web + Android): the view now zooms out while the ball is dropping below the last safe tile so far-lower landing tiles stay visible; jumps hold the camera in a dead zone and landings settle smoothly, with no overlapping HUD. PWA cache is `glowstep-v19`.
- **1.0.12** (web + Android): falls now keep the landing tile in view across level boundaries and the run ends only below the home tile; hot-path shadow blur was removed and sprite/music work spread out to reduce lag; the ball's white outline is gone; all buttons follow the current world colour with readable ink; HUD, messages, settings and overlays no longer overlap and messages queue; Crumble tiles restore after about 2 seconds, or immediately once the ball is fully below them, never on top of the ball. PWA cache is `glowstep-v18`.
- **1.0.11** (web + Android): orange Crumble tiles now respawn after they crack, fall away and disappear, so the path above is restored if the ball falls; landing on a respawned tile starts its crumble timer again.
- **1.0.10** (web + Android): green tiles are **Spring** again with the automatic bounce restored (gated so it only fires when the bounce can land safely); lime tiles are **Wind** and every lime tile patrols at the fast sweep range, including the first 5 of World 4 and breather spots — the Turbo forward burst is retired. Yellow Electric keeps its fuse, short-out and tether behavior unchanged.
- **1.0.9** (web + Android): Electric tiles now behave exactly as described — the fuse starts on landing and always runs in real time (stay too long and the tile shorts out and drops you; jump off in time for a growing chained bonus). No more frozen/blinking fuse: each Electric run and the tile after it form a tether group that holds still while you stand on an Electric tile, so the exit stays reachable while the fuse burns. New **Exit** button on the pause overlay (browser/PWA returns to the title card; Android closes the app).
- **1.0.8** (web + Android): Water slides persistently (an idle ball slides off a Water tile and falls; steering against it still cancels quickly); the green tile is now **Wind** — the automatic Spring bounce is removed and every Wind tile patrols at the fast sweep range instead; all tile movement speeds are raised 35% at every level (base span 27%, ceiling 67.5% of the screen per second) with the same growth curve and rate of increase.
- **1.0.7** (web + Android): 1000-tile, 10-world course; tile powers (Water, Spring, Turbo, Electric, Crumble, Lava, Bubblegum, Moon, Shadow) with symbols on every special tile, 80/20 remix, gentle world intros, white star shield tiles, colour blending into the next world, generator + live fairness gates, and the spacing config (clear gap 60% of tile length, hardest jump 80% of max, tiles never overlap).
- **1.0.6:** checkpoints every 10 tiles, combo multiplier and rising chimes, +500 no-checkpoint bonus, level variety, smoother touch and lag fixes.
- **1.0.5:** ghosted red-tile block restore, audio scheduling/cleanup fixes, cache and performance work.
