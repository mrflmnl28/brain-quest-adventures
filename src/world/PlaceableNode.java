package world;

import entity.Entity;
import entity.Player;
import my2dgame.Gamepanel;
import objectclass.objPlaceableItem;

/**
 * Base class for player-placed objects in the world (Storage Chest, Furnace,
 * Preserve Jar, Sprinklers, Campfire, Scarecrow).
 */
public abstract class PlaceableNode extends WorldNode {
    public final String kind;

    protected PlaceableNode(Gamepanel gp, String kind, int mapId, int tileCol, int tileRow) {
        super(gp, mapId + ":" + tileCol + ":" + tileRow, mapId, tileCol, tileRow);
        this.kind = kind;
        this.collision = true;
    }

    public String tileKey() {
        return mapId + ":" + tileCol + ":" + tileRow;
    }

    /** Whether this placeable can be safely picked back up into inventory with a tool hit. */
    public boolean canPickUp() {
        return true;
    }

    @Override
    public boolean onToolHit(Player player, Entity tool) {
        if (tool == null) return false;
        if (tool.type != type_axe && tool.type != type_hoe && tool.type != type_pickaxe) {
            return false;
        }
        if (!canPickUp()) {
            shakeTimer = 8;
            gp.ui.addMessage("Empty or finish " + name + " before picking it up.", new java.awt.Color(255, 196, 110));
            return true;
        }
        String itemName = objPlaceableItem.itemNameForKind(kind);
        Entity item = itemName != null ? gp.eGenerator.getObject(itemName) : null;
        if (item != null && !player.canObtainItem(item)) {
            spawnGroundDrop(item, 1, 0, 0);
        }
        gp.placeables.removeAt(mapId, tileCol, tileRow);
        gp.ui.addMessage("Picked up " + name + ".", new java.awt.Color(210, 232, 255));
        return true;
    }

    /** Full record format: kind|mapId|col|row|payload */
    public String serializeFull() {
        return kind + "|" + mapId + "|" + tileCol + "|" + tileRow + "|" + serializeState();
    }
}
