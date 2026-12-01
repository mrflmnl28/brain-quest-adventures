package world;

import Sounclass.Sounds;
import entity.Player;
import java.awt.Graphics2D;
import my2dgame.Gamepanel;

/**
 * Interactive Hometown Seed & Ranch Supply Stall placed at Map 0 (21, 22)
 * right beside the Shipping Bin and Water Trough.
 * Pressing [E/Enter] opens the scrollable 2-tab Farm & Ranch Shop (SEEDS & FARM / RANCH & PET).
 */
public class RanchSeedStallNode extends WorldNode {
    public RanchSeedStallNode(Gamepanel gp, String nodeId, int mapId, int tileCol, int tileRow) {
        super(gp, nodeId, mapId, tileCol, tileRow);
        this.name = "Seed & Ranch Supply Stall";
        this.collision = true;
    }

    @Override
    public boolean onInteract(Player player) {
        gp.ui.openRanchShop(0);
        gp.playSE(Sounds.SFX_SELECT);
        return true;
    }

    @Override
    public String serializeState() {
        return "1";
    }

    @Override
    public void applySerializedState(String state) {
        alive = true;
        collision = true;
    }

    @Override
    public void draw(Graphics2D g2) {
        double sx = computeScreenX();
        double sy = computeScreenY();
        int tile = gp.PlayerTileSize;
        if (!isOnScreen(sx, sy, tile * 2)) return;
        int x = (int) Math.round(sx);
        int y = (int) Math.round(sy);
        g2.drawImage(objectclass.WorldPixelSprites.get("ranch_seed_stall_world", tile, tile), x, y, tile, tile, null);
    }
}
