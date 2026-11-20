# Brain Quest Adventures

A 2D top-down adventure RPG written in Java (Swing/AWT) and built with Apache Ant.

## The five regions

Each region has its own title-screen panorama, tileset, weather and boss dungeon.

| | |
| :---: | :---: |
| **Deep Forest**<br>*Ancient river crossing* | **Frostpeak**<br>*The icebound pass* |
| ![Deep Forest title screen](docs/screenshots/deep-forest.png) | ![Frostpeak title screen](docs/screenshots/frostpeak.png) |
| **Sunscorch Desert**<br>*The sunken ruins* | **Windward Cliff**<br>*The rope bridges* |
| ![Sunscorch Desert title screen](docs/screenshots/sunscorch-desert.png) | ![Windward Cliff title screen](docs/screenshots/windward-cliff.png) |
| **Ember Cavern**<br>*Below the roots* | |
| ![Ember Cavern title screen](docs/screenshots/ember-cavern.png) | |

## Features

- Six explorable regions: hometown, winter, forest, cave, cliff and desert
- Dungeons with bosses, plus keys and tickets that unlock each region
- Character creation, leveling, HP, strength and dexterity
- 20-slot inventory, potions, gear and merchant trading
- NPC dialogue, quests with an in-game quest log, and per-region leaderboards
- Quiz battles (multiple-choice questions) — the "brain" in Brain Quest
- Save/load to an Apache Derby database
- Weather and lighting effects: snow, sandstorms, wind and falling leaves
- Atlas-packed tiles and sprites for fast rendering

## Requirements

- JDK 8 or newer (built and tested with JDK 21)
- Apache Derby 10.16 — the jars are bundled in `lib/`
- Apache Ant, or NetBeans with the Ant build

## Running

1. Start the Derby network server on `localhost:1527`:

   ```powershell
   powershell -ExecutionPolicy Bypass -File .vscode/start-derby.ps1
   ```

2. Build and run:

   ```powershell
   ant run
   ```

   Or open the project in NetBeans and press F6.

`ant clean jar` produces `dist/My2dGame.jar`.

## Controls

| Key | Action |
| --- | --- |
| WASD / arrow keys | Move |
| Enter | Talk, interact, confirm |
| C | Inventory and equipment |
| Q | Quest log |
| L | Leaderboards |
| Z / X | Zoom in / out |
| Esc | Options menu |

## Project layout

| Path | Contents |
| --- | --- |
| `src/my2dgame/` | Game loop, window, input, rendering, UI scenes |
| `src/entity/` | Player, NPCs, monsters, animations, quests |
| `src/objects/` | Items, weapons, keys, potions |
| `src/tiles/` | Tile manager and atlas loader |
| `src/maps/` | Text-based map files |
| `src/Questions/` | Quiz question bank and Q&A system |
| `src/Data/` | Derby save/load layer |
| `src/Sound/` | Music and sound effects |
| `src/uiassets/`, `src/playerpic/`, `src/monsterpics/` | Sprites and UI art |
| `tools/` | Asset packers, map previews, smoke tests |

## Save data

Player accounts, stats, inventory and leaderboard scores are stored in an
Apache Derby database (`Player_account`) served on `localhost:1527`. The
database is created locally and is not part of this repository.

`CHEAT_ACCOUNT.md` documents a development account with every region unlocked.

## Documentation

- `PHASE1.md` — rendering and asset-pipeline notes (tile atlases, fixed timestep)
- `CHEAT_ACCOUNT.md` — dev test account and how to recreate it

## Asset credits

Tilesets, sprites, music and sound effects under `src/` come from third-party
sources and are used here for educational and portfolio purposes. Add the
original source links here before redistributing.
