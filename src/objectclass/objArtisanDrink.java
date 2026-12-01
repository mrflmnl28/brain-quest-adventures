package objectclass;

import entity.Entity;
import farming.CropDefinition;
import java.awt.Color;
import my2dgame.Gamepanel;

/**
 * Keg Artisan Beverages modeled on Stardew Valley:
 * - Fruit -> Wine (3x base price, 900 ticks / overnight)
 * - Vegetable -> Juice (2.25x base price, 720 ticks / overnight)
 * - Forest Mushroom / Island Herb -> Forest Ale (180g, 480 ticks)
 */
public class objArtisanDrink extends Entity {
    public static final String FOREST_ALE = "Forest Ale";
    public static final String WILD_BERRY_WINE = "Wild Berry Wine";

    public objArtisanDrink(Gamepanel gp, String drinkName, int sellPrice, String iconKey, String subtitle) {
        super(gp);
        this.type = type_consumable;
        this.name = drinkName;
        this.price = sellPrice;
        this.value = 5;
        this.staminaRestore = 70;
        this.stackable = true;
        this.down1 = PixelArtIcons.get(iconKey, gp.PlayerTileSize);
        this.description = "[" + name + "]\n" + subtitle + "\nSells for " + price + "g. +" + staminaRestore + " EN.";
    }

    public static boolean isKegInput(Entity item) {
        return item != null && outputNameForInput(item.name) != null;
    }

    public static String outputNameForInput(String rawInputName) {
        if (rawInputName == null) return null;
        String base = CropDefinition.stripQuality(rawInputName);
        if (objForestMushroom.objName.equals(base) || objIslandHerb.objName.equals(base)) {
            return FOREST_ALE;
        }
        if (objWildBerry.objName.equals(base)) {
            return WILD_BERRY_WINE;
        }
        CropDefinition def = CropDefinition.byHarvestItemName(base);
        if (def != null && def.kegAllowed) {
            return def.displayName + (def.isFruit ? " Wine" : " Juice");
        }
        return null;
    }

    public static int durationTicksForInput(String rawInputName) {
        String out = outputNameForInput(rawInputName);
        if (out == null) return 720;
        if (FOREST_ALE.equals(out)) return 480;
        if (out.endsWith(" Wine")) return 900;
        return 720;
    }

    public static boolean isArtisanDrinkName(String itemName) {
        if (itemName == null) return false;
        if (FOREST_ALE.equals(itemName) || WILD_BERRY_WINE.equals(itemName)) return true;
        if (itemName.endsWith(" Wine")) {
            String base = itemName.substring(0, itemName.length() - " Wine".length());
            CropDefinition def = CropDefinition.byHarvestItemName(base);
            return def != null && def.kegAllowed && def.isFruit;
        }
        if (itemName.endsWith(" Juice")) {
            String base = itemName.substring(0, itemName.length() - " Juice".length());
            CropDefinition def = CropDefinition.byHarvestItemName(base);
            return def != null && def.kegAllowed && !def.isFruit;
        }
        return false;
    }

    public static objArtisanDrink forName(Gamepanel gp, String drinkName) {
        if (drinkName == null) return null;
        if (FOREST_ALE.equals(drinkName)) {
            return new objArtisanDrink(gp, FOREST_ALE, 180, "artisan_ale", "Crisp keg-brewed woodland ale.");
        }
        if (WILD_BERRY_WINE.equals(drinkName)) {
            return new objArtisanDrink(gp, WILD_BERRY_WINE, 54, "artisan_wine_red", "Artisan keg wine (3x fruit value).");
        }
        if (drinkName.endsWith(" Wine")) {
            String base = drinkName.substring(0, drinkName.length() - " Wine".length());
            CropDefinition def = CropDefinition.byHarvestItemName(base);
            if (def != null && def.kegAllowed && def.isFruit) {
                return new objArtisanDrink(gp, drinkName, def.baseSellPrice * 3, def.kegIconKey,
                        "Artisan keg wine (3x " + def.displayName + " value).");
            }
        }
        if (drinkName.endsWith(" Juice")) {
            String base = drinkName.substring(0, drinkName.length() - " Juice".length());
            CropDefinition def = CropDefinition.byHarvestItemName(base);
            if (def != null && def.kegAllowed && !def.isFruit) {
                int p = (int) Math.round(def.baseSellPrice * 2.25);
                return new objArtisanDrink(gp, drinkName, p, def.kegIconKey,
                        "Fresh pressed keg juice (2.25x " + def.displayName + " value).");
            }
        }
        return null;
    }

    @Override
    public boolean use(Entity entity) {
        entity.life = Math.min(entity.maxLife, entity.life + value);
        gp.player.restoreStamina(staminaRestore);
        gp.playSE(Sounclass.Sounds.SFX_ACTION_POP);
        gp.ui.addMessage("Drank " + name + " (+" + value + " HP, +" + staminaRestore + " EN)", new Color(255, 224, 128));
        return true;
    }
}
