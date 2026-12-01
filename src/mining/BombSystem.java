package mining;

import Sounclass.Sounds;
import combat.CombatSpriteBank;
import entity.Entity;
import entity.Player;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import my2dgame.Gamepanel;
import objectclass.objBomb;
import world.ResourceClumpNode;
import world.TreeNode;
import world.WorldNode;

/**
 * 60 Hz real-time Mining Bomb engine (Cherry Bomb, Bomb, Mega Bomb)
 * across both Mines (mineState) and Overworld (playState).
 *
 * Balance & safety rules:
 * - Lit bombs telegraph exact blast zone with crisp pixel danger dots + pulsing fuse sprite.
 * - Chain detonation: bombs inside another blast drop fuse to 4 ticks.
 * - Mine blasts shatter rocks/veins/boulders/crates, award full loot & XP, roll Ladder Down,
 *   and strictly spare Milestone Chests & Ladders.
 * - Overworld blasts damage hostile monsters, trees & heavy clumps, and strictly spare NPCs,
 *   Village Stations, player Placeables (Chests/Furnaces/Sprinklers), and planted Farm Crops.
 * - Self-damage inside blast radius is lessened (never zero!) by Defense & active Dodge/Guard/Barrier/Veil.
 */
public class BombSystem {
    public static final class PlacedBomb {
        public final boolean mineSpace;
        public final int mapId;
        public final int tileCol;
        public final int tileRow;
        public final double centerX;
        public final double centerY;
        public final int tier;
        public final double radiusTiles;
        public final int enemyDamage;
        public final int selfBaseDamage;
        public final String spritePrefix;
        public final int maxFuseTicks;
        public int fuseTicks;
        public boolean detonated = false;

        public PlacedBomb(boolean mineSpace, int mapId, int tileCol, int tileRow, int tilePx, objBomb spec) {
            this.mineSpace = mineSpace;
            this.mapId = mapId;
            this.tileCol = tileCol;
            this.tileRow = tileRow;
            this.centerX = tileCol * (double) tilePx + tilePx * 0.5;
            this.centerY = tileRow * (double) tilePx + tilePx * 0.5;
            this.tier = spec.bombTier;
            this.radiusTiles = spec.blastRadiusTiles;
            this.enemyDamage = spec.enemyDamage;
            this.selfBaseDamage = spec.selfBaseDamage;
            this.spritePrefix = spec.spritePrefix;
            this.maxFuseTicks = spec.fuseTicks;
            this.fuseTicks = spec.fuseTicks;
        }
    }

    public static final class BlastAnim {
        public final boolean mineSpace;
        public final int mapId;
        public final double centerX;
        public final double centerY;
        public final String prefix; // blast_cherry, blast_black, blast_mega
        public final int scale;
        public int ticks = 0;
        public final int ticksPerFrame = 3;
        public final int frames = 6;

        public BlastAnim(boolean mineSpace, int mapId, double cx, double cy, int tier) {
            this.mineSpace = mineSpace;
            this.mapId = mapId;
            this.centerX = cx;
            this.centerY = cy;
            this.prefix = tier == 0 ? "blast_cherry" : (tier == 1 ? "blast_black" : "blast_mega");
            this.scale = tier == 0 ? 3 : (tier == 1 ? 4 : 5);
        }

        public boolean isDone() {
            return ticks >= frames * ticksPerFrame;
        }

        public int frame1Based() {
            return Math.min(frames, 1 + ticks / ticksPerFrame);
        }
    }

    public static final class ScorchDecal {
        public final boolean mineSpace;
        public final int mapId;
        public final double centerX;
        public final double centerY;
        public final String spriteKey;
        public final int scale;
        public int ticks = 0;
        public final int maxTicks = 260;

        public ScorchDecal(boolean mineSpace, int mapId, double cx, double cy, int tier) {
            this.mineSpace = mineSpace;
            this.mapId = mapId;
            this.centerX = cx;
            this.centerY = cy;
            this.spriteKey = tier == 0 ? "scorch_mark_sm" : (tier == 1 ? "scorch_mark_md" : "scorch_mark_lg");
            this.scale = tier == 0 ? 2 : (tier == 1 ? 3 : 4);
        }
    }

    private final Gamepanel gp;
    public final List<PlacedBomb> activeBombs = new ArrayList<>();
    public final List<BlastAnim> activeBlasts = new ArrayList<>();
    public final List<ScorchDecal> scorches = new ArrayList<>();
    public int totalDetonations = 0;
    public int lastBlastRocksDestroyed = 0;
    public int lastBlastEnemiesHit = 0;
    public int lastSelfDamageTaken = 0;

    public BombSystem(Gamepanel gp) {
        this.gp = gp;
    }

    public void clearAll() {
        activeBombs.clear();
        activeBlasts.clear();
        scorches.clear();
    }

    public void clearSpace(boolean mineSpace) {
        activeBombs.removeIf(b -> b.mineSpace == mineSpace);
        activeBlasts.removeIf(b -> b.mineSpace == mineSpace);
        scorches.removeIf(s -> s.mineSpace == mineSpace);
    }

    public boolean hasBombAt(boolean mineSpace, int mapId, int col, int row) {
        for (PlacedBomb b : activeBombs) {
            if (!b.detonated && b.mineSpace == mineSpace && b.mapId == mapId && b.tileCol == col && b.tileRow == row) {
                return true;
            }
        }
        return false;
    }

    /** Places a lit bomb in the active Mine chamber (facing tile if free, else player's tile). */
    public PlacedBomb placeBombInMine(Player player, objBomb bombItem) {
        if (player == null || bombItem == null || gp.mine == null || gp.mine.currentFloor == null) {
            return null;
        }
        MineFloor floor = gp.mine.currentFloor;
        int[] facing = gp.mine.getFacingTile();
        int col = facing[0];
        int row = facing[1];
        boolean facingOpen = col >= 1 && col <= MineFloor.COLS - 2 && row >= 1 && row <= MineFloor.ROWS - 2
                && floor.getRockAt(col, row) == null
                && !(floor.hasMilestoneChest && !floor.milestoneChestOpened && col == floor.chestCol && row == floor.chestRow);
        if (!facingOpen || hasBombAt(true, floor.floorNumber, col, row)) {
            col = Math.max(1, Math.min(MineFloor.COLS - 2, (int) Math.floor((gp.mine.playerX + 24.0) / 48.0)));
            row = Math.max(1, Math.min(MineFloor.ROWS - 2, (int) Math.floor((gp.mine.playerY + 24.0) / 48.0)));
        }
        if (hasBombAt(true, floor.floorNumber, col, row)) {
            return null;
        }
        PlacedBomb placed = new PlacedBomb(true, floor.floorNumber, col, row, 48, bombItem);
        activeBombs.add(placed);
        gp.playSE(Sounds.SFX_BOMB_FUSE);
        return placed;
    }

    /** Places a lit bomb in the Overworld on the facing walkable tile (or player's current tile). */
    public PlacedBomb placeBombInOverworld(Player player, objBomb bombItem) {
        if (player == null || bombItem == null) return null;
        int tile = gp.PlayerTileSize;
        int pc = Math.max(0, Math.min(gp.maxWorldCol - 1, (int) Math.floor((player.worldx + tile * 0.5) / tile)));
        int pr = Math.max(0, Math.min(gp.maxWorldRow - 1, (int) Math.floor((player.worldy + tile * 0.5) / tile)));
        int col = pc, row = pr;
        switch (player.direction) {
            case "up": row--; break;
            case "down": row++; break;
            case "left": col--; break;
            case "right": col++; break;
            default: break;
        }
        if (!isOverworldTileOpen(gp.currentMap, col, row) || hasBombAt(false, gp.currentMap, col, row)) {
            col = pc;
            row = pr;
        }
        if (hasBombAt(false, gp.currentMap, col, row)) {
            return null;
        }
        PlacedBomb placed = new PlacedBomb(false, gp.currentMap, col, row, tile, bombItem);
        activeBombs.add(placed);
        gp.playSE(Sounds.SFX_BOMB_FUSE);
        return placed;
    }

    private boolean isOverworldTileOpen(int mapId, int col, int row) {
        if (col < 0 || col >= gp.maxWorldCol || row < 0 || row >= gp.maxWorldRow) return false;
        if (gp.tileM == null || gp.tileM.mapTileNum == null || gp.tileM.tile == null) return true;
        int id = gp.tileM.mapTileNum[mapId][col][row];
        return id >= 0 && id < gp.tileM.tile.length && gp.tileM.tile[id] != null && !gp.tileM.tile[id].collision;
    }

    /** Steps all active bombs, blast animations & scorch marks in the requested coordinate space at 60 Hz. */
    public void update(boolean mineSpace) {
        List<PlacedBomb> toDetonate = null;
        for (PlacedBomb b : activeBombs) {
            if (b.mineSpace != mineSpace || b.detonated) continue;
            if (!mineSpace && b.mapId != gp.currentMap) continue;
            b.fuseTicks--;
            if (b.fuseTicks == 30) {
                gp.playSE(Sounds.SFX_BOMB_FUSE);
            }
            // Spawn crisp sizzling ember sparks from the fuse tip while ticking!
            if (gp.lifeVfx != null && (b.fuseTicks % (b.fuseTicks <= 30 ? 4 : 8) == 0)) {
                gp.lifeVfx.spawnFuseSpark(b.centerX + 8, b.centerY - 14, mineSpace);
            }
            if (b.fuseTicks <= 0) {
                if (toDetonate == null) toDetonate = new ArrayList<>();
                toDetonate.add(b);
            }
        }
        if (toDetonate != null) {
            for (PlacedBomb b : toDetonate) {
                if (!b.detonated) {
                    detonate(b);
                }
            }
            activeBombs.removeIf(b -> b.detonated);
        }

        Iterator<BlastAnim> bIt = activeBlasts.iterator();
        while (bIt.hasNext()) {
            BlastAnim a = bIt.next();
            if (a.mineSpace != mineSpace) continue;
            a.ticks++;
            if (a.isDone()) bIt.remove();
        }

        Iterator<ScorchDecal> sIt = scorches.iterator();
        while (sIt.hasNext()) {
            ScorchDecal s = sIt.next();
            if (s.mineSpace != mineSpace) continue;
            s.ticks++;
            if (s.ticks >= s.maxTicks) sIt.remove();
        }
    }

    private void detonate(PlacedBomb bomb) {
        bomb.detonated = true;
        totalDetonations++;
        lastBlastRocksDestroyed = 0;
        lastBlastEnemiesHit = 0;
        lastSelfDamageTaken = 0;

        gp.playSE(Sounds.SFX_BOMB_EXPLODE);
        if (gp.fighterCombat != null) {
            int shakeAmp = bomb.tier == 2 ? 12 : (bomb.tier == 1 ? 8 : 5);
            int shakeDur = bomb.tier == 2 ? 12 : (bomb.tier == 1 ? 8 : 5);
            gp.fighterCombat.vfx.triggerShake(shakeAmp, shakeDur);
        }

        activeBlasts.add(new BlastAnim(bomb.mineSpace, bomb.mapId, bomb.centerX, bomb.centerY, bomb.tier));
        scorches.add(new ScorchDecal(bomb.mineSpace, bomb.mapId, bomb.centerX, bomb.centerY, bomb.tier));
        if (gp.lifeVfx != null) {
            gp.lifeVfx.spawnBombDebris(bomb.centerX, bomb.centerY, bomb.tier, bomb.mineSpace);
        }

        // Chain-detonate any other lit bombs inside this blast radius!
        double tilePx = bomb.mineSpace ? 48.0 : gp.PlayerTileSize;
        double radiusPx = bomb.radiusTiles * tilePx;
        for (PlacedBomb other : activeBombs) {
            if (!other.detonated && other.mineSpace == bomb.mineSpace && other.mapId == bomb.mapId) {
                if (Math.hypot(other.centerX - bomb.centerX, other.centerY - bomb.centerY) <= radiusPx) {
                    other.fuseTicks = Math.min(other.fuseTicks, 4);
                }
            }
        }

        if (bomb.mineSpace) {
            detonateInMine(bomb, radiusPx);
        } else {
            detonateInOverworld(bomb, radiusPx);
        }
    }

    private void detonateInMine(PlacedBomb bomb, double radiusPx) {
        if (gp.mine == null || gp.mine.currentFloor == null) return;
        MineFloor floor = gp.mine.currentFloor;
        Player player = gp.player;

        // 1. Shatter rocks, veins, boulders & crates inside Euclidean tile radius
        int bestPickTier = gp.mine.getBestPickaxeTier(player);
        for (MineFloor.MineRock rk : floor.rocks) {
            if (!rk.alive) continue;
            double distTiles = Math.hypot(rk.col - bomb.tileCol, rk.row - bomb.tileRow);
            if (distTiles > bomb.radiusTiles) continue;

            // Cherry Bomb deals 18 structural damage (breaks everything except 1-shotting Volcanic Boulder's 24 HP);
            // Bomb & Mega Bomb instantly shatter ALL rocks, veins, Dense & Volcanic Boulders!
            int structDmg = (bomb.tier == 0) ? 18 : 999;
            rk.hp = Math.max(0, rk.hp - structDmg);
            rk.shakeTicks = 10;
            if (rk.hp <= 0) {
                rk.alive = false;
                gp.mine.rocksBroken++;
                lastBlastRocksDestroyed++;
                if (gp.lifeVfx != null) {
                    gp.lifeVfx.spawnMineRockBreak(rk, floor.stratum);
                }
                gp.mine.grantRockLoot(player, rk);
                if (floor.trySpawnLadderAt(rk.col, rk.row, Math.max(bestPickTier, bomb.tier))) {
                    gp.mine.laddersFound++;
                    if (gp.lifeVfx != null) {
                        gp.lifeVfx.spawnLadderReveal(floor.ladderCol, floor.ladderRow);
                    }
                    gp.playSE(Sounds.SFX_FANFARE);
                    if (gp.ui != null) {
                        gp.ui.addMessage("Blast revealed a Ladder Down!", new Color(255, 224, 96));
                    }
                }
            } else if (gp.lifeVfx != null) {
                gp.lifeVfx.spawnMineRockHit(rk, false, floor.stratum);
            }
        }

        // 2. Blast Mine enemies inside radius (routes through damageMineEnemy -> Guild & Ring on-kill triggers!)
        for (MineFloor.MineEnemy en : floor.enemies) {
            if (!en.alive) continue;
            double ex = (en.x + 24.0) - bomb.centerX;
            double ey = (en.y + 24.0) - bomb.centerY;
            double dist = Math.hypot(ex, ey);
            if (dist <= radiusPx + 22.0) {
                String kDir = Math.abs(ex) >= Math.abs(ey) ? (ex >= 0 ? "right" : "left") : (ey >= 0 ? "down" : "up");
                int dealt = gp.mine.damageMineEnemy(en, bomb.enemyDamage, kDir, 22);
                if (dealt > 0) {
                    lastBlastEnemiesHit++;
                    if (gp.lifeVfx != null) {
                        gp.lifeVfx.spawnCallout(en.x + 24, en.y + 2, "BOOM! -" + dealt,
                                new Color(255, 198, 78), true, true);
                    }
                }
            }
        }

        // 3. Fair Stardew-style self-damage (lessened by Defense & Dodge/Guard/Barrier/Veil — NEVER full zero inside blast!)
        double px = gp.mine.playerX + 24.0;
        double py = gp.mine.playerY + 24.0;
        double pDist = Math.hypot(px - bomb.centerX, py - bomb.centerY);
        if (pDist <= radiusPx + 8.0 && !player.invincible) {
            boolean braced = isPlayerBraced(true);
            int dmg = computeSelfBlastDamage(bomb, pDist, radiusPx, player.defense, braced);
            player.life = Math.max(0, player.life - dmg);
            player.invincible = true;
            player.invinciblecount = 16;
            lastSelfDamageTaken = dmg;
            gp.playSE(Sounds.SFX_DAMAGE);
            if (gp.lifeVfx != null) {
                gp.lifeVfx.spawnCallout(px, py - 18,
                        braced ? ("BRACED -" + dmg) : ("BLAST -" + dmg),
                        braced ? new Color(138, 232, 255) : new Color(255, 108, 96), true, true);
            }
            if (gp.ui != null) {
                gp.ui.addMessage((braced ? "Braced against bomb blast! -" : "Caught in bomb blast! -") + dmg + " HP",
                        braced ? new Color(168, 228, 255) : new Color(255, 118, 102));
            }
            if (player.life <= 0) {
                player.life = Math.max(1, player.maxLife / 2);
                gp.mine.exitMine();
                gp.advanceDay(true);
            }
        }
    }

    private void detonateInOverworld(PlacedBomb bomb, double radiusPx) {
        if (bomb.mapId != gp.currentMap) return;
        Player player = gp.player;
        int tile = gp.PlayerTileSize;

        // 1. Blast hostile Overworld monsters
        Entity[] monsters = gp.monster[gp.currentMap];
        for (int i = 0; i < monsters.length; i++) {
            Entity m = monsters[i];
            if (m == null || !m.alive || m.dying) continue;
            double mx = m.worldx + m.solidArea.x + m.solidArea.width * 0.5;
            double my = m.worldy + m.solidArea.y + m.solidArea.height * 0.5;
            double dx = mx - bomb.centerX;
            double dy = my - bomb.centerY;
            if (Math.hypot(dx, dy) <= radiusPx + 20.0) {
                String kDir = Math.abs(dx) >= Math.abs(dy) ? (dx >= 0 ? "right" : "left") : (dy >= 0 ? "down" : "up");
                int dealt = player.damageMonsterSkill(i, m, bomb.enemyDamage + m.defense, kDir, false, 22);
                if (dealt > 0) {
                    lastBlastEnemiesHit++;
                    if (gp.lifeVfx != null) {
                        gp.lifeVfx.spawnCallout(mx, my - 12, "BOOM! -" + dealt,
                                new Color(255, 198, 78), true, false);
                    }
                }
            }
        }

        // 2. Blast Overworld Trees & Heavy Resource Clumps (sparing NPCs, Stations, Placeables & Farm Crops!)
        if (gp.worldNodes != null) {
            Entity blastTool = new objectclass.objPickaxe(gp, bomb.tier >= 1 ? 2 : 1);
            Entity blastAxe = new objectclass.objCopperAxe(gp);
            for (WorldNode node : gp.worldNodes.getNodesForMap(gp.currentMap)) {
                if (!node.alive) continue;
                if (!(node instanceof TreeNode) && !(node instanceof ResourceClumpNode)) continue;
                double nx = node.worldx + tile * 0.5;
                double ny = node.worldy + tile * 0.5;
                if (node instanceof ResourceClumpNode) {
                    nx += tile * 0.5;
                    ny += tile * 0.5;
                }
                if (Math.hypot(nx - bomb.centerX, ny - bomb.centerY) <= radiusPx + 16.0) {
                    int hits = bomb.tier == 0 ? 2 : (bomb.tier == 1 ? 4 : 6);
                    for (int h = 0; h < hits && node.alive; h++) {
                        if (node instanceof ResourceClumpNode) {
                            ResourceClumpNode rc = (ResourceClumpNode) node;
                            Entity tool = (rc.kind == ResourceClumpNode.ClumpKind.HARDWOOD_STUMP) ? blastAxe : blastTool;
                            if (bomb.tier >= 1 || rc.kind == ResourceClumpNode.ClumpKind.DENSE_BOULDER) {
                                rc.onToolHit(player, tool);
                            }
                        } else {
                            node.onToolHit(player, blastAxe);
                        }
                    }
                    if (!node.alive) lastBlastRocksDestroyed++;
                }
            }
        }

        // 3. Fair Overworld self-damage (lessened, never zero if standing inside blast!)
        double px = player.worldx + player.solidArea.x + player.solidArea.width * 0.5;
        double py = player.worldy + player.solidArea.y + player.solidArea.height * 0.5;
        double pDist = Math.hypot(px - bomb.centerX, py - bomb.centerY);
        if (pDist <= radiusPx + 8.0 && !player.invincible) {
            boolean braced = isPlayerBraced(false);
            int dmg = computeSelfBlastDamage(bomb, pDist, radiusPx, player.defense, braced);
            player.life = Math.max(0, player.life - dmg);
            player.invincible = true;
            player.invinciblecount = 16;
            lastSelfDamageTaken = dmg;
            gp.playSE(Sounds.SFX_DAMAGE);
            if (gp.lifeVfx != null) {
                gp.lifeVfx.spawnCallout(px, py - 18,
                        braced ? ("BRACED -" + dmg) : ("BLAST -" + dmg),
                        braced ? new Color(138, 232, 255) : new Color(255, 108, 96), true, false);
            }
            if (gp.ui != null) {
                gp.ui.addMessage((braced ? "Braced against bomb blast! -" : "Caught in bomb blast! -") + dmg + " HP",
                        braced ? new Color(168, 228, 255) : new Color(255, 118, 102));
            }
        }
    }

    private boolean isPlayerBraced(boolean inMine) {
        boolean dodgingNow = inMine
                ? (gp.mine != null && gp.mine.dodgeTicks > 0)
                : (gp.player != null && gp.player.isDodgeInvincible());
        boolean fighterGuard = gp.fighterCombat != null && gp.fighterCombat.isGuarding();
        boolean scholarBarrier = gp.scholarCombat != null && gp.scholarCombat.isBarrierActive();
        boolean wandererVeil = gp.wandererCombat != null && gp.wandererCombat.isVeilActive();
        boolean skillInv = (gp.rangerCombat != null && gp.rangerCombat.isVaultInvincible())
                || (gp.scholarCombat != null && gp.scholarCombat.isBlinkInvincible())
                || (gp.wandererCombat != null && gp.wandererCombat.isSkillInvincible());
        return dodgingNow || fighterGuard || scholarBarrier || wandererVeil || skillInv;
    }

    /**
     * Stardew-balanced self-damage when standing inside a bomb blast:
     * - Scales with bomb tier (2 / 3 / 4) and outer-edge falloff (-1 at >60% radius).
     * - Mitigated gently by Defense (-defense / 5).
     * - Active Dodge / Guard / Barrier / Veil LESSENS blast damage by half (clamped >= 1 HP, never full 0!).
     */
    public static int computeSelfBlastDamage(PlacedBomb bomb, double distPx, double radiusPx,
                                             int playerDefense, boolean braced) {
        int raw = bomb.selfBaseDamage;
        if (distPx > radiusPx * 0.62 && raw > 1) {
            raw -= 1;
        }
        int afterDef = Math.max(1, raw - (playerDefense / 5));
        if (braced) {
            return Math.max(1, afterDef / 2);
        }
        return afterDef;
    }

    /** Collects dynamic flickering warm orange lights for lit Overworld bombs ({worldX, worldY, radius, style=1}). */
    public void collectOverworldLights(int mapId, List<int[]> out) {
        for (PlacedBomb b : activeBombs) {
            if (!b.mineSpace && !b.detonated && b.mapId == mapId) {
                out.add(new int[]{(int) Math.round(b.centerX), (int) Math.round(b.centerY), 115 + b.tier * 20, 1});
            }
        }
        for (BlastAnim a : activeBlasts) {
            if (!a.mineSpace && a.mapId == mapId && a.ticks < 12) {
                out.add(new int[]{(int) Math.round(a.centerX), (int) Math.round(a.centerY), 220 + a.scale * 24, 1});
            }
        }
    }

    /** Collects dynamic flickering warm lights for lit Mine bombs in screen coordinates ({sx, sy, radius}). */
    public void collectMineScreenLights(int ox, int oy, List<int[]> out) {
        for (PlacedBomb b : activeBombs) {
            if (b.mineSpace && !b.detonated) {
                out.add(new int[]{ox + (int) Math.round(b.centerX), oy + (int) Math.round(b.centerY), 105 + b.tier * 22});
            }
        }
        for (BlastAnim a : activeBlasts) {
            if (a.mineSpace && a.ticks < 12) {
                out.add(new int[]{ox + (int) Math.round(a.centerX), oy + (int) Math.round(a.centerY), 230 + a.scale * 26});
            }
        }
    }

    // ==================== RENDERING ====================

    public void drawOverworldLayer(Graphics2D g2, boolean underEntities) {
        drawLayer(g2, underEntities, false, 0, 0);
    }

    public void drawMineLayer(Graphics2D g2, boolean underEntities, int ox, int oy) {
        drawLayer(g2, underEntities, true, ox, oy);
    }

    private void drawLayer(Graphics2D g2, boolean underEntities, boolean mineSpace, int ox, int oy) {
        Composite oldComp = g2.getComposite();
        if (underEntities) {
            // 1. Fading scorch craters on floor
            for (ScorchDecal s : scorches) {
                if (s.mineSpace != mineSpace) continue;
                if (!mineSpace && s.mapId != gp.currentMap) continue;
                float alpha = s.ticks < s.maxTicks - 60 ? 0.92f
                        : Math.max(0f, 0.92f * (s.maxTicks - s.ticks) / 60f);
                BufferedImage img = CombatSpriteBank.loadBombVfx(s.spriteKey);
                if (img != null && alpha > 0.02f) {
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                    CombatSpriteBank.drawCenteredNearest(g2, img,
                            toScreenX(s.centerX, mineSpace, ox),
                            toScreenY(s.centerY, mineSpace, oy), s.scale);
                }
            }
            g2.setComposite(oldComp);

            // 2. Crisp pixel-dotted danger blast perimeter ring + lit bomb bodies!
            int tilePx = mineSpace ? 48 : gp.PlayerTileSize;
            for (PlacedBomb b : activeBombs) {
                if (b.mineSpace != mineSpace || b.detonated) continue;
                if (!mineSpace && b.mapId != gp.currentMap) continue;
                int sx = toScreenX(b.centerX, mineSpace, ox);
                int sy = toScreenY(b.centerY, mineSpace, oy);
                double radPx = b.radiusTiles * tilePx;
                boolean urgent = b.fuseTicks <= 36;
                int dots = b.tier == 2 ? 32 : (b.tier == 1 ? 24 : 18);
                double spin = gp.frameCount * (urgent ? 0.08 : 0.03);
                Color dotCol = urgent && ((b.fuseTicks / 4) % 2 == 0)
                        ? new Color(255, 228, 96, 235)
                        : new Color(255, 88, 62, urgent ? 225 : 165);
                for (int i = 0; i < dots; i++) {
                    double ang = spin + i * (Math.PI * 2.0 / dots);
                    int dx = ((int) Math.round(sx + Math.cos(ang) * radPx) / 2) * 2;
                    int dy = ((int) Math.round(sy + Math.sin(ang) * radPx) / 2) * 2;
                    g2.setColor(new Color(28, 22, 38, 200));
                    g2.fillRect(dx - 2, dy - 2, 7, 7);
                    g2.setColor(dotCol);
                    g2.fillRect(dx, dy, 3, 3);
                }
                int speedDiv = urgent ? 3 : 7;
                int frame = 1 + (int) (((b.maxFuseTicks - b.fuseTicks) / speedDiv) % 4);
                BufferedImage bombImg = CombatSpriteBank.loadBombVfx(b.spritePrefix + "_fuse_" + frame);
                CombatSpriteBank.drawCenteredNearest(g2, bombImg, sx, sy - 4, 2);
            }
        } else {
            // Over-entity multi-lobe 16-bit explosion animations!
            for (BlastAnim a : activeBlasts) {
                if (a.mineSpace != mineSpace) continue;
                if (!mineSpace && a.mapId != gp.currentMap) continue;
                BufferedImage img = CombatSpriteBank.loadBombVfx(a.prefix + "_" + a.frame1Based());
                if (img != null) {
                    CombatSpriteBank.drawCenteredNearest(g2, img,
                            toScreenX(a.centerX, mineSpace, ox),
                            toScreenY(a.centerY, mineSpace, oy), a.scale);
                }
            }
        }
        g2.setComposite(oldComp);
    }

    private int toScreenX(double wx, boolean mineSpace, int ox) {
        int shake = gp.fighterCombat != null ? gp.fighterCombat.vfx.screenShakeX : 0;
        if (mineSpace) return ox + (int) Math.round(wx) + shake;
        if (gp.cameraFollowingPlayer || gp.cameraFocusTarget == null) {
            return (int) Math.round(wx - gp.player.worldx + gp.player.screenX) + shake;
        }
        return (int) Math.round(wx - gp.cameraFocusTarget.worldx + gp.screenWidth / 2.0 - gp.PlayerTileSize / 2.0) + shake;
    }

    private int toScreenY(double wy, boolean mineSpace, int oy) {
        int shake = gp.fighterCombat != null ? gp.fighterCombat.vfx.screenShakeY : 0;
        if (mineSpace) return oy + (int) Math.round(wy) + shake;
        if (gp.cameraFollowingPlayer || gp.cameraFocusTarget == null) {
            return (int) Math.round(wy - gp.player.worldy + gp.player.screenY) + shake;
        }
        return (int) Math.round(wy - gp.cameraFocusTarget.worldy + gp.screenHeight / 2.0 - gp.PlayerTileSize / 2.0) + shake;
    }
}
