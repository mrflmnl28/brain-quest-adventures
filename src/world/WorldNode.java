package world;

import entity.Entity;
import entity.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import my2dgame.Gamepanel;

/**
 * Base class for interactive Stardew-inspired world terrain features (trees, clumps, forage, dig spots).
 * Extends Entity so Gamepanel Y-sorts and draws them seamlessly alongside the player, NPCs, and monsters.
 */
public abstract class WorldNode extends Entity {
    public final String nodeId;
    public final int mapId;
    public final int tileCol;
    public final int tileRow;
    public int shakeTimer = 0;

    protected WorldNode(Gamepanel gp, String nodeId, int mapId, int tileCol, int tileRow) {
        super(gp);
        this.nodeId = nodeId;
        this.mapId = mapId;
        this.tileCol = tileCol;
        this.tileRow = tileRow;
        this.type = type_worldNode;
        this.worldx = tileCol * gp.PlayerTileSize;
        this.worldy = tileRow * gp.PlayerTileSize;
        this.solidArea = new Rectangle(6, 10, gp.PlayerTileSize - 12, gp.PlayerTileSize - 14);
        this.solidAreaDefaultX = solidArea.x;
        this.solidAreaDefaultY = solidArea.y;
        this.solidAreax = solidArea.x;
        this.solidAreay = solidArea.y;
    }

    public Rectangle getWorldHitbox() {
        return new Rectangle(
                (int) worldx + solidArea.x,
                (int) worldy + solidArea.y,
                solidArea.width,
                solidArea.height);
    }

    public boolean isSolidCollider() {
        return alive && collision;
    }

    @Override
    public void update() {
        if (shakeTimer > 0) {
            shakeTimer--;
        }
    }

    /** Called when player swings an equipped tool/weapon intersecting this node. Returns true if handled. */
    public boolean onToolHit(Player player, Entity tool) {
        return false;
    }

    /** Called when player presses Enter adjacent to or overlapping this node. Returns true if handled. */
    public boolean onInteract(Player player) {
        return false;
    }

    /** Called once per morning/day rollover. */
    public void onNewDay() {
    }

    public abstract String serializeState();

    public abstract void applySerializedState(String state);

    protected double computeScreenX() {
        if (gp.cameraFollowingPlayer || gp.cameraFocusTarget == null) {
            return worldx - gp.player.worldx + gp.player.screenX;
        }
        return worldx - gp.cameraFocusTarget.worldx + gp.screenWidth / 2.0 - gp.PlayerTileSize / 2.0;
    }

    protected double computeScreenY() {
        if (gp.cameraFollowingPlayer || gp.cameraFocusTarget == null) {
            return worldy - gp.player.worldy + gp.player.screenY;
        }
        return worldy - gp.cameraFocusTarget.worldy + gp.screenHeight / 2.0 - gp.PlayerTileSize / 2.0;
    }

    protected boolean isOnScreen(double sx, double sy, int margin) {
        return sx + margin > 0 && sx - margin < gp.screenWidth
                && sy + margin > 0 && sy - margin < gp.screenHeight;
    }

    protected int shakeDx() {
        if (shakeTimer <= 0) return 0;
        return (shakeTimer % 4 < 2) ? -3 : 3;
    }

    protected void spawnGroundDrop(Entity item, int count, int offsetPxX, int offsetPxY) {
        if (item == null || count <= 0) return;
        item.amount = item.stackable ? count : 1;
        int slotsToSpawn = item.stackable ? 1 : count;
        for (int n = 0; n < slotsToSpawn; n++) {
            Entity drop = (n == 0) ? item : gp.eGenerator.getObject(item.name);
            if (drop == null) continue;
            if (item.stackable) drop.amount = count;
            for (int i = 0; i < gp.obj[mapId].length; i++) {
                if (gp.obj[mapId][i] == null) {
                    drop.worldx = Math.max(gp.PlayerTileSize, Math.min((gp.maxWorldCol - 2) * gp.PlayerTileSize,
                            worldx + offsetPxX + n * 8));
                    drop.worldy = Math.max(gp.PlayerTileSize, Math.min((gp.maxWorldRow - 2) * gp.PlayerTileSize,
                            worldy + offsetPxY));
                    gp.obj[mapId][i] = drop;
                    break;
                }
            }
        }
    }

    protected void drawMiniHpBar(Graphics2D g2, int x, int y, int width, int hp, int maxHp) {
        if (hp <= 0 || hp >= maxHp) return;
        g2.setColor(new Color(20, 20, 24, 210));
        g2.fillRect(x - 1, y - 1, width + 2, 7);
        int fill = Math.max(1, (int) Math.round(width * (hp / (double) maxHp)));
        g2.setColor(new Color(128, 214, 92));
        g2.fillRect(x, y, fill, 5);
    }
}
