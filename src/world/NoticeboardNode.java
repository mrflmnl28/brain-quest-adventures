package world;

import entity.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import my2dgame.Gamepanel;

/**
 * Interactive Optional Town Noticeboard placed in Hometown (Map 0).
 * Pressing [Enter/E] opens Weekly Special Orders & Optional Scholar Quiz Challenges.
 */
public class NoticeboardNode extends WorldNode {
    public NoticeboardNode(Gamepanel gp, String nodeId, int mapId, int tileCol, int tileRow) {
        super(gp, nodeId, mapId, tileCol, tileRow);
        this.name = "Town Noticeboard";
        this.collision = true;
    }

    @Override
    public boolean onInteract(Player player) {
        gp.ui.openNoticeboard(0);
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

        g2.drawImage(objectclass.WorldPixelSprites.get("noticeboard_world", tile, tile), x, y, tile, tile, null);
    }
}
