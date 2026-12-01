package vfx;

import combat.CombatSpriteBank;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import mining.MineFloor;
import my2dgame.Gamepanel;
import objectclass.PixelArtIcons;

/**
 * Dedicated 60 Hz 16-bit animation & VFX manager for Farming, Fishing, Mining, and Gathering
 * across Overworld (playState / fishingState) and Mines (mineState).
 * Strictly renders native pixel-art sprites and crisp 2px integer-aligned pixel debris/lines.
 */
public class LifeSkillVfxManager {
    private final Gamepanel gp;
    private long rngState = 0x9E3779B97F4A7C15L;

    private static final Font CALLOUT_FONT_SM = new Font(Font.SANS_SERIF, Font.BOLD, 13);
    private static final Font CALLOUT_FONT_LG = new Font(Font.SANS_SERIF, Font.BOLD, 16);

    public static final class SpriteEffect {
        public final String folder;
        public final String prefix;
        public final int frames;
        public final int ticksPerFrame;
        public final double x;
        public final double y;
        public final int scale;
        public final boolean underEntities;
        public final boolean mineSpace;
        public int delayTicks;
        public int ticks;

        public SpriteEffect(String prefix, int frames, int ticksPerFrame, double x, double y,
                            int scale, boolean underEntities, boolean mineSpace, int delayTicks) {
            this("life", prefix, frames, ticksPerFrame, x, y, scale, underEntities, mineSpace, delayTicks);
        }

        public SpriteEffect(String folder, String prefix, int frames, int ticksPerFrame, double x, double y,
                            int scale, boolean underEntities, boolean mineSpace, int delayTicks) {
            this.folder = (folder == null || folder.isBlank()) ? "life" : folder;
            this.prefix = prefix;
            this.frames = Math.max(1, frames);
            this.ticksPerFrame = Math.max(1, ticksPerFrame);
            this.x = x;
            this.y = y;
            this.scale = Math.max(1, scale);
            this.underEntities = underEntities;
            this.mineSpace = mineSpace;
            this.delayTicks = Math.max(0, delayTicks);
        }

        public boolean isDone() {
            return delayTicks <= 0 && ticks >= frames * ticksPerFrame;
        }

        public int currentFrame1Based() {
            return Math.min(frames, 1 + ticks / ticksPerFrame);
        }
    }

    public static final class PixelDebris {
        public double x, y;
        public double vx, vy;
        public double gravity;
        public double floorY;
        public int sizePx; // 2 or 4 screen pixels (1 or 2 native pixels)
        public final Color fill;
        public final Color highlight;
        public final Color outline;
        public final boolean mineSpace;
        public int delayTicks;
        public int ticks;
        public final int maxTicks;

        public PixelDebris(double x, double y, double vx, double vy, double gravity, double floorY,
                           int sizePx, Color fill, Color highlight, Color outline,
                           boolean mineSpace, int delayTicks, int maxTicks) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.gravity = gravity;
            this.floorY = floorY;
            this.sizePx = sizePx;
            this.fill = fill;
            this.highlight = highlight;
            this.outline = outline;
            this.mineSpace = mineSpace;
            this.delayTicks = Math.max(0, delayTicks);
            this.maxTicks = Math.max(6, maxTicks);
        }
    }

    public static final class ArcItem {
        public final String iconKey;
        public final double startX, startY;
        public final double targetX, targetY;
        public final double arcHeight;
        public final int durationTicks;
        public final int holdTicks;
        public final boolean waterTrail;
        public final boolean goldSparkle;
        public final boolean mineSpace;
        public int ticks = 0;

        public ArcItem(String iconKey, double startX, double startY, double targetX, double targetY,
                       double arcHeight, int durationTicks, int holdTicks,
                       boolean waterTrail, boolean goldSparkle, boolean mineSpace) {
            this.iconKey = iconKey;
            this.startX = startX;
            this.startY = startY;
            this.targetX = targetX;
            this.targetY = targetY;
            this.arcHeight = arcHeight;
            this.durationTicks = Math.max(8, durationTicks);
            this.holdTicks = Math.max(0, holdTicks);
            this.waterTrail = waterTrail;
            this.goldSparkle = goldSparkle;
            this.mineSpace = mineSpace;
        }
    }

    public static final class CalloutText {
        public double x, y;
        public final String text;
        public final Color color;
        public final boolean big;
        public final boolean mineSpace;
        public int ticks = 0;
        public final int maxTicks = 42;

        public CalloutText(double x, double y, String text, Color color, boolean big, boolean mineSpace) {
            this.x = x;
            this.y = y;
            this.text = text;
            this.color = color;
            this.big = big;
            this.mineSpace = mineSpace;
        }
    }

    public final List<SpriteEffect> effects = new ArrayList<>();
    public final List<PixelDebris> debris = new ArrayList<>();
    public final List<ArcItem> arcItems = new ArrayList<>();
    public final List<CalloutText> callouts = new ArrayList<>();

    public LifeSkillVfxManager(Gamepanel gp) {
        this.gp = gp;
    }

    public void clearAll() {
        effects.clear();
        debris.clear();
        arcItems.clear();
        callouts.clear();
    }

    public void clearSpace(boolean mineSpace) {
        effects.removeIf(e -> e.mineSpace == mineSpace);
        debris.removeIf(d -> d.mineSpace == mineSpace);
        arcItems.removeIf(a -> a.mineSpace == mineSpace);
        callouts.removeIf(c -> c.mineSpace == mineSpace);
    }

    public int getActiveCount(boolean mineSpace) {
        int n = 0;
        for (SpriteEffect e : effects) if (e.mineSpace == mineSpace) n++;
        for (PixelDebris d : debris) if (d.mineSpace == mineSpace) n++;
        for (ArcItem a : arcItems) if (a.mineSpace == mineSpace) n++;
        return n;
    }

    public void spawnEffect(String prefix, int frames, int ticksPerFrame, double x, double y,
                            int scale, boolean underEntities, boolean mineSpace, int delayTicks) {
        effects.add(new SpriteEffect(prefix, frames, ticksPerFrame, x, y, scale, underEntities, mineSpace, delayTicks));
    }

    public void spawnCallout(double x, double y, String text, Color color, boolean big, boolean mineSpace) {
        double adjY = y;
        for (CalloutText c : callouts) {
            if (c.mineSpace == mineSpace && Math.abs(c.x - x) < 56 && Math.abs(c.y - adjY) < 16) {
                adjY -= 16;
            }
        }
        callouts.add(new CalloutText(x, adjY, text, color, big, mineSpace));
    }

    // =========================================================================
    // FARMING ANIMATION TRIGGERS
    // =========================================================================

    public void spawnHoeSwing(String dir, double playerWorldX, double playerWorldY) {
        String d = CombatSpriteBank.normalizeDir(dir);
        double ox = "right".equals(d) ? 28 : ("left".equals(d) ? -28 : 0);
        double oy = "down".equals(d) ? 26 : ("up".equals(d) ? -22 : 6);
        spawnEffect("hoe_swing_" + d, 3, 3, playerWorldX + 24 + ox, playerWorldY + 24 + oy, 2, false, false, 0);
    }

    public void spawnSoilTill(int col, int row, int delayTicks) {
        int tile = gp.PlayerTileSize;
        double cx = col * tile + tile * 0.5;
        double cy = row * tile + tile * 0.52;
        spawnEffect("soil_till", 5, 3, cx, cy - 4, 2, false, false, delayTicks);
        Color out = new Color(0x2B180E);
        Color fill = new Color(0x9C5E30);
        Color lgt = new Color(0xDF9F5E);
        for (int i = 0; i < 6; i++) {
            double ang = Math.toRadians(-155 + i * 26 + nextSigned() * 12);
            double spd = 1.6 + nextUnit() * 1.9;
            debris.add(new PixelDebris(
                    cx + nextSigned() * 6, cy,
                    Math.cos(ang) * spd, Math.sin(ang) * spd - 1.2,
                    0.22, cy + 10 + nextUnit() * 6,
                    (i % 2 == 0) ? 4 : 2, fill, lgt, out, false, delayTicks, 20 + i * 2));
        }
    }

    public void spawnWaterPour(String dir, double playerWorldX, double playerWorldY) {
        String d = CombatSpriteBank.normalizeDir(dir);
        // Anchor the water stream origin directly to the elevated Watering Can's rose nozzle tip
        // so the shower pours from the nozzle AND lands dead-center inside the adjacent tilled soil plot!
        //   right: can at (+28, +14), nozzle at (+56, +30) -> 18x12*2 stream (origin at 1,3) centers at (+72, +36) -> lands at (+78, +40)
        //   left:  can at (-12, +14), nozzle at (-10, +30) -> flipped stream (origin at 16,3) centers at (-24, +36) -> lands at (-30, +40)
        //   down:  can at (+12, +26), nozzle at (+24, +52) -> 20x16*2 stream (origin at 10,1) centers at (+24, +66) -> lands at (+24, +76)
        //   up:    can at (+12, +4),  nozzle at (+24, +8)  -> 20x18*2 stream (origin at 10,16) centers at (+24, -6)  -> lands at (+24, -18)
        double cx, cy;
        boolean under = false;
        switch (d) {
            case "right":
                cx = playerWorldX + 72.0;
                cy = playerWorldY + 36.0;
                break;
            case "left":
                cx = playerWorldX - 24.0;
                cy = playerWorldY + 36.0;
                break;
            case "up":
                cx = playerWorldX + 24.0;
                cy = playerWorldY - 6.0;
                under = true;
                break;
            default: // down
                cx = playerWorldX + 24.0;
                cy = playerWorldY + 66.0;
                break;
        }
        spawnEffect("water_pour_" + d, 4, 3, cx, cy, 2, under, false, 0);
    }

    public void spawnWaterSplash(int col, int row, int delayTicks) {
        int tile = gp.PlayerTileSize;
        double cx = col * tile + tile * 0.5;
        double cy = row * tile + tile * 0.55;
        spawnEffect("water_splash", 5, 3, cx, cy - 4, 2, false, false, delayTicks);
        Color out = new Color(0x14355C);
        Color fill = new Color(0x54C0F2);
        Color lgt = new Color(0xE8FAFF);
        for (int i = 0; i < 5; i++) {
            double ang = Math.toRadians(-150 + i * 30 + nextSigned() * 10);
            double spd = 1.3 + nextUnit() * 1.6;
            debris.add(new PixelDebris(
                    cx + nextSigned() * 6, cy - 2,
                    Math.cos(ang) * spd, Math.sin(ang) * spd - 0.8,
                    0.18, cy + 8,
                    2, fill, lgt, out, false, delayTicks, 18 + i * 2));
        }
    }

    public void spawnWaterRefill(int col, int row) {
        int tile = gp.PlayerTileSize;
        double cx = col * tile + tile * 0.5;
        double cy = row * tile + tile * 0.5;
        spawnEffect("water_refill", 4, 4, cx, cy - 4, 2, false, false, 0);
        spawnCallout(cx, cy - 22, "FULL!", new Color(138, 232, 255), true, false);
        Color out = new Color(0x14355C);
        Color fill = new Color(0x6ED4FF);
        Color lgt = new Color(0xF5FEFF);
        for (int i = 0; i < 8; i++) {
            double ang = Math.toRadians(-160 + i * 20);
            double spd = 1.8 + nextUnit() * 1.8;
            debris.add(new PixelDebris(cx, cy, Math.cos(ang) * spd, Math.sin(ang) * spd - 1.2,
                    0.18, cy + 10, (i % 3 == 0) ? 4 : 2, fill, lgt, out, false, 0, 22));
        }
    }

    public void spawnSeedPlant(double playerWorldX, double playerWorldY, int col, int row) {
        int tile = gp.PlayerTileSize;
        double cx = col * tile + tile * 0.5;
        double cy = row * tile + tile * 0.55;
        spawnEffect("seed_plant", 4, 4, cx, cy - 4, 2, false, false, 4);
        // Parabolic tossed golden seeds flying from player hands into soil
        Color out = new Color(0x3B230C);
        Color fill = new Color(0xE8B84B);
        Color lgt = new Color(0xFFF3B0);
        double sx = playerWorldX + 24;
        double sy = playerWorldY + 18;
        for (int i = 0; i < 4; i++) {
            double vx = (cx - sx) / 10.0 + nextSigned() * 0.7;
            double vy = (cy - sy) / 10.0 - 2.4 - nextUnit() * 0.8;
            debris.add(new PixelDebris(sx, sy, vx, vy, 0.34, cy + 4, 2, fill, lgt, out, false, i, 14));
        }
    }

    public void spawnFertilizerSprinkle(int col, int row, int fertKind) {
        int tile = gp.PlayerTileSize;
        double cx = col * tile + tile * 0.5;
        double cy = row * tile + tile * 0.52;
        spawnEffect("fert_sprinkle", 4, 4, cx, cy - 6, 2, false, false, 0);
        Color fill = (fertKind == 1) ? new Color(0xFFD24A)
                : ((fertKind == 2) ? new Color(0x6CE88B) : new Color(0x6AD4FF));
        Color lgt = new Color(0xFFFCE6);
        Color out = new Color(0x2B1E10);
        for (int i = 0; i < 7; i++) {
            double vx = nextSigned() * 1.4;
            double vy = -1.6 - nextUnit() * 1.4;
            debris.add(new PixelDebris(cx + nextSigned() * 8, cy - 10, vx, vy, 0.14, cy + 8, 2, fill, lgt, out, false, i / 2, 22));
        }
    }

    public void spawnHarvestBurst(int col, int row, double playerWorldX, double playerWorldY,
                                  String iconKey, int quality, String label) {
        int tile = gp.PlayerTileSize;
        double cx = col * tile + tile * 0.5;
        double cy = row * tile + tile * 0.5;
        spawnEffect("harvest_pop", 5, 3, cx, cy - 4, 2, false, false, 0);
        if (iconKey != null && !iconKey.isBlank()) {
            arcItems.add(new ArcItem(iconKey, cx, cy - 4, playerWorldX + 24, playerWorldY + 12,
                    34.0, 18, 6, false, quality >= 1, false));
        }
        Color textCol = quality == 2 ? new Color(255, 224, 88)
                : (quality == 1 ? new Color(212, 236, 255) : new Color(168, 250, 152));
        if (label != null && !label.isBlank()) {
            spawnCallout(cx, cy - 18, label, textCol, quality >= 2, false);
        }
        Color leafOut = new Color(0x16381A);
        Color leafMid = new Color(0x68D65A);
        Color leafLgt = new Color(0xD4FF9C);
        for (int i = 0; i < 6; i++) {
            double ang = i * (Math.PI * 2.0 / 6.0);
            debris.add(new PixelDebris(cx, cy - 4, Math.cos(ang) * 1.9, Math.sin(ang) * 1.6 - 1.2,
                    0.12, cy + 12, 4, leafMid, leafLgt, leafOut, false, 0, 22));
        }
    }

    // =========================================================================
    // FISHING ANIMATION TRIGGERS
    // =========================================================================

    public void spawnCastSplash(int col, int row) {
        int tile = gp.PlayerTileSize;
        double cx = col * tile + tile * 0.5;
        double cy = row * tile + tile * 0.5;
        spawnEffect("cast_splash", 5, 3, cx, cy - 4, 2, false, false, 0);
        Color out = new Color(0x14355C);
        Color mid = new Color(0x54C0F2);
        Color wht = new Color(0xF4FDFF);
        for (int i = 0; i < 7; i++) {
            double ang = Math.toRadians(-160 + i * 23);
            double spd = 1.6 + nextUnit() * 1.8;
            debris.add(new PixelDebris(cx, cy, Math.cos(ang) * spd, Math.sin(ang) * spd - 1.2,
                    0.20, cy + 8, 2, mid, wht, out, false, 0, 20));
        }
    }

    public void spawnBiteBurst(int col, int row) {
        int tile = gp.PlayerTileSize;
        double cx = col * tile + tile * 0.5;
        double cy = row * tile + tile * 0.5;
        spawnEffect("bite_splash", 4, 4, cx, cy - 6, 2, false, false, 0);
        if (gp.fighterCombat != null) {
            gp.fighterCombat.vfx.triggerShake(4, 2);
        }
        Color out = new Color(0x14355C);
        Color mid = new Color(0x6ED4FF);
        Color wht = new Color(0xFFFFFF);
        for (int i = 0; i < 10; i++) {
            double ang = Math.toRadians(-165 + i * 16.5);
            double spd = 2.0 + nextUnit() * 2.2;
            debris.add(new PixelDebris(cx, cy, Math.cos(ang) * spd, Math.sin(ang) * spd - 1.6,
                    0.22, cy + 10, (i % 3 == 0) ? 4 : 2, mid, wht, out, false, 0, 22));
        }
    }

    public void spawnFishCatchArc(String fishIconKey, String fishName, boolean perfect,
                                  double startX, double startY, double targetX, double targetY) {
        spawnEffect("catch_burst", 5, 3, startX, startY - 6, 2, false, false, 0);
        if (fishIconKey != null && !fishIconKey.isBlank()) {
            arcItems.add(new ArcItem(fishIconKey, startX, startY, targetX, targetY - 22,
                    74.0, 26, 24, true, perfect, false));
        }
        if (perfect) {
            spawnEffect("harvest_pop", 5, 4, targetX, targetY - 18, 2, false, false, 24);
        }
        spawnCallout(targetX, targetY - 34,
                perfect ? ("PERFECT! " + fishName) : ("CAUGHT " + fishName + "!"),
                perfect ? new Color(255, 228, 86) : new Color(138, 236, 255), true, false);
        Color out = new Color(0x14355C);
        Color mid = new Color(0x54C0F2);
        Color wht = new Color(0xFFFFFF);
        for (int i = 0; i < 12; i++) {
            double ang = Math.toRadians(-165 + i * 13.5);
            double spd = 2.0 + nextUnit() * 2.5;
            debris.add(new PixelDebris(startX, startY, Math.cos(ang) * spd, Math.sin(ang) * spd - 2.0,
                    0.20, startY + 12, (i % 3 == 0) ? 4 : 2, mid, wht, out, false, 0, 26));
        }
    }

    public void spawnFishEscapeSplash(int col, int row) {
        int tile = gp.PlayerTileSize;
        double cx = col * tile + tile * 0.5;
        double cy = row * tile + tile * 0.5;
        spawnEffect("cast_splash", 5, 3, cx, cy - 4, 2, false, false, 0);
        spawnCallout(cx, cy - 22, "ESCAPED!", new Color(255, 148, 122), false, false);
    }

    // =========================================================================
    // MINING & GATHERING ANIMATION TRIGGERS
    // =========================================================================

    public void spawnPickCleave(String dir, double actorX, double actorY, boolean mineSpace) {
        String d = CombatSpriteBank.normalizeDir(dir);
        double ox = "right".equals(d) ? 28 : ("left".equals(d) ? -28 : 0);
        double oy = "down".equals(d) ? 26 : ("up".equals(d) ? -22 : 6);
        spawnEffect("pick_cleave_" + d, 3, 3, actorX + 24 + ox, actorY + 24 + oy, 2, false, mineSpace, 0);
    }

    public void spawnAxeCleave(String dir, double actorX, double actorY) {
        String d = CombatSpriteBank.normalizeDir(dir);
        double ox = "right".equals(d) ? 28 : ("left".equals(d) ? -28 : 0);
        double oy = "down".equals(d) ? 26 : ("up".equals(d) ? -22 : 6);
        spawnEffect("axe_cleave_" + d, 3, 3, actorX + 24 + ox, actorY + 24 + oy, 2, false, false, 0);
    }

    public void spawnMineRockHit(MineFloor.MineRock rock, boolean clank, int stratum) {
        if (rock == null) return;
        double cx = rock.col * 48.0 + 24.0;
        double cy = rock.row * 48.0 + 24.0;
        if (clank) {
            spawnEffect("clank_spark", 4, 3, cx, cy - 4, 2, false, true, 0);
            spawnCallout(cx, cy - 18, "CLANK!", new Color(180, 224, 255), true, true);
            if (gp.fighterCombat != null) gp.fighterCombat.vfx.triggerShake(3, 2);
            spawnMaterialShards(cx, cy, true, new Color(0x8CD4FF), new Color(0xFFFFFF), new Color(0x162442), 6);
            return;
        }
        if (rock.kind == MineFloor.RockKind.SUPPLY_CRATE) {
            spawnEffect("wood_chip", 4, 3, cx, cy - 2, 2, false, true, 0);
            spawnMaterialShards(cx, cy, true, new Color(0xBF783B), new Color(0xF2C27A), new Color(0x2B160C), 5);
        } else {
            spawnEffect("mine_spark", 4, 3, cx, cy - 4, 2, false, true, 0);
            Color[] pal = rockShardColors(rock.kind, stratum);
            spawnMaterialShards(cx, cy, true, pal[0], pal[1], pal[2], 6);
        }
        if (gp.fighterCombat != null) gp.fighterCombat.vfx.triggerShake(3, 2);
    }

    public void spawnMineRockBreak(MineFloor.MineRock rock, int stratum) {
        if (rock == null) return;
        double cx = rock.col * 48.0 + 24.0;
        double cy = rock.row * 48.0 + 24.0;
        if (rock.kind == MineFloor.RockKind.SUPPLY_CRATE) {
            spawnEffect("crate_splinter", 4, 3, cx, cy - 2, 2, false, true, 0);
            spawnMaterialShards(cx, cy, true, new Color(0xBF783B), new Color(0xF5CA82), new Color(0x2B160C), 10);
        } else {
            spawnEffect("rock_shatter", 5, 3, cx, cy - 2, 2, false, true, 0);
            Color[] pal = rockShardColors(rock.kind, stratum);
            // Stone dust chunks + gleaming ore/gem shards!
            spawnMaterialShards(cx, cy, true, new Color(0x888699), new Color(0xD4D4E4), new Color(0x1F1A26), 6);
            spawnMaterialShards(cx, cy, true, pal[0], pal[1], pal[2], 8);
        }
        if (gp.fighterCombat != null) gp.fighterCombat.vfx.triggerShake(5, 3);
    }

    public void spawnLadderReveal(int col, int row) {
        double cx = col * 48.0 + 24.0;
        double cy = row * 48.0 + 18.0;
        spawnEffect("ladder_reveal", 5, 4, cx, cy - 8, 2, false, true, 0);
        spawnCallout(cx, cy - 24, "LADDER!", new Color(255, 228, 92), true, true);
        spawnMaterialShards(cx, cy + 6, true, new Color(0xFFD64F), new Color(0xFFFCE6), new Color(0x4A2B0A), 8);
    }

    public void spawnMilestoneChestBurst(int col, int row, String rewardName) {
        double cx = col * 48.0 + 24.0;
        double cy = row * 48.0 + 18.0;
        spawnEffect("harvest_pop", 5, 4, cx, cy - 6, 2, false, true, 0);
        spawnCallout(cx, cy - 24, rewardName != null ? rewardName : "TREASURE!", new Color(255, 224, 86), true, true);
        spawnMaterialShards(cx, cy, true, new Color(0xFFD24A), new Color(0xFFFCE6), new Color(0x45280A), 10);
    }

    public void spawnOverworldClumpHit(double worldX, double worldY, boolean isStump, boolean clank) {
        double cx = worldX + 48.0;
        double cy = worldY + 48.0;
        if (clank) {
            spawnEffect("clank_spark", 4, 3, cx, cy - 6, 2, false, false, 0);
            spawnCallout(cx, cy - 28, "CLANK!", new Color(180, 224, 255), true, false);
            if (gp.fighterCombat != null) gp.fighterCombat.vfx.triggerShake(3, 2);
            return;
        }
        if (isStump) {
            spawnEffect("wood_chip", 4, 3, cx, cy - 4, 2, false, false, 0);
            spawnMaterialShards(cx, cy, false, new Color(0xB87338), new Color(0xF2C27A), new Color(0x2B160C), 6);
        } else {
            spawnEffect("mine_spark", 4, 3, cx, cy - 6, 2, false, false, 0);
            spawnMaterialShards(cx, cy, false, new Color(0x888A9E), new Color(0xDCE0EE), new Color(0x1E1A26), 7);
        }
        if (gp.fighterCombat != null) gp.fighterCombat.vfx.triggerShake(3, 2);
    }

    public void spawnOverworldClumpBreak(double worldX, double worldY, boolean isStump) {
        double cx = worldX + 48.0;
        double cy = worldY + 48.0;
        if (isStump) {
            spawnEffect("crate_splinter", 4, 3, cx, cy - 4, 2, false, false, 0);
            spawnMaterialShards(cx, cy, false, new Color(0xB87338), new Color(0xF5CA82), new Color(0x2B160C), 12);
        } else {
            spawnEffect("rock_shatter", 5, 3, cx, cy - 4, 2, false, false, 0);
            spawnMaterialShards(cx, cy, false, new Color(0x888A9E), new Color(0xE8ECF8), new Color(0x1E1A26), 14);
        }
        if (gp.fighterCombat != null) gp.fighterCombat.vfx.triggerShake(5, 3);
    }

    public void spawnTreeChopHit(double worldX, double worldY, boolean winter) {
        spawnEffect("wood_chip", 4, 3, worldX, worldY - 4, 2, false, false, 0);
        Color leaf = winter ? new Color(0xBFE8FA) : new Color(0x52B84A);
        Color leafL = winter ? new Color(0xFFFFFF) : new Color(0xAEF786);
        spawnMaterialShards(worldX, worldY - 12, false, leaf, leafL, new Color(0x16361A), 4);
    }

    public void spawnTreeFellBurst(double worldX, double worldY, int fallDir, boolean winter) {
        spawnEffect("crate_splinter", 4, 3, worldX + fallDir * 16, worldY, 2, false, false, 0);
        Color leaf = winter ? new Color(0xC6ECFC) : new Color(0x47AD42);
        Color leafL = winter ? new Color(0xFFFFFF) : new Color(0xB2FA82);
        spawnMaterialShards(worldX + fallDir * 24, worldY - 8, false, leaf, leafL, new Color(0x18381E), 10);
        if (gp.fighterCombat != null) gp.fighterCombat.vfx.triggerShake(4, 2);
    }

    // =========================================================================
    // BOMB & PASSIVE RING VFX TRIGGERS
    // =========================================================================

    public void spawnFuseSpark(double cx, double cy, boolean mineSpace) {
        Color fill = (nextUnit() < 0.5) ? new Color(0xFFDF5E) : new Color(0xFF7A2B);
        Color lgt = new Color(0xFFFDE6);
        Color out = new Color(0x2B1418);
        for (int i = 0; i < 2; i++) {
            double ang = Math.toRadians(-145 + nextUnit() * 110);
            double spd = 1.2 + nextUnit() * 1.4;
            debris.add(new PixelDebris(
                    cx + nextSigned() * 3, cy + nextSigned() * 2,
                    Math.cos(ang) * spd, Math.sin(ang) * spd - 0.8,
                    0.16, cy + 20, 2, fill, lgt, out, mineSpace, 0, 12));
        }
    }

    public void spawnBombDebris(double cx, double cy, int tier, boolean mineSpace) {
        int embers = 8 + tier * 5;
        int rocks = 6 + tier * 4;
        for (int i = 0; i < embers; i++) {
            double ang = i * (Math.PI * 2.0 / embers) + nextSigned() * 0.25;
            double spd = 2.6 + nextUnit() * (2.6 + tier * 1.1);
            Color fill = (i % 2 == 0) ? new Color(0xFF9632) : new Color(0xFFDF5E);
            debris.add(new PixelDebris(
                    cx + nextSigned() * 8, cy + nextSigned() * 6,
                    Math.cos(ang) * spd, Math.sin(ang) * spd - 1.6,
                    0.18, cy + 22 + nextUnit() * 18,
                    (i % 3 == 0) ? 4 : 2, fill, new Color(0xFFFDE6), new Color(0x2B1418),
                    mineSpace, 0, 20 + (i % 5) * 3));
        }
        for (int i = 0; i < rocks; i++) {
            double ang = i * (Math.PI * 2.0 / rocks) + nextSigned() * 0.3;
            double spd = 2.0 + nextUnit() * (2.2 + tier * 0.9);
            debris.add(new PixelDebris(
                    cx + nextSigned() * 10, cy + nextSigned() * 8,
                    Math.cos(ang) * spd, Math.sin(ang) * spd - 2.2,
                    0.26, cy + 20 + nextUnit() * 16,
                    4, new Color(0x706982), new Color(0xB8B4C8), new Color(0x1C1626),
                    mineSpace, 0, 24 + (i % 4) * 3));
        }
    }

    public void spawnVampireSiphon(double cx, double cy, boolean mineSpace) {
        effects.add(new SpriteEffect("bombs", "vampire_siphon", 4, 3, cx, cy, 2, false, mineSpace, 0));
        spawnCallout(cx, cy - 22, "+1 HP", new Color(255, 118, 148), false, mineSpace);
    }

    public void spawnSavageGust(double cx, double cy, boolean mineSpace) {
        effects.add(new SpriteEffect("bombs", "savage_gust", 4, 3, cx, cy + 12, 2, false, mineSpace, 0));
        spawnCallout(cx, cy - 22, "SAVAGE +SPD!", new Color(148, 250, 148), false, mineSpace);
    }

    public void spawnMagnetSpark(double cx, double cy, boolean mineSpace) {
        effects.add(new SpriteEffect("bombs", "magnet_spark", 3, 2, cx, cy, 2, false, mineSpace, 0));
    }

    private Color[] rockShardColors(MineFloor.RockKind kind, int stratum) {
        switch (kind) {
            case COPPER_VEIN:
                return new Color[]{new Color(0xE07834), new Color(0xFFC478), new Color(0x3B180C)};
            case IRON_VEIN:
                return new Color[]{new Color(0x88A8CC), new Color(0xE8F4FF), new Color(0x18263B)};
            case GOLD_VEIN:
                return new Color[]{new Color(0xF0B829), new Color(0xFFF6A8), new Color(0x3D2108)};
            case GEM_NODE:
                if (stratum == 1) return new Color[]{new Color(0x68D4FF), new Color(0xE8FAFF), new Color(0x142A4A)};
                if (stratum == 2) return new Color[]{new Color(0xEB3B46), new Color(0xFFB5BC), new Color(0x3B0B14)};
                return new Color[]{new Color(0xBA5CF0), new Color(0xF5C2FF), new Color(0x2B0E42)};
            case VOLCANIC_BOULDER:
                return new Color[]{new Color(0xEB5B28), new Color(0xFFD266), new Color(0x2B1114)};
            case DENSE_BOULDER:
                return new Color[]{new Color(0x6D7B94), new Color(0xD2DEEE), new Color(0x181E2B)};
            default:
                return new Color[]{new Color(0x8D899E), new Color(0xD8D6E6), new Color(0x201B29)};
        }
    }

    private void spawnMaterialShards(double cx, double cy, boolean mineSpace,
                                     Color fill, Color highlight, Color outline, int count) {
        for (int i = 0; i < count; i++) {
            double ang = Math.toRadians(-165 + (150.0 * i / Math.max(1, count - 1)) + nextSigned() * 14);
            double spd = 1.8 + nextUnit() * 2.6;
            debris.add(new PixelDebris(
                    cx + nextSigned() * 6, cy + nextSigned() * 4,
                    Math.cos(ang) * spd, Math.sin(ang) * spd - 1.4,
                    0.24, cy + 12 + nextUnit() * 8,
                    (i % 2 == 0) ? 4 : 2, fill, highlight, outline,
                    mineSpace, 0, 22 + (i % 4) * 3));
        }
    }

    // =========================================================================
    // 60 HZ UPDATE
    // =========================================================================

    public void update(boolean mineSpace) {
        Iterator<SpriteEffect> eIt = effects.iterator();
        while (eIt.hasNext()) {
            SpriteEffect e = eIt.next();
            if (e.mineSpace != mineSpace) continue;
            if (e.delayTicks > 0) {
                e.delayTicks--;
            } else {
                e.ticks++;
                if (e.isDone()) eIt.remove();
            }
        }

        Iterator<PixelDebris> dIt = debris.iterator();
        while (dIt.hasNext()) {
            PixelDebris d = dIt.next();
            if (d.mineSpace != mineSpace) continue;
            if (d.delayTicks > 0) {
                d.delayTicks--;
                continue;
            }
            d.ticks++;
            d.x += d.vx;
            d.y += d.vy;
            d.vy += d.gravity;
            if (d.y > d.floorY) {
                d.y = d.floorY;
                d.vy = -d.vy * 0.36;
                d.vx *= 0.68;
            }
            if (d.ticks >= d.maxTicks) dIt.remove();
        }

        Iterator<ArcItem> aIt = arcItems.iterator();
        while (aIt.hasNext()) {
            ArcItem a = aIt.next();
            if (a.mineSpace != mineSpace) continue;
            a.ticks++;
            // Spawn crisp trailing droplets/sparkles while item is airborne
            if (a.ticks <= a.durationTicks && (a.ticks % 3 == 0)) {
                double t = a.ticks / (double) a.durationTicks;
                double ix = a.startX + (a.targetX - a.startX) * t;
                double iy = a.startY + (a.targetY - a.startY) * t - Math.sin(t * Math.PI) * a.arcHeight;
                if (a.waterTrail) {
                    debris.add(new PixelDebris(ix, iy, nextSigned() * 0.6, 0.3, 0.12, iy + 28,
                            2, new Color(0x6ED4FF), new Color(0xFFFFFF), new Color(0x14355C), mineSpace, 0, 14));
                } else if (a.goldSparkle) {
                    debris.add(new PixelDebris(ix, iy, nextSigned() * 0.5, -0.4, 0.04, iy + 24,
                            2, new Color(0xFFE066), new Color(0xFFFFFF), new Color(0x452A0A), mineSpace, 0, 14));
                }
            }
            if (a.ticks >= a.durationTicks + a.holdTicks) aIt.remove();
        }

        Iterator<CalloutText> cIt = callouts.iterator();
        while (cIt.hasNext()) {
            CalloutText c = cIt.next();
            if (c.mineSpace != mineSpace) continue;
            c.ticks++;
            c.y -= 0.7;
            if (c.ticks >= c.maxTicks) cIt.remove();
        }
    }

    // =========================================================================
    // RENDERING (STRICT INTEGER NEAREST-NEIGHBOR)
    // =========================================================================

    public void drawOverworldLayer(Graphics2D g2, boolean underEntities) {
        drawLayer(g2, underEntities, false, 0, 0);
    }

    public void drawMineLayer(Graphics2D g2, boolean underEntities, int roomOriginX, int roomOriginY) {
        drawLayer(g2, underEntities, true, roomOriginX, roomOriginY);
    }

    private void drawLayer(Graphics2D g2, boolean underEntities, boolean mineSpace, int originX, int originY) {
        for (SpriteEffect e : effects) {
            if (e.mineSpace != mineSpace || e.underEntities != underEntities || e.delayTicks > 0) continue;
            BufferedImage img = CombatSpriteBank.loadVfx(e.folder, e.prefix + "_" + e.currentFrame1Based());
            if (img == null) continue;
            int sx = toScreenX(e.x, mineSpace, originX);
            int sy = toScreenY(e.y, mineSpace, originY);
            CombatSpriteBank.drawCenteredNearest(g2, img, sx, sy, e.scale);
        }

        if (underEntities) return;

        // Crisp 16-bit integer-aligned flying pixel debris (rock/ore shards, soil clods, droplets, leaves)
        Composite oldComp = g2.getComposite();
        for (PixelDebris d : debris) {
            if (d.mineSpace != mineSpace || d.delayTicks > 0) continue;
            int sx = (toScreenX(d.x, mineSpace, originX) / 2) * 2;
            int sy = (toScreenY(d.y, mineSpace, originY) / 2) * 2;
            float alpha = (d.ticks < d.maxTicks - 6) ? 1f : Math.max(0.15f, (d.maxTicks - d.ticks) / 6f);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            int sz = d.sizePx;
            g2.setColor(d.outline);
            g2.fillRect(sx - 2, sy - 2, sz + 4, sz + 4);
            g2.setColor(d.fill);
            g2.fillRect(sx, sy, sz, sz);
            if (sz >= 4) {
                g2.setColor(d.highlight);
                g2.fillRect(sx, sy, 2, 2);
            }
        }
        g2.setComposite(oldComp);

        // Parabolic leaping fish & harvested crop arcs
        Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        for (ArcItem a : arcItems) {
            if (a.mineSpace != mineSpace) continue;
            double t = Math.min(1.0, a.ticks / (double) a.durationTicks);
            double wx = a.startX + (a.targetX - a.startX) * t;
            double wy = a.startY + (a.targetY - a.startY) * t - Math.sin(t * Math.PI) * a.arcHeight;
            if (a.ticks > a.durationTicks) {
                // Gentle triumph hover bounce above hero's head!
                int holdT = a.ticks - a.durationTicks;
                wy -= Math.sin(holdT * 0.25) * 3.0;
            }
            int sx = toScreenX(wx, mineSpace, originX);
            int sy = toScreenY(wy, mineSpace, originY);
            BufferedImage icon = PixelArtIcons.get(a.iconKey, 32);
            if (icon != null) {
                if (a.goldSparkle) {
                    int tf = 1 + ((a.ticks / 4) % 4);
                    BufferedImage tw = CombatSpriteBank.loadLifeVfx("ripe_twinkle_" + tf);
                    CombatSpriteBank.drawCenteredNearest(g2, tw, sx, sy, 2);
                }
                g2.drawImage(icon, sx - 16, sy - 16, 32, 32, null);
            }
        }
        if (oldInterp != null) {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
        }

        // Crisp outlined floating callouts
        for (CalloutText c : callouts) {
            if (c.mineSpace != mineSpace) continue;
            int sx = toScreenX(c.x, mineSpace, originX);
            int sy = toScreenY(c.y, mineSpace, originY);
            float alpha = c.ticks < 28 ? 1f : Math.max(0f, 1f - (c.ticks - 28) / 14f);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setFont(c.big ? CALLOUT_FONT_LG : CALLOUT_FONT_SM);
            int tw = g2.getFontMetrics().stringWidth(c.text);
            int tx = sx - tw / 2;
            g2.setColor(new Color(22, 18, 28));
            g2.drawString(c.text, tx - 1, sy);
            g2.drawString(c.text, tx + 1, sy);
            g2.drawString(c.text, tx, sy - 1);
            g2.drawString(c.text, tx, sy + 1);
            g2.drawString(c.text, tx + 1, sy + 2);
            g2.setColor(c.color);
            g2.drawString(c.text, tx, sy);
        }
        g2.setComposite(oldComp);
    }

    /**
     * Draws a crisp 16-bit pixel-stepped quadratic fishing line (2x2 screen-pixel blocks = 1 native pixel)
     * with subtle deep-navy shadow and bright monofilament core. Zero anti-aliased thin strokes!
     */
    public static void drawPixelCatenaryLine(Graphics2D g2, int x0, int y0, int x1, int y1,
                                             int sagPx, int jitterPx) {
        double cx = (x0 + x1) * 0.5;
        double cy = Math.max(y0, y1) + sagPx;
        int dist = (int) Math.ceil(Math.hypot(x1 - x0, y1 - y0));
        int steps = Math.max(16, dist);
        int lastPx = Integer.MIN_VALUE, lastPy = Integer.MIN_VALUE;
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            double omt = 1.0 - t;
            double px = omt * omt * x0 + 2 * omt * t * cx + t * t * x1;
            double py = omt * omt * y0 + 2 * omt * t * cy + t * t * y1;
            if (jitterPx != 0 && i > 2 && i < steps - 2) {
                py += ((i % 4 < 2) ? jitterPx : -jitterPx) * Math.sin(t * Math.PI);
            }
            int gx = ((int) Math.round(px) / 2) * 2;
            int gy = ((int) Math.round(py) / 2) * 2;
            if (gx == lastPx && gy == lastPy) continue;
            lastPx = gx;
            lastPy = gy;
            g2.setColor(new Color(22, 42, 72, 165));
            g2.fillRect(gx, gy + 2, 2, 2);
            g2.setColor(new Color(238, 250, 255, 240));
            g2.fillRect(gx, gy, 2, 2);
        }
    }

    private int toScreenX(double worldX, boolean mineSpace, int originX) {
        int sxShake = gp.fighterCombat != null ? gp.fighterCombat.vfx.screenShakeX : 0;
        if (mineSpace) {
            return originX + (int) Math.round(worldX) + sxShake;
        }
        if (gp.cameraFollowingPlayer || gp.cameraFocusTarget == null) {
            return (int) Math.round(worldX - gp.player.worldx + gp.player.screenX) + sxShake;
        }
        return (int) Math.round(worldX - gp.cameraFocusTarget.worldx + gp.screenWidth / 2.0 - gp.PlayerTileSize / 2.0) + sxShake;
    }

    private int toScreenY(double worldY, boolean mineSpace, int originY) {
        int syShake = gp.fighterCombat != null ? gp.fighterCombat.vfx.screenShakeY : 0;
        if (mineSpace) {
            return originY + (int) Math.round(worldY) + syShake;
        }
        if (gp.cameraFollowingPlayer || gp.cameraFocusTarget == null) {
            return (int) Math.round(worldY - gp.player.worldy + gp.player.screenY) + syShake;
        }
        return (int) Math.round(worldY - gp.cameraFocusTarget.worldy + gp.screenHeight / 2.0 - gp.PlayerTileSize / 2.0) + syShake;
    }

    private double nextUnit() {
        rngState = rngState * 6364136223846793005L + 1442695040888963407L;
        return ((rngState >>> 11) & ((1L << 53) - 1)) / (double) (1L << 53);
    }

    private double nextSigned() {
        return nextUnit() * 2.0 - 1.0;
    }
}
