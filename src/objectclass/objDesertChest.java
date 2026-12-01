package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;
import java.util.ArrayList;

public class objDesertChest extends Entity {
    Gamepanel gp;
    public static final String objName = "Desert Chest";
    private ArrayList<Entity> lootItems;

    public objDesertChest(Gamepanel gp) {
        super(gp);
        this.gp = gp;
        type = type_obstacle;
        name = objName;
        image = WorldPixelSprites.get("chest_desert_closed", gp.PlayerTileSize, gp.PlayerTileSize);
        image2 = WorldPixelSprites.get("chest_desert_open", gp.PlayerTileSize, gp.PlayerTileSize);
        down1 = image;
        collision = true;
        lootItems = new ArrayList<>();

        solidArea.x = 0;
        solidArea.y = 16;
        solidArea.width = 48;
        solidArea.height = 38;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
    }

    public void addLoot(Entity loot) {
        if (loot != null) {
            lootItems.add(loot);
        }
    }

    public void setLoot(ArrayList<Entity> loots) {
        lootItems.clear();
        for (Entity loot : loots) {
            if (loot != null) {
                lootItems.add(loot);
            }
        }
    }

    public void interact() {
        gp.gameState = gp.dialoguestate;

        if (!opened) {
            int keyIndex = gp.player.searchItemInInventory(objDesertKey.objName);
            if (keyIndex != 999) {
                gp.playSE(14);

                StringBuilder sb = new StringBuilder();
                if (lootItems.isEmpty()) {
                    sb.append("You used a key to open the chest, but it's empty!");
                    down1 = image2;
                    opened = true;
                    Entity key = gp.player.inventory.get(keyIndex);
                    if (key.amount > 1) {
                        key.amount--;
                    } else {
                        gp.player.inventory.remove(keyIndex);
                    }
                } else {
                    sb.append("You used a key to open the chest and find:\n");
                    boolean canCarryAll = true;
                    int itemsAdded = 0;

                    int currentInventorySize = gp.player.inventory.size();
                    int maxInventorySize = gp.player.maxinventorySize;
                    int spaceAvailable = maxInventorySize - currentInventorySize;

                    ArrayList<Entity> itemsToAdd = new ArrayList<>();
                    for (Entity loot : lootItems) {
                        if (loot.stackable) {
                            int existingItemIndex = gp.player.searchItemInInventory(loot.name);
                            if (existingItemIndex != 999) {
                                itemsToAdd.add(loot);
                            } else if (spaceAvailable > 0) {
                                itemsToAdd.add(loot);
                                spaceAvailable--;
                            } else {
                                canCarryAll = false;
                            }
                        } else if (spaceAvailable > 0) {
                            itemsToAdd.add(loot);
                            spaceAvailable--;
                        } else {
                            canCarryAll = false;
                        }
                    }

                    if (canCarryAll) {
                        for (Entity loot : itemsToAdd) {
                            if (gp.player.canObtainItem(loot)) {
                                sb.append("- ").append(loot.name).append(" (Value: ").append(loot.value).append(")\n");
                                itemsAdded++;
                            }
                        }
                        down1 = image2;
                        opened = true;
                        Entity key = gp.player.inventory.get(keyIndex);
                        if (key.amount > 1) {
                            key.amount--;
                        } else {
                            gp.player.inventory.remove(keyIndex);
                        }
                    } else {
                        sb.append("But you cannot carry all the items!\nTry clearing some inventory space.");
                    }
                }
                gp.ui.currentdialogue = sb.toString();
            } else {
                gp.ui.currentdialogue = "You need a key to open this chest!";
            }
        } else {
            gp.ui.currentdialogue = "The chest is already open and empty!";
        }
    }
}