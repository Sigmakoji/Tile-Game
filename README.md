# Glowstep — 100 Tiles

A responsive, touch-friendly neon platformer that runs in any modern desktop or mobile browser. When served over HTTPS it can be installed as a Progressive Web App (PWA).

## Play online

- Live game (desktop + mobile): https://sigmakoji.github.io/Tile-Game/
- Source: https://github.com/Sigmakoji/Tile-Game

## Play locally

Open `index.html` in a modern browser. For PWA/offline installation testing, serve this folder over HTTP locally, or deploy it to GitHub Pages.

## Controls

- Desktop: Left/Right arrows or A/D to move; Space, W, or Up Arrow to jump; P to pause.
- Mobile: Use the on-screen Left, Jump, and Right buttons.

## Rules

- Cross 100 tiles to complete the run.
- Every 10 tiles advances a level, increasing the sideways tile speed.
- Tiles sweep continuously from one side of the screen to the other at double speed, carrying the ball while it stands on them.
- Purple tiles give 50 points and three higher/faster boosted jumps. Every landing on a purple tile refreshes the boost and plays a bonus sparkle.
- Red tiles hide themselves and the previous four tiles after landing; they reappear when the ball jumps upward.
- Some longer tiles sweep faster across the course, adding timing challenges.

## Sound

- Blue tile landings play soft marimba-style chimes that climb a pentatonic scale with each tile.
- Purple tile landings trigger a sparkling bonus arpeggio.
- Red tile landings play a low warning tone.
- Jump, start, pause, win and lose moments have their own soft effects.
- A gentle ambient soundtrack (warm pads, mellow keys and quiet bass) plays during a run.
- Sound effects and music can be toggled together in Settings.

## Mobile (Android / iOS)

- The page scales to fit both portrait and landscape phone screens, keeping the title card and touch buttons visible inside mobile browser toolbars.
- Touch buttons use touch-friendly controls with no zoom, scroll or pull-to-refresh interference.
- PWA manifest and 192px/512px icons are included, so Android Chrome / Samsung Internet can install Glowstep to the home screen from the browser menu.
