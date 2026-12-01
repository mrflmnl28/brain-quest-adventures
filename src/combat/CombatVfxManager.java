package combat;

import entity.Entity;
import entity.HeroClass;
import entity.HeroSpriteRenderer;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import mining.MineFloor;
import my2dgame.Gamepanel;
import systems.SkillSystem;

/**
 * Manages live pixel-art combat VFX animations, Crescent Wave projectiles,
 * dash afterimages, floating damage/callout text, and micro camera shake
 * across both Overworld (playState) and Mines (mineState).
 */
public class CombatVfxManager {
    private final Gamepanel gp;

    public static final class ActiveVfx {
        public final String folder;
        public final String prefix;
        public final int frameCount;
        public final int ticksPerFrame;
        public final int scale;
        public final boolean underEntities;
        public final boolean mineSpace;
        public final boolean followPlayer;
        public double x;
        public double y;
        public int offsetX;
        public int offsetY;
        public int ticks;

        public ActiveVfx(String prefix, int frameCount, int ticksPerFrame, double x, double y,
                         int scale, boolean underEntities, boolean mineSpace,
                         boolean followPlayer, int offsetX, int offsetY) {
            this("fighter", prefix, frameCount, ticksPerFrame, x, y, scale, underEntities, mineSpace,
                    followPlayer, offsetX, offsetY);
        }

        public ActiveVfx(String folder, String prefix, int frameCount, int ticksPerFrame, double x, double y,
                         int scale, boolean underEntities, boolean mineSpace,
                         boolean followPlayer, int offsetX, int offsetY) {
            this.folder = (folder == null || folder.isBlank()) ? "fighter" : folder;
            this.prefix = prefix;
            this.frameCount = Math.max(1, frameCount);
            this.ticksPerFrame = Math.max(1, ticksPerFrame);
            this.x = x;
            this.y = y;
            this.scale = Math.max(1, scale);
            this.underEntities = underEntities;
            this.mineSpace = mineSpace;
            this.followPlayer = followPlayer;
            this.offsetX = offsetX;
            this.offsetY = offsetY;
        }

        public boolean isDone() {
            return ticks >= frameCount * ticksPerFrame;
        }

        public int currentFrame1Based() {
            return Math.min(frameCount, 1 + ticks / ticksPerFrame);
        }
    }

    public static final class SwordWaveProjectile {
        public double x;
        public double y;
        public final double vx;
        public final double vy;
        public final String dir;
        public final int tierIdx;
        public final boolean overcharged;
        public final boolean mineSpace;
        public final int damage;
        public int ticks = 0;
        public final int maxTicks;
        public final HashSet<Object> hitTargets = new HashSet<>();
        public boolean alive = true;

        public SwordWaveProjectile(double x, double y, String dir, int tierIdx, boolean overcharged,
                                   boolean mineSpace, int damage) {
            this.x = x;
            this.y = y;
            this.dir = CombatSpriteBank.normalizeDir(dir);
            this.tierIdx = tierIdx;
            this.overcharged = overcharged;
            this.mineSpace = mineSpace;
            this.damage = Math.max(1, damage);
            this.maxTicks = overcharged ? 36 : 30;
            double speed = overcharged ? 9.5 : 8.5;
            switch (this.dir) {
                case "up": this.vx = 0; this.vy = -speed; break;
                case "down": this.vx = 0; this.vy = speed; break;
                case "left": this.vx = -speed; this.vy = 0; break;
                default: this.vx = speed; this.vy = 0; break;
            }
        }

        public Rectangle getHitbox() {
            int half = overcharged ? 36 : 28;
            // Center slightly toward feet/solidArea band (y+6) so full 48px sprite lanes never skim over slimes
            return new Rectangle((int) Math.round(x) - half, (int) Math.round(y) + 6 - half, half * 2, half * 2);
        }
    }

    public static final class AfterimageGhost {
        public final HeroClass hero;
        public final double x;
        public final double y;
        public final String dir;
        public final int frameIdx;
        public final String armorId;
        public final String headId;
        public final String weaponId;
        public final String shieldId;
        public final HeroSpriteRenderer.CombatPose pose;
        public final boolean mineSpace;
        public int ticks = 0;
        public final int maxTicks = 12;

        public AfterimageGhost(HeroClass hero, double x, double y, String dir, int frameIdx,
                               String armorId, String headId, String weaponId, String shieldId,
                               HeroSpriteRenderer.CombatPose pose, boolean mineSpace) {
            this.hero = hero != null ? hero : HeroClass.FIGHTER;
            this.x = x;
            this.y = y;
            this.dir = dir;
            this.frameIdx = frameIdx;
            this.armorId = armorId;
            this.headId = headId;
            this.weaponId = weaponId;
            this.shieldId = shieldId;
            this.pose = pose;
            this.mineSpace = mineSpace;
        }
    }

    public static final class FloatingText {
        public double x;
        public double y;
        public final String text;
        public final Color color;
        public final boolean boldBig;
        public final boolean mineSpace;
        public int ticks = 0;
        public final int maxTicks = 38;

        public FloatingText(double x, double y, String text, Color color, boolean boldBig, boolean mineSpace) {
            this.x = x;
            this.y = y;
            this.text = text;
            this.color = color;
            this.boldBig = boldBig;
            this.mineSpace = mineSpace;
        }
    }

    public final List<ActiveVfx> effects = new ArrayList<>();
    public final List<SwordWaveProjectile> waves = new ArrayList<>();
    public final List<AfterimageGhost> ghosts = new ArrayList<>();
    public final List<FloatingText> texts = new ArrayList<>();

    // Visual impact polish (screen shake & flash ticks)
    public int shakeTicks = 0;
    public int shakeIntensity = 0;
    public int screenShakeX = 0;
    public int screenShakeY = 0;
    public int parryFlashOverlayTicks = 0;
    public int deadeyeFlashOverlayTicks = 0;
    public int reflectFlashOverlayTicks = 0;
    public int riposteFlashOverlayTicks = 0;

    private static final Font FLOAT_FONT_SM = new Font(Font.SANS_SERIF, Font.BOLD, 14);
    private static final Font FLOAT_FONT_LG = new Font(Font.SANS_SERIF, Font.BOLD, 17);

    public CombatVfxManager(Gamepanel gp) {
        this.gp = gp;
    }

    public void clearAll() {
        effects.clear();
        waves.clear();
        ghosts.clear();
        texts.clear();
        shakeTicks = 0;
        shakeIntensity = 0;
        screenShakeX = 0;
        screenShakeY = 0;
        parryFlashOverlayTicks = 0;
        deadeyeFlashOverlayTicks = 0;
        reflectFlashOverlayTicks = 0;
    }

    public void clearSpace(boolean mineSpace) {
        effects.removeIf(e -> e.mineSpace == mineSpace);
        waves.removeIf(w -> w.mineSpace == mineSpace);
        ghosts.removeIf(g -> g.mineSpace == mineSpace);
        texts.removeIf(t -> t.mineSpace == mineSpace);
    }

    public void triggerShake(int ticks, int intensity) {
        if (ticks > shakeTicks) shakeTicks = ticks;
        if (intensity > shakeIntensity) shakeIntensity = intensity;
    }

    public void spawnEffect(String prefix, int frames, int ticksPerFrame, double x, double y,
                            int scale, boolean underEntities, boolean mineSpace) {
        effects.add(new ActiveVfx("fighter", prefix, frames, ticksPerFrame, x, y, scale, underEntities, mineSpace, false, 0, 0));
    }

    public void spawnHeroEffect(String folder, String prefix, int frames, int ticksPerFrame, double x, double y,
                                int scale, boolean underEntities, boolean mineSpace) {
        effects.add(new ActiveVfx(folder, prefix, frames, ticksPerFrame, x, y, scale, underEntities, mineSpace, false, 0, 0));
    }

    public void spawnPlayerBoundEffect(String prefix, int frames, int ticksPerFrame, int offsetX, int offsetY,
                                       int scale, boolean underEntities, boolean mineSpace) {
        spawnHeroPlayerBoundEffect("fighter", prefix, frames, ticksPerFrame, offsetX, offsetY, scale, underEntities, mineSpace);
    }

    public void spawnHeroPlayerBoundEffect(String folder, String prefix, int frames, int ticksPerFrame, int offsetX, int offsetY,
                                           int scale, boolean underEntities, boolean mineSpace) {
        double px = mineSpace ? gp.mine.playerX + 24 : gp.player.worldx + 24;
        double py = mineSpace ? gp.mine.playerY + 24 : gp.player.worldy + 24;
        effects.add(new ActiveVfx(folder, prefix, frames, ticksPerFrame, px + offsetX, py + offsetY,
                scale, underEntities, mineSpace, true, offsetX, offsetY));
    }

    public void spawnWave(double x, double y, String dir, int tierIdx, boolean overcharged, boolean mineSpace, int damage) {
        waves.add(new SwordWaveProjectile(x, y, dir, tierIdx, overcharged, mineSpace, damage));
    }

    public void spawnGhost(double x, double y, String dir, int frameIdx,
                           HeroSpriteRenderer.CombatPose pose, boolean mineSpace) {
        if (gp.player == null) return;
        ghosts.add(new AfterimageGhost(
                gp.player.heroClass != null ? gp.player.heroClass : HeroClass.FIGHTER,
                x, y, dir, frameIdx,
                gp.player.getActiveArmorLayer(),
                gp.player.getActiveHeadLayer(),
                gp.player.getActiveWeaponLayer(),
                gp.player.getActiveShieldLayer(),
                pose, mineSpace));
    }

    public void spawnText(double x, double y, String text, Color color, boolean boldBig, boolean mineSpace) {
        double adjY = y;
        for (FloatingText existing : texts) {
            if (existing.mineSpace == mineSpace && Math.abs(existing.x - x) < 56 && Math.abs(existing.y - adjY) < 16) {
                adjY -= 17;
            }
        }
        texts.add(new FloatingText(x, adjY, text, color, boldBig, mineSpace));
    }

    public void update(boolean mineSpace) {
        // Screen shake
        if (shakeTicks > 0) {
            shakeTicks--;
            int mag = Math.max(1, shakeIntensity);
            screenShakeX = ((shakeTicks % 2 == 0) ? mag : -mag);
            screenShakeY = ((shakeTicks % 3 == 0) ? mag / 2 : -mag / 2);
            if (shakeTicks == 0) {
                shakeIntensity = 0;
                screenShakeX = 0;
                screenShakeY = 0;
            }
        }
        if (parryFlashOverlayTicks > 0) {
            parryFlashOverlayTicks--;
        }
        if (deadeyeFlashOverlayTicks > 0) {
            deadeyeFlashOverlayTicks--;
        }
        if (reflectFlashOverlayTicks > 0) {
            reflectFlashOverlayTicks--;
        }
        if (riposteFlashOverlayTicks > 0) {
            riposteFlashOverlayTicks--;
        }

        // Update animated VFX
        Iterator<ActiveVfx> eIt = effects.iterator();
        while (eIt.hasNext()) {
            ActiveVfx e = eIt.next();
            if (e.mineSpace != mineSpace) continue;
            e.ticks++;
            if (e.followPlayer) {
                double px = mineSpace ? gp.mine.playerX + 24 : gp.player.worldx + 24;
                double py = mineSpace ? gp.mine.playerY + 24 : gp.player.worldy + 24;
                e.x = px + e.offsetX;
                e.y = py + e.offsetY;
            }
            if (e.isDone()) {
                eIt.remove();
            }
        }

        // Update dash ghosts
        Iterator<AfterimageGhost> gIt = ghosts.iterator();
        while (gIt.hasNext()) {
            AfterimageGhost g = gIt.next();
            if (g.mineSpace != mineSpace) continue;
            g.ticks++;
            if (g.ticks >= g.maxTicks) gIt.remove();
        }

        // Update floating combat text
        Iterator<FloatingText> tIt = texts.iterator();
        while (tIt.hasNext()) {
            FloatingText ft = tIt.next();
            if (ft.mineSpace != mineSpace) continue;
            ft.ticks++;
            ft.y -= 0.75;
            if (ft.ticks >= ft.maxTicks) tIt.remove();
        }

        // Update Crescent Wave projectiles + collisions
        Iterator<SwordWaveProjectile> wIt = waves.iterator();
        while (wIt.hasNext()) {
            SwordWaveProjectile w = wIt.next();
            if (w.mineSpace != mineSpace) continue;
            w.ticks++;
            w.x += w.vx;
            w.y += w.vy;

            if (mineSpace) {
                updateMineWaveCollision(w);
            } else {
                updateOverworldWaveCollision(w);
            }
            if (!w.alive || w.ticks >= w.maxTicks) {
                wIt.remove();
            }
        }
    }

    private void updateOverworldWaveCollision(SwordWaveProjectile w) {
        // Stop on solid map border/wall tile
        int col = (int) Math.floor(w.x / gp.PlayerTileSize);
        int row = (int) Math.floor(w.y / gp.PlayerTileSize);
        if (col < 0 || col >= gp.maxWorldCol || row < 0 || row >= gp.maxWorldRow) {
            w.alive = false;
            return;
        }
        int tileId = gp.tileM.mapTileNum[gp.currentMap][col][row];
        if (tileId >= 0 && tileId < gp.tileM.tile.length && gp.tileM.tile[tileId] != null && gp.tileM.tile[tileId].collision) {
            spawnEffect("hit_spark_" + CombatSpriteBank.tierId(w.tierIdx), 3, 2, w.x, w.y, 2, false, false);
            w.alive = false;
            return;
        }

        Rectangle hb = w.getHitbox();
        Entity[] monsters = gp.monster[gp.currentMap];
        for (int i = 0; i < monsters.length; i++) {
            Entity m = monsters[i];
            if (m == null || !m.alive || m.dying || w.hitTargets.contains(m)) continue;
            Rectangle mBox = new Rectangle(
                    (int) m.worldx + m.solidArea.x,
                    (int) m.worldy + m.solidArea.y,
                    m.solidArea.width,
                    m.solidArea.height);
            if (hb.intersects(mBox)) {
                w.hitTargets.add(m);
                int dealt = gp.player.damageMonsterSkill(i, m, w.damage, w.dir, false, w.overcharged ? 25 : 0);
                if (dealt > 0) {
                    gp.fighterCombat.addFury(6);
                    spawnEffect("hit_spark_" + CombatSpriteBank.tierId(w.tierIdx), 3, 3,
                            m.worldx + 24, m.worldy + 24, 2, false, false);
                    spawnText(m.worldx + 24, m.worldy + 4,
                            (w.overcharged ? "WAVE! -" : "-") + dealt,
                            w.overcharged ? new Color(255, 224, 96) : new Color(165, 232, 255),
                            w.overcharged, false);
                    triggerShake(3, 2);
                }
            }
        }
    }

    private void updateMineWaveCollision(SwordWaveProjectile w) {
        if (gp.mine == null || gp.mine.currentFloor == null) {
            w.alive = false;
            return;
        }
        int col = (int) Math.floor(w.x / 48.0);
        int row = (int) Math.floor(w.y / 48.0);
        if (col <= 0 || col >= MineFloor.COLS - 1 || row <= 0 || row >= MineFloor.ROWS - 1) {
            spawnEffect("hit_spark_" + CombatSpriteBank.tierId(w.tierIdx), 3, 2, w.x, w.y, 2, false, true);
            w.alive = false;
            return;
        }
        MineFloor.MineRock rk = gp.mine.currentFloor.getRockAt(col, row);
        if (rk != null) {
            if (rk.kind == MineFloor.RockKind.SUPPLY_CRATE) {
                gp.mine.strikeRock(gp.player, gp.player.currentWeapon, rk);
            }
            spawnEffect("hit_spark_" + CombatSpriteBank.tierId(w.tierIdx), 3, 2, w.x, w.y, 2, false, true);
            w.alive = false;
            return;
        }

        Rectangle hb = w.getHitbox();
        for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
            if (!en.alive || w.hitTargets.contains(en)) continue;
            Rectangle eBox = new Rectangle((int) en.x + 6, (int) en.y + 6, 36, 36);
            if (hb.intersects(eBox)) {
                w.hitTargets.add(en);
                int dealt = gp.mine.damageMineEnemy(en, w.damage, w.dir, w.overcharged ? 30 : 0);
                if (dealt > 0) {
                    gp.fighterCombat.addFury(6);
                    spawnEffect("hit_spark_" + CombatSpriteBank.tierId(w.tierIdx), 3, 3,
                            en.x + 24, en.y + 24, 2, false, true);
                    spawnText(en.x + 24, en.y + 4,
                            (w.overcharged ? "WAVE! -" : "-") + dealt,
                            w.overcharged ? new Color(255, 224, 96) : new Color(165, 232, 255),
                            w.overcharged, true);
                    triggerShake(3, 2);
                }
            }
        }
    }

    // =========================================================================
    // RENDERING (STRICTLY INTEGER NEAREST-NEIGHBOR)
    // =========================================================================

    public void drawOverworldLayer(Graphics2D g2, boolean underEntities) {
        drawLayer(g2, underEntities, false, 0, 0);
    }

    public void drawMineLayer(Graphics2D g2, boolean underEntities, int roomOriginX, int roomOriginY) {
        drawLayer(g2, underEntities, true, roomOriginX, roomOriginY);
    }

    private void drawLayer(Graphics2D g2, boolean underEntities, boolean mineSpace, int originX, int originY) {
        // 1. Dash afterimage ghosts draw just under entities
        if (underEntities) {
            for (AfterimageGhost g : ghosts) {
                if (g.mineSpace != mineSpace) continue;
                int sx = toScreenX(g.x, mineSpace, originX);
                int sy = toScreenY(g.y, mineSpace, originY);
                float alpha = Math.max(0.08f, 0.42f * (1f - (float) g.ticks / g.maxTicks));
                Composite old = g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                int scale = Math.max(1, gp.PlayerTileSize / HeroSpriteRenderer.NATIVE_SIZE);
                HeroSpriteRenderer.drawHero(g2, g.hero, g.dir, g.frameIdx,
                        g.armorId, g.headId, g.weaponId, g.shieldId, g.pose, sx, sy, scale);
                g2.setComposite(old);
            }
        }

        // 2. Active sprite VFX on this pass
        for (ActiveVfx e : effects) {
            if (e.mineSpace != mineSpace || e.underEntities != underEntities) continue;
            BufferedImage img = CombatSpriteBank.loadVfx(e.folder, e.prefix + "_" + e.currentFrame1Based());
            if (img == null) continue;
            int sx = toScreenX(e.x, mineSpace, originX);
            int sy = toScreenY(e.y, mineSpace, originY);
            CombatSpriteBank.drawCenteredNearest(g2, img, sx, sy, e.scale);
        }

        if (!underEntities) {
            // 3. Traveling Crescent Waves
            for (SwordWaveProjectile w : waves) {
                if (w.mineSpace != mineSpace) continue;
                int f = 1 + ((w.ticks / 3) % 3);
                String name = (w.overcharged ? "wave_over_" : "wave_")
                        + CombatSpriteBank.tierId(w.tierIdx) + "_" + w.dir + "_" + f;
                BufferedImage img = CombatSpriteBank.loadVfx(name);
                if (img == null) continue;
                int sx = toScreenX(w.x, mineSpace, originX);
                int sy = toScreenY(w.y, mineSpace, originY);
                CombatSpriteBank.drawCenteredNearest(g2, img, sx, sy, 2);
            }

            // 4. Stun stars, Hunter/Assassin Marks, Frozen shells, Resonance, Bleed & Poison overlays above enemies
            boolean wandererActive = gp.wandererCombat != null && gp.wandererCombat.isWandererActive();
            if (mineSpace && gp.mine != null && gp.mine.currentFloor != null) {
                int f = 1 + (int) ((gp.frameCount / 6) % 4);
                int f3 = 1 + (int) ((gp.frameCount / 8) % 3);
                int f2 = 1 + (int) ((gp.frameCount / 10) % 2);
                BufferedImage stars = CombatSpriteBank.loadVfx("stun_stars_" + f);
                BufferedImage mark = wandererActive
                        ? CombatSpriteBank.loadWandererVfx("assassin_mark_" + f)
                        : CombatSpriteBank.loadRangerVfx("hunters_mark_" + f);
                BufferedImage ice = CombatSpriteBank.loadScholarVfx("frozen_shell_" + f2);
                BufferedImage res = CombatSpriteBank.loadScholarVfx("resonance_mark_" + f);
                BufferedImage bleed = CombatSpriteBank.loadWandererVfx("bleed_drop_" + f3);
                BufferedImage poison = CombatSpriteBank.loadWandererVfx("poison_drip_" + f3);
                for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
                    if (!en.alive) continue;
                    if (en.freezeTicks > 0 && ice != null) {
                        int sx = toScreenX(en.x + 24, true, originX);
                        int sy = toScreenY(en.y + 24, true, originY);
                        CombatSpriteBank.drawCenteredNearest(g2, ice, sx, sy, 2);
                    } else if (en.stunTicks > 0 && stars != null) {
                        int sx = toScreenX(en.x + 24, true, originX);
                        int sy = toScreenY(en.y - 6, true, originY);
                        CombatSpriteBank.drawCenteredNearest(g2, stars, sx, sy, 2);
                    }
                    if (en.markTicks > 0 && mark != null) {
                        int sx = toScreenX(en.x + 24, true, originX);
                        int sy = toScreenY(en.y + 18, true, originY);
                        CombatSpriteBank.drawCenteredNearest(g2, mark, sx, sy, 2);
                    }
                    if (en.resonanceTicks > 0 && res != null) {
                        int sx = toScreenX(en.x + 24, true, originX);
                        int sy = toScreenY(en.y - 6, true, originY);
                        CombatSpriteBank.drawCenteredNearest(g2, res, sx, sy, 2);
                    }
                    if (en.bleedTicks > 0 && bleed != null) {
                        CombatSpriteBank.drawCenteredNearest(g2, bleed, toScreenX(en.x + 12, true, originX), toScreenY(en.y + 12, true, originY), 2);
                    }
                    if (en.poisonTicks > 0 && poison != null) {
                        CombatSpriteBank.drawCenteredNearest(g2, poison, toScreenX(en.x + 36, true, originX), toScreenY(en.y + 12, true, originY), 2);
                    }
                }
            } else if (!mineSpace) {
                int f = 1 + (int) ((gp.frameCount / 6) % 4);
                int f3 = 1 + (int) ((gp.frameCount / 8) % 3);
                int f2 = 1 + (int) ((gp.frameCount / 10) % 2);
                BufferedImage stars = CombatSpriteBank.loadVfx("stun_stars_" + f);
                BufferedImage mark = wandererActive
                        ? CombatSpriteBank.loadWandererVfx("assassin_mark_" + f)
                        : CombatSpriteBank.loadRangerVfx("hunters_mark_" + f);
                BufferedImage ice = CombatSpriteBank.loadScholarVfx("frozen_shell_" + f2);
                BufferedImage res = CombatSpriteBank.loadScholarVfx("resonance_mark_" + f);
                BufferedImage bleed = CombatSpriteBank.loadWandererVfx("bleed_drop_" + f3);
                BufferedImage poison = CombatSpriteBank.loadWandererVfx("poison_drip_" + f3);
                for (Entity m : gp.monster[gp.currentMap]) {
                    if (m == null || !m.alive || m.dying) continue;
                    if (m.freezeTicks > 0 && ice != null) {
                        int sx = toScreenX(m.worldx + 24, false, 0);
                        int sy = toScreenY(m.worldy + 24, false, 0);
                        CombatSpriteBank.drawCenteredNearest(g2, ice, sx, sy, 2);
                    } else if (m.stunTicks > 0 && stars != null) {
                        int sx = toScreenX(m.worldx + 24, false, 0);
                        int sy = toScreenY(m.worldy - 8, false, 0);
                        CombatSpriteBank.drawCenteredNearest(g2, stars, sx, sy, 2);
                    }
                    if (m.markTicks > 0 && mark != null) {
                        int sx = toScreenX(m.worldx + 24, false, 0);
                        int sy = toScreenY(m.worldy + 20, false, 0);
                        CombatSpriteBank.drawCenteredNearest(g2, mark, sx, sy, 2);
                    }
                    if (m.resonanceTicks > 0 && res != null) {
                        int sx = toScreenX(m.worldx + 24, false, 0);
                        int sy = toScreenY(m.worldy - 6, false, 0);
                        CombatSpriteBank.drawCenteredNearest(g2, res, sx, sy, 2);
                    }
                    if (m.bleedTicks > 0 && bleed != null) {
                        CombatSpriteBank.drawCenteredNearest(g2, bleed, toScreenX(m.worldx + 12, false, 0), toScreenY(m.worldy + 12, false, 0), 2);
                    }
                    if (m.poisonTicks > 0 && poison != null) {
                        CombatSpriteBank.drawCenteredNearest(g2, poison, toScreenX(m.worldx + 36, false, 0), toScreenY(m.worldy + 12, false, 0), 2);
                    }
                }
            }

            // 5. Floating crisp combat numbers / callouts
            Composite oldComp = g2.getComposite();
            for (FloatingText ft : texts) {
                if (ft.mineSpace != mineSpace) continue;
                int sx = toScreenX(ft.x, mineSpace, originX);
                int sy = toScreenY(ft.y, mineSpace, originY);
                float alpha = ft.ticks < 24 ? 1f : Math.max(0f, 1f - (ft.ticks - 24) / 14f);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                g2.setFont(ft.boldBig ? FLOAT_FONT_LG : FLOAT_FONT_SM);
                int tw = g2.getFontMetrics().stringWidth(ft.text);
                int tx = sx - tw / 2;
                g2.setColor(new Color(22, 18, 28));
                g2.drawString(ft.text, tx - 1, sy);
                g2.drawString(ft.text, tx + 1, sy);
                g2.drawString(ft.text, tx, sy - 1);
                g2.drawString(ft.text, tx, sy + 1);
                g2.drawString(ft.text, tx + 1, sy + 2);
                g2.setColor(ft.color);
                g2.drawString(ft.text, tx, sy);
            }
            g2.setComposite(oldComp);
        }
    }

    int toScreenX(double worldX, boolean mineSpace, int originX) {
        if (mineSpace) {
            return originX + (int) Math.round(worldX) + screenShakeX;
        }
        if (gp.cameraFollowingPlayer || gp.cameraFocusTarget == null) {
            return (int) Math.round(worldX - gp.player.worldx + gp.player.screenX) + screenShakeX;
        }
        return (int) Math.round(worldX - gp.cameraFocusTarget.worldx + gp.screenWidth / 2.0 - gp.PlayerTileSize / 2.0) + screenShakeX;
    }

    int toScreenY(double worldY, boolean mineSpace, int originY) {
        if (mineSpace) {
            return originY + (int) Math.round(worldY) + screenShakeY;
        }
        if (gp.cameraFollowingPlayer || gp.cameraFocusTarget == null) {
            return (int) Math.round(worldY - gp.player.worldy + gp.player.screenY) + screenShakeY;
        }
        return (int) Math.round(worldY - gp.cameraFocusTarget.worldy + gp.screenHeight / 2.0 - gp.PlayerTileSize / 2.0) + screenShakeY;
    }
}
