package world;

import entity.Entity;
import entity.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import my2dgame.Gamepanel;
import systems.SkillSystem;

/**
 * Daily wild forageable node (berries, mushrooms, herbs, loose stone).
 * Preserves itself on the ground when the player's backpack is full.
 */
public class ForageNode extends WorldNode {
    public final String itemName;
    private Entity visualPrototype;

    public ForageNode(Gamepanel gp, String nodeId, int mapId, int tileCol, int tileRow, String itemName) {
        super(gp, nodeId, mapId, tileCol, tileRow);
        this.itemName = itemName;
        this.name = itemName;
        this.collision = false;
        this.visualPrototype = gp.eGenerator.getObject(itemName);
    }

    @Override
    public boolean onInteract(Player player) {
        if (!alive) return false;
        boolean botanist = gp.professions != null && gp.professions.has("botanist");
        String targetName = botanist ? (itemName + " [Gold]") : itemName;
        Entity item = gp.eGenerator.getObject(targetName);
        if (item == null) {
            item = gp.eGenerator.getObject(itemName);
        }
        if (item == null) return false;
        if (botanist) {
            item.quality = 2;
        }
        boolean doubleForage = gp.professions != null && gp.professions.has("gatherer")
                && (Math.abs(tileCol * 31 + tileRow * 17 + gp.dayNumber * 13) % 5 == 0);
        if (doubleForage && item.stackable) {
            item.amount = 2;
        }
        if (!player.canObtainItem(item)) {
            gp.ui.addMessage("Backpack is full! " + itemName + " stays on the ground.", new Color(255, 170, 90));
            return true;
        }
        alive = false;
        int xp = (gp.professions != null && gp.professions.has("tracker")) ? 9 : 7;
        player.gainSkillXp(SkillSystem.FORAGING, xp);
        player.fieldJournal.recordForageGathered();
        gp.ui.addMessage("Foraged " + item.name + (doubleForage ? " x2" : "") + "! (+" + xp + " Foraging XP)",
                new Color(165, 250, 165));
        return true;
    }

    @Override
    public void onNewDay() {
        // Daily wild forage regrows overnight!
        alive = true;
    }

    @Override
    public String serializeState() {
        return alive ? "1" : "0";
    }

    @Override
    public void applySerializedState(String state) {
        if (state != null && !state.isBlank()) {
            alive = "1".equals(state.trim());
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        if (!alive) return;
        double sx = computeScreenX();
        double sy = computeScreenY();
        int tile = gp.PlayerTileSize;
        if (!isOnScreen(sx, sy, tile * 2)) return;

        int x = (int) Math.round(sx);
        int y = (int) Math.round(sy);
        g2.setColor(new Color(0, 0, 0, 56));
        g2.fillOval(x + 10, y + tile - 12, tile - 20, 9);
        if (visualPrototype == null) {
            visualPrototype = gp.eGenerator.getObject(itemName);
        }
        if (visualPrototype != null && visualPrototype.down1 != null) {
            g2.drawImage(visualPrototype.down1, x, y, tile, tile, null);
        }
    }
}
