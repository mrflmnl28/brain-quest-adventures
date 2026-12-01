# Brain Quest Adventures

A 2D top-down action-RPG and island-life adventure written in Java (Swing/AWT) and built with Apache Ant / PowerShell — combining real-time 4-hero combat, seasonal farming, ranching, fishing, 30-floor mining, crafting, island restoration, skill professions, native 24×24 pixel art, optional quiz challenges, and Apache Derby persistence.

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

## What's included

### World, Regions, Seasons & Weather
- **6 explorable regions + interiors & dungeons** (`20` maps total on `50×50` tiles): Hometown, Winter, Forest, Cave, Cliff, Desert, and interior/dungeon zones
- **14-day seasonal calendar**: `Spring → Summer → Autumn → Winter` with persistent year/season/day tracking
- **Dynamic weather & lighting**: Daily `Sunny`, `Rainy`, and `Stormy` forecasts (rain auto-waters outdoor tilled plots at dawn), plus snow, sandstorms, falling leaves, wind, campfires, lanterns, and passive ring light halos

### Real-Time Combat & 4 Playable Hero Classes
- **Action combat**: Fixed 60 Hz real-time weapon swings (`Space`/`J`), i-frame dodge dash (`Shift`/`K`), counter-hit windows, and optional boss/dungeon encounters
- **4 distinct hero classes** with multi-tier visual equipment progressions and native 24×24 4-layer composite sprites (`Fighter`, `Ranger`, `Scholar`, `Wanderer`)
- **Per-class combat kits & VFX**: Unique active skills (`U`, `I`, `O`, `P`, `Y`), class ultimates (`R`), and holdable defensive stances (`H`: Guard / Aim / Barrier / Veil) backed by custom pixel-art combat VFX sheets

### Stamina, Gathering, Hotbar & 5-Skill Progression
- **9-slot quick hotbar** (`1–9` or `[` `]`) synced with the 20-slot inventory & equipment screen (`C`)
- **Stamina / Energy & exhaustion**: Eating cooked meals, crops, fish, or trail snacks restores HP and Energy; reaching `0` triggers exhaustion recovery
- **Woodcutting & foraging**: Multi-stage trees, tree shaking for seeds, stumps, Copper/Iron-gated heavy hardwood & boulder clumps, daily wild forage (`Wild Berry`, `Forest Mushroom`, `Island Herb`), and dig spots
- **5 leveled skills** (`SkillSystem`): `Farming`, `Foraging`, `Mining`, `Fishing`, and `Combat` (Lv `1–10`)

### Expanded Farming & Artisan Machines
- **12 seasonal crops**: Baseline (`Sunturnip`, `Dewberry`, `Golden Melon`) plus `Kale`, `Strawberry`, `Cauliflower`, `Hot Pepper`, `Sunburst Corn`, `Starfruit`, `Cranberry`, `Pumpkin`, and `Sweet Gem Berry`
- **3×3 Giant Crops**: Watered mature clusters of `Cauliflower`, `Golden Melon`, or `Pumpkin` can fuse into harvestable giant crops
- **Soil, fertilizers & quality**: Charged AoE upgraded Hoe/Watering Can, `Quality Soil`, `Swift Mulch`, `Moisture Gel`, and Normal / Silver (`1.25×`) / Gold (`1.5×`) crop quality tiers
- **Crow raids & Scarecrow defense**: Craftable Scarecrows protect crops within an 8-tile radius
- **Artisan production & overnight shipping**: `Kegs` (Wine `3×`, Juice `2.25×`, Ale), `Preserve Jars` (`2× + 50g`), `Tappers` (`Oak Resin`, `Pine Tar`), `Seed Makers`, `Basic` & `Quality Sprinklers`, and the overnight `Shipping Bin` with category breakdowns

### Ranching & Loyal Pet Companion
- **Coop & Barn**: Build the Chicken Coop (`4` Chickens) and Dairy Barn (`4` Cows) on the meadow via the Ranch & Seed Stall, stock hay, pet animals, and collect Eggs & Milk (using the `Milk Pail`) with friendship/quality scaling
- **Ranch artisan machines**: `Mayonnaise Machine` and `Cheese Press` (standard and Gold quality outputs)
- **Loyal Pet (`Dog` or `Cat`)**: Non-blocking outdoor follower (`Biscuit` or `Mochi`) with daily petting, a fillable `Pet Bowl`, heart progression, and a 5-heart milestone gift

### Fishing Minigame, Gear & Crab Pots
- **60 Hz `BobberBar` minigame**: Cast charge, bite `!` hook window, 5 fish movement behaviors (`SMOOTH`, `MIXED`, `SINK`, `FLOATER`, `DART`), Perfect Catch bonuses, and Treasure Chest catches across `Town Pond`, `River`, `Forest Lake`, `Cave Pool`, and `Open Sea`
- **3 Fishing Rod tiers**: `Bamboo Fishing Rod`, `Fiberglass Rod` (Bait slot), and `Iridium Rod` (Bait + Tackle slots)
- **Bait & Tackles**: `Bait`, `Wild Bait` (double-fish chance), `Trap Bobber`, `Cork Bobber`, `Spinner`, and `Treasure Hunter`
- **Water Crab Pots & Tackle Shop**: Place `Crab Pots` in water, bait daily, and harvest shellfish (`Shrimp`, `Crab`, `Crayfish`, `Clam`, `Lobster`) from the South Pier shoreline & Tackle Shop

### 30-Floor Mines, Bombs, Rings & Adventurer's Guild
- **30-floor seeded Mines**: Copper Galleries (`1–10`), Frost Caverns (`11–20`), and Ember Depths (`21–30`) with persistent 5-floor Elevators (`5, 10, 15, 20, 25, 30`), ladder discovery, supply crates, and floor chests
- **Blacksmith (`Claudio`)**: Tool upgrades (`Starter → Copper → Iron → Gold`) and Geode cracking
- **Mining Bombs & 8 Passive Rings**: Craftable `Cherry Bomb`, `Bomb`, and `Mega Bomb` (chaining blasts & crater clearing) plus 2 equipable Passive Ring slots (`Glow Ring`, `Magnet Ring`, `Ruby Ring`, `Crabshell Ring`, `Vampire Ring`, `Savage Ring`, `Burglar's Ring`, `Iridium Band`)
- **Adventurer's Guild**: 6 Monster Slayer eradication bounties with Ring, supply, and coin rewards plus a Guild Supply Shop

### Island Restoration Hall, Professions, Luck, Stardrops & Optional Quizzes
- **Island Restoration Hall (`CommunityCenter`)**: 5 themed wings (*Timber & Crafts*, *Harvest Pantry*, *Angler's Basin*, *Foundry*, *Scholar's Vault*) that permanently repair the Broken Bridge, Greenhouse, Glittering Boulder Cove, Minecarts, and Expedition Ferry
- **Field Journal (`Q`)**: 4-tab tracker covering Quests, Skills & Luck/Stardrops, Restoration Bundles, and Island Guide notes
- **30 Branching Skill Professions**: Level 5 & Level 10 specialization choices across all 5 skills (`ProfessionSystem`)
- **Daily Spirit Luck & 5 Stardrops**: Deterministic 5-tier daily luck forecasts (`LuckSystem`) and 5 milestone `Stardrops` (`+34` permanent Max Energy each, `100 → 270 EN`)
- **Crafting & Buff Cooking (`B`)**: Persistent 24-slot Storage Chests, Furnaces, Campfires, quick trail crafts (`F`, `G`), timed stat-buff meals, optional Town Noticeboard quiz challenges (`QnASystem`), and per-region leaderboards (`L`)

### Native 24×24 Pixel Art & Audio
- **Hand-crafted pixel art**: Native 24×24 and 48×48 sprites across heroes, crops, giant crops, ranch animals, pets, farm machines, fishing gear, bombs, rings, stardrops, and skill crests, plus atlas-packed tiles (`tiles-0.png`, `tiles-1.png`) and sprites (`sprites-0.png`)
- **Audio**: Region music and SFX including custom farming, animal, pet, bomb, ring, crab pot, and Stardrop sound effects

## Requirements

- JDK 8 or newer (built and tested with JDK 21)
- Apache Derby 10.16 — jars bundled in `lib/`
- PowerShell (Windows scripts under `tools/`) or Apache Ant / NetBeans (`build.xml`)

## Running & Verifying

### Quick Launch (Windows)
Run `play.bat` from the repository root to start the Derby server and launch the game:

```bat
play.bat
```

### Manual Build & Run
1. Start the Derby network server on `localhost:1527`:

   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File .vscode\start-derby.ps1
   ```

2. Build atlases/classes or launch via Ant:

   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File tools\build.ps1
   ant run
   ```

   Or open the project in NetBeans and press `F6`. `ant clean jar` produces `dist/My2dGame.jar`.

### Headless & Derby Test Suite
Run all 21 automated verification suites headless (or add `-WithDerby` to also initialize/verify Apache Derby persistence and `CheatLoginTest`):

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File tools\verify.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File tools\verify.ps1 -WithDerby
```

## Controls

| Key | Action |
| --- | --- |
| `WASD` / Arrow keys | Move / navigate menus |
| `Space` / `J` | Attack or use equipped tool (hold for Fishing Rod cast) |
| `Shift` / `K` | Dodge dash with invulnerability frames |
| `1`–`9` / `[` `]` | Quick-select or cycle the 9-slot Hotbar |
| `U`, `I`, `O`, `P`, `Y` | Class combat skills (per active hero class) |
| `R` | Class ultimate (when holding class weapon) or charged AoE tool swing (`Hoe` / `Watering Can`); in `C` menu, swaps equipped rings |
| `H` | Hold class defensive stance (`Guard` / `Aim` / `Barrier` / `Veil`) |
| `Enter` / `E` | Talk, interact with NPCs/shops/machines/chests/animals/bundles, harvest crops, pick forage, confirm |
| `C` | Inventory, equipment, rings & skills (`Space`/`M` swap slots, `1`–`9` assign to hotbar, `R` swap rings) |
| `B` | Crafting & Cooking menu (`A`/`D` or `Tab` switches Crafting/Cooking) |
| `F` / `G` | Quick-craft Field Snack / Travel Ration |
| `Q` | Field Journal & Quest Log (`A`/`D` switch tabs; `P` opens pending Profession picker) |
| `L` | Leaderboards |
| `Z` / `X` | Zoom in / out |
| `Esc` | Options / pause menu |

## Project layout

| Path | Contents |
| --- | --- |
| `src/my2dgame/` | Game loop, window, input (`KeyHandler`), renderer, `UI`, `EntityGenerator`, sprite atlas |
| `src/entity/` | `Player`, `HeroClass`, `HeroSpriteRenderer`, NPCs, animations, quests |
| `src/combat/` | 4-hero combat systems, projectiles, `CombatVfxManager`, `CombatSpriteBank` |
| `src/farming/` | 12-crop catalog, `HoeDirtPlot`, `FarmManager`, `ShippingSystem` |
| `src/ranch/` | Coop/Barn livestock (`RanchManager`, `FarmAnimal`), `PetCompanion` |
| `src/fishing/` | `FishingSystem`, `FishDefinition`, `BobberBar` minigame |
| `src/mining/` | 30-floor `MineSystem`/`MineFloor`, `BlacksmithSystem`, `BombSystem` |
| `src/crafting/` | Crafting & Cooking recipes (`CraftingSystem`, `CraftingRecipe`) |
| `src/guild/` | Adventurer's Guild Monster Slayer goals & shop (`MonsterSlayerGuild`) |
| `src/restoration/` | Island Restoration Hall bundles (`RestorationSystem`) & Noticeboard (`NoticeboardSystem`) |
| `src/systems/` | Skills, Professions, Daily Luck, Buffs, Calendar/Weather, Field Journal |
| `src/world/` | Interactive world nodes (trees, clumps, forage, machines, chests, crab pots, ranch/pier stalls) |
| `src/objectclass/` | Items, tools, weapons, rings, bombs, stardrops, native 24×24 `PixelGrid` & `PixelArt*` renderers |
| `src/tiles/`, `src/maps/` | Tile manager, atlas loader, and text-based map files |
| `src/Questions/` | Quiz question bank and `QnASystem` |
| `src/Data/` | Apache Derby save/load persistence (`SaveLoad`) |
| `src/Sound/`, `src/Sounclass/` | Music and sound effects |
| `src/uiassets/`, `src/playerpic/`, `src/vfx/`, `src/monsterpics/` | Sprites, layered hero parts, VFX sheets, and UI art |
| `tools/` | Asset packers, build script (`build.ps1`), 21+ headless & Derby verification suites (`verify.ps1`) |

## Save data

Player accounts, hero classes, stats, inventories, rings, skills, professions, luck, stardrops, farm plots, machines, chests, ranch animals, pets, mine elevators, guild bounties, restoration bundles, and leaderboards are persisted in an Apache Derby database (`Player_account` on `localhost:1527`, schema in `.vscode/derby/schema.sql`). The database is created locally and is excluded from version control.

`CHEAT_ACCOUNT.md` documents a development account (`CHEAT` / `cheat`) seeded by `tools/CreateCheatAccount.java`.

## Documentation

- `GAME.md` — REA-grounded design & behavioral specification covering Phases 1–7, the 4-Hero roster, Pillars 1–5, and verification suites
- `PHASE1.md` — initial rendering and asset-pipeline notes (tile/sprite atlases, fixed timestep)
- `CHEAT_ACCOUNT.md` — dev test account and how to recreate it

## Asset credits

Tilesets, legacy sprites, and base audio assets under `src/` come from third-party sources and are used here for educational and portfolio purposes; newly authored 24×24 sprites, VFX sheets, and custom SFX belong to Brain Quest Adventures. Add any upstream attribution links here before redistributing.
