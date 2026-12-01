package objectclass;

import entity.Entity;
import java.awt.Color;
import my2dgame.Gamepanel;

/**
 * Artisan Preserve produced by the Preserve Jar (Stardew formula: 2x base crop price + 50g).
 */
public class objArtisanPreserve extends Entity {
    public static final String SUNTURNIP_PICKLES = "Sunturnip Pickles";
    public static final String DEWBERRY_JAM = "Dewberry Jam";
    public static final String GOLDEN_MELON_JAM = "Golden Melon Jam";
    public static final String WILD_BERRY_JAM = "Wild Berry Jam";
    public static final String MUSHROOM_PICKLES = "Mushroom Pickles";
    public static final String HERB_INFUSION = "Herb Infusion";
    public static final String GENERIC_PRESERVE = "Artisan Preserve";

    public objArtisanPreserve(Gamepanel gp, String preserveName, int baseInputPrice, String iconKey) {
        super(gp);
        type = type_consumable;
        name = preserveName;
        price = baseInputPrice * 2 + 50;
        value = 4;
        staminaRestore = 55;
        stackable = true;
        down1 = PixelArtIcons.get(iconKey, gp.PlayerTileSize);
        description = "[" + name + "]\nArtisan preserve jar good.\nSells for " + price + "g (2x+50). +" + staminaRestore + " EN.";
    }

    public static String outputNameForInput(String rawInputName) {
        if (rawInputName == null) return null;
        String base = stripQuality(rawInputName);
        switch (base) {
            case objSunturnip.objName: return SUNTURNIP_PICKLES;
            case objDewberry.objName: return DEWBERRY_JAM;
            case objGoldenMelon.objName: return GOLDEN_MELON_JAM;
            case objWildBerry.objName: return WILD_BERRY_JAM;
            case objForestMushroom.objName: return MUSHROOM_PICKLES;
            case objIslandHerb.objName: return HERB_INFUSION;
            default: {
                farming.CropDefinition def = farming.CropDefinition.byHarvestItemName(base);
                if (def != null && !"sweet_gem_berry".equals(def.id)) {
                    return def.displayName + (def.isFruit ? " Jam" : " Pickles");
                }
                return null;
            }
        }
    }

    public static boolean isPreservable(Entity item) {
        return item != null && outputNameForInput(item.name) != null;
    }

    public static boolean isArtisanPreserveName(String itemName) {
        if (itemName == null) return false;
        if (SUNTURNIP_PICKLES.equals(itemName)
                || DEWBERRY_JAM.equals(itemName)
                || GOLDEN_MELON_JAM.equals(itemName)
                || WILD_BERRY_JAM.equals(itemName)
                || MUSHROOM_PICKLES.equals(itemName)
                || HERB_INFUSION.equals(itemName)
                || GENERIC_PRESERVE.equals(itemName)) {
            return true;
        }
        if (itemName.endsWith(" Jam")) {
            farming.CropDefinition def = farming.CropDefinition.byHarvestItemName(
                    itemName.substring(0, itemName.length() - " Jam".length()));
            return def != null && def.isFruit && !"sweet_gem_berry".equals(def.id);
        }
        if (itemName.endsWith(" Pickles")) {
            farming.CropDefinition def = farming.CropDefinition.byHarvestItemName(
                    itemName.substring(0, itemName.length() - " Pickles".length()));
            return def != null && !def.isFruit;
        }
        return false;
    }

    public static objArtisanPreserve forName(Gamepanel gp, String preserveName) {
        if (preserveName == null) return null;
        switch (preserveName) {
            case SUNTURNIP_PICKLES: return new objArtisanPreserve(gp, SUNTURNIP_PICKLES, 45, "preserve_gold");
            case DEWBERRY_JAM: return new objArtisanPreserve(gp, DEWBERRY_JAM, 60, "preserve_blue");
            case GOLDEN_MELON_JAM: return new objArtisanPreserve(gp, GOLDEN_MELON_JAM, 120, "preserve_gold");
            case WILD_BERRY_JAM: return new objArtisanPreserve(gp, WILD_BERRY_JAM, 18, "preserve_red");
            case MUSHROOM_PICKLES: return new objArtisanPreserve(gp, MUSHROOM_PICKLES, 25, "preserve_red");
            case HERB_INFUSION: return new objArtisanPreserve(gp, HERB_INFUSION, 22, "preserve_green");
            case GENERIC_PRESERVE: return new objArtisanPreserve(gp, GENERIC_PRESERVE, 25, "preserve_gold");
            default: {
                if (preserveName.endsWith(" Jam")) {
                    farming.CropDefinition def = farming.CropDefinition.byHarvestItemName(
                            preserveName.substring(0, preserveName.length() - " Jam".length()));
                    if (def != null && def.isFruit && !"sweet_gem_berry".equals(def.id)) {
                        return new objArtisanPreserve(gp, preserveName, def.baseSellPrice, def.preserveIconKey);
                    }
                } else if (preserveName.endsWith(" Pickles")) {
                    farming.CropDefinition def = farming.CropDefinition.byHarvestItemName(
                            preserveName.substring(0, preserveName.length() - " Pickles".length()));
                    if (def != null && !def.isFruit) {
                        return new objArtisanPreserve(gp, preserveName, def.baseSellPrice, def.preserveIconKey);
                    }
                }
                return null;
            }
        }
    }

    private static String stripQuality(String name) {
        if (name.endsWith(" [Gold]")) return name.substring(0, name.length() - " [Gold]".length());
        if (name.endsWith(" [Silver]")) return name.substring(0, name.length() - " [Silver]".length());
        return name;
    }

    @Override
    public boolean use(Entity entity) {
        entity.life = Math.min(entity.maxLife, entity.life + value);
        gp.player.restoreStamina(staminaRestore);
        gp.ui.addMessage("Ate " + name + " (+" + value + " HP, +" + staminaRestore + " EN)", new Color(255, 214, 118));
        return true;
    }
}
