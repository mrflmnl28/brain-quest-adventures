package ranch;

import Sounclass.Sounds;
import entity.Entity;
import entity.Player;
import java.awt.Color;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import my2dgame.Gamepanel;
import objectclass.objAnimalProduct;
import objectclass.objMilkPail;
import world.RanchBuildingNode;

/**
 * Central Ranch & Pet Manager for Pillar 3:
 * - Coop at Map 0 (12, 18) housing up to 4 Chickens (White & Brown)
 * - Barn at Map 0 (15, 18) housing up to 4 Dairy Cows (White & Brown)
 * - Ranch Hay Silo + sunny meadow grazing vs rainy/winter Hay consumption
 * - Loyal Pet Companion (Dog or Cat) + Pet Water Bowl at Map 0 (23, 22)
 */
public class RanchManager {
    public static final int COOP_COL = 14;
    public static final int COOP_ROW = 17;
    public static final int BARN_COL = 18;
    public static final int BARN_ROW = 17;
    public static final int PET_BOWL_COL = 23;
    public static final int PET_BOWL_ROW = 22;

    public static final int COOP_COST = 800;
    public static final int BARN_COST = 1500;
    public static final int CHICKEN_COST = 250;
    public static final int COW_COST = 500;
    public static final int MILK_PAIL_COST = 450;
    public static final int HAY_PACK_COST = 100; // 5 Hay bundles (20g each)
    public static final int MAX_CHICKENS = 4;
    public static final int MAX_COWS = 4;

    private static final String[] CHICKEN_NAMES = {"Clover", "Nugget", "Sunny", "Pippin"};
    private static final String[] COW_NAMES = {"Daisy", "Buttercup", "Maple", "Bessie"};

    private final Gamepanel gp;
    public boolean coopBuilt = false;
    public boolean barnBuilt = false;
    public int hayStock = 8; // Starter hay courtesy of the village carpenter
    public boolean petBowlFilled = false;
    public final List<FarmAnimal> animals = new ArrayList<>();
    public final PetCompanion pet;

    public RanchManager(Gamepanel gp) {
        this.gp = gp;
        this.pet = new PetCompanion(gp);
    }

    public void reset() {
        coopBuilt = false;
        barnBuilt = false;
        hayStock = 8;
        petBowlFilled = false;
        animals.clear();
        pet.deserialize("");
    }

    public int countChickens() {
        int c = 0;
        for (FarmAnimal a : animals) if (a.isChicken()) c++;
        return c;
    }

    public int countCows() {
        int c = 0;
        for (FarmAnimal a : animals) if (a.isCow()) c++;
        return c;
    }

    public List<FarmAnimal> getAnimals() {
        return Collections.unmodifiableList(animals);
    }

    public boolean hasAnyFiveHeartAnimal() {
        for (FarmAnimal a : animals) {
            if (a.getHearts() >= 5) return true;
        }
        return false;
    }

    public boolean buildCoop(Player player) {
        if (coopBuilt) {
            gp.ui.addMessage("Your Chicken Coop is already built on the West Meadow!", new Color(246, 224, 134));
            return false;
        }
        if (player.coin < COOP_COST) {
            gp.ui.addMessage("Need " + COOP_COST + "g to build the Chicken Coop.", new Color(255, 152, 128));
            return false;
        }
        player.coin -= COOP_COST;
        coopBuilt = true;
        syncBuildingsToWorld();
        gp.playSE(Sounds.SFX_FANFARE);
        gp.ui.addMessage("Built Chicken Coop on the West Meadow! Holds up to 4 Chickens.", new Color(165, 250, 165));
        return true;
    }

    public boolean buildBarn(Player player) {
        if (barnBuilt) {
            gp.ui.addMessage("Your Dairy Barn is already built on the West Meadow!", new Color(246, 224, 134));
            return false;
        }
        if (player.coin < BARN_COST) {
            gp.ui.addMessage("Need " + BARN_COST + "g to build the Dairy Barn.", new Color(255, 152, 128));
            return false;
        }
        player.coin -= BARN_COST;
        barnBuilt = true;
        syncBuildingsToWorld();
        gp.playSE(Sounds.SFX_FANFARE);
        gp.ui.addMessage("Built Dairy Barn on the West Meadow! Holds up to 4 Dairy Cows.", new Color(165, 250, 165));
        return true;
    }

    public boolean buyChicken(Player player, boolean brown) {
        if (!coopBuilt) {
            gp.ui.addMessage("Build the Chicken Coop first (800g)!", new Color(255, 178, 112));
            return false;
        }
        int count = countChickens();
        if (count >= MAX_CHICKENS) {
            gp.ui.addMessage("Your Coop is full (4/4 Chickens)!", new Color(255, 178, 112));
            return false;
        }
        if (player.coin < CHICKEN_COST) {
            gp.ui.addMessage("Need " + CHICKEN_COST + "g for a Chicken.", new Color(255, 152, 128));
            return false;
        }
        player.coin -= CHICKEN_COST;
        String sp = brown ? FarmAnimal.SPECIES_BROWN_CHICKEN : FarmAnimal.SPECIES_WHITE_CHICKEN;
        String nm = CHICKEN_NAMES[count % CHICKEN_NAMES.length];
        FarmAnimal ch = new FarmAnimal(gp, "chick_" + (count + 1) + "_" + (brown ? "b" : "w"),
                sp, nm, COOP_COL + (count % 3) - 1, COOP_ROW + 1);
        animals.add(ch);
        gp.playSE(Sounds.SFX_ANIMAL_CHICK);
        gp.ui.addMessage(nm + " moved into the West Meadow Coop! Pet daily for Large Eggs!",
                new Color(255, 228, 112));
        return true;
    }

    public boolean buyCow(Player player, boolean brown) {
        if (!barnBuilt) {
            gp.ui.addMessage("Build the Dairy Barn first (1500g)!", new Color(255, 178, 112));
            return false;
        }
        int count = countCows();
        if (count >= MAX_COWS) {
            gp.ui.addMessage("Your Barn is full (4/4 Dairy Cows)!", new Color(255, 178, 112));
            return false;
        }
        if (player.coin < COW_COST) {
            gp.ui.addMessage("Need " + COW_COST + "g for a Dairy Cow.", new Color(255, 152, 128));
            return false;
        }
        player.coin -= COW_COST;
        String sp = brown ? FarmAnimal.SPECIES_BROWN_COW : FarmAnimal.SPECIES_WHITE_COW;
        String nm = COW_NAMES[count % COW_NAMES.length];
        FarmAnimal cow = new FarmAnimal(gp, "cow_" + (count + 1) + "_" + (brown ? "b" : "w"),
                sp, nm, BARN_COL + (count % 3) - 1, BARN_ROW + 1);
        animals.add(cow);
        gp.playSE(Sounds.SFX_ANIMAL_COW);
        gp.ui.addMessage(nm + " moved into the West Meadow Barn! Milk with a Milk Pail!",
                new Color(255, 228, 112));
        return true;
    }

    public boolean buyMilkPail(Player player) {
        if (player.countItem(objMilkPail.objName) > 0) {
            gp.ui.addMessage("You already own a Milk Pail!", new Color(246, 224, 134));
            return false;
        }
        if (player.coin < MILK_PAIL_COST) {
            gp.ui.addMessage("Need " + MILK_PAIL_COST + "g for a Milk Pail.", new Color(255, 152, 128));
            return false;
        }
        Entity pail = new objMilkPail(gp);
        if (!player.canObtainItem(pail)) {
            gp.ui.addMessage("Backpack full! Free a slot first.", new Color(255, 160, 110));
            return false;
        }
        player.coin -= MILK_PAIL_COST;
        gp.playSE(Sounds.SFX_COIN);
        gp.ui.addMessage("Bought Milk Pail! Equip & press [Space/J] facing a Cow.", new Color(165, 250, 165));
        return true;
    }

    public boolean buyHayPack(Player player) {
        if (player.coin < HAY_PACK_COST) {
            gp.ui.addMessage("Need " + HAY_PACK_COST + "g for 5 Hay Bundles.", new Color(255, 152, 128));
            return false;
        }
        player.coin -= HAY_PACK_COST;
        hayStock += 5;
        gp.playSE(Sounds.SFX_COIN);
        gp.ui.addMessage("Stocked +5 Hay in Ranch Feed Silo (Total: " + hayStock + " Hay).", new Color(255, 228, 112));
        return true;
    }

    public boolean adoptPet(Player player, String species) {
        pet.adopt(species);
        gp.ui.addMessage("Adopted " + pet.name + " the "
                + (PetCompanion.CAT.equals(pet.species) ? "Orange Tabby Cat" : "Golden Farm Dog")
                + "! Water the Pet Bowl daily!", new Color(255, 206, 218));
        return true;
    }

    /** Ensures Coop & Barn world building nodes exist whenever built (after build or Derby load). */
    public void syncBuildingsToWorld() {
        if (gp.worldNodes == null) return;
        if (coopBuilt) {
            clearPastureTrees(13, 16, 16, 19);
            if (gp.worldNodes.findById("m0_ranch_coop") == null) {
                gp.worldNodes.addNodeDirect(new RanchBuildingNode(gp, "m0_ranch_coop", 0, COOP_COL, COOP_ROW, true));
            }
        }
        if (barnBuilt) {
            clearPastureTrees(17, 20, 16, 19);
            if (gp.worldNodes.findById("m0_ranch_barn") == null) {
                gp.worldNodes.addNodeDirect(new RanchBuildingNode(gp, "m0_ranch_barn", 0, BARN_COL, BARN_ROW, false));
            }
        }
    }

    private void clearPastureTrees(int minCol, int maxCol, int minRow, int maxRow) {
        for (world.WorldNode n : gp.worldNodes.getNodesForMap(0)) {
            if (n instanceof world.TreeNode && n.alive
                    && n.tileCol >= minCol && n.tileCol <= maxCol
                    && n.tileRow >= minRow && n.tileRow <= maxRow) {
                n.alive = false;
                n.collision = false;
            }
        }
    }

    public void update() {
        if (gp.currentMap == 0) {
            for (FarmAnimal a : animals) {
                a.update();
            }
        }
        pet.update();
    }

    public void collectDrawableEntities(int mapId, List<Entity> out) {
        if (mapId == 0) {
            out.addAll(animals);
        }
        if (pet.adopted && pet.isOutdoorFollowMap(mapId)) {
            out.add(pet);
        }
    }

    /** Handles [Enter] petting/egg-collecting on adjacent Farm Animals or Pet Companion. */
    public boolean handleInteract(Player player, Rectangle interactBox) {
        if (player == null || interactBox == null) return false;
        if (gp.currentMap == 0) {
            for (FarmAnimal a : animals) {
                if (interactBox.intersects(a.getInteractBounds())) {
                    return a.onInteract(player);
                }
            }
        }
        if (pet.adopted && pet.isOutdoorFollowMap(gp.currentMap)
                && interactBox.intersects(pet.getInteractBounds())) {
            return pet.onInteract(player);
        }
        return false;
    }

    /** Handles [Space/J] Milk Pail use facing a Dairy Cow. */
    public boolean handleMilkPailUse(Player player) {
        if (player == null || gp.currentMap != 0) return false;
        Rectangle box = player.getInteractHitbox();
        for (FarmAnimal a : animals) {
            if (a.isCow() && box.intersects(a.getInteractBounds())) {
                return a.milkWithPail(player);
            }
        }
        gp.ui.addMessage("Stand next to a Dairy Cow on the West Meadow to use the Milk Pail.",
                new Color(246, 218, 128));
        return false;
    }

    /** Called when Watering Can hits the Pet Water Bowl at Map 0 (23, 22). */
    public boolean fillPetBowl(Player player) {
        if (petBowlFilled) {
            gp.ui.addMessage("The Pet Water Bowl is already brimming with fresh water!", new Color(138, 218, 255));
            return false;
        }
        petBowlFilled = true;
        if (pet.adopted) {
            pet.addFriendship(player, 25, "Filled " + pet.name + "'s water bowl!");
        } else {
            gp.playSE(Sounds.SFX_ACTION_POP);
            gp.ui.addMessage("Filled the Pet Water Bowl! Press [Enter] on the bowl to adopt a Dog or Cat!",
                    new Color(138, 218, 255));
        }
        return true;
    }

    public void onNewDay(int season, boolean rainy) {
        int hayUsed = 0;
        for (FarmAnimal a : animals) {
            boolean hasHay = hayStock > 0 || gp.player.countItem(objAnimalProduct.HAY) > 0;
            if (a.onNewDay(season, rainy, hasHay)) {
                if (hayStock > 0) {
                    hayStock--;
                } else {
                    gp.player.consumeItem(objAnimalProduct.HAY, 1);
                }
                hayUsed++;
            }
        }
        pet.onNewDay(petBowlFilled);
        petBowlFilled = rainy; // Rain naturally fills the outdoor pet bowl!
        if (hayUsed > 0 && gp.ui != null) {
            gp.ui.addMessage("Ranch animals ate " + hayUsed + " Hay (" + hayStock + " left in silo).",
                    new Color(246, 222, 134));
        }
    }

    public String serialize() {
        StringBuilder sb = new StringBuilder();
        sb.append(coopBuilt ? 1 : 0).append('|')
          .append(barnBuilt ? 1 : 0).append('|')
          .append(hayStock).append('|')
          .append(petBowlFilled ? 1 : 0).append('|')
          .append(pet.serialize()).append('|');
        for (int i = 0; i < animals.size(); i++) {
            if (i > 0) sb.append(';');
            sb.append(animals.get(i).serialize());
        }
        return sb.toString();
    }

    public void deserialize(String data) {
        reset();
        if (data == null || data.isBlank()) return;
        String[] parts = data.split("\\|", -1);
        try {
            if (parts.length >= 1) coopBuilt = "1".equals(parts[0].trim());
            if (parts.length >= 2) barnBuilt = "1".equals(parts[1].trim());
            if (parts.length >= 3) hayStock = Math.max(0, Integer.parseInt(parts[2].trim()));
            if (parts.length >= 4) petBowlFilled = "1".equals(parts[3].trim());
            if (parts.length >= 5) pet.deserialize(parts[4]);
            if (parts.length >= 6 && !parts[5].isBlank()) {
                for (String row : parts[5].split(";")) {
                    FarmAnimal a = FarmAnimal.deserialize(gp, row);
                    if (a != null) animals.add(a);
                }
            }
            syncBuildingsToWorld();
        } catch (Exception ignored) {
        }
    }
}
