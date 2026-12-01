package world;

import entity.Entity;
import entity.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import my2dgame.Gamepanel;
import objectclass.objHardwood;
import objectclass.objLooseStone;
import systems.SkillSystem;

/**
 * 2x2 heavy obstacle gated by tool upgrade tier, modeled on StardewValley.TerrainFeatures.ResourceClump
 * (REA ref: ev_9b461579... stumpIndex, boulderIndex, width/height, health, shakeTimer).
 */
public class ResourceClumpNode extends WorldNode {
    public enum ClumpKind {
        HARDWOOD_STUMP,
        DENSE_BOULDER
    }

    public final ClumpKind kind;
    public final int requiredToolType;
    public final int requiredToolTier;
    public int health;
    public final int maxHealth;

    public ResourceClumpNode(Gamepanel gp, String nodeId, int mapId, int tileCol, int tileRow, ClumpKind kind) {
        super(gp, nodeId, mapId, tileCol, tileRow);
        this.kind = kind;
        this.collision = true;
        int tile = gp.PlayerTileSize;
        this.solidArea = new Rectangle(6, 10, tile * 2 - 12, tile * 2 - 16);
        this.solidAreaDefaultX = solidArea.x;
        this.solidAreaDefaultY = solidArea.y;
        this.solidAreax = solidArea.x;
        this.solidAreay = solidArea.y;

        if (kind == ClumpKind.HARDWOOD_STUMP) {
            this.name = "Large Hardwood Stump";
            this.requiredToolType = type_axe;
            this.requiredToolTier = 1; // Requires Copper Axe (Tier 1+)
            this.maxHealth = 12;
        } else {
            this.name = "Dense Island Boulder";
            this.requiredToolType = type_pickaxe;
            this.requiredToolTier = 1; // Requires Copper Pickaxe (Tier 1+)
            this.maxHealth = 16;
        }
        this.health = this.maxHealth;
    }

    @Override
    public boolean onToolHit(Player player, Entity tool) {
        if (!alive || tool == null) return false;
        shakeTimer = 10;

        if (tool.type != requiredToolType || tool.toolTier < requiredToolTier) {
            if (gp.lifeVfx != null) {
                gp.lifeVfx.spawnOverworldClumpHit(worldx, worldy, kind == ClumpKind.HARDWOOD_STUMP, true);
            }
            String needed = (kind == ClumpKind.HARDWOOD_STUMP)
                    ? "Copper Axe (Tier 1)" : "Copper Pickaxe (Tier 1)";
            gp.ui.addMessage("Clank! Needs " + needed + " to break " + name + ".", new Color(255, 186, 86));
            return true;
        }

        int damage = 4 + (tool.toolTier * 2);
        health = Math.max(0, health - damage);
        gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);

        if (health <= 0) {
            alive = false;
            collision = false;
            if (gp.lifeVfx != null) {
                gp.lifeVfx.spawnOverworldClumpBreak(worldx, worldy, kind == ClumpKind.HARDWOOD_STUMP);
            }
            if (kind == ClumpKind.HARDWOOD_STUMP) {
                spawnGroundDrop(new objHardwood(gp), 3, 24, 24);
                player.gainSkillXp(SkillSystem.FORAGING, 25);
                player.fieldJournal.recordClumpCleared();
                gp.ui.addMessage("Cleared Hardwood Stump! (+3 Hardwood)", new Color(248, 200, 112));
            } else {
                spawnGroundDrop(new objLooseStone(gp), 5, 24, 24);
                player.gainSkillXp(SkillSystem.MINING, 25);
                player.fieldJournal.recordClumpCleared();
                gp.ui.addMessage("Shattered Dense Boulder! (+5 Loose Stone)", new Color(190, 224, 255));
            }
        } else if (gp.lifeVfx != null) {
            gp.lifeVfx.spawnOverworldClumpHit(worldx, worldy, kind == ClumpKind.HARDWOOD_STUMP, false);
        }
        return true;
    }

    @Override
    public String serializeState() {
        return (alive ? "1" : "0") + "," + health;
    }

    @Override
    public void applySerializedState(String state) {
        if (state == null || state.isBlank()) return;
        String[] p = state.split(",");
        if (p.length >= 2) {
            alive = "1".equals(p[0]);
            health = Integer.parseInt(p[1]);
            collision = alive;
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        if (!alive) return;
        double sx = computeScreenX();
        double sy = computeScreenY();
        int tile = gp.PlayerTileSize;
        int w = tile * 2;
        int h = tile * 2;
        if (!isOnScreen(sx, sy, w + tile)) return;

        int x = (int) Math.round(sx) + shakeDx();
        int y = (int) Math.round(sy);

        g2.setColor(new Color(28, 22, 38, 76));
        g2.fillOval(x + 6, y + h - 22, w - 12, 20);

        String key = (kind == ClumpKind.HARDWOOD_STUMP) ? "clump_stump_32" : "clump_boulder_32";
        g2.drawImage(objectclass.WorldPixelSprites.get(key, w, h), x, y, w, h, null);
        if (kind == ClumpKind.DENSE_BOULDER && health < maxHealth) {
            double ratio = health / (double) Math.max(1, maxHealth);
            String crackKey = (ratio <= 0.45) ? "rock_crack_2" : "rock_crack_1";
            java.awt.image.BufferedImage crack = combat.CombatSpriteBank.loadLifeVfx(crackKey);
            combat.CombatSpriteBank.drawCenteredNearest(g2, crack, x + w / 2, y + h / 2, 3);
        }
        drawMiniHpBar(g2, x + 12, y + 4, w - 24, health, maxHealth);
    }
}
