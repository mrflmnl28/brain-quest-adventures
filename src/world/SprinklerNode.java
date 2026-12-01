package world;

import entity.Player;
import farming.HoeDirtPlot;
import java.awt.Color;
import java.awt.Graphics2D;
import my2dgame.Gamepanel;
import objectclass.objPlaceableItem;

/**
 * Automatic dawn farm Sprinkler (Basic = 4 cardinal neighbors, Quality = 8 surrounding neighbors).
 */
public class SprinklerNode extends PlaceableNode {
    public final boolean qualityTier;
    private int sprayAnimTicks = 0;

    public SprinklerNode(Gamepanel gp, boolean qualityTier, int mapId, int tileCol, int tileRow) {
        super(gp, qualityTier ? objPlaceableItem.KIND_QUALITY_SPRINKLER : objPlaceableItem.KIND_BASIC_SPRINKLER,
                mapId, tileCol, tileRow);
        this.qualityTier = qualityTier;
        this.name = qualityTier ? objPlaceableItem.QUALITY_SPRINKLER : objPlaceableItem.BASIC_SPRINKLER;
    }

    @Override
    public void update() {
        super.update();
        if (sprayAnimTicks > 0) {
            sprayAnimTicks--;
        }
    }

    /** Waters 4 cardinal (Basic) or 8 surrounding (Quality) tilled HoeDirtPlots on day rollover. */
    public int waterAdjacentPlots() {
        if (gp.farmManager == null) return 0;
        int watered = 0;
        int[][] offsets = qualityTier
                ? new int[][]{{-1, -1}, {0, -1}, {1, -1}, {-1, 0}, {1, 0}, {-1, 1}, {0, 1}, {1, 1}}
                : new int[][]{{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
        for (int[] off : offsets) {
            HoeDirtPlot plot = gp.farmManager.getPlot(mapId, tileCol + off[0], tileRow + off[1]);
            if (plot != null) {
                plot.water();
                watered++;
            }
        }
        if (watered > 0) {
            sprayAnimTicks = 90;
        }
        return watered;
    }

    @Override
    public void onNewDay() {
        waterAdjacentPlots();
    }

    @Override
    public boolean onInteract(Player player) {
        String coverage = qualityTier ? "8 surrounding tiles" : "4 cardinal tiles";
        gp.ui.addMessage(name + ": auto-waters " + coverage + " every dawn.", new Color(118, 212, 255));
        return true;
    }

    @Override
    public String serializeState() {
        return qualityTier ? "Q" : "B";
    }

    @Override
    public void applySerializedState(String state) {
        // tier encoded in kind
    }

    @Override
    public void draw(Graphics2D g2) {
        double sx = computeScreenX();
        double sy = computeScreenY();
        int tile = gp.PlayerTileSize;
        if (!isOnScreen(sx, sy, tile * 2)) return;

        int x = (int) Math.round(sx) + shakeDx();
        int y = (int) Math.round(sy);

        g2.setColor(new Color(28, 22, 38, 62));
        g2.fillOval(x + 12, y + tile - 12, tile - 24, 8);

        String key = qualityTier ? "sprinkler_quality_world" : "sprinkler_basic_world";
        g2.drawImage(objectclass.WorldPixelSprites.get(key, tile, tile), x, y, tile, tile, null);

        if (sprayAnimTicks > 0) {
            g2.setColor(new Color(128, 220, 255, 130));
            int r = 12 + (90 - sprayAnimTicks) % 18;
            g2.drawOval(x + tile / 2 - r, y + tile / 2 - r, r * 2, r * 2);
        }
    }
}
