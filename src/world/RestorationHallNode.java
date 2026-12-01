package world;

import entity.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import my2dgame.Gamepanel;

/**
 * Interactive Island Restoration Hall shrine/plaque placed in Hometown (Map 0).
 * Pressing [Enter/E] opens the 5-Wing Restoration Bundle & Minecart Fast-Travel screen.
 */
public class RestorationHallNode extends WorldNode {
    public RestorationHallNode(Gamepanel gp, String nodeId, int mapId, int tileCol, int tileRow) {
        super(gp, nodeId, mapId, tileCol, tileRow);
        this.name = "Island Restoration Hall";
        this.collision = true;
    }

    @Override
    public boolean onInteract(Player player) {
        gp.ui.openRestorationHall();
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
        g2.fillOval(x + 4, y + tile - 10, tile - 8, 10);

        g2.drawImage(objectclass.WorldPixelSprites.get("restoration_hall_world", tile, tile), x, y, tile, tile, null);

        // 5 crisp pixel-aligned wing completion stars along the gold frieze
        int done = gp.restoration != null ? gp.restoration.getCompletedWingCount() : 0;
        for (int i = 0; i < 5; i++) {
            int sx2 = x + 9 + i * 6;
            int sy2 = y + 9;
            g2.setColor(objectclass.PixelArtIcons.INK);
            g2.fillRect(sx2 - 1, sy2 - 1, 5, 5);
            g2.setColor(i < done ? new Color(0xFFF3A1) : new Color(0x393E52));
            g2.fillRect(sx2, sy2, 3, 3);
        }
    }
}
