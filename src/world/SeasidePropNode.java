package world;

import entity.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import my2dgame.Gamepanel;

/**
 * Decorative & interactive coastal props for the Seaside Fishing Pier & Harbor
 * (Bait & Tackle Stall, Harbor Signpost, Iced Fish Crate, Bait Barrel,
 * Glowing Pier Lantern Post, Mooring Bollard, and Gently Bobbing Fishing Boat).
 */
public class SeasidePropNode extends WorldNode {
    public final String spriteKey;
    public final boolean doubleSize;
    public final boolean bobOnWaves;
    public final boolean warmGlow;
    public final int lightRadius;
    public final int lightOffsetX;
    public final int lightOffsetY;
    private final String interactText;

    public SeasidePropNode(Gamepanel gp, String nodeId, int mapId, int tileCol, int tileRow,
                           String displayName, String spriteKey, boolean doubleSize,
                           boolean bobOnWaves, boolean warmGlow, String interactText) {
        this(gp, nodeId, mapId, tileCol, tileRow, displayName, spriteKey, doubleSize, bobOnWaves,
                warmGlow, warmGlow ? (doubleSize ? 250 : 350) : 0,
                doubleSize ? 48 : 28, doubleSize ? -10 : 18, interactText);
    }

    public SeasidePropNode(Gamepanel gp, String nodeId, int mapId, int tileCol, int tileRow,
                           String displayName, String spriteKey, boolean doubleSize,
                           boolean bobOnWaves, boolean warmGlow, int lightRadius,
                           int lightOffsetX, int lightOffsetY, String interactText) {
        super(gp, nodeId, mapId, tileCol, tileRow);
        this.name = displayName;
        this.spriteKey = spriteKey;
        this.doubleSize = doubleSize;
        this.bobOnWaves = bobOnWaves;
        this.warmGlow = warmGlow;
        this.lightRadius = lightRadius;
        this.lightOffsetX = lightOffsetX;
        this.lightOffsetY = lightOffsetY;
        this.interactText = interactText;
        this.collision = !bobOnWaves;
        int tile = gp.PlayerTileSize;
        if (doubleSize) {
            this.solidArea = new Rectangle(6, 10, tile * 2 - 12, tile - 12);
        } else {
            this.solidArea = new Rectangle(8, 12, tile - 16, tile - 14);
        }
        this.solidAreaDefaultX = solidArea.x;
        this.solidAreaDefaultY = solidArea.y;
        this.solidAreax = solidArea.x;
        this.solidAreay = solidArea.y;
    }

    @Override
    public boolean onInteract(Player player) {
        if (!alive || interactText == null || interactText.isEmpty()) return false;
        shakeTimer = 6;
        gp.playSE(8);
        if ("forecast".equals(interactText)) {
            boolean rainy = gp.calendarWeather != null && gp.calendarWeather.isRainy();
            String msg = rainy
                    ? "Harbor Forecast: Rainy tide! Stormfin Salmon are biting!"
                    : "Harbor Forecast: Clear sea! Azure Tuna & Snapper biting!";
            gp.ui.addMessage(msg, new Color(156, 232, 255));
            gp.ui.openTackleShop();
        } else {
            gp.ui.addMessage(interactText, new Color(255, 232, 152));
        }
        return true;
    }

    @Override
    public String serializeState() {
        return "1";
    }

    @Override
    public void applySerializedState(String state) {
        // Static harbor prop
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
        if (bobOnWaves) {
            y += (int) Math.round(Math.sin(gp.frameCount * 0.055 + tileCol) * 2.5);
        }
        drawAt(g2, x, y);
    }

    public void drawAt(Graphics2D g2, int x, int y) {
        int tile = gp.PlayerTileSize;
        if (warmGlow && !doubleSize) {
            // Soft warm golden harbor lamp halo in daytime/dusk (night darkness punch-out handled by Lighting)
            g2.setColor(new Color(255, 214, 102, 34));
            g2.fillOval(x - 10, y - 14, tile + 20, tile + 14);
            g2.setColor(new Color(255, 236, 150, 44));
            g2.fillOval(x + 6, y - 2, tile - 12, tile - 14);
        }

        if (doubleSize) {
            // Anchor bottom row on tileRow, extending upward 1 tile for natural Y-sorting
            g2.drawImage(objectclass.WorldPixelSprites.get(spriteKey, tile * 2, tile * 2),
                    x, y - tile, tile * 2, tile * 2, null);
        } else {
            g2.drawImage(objectclass.WorldPixelSprites.get(spriteKey, tile, tile),
                    x, y, tile, tile, null);
        }
    }
}
