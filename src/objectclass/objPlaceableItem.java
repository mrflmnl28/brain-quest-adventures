package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

/**
 * Inventory item representing a craftable world placeable (Storage Chest, Furnace,
 * Preserve Jar, Basic/Quality Sprinkler, Campfire, Scarecrow).
 */
public class objPlaceableItem extends Entity {
    public static final String STORAGE_CHEST = "Storage Chest";
    public static final String FURNACE = "Furnace";
    public static final String PRESERVE_JAR = "Preserve Jar";
    public static final String BASIC_SPRINKLER = "Basic Sprinkler";
    public static final String QUALITY_SPRINKLER = "Quality Sprinkler";
    public static final String CAMPFIRE = "Campfire";
    public static final String SCARECROW = "Scarecrow";
    public static final String KEG = "Keg";
    public static final String TAPPER = "Tapper";
    public static final String SEED_MAKER = "Seed Maker";
    public static final String MAYO_MACHINE = "Mayonnaise Machine";
    public static final String CHEESE_PRESS = "Cheese Press";
    public static final String CRAB_POT = "Crab Pot";

    public static final String KIND_CHEST = "chest";
    public static final String KIND_FURNACE = "furnace";
    public static final String KIND_PRESERVE_JAR = "preserve_jar";
    public static final String KIND_BASIC_SPRINKLER = "sprinkler_basic";
    public static final String KIND_QUALITY_SPRINKLER = "sprinkler_quality";
    public static final String KIND_CAMPFIRE = "campfire";
    public static final String KIND_SCARECROW = "scarecrow";
    public static final String KIND_KEG = "keg";
    public static final String KIND_TAPPER = "tapper";
    public static final String KIND_SEED_MAKER = "seed_maker";
    public static final String KIND_MAYO_MACHINE = "mayo_machine";
    public static final String KIND_CHEESE_PRESS = "cheese_press";
    public static final String KIND_CRAB_POT = "crab_pot";

    public objPlaceableItem(Gamepanel gp, String itemName, String kind, int sellPrice, String iconKey, String desc) {
        super(gp);
        type = type_placeable;
        name = itemName;
        placeableKind = kind;
        price = sellPrice;
        stackable = true;
        down1 = PixelArtIcons.get(iconKey, gp.PlayerTileSize);
        description = "[" + itemName + "]\n" + desc + "\nPress [Space/J] to place.";
    }

    public static objPlaceableItem forName(Gamepanel gp, String itemName) {
        if (itemName == null) return null;
        switch (itemName) {
            case STORAGE_CHEST:
                return new objPlaceableItem(gp, STORAGE_CHEST, KIND_CHEST, 40, "storage_chest",
                        "24-slot persistent storage chest.");
            case FURNACE:
                return new objPlaceableItem(gp, FURNACE, KIND_FURNACE, 60, "furnace",
                        "Smelts 5 Ore + 1 Coal into Metal Bars.");
            case PRESERVE_JAR:
                return new objPlaceableItem(gp, PRESERVE_JAR, KIND_PRESERVE_JAR, 80, "preserve_jar",
                        "Turns 1 Crop/Forage into 2x+50g Preserve.");
            case BASIC_SPRINKLER:
                return new objPlaceableItem(gp, BASIC_SPRINKLER, KIND_BASIC_SPRINKLER, 75, "sprinkler_basic",
                        "Waters 4 cardinal tilled plots each dawn.");
            case QUALITY_SPRINKLER:
                return new objPlaceableItem(gp, QUALITY_SPRINKLER, KIND_QUALITY_SPRINKLER, 150, "sprinkler_quality",
                        "Waters 8 surrounding tilled plots each dawn.");
            case CAMPFIRE:
                return new objPlaceableItem(gp, CAMPFIRE, KIND_CAMPFIRE, 20, "campfire",
                        "Warm light & quick Cooking Menu access.");
            case SCARECROW:
                return new objPlaceableItem(gp, SCARECROW, KIND_SCARECROW, 35, "scarecrow",
                        "Protects farm plots within an 8-tile radius from Crows.");
            case KEG:
                return new objPlaceableItem(gp, KEG, KIND_KEG, 180, "keg",
                        "Brews Fruit -> 3x Wine, Veg -> 2.25x Juice, Herb/Mush -> Ale.");
            case TAPPER:
                return new objPlaceableItem(gp, TAPPER, KIND_TAPPER, 120, "tapper",
                        "Attach to a mature Tree [Enter] to harvest Oak Resin or Pine Tar.");
            case SEED_MAKER:
                return new objPlaceableItem(gp, SEED_MAKER, KIND_SEED_MAKER, 220, "seed_maker",
                        "Converts 1 harvested Crop into 1-3 matching Seed Packets!");
            case MAYO_MACHINE:
                return new objPlaceableItem(gp, MAYO_MACHINE, KIND_MAYO_MACHINE, 140, "mayo_machine",
                        "Turns Eggs into artisan Mayonnaise (Large Egg -> Gold Mayo!).");
            case CHEESE_PRESS:
                return new objPlaceableItem(gp, CHEESE_PRESS, KIND_CHEESE_PRESS, 175, "cheese_press",
                        "Presses Milk into golden Cheese (Large Milk -> Gold Cheese!).");
            case CRAB_POT:
                return new objPlaceableItem(gp, CRAB_POT, KIND_CRAB_POT, 150, "crab_pot",
                        "Place on coastal/pond water & bait to catch shellfish overnight!");
            default:
                return null;
        }
    }

    public static String itemNameForKind(String kind) {
        if (kind == null) return null;
        switch (kind) {
            case KIND_CHEST: return STORAGE_CHEST;
            case KIND_FURNACE: return FURNACE;
            case KIND_PRESERVE_JAR: return PRESERVE_JAR;
            case KIND_BASIC_SPRINKLER: return BASIC_SPRINKLER;
            case KIND_QUALITY_SPRINKLER: return QUALITY_SPRINKLER;
            case KIND_CAMPFIRE: return CAMPFIRE;
            case KIND_SCARECROW: return SCARECROW;
            case KIND_KEG: return KEG;
            case KIND_TAPPER: return TAPPER;
            case KIND_SEED_MAKER: return SEED_MAKER;
            case KIND_MAYO_MACHINE: return MAYO_MACHINE;
            case KIND_CHEESE_PRESS: return CHEESE_PRESS;
            case KIND_CRAB_POT: return CRAB_POT;
            default: return null;
        }
    }
}
