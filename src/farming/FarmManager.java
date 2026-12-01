package farming;

import entity.Entity;
import entity.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import my2dgame.Gamepanel;
import objectclass.objWateringCan;

/**
 * Manages all per-tile HoeDirt plots across maps: tilling (1x1 & charged multi-tile AoE),
 * planting, fertilizing, watering (with WateringCan capacity/refill), harvesting,
 * overnight rain auto-water & growth ticks, and Derby serialization.
 */
public class FarmManager {
    /** 3x3 Giant Crop (Cauliflower, Golden Melon, Pumpkin) surviving season shifts and requiring 3 Axe chops. */
    public static class GiantCrop {
        public final int mapId;
        public final int originCol; // top-left of 3x3 block
        public final int originRow;
        public final String cropId;
        public int hp = 3;
        public final int maxHp = 3;
        public int shakeTicks = 0;

        public GiantCrop(int mapId, int originCol, int originRow, String cropId, int hp) {
            this.mapId = mapId;
            this.originCol = originCol;
            this.originRow = originRow;
            this.cropId = cropId;
            this.hp = Math.max(1, Math.min(maxHp, hp));
        }

        public boolean coversTile(int m, int c, int r) {
            return m == mapId && c >= originCol && c < originCol + 3 && r >= originRow && r < originRow + 3;
        }

        public java.awt.Rectangle getWorldHitbox(int tile) {
            return new java.awt.Rectangle(originCol * tile + 8, originRow * tile + 8, tile * 3 - 16, tile * 3 - 16);
        }

        public String serialize() {
            return mapId + "," + originCol + "," + originRow + "," + cropId + "," + hp;
        }

        public static GiantCrop deserialize(String token) {
            if (token == null || token.isBlank()) return null;
            String[] p = token.split(",");
            if (p.length < 5) return null;
            try {
                return new GiantCrop(Integer.parseInt(p[0].trim()), Integer.parseInt(p[1].trim()),
                        Integer.parseInt(p[2].trim()), p[3].trim(), Integer.parseInt(p[4].trim()));
            } catch (NumberFormatException e) {
                return null;
            }
        }
    }

    /** Short fleeing crow animation spawned at dawn when an unprotected crop is raided. */
    public static class FlyingCrow {
        public final int mapId;
        public double wx, wy;
        public double vx, vy;
        public int ticks = 0;
        public final int maxTicks = 90;

        public FlyingCrow(int mapId, double wx, double wy, double vx) {
            this.mapId = mapId;
            this.wx = wx;
            this.wy = wy;
            this.vx = vx;
            this.vy = -2.2;
        }
    }

    private final Gamepanel gp;
    private final Map<String, HoeDirtPlot> plots = new LinkedHashMap<>();
    private final List<GiantCrop> giantCrops = new ArrayList<>();
    private final List<FlyingCrow> flyingCrows = new ArrayList<>();
    public int lastDayCrowsAte = 0;
    public int lastDayCrowsScared = 0;
    public int totalGiantCropsFormed = 0;

    public FarmManager(Gamepanel gp) {
        this.gp = gp;
    }

    public void clear() {
        plots.clear();
        giantCrops.clear();
        flyingCrows.clear();
        lastDayCrowsAte = 0;
        lastDayCrowsScared = 0;
        totalGiantCropsFormed = 0;
    }

    public List<GiantCrop> getGiantCrops() {
        return giantCrops;
    }

    public GiantCrop getGiantCropAt(int mapId, int col, int row) {
        for (GiantCrop gc : giantCrops) {
            if (gc.coversTile(mapId, col, row)) return gc;
        }
        return null;
    }

    public void update() {
        for (GiantCrop gc : giantCrops) {
            if (gc.shakeTicks > 0) gc.shakeTicks--;
        }
        for (int i = flyingCrows.size() - 1; i >= 0; i--) {
            FlyingCrow fc = flyingCrows.get(i);
            fc.wx += fc.vx;
            fc.wy += fc.vy;
            fc.ticks++;
            if (fc.ticks >= fc.maxTicks) {
                flyingCrows.remove(i);
            }
        }
    }

    public HoeDirtPlot getPlot(int mapId, int col, int row) {
        return plots.get(mapId + ":" + col + ":" + row);
    }

    public HoeDirtPlot getOrCreatePlot(int mapId, int col, int row) {
        HoeDirtPlot p = getPlot(mapId, col, row);
        if (p == null) {
            p = new HoeDirtPlot(mapId, col, row);
            plots.put(p.key(), p);
        }
        return p;
    }

    public int getPlotCount() {
        return plots.size();
    }

    /** Computes target tiles ahead of the player for 1x1 (charge 0) or charged AoE (tier 1 -> 1x3, tier 2 -> 1x5). */
    public List<int[]> computeTargetTiles(Player player, int toolTier, boolean charged) {
        int tile = gp.PlayerTileSize;
        int baseCol = (int) Math.floor((player.worldx + player.solidArea.x + player.solidArea.width / 2.0) / tile);
        int baseRow = (int) Math.floor((player.worldy + player.solidArea.y + player.solidArea.height / 2.0) / tile);
        int dx = 0, dy = 0;
        switch (player.direction) {
            case "up": dy = -1; break;
            case "down": dy = 1; break;
            case "left": dx = -1; break;
            case "right": dx = 1; break;
            default: dy = 1; break;
        }
        if (charged && toolTier >= 3) {
            // Gold tier: 3x3 patch centered 2 tiles ahead
            int centerC = baseCol + dx * 2;
            int centerR = baseRow + dy * 2;
            List<int[]> out = new ArrayList<>(9);
            for (int dc = -1; dc <= 1; dc++) {
                for (int dr = -1; dr <= 1; dr++) {
                    int c = centerC + dc;
                    int r = centerR + dr;
                    if (c >= 0 && c < gp.maxWorldCol && r >= 0 && r < gp.maxWorldRow) {
                        out.add(new int[]{c, r});
                    }
                }
            }
            return out;
        }
        int length = 1;
        if (charged && toolTier >= 2) {
            length = 5;
        } else if (charged && toolTier >= 1) {
            length = 3;
        }
        List<int[]> out = new ArrayList<>(length);
        for (int step = 1; step <= length; step++) {
            int c = baseCol + dx * step;
            int r = baseRow + dy * step;
            if (c >= 0 && c < gp.maxWorldCol && r >= 0 && r < gp.maxWorldRow) {
                out.add(new int[]{c, r});
            }
        }
        return out;
    }

    /** Returns true if a tile can be tilled (outdoor maps 0 or 2, walkable, and no solid node on it). */
    public boolean isTileFarmable(int mapId, int col, int row) {
        if (mapId != 0 && mapId != 2) return false;
        if (col < 0 || col >= gp.maxWorldCol || row < 0 || row >= gp.maxWorldRow) return false;
        int id = gp.tileM.mapTileNum[mapId][col][row];
        if (id < 0 || id >= gp.tileM.tile.length) return false;
        if (id >= world.WorldNodeManager.PIER_TILE_MID) return false; // cannot till wooden pier planks
        tiles.Tiles t = gp.tileM.tile[id];
        if (t == null || t.collision) return false;
        // Avoid tilling over solid world nodes
        int tile = gp.PlayerTileSize;
        java.awt.Rectangle tileRect = new java.awt.Rectangle(col * tile + 4, row * tile + 4, tile - 8, tile - 8);
        if (gp.worldNodes != null && gp.worldNodes.checkSolidCollision(gp.player, tileRect)) {
            return false;
        }
        if (gp.placeables != null && gp.placeables.getAt(mapId, col, row) != null) {
            return false;
        }
        if (getGiantCropAt(mapId, col, row) != null) {
            return false;
        }
        return true;
    }

    /**
     * Returns true if the target tile is a water/refill tile (collision tile adjacent to playable pond/stream,
     * OR explicit refill well/pond zone on maps 0 and 2).
     */
    public boolean isWaterRefillTile(int mapId, int col, int row) {
        if (col < 0 || col >= gp.maxWorldCol || row < 0 || row >= gp.maxWorldRow) return false;
        int id = gp.tileM.mapTileNum[mapId][col][row];
        if (id < 0 || id >= gp.tileM.tile.length) return false;
        if (id >= world.WorldNodeManager.PIER_TILE_MID) return false; // pier planks are walkable wood, not water
        // Real open sea tiles on Map 0 (water1..4 = 1..4, lily1 = 78), lake water on Map 2 (3129..3140), winter water on Map 7 (301)
        if (mapId == 0 && (id == 1 || id == 2 || id == 3 || id == 4 || id == 78)) return true;
        if (mapId == 2 && id >= 3129 && id <= 3140) return true;
        if (mapId == 7 && id == 301) return true;
        tiles.Tiles t = gp.tileM.tile[id];
        // Water tiles on Map 0/2 are solid tiles; allow refilling at any solid water-border tile or designated pond/well.
        if (mapId == 0 && col >= 12 && col <= 19 && row >= 35 && row <= 44) return true;
        if (t != null && t.collision && (id == 18 || id == 19 || id == 20 || id == 21 || id == 22 || id == 23
                || id == 24 || id == 25 || id == 26 || id == 27 || id == 28 || id == 29 || id == 30 || id == 31)) {
            return true;
        }
        // Also provide a dedicated accessible town water well/trough at Map 0 (19, 22) and Map 2 (11, 43)
        if (mapId == 0 && col == 19 && row == 22) return true;
        if (mapId == 2 && col == 11 && row == 43) return true;
        return false;
    }

    /** Tills 1 or more tiles ahead of the player. Returns number of newly tilled tiles. */
    public int tillWithHoe(Player player, Entity hoe, boolean charged) {
        if (hoe == null || hoe.type != hoe.type_hoe) return 0;
        List<int[]> targets = computeTargetTiles(player, hoe.toolTier, charged);
        int tilled = 0;
        for (int[] cr : targets) {
            int c = cr[0], r = cr[1];
            HoeDirtPlot existing = getPlot(gp.currentMap, c, r);
            if (existing != null) {
                if (existing.withered) {
                    existing.cropId = null;
                    existing.withered = false;
                    existing.daysGrown = 0;
                    existing.fullyGrown = false;
                    if (gp.lifeVfx != null) {
                        gp.lifeVfx.spawnSoilTill(c, r, tilled * 2);
                    }
                    tilled++;
                }
                continue;
            }
            if (isTileFarmable(gp.currentMap, c, r)) {
                HoeDirtPlot plot = new HoeDirtPlot(gp.currentMap, c, r);
                if (gp.calendarWeather.isRainy()) {
                    plot.water();
                }
                plots.put(plot.key(), plot);
                if (gp.lifeVfx != null) {
                    gp.lifeVfx.spawnSoilTill(c, r, tilled * 2);
                }
                tilled++;
            }
        }
        if (tilled > 0) {
            gp.ui.addMessage(tilled > 1 ? "Tilled " + tilled + " soil plots!" : "Tilled soil!", new Color(218, 178, 122));
        }
        return tilled;
    }

    /**
     * Uses the WateringCan ahead of the player: refills at water tiles, or waters 1..N tilled plots.
     * Returns >0 if watered plots, -1 if refilled, 0 if nothing happened / empty.
     */
    public int useWateringCan(Player player, objWateringCan can, boolean charged) {
        if (can == null) return 0;
        List<int[]> targets = computeTargetTiles(player, can.toolTier, charged);
        // Check refill first
        for (int[] cr : targets) {
            if (isWaterRefillTile(gp.currentMap, cr[0], cr[1])) {
                can.refill();
                if (gp.lifeVfx != null) {
                    gp.lifeVfx.spawnWaterRefill(cr[0], cr[1]);
                }
                gp.ui.addMessage("Refilled " + can.name + " (" + can.waterLeft + "/" + can.waterCanMax + ")!",
                        new Color(118, 212, 255));
                return -1;
            }
        }
        if (can.waterLeft <= 0) {
            gp.ui.addMessage(can.name + " is empty! Refill at water or the farm trough.", new Color(255, 168, 92));
            return 0;
        }
        int watered = 0;
        for (int[] cr : targets) {
            if (can.waterLeft <= 0) break;
            if (gp.currentMap == 0 && cr[0] == ranch.RanchManager.PET_BOWL_COL
                    && cr[1] == ranch.RanchManager.PET_BOWL_ROW && gp.ranch != null) {
                if (gp.ranch.fillPetBowl(player)) {
                    can.consumeWater(1);
                    if (gp.lifeVfx != null) {
                        gp.lifeVfx.spawnWaterSplash(cr[0], cr[1], 0);
                    }
                    watered++;
                }
                continue;
            }
            HoeDirtPlot plot = getPlot(gp.currentMap, cr[0], cr[1]);
            if (plot != null) {
                plot.water();
                can.consumeWater(1);
                if (gp.lifeVfx != null) {
                    gp.lifeVfx.spawnWaterSplash(cr[0], cr[1], watered * 2);
                }
                watered++;
            }
        }
        if (watered > 0) {
            if (gp.lifeVfx != null) {
                gp.lifeVfx.spawnWaterPour(player.direction, player.worldx, player.worldy);
            }
            gp.ui.addMessage(watered > 1 ? "Watered " + watered + " plots! (" + can.waterLeft + " left)"
                    : "Watered plot! (" + can.waterLeft + "/" + can.waterCanMax + ")", new Color(128, 214, 255));
        }
        return watered;
    }

    /** Attempts to plant a seed from the hotbar onto the tilled tile in front of (or under) the player. */
    public boolean plantSeed(Player player, Entity seedItem) {
        if (seedItem == null || seedItem.type != seedItem.type_seed) return false;
        HoeDirtPlot plot = findTargetPlot(player);
        if (plot == null) {
            gp.ui.addMessage("Till soil with your Hoe before planting seeds!", new Color(255, 204, 110));
            return false;
        }
        if (plot.hasCrop()) {
            gp.ui.addMessage("A crop is already planted here.", new Color(210, 210, 210));
            return false;
        }
        CropDefinition def = CropDefinition.get(seedItem.cropId);
        if (def == null) return false;
        boolean greenhouse = gp.restoration != null && gp.restoration.isGreenhouseRestored();
        if (!greenhouse && !def.isInSeason(gp.calendarWeather.season)) {
            gp.ui.addMessage(def.displayName + " does not grow in " + gp.calendarWeather.getSeasonName() + "!",
                    new Color(255, 146, 112));
            return false;
        }
        if (plot.plant(seedItem.cropId, gp.calendarWeather.season, greenhouse)) {
            if (gp.professions != null && gp.professions.has("agriculturist") && plot.requiredDays > 1) {
                int cut = Math.max(1, (int) Math.floor(plot.requiredDays * 0.10));
                plot.requiredDays = Math.max(1, plot.requiredDays - cut);
            }
            if (gp.lifeVfx != null) {
                gp.lifeVfx.spawnSeedPlant(player.worldx, player.worldy, plot.col, plot.row);
            }
            gp.ui.addMessage("Planted " + def.displayName + " (" + plot.requiredDays + " watered days)!",
                    new Color(165, 248, 145));
            return true;
        }
        return false;
    }

    /** Applies fertilizer from the hotbar onto the target tilled plot. */
    public boolean applyFertilizer(Player player, Entity fertItem) {
        if (fertItem == null || fertItem.type != fertItem.type_fertilizer) return false;
        HoeDirtPlot plot = findTargetPlot(player);
        if (plot == null) {
            gp.ui.addMessage("Till soil first before applying " + fertItem.name + ".", new Color(255, 204, 110));
            return false;
        }
        if (plot.applyFertilizer(fertItem.fertilizerKind)) {
            if (gp.lifeVfx != null) {
                gp.lifeVfx.spawnFertilizerSprinkle(plot.col, plot.row, fertItem.fertilizerKind);
            }
            gp.ui.addMessage("Applied " + fertItem.name + "!", new Color(246, 218, 114));
            return true;
        }
        gp.ui.addMessage("This plot already has fertilizer.", new Color(210, 210, 210));
        return false;
    }

    /** Attempts to harvest a ripe crop in front of or under the player. */
    public boolean harvestAtPlayer(Player player) {
        HoeDirtPlot plot = findTargetPlot(player);
        if (plot != null && plot.isReadyForHarvest()) {
            return plot.harvest(gp, player, gp.dayNumber) != null;
        }
        return false;
    }

    private HoeDirtPlot findTargetPlot(Player player) {
        List<int[]> ahead = computeTargetTiles(player, 0, false);
        if (!ahead.isEmpty()) {
            HoeDirtPlot p = getPlot(gp.currentMap, ahead.get(0)[0], ahead.get(0)[1]);
            if (p != null) return p;
        }
        int tile = gp.PlayerTileSize;
        int curCol = (int) Math.floor((player.worldx + player.solidArea.x + player.solidArea.width / 2.0) / tile);
        int curRow = (int) Math.floor((player.worldy + player.solidArea.y + player.solidArea.height / 2.0) / tile);
        return getPlot(gp.currentMap, curCol, curRow);
    }

    /** Called by Gamepanel.advanceDay() after calendar/weather advances to the new morning. */
    public void onNewDay(int newSeason, boolean isRainyNextMorning, int dayNumber) {
        boolean greenhouse = gp.restoration != null && gp.restoration.isGreenhouseRestored();
        // 1. Check for 3x3 Giant Crop merges BEFORE overnight dry-out resets the watered flag!
        checkGiantCropMerges(dayNumber, false);

        // 2. Advance all individual tilled plots (growth, regrow, seasonal wither, rain/moisture)
        for (HoeDirtPlot plot : plots.values()) {
            plot.onNewDay(newSeason, isRainyNextMorning, dayNumber, greenhouse);
        }

        // 3. Stardew-authentic Real Crow Raids (ONLY when >= 16 planted crops exist on a farm map!)
        runRealCrowRaids(dayNumber, false);
    }

    /**
     * Scans all 3x3 patches of watered, fully-grown Giant-eligible crops (Cauliflower, Golden Melon, Pumpkin).
     * Base 1% daily merge chance (+3% at Farming Lv 8+), or guaranteed when forceForTest is true.
     */
    public int checkGiantCropMerges(int dayNumber, boolean forceForTest) {
        int formed = 0;
        int farmLv = gp.player != null && gp.player.skills != null
                ? gp.player.skills.getLevel(systems.SkillSystem.FARMING) : 0;
        int threshold = farmLv >= 8 ? 4 : 1; // out of 100
        if (gp.luck != null && gp.luck.getDailyLuck() > 0.0) {
            threshold += (int) Math.round(gp.luck.getDailyLuck() * 50.0);
        }
        List<HoeDirtPlot> snapshot = new ArrayList<>(plots.values());
        for (HoeDirtPlot tl : snapshot) {
            if (!tl.hasCrop() || tl.withered || !tl.fullyGrown || !tl.watered) continue;
            CropDefinition def = CropDefinition.get(tl.cropId);
            if (def == null || !def.canBecomeGiant) continue;
            if (getGiantCropAt(tl.mapId, tl.col, tl.row) != null) continue;

            boolean allNineValid = true;
            for (int dr = 0; dr < 3 && allNineValid; dr++) {
                for (int dc = 0; dc < 3; dc++) {
                    HoeDirtPlot p = getPlot(tl.mapId, tl.col + dc, tl.row + dr);
                    if (p == null || !tl.cropId.equals(p.cropId) || p.withered || !p.fullyGrown
                            || !p.watered || getGiantCropAt(tl.mapId, tl.col + dc, tl.row + dr) != null) {
                        allNineValid = false;
                        break;
                    }
                }
            }
            if (!allNineValid) continue;

            int roll = Math.abs(tl.col * 73 + tl.row * 41 + dayNumber * 29 + tl.mapId * 13) % 100;
            if (forceForTest || roll < threshold) {
                for (int dr = 0; dr < 3; dr++) {
                    for (int dc = 0; dc < 3; dc++) {
                        HoeDirtPlot p = getPlot(tl.mapId, tl.col + dc, tl.row + dr);
                        if (p != null) {
                            p.cropId = null;
                            p.daysGrown = 0;
                            p.requiredDays = 0;
                            p.fullyGrown = false;
                            p.regrowCountdown = 0;
                            p.withered = false;
                        }
                    }
                }
                giantCrops.add(new GiantCrop(tl.mapId, tl.col, tl.row, def.id, 3));
                totalGiantCropsFormed++;
                formed++;
                if (gp.ui != null) {
                    gp.ui.addMessage("GIANT CROP! A massive Giant " + def.displayName + " grew overnight! Chop with an Axe!",
                            new Color(255, 226, 88));
                }
            }
        }
        return formed;
    }

    /**
     * Stardew-authentic Crow Raid check: never triggers with fewer than 16 planted crops on a map.
     * Any Scarecrow within 8.9 tiles blocks the raid and increments its crowsScared counter!
     */
    public int runRealCrowRaids(int dayNumber, boolean forceForTest) {
        lastDayCrowsAte = 0;
        lastDayCrowsScared = 0;
        for (int mapId : new int[]{0, 2}) {
            List<HoeDirtPlot> planted = new ArrayList<>();
            for (HoeDirtPlot p : plots.values()) {
                if (p.mapId == mapId && p.hasCrop() && !p.withered) {
                    planted.add(p);
                }
            }
            if (planted.size() < 16) continue;

            int groups = Math.min(4, planted.size() / 16);
            for (int g = 0; g < groups && !planted.isEmpty(); g++) {
                int roll = Math.abs(dayNumber * 53 + g * 31 + mapId * 17 + planted.size() * 7) % 100;
                if (!forceForTest && roll >= 20) continue;

                int pickIdx = Math.abs(dayNumber * 19 + g * 47 + planted.size() * 11) % planted.size();
                HoeDirtPlot victim = planted.remove(pickIdx);
                world.CampfireScarecrowNode guardian = (gp.placeables != null)
                        ? gp.placeables.findProtectingScarecrow(mapId, victim.col, victim.row) : null;
                if (guardian != null) {
                    guardian.crowsScared++;
                    lastDayCrowsScared++;
                    continue;
                }
                victim.cropId = null;
                victim.daysGrown = 0;
                victim.requiredDays = 0;
                victim.fullyGrown = false;
                victim.regrowCountdown = 0;
                victim.withered = false;
                lastDayCrowsAte++;
                int tile = gp.PlayerTileSize;
                flyingCrows.add(new FlyingCrow(mapId, victim.col * tile + tile * 0.5,
                        victim.row * tile + tile * 0.3, (g % 2 == 0) ? -2.4 : 2.4));
            }
        }
        if (lastDayCrowsAte > 0) {
            gp.playSE(Sounclass.Sounds.SFX_CROW_CAW);
            if (gp.ui != null) {
                gp.ui.addMessage("Crows ate " + lastDayCrowsAte + " unprotected crop(s)! Place a Scarecrow (8-tile guard)!",
                        new Color(255, 142, 118));
            }
        }
        return lastDayCrowsAte;
    }

    /** Axe swing handler for 3x3 Giant Crops (3 chops -> bursts into 15-21 crops + 60 Farming XP!). */
    public boolean handleGiantCropAxeSwing(Player player, Entity tool, java.awt.Rectangle attackBox) {
        if (player == null || tool == null || tool.type != tool.type_axe || attackBox == null) return false;
        int tile = gp.PlayerTileSize;
        for (int i = giantCrops.size() - 1; i >= 0; i--) {
            GiantCrop gc = giantCrops.get(i);
            if (gc.mapId != gp.currentMap) continue;
            if (!attackBox.intersects(gc.getWorldHitbox(tile))) continue;
            gc.hp--;
            gc.shakeTicks = 12;
            gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);
            if (gc.hp <= 0) {
                giantCrops.remove(i);
                CropDefinition def = CropDefinition.get(gc.cropId);
                if (def != null) {
                    int yield = 15 + Math.abs(gc.originCol * 7 + gc.originRow * 13 + gp.dayNumber) % 7; // 15..21
                    Entity drop = gp.eGenerator.getObject(def.harvestItemName);
                    if (drop != null) {
                        drop.amount = yield;
                        if (!player.canObtainItem(drop)) {
                            player.dropItem(drop);
                        }
                    }
                    player.gainSkillXp(systems.SkillSystem.FARMING, 60);
                    player.fieldJournal.recordCropHarvested();
                    gp.playSE(Sounclass.Sounds.SFX_FANFARE);
                    if (gp.lifeVfx != null) {
                        gp.lifeVfx.spawnHarvestBurst(gc.originCol + 1, gc.originRow + 1,
                                player.worldx, player.worldy, def.iconKey, 2,
                                "GIANT! +" + yield + " " + def.displayName);
                    }
                    if (gp.ui != null) {
                        gp.ui.addMessage("Harvested Giant " + def.displayName + "! +" + yield + " crops (+60 Farming XP)!",
                                new Color(255, 228, 92));
                    }
                }
            } else if (gp.ui != null) {
                gp.ui.addMessage("Chopped Giant Crop (" + gc.hp + " hit(s) left)!", new Color(255, 214, 118));
            }
            return true;
        }
        return false;
    }

    public boolean checkGiantCropCollision(java.awt.Rectangle nextBounds) {
        int tile = gp.PlayerTileSize;
        for (GiantCrop gc : giantCrops) {
            if (gc.mapId == gp.currentMap && nextBounds.intersects(gc.getWorldHitbox(tile))) {
                return true;
            }
        }
        return false;
    }

    /** Draws all tilled plots & growing crops on the active map (rendered right after tiles, before entities). */
    public void drawCurrentMap(Graphics2D g2) {
        int tile = gp.PlayerTileSize;
        // Draw farm water trough marker on Map 0 (19, 22) and Map 2 (11, 43) so players immediately see where to refill!
        if (gp.currentMap == 0) {
            drawWaterTrough(g2, 19, 22, tile);
        } else if (gp.currentMap == 2) {
            drawWaterTrough(g2, 11, 43, tile);
        }

        for (HoeDirtPlot plot : plots.values()) {
            if (plot.mapId != gp.currentMap) continue;
            double sx = worldToScreenX(plot.col * tile);
            double sy = worldToScreenY(plot.row * tile);
            if (sx + tile < 0 || sx > gp.screenWidth || sy + tile < 0 || sy > gp.screenHeight) {
                continue;
            }
            int mask = 0;
            if (getPlot(plot.mapId, plot.col, plot.row - 1) != null) mask |= 1; // North
            if (getPlot(plot.mapId, plot.col + 1, plot.row) != null) mask |= 2; // East
            if (getPlot(plot.mapId, plot.col, plot.row + 1) != null) mask |= 4; // South
            if (getPlot(plot.mapId, plot.col - 1, plot.row) != null) mask |= 8; // West
            plot.draw(g2, (int) Math.round(sx), (int) Math.round(sy), tile, mask, gp.frameCount);
        }

        // Draw 3x3 Giant Crops natively at 144x144 over their 9-tile bed!
        for (GiantCrop gc : giantCrops) {
            if (gc.mapId != gp.currentMap) continue;
            CropDefinition def = CropDefinition.get(gc.cropId);
            if (def == null || def.giantSpriteKey == null) continue;
            double sx = worldToScreenX(gc.originCol * tile);
            double sy = worldToScreenY(gc.originRow * tile);
            int span = tile * 3;
            if (sx + span < 0 || sx > gp.screenWidth || sy + span < 0 || sy > gp.screenHeight) continue;
            int shake = gc.shakeTicks > 0 ? ((gc.shakeTicks % 2 == 0) ? 3 : -3) : 0;
            int gx = (int) Math.round(sx) + shake;
            int gy = (int) Math.round(sy);
            g2.drawImage(objectclass.WorldPixelSprites.get(def.giantSpriteKey, span, span), gx, gy, span, span, null);
            if (gc.hp < gc.maxHp) {
                int bw = 64;
                int bx = gx + (span - bw) / 2;
                int by = gy + 4;
                g2.setColor(new Color(20, 18, 28, 210));
                g2.fillRect(bx, by, bw, 7);
                g2.setColor(new Color(255, 214, 72));
                g2.fillRect(bx + 1, by + 1, Math.round((bw - 2) * (gc.hp / (float) gc.maxHp)), 5);
            }
        }

        // Draw morning fleeing crows after an unprotected crow raid
        for (FlyingCrow fc : flyingCrows) {
            if (fc.mapId != gp.currentMap) continue;
            int cx = (int) Math.round(worldToScreenX(fc.wx)) - tile / 2;
            int cy = (int) Math.round(worldToScreenY(fc.wy)) - tile / 2;
            String key = ((fc.ticks / 6) % 2 == 0) ? "crow_fly_1" : "crow_fly_2";
            g2.drawImage(objectclass.WorldPixelSprites.get(key, tile, tile), cx, cy, tile, tile, null);
        }
    }

    private void drawWaterTrough(Graphics2D g2, int col, int row, int tile) {
        double sx = worldToScreenX(col * tile);
        double sy = worldToScreenY(row * tile);
        if (sx + tile < 0 || sx > gp.screenWidth || sy + tile < 0 || sy > gp.screenHeight) return;
        int x = (int) Math.round(sx);
        int y = (int) Math.round(sy);
        g2.drawImage(objectclass.WorldPixelSprites.get("water_trough", tile, tile), x, y, tile, tile, null);
    }

    private double worldToScreenX(double wx) {
        if (gp.cameraFollowingPlayer || gp.cameraFocusTarget == null) {
            return wx - gp.player.worldx + gp.player.screenX;
        }
        return wx - gp.cameraFocusTarget.worldx + gp.screenWidth / 2.0 - gp.PlayerTileSize / 2.0;
    }

    private double worldToScreenY(double wy) {
        if (gp.cameraFollowingPlayer || gp.cameraFocusTarget == null) {
            return wy - gp.player.worldy + gp.player.screenY;
        }
        return wy - gp.cameraFocusTarget.worldy + gp.screenHeight / 2.0 - gp.PlayerTileSize / 2.0;
    }

    public String serializeAll() {
        StringBuilder sb = new StringBuilder();
        for (HoeDirtPlot plot : plots.values()) {
            if (sb.length() > 0) sb.append(';');
            sb.append(plot.serialize());
        }
        if (!giantCrops.isEmpty()) {
            sb.append("##GIANT##");
            for (int i = 0; i < giantCrops.size(); i++) {
                if (i > 0) sb.append(';');
                sb.append(giantCrops.get(i).serialize());
            }
        }
        return sb.toString();
    }

    public void deserializeAll(String data) {
        plots.clear();
        giantCrops.clear();
        flyingCrows.clear();
        if (data == null || data.isBlank()) return;
        String plotPart = data;
        String giantPart = null;
        int sep = data.indexOf("##GIANT##");
        if (sep >= 0) {
            plotPart = data.substring(0, sep);
            giantPart = data.substring(sep + "##GIANT##".length());
        }
        if (!plotPart.isBlank()) {
            for (String token : plotPart.split(";")) {
                HoeDirtPlot plot = HoeDirtPlot.deserialize(token);
                if (plot != null) {
                    plots.put(plot.key(), plot);
                }
            }
        }
        if (giantPart != null && !giantPart.isBlank()) {
            for (String token : giantPart.split(";")) {
                GiantCrop gc = GiantCrop.deserialize(token);
                if (gc != null) {
                    giantCrops.add(gc);
                }
            }
        }
    }
}
