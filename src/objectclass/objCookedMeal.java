package objectclass;

import entity.Entity;
import java.awt.Color;
import my2dgame.Gamepanel;
import systems.BuffSystem;

/**
 * Cooked meal item that restores HP + Stamina and applies a timed replaceable FoodBuff.
 */
public class objCookedMeal extends Entity {
    public static final String SUNTURNIP_SOUP = "Sunturnip Soup";
    public static final String DEWBERRY_TART = "Dewberry Tart";
    public static final String MINER_STEW = "Hearty Miner Stew";
    public static final String GOLDEN_FEAST = "Golden Melon Feast";

    public final BuffSystem.FoodBuff buffTemplate;

    public objCookedMeal(Gamepanel gp, String mealName, int hpRestore, int enRestore, int sellPrice,
                         String iconKey, BuffSystem.FoodBuff buffTemplate) {
        super(gp);
        type = type_consumable;
        name = mealName;
        value = hpRestore;
        staminaRestore = enRestore;
        price = sellPrice;
        stackable = true;
        this.buffTemplate = buffTemplate;
        down1 = PixelArtIcons.get(iconKey, gp.PlayerTileSize);
        String buffText = buffTemplate != null
                ? "\nBuff (" + (buffTemplate.durationTicks / 60) + "s): " + buffTemplate.statsSummary()
                : "";
        description = "[" + name + "]\nRestores +" + value + " HP & +" + staminaRestore + " EN." + buffText;
    }

    public static objCookedMeal forName(Gamepanel gp, String mealName) {
        if (mealName == null) return null;
        switch (mealName) {
            case SUNTURNIP_SOUP:
                return new objCookedMeal(gp, SUNTURNIP_SOUP, 4, 65, 110, "meal_soup",
                        new BuffSystem.FoodBuff("sunturnip_soup", SUNTURNIP_SOUP,
                                2, 0, 0, 0, 0, 20, 1800));
            case DEWBERRY_TART:
                return new objCookedMeal(gp, DEWBERRY_TART, 5, 75, 145, "meal_tart",
                        new BuffSystem.FoodBuff("dewberry_tart", DEWBERRY_TART,
                                0, 2, 0, 0, 2, 0, 1800));
            case MINER_STEW:
                return new objCookedMeal(gp, MINER_STEW, 6, 90, 175, "meal_stew",
                        new BuffSystem.FoodBuff("miner_stew", MINER_STEW,
                                0, 0, 2, 2, 0, 25, 2400));
            case GOLDEN_FEAST:
                return new objCookedMeal(gp, GOLDEN_FEAST, 8, 120, 320, "meal_feast",
                        new BuffSystem.FoodBuff("golden_feast", GOLDEN_FEAST,
                                2, 3, 2, 0, 0, 30, 3000));
            default:
                return null;
        }
    }

    public static boolean isCookedMealName(String mealName) {
        return SUNTURNIP_SOUP.equals(mealName)
                || DEWBERRY_TART.equals(mealName)
                || MINER_STEW.equals(mealName)
                || GOLDEN_FEAST.equals(mealName);
    }

    @Override
    public boolean use(Entity entity) {
        if (buffTemplate != null) {
            gp.player.buffs.applyFoodBuff(gp, gp.player, buffTemplate);
        }
        entity.life = Math.min(entity.maxLife, entity.life + value);
        gp.player.restoreStamina(staminaRestore);
        gp.player.fieldJournal.recordSnackCraftedOrEaten();
        gp.ui.addMessage("Ate " + name + " (+" + value + " HP, +" + staminaRestore + " EN)",
                new Color(168, 248, 158));
        return true;
    }
}
