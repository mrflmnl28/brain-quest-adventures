package world;

import entity.Entity;
import entity.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import my2dgame.Gamepanel;
import objectclass.objPlaceableItem;

/**
 * 24-slot placeable Storage Chest modeled on StardewValley.Objects.Chest
 * (REA ref: ev_3ff1a518... Chest, addItem, clearNulls, ShowMenu).
 */
public class StorageChestNode extends PlaceableNode {
    public static final int MAX_SLOTS = 24;
    public final ArrayList<Entity> items = new ArrayList<>();
    public int lidOpenTicks = 0;

    public StorageChestNode(Gamepanel gp, int mapId, int tileCol, int tileRow) {
        super(gp, objPlaceableItem.KIND_CHEST, mapId, tileCol, tileRow);
        this.name = objPlaceableItem.STORAGE_CHEST;
    }

    @Override
    public void update() {
        super.update();
        if (lidOpenTicks > 0) {
            lidOpenTicks--;
        }
    }

    @Override
    public boolean canPickUp() {
        return items.isEmpty();
    }

    @Override
    public boolean onInteract(Player player) {
        lidOpenTicks = 24;
        gp.ui.openChest(this);
        gp.playSE(8);
        return true;
    }

    public int countItem(String itemName) {
        int total = 0;
        for (Entity e : items) {
            if (e != null && itemName.equals(e.name)) {
                total += e.stackable ? Math.max(1, e.amount) : 1;
            }
        }
        return total;
    }

    /** Inserts an item (stacking if possible). Returns true if stored cleanly. */
    public boolean addItem(Entity item) {
        if (item == null || item.name == null) return false;
        Entity copy = gp.eGenerator.getObject(item.name);
        if (copy == null) return false;
        int qty = item.stackable ? Math.max(1, item.amount) : 1;
        copy.amount = qty;

        if (copy.stackable) {
            for (Entity existing : items) {
                if (existing != null && copy.name.equals(existing.name)) {
                    existing.amount += qty;
                    return true;
                }
            }
        }
        if (items.size() >= MAX_SLOTS) {
            return false;
        }
        items.add(copy);
        return true;
    }

    /** Quick-stores an entire stack from the player's backpack slot into this chest. */
    public boolean depositFromPlayer(Player player, int invIndex) {
        if (player == null || invIndex < 0 || invIndex >= player.inventory.size()) return false;
        Entity item = player.inventory.get(invIndex);
        if (item == null) return false;
        if (!addItem(item)) {
            gp.ui.addMessage("Chest is full (" + MAX_SLOTS + " slots)!", new Color(255, 175, 96));
            return false;
        }
        player.inventory.remove(invIndex);
        if (player.currentWeapon == item) {
            player.currentWeapon = findFallbackWeapon(player);
            if (player.currentWeapon != null) player.attack = player.getAttack();
        }
        if (player.currentShield == item) {
            player.currentShield = findFallbackShield(player);
            if (player.currentShield != null) player.defense = player.getDefense();
        }
        if (player.currentLight == item) {
            player.currentLight = null;
            player.lightUpdated = true;
        }
        player.pruneUnequippedRings();
        gp.playSE(Sounclass.Sounds.SFX_SELECT);
        return true;
    }

    /** Quick-withdraws a slot from this chest into the player's backpack. */
    public boolean withdrawToPlayer(Player player, int chestIndex) {
        if (player == null || chestIndex < 0 || chestIndex >= items.size()) return false;
        Entity item = items.get(chestIndex);
        if (item == null) return false;
        if (!player.canObtainItem(item)) {
            gp.ui.addMessage("Backpack is full!", new Color(255, 175, 96));
            return false;
        }
        items.remove(chestIndex);
        gp.playSE(8);
        return true;
    }

    private Entity findFallbackWeapon(Player player) {
        for (Entity e : player.inventory) {
            if (e != null && e.isEquippableToolOrWeapon()) return e;
        }
        return player.currentWeapon;
    }

    private Entity findFallbackShield(Player player) {
        for (Entity e : player.inventory) {
            if (e != null && e.type == type_shield) return e;
        }
        return player.currentShield;
    }

    @Override
    public String serializeState() {
        StringBuilder sb = new StringBuilder();
        for (Entity e : items) {
            if (e == null || e.name == null) continue;
            if (sb.length() > 0) sb.append(',');
            String safeName = e.name.replace('|', ' ').replace(';', ' ').replace(',', ' ').replace('*', ' ');
            int qty = e.stackable ? Math.max(1, e.amount) : 1;
            sb.append(safeName).append('*').append(qty);
        }
        return sb.toString();
    }

    @Override
    public void applySerializedState(String state) {
        items.clear();
        if (state == null || state.isBlank()) return;
        for (String token : state.split(",")) {
            int star = token.lastIndexOf('*');
            if (star <= 0) continue;
            String itemName = token.substring(0, star).trim();
            int qty = 1;
            try {
                qty = Math.max(1, Integer.parseInt(token.substring(star + 1).trim()));
            } catch (NumberFormatException ignored) {
            }
            Entity obj = gp.eGenerator.getObject(itemName);
            if (obj != null && items.size() < MAX_SLOTS) {
                obj.amount = obj.stackable ? qty : 1;
                items.add(obj);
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

        g2.setColor(new Color(28, 22, 38, 72));
        g2.fillOval(x + 5, y + tile - 10, tile - 10, 10);

        String key = (lidOpenTicks > 0) ? "chest_open" : "chest_closed";
        g2.drawImage(objectclass.WorldPixelSprites.get(key, tile, tile), x, y, tile, tile, null);

        // Crisp pixel fill indicator when chest holds items
        if (!items.isEmpty()) {
            g2.setColor(objectclass.PixelArtIcons.INK);
            g2.fillRect(x + tile - 12, y + 3, 9, 9);
            g2.setColor(new Color(0x9EE864));
            g2.fillRect(x + tile - 9, y + 6, 3, 3);
        }
    }
}
