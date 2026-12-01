# Brain Quest Adventures · REA-Grounded Design & Verification Spec (`GAME.md`)

This document records the **verified baseline, Phases 1–7 Stardew Core Loop, 4-Hero Combat Roster, Post-Phase Pillars 1–5, and Native 24×24 Pixel-Art Overhaul** of `brain-quest-adventures` (informed by static architectural inspection of local Stardew Valley 1.6.15 assemblies via REA) paired with **Hollowmere-inspired real-time combat** and **Field Journal educational progression**.

All maps, art, audio, names, dialogue, and Java source remain **100% original** to Brain Quest Adventures. Local binaries guide **systems architecture, state machines, feel, and cadence** only.

---

## 1. REA Evidence Ledger (Local Stardew Valley 1.6.15 Reference)

All Stardew Valley architecture references below come from static PE/CLI metadata inspection (`rea-agents@6.8.0 inspect-managed-members`, no target code loaded or executed) against the local copy:

| Evidence ID | Artifact | Inspected Types / Coverage |
|---|---|---|
| `ev_873622c4a5a09e56c433155030af8f57ddb7403b917aa91cd87e274a92721d9a` | `Stardew Valley.dll` (`sha256:7f1e5b8e...`) | Full TypeDef inventory: **1,887 types / 18,367 methods** |
| `ev_af59bcc01a4de936728974393268fff166b3ae8dd85705dd4c82c3c136feb0ca` | `StardewValley.GameData.dll` (`sha256:9c03497c...`) | **Complete**: 170 data schema types (`CropData`, `WildTreeData`, `ToolUpgradeData`, `MachineData`, `MachineOutputRule`, `BundleData`, `BuffData`, `SpawnFishData`, `SpawnForageData`, `ObjectGeodeDropData`) |
| `ev_9b4615792dc3379f7337d493eac30d64a70c5125fa29f5195629a280f47d2cbf` | `Stardew Valley.dll` (targeted) | **Complete**: `Axe`, `Pickaxe`, `Hoe`, `WateringCan`, `Tree`, `ResourceClump` (86 fields, 100 methods, 2,061 call edges) |
| `ev_11723797cafaa0f59dfba50765f825796c9bc769e210742f6c35f501c9b88d15` | `Stardew Valley.dll` (targeted) | **Complete**: `HoeDirt`, `Crop`, `ShippingBin` (102 fields, 118 methods, 1,541 call edges) |
| `ev_05e030c5a4096227f4c4c56e2890308f78137631f0330e4b0dc1d32b847cbac3` | `Stardew Valley.dll` (targeted) | **Complete**: `FishingRod`, `BobberBar` (130 fields, 68 methods, 2,298 call edges) |
| `ev_3ff1a51848d3f750b83d28fe99107a72df24c7db475fe189b9904e1d62700172` | `Stardew Valley.dll` (targeted) | **Complete**: `MineShaft`, `CraftingRecipe`, `MachineDataUtility`, `Chest`, `Buff` (165 fields, 229 methods, 5,040 call edges) |
| `ev_8f9aa511f0063b8155008bf7717f4ba97c7cade1adebfe72868f5032d807ce1d` | `Stardew Valley.dll` (targeted) | **Complete**: `Farmer`, `CommunityCenter`, `BundleGenerator`, `JunimoNoteMenu` (402 fields, 531 methods, 7,386 call edges) |

> **Note on `rea-games` vs `rea`:** `rea-games` records browser/JS games via Playwright (`requestAnimationFrame` + `Math.random`). Because Stardew Valley is a compiled Windows `.NET` assembly, we use `rea` (`rea-agents`) for static system extraction and apply `rea-games`'s **spec → pure logic → deterministic headless replay verification** methodology (`tools/*ReplayTest.java` via `tools/verify.ps1`) to every phase in Java.

---

## 2. Verified Engine & Core Loop Status (Phases 1–7 + Pillars 1–5 Complete)

- **Branch:** `feat/expedition-loop` (synced with `main`).
- **Runtime:** Java 21 (Swing/AWT), fixed **60 Hz** update loop in `src/my2dgame/Gamepanel.java`, atlas-packed tiles (`11,052` IDs across 2 pages), sprites (`437` sprites in 1 page), layered 24×24 hero parts (`src/playerpic/heroes/`), pixel-art combat VFX sheets (`src/vfx/`), and hand-crafted native 24×24 world/item sprites (`src/objectclass/PixelGrid.java`).
- **World layout:** 20 maps (`50×50` tiles, `48×48` px/tile): Hometown (`0`), Interiors (`1`, `3`, `4`, `5`), Extension hub (`2`), plus regional/dungeon maps (`6–19`), expanded with West Meadow Coop/Barn/Pet Bowl and South Pier Tackle Shop/Shoreline zones.
- **Persistence:** Apache Derby 10.16 (`localhost:1527/Player_account`, `.vscode/derby/schema.sql`).
- **Phase 1 Real-Time Combat & 4-Hero Kit (Verified):**
  - `Space` / `J`: real-time weapon swing (`4t` windup, `8t` active, `8t` recovery, `6t` cooldown), single-hit-per-swing tracking, and gold `"COUNTER!"` bonus (`1.5×`, min `+2`) on vulnerable enemies.
  - `Shift` / `K`: 12-tick directional dodge dash (`10t` i-frames, `28t` cooldown), tile-collision checked, cancels swing recovery.
  - 4 Hero Classes (`HeroClass`): `FIGHTER` (`Fighter`), `GIRL` (`Ranger`), `SCHOOLGIRL` (`Scholar`), `BLACKHAIR` (`Wanderer`) with `U`/`I`/`O`/`P`/`Y` active skills, `R` class ultimates, and `H` defensive stances.
  - `Green_Slime`: `PATROL → WINDUP (26t) → LUNGE (14t) → RECOVERY (36t, counterable) → STAGGER (14t)`.
  - Forced quiz popups on monster contact removed; `QnASystem` preserved for optional noticeboard challenges.
  - Automated checks passing (`tools/verify.ps1 -WithDerby`): **21 suites + `CheatLoginTest`** (see Section 6).

### Build & Verification Commands

```powershell
# Compile + headless replay checks
powershell -NoProfile -ExecutionPolicy Bypass -File tools\verify.ps1

# Full verification including Apache Derby startup, cheat seed, login, and DB round-trip
powershell -NoProfile -ExecutionPolicy Bypass -File tools\verify.ps1 -WithDerby
```

---

## 3. Baseline Bugs Resolved & Architectural Notes

1. **Full-backpack item loss (`src/entity/Player.java`, `pickobject`)**: Fixed — uncollected drops stay on the ground when `canObtainItem()` returns `false`.
2. **Derby rollback bug (`src/Data/SaveLoad.java`, `savePlayerItems`)**: Fixed — rolls back the active failed transaction connection properly.
3. **Item factory typo (`src/Data/SaveLoad.java`, `getObject`)**: Fixed — `"heart"` instantiates `objheart` cleanly.
4. **Forest gate dialogue typo (`src/my2dgame/EventHandler.java`)**: Fixed — displays the proper Forest Gate prompt.
5. **Render-coupled map transitions (`EventHandler.java` + `UI.java`)**: Headless replay tests pump `drawToTempScreen()` while in `transitionState`.

---

## 4. Controls (Full Stardew Core Loop + 4-Hero Combat + Pillars 1–5)

| Key | Role | System |
|---|---|---|
| `WASD` / Arrows | Move / navigate menus | Baseline |
| `Space` / `J` | Attack, use equipped tool, or place/cast (`FishingRod` holds to charge) | Phase 1 / 2 / 3 / 5 |
| `Shift` / `K` | Dodge roll / dash with i-frames | Phase 1 |
| `U`, `I`, `O`, `P`, `Y` | Active hero class combat skills | 4-Hero Combat |
| `R` | Class ultimate (with class weapon), charged AoE Hoe/Watering Can swing, or swap Rings inside `[C]` | 4-Hero / Phase 3 / Pillar 1 |
| `H` | Hold hero defensive stance (`Guard` / `Aim` / `Barrier` / `Veil`) | 4-Hero Combat |
| `1`–`9` / `[` `]` | Quick-select Hotbar slot / cycle active tool or item | Phase 2 |
| `Enter` / `E` | Talk, interact with NPCs/shops/machines/animals/pet/bundles, harvest crops, pick forage, confirm | Baseline / Phases 2–7 / Pillars 1–5 |
| `C` | Inventory, equipment, rings & skills (`Space`/`M` swap slots, `1`–`9` assign hotbar, `R` swap rings) | Baseline / Phase 2 / Pillar 1 |
| `B` | Crafting & Cooking menu (`A`/`D` or `Tab` toggles tabs) | Phase 4 |
| `F` / `G` | Quick-craft `Field Snack` / `Travel Ration` | Phase 2 / Crafting |
| `Q` | Field Journal (`A`/`D` tabs; `P` opens pending Profession picker) | Phase 2 / 7 / Pillar 5 |
| `L` | Leaderboards | Baseline |
| `Z` / `X` | Zoom in / out | Baseline |
| `Esc` | Options / pause menu | Baseline |

---

## 5. Full Stardew Core Loop — Behavioral Specs & Invariants (Phases 2–7)

### Phase 2 · Energy/Stamina, Hotbar, Multi-Stage Woodcutting, Foraging & 5-Skill Engine
*REA refs: `Farmer`, `Axe`, `Tree`, `ResourceClump`, `WildTreeData`, `SpawnForageData`*
- **Stamina / Energy:** Max stamina starts at `100` (scales with food buffs & milestones). Tool swings spend stamina (`-2` base, reduced slightly by skill level). At `<= 15` stamina, show exhaustion warning; hitting `0` triggers exhaustion/pass-out back to morning with reduced starting stamina unless rested. Eating food restores stamina & HP.
- **Hotbar (`9` slots):** Mirrors top row of the 20-slot inventory; pressing `1–9` equips tools/weapons/seeds/food immediately without opening `C`.
- **Multi-Stage Woodcutting (`Tree`) & Heavy Clumps (`ResourceClump`):**
  - Trees track `growthStage` (`0..4`: seed → sprout → sapling → bush → mature), `health`, `shakeTimer`, and `stump` state.
  - Interacting (`Enter`) shakes a mature tree (`shake()`) for a chance to drop a **Tree Seed** once per day.
  - Chopping with Axe damages trunk (`health` → `0`) → tree fells away from the player, drops stackable **Timber** + **Sap** + optional seed, and leaves a **Stump** (`stump = true`) that takes additional chops for bonus timber.
  - **Heavy Clumps** (`2×2` Large Stump, Fallen Log, Dense Boulder) require **Tool Tier >= 1 (Copper)** or **>= 2 (Iron)**; under-tier hits clank with a clear message and deal `0` damage. Clearing hardwood clumps yields **Hardwood** + Foraging XP.
- **Daily Foraging & Dig Spots:** Walkable clearings spawn daily seasonal forage items (`Wild Berry`, `Forest Mushroom`, `Island Herb`) and subtle twig/artifact dig spots (`Hoe` reveals roots, clay, or journal relics).
- **5-Skill XP & Leveling (`SkillSystem`):** `Farming`, `Foraging`, `Mining`, `Fishing`, `Combat` track XP (`0 → Lv 1..10`) and award recipe unlocks + perk bonuses on level-up; level-up summary triggers on day rollover.
- **Full-Backpack & DB Fixes:** Uncollected drops stay on the ground when inventory is full; Derby `savePlayerItems` rolls back the real connection; `"heart"` instantiates `objheart`.
- **Invariants (`GatheringReplayTest`):** Stamina decreases on tool use & triggers pass-out at 0; trunk→stump→clear drops exact timber & never double-drops; starter axe cannot break tier-1 hardwood stump; full backpack preserves ground items; skill XP + world node state survive Derby save/load.

### Phase 3 · Full Farming, Seasons, Weather, Quality Tiers & Shipping Bin
*REA refs: `HoeDirt`, `Crop`, `CropData`, `WateringCan`, `Hoe`, `ShippingBin`*
- **Farming Tools:**
  - **Hoe** tills valid farm soil into `HoeDirt` (`dry`); upgraded Hoe charges (`hold Space/J`) to till `1×3` (Copper) or `1×5` / `3×3` (Iron/Gold).
  - **Watering Can** stores `waterLeft / waterCanMax` (`40` starter, scales on upgrade); using on a water tile refills to max; watering sets `HoeDirt.watered = true`.
- **Crop Lifecycle & Variety (`CropData`):**
  - Per-tile state: `UNTILLED → TILLED → PLANTED → WATERED → GROWN`.
  - Multiple original crops with distinct `phaseDays[]`, `seasons`, `regrowDays`, and sell/heal values: e.g., **Sunturnip** (4d, fast starter), **Dewberry** (6d + regrows every 3d), **Golden Melon** (10d, high value/cooking).
  - **Fertilizers** applied to tilled dirt: `Quality Soil` (boosts Silver/Gold odds), `Swift Mulch` (`-25%` growth days), `Moisture Gel` (`50%` chance to stay watered overnight).
  - **Item Quality Tiers:** Normal (`1.0×`), Silver (`1.25×`), Gold (`1.5×`) sell price and HP/Stamina restore, rolled deterministically from Farming level + fertilizer.
- **Calendar, Seasons & Weather:**
  - `Day 1..14` per season (`Spring → Summer → Autumn → Winter`), persisted in Derby.
  - Daily weather (`Sunny`, `Rainy`, `Stormy`): on **Rainy/Stormy** days, all outdoor tilled plots auto-water at dawn.
- **Overnight Shipping Bin (`ShippingBin`):**
  - Interacting drops shippable items into the overnight shipping queue; sleeping calculates total coins by category (Farming, Foraging, Fishing, Mining, Artisan), shows the **End-of-Day Shipping Summary**, credits `Player.coin`, advances day/weather/crops, and saves to Derby.
- **Invariants (`FarmingReplayTest`):** Watered crops advance 1 day per rollover; unwatered crops stall; rainy day auto-waters plots; regrow crops reset to `regrowDays` after harvest instead of disappearing; watering can refuses empty watering and refills at water; shipping bin credits exact quality-scaled coins overnight and persists.

### Phase 4 · Crafting, Placeable Machines, Storage Chests & Buff Cooking
*REA refs: `CraftingRecipe`, `MachineData`, `MachineDataUtility`, `Chest`, `Buff`, `BuffData`*
- **Crafting Menu (`B`):** Recipes unlock by Skill Level (`TryParseLevelRequirement`) or Field Journal milestone:
  - **Storage Chest (`Chest`)**: Placeable world container (24 slots), persisted per-tile in Derby, supports quick-store/withdraw.
  - **Furnace**: `5 Ore + 1 Coal → 1 Metal Bar` after processing ticks (`WobbleWhileWorking` + glow light).
  - **Preserve Jar**: `1 Crop/Forage → Artisan Preserve` (`2× + 50` coin value) after overnight/timed processing.
  - **Sprinkler / Quality Sprinkler**: Automatically waters `4` cardinal (Basic) or `8` surrounding (Quality) `HoeDirt` tiles every dawn.
  - **Field Snack / Campfire / Scarecrow**: Practical early-game crafts using timber, seeds, and stone.
- **Cooking & Timed Stat Buffs (`Buff`):**
  - Cooked meals restore HP + Stamina and apply timed buffs (`+Speed`, `+Attack`, `+Defense`, `+Mining`, `+Fishing`, `+Max Stamina`) with HUD timer icons; food buffs replace previous food buff cleanly without infinite stacking.
- **Invariants (`CraftingMachineReplayTest`):** Missing ingredients block craft; crafting consumes exact counts; Furnace/Preserve Jar transition `IDLE → PROCESSING → READY` deterministically and drop 1 output + XP; Sprinkler waters exact neighbor tiles on day rollover; Chest contents survive Derby save/load; Buff modifies effective stats and reverts cleanly on expiry.

### Phase 5 · Fishing System & `BobberBar` Minigame
*REA refs: `FishingRod`, `BobberBar`, `FishAreaData`, `SpawnFishData`*
- **Casting (`FishingRod`):** Hold `Space/J` facing water to oscillate `castingPower` (`0.0..1.0`), release to cast bobber (`clearWaterDistance` scales quality & rare bite odds). Wait `timeUntilFishingBite` → `!` alert + chime → press within `maxTimeToNibble` to hook.
- **Catch Minigame (`BobberBar`):**
  - Real-time 60 Hz vertical track (`bobberTrackHeight`): holding `Space/J` accelerates the capture bar upward, releasing applies gravity + bottom bounce damping.
  - Bar height scales with `Fishing` skill level + active Fishing buff.
  - Fish moves using 5 deterministic AI behaviors (`smooth`, `mixed`, `sink`, `floater`, `dart`) based on species difficulty.
  - Overlap fills `distanceFromCatching` (`0.0 → 1.0`, catch); non-overlap drains it (`→ 0.0`, fish escapes). Zero non-overlap awards **Perfect Catch** (`+1` quality tier & `2.4×` Fishing XP).
  - Optional **Treasure Chest** spawns on the track (`treasureCatchLevel`: hold bar over chest to fill and claim bonus ore/geodes/artifacts if the fish is caught).
- **Regional/Weather Fish Tables:** Distinct species across Town Pond, River, Forest Lake, Cave Pool, and Rainy days.
- **Invariants (`FishingReplayTest`):** Cast onto non-water cancels cleanly; missed nibble loses bite without starting minigame; deterministic `BobberBar` physics passes win, escape, perfect-catch bonus, and treasure-claim traces; Fishing XP & fish inventory persist.

### Phase 6 · Multi-Floor Mines, Ladders, Geodes, Elevators & Tool Upgrades
*REA refs: `MineShaft`, `Pickaxe`, `ToolUpgradeData`, `ObjectGeodeDropData`, `MonsterSlayerQuests`*
- **Multi-Floor Mine (`MineShaft`):**
  - Seeded floors (`1..30`) across 3 strata: **Copper Galleries (1–10)**, **Frost Caverns (11–20)**, **Ember Depths (21–30)**.
  - **Mine Elevator** unlocks every 5 floors (`5, 10, 15, 20, 25, 30`, persisted in Derby) for fast return.
  - Breaking rocks/ore veins or defeating monsters rolls **Ladder Down** (`findLadder`, guaranteed when last rock/enemy clears if not yet spawned).
  - Supply crates/barrels and milestone floor chests (`Floor 10`, `20`, `30`) award upgraded weapons/boots/rings (one-time persisted).
- **Tool Upgrades (`ToolUpgradeData`) & Geode Cracking:**
  - Blacksmith/Merchant upgrades **Pickaxe**, **Axe**, **Hoe**, **Watering Can** across tiers (`Starter → Copper → Iron → Gold`) using coins + smelted bars (`5 Bars + Gold`), unlocking higher clump tiers and charged AoE ranges.
  - **Geodes** dropped in mines crack at the Blacksmith for minerals, ore, coal, or museum/journal artifacts.
- **Invariants (`MiningReplayTest`):** Seeded floor layout is reproducible; ladder always spawns before/at final rock; elevator unlocks persist across save/load; Pickaxe tier gates dense boulders; Blacksmith upgrade consumes exact bars/coins and upgrades tool tier permanently.

### Phase 7 · Island Restoration Bundles, Educational Field Journal & Optional Noticeboard
*REA refs: `CommunityCenter`, `BundleGenerator`, `JunimoNoteMenu`, `BundleData`, `SpecialOrderData`*
- **Island Restoration Hall (`CommunityCenter`):** 5 themed wings connecting every activity to permanent island upgrades (`MakeMapModifications`, persisted in Derby):
  1. **Timber & Crafts Wing** (Forage + Timber + Hardwood) → **Repairs the Broken Bridge** to the Quarry / Mine shortcut.
  2. **Harvest Pantry Wing** (Crops + Quality Crops + Artisan Goods) → **Restores the Island Greenhouse** (all-season indoor farming).
  3. **Angler's Basin Wing** (River, Lake & Rain Fish) → **Clears the Glittering Boulder** (opens hidden cove & ore panning).
  4. **Foundry Wing** (Smelted Bars + Gems + Monster Loot) → **Repairs the Island Minecarts** (fast travel between Town, Farm, Mine, Forest).
  5. **Scholar's Vault Wing** (Coins + Field Journal Mastery) → **Repairs the Expedition Ferry** (unlocks outer dungeon islands).
- **Applied Educational Progression (`Field Journal` + Optional Noticeboard):**
  - Each wing & skill follows **worked example → independent application → cross-skill mastery** inside the Field Journal (crop calendar planning, smelting ratios, bundle totals, bridge span math, island ecology/history notes) — helping players strategize without ever interrupting action or locking progress behind pop-up trivia.
  - Existing `QnASystem` returns as **Optional Town Noticeboard Challenges & Weekly Special Orders** awarding bonus seeds, fertilizers, recipes, and coins.
- **Invariants (`RestorationLoopReplayTest`):** Partial & full bundle donations persist; completing a wing triggers exact map/warp unlock once and survives reload; noticeboard quizzes remain strictly optional and award bonuses once per order; fresh-save end-to-end replay passes cleanly.

---

## 6. 4-Hero Roster, Post-Phase Pillars (1–5) & Verification Matrix

### 4-Hero Roster & Layered Combat / VFX (`HeroClass`, `src/combat/`, `src/playerpic/heroes/`, `src/vfx/`)
- **4 Hero Classes (`HeroClass`):** `FIGHTER` (`Fighter` / Blade), `GIRL` (`Ranger` / Scout), `SCHOOLGIRL` (`Scholar` / Sage), `BLACKHAIR` (`Wanderer` / Rogue) with multi-tier weapon, armor, and head visual layers rendered via `HeroSpriteRenderer` (`24×24` native frames scaled cleanly to `48×48`).
- **Combat Systems & VFX (`CombatVfxManager`, `CombatSpriteBank`):** `FighterCombatSystem`, `RangerCombatSystem`, `ScholarCombatSystem`, and `WandererCombatSystem` deliver 5 active skills (`U`, `I`, `O`, `P`, `Y`), ultimates (`R`), holdable stances (`H`), projectiles, afterimages, floating damage text, and frame-accurate `48×48`/`96×96` VFX sheets plus life-skill tool/cast animations.

### Pillar 1 · Mining Bombs, 8 Passive Rings & Adventurer's Guild
- **Mining Bombs (`BombSystem`, `objBomb`):** Craftable & purchasable `Cherry Bomb` (`2.2` tiles), `Bomb` (`3.5` tiles), and `Mega Bomb` (`5.2` tiles) with telegraphed blast zones, fuse chaining (`4t`), rock/ore/boulder shattering with Ladder Down rolls, Overworld safety (spares NPCs/stations/placeables/crops), and Defense-mitigated self-damage.
- **Passive Rings (`objRing`):** `2` dedicated ring slots on the Character Screen (`[C]`, swap with `R`) across `Glow Ring`, `Magnet Ring`, `Ruby Ring`, `Crabshell Ring`, `Vampire Ring`, `Savage Ring`, `Burglar's Ring`, and `Iridium Band`.
- **Adventurer's Guild (`MonsterSlayerGuild`, `AdventurerGuildNode`):** `6` Monster Slayer eradication goals rewarding Rings, supplies, and coins plus a Guild Supply Shop.

### Pillar 2 · Expanded Farming, Giant Crops, Crows & Artisan Machines
- **12 Seasonal Crops (`CropDefinition`):** `Sunturnip`, `Kale`, `Strawberry`, `Cauliflower`, `Dewberry`, `Hot Pepper`, `Golden Melon`, `Sunburst Corn`, `Starfruit`, `Cranberry`, `Pumpkin`, and `Sweet Gem Berry`.
- **3×3 Giant Crops & Crow Raids:** Watered mature `Cauliflower`, `Golden Melon`, and `Pumpkin` clusters can merge into 3×3 Giant Crops (`GiantCrop`); overnight Crows target unprotected crops unless guarded by a `Scarecrow` (`8`-tile radius).
- **Artisan Machines & Seed Stall (`RanchSeedStallNode`, `objPlaceableItem`):** `Keg` (Wine `3×`, Juice `2.25×`, Ale), `Tapper` (`Oak Resin`, `Pine Tar`), and `Seed Maker` (`1–3` seed packets from crops).

### Pillar 3 · Farm Animals & Loyal Pet Companion
- **Ranching (`RanchManager`, `FarmAnimal`, `RanchBuildingNode`):** Build Chicken Coop (`4` Chickens) and Dairy Barn (`4` Cows) on West Meadow, feed with Hay (`hayStock`) or sunny pasture grazing, pet daily, and harvest/milk `Egg` / `Milk` (`objAnimalProduct`, `objMilkPail`) for `Mayonnaise Machine` and `Cheese Press`.
- **Loyal Pet (`PetCompanion`, `PetBowlNode`):** Adoptable Dog (`Biscuit`) or Cat (`Mochi`) that follows non-blockingly on outdoor maps (`0, 2, 6, 7`), bonds via daily petting + fillable Pet Bowl, and grants a 5-heart milestone gift (`Gold Bar x2` + Stardrop progress).

### Pillar 4 · Fishing Rod Tiers, Bait, Tackles & Water Crab Pots
- **Rods, Bait & Tackles (`objFishingRod`, `objBaitTackle`):** `Bamboo Fishing Rod` (`Tier 0`), `Fiberglass Rod` (`Tier 1`, Bait slot), `Iridium Rod` (`Tier 2`, Bait + Tackle slots), `Bait`, `Wild Bait` (`-60%` bite time & `20%` double fish), `Trap Bobber`, `Cork Bobber`, `Spinner`, and `Treasure Hunter`.
- **Crab Pots & South Pier (`CrabPotNode`, `SeasidePropNode`, `FishDefinition.AREA_OPEN_SEA`):** Place `Crab Pot` items directly in freshwater or ocean tiles, bait (`Bait`/`Wild Bait`), harvest shellfish (`Shrimp`, `Crab`, `Crayfish`, `Clam`, `Lobster`, `Oyster`, `Snail`, `Periwinkle`), and trade at the South Pier Tackle Shop.

### Pillar 5 · 30 Skill Professions, Daily Spirit Luck & 5 Milestone Stardrops
- **Skill Professions (`ProfessionSystem`):** `30` branching professions (`2` Level 5 + `4` Level 10 choices per skill across `Farming`, `Foraging`, `Mining`, `Fishing`, `Combat`), selectable via the Level-Up / Field Journal Profession Picker (`P`).
- **Daily Luck (`LuckSystem`):** Deterministic 5-tier fortune (`Very Displeased`, `Mildly Perturbed`, `Neutral`, `Good Humor`, `Very Happy`; Day 1 fixed Neutral) displayed on the HUD & Field Journal and applied across loot, ore, treasure, and shop/drop rolls.
- **Stardrops (`objStardrop`):** `5` one-time milestone Stardrops (`Mine Floor 30`, `5/5 Restoration Wings`, `Guild Slayer Complete`, `Master Angler`, `5-Heart Ranch/Pet Bond`), each permanently granting `+34` Max Energy (`100 → 270 EN`).

### Native 24×24 Pixel Art & Custom Audio
- Hand-crafted sprites authored pixel-by-pixel on native `24×24` (`PixelGrid.from24` / `from24Shadow` → `48×48`) and `48×48` grids in `PixelArtIcons`, `PixelArtCropsArtisan`, `PixelArtFishingGear`, `PixelArtItemsCraftFood`, `PixelArtItemsDungeon`, `PixelArtItemsGuild`, `PixelArtItemsResources`, `PixelArtItemsToolsGear`, `PixelArtMastery`, `PixelArtRanchSprites`, `PixelFarmSprites`, `PixelPierSprites`, `PixelTreeSprites`, and `WorldPixelSprites`.
- `9` custom WAV sound effects under `src/Sound/` (`animal_chick.wav`, `animal_cow.wav`, `bomb_explode.wav`, `bomb_fuse.wav`, `crab_pot.wav`, `crow_caw.wav`, `pet_happy.wav`, `ring_equip.wav`, `stardrop_fanfare.wav`).

### Complete Automated Verification Matrix (`tools/verify.ps1 -WithDerby`)
| Suite | Focus |
|---|---|
| `TitleFlowTest`, `EdgeCollisionTest`, `CheatLoginTest` | Title flow, world edge transitions, Derby cheat seed & login |
| `BaselineReplayTest` | Core loop, save/load, base regression |
| `CombatReplayTest`, `HeroRosterEquipmentTest`, `LifeSkillAnimationsReplayTest` | Base combat/dash/counters, 4-hero 24×24 layered equipment, life-skill animations |
| `FighterCombatReplayTest`, `RangerCombatReplayTest`, `ScholarCombatReplayTest`, `WandererCombatReplayTest` | Per-class skills, projectiles, stances & VFX |
| `GatheringReplayTest`, `FarmingReplayTest`, `CraftingMachineReplayTest` | Trees/clumps/stamina/skills, seasonal crops/shipping, crafting/chests/machines |
| `FishingReplayTest`, `MiningReplayTest`, `RestorationLoopReplayTest` | `BobberBar` minigame, 30-floor mines/elevators/geodes, 5 restoration wings |
| `BombsRingsGuildReplayTest`, `ExpandedFarmingReplayTest`, `RanchAnimalsPetReplayTest`, `FishingGearCrabPotReplayTest`, `ProfessionsLuckStardropReplayTest` | Pillars 1–5 end-to-end deterministic simulation + Apache Derby round-trip |
