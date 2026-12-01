package world;

import entity.Entity;
import entity.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import my2dgame.Gamepanel;

/**
 * Interactive wooden Shipping Bin modeled on StardewValley.Buildings.ShippingBin
 * (REA ref: ev_11723797... shipItem, openShippingBinLid).
 */
public class ShippingBinNode extends WorldNode {
    public int lidOpenTicks = 0;

    public ShippingBinNode(Gamepanel gp, String nodeId, int mapId, int tileCol, int tileRow) {
        super(gp, nodeId, mapId, tileCol, tileRow);
        this.name = "Shipping Bin";
        this.collision = true;
    }

    @Override
    public void update() {
        super.update();
        if (lidOpenTicks > 0) {
            lidOpenTicks--;
        }
    }

    @Override
    public boolean onInteract(Player player) {
        Entity active = player.getActiveHotbarItem();
        if (active == null) {
            int queued = gp.shipping.getQueuedValue();
            gp.ui.addMessage("Shipping Bin (" + queued + "g queued tonight). Hold a crop/item & press [Enter] to ship.",
                    new Color(246, 218, 128));
            return true;
        }
        if (!gp.shipping.canShip(active)) {
            gp.ui.addMessage("Cannot ship " + active.name + " — select crops, forage, or resources to ship.",
                    new Color(255, 186, 108));
            return true;
        }

        int earned = gp.shipping.shipItem(active, 1, gp.professions);
        if (active.stackable && active.amount > 1) {
            active.amount--;
        } else {
            player.inventory.remove(player.hotbarIndex);
        }
        lidOpenTicks = 28;
        shakeTimer = 8;
        gp.playSE(14);
        gp.ui.addMessage("Shipped " + active.name + " (+" + earned + "g overnight)!", new Color(255, 224, 96));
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

        int x = (int) Math.round(sx) + shakeDx();
        int y = (int) Math.round(sy);

        g2.setColor(new Color(28, 22, 38, 72));
        g2.fillOval(x + 4, y + tile - 10, tile - 8, 10);

        String key = (lidOpenTicks > 0) ? "shipping_bin_open" : "shipping_bin_closed";
        g2.drawImage(objectclass.WorldPixelSprites.get(key, tile, tile), x, y, tile, tile, null);
    }
}
