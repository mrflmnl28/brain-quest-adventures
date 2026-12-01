package world;

import entity.Entity;
import entity.Player;
import java.awt.Color;
import java.awt.Rectangle;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import my2dgame.Gamepanel;
import objectclass.objPlaceableItem;

/**
 * Manages all dynamically player-placed world containers, machines, sprinklers, and utility nodes
 * across all maps, handling placement validation, 60 Hz ticks, collisions, dawn rollovers, and Derby persistence.
 */
public class PlaceableManager {
    private final Gamepanel gp;
    private final Map<String, PlaceableNode> placed = new LinkedHashMap<>();

    public PlaceableManager(Gamepanel gp) {
        this.gp = gp;
    }

    public void clear() {
        placed.clear();
    }

    public int count() {
        return placed.size();
    }

    public PlaceableNode getAt(int mapId, int col, int row) {
        return placed.get(mapId + ":" + col + ":" + row);
    }

    public PlaceableNode removeAt(int mapId, int col, int row) {
        return placed.remove(mapId + ":" + col + ":" + row);
    }

    /** Places a PlaceableItem from the player's hotbar onto the tile ahead of the player. */
    public PlaceableNode placeFromPlayer(Player player, Entity placeableItem) {
        if (player == null || placeableItem == null || placeableItem.type != placeableItem.type_placeable) {
            return null;
        }
        int[] target = computeTargetTile(player);
        int col = target[0], row = target[1];
        // Special case: Tree Tapper attaches directly onto a mature TreeNode!
        if (objPlaceableItem.KIND_TAPPER.equals(placeableItem.placeableKind)) {
            TreeNode tree = (gp.worldNodes != null) ? gp.worldNodes.findMatureTreeNear(gp.currentMap, col, row) : null;
            if (tree != null && tree.attachTapper(player)) {
                return new CampfireScarecrowNode(gp, objPlaceableItem.KIND_CAMPFIRE, gp.currentMap, col, row); // non-null signal consumed by Player
            }
            if (tree == null) {
                gp.ui.addMessage("Face a mature Tree and press [Space/J] or [Enter] to attach a Tapper!",
                        new Color(255, 198, 112));
            }
            return null;
        }
        // Special case: Crab Pot places directly on adjacent fishable water tiles!
        if (objPlaceableItem.KIND_CRAB_POT.equals(placeableItem.placeableKind)) {
            int wCol = col, wRow = row;
            boolean okWater = gp.fishing != null && gp.fishing.isFishableWaterTile(gp.currentMap, wCol, wRow)
                    && getAt(gp.currentMap, wCol, wRow) == null;
            if (!okWater && gp.fishing != null) {
                // Allow stepping 1 extra tile across pier railing onto water
                int dx = "left".equals(player.direction) ? -1 : ("right".equals(player.direction) ? 1 : 0);
                int dy = "up".equals(player.direction) ? -1 : ("down".equals(player.direction) ? 1 : 0);
                if (gp.fishing.isFishableWaterTile(gp.currentMap, wCol + dx, wRow + dy)
                        && getAt(gp.currentMap, wCol + dx, wRow + dy) == null) {
                    wCol += dx;
                    wRow += dy;
                    okWater = true;
                }
            }
            if (!okWater) {
                gp.ui.addMessage("Face coastal or pond water to place a Crab Pot!", new Color(156, 224, 255));
                return null;
            }
            PlaceableNode pot = new CrabPotNode(gp, gp.currentMap, wCol, wRow);
            placed.put(pot.tileKey(), pot);
            gp.playSE(Sounclass.Sounds.SFX_CRAB_POT);
            gp.ui.addMessage("Placed Crab Pot! Press [Enter] with Bait to load it.", new Color(148, 236, 255));
            return pot;
        }
        if (!canPlaceAt(gp.currentMap, col, row)) {
            gp.ui.addMessage("Cannot place " + placeableItem.name + " here — find an open walkable tile.",
                    new Color(255, 178, 102));
            return null;
        }
        PlaceableNode node = createNode(placeableItem.placeableKind, gp.currentMap, col, row);
        if (node == null) return null;
        placed.put(node.tileKey(), node);
        gp.playSE(Sounclass.Sounds.SFX_SELECT);
        gp.ui.addMessage("Placed " + node.name + "!", new Color(172, 246, 168));
        return node;
    }

    /** Direct placement helper for tests or deserialization. */
    public PlaceableNode placeDirect(String kind, int mapId, int col, int row) {
        PlaceableNode node = createNode(kind, mapId, col, row);
        if (node == null) return null;
        placed.put(node.tileKey(), node);
        return node;
    }

    public PlaceableNode createNode(String kind, int mapId, int col, int row) {
        if (kind == null) return null;
        switch (kind) {
            case objPlaceableItem.KIND_CHEST:
                return new StorageChestNode(gp, mapId, col, row);
            case objPlaceableItem.KIND_FURNACE:
                return new MachineNode(gp, objPlaceableItem.KIND_FURNACE, mapId, col, row);
            case objPlaceableItem.KIND_PRESERVE_JAR:
                return new MachineNode(gp, objPlaceableItem.KIND_PRESERVE_JAR, mapId, col, row);
            case objPlaceableItem.KIND_BASIC_SPRINKLER:
                return new SprinklerNode(gp, false, mapId, col, row);
            case objPlaceableItem.KIND_QUALITY_SPRINKLER:
                return new SprinklerNode(gp, true, mapId, col, row);
            case objPlaceableItem.KIND_CAMPFIRE:
                return new CampfireScarecrowNode(gp, objPlaceableItem.KIND_CAMPFIRE, mapId, col, row);
            case objPlaceableItem.KIND_SCARECROW:
                return new CampfireScarecrowNode(gp, objPlaceableItem.KIND_SCARECROW, mapId, col, row);
            case objPlaceableItem.KIND_KEG:
                return new MachineNode(gp, objPlaceableItem.KIND_KEG, mapId, col, row);
            case objPlaceableItem.KIND_SEED_MAKER:
                return new MachineNode(gp, objPlaceableItem.KIND_SEED_MAKER, mapId, col, row);
            case objPlaceableItem.KIND_MAYO_MACHINE:
                return new MachineNode(gp, objPlaceableItem.KIND_MAYO_MACHINE, mapId, col, row);
            case objPlaceableItem.KIND_CHEESE_PRESS:
                return new MachineNode(gp, objPlaceableItem.KIND_CHEESE_PRESS, mapId, col, row);
            case objPlaceableItem.KIND_CRAB_POT:
                return new CrabPotNode(gp, mapId, col, row);
            default:
                return null;
        }
    }

    /** Returns the first placed Scarecrow guarding (mapId, col, row) within 8.9 tiles, or null. */
    public CampfireScarecrowNode findProtectingScarecrow(int mapId, int col, int row) {
        for (PlaceableNode node : placed.values()) {
            if (node instanceof CampfireScarecrowNode) {
                CampfireScarecrowNode sc = (CampfireScarecrowNode) node;
                if (sc.protectsTile(mapId, col, row)) {
                    return sc;
                }
            }
        }
        return null;
    }

    public int[] computeTargetTile(Player player) {
        int tile = gp.PlayerTileSize;
        int col = (int) Math.floor((player.worldx + player.solidArea.x + player.solidArea.width / 2.0) / tile);
        int row = (int) Math.floor((player.worldy + player.solidArea.y + player.solidArea.height / 2.0) / tile);
        switch (player.direction) {
            case "up": row -= 1; break;
            case "down": row += 1; break;
            case "left": col -= 1; break;
            case "right": col += 1; break;
            default: row += 1; break;
        }
        return new int[]{col, row};
    }

    public boolean canPlaceAt(int mapId, int col, int row) {
        if (col < 0 || col >= gp.maxWorldCol || row < 0 || row >= gp.maxWorldRow) return false;
        if (getAt(mapId, col, row) != null) return false;
        int tileId = gp.tileM.mapTileNum[mapId][col][row];
        if (tileId < 0 || tileId >= gp.tileM.tile.length) return false;
        tiles.Tiles t = gp.tileM.tile[tileId];
        if (t == null || t.collision) return false;
        int tile = gp.PlayerTileSize;
        Rectangle rect = new Rectangle(col * tile + 4, row * tile + 4, tile - 8, tile - 8);
        if (gp.worldNodes != null && gp.worldNodes.checkSolidCollision(gp.player, rect)) {
            return false;
        }
        // Don't place directly on top of a planted crop
        if (gp.farmManager != null) {
            farming.HoeDirtPlot plot = gp.farmManager.getPlot(mapId, col, row);
            if (plot != null && plot.hasCrop()) return false;
        }
        return true;
    }

    /** Ticks all placed machines across all maps every 60 Hz frame so off-map furnaces keep smelting! */
    public void updateAll() {
        for (PlaceableNode node : placed.values()) {
            if (node.alive) {
                node.update();
            }
        }
    }

    public void onNewDay() {
        for (PlaceableNode node : placed.values()) {
            if (node.alive) {
                node.onNewDay();
            }
        }
    }

    public void collectDrawableEntities(int mapId, List<Entity> out) {
        for (PlaceableNode node : placed.values()) {
            if (node.alive && node.mapId == mapId) {
                out.add(node);
            }
        }
    }

    /** Collects dynamic player-placed light emitters (Campfires & active Furnaces) as {wx, wy, radius, style}. */
    public void collectWorldLights(int mapId, List<int[]> out) {
        int half = gp.PlayerTileSize / 2;
        for (PlaceableNode node : placed.values()) {
            if (!node.alive || node.mapId != mapId) continue;
            if (node instanceof CampfireScarecrowNode && ((CampfireScarecrowNode) node).isCampfire()) {
                out.add(new int[]{(int) Math.round(node.worldx) + half, (int) Math.round(node.worldy) + half, 240, 1});
            } else if (node instanceof MachineNode) {
                MachineNode m = (MachineNode) node;
                if (m.isFurnace() && m.state == MachineNode.State.PROCESSING) {
                    out.add(new int[]{(int) Math.round(node.worldx) + half, (int) Math.round(node.worldy) + half, 195, 1});
                }
            }
        }
    }

    public boolean checkSolidCollision(Entity mover, Rectangle nextBounds) {
        for (PlaceableNode node : placed.values()) {
            if (node.mapId == gp.currentMap && node.isSolidCollider()
                    && nextBounds.intersects(node.getWorldHitbox())) {
                return true;
            }
        }
        return false;
    }

    public boolean handleInteract(Player player, Rectangle interactBox) {
        Rectangle waterReach = new Rectangle(interactBox.x - 16, interactBox.y - 16,
                interactBox.width + 32, interactBox.height + 32);
        for (PlaceableNode node : placed.values()) {
            if (node.mapId != gp.currentMap || !node.alive) continue;
            Rectangle check = (node instanceof CrabPotNode) ? waterReach : interactBox;
            if (check.intersects(node.getWorldHitbox())) {
                if (node.onInteract(player)) {
                    return true;
                }
            }
        }
        return false;
    }

    public int handleToolSwing(Player player, Entity tool, Rectangle attackBox, java.util.Set<Entity> alreadyHit) {
        if (tool == null) return 0;
        int hits = 0;
        // Iterate snapshot because picking up a placeable removes it from the map
        java.util.List<PlaceableNode> snapshot = new java.util.ArrayList<>(placed.values());
        for (PlaceableNode node : snapshot) {
            if (node.mapId != gp.currentMap || !node.alive || alreadyHit.contains(node)) continue;
            if (attackBox.intersects(node.getWorldHitbox())) {
                alreadyHit.add(node);
                if (node.onToolHit(player, tool)) {
                    hits++;
                }
            }
        }
        return hits;
    }

    public String serializeAll() {
        StringBuilder sb = new StringBuilder();
        for (PlaceableNode node : placed.values()) {
            if (!node.alive) continue;
            if (sb.length() > 0) sb.append(';');
            sb.append(node.serializeFull());
        }
        return sb.toString();
    }

    public void deserializeAll(String data) {
        placed.clear();
        if (data == null || data.isBlank()) return;
        for (String record : data.split(";")) {
            String[] p = record.split("\\|", 5);
            if (p.length < 4) continue;
            try {
                String kind = p[0].trim();
                int mapId = Integer.parseInt(p[1].trim());
                int col = Integer.parseInt(p[2].trim());
                int row = Integer.parseInt(p[3].trim());
                String payload = p.length >= 5 ? p[4] : "";
                PlaceableNode node = createNode(kind, mapId, col, row);
                if (node != null) {
                    node.applySerializedState(payload);
                    placed.put(node.tileKey(), node);
                }
            } catch (Exception ignored) {
            }
        }
    }
}
