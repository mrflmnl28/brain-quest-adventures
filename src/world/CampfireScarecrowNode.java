package world;

import entity.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import my2dgame.Gamepanel;
import objectclass.objPlaceableItem;

/**
 * Placeable utility objects: Campfire (warm glow + instant Cooking menu) and
 * Scarecrow (protects farm plots within an 8-tile radius).
 */
public class CampfireScarecrowNode extends PlaceableNode {
    public static final double SCARECROW_RADIUS = 8.9;
    private int animTick = 0;
    public int crowsScared = 0;

    public CampfireScarecrowNode(Gamepanel gp, String kind, int mapId, int tileCol, int tileRow) {
        super(gp, kind, mapId, tileCol, tileRow);
        this.name = isCampfire() ? objPlaceableItem.CAMPFIRE : objPlaceableItem.SCARECROW;
    }

    public boolean isCampfire() {
        return objPlaceableItem.KIND_CAMPFIRE.equals(kind);
    }

    public boolean protectsTile(int targetMapId, int targetCol, int targetRow) {
        if (isCampfire() || !alive || mapId != targetMapId) return false;
        return Math.hypot(targetCol - tileCol, targetRow - tileRow) <= SCARECROW_RADIUS;
    }

    @Override
    public void update() {
        super.update();
        animTick++;
    }

    @Override
    public boolean onInteract(Player player) {
        if (isCampfire()) {
            gp.ui.openCraftingMenu(1); // Open directly to Cooking tab
            gp.playSE(Sounclass.Sounds.SFX_SELECT);
            return true;
        }
        int covered = 0;
        if (gp.farmManager != null) {
            for (int dc = -8; dc <= 8; dc++) {
                for (int dr = -8; dr <= 8; dr++) {
                    if (Math.hypot(dc, dr) <= SCARECROW_RADIUS
                            && gp.farmManager.getPlot(mapId, tileCol + dc, tileRow + dr) != null) {
                        covered++;
                    }
                }
            }
        }
        gp.ui.addMessage("Scarecrow guards " + covered + " plot(s) — scared away " + crowsScared + " crow(s)!",
                new Color(246, 218, 128));
        gp.playSE(Sounclass.Sounds.SFX_SELECT);
        return true;
    }

    @Override
    public String serializeState() {
        return isCampfire() ? "1" : String.valueOf(crowsScared);
    }

    @Override
    public void applySerializedState(String state) {
        if (!isCampfire() && state != null && !state.isBlank()) {
            try {
                crowsScared = Math.max(0, Integer.parseInt(state.trim()));
            } catch (NumberFormatException ignored) {
            }
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        double sx = computeScreenX();
        double sy = computeScreenY();
        int tile = gp.PlayerTileSize;
        if (!isOnScreen(sx, sy, tile * 2)) return;

        int x = (int) Math.round(sx) + shakeDx();
        int y = (int) Math.round(sy);

        if (isCampfire()) {
            int flicker = (animTick / 8) % 2;
            g2.setColor(new Color(255, 148, 48, 50 + flicker * 14));
            g2.fillOval(x - 18, y - 14, tile + 36, tile + 28);
            g2.drawImage(objectclass.WorldPixelSprites.get(flicker == 0 ? "campfire_1" : "campfire_2", tile, tile),
                    x, y, tile, tile, null);
        } else {
            g2.setColor(new Color(28, 22, 38, 62));
            g2.fillOval(x + 12, y + tile - 10, tile - 24, 8);
            g2.drawImage(objectclass.WorldPixelSprites.get("scarecrow_world", tile, tile), x, y, tile, tile, null);
        }
    }
}
