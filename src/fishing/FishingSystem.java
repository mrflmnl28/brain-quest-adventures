package fishing;

import entity.Entity;
import entity.Player;
import java.awt.Color;
import my2dgame.Gamepanel;
import objectclass.objClayShard;
import objectclass.objCoal;
import objectclass.objCopperOre;
import objectclass.objFish;
import objectclass.objGeode;
import objectclass.objIronOre;
import systems.SkillSystem;

/**
 * Real-time Fishing Rod state machine modeled on StardewValley.Tools.FishingRod
 * (REA ref: ev_05e030c5... castingPower, clearWaterDistance, timeUntilFishingBite,
 * maxTimeToNibble, startCasting, pullFishFromWater).
 */
public class FishingSystem {
    public enum Phase { IDLE, CHARGING, WAITING_BITE, NIBBLE_ALERT, REELING }

    public static final int MAX_TIME_TO_NIBBLE_TICKS = 75; // 1.25s reaction window

    private final Gamepanel gp;
    public Phase phase = Phase.IDLE;
    public double castingPower = 0.0;
    private double chargeDirection = 1.0;

    public int bobberCol = 0;
    public int bobberRow = 0;
    public int clearWaterDistance = 1;
    public int biteWaitTicks = 0;
    public int nibbleTicksLeft = 0;
    public boolean reelHeld = false;
    public BobberBar activeBar = null;

    // Deterministic counter & summary telemetry for HUD/tests
    public int castCounter = 0;
    public String lastCatchSummary = "";
    public int lastCatchQuality = 0;
    public boolean lastCatchWasPerfect = false;
    public String lastTreasureReward = "";
    public int catchBannerTicks = 0;

    // Non-blocking 60 Hz visual animation timers (never alter phase timing or BobberBar physics)
    public static final int CAST_FLIGHT_TOTAL = 14;
    public int castFlightTicks = 0;
    public double castStartWorldX = 0;
    public double castStartWorldY = 0;
    public boolean castSplashPlayed = true;
    public int reelAnimTicks = 0;
    public int nibbleSplashTicks = 0;

    public FishingSystem(Gamepanel gp) {
        this.gp = gp;
    }

    public boolean isActive() {
        return phase != Phase.IDLE;
    }

    public void cancel() {
        phase = Phase.IDLE;
        castingPower = 0.0;
        chargeDirection = 1.0;
        biteWaitTicks = 0;
        nibbleTicksLeft = 0;
        reelHeld = false;
        activeBar = null;
        castFlightTicks = 0;
        castSplashPlayed = true;
        reelAnimTicks = 0;
        nibbleSplashTicks = 0;
        if (gp.gameState == gp.fishingState) {
            gp.gameState = gp.playState;
        }
    }

    /** Begins oscillating castingPower while the player holds Space/J with a Fishing Rod equipped. */
    public boolean beginCharge() {
        if (gp.gameState != gp.playState || phase != Phase.IDLE) return false;
        Entity held = gp.player.getActiveHotbarItem();
        if (held == null || held.type != held.type_fishingRod) return false;
        phase = Phase.CHARGING;
        castingPower = 0.05;
        chargeDirection = 1.0;
        reelHeld = true;
        gp.gameState = gp.fishingState;
        return true;
    }

    /** Releases the cast at the current castingPower; cancels cleanly if landing tile is not water. */
    public boolean releaseCast() {
        if (phase != Phase.CHARGING) return false;
        int[] landing = findCastLanding(gp.player, castingPower);
        if (landing == null) {
            cancel();
            gp.ui.addMessage("No water ahead! Walk out onto the South Pier or face a shore to cast.", new Color(255, 196, 112));
            return false;
        }
        bobberCol = landing[0];
        bobberRow = landing[1];
        clearWaterDistance = computeClearWaterDistance(gp.currentMap, bobberCol, bobberRow);

        gp.player.spendStamina(2, SkillSystem.FISHING);
        if (gp.gameState != gp.fishingState) {
            // Player passed out at 0 stamina
            cancel();
            return false;
        }

        castCounter++;
        long seed = castSeed();
        int minWait = 85;
        int span = 95;
        int rawWait = minWait + (int) Math.floorMod(seed, span);
        int rodTier = getActiveRodTier();
        double waitMult = 1.0;
        if (rodTier >= 1 && gp.player.hasEquippedBait()) {
            waitMult *= objectclass.objBaitTackle.WILD_BAIT.equals(gp.player.equippedBaitName) ? 0.40 : 0.50;
        }
        if (rodTier >= 2 && gp.player.hasActiveTackle(objectclass.objBaitTackle.SPINNER)) {
            waitMult *= 0.75;
        }
        biteWaitTicks = Math.max(20, (int) Math.round(rawWait * waitMult));
        phase = Phase.WAITING_BITE;
        reelHeld = false;
        castStartWorldX = gp.player.worldx + gp.PlayerTileSize * 0.5;
        castStartWorldY = gp.player.worldy + gp.PlayerTileSize * 0.35;
        castFlightTicks = CAST_FLIGHT_TOTAL;
        castSplashPlayed = false;
        reelAnimTicks = 0;
        nibbleSplashTicks = 0;
        gp.playSE(Sounclass.Sounds.SFX_ACTION_POP);
        return true;
    }

    public void onActionPressed() {
        reelHeld = true;
        if (phase == Phase.NIBBLE_ALERT) {
            hookFish(null, false);
        }
    }

    public void onActionReleased() {
        reelHeld = false;
        if (phase == Phase.CHARGING) {
            releaseCast();
        }
    }

    /** Hooks the biting fish and launches the 60 Hz BobberBar minigame. */
    public BobberBar hookFish(FishDefinition overrideFish, boolean forceTreasure) {
        if (phase != Phase.NIBBLE_ALERT && overrideFish == null) return null;
        long seed = castSeed() ^ 0x517CC1B727220A95L;
        boolean rainy = gp.calendarWeather != null && gp.calendarWeather.isRainy();
        String castArea = FishDefinition.areaForCast(gp.currentMap, bobberCol, bobberRow);
        FishDefinition fish = overrideFish != null
                ? overrideFish
                : FishDefinition.selectForArea(castArea, rainy, clearWaterDistance, seed);
        int rodTier = getActiveRodTier();
        boolean treasureHunter = rodTier >= 2 && gp.player.hasActiveTackle(objectclass.objBaitTackle.TREASURE_HUNTER);
        double extraBarPx = (rodTier >= 2 && gp.player.hasActiveTackle(objectclass.objBaitTackle.CORK_BOBBER)) ? 24.0 : 0.0;
        double drainMult = (rodTier >= 2 && gp.player.hasActiveTackle(objectclass.objBaitTackle.TRAP_BOBBER)) ? 0.67 : 1.0;
        int treasurePct = 25 + (treasureHunter ? 25 : 0);
        if (gp.professions != null && gp.professions.has("pirate")) {
            treasurePct *= 2;
        }
        if (gp.luck != null && gp.luck.getDailyLuck() != 0.0) {
            treasurePct += (int) Math.round(gp.luck.getDailyLuck() * 100.0);
        }
        treasurePct = Math.max(5, Math.min(85, treasurePct));
        boolean hasTreasure = forceTreasure || (Math.floorMod(seed >>> 7, 100) < treasurePct);
        int effLevel = gp.player.getEffectiveFishingLevel();
        activeBar = new BobberBar(fish, effLevel, clearWaterDistance, hasTreasure, seed,
                extraBarPx, drainMult, treasureHunter);
        phase = Phase.REELING;
        gp.gameState = gp.fishingState;
        gp.playSE(8);
        return activeBar;
    }

    /** Ticks the active fishing phase once per 60 Hz frame. */
    public void update() {
        if (catchBannerTicks > 0) {
            catchBannerTicks--;
        }
        if (phase == Phase.IDLE) return;

        switch (phase) {
            case CHARGING:
                castingPower += chargeDirection * 0.025;
                if (castingPower >= 1.0) {
                    castingPower = 1.0;
                    chargeDirection = -1.0;
                } else if (castingPower <= 0.05) {
                    castingPower = 0.05;
                    chargeDirection = 1.0;
                }
                break;

            case WAITING_BITE:
                if (castFlightTicks > 0) {
                    castFlightTicks--;
                    if (castFlightTicks == 0 && !castSplashPlayed) {
                        castSplashPlayed = true;
                        if (gp.lifeVfx != null) {
                            gp.lifeVfx.spawnCastSplash(bobberCol, bobberRow);
                        }
                    }
                }
                biteWaitTicks--;
                if (biteWaitTicks <= 0) {
                    phase = Phase.NIBBLE_ALERT;
                    nibbleTicksLeft = MAX_TIME_TO_NIBBLE_TICKS;
                    nibbleSplashTicks = 0;
                    if (!castSplashPlayed) {
                        castSplashPlayed = true;
                    }
                    if (gp.lifeVfx != null) {
                        gp.lifeVfx.spawnBiteBurst(bobberCol, bobberRow);
                    }
                    gp.playSE(14);
                }
                break;

            case NIBBLE_ALERT:
                nibbleSplashTicks++;
                if (nibbleSplashTicks % 18 == 0 && gp.lifeVfx != null) {
                    gp.lifeVfx.spawnCastSplash(bobberCol, bobberRow);
                }
                nibbleTicksLeft--;
                if (nibbleTicksLeft <= 0) {
                    // Missed nibble: lose bite cleanly without starting minigame
                    gp.ui.addMessage("Missed the bite! The fish swam away.", new Color(255, 178, 108));
                    cancel();
                }
                break;

            case REELING:
                reelAnimTicks++;
                if (activeBar == null) {
                    cancel();
                    return;
                }
                BobberBar.Outcome res = activeBar.step(reelHeld);
                if (res == BobberBar.Outcome.CAUGHT) {
                    finishCatch(activeBar);
                } else if (res == BobberBar.Outcome.ESCAPED) {
                    int rodTier = getActiveRodTier();
                    if (rodTier >= 1) gp.player.consumeEquippedBait();
                    if (rodTier >= 2) gp.player.consumeTackleDurability();
                    if (gp.lifeVfx != null) {
                        gp.lifeVfx.spawnFishEscapeSplash(bobberCol, bobberRow);
                    }
                    gp.ui.addMessage(activeBar.fish.displayName + " got away!", new Color(255, 146, 118));
                    cancel();
                }
                break;

            default:
                break;
        }
    }

    private void finishCatch(BobberBar bar) {
        int quality = bar.computeCatchQuality();
        int xp = bar.computeXpReward();
        int rodTier = getActiveRodTier();
        boolean doubleFish = rodTier >= 1 && gp.player.hasEquippedBait()
                && objectclass.objBaitTackle.WILD_BAIT.equals(gp.player.equippedBaitName)
                && (Math.floorMod(castSeed() >>> 5, 5) == 0);
        if (rodTier >= 1) gp.player.consumeEquippedBait();
        if (rodTier >= 2) gp.player.consumeTackleDurability();

        objFish caught = new objFish(gp, bar.fish, quality);
        if (doubleFish) caught.amount = 2;

        if (!gp.player.canObtainItem(caught)) {
            gp.player.dropItem(caught);
        }
        gp.player.gainSkillXp(SkillSystem.FISHING, xp);
        gp.player.fieldJournal.recordFishCaught(bar.perfectCatch, bar.treasureCaught);

        lastCatchQuality = quality;
        lastCatchWasPerfect = bar.perfectCatch;
        lastTreasureReward = "";

        StringBuilder msg = new StringBuilder();
        msg.append(bar.perfectCatch ? "PERFECT! " : "Caught ");
        msg.append(caught.name).append(doubleFish ? " x2 (Wild Bait!)" : "").append(" (+").append(xp).append(" Fishing XP)");

        if (bar.treasureCaught) {
            Entity loot = rollTreasureLoot(castSeed());
            if (loot != null) {
                lastTreasureReward = loot.name + (loot.amount > 1 ? " x" + loot.amount : "");
                if (!gp.player.canObtainItem(loot)) {
                    gp.player.dropItem(loot);
                }
                msg.append(" + Treasure: ").append(lastTreasureReward);
            }
        }

        lastCatchSummary = msg.toString();
        catchBannerTicks = 210;
        if (gp.lifeVfx != null) {
            int tile = gp.PlayerTileSize;
            double bx = (bobberCol > 0 || bobberRow > 0)
                    ? (bobberCol * tile + tile * 0.5)
                    : (gp.player.worldx + tile * 0.5);
            double by = (bobberCol > 0 || bobberRow > 0)
                    ? (bobberRow * tile + tile * 0.5)
                    : (gp.player.worldy + tile * 1.5);
            gp.lifeVfx.spawnFishCatchArc(bar.fish.iconKey, bar.fish.displayName, bar.perfectCatch,
                    bx, by, gp.player.worldx + tile * 0.5, gp.player.worldy + tile * 0.45);
        }
        gp.playSE(14);
        gp.ui.addMessage(lastCatchSummary,
                bar.perfectCatch ? new Color(255, 226, 86) : new Color(138, 234, 255));
        cancel();
    }

    private Entity rollTreasureLoot(long seed) {
        int roll = (int) Math.floorMod(seed >>> 13, 5);
        Entity loot;
        switch (roll) {
            case 0:
                loot = new objCopperOre(gp);
                loot.amount = 3;
                break;
            case 1:
                loot = new objIronOre(gp);
                loot.amount = 2;
                break;
            case 2:
                loot = new objCoal(gp);
                loot.amount = 2;
                break;
            case 3:
                loot = new objGeode(gp);
                loot.amount = 1;
                break;
            default:
                loot = new objClayShard(gp);
                loot.amount = 2;
                break;
        }
        return loot;
    }

    public int getActiveRodTier() {
        Entity held = gp.player != null ? gp.player.getActiveHotbarItem() : null;
        if (held != null && held.type == held.type_fishingRod) {
            return Math.max(0, Math.min(2, held.toolTier));
        }
        return gp.player != null ? Math.max(0, gp.player.getBestFishingRodTier()) : 0;
    }

    /** Returns {col, row} of water landing tile along player facing direction, or null if no water. */
    public int[] findCastLanding(Player player, double power) {
        if (player == null) return null;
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
        int rodBonus = getActiveRodTier(); // Bamboo 5, Fiberglass 6, Iridium 7
        int maxDist = 1 + (int) Math.round(Math.max(0.0, Math.min(1.0, power)) * (4.0 + rodBonus));
        // Prefer furthest water tile up to cast power, falling back to nearer water tiles along the line
        for (int dist = maxDist; dist >= 1; dist--) {
            int c = baseCol + dx * dist;
            int r = baseRow + dy * dist;
            if (isFishableWaterTile(gp.currentMap, c, r)) {
                return new int[]{c, r};
            }
        }
        return null;
    }

    public boolean isFishableWaterTile(int mapId, int col, int row) {
        if (col < 0 || col >= gp.maxWorldCol || row < 0 || row >= gp.maxWorldRow) return false;
        if (gp.tileM != null && gp.tileM.mapTileNum != null && gp.tileM.tile != null) {
            int tileId = gp.tileM.mapTileNum[mapId][col][row];
            if (tileId >= world.WorldNodeManager.PIER_TILE_MID) return false; // wooden pier deck
            // Real ocean & lake water tiles across maps
            if (mapId == 0 && (tileId == 1 || tileId == 2 || tileId == 3 || tileId == 4 || tileId == 78)) {
                return true;
            }
            if (mapId == 2 && tileId >= 3129 && tileId <= 3140) {
                return true;
            }
            if (mapId == 7 && tileId == 301) {
                return true;
            }
            if (mapId == 6 && isBlueWaterTile(tileId)) {
                return true;
            }
        }
        if (gp.farmManager != null && gp.farmManager.isWaterRefillTile(mapId, col, row)) {
            return true;
        }
        // Regional water pools on Forest (6), Cave (8), and Extension River (2)
        if (mapId == 2 && col >= 8 && col <= 15 && row >= 42 && row <= 46) return true;
        if (mapId == 6 && col >= 18 && col <= 26 && row >= 18 && row <= 26) return true;
        if (mapId == 8 && col >= 10 && col <= 18 && row >= 22 && row <= 28) return true;
        return false;
    }

    private boolean isBlueWaterTile(int tileId) {
        if (tileId < 0 || tileId >= gp.tileM.tile.length) return false;
        tiles.Tiles t = gp.tileM.tile[tileId];
        if (t == null || !t.collision || t.image == null) return false;
        int w = t.image.getWidth();
        int h = t.image.getHeight();
        int blueSamples = 0;
        int[][] pts = {{w / 2, h / 2}, {w / 4, h / 2}, {3 * w / 4, h / 2}, {w / 2, h / 4}};
        for (int[] p : pts) {
            int rgb = t.image.getRGB(p[0], p[1]);
            int r = (rgb >> 16) & 0xFF;
            int g = (rgb >> 8) & 0xFF;
            int b = rgb & 0xFF;
            if (b > 170 && b > r + 35 && b > g + 10) blueSamples++;
        }
        return blueSamples >= 3;
    }

    public int computeClearWaterDistance(int mapId, int col, int row) {
        int waterNeighbors = 0;
        boolean openSeaEdge = (mapId == 0 && row >= 42);
        for (int dc = -2; dc <= 2; dc++) {
            for (int dr = -2; dr <= 2; dr++) {
                if (dc == 0 && dr == 0) continue;
                int nc = col + dc;
                int nr = row + dr;
                if (openSeaEdge && (nc < 0 || nc >= gp.maxWorldCol || nr >= gp.maxWorldRow)) {
                    // Open ocean extends beyond the southern map border
                    waterNeighbors++;
                } else if (isFishableWaterTile(mapId, nc, nr)) {
                    waterNeighbors++;
                }
            }
        }
        if (waterNeighbors >= 14) return 5;
        if (waterNeighbors >= 9) return 4;
        if (waterNeighbors >= 5) return 3;
        if (waterNeighbors >= 2) return 2;
        return 1;
    }

    private long castSeed() {
        return gp.dayNumber * 100003L + gp.currentMap * 997L + bobberCol * 31L + bobberRow * 17L + castCounter * 131L;
    }
}
