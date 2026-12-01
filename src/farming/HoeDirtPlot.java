package farming;

import entity.Entity;
import entity.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import my2dgame.Gamepanel;
import systems.SkillSystem;

/**
 * Per-tile tilled soil and crop state machine modeled on StardewValley.TerrainFeatures.HoeDirt
 * & StardewValley.Crop (REA ref: ev_11723797... dry/watered, fertilizer, phaseDays, RegrowsAfterHarvest, newDay).
 */
public class HoeDirtPlot {
    public static final int FERT_NONE = 0;
    public static final int FERT_QUALITY = 1;       // Boosts Silver/Gold quality odds
    public static final int FERT_SWIFT = 2;         // -25% growth days (min -1 day)
    public static final int FERT_MOISTURE = 3;      // 50% deterministic overnight water retention

    public final int mapId;
    public final int col;
    public final int row;

    public boolean watered = false;
    public int fertilizerKind = FERT_NONE;
    public String cropId = null;
    public int daysGrown = 0;
    public int requiredDays = 0;
    public boolean fullyGrown = false;
    public int regrowCountdown = 0;
    public boolean withered = false;

    public HoeDirtPlot(int mapId, int col, int row) {
        this.mapId = mapId;
        this.col = col;
        this.row = row;
    }

    public String key() {
        return mapId + ":" + col + ":" + row;
    }

    public boolean hasCrop() {
        return cropId != null && !cropId.isEmpty();
    }

    public boolean isReadyForHarvest() {
        return hasCrop() && !withered && fullyGrown && regrowCountdown <= 0;
    }

    public boolean applyFertilizer(int kind) {
        if (kind <= FERT_NONE || kind > FERT_MOISTURE || fertilizerKind != FERT_NONE) {
            return false;
        }
        fertilizerKind = kind;
        if (hasCrop() && !fullyGrown && kind == FERT_SWIFT) {
            CropDefinition def = CropDefinition.get(cropId);
            if (def != null) {
                requiredDays = computeEffectiveGrowDays(def, fertilizerKind);
                if (daysGrown >= requiredDays) {
                    fullyGrown = true;
                }
            }
        }
        return true;
    }

    public boolean plant(String newCropId, int currentSeason) {
        return plant(newCropId, currentSeason, false);
    }

    public boolean plant(String newCropId, int currentSeason, boolean greenhouseActive) {
        if (hasCrop()) return false;
        CropDefinition def = CropDefinition.get(newCropId);
        if (def == null || (!greenhouseActive && !def.isInSeason(currentSeason))) {
            return false;
        }
        this.cropId = newCropId;
        this.daysGrown = 0;
        this.requiredDays = computeEffectiveGrowDays(def, fertilizerKind);
        this.fullyGrown = false;
        this.regrowCountdown = 0;
        this.withered = false;
        return true;
    }

    public static int computeEffectiveGrowDays(CropDefinition def, int fert) {
        int base = def.totalGrowDays();
        if (fert == FERT_SWIFT) {
            int reduction = Math.max(1, (int) Math.floor(base * 0.25));
            return Math.max(1, base - reduction);
        }
        return base;
    }

    public void water() {
        this.watered = true;
    }

    /**
     * Advances this plot by one overnight rollover:
     * - Watered crops grow 1 day (or count down regrowDays); unwatered crops stall.
     * - Out-of-season crops wither.
     * - Next morning's watered flag is auto-set if rainy, or retained deterministically with Moisture Gel.
     */
    public void onNewDay(int newSeason, boolean isRainyNextMorning, int dayNumber) {
        onNewDay(newSeason, isRainyNextMorning, dayNumber, false);
    }

    public void onNewDay(int newSeason, boolean isRainyNextMorning, int dayNumber, boolean greenhouseActive) {
        if (hasCrop() && !withered) {
            CropDefinition def = CropDefinition.get(cropId);
            if (def == null || (!greenhouseActive && !def.isInSeason(newSeason))) {
                withered = true;
            } else if (watered) {
                if (!fullyGrown) {
                    daysGrown++;
                    if (daysGrown >= requiredDays) {
                        fullyGrown = true;
                        regrowCountdown = 0;
                    }
                } else if (regrowCountdown > 0) {
                    regrowCountdown = Math.max(0, regrowCountdown - 1);
                }
            }
        }

        if (isRainyNextMorning) {
            watered = true;
        } else if (fertilizerKind == FERT_MOISTURE && watered) {
            // Deterministic 50% retention roll per tile/day
            watered = (((col * 31 + row * 17 + dayNumber) & 1) == 0);
        } else {
            watered = false;
        }
    }

    /**
     * Harvests a ripe crop into the player's inventory (leaves plot untouched if backpack is full).
     * Returns the harvested item (or null if not ready / backpack full).
     */
    public Entity harvest(Gamepanel gp, Player player, int dayNumber) {
        if (!isReadyForHarvest()) return null;
        CropDefinition def = CropDefinition.get(cropId);
        if (def == null) return null;

        int quality = rollQuality(player.skills.getLevel(SkillSystem.FARMING), fertilizerKind, col, row, dayNumber);
        String qualifiedName = def.harvestItemName + Entity.qualitySuffixFor(quality);
        Entity item = gp.eGenerator.getObject(qualifiedName);
        if (item == null) {
            item = gp.eGenerator.getObject(def.harvestItemName);
        }
        if (item == null) return null;

        int stackCount = def.harvestMinStack;
        if (def.harvestMaxStack > def.harvestMinStack) {
            boolean bonus = ((col * 13 + row * 7 + dayNumber + player.skills.getLevel(SkillSystem.FARMING)) % 3) == 0;
            if (bonus) stackCount = def.harvestMaxStack;
        }
        item.amount = stackCount;

        if (!player.canObtainItem(item)) {
            gp.ui.addMessage("Backpack is full! Harvested crop stays on the vine.", new Color(255, 175, 92));
            return null;
        }

        player.gainSkillXp(SkillSystem.FARMING, def.farmingXp);
        player.fieldJournal.recordCropHarvested();

        String harvestedCropId = this.cropId;
        if (def.regrowsAfterHarvest()) {
            regrowCountdown = def.regrowDays;
            fullyGrown = true;
        } else {
            cropId = null;
            daysGrown = 0;
            requiredDays = 0;
            fullyGrown = false;
            regrowCountdown = 0;
            withered = false;
        }

        String qty = stackCount > 1 ? " x" + stackCount : "";
        if (gp.lifeVfx != null) {
            String iconKey = (def.iconKey != null && !def.iconKey.isEmpty()) ? def.iconKey : "sunturnip";
            String qTag = quality == 2 ? " [GOLD]" : (quality == 1 ? " [SILVER]" : "");
            gp.lifeVfx.spawnHarvestBurst(col, row, player.worldx, player.worldy,
                    iconKey, quality, "+" + def.displayName + qty + qTag);
        }
        gp.ui.addMessage("Harvested " + item.name + qty + "! (+" + def.farmingXp + " Farming XP)",
                quality == 2 ? new Color(255, 224, 96) : (quality == 1 ? new Color(214, 232, 255) : new Color(165, 250, 155)));
        return item;
    }

    public static int rollQuality(int farmingLevel, int fertKind, int col, int row, int dayNumber) {
        int score = farmingLevel * 7 + (fertKind == FERT_QUALITY ? 28 : 0);
        int roll = Math.abs(col * 37 + row * 53 + dayNumber * 19 + farmingLevel * 11) % 100;
        if (roll < Math.min(45, score / 2)) {
            return 2; // Gold
        }
        if (roll < Math.min(80, score + 10)) {
            return 1; // Silver
        }
        return 0; // Normal
    }

    public int visualStage() {
        if (!hasCrop()) return -1;
        if (withered) return -2;
        if (isReadyForHarvest()) return 4;
        if (fullyGrown && regrowCountdown > 0) return 3;
        if (requiredDays <= 0) return 1;
        double ratio = daysGrown / (double) requiredDays;
        if (ratio < 0.25) return 0;
        if (ratio < 0.55) return 1;
        if (ratio < 0.85) return 2;
        return 3;
    }

    public void draw(Graphics2D g2, int sx, int sy, int tile) {
        draw(g2, sx, sy, tile, 0);
    }

    public void draw(Graphics2D g2, int sx, int sy, int tile, int neighborMask) {
        draw(g2, sx, sy, tile, neighborMask, 0L);
    }

    /**
     * Draws this plot with native 48x48 organic auto-tiling soil (4-bit neighbor mask:
     * 1=N, 2=E, 4=S, 8=W), delicate native fertilizer granules, watered moisture shimmer,
     * gentle integer-pixel crop wind-sway, and golden ripe harvest twinkle.
     */
    public void draw(Graphics2D g2, int sx, int sy, int tile, int neighborMask, long frameCount) {
        int mask = neighborMask & 0xF;
        String soilKey = (watered ? "hoe_dirt_wet_" : "hoe_dirt_dry_") + mask;
        g2.drawImage(objectclass.WorldPixelSprites.get(soilKey, tile, tile), sx, sy, tile, tile, null);

        // Periodic cool moisture shimmer glint on watered plots
        if (watered && frameCount > 0) {
            int phase = (int) Math.floorMod(frameCount + col * 29L + row * 43L, 120);
            if (phase < 24) {
                int f = 1 + (phase / 8);
                java.awt.image.BufferedImage shim = combat.CombatSpriteBank.loadLifeVfx("wet_shimmer_" + f);
                combat.CombatSpriteBank.drawCenteredNearest(g2, shim, sx + tile / 2, sy + tile / 2, 2);
            }
        }

        // Delicate native 48x48 scattered fertilizer granules (no thick black blocks)
        if (fertilizerKind != FERT_NONE) {
            String fertKey = (fertilizerKind == FERT_QUALITY) ? "fert_quality"
                    : (fertilizerKind == FERT_SWIFT) ? "fert_swift" : "fert_moisture";
            g2.drawImage(objectclass.WorldPixelSprites.get(fertKey, tile, tile), sx, sy, tile, tile, null);
        }

        if (!hasCrop()) return;
        CropDefinition def = CropDefinition.get(cropId);
        if (def == null) return;

        int stage = visualStage();
        String spriteKey;
        if (stage == -2) {
            spriteKey = "crop_withered";
        } else if (stage == 0) {
            spriteKey = "crop_seed";
        } else if (stage == 1) {
            spriteKey = "crop_sprout";
        } else if (stage == 2) {
            spriteKey = "crop_mid";
        } else if (stage == 3) {
            spriteKey = "crop_bush";
        } else {
            spriteKey = (def.ripeSpriteKey != null && !def.ripeSpriteKey.isEmpty())
                    ? def.ripeSpriteKey : "crop_ripe_sunturnip";
        }

        // Crisp 2px integer-aligned breeze sway on growing & ripe crops (zero fractional distortion)
        int swayX = 0;
        if (stage >= 2 && frameCount > 0) {
            int breeze = (int) Math.floorMod((frameCount / 22) + col * 3L + row * 5L, 8);
            if (breeze == 1 || breeze == 2) swayX = 2;
            else if (breeze == 5 || breeze == 6) swayX = -2;
        }
        g2.drawImage(objectclass.WorldPixelSprites.get(spriteKey, tile, tile), sx + swayX, sy, tile, tile, null);

        // Pulsing 16-bit golden harvest twinkle on ripe crops!
        if (stage == 4) {
            int phase = (int) Math.floorMod(frameCount + col * 19L + row * 31L, 72);
            if (phase < 32) {
                int tf = 1 + (phase / 8);
                java.awt.image.BufferedImage twinkle = combat.CombatSpriteBank.loadLifeVfx("ripe_twinkle_" + tf);
                combat.CombatSpriteBank.drawCenteredNearest(g2, twinkle, sx + tile / 2 + 8, sy + 12, 2);
            }
        }
    }

    public String serialize() {
        return mapId + "," + col + "," + row + "," + (watered ? "1" : "0") + ","
                + fertilizerKind + "," + (cropId == null ? "" : cropId) + ","
                + daysGrown + "," + requiredDays + "," + (fullyGrown ? "1" : "0") + ","
                + regrowCountdown + "," + (withered ? "1" : "0");
    }

    public static HoeDirtPlot deserialize(String token) {
        if (token == null || token.isBlank()) return null;
        String[] p = token.split(",", -1);
        if (p.length < 11) return null;
        try {
            HoeDirtPlot plot = new HoeDirtPlot(
                    Integer.parseInt(p[0].trim()),
                    Integer.parseInt(p[1].trim()),
                    Integer.parseInt(p[2].trim()));
            plot.watered = "1".equals(p[3].trim());
            plot.fertilizerKind = Integer.parseInt(p[4].trim());
            plot.cropId = p[5].trim().isEmpty() ? null : p[5].trim();
            plot.daysGrown = Integer.parseInt(p[6].trim());
            plot.requiredDays = Integer.parseInt(p[7].trim());
            plot.fullyGrown = "1".equals(p[8].trim());
            plot.regrowCountdown = Integer.parseInt(p[9].trim());
            plot.withered = "1".equals(p[10].trim());
            return plot;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
