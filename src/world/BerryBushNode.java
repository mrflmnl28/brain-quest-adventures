package world;

import entity.Entity;
import entity.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import my2dgame.Gamepanel;
import objectclass.objDewberry;
import objectclass.objWildBerry;
import systems.SkillSystem;

/**
 * Interactive harvestable Berry Bush.
 * Starts laden with visible berries; pressing E (or Enter) next to the bush picks the berry
 * directly into the player's inventory and removes the berries from the bush sprite until next day.
 */
public class BerryBushNode extends WorldNode {
    public boolean hasBerries;
    public final boolean winterStyle;
    /** True when mounted atop a baked cliff-edge snow bush tile so we only overlay removable berries. */
    public final boolean overlayOnly;
    public final boolean convertedFromMap;

    public BerryBushNode(Gamepanel gp, String nodeId, int mapId, int tileCol, int tileRow,
                         boolean winterStyle, boolean overlayOnly, boolean convertedFromMap) {
        super(gp, nodeId, mapId, tileCol, tileRow);
        this.name = winterStyle ? "Winter Berry Bush" : "Berry Bush";
        this.hasBerries = true;
        this.winterStyle = winterStyle;
        this.overlayOnly = overlayOnly;
        this.convertedFromMap = convertedFromMap;
        this.collision = !overlayOnly;
        int tile = gp.PlayerTileSize;
        this.solidArea = new Rectangle(6, 10, tile - 12, tile - 14);
        this.solidAreaDefaultX = solidArea.x;
        this.solidAreaDefaultY = solidArea.y;
        this.solidAreax = solidArea.x;
        this.solidAreay = solidArea.y;
    }

    public boolean isModifiedFromDefault() {
        return !hasBerries;
    }

    @Override
    public boolean onInteract(Player player) {
        if (!alive) return false;
        if (!hasBerries) {
            shakeTimer = 6;
            gp.ui.addMessage("No berries left on this bush today.", new Color(210, 210, 210));
            return true;
        }
        Entity berry = winterStyle ? new objDewberry(gp) : new objWildBerry(gp);
        if (!player.canObtainItem(berry)) {
            gp.ui.addMessage("Backpack is full! Free a slot to pick berries.", new Color(255, 176, 98));
            return true;
        }
        hasBerries = false;
        shakeTimer = 10;
        gp.playSE(Sounclass.Sounds.SFX_ACTION_POP);
        player.gainSkillXp(SkillSystem.FORAGING, 4);
        player.fieldJournal.recordForageGathered();
        gp.ui.addMessage("Picked " + berry.name + "! (+4 Foraging XP)", new Color(184, 248, 152));
        return true;
    }

    @Override
    public void onNewDay() {
        if (alive) {
            hasBerries = true;
        }
    }

    @Override
    public String serializeState() {
        return hasBerries ? "1" : "0";
    }

    @Override
    public void applySerializedState(String state) {
        if (state == null || state.isBlank()) return;
        hasBerries = "1".equals(state.trim());
    }

    @Override
    public void draw(Graphics2D g2) {
        if (!alive) return;
        double sx = computeScreenX();
        double sy = computeScreenY();
        int tile = gp.PlayerTileSize;
        if (!isOnScreen(sx, sy, tile * 2)) return;
        drawAt(g2, (int) Math.round(sx) + shakeDx(), (int) Math.round(sy));
    }

    public void drawAt(Graphics2D g2, int x, int y) {
        if (!alive) return;
        int tile = gp.PlayerTileSize;
        if (overlayOnly) {
            if (hasBerries) {
                String ovKey = winterStyle ? "bush_winter_berries_overlay" : "bush_berries_overlay";
                g2.drawImage(objectclass.WorldPixelSprites.get(ovKey, tile, tile),
                        x, y, tile, tile, null);
            }
            return;
        }
        // Contact occlusion is baked tightly into the bottom of the bush sprite itself (zero floating shadow gap!)
        String key;
        if (winterStyle) {
            key = hasBerries ? "bush_winter_berries" : "bush_winter_empty";
        } else {
            key = hasBerries ? "bush_berries" : "bush_empty";
        }
        g2.drawImage(objectclass.WorldPixelSprites.get(key, tile, tile), x, y, tile, tile, null);
    }
}
