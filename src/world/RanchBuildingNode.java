package world;

import entity.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import my2dgame.Gamepanel;
import objectclass.WorldPixelSprites;
import ranch.RanchManager;

/**
 * Built 96x96 Ranch Structure (Chicken Coop at Map 0 (12,18) or Dairy Barn at Map 0 (15,18)).
 */
public class RanchBuildingNode extends WorldNode {
    public final boolean isCoop;

    public RanchBuildingNode(Gamepanel gp, String nodeId, int mapId, int tileCol, int tileRow, boolean isCoop) {
        super(gp, nodeId, mapId, tileCol, tileRow);
        this.isCoop = isCoop;
        this.name = isCoop ? "Chicken Coop" : "Dairy Barn";
        this.collision = true;
        int tile = gp.PlayerTileSize;
        // Solid footprint covers lower row of the 2x2 building cleanly so player can walk right up to the front door
        this.solidArea = new Rectangle(6, 10, tile * 2 - 12, tile - 12);
        this.solidAreaDefaultX = solidArea.x;
        this.solidAreaDefaultY = solidArea.y;
        this.solidAreax = solidArea.x;
        this.solidAreay = solidArea.y;
    }

    @Override
    public boolean onInteract(Player player) {
        if (!alive || gp.ranch == null) return false;
        shakeTimer = 6;
        gp.playSE(Sounclass.Sounds.SFX_SELECT);
        if (isCoop) {
            gp.ui.addMessage("Chicken Coop (" + gp.ranch.countChickens() + "/" + RanchManager.MAX_CHICKENS
                    + " Chickens) | Ranch Silo: " + gp.ranch.hayStock + " Hay.", new Color(255, 228, 134));
        } else {
            gp.ui.addMessage("Dairy Barn (" + gp.ranch.countCows() + "/" + RanchManager.MAX_COWS
                    + " Cows) | Ranch Silo: " + gp.ranch.hayStock + " Hay.", new Color(255, 228, 134));
        }
        return true;
    }

    @Override
    public String serializeState() {
        return "1";
    }

    @Override
    public void applySerializedState(String state) {
        // Rebuilt via RanchManager.syncBuildingsToWorld()
    }

    @Override
    public void draw(Graphics2D g2) {
        if (!alive) return;
        double sx = computeScreenX();
        double sy = computeScreenY();
        int tile = gp.PlayerTileSize;
        if (!isOnScreen(sx, sy, tile * 3)) return;
        int x = (int) Math.round(sx) + shakeDx();
        int y = (int) Math.round(sy);
        String key = isCoop ? "coop_96" : "barn_96";
        g2.drawImage(WorldPixelSprites.get(key, tile * 2, tile * 2), x, y - tile, tile * 2, tile * 2, null);
    }
}
