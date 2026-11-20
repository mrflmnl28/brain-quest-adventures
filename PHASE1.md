# Phase 1 — Java engine pass

Implementation notes for the first "Person A" slice: asset pipeline, renderer and
fixed-timestep loop. The game is still the same Java/Swing project; the web port
starts in Phase 2.

## What changed

### Asset pipeline
- `src/tiles/atlas/` — 11,083 tile PNGs contained only **2,860 unique images**.
  They are packed into **2 atlas pages** (`tiles-0.png`, `tiles-1.png`, 2048²).
- `src/sprites/atlas/` — 437 player/monster/NPC/object sprites contain **355
  unique images**, packed into **1 page** (`sprites-0.png`). Three large
  backgrounds are intentionally left as normal files.
- `src/tiles/tilemanager.java` now reads `tiles-atlas.txt` instead of 11,053
  `setup()` calls. Tile IDs are unchanged, so map files are untouched.
- `src/my2dgame/SpriteAtlas.java` resolves the same resource paths that
  `Entity.setup()` already used (`playerpic/FRONT/FIGHTER FRONT1`, ...).
- `Entity.setup()` caches by `path@widthxheight`, falls back to the PNG, and
  draws a visible magenta placeholder if a file is missing. Missing sprites are
  reported once instead of silently producing `null`.

### Rendering
- `tilemanager.draw()` only walks the visible rows/columns (plus a one-tile
  margin) instead of all 2,500 cells.
- Tiles are blitted from the shared atlas; no 48×48 copies are made at load.
  Opaque tiles (99.8%) use `AlphaComposite.Src`, which is about twice as fast
  as `SrcOver` on the software backbuffer.
- Nearest-neighbour scaling is set on the backbuffer and on the window blit.
- `Entity.draw()` culls and centres using the **actual image size**, not the
  48 px tile. Boss art is centred instead of being drawn from its top-left.
- Entities get a soft contact shadow; player attacks get a lunge offset and a
  short slash arc. Attack timing is unchanged.
- `Utilitytool.scaleImage()` returns the original image when the size already
  matches and uses nearest-neighbour + ARGB for real resizes.

### Loop and instrumentation
- `Gamepanel.run()` is a fixed 60 Hz accumulator: update 0–5 times, render once.
  It sleeps most of the gap and spins the last millisecond because Windows
  sleep granularity makes a 4 ms sleep take ~8 ms.
- Rolling stats: `lastFrameMs`, `avgFrameMs`, `p99FrameMs`, `maxFrameMs`,
  `frameCount`, `resetStats()`.
- `-Dmy2d.debug=true` shows the frame/atlas/entity overlay and re-enables the
  event rectangles and day-phase label.
- `-Dmy2d.profile=true` prints per-section milliseconds every 120 frames
  (tiles / entities / effects / UI).

### Cleanup
- Removed per-frame `System.out` (`Col:`/`Row:`, boss `spriteNum`, password log).
- Gated `EventHandler.drawEventRects` and the day label behind `DEBUG`.
- Fixed the two broken sprite paths (`npc/mmerchant` → `npc/merchant`,
  `ZombieWarrior RIGHT4` → `RIGHT 4`).
- `CIBoss.txt` had 60 invalid tile IDs (`128001`, `2800`) that used to exceed
  the old 11,000-entry tile array. Replaced with the surrounding `12800` wall
  tile; the atlas array is now 16,000 entries (max registered id is 15,449).
- `tools/validate_assets.py` checks every loaded map and every `setup()` path.

## Measured result

Machine: AMD A8-7680 (4 cores), Windows, VS Code + language server running.
Same `tools/Phase1SmokeTest`, 600 frames on map 0.

| metric | before | after |
|---|---|---|
| constructor (asset load) | 194,042 ms | ~5.0–6.6 s |
| `setupgame()` | 56,876 ms | ~0.8–1.0 s |
| draw, per frame | 36.0 ms (27.8 fps) | 10.9–12.9 ms (77–92 fps) |
| update + draw, per frame | — | 9.3–9.4 ms (106–107 fps) |
| heap used | 465 MB | ~120–125 MB |
| tile images decoded | 11,052 files | 2 pages (+1 sprite page) |
| loop, steady wall clock | — | 55–59 fps under load |

The real loop work is ~8–10 ms/frame, leaving ~6 ms of headroom for the OS and
the window blit. On an idle desktop it holds 60.

## Build and test

```powershell
powershell -ExecutionPolicy Bypass -File tools\build.ps1
```

This repacks both atlases, copies them into `bin/`, runs the validator and
compiles all sources into `bin/`.

Smoke benchmark (headless, saves `tools/frame.png`):

```powershell
$jdk = 'C:\Users\admin\jdks\temurin21\jdk-21.0.13+9'
& "$jdk\bin\javac.exe" -d tools\classes -cp "bin;lib\*" tools\Phase1SmokeTest.java
& "$jdk\bin\java.exe" -cp "tools\classes;bin;lib\*" Phase1SmokeTest
```

Loop pacing test:

```powershell
& "$jdk\bin\javac.exe" -d tools\classes -cp "bin;lib\*" tools\LoopTest.java
& "$jdk\bin\java.exe" -cp "tools\classes;bin;lib\*" LoopTest
```

Cheat account: see `CHEAT_ACCOUNT.md` (`CHEAT` / `cheat`). Recreate it with
`tools\CreateCheatAccount.java`.

## Adding a tile

1. Drop `src/tilepics/<name>.png` (48×48 or 16×16; 16×16 is nearest-upscaled).
2. Add one line to the `tiles` section of `src/tiles/atlas/tiles-atlas.txt`:
   `<id>\t-1\t0\t0\t48\t48\t<0|1>\t<name>\t1`
3. Run `tools\build.ps1`. The packer treats existing rows as the definition
   list, repacks all pages and rewrites coordinates.

`collision` is the 7th field (1 = solid). The 9th field is 1 for fully opaque
images; the packer recomputes it.
