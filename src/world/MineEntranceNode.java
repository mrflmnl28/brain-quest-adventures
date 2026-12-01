package world;

import entity.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import my2dgame.Gamepanel;

/**
 * Interactive Mine Shaft Entrance portal placed in the overworld (Maps 0 & 2).
 * Pressing [Enter/E] enters the Multi-Floor Mine or 5-floor Mine Elevator.
 */
public class MineEntranceNode extends WorldNode {
    public MineEntranceNode(Gamepanel gp, String nodeId, int mapId, int tileCol, int tileRow) {
        super(gp, nodeId, mapId, tileCol, tileRow);
        this.name = "Mine Shaft Entrance";
        this.collision = true;
    }

    @Override
    public boolean onInteract(Player player) {
        gp.mine.openMineEntrance();
        gp.playSE(8);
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

        g2.drawImage(objectclass.WorldPixelSprites.get("mine_entrance_world", tile, tile), x, y, tile, tile, null);
    }
}
