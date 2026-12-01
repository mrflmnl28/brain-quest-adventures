package world;

import entity.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import my2dgame.Gamepanel;

/**
 * Interactive Blacksmith Anvil & Geode Station placed in Hometown (Map 0).
 * Pressing [Enter/E] opens the Blacksmith Tool Upgrade & Geode Cracking screen.
 */
public class BlacksmithAnvilNode extends WorldNode {
    public BlacksmithAnvilNode(Gamepanel gp, String nodeId, int mapId, int tileCol, int tileRow) {
        super(gp, nodeId, mapId, tileCol, tileRow);
        this.name = "Blacksmith Forge";
        this.collision = true;
    }

    @Override
    public boolean onInteract(Player player) {
        gp.ui.openBlacksmith(0);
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

        g2.setColor(new Color(28, 22, 38, 72));
        g2.fillOval(x + 6, y + tile - 10, tile - 12, 10);
        g2.drawImage(objectclass.WorldPixelSprites.get("anvil_world", tile, tile), x, y, tile, tile, null);
    }
}
