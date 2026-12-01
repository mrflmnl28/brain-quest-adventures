package objectclass;

import entity.Entity;
import farming.CropDefinition;
import java.awt.Color;
import my2dgame.Gamepanel;

/**
 * Ranch & Animal Artisan items for Pillar 3:
 * Egg, Large Egg, Milk, Large Milk, Mayonnaise, Cheese, and Hay (with Normal/Silver/Gold support).
 */
public class objAnimalProduct extends Entity {
    public static final String EGG = "Egg";
    public static final String LARGE_EGG = "Large Egg";
    public static final String MILK = "Milk";
    public static final String LARGE_MILK = "Large Milk";
    public static final String MAYONNAISE = "Mayonnaise";
    public static final String CHEESE = "Cheese";
    public static final String HAY = "Hay";

    public final String baseProductName;

    public objAnimalProduct(Gamepanel gp, String baseName, int qualityTier) {
        super(gp);
        this.baseProductName = baseName;
        this.quality = HAY.equals(baseName) ? 0 : Math.max(0, Math.min(2, qualityTier));
        this.stackable = true;
        this.name = baseName + qualitySuffixFor(this.quality);

        switch (baseName) {
            case LARGE_EGG:
                this.type = type_consumable;
                this.price = 95;
                this.value = 3 + quality;
                this.staminaRestore = 45 + quality * 10;
                this.down1 = PixelArtIcons.get("egg_large", gp.PlayerTileSize);
                this.description = "[" + name + "]\nPlump brown farm egg from a happy hen.\nTurn into Gold Mayonnaise! Sells for " + sellPrice() + "g.";
                break;
            case MILK:
                this.type = type_consumable;
                this.price = 125;
                this.value = 3 + quality;
                this.staminaRestore = 50 + quality * 10;
                this.down1 = PixelArtIcons.get("milk_bottle", gp.PlayerTileSize);
                this.description = "[" + name + "]\nFresh country dairy milk.\nPress into Cheese! Sells for " + sellPrice() + "g.";
                break;
            case LARGE_MILK:
                this.type = type_consumable;
                this.price = 190;
                this.value = 5 + quality;
                this.staminaRestore = 70 + quality * 12;
                this.down1 = PixelArtIcons.get("milk_large", gp.PlayerTileSize);
                this.description = "[" + name + "]\nRich jug of milk from a beloved cow.\nPress into Gold Cheese! Sells for " + sellPrice() + "g.";
                break;
            case MAYONNAISE:
                this.type = type_consumable;
                this.price = 190;
                this.value = 4 + quality;
                this.staminaRestore = 60 + quality * 10;
                this.down1 = PixelArtIcons.get("mayonnaise", gp.PlayerTileSize);
                this.description = "[" + name + "]\nCreamy artisan farmstead mayonnaise.\nSells for " + sellPrice() + "g. +" + staminaRestore + " EN.";
                break;
            case CHEESE:
                this.type = type_consumable;
                this.price = 230;
                this.value = 6 + quality * 2;
                this.staminaRestore = 95 + quality * 15;
                this.down1 = PixelArtIcons.get("cheese", gp.PlayerTileSize);
                this.description = "[" + name + "]\nRich aged golden farmstead cheese.\nSells for " + sellPrice() + "g. +" + value + " HP, +" + staminaRestore + " EN.";
                break;
            case HAY:
                this.type = type_resource;
                this.price = 5;
                this.value = 0;
                this.staminaRestore = 0;
                this.down1 = PixelArtIcons.get("hay_bundle", gp.PlayerTileSize);
                this.description = "[" + name + "]\nNutritious dried meadow hay.\nFeeds Chickens & Cows on rainy or winter days.";
                break;
            case EGG:
            default:
                this.type = type_consumable;
                this.price = 50;
                this.value = 2 + quality;
                this.staminaRestore = 30 + quality * 8;
                this.down1 = PixelArtIcons.get("egg_white", gp.PlayerTileSize);
                this.description = "[" + name + "]\nFresh white farm egg.\nChurn into Mayonnaise! Sells for " + sellPrice() + "g.";
                break;
        }
    }

    public static boolean isEggName(String rawName) {
        String b = CropDefinition.stripQuality(rawName);
        return EGG.equals(b) || LARGE_EGG.equals(b);
    }

    public static boolean isMilkName(String rawName) {
        String b = CropDefinition.stripQuality(rawName);
        return MILK.equals(b) || LARGE_MILK.equals(b);
    }

    public static boolean isAnimalArtisanName(String rawName) {
        String b = CropDefinition.stripQuality(rawName);
        return MAYONNAISE.equals(b) || CHEESE.equals(b);
    }

    public static boolean isAnimalProductName(String rawName) {
        String b = CropDefinition.stripQuality(rawName);
        return EGG.equals(b) || LARGE_EGG.equals(b) || MILK.equals(b)
                || LARGE_MILK.equals(b) || MAYONNAISE.equals(b) || CHEESE.equals(b) || HAY.equals(b);
    }

    public static objAnimalProduct forName(Gamepanel gp, String rawName) {
        if (rawName == null) return null;
        int q = 0;
        String base = rawName;
        if (rawName.endsWith(" [Gold]")) {
            q = 2;
            base = rawName.substring(0, rawName.length() - " [Gold]".length());
        } else if (rawName.endsWith(" [Silver]")) {
            q = 1;
            base = rawName.substring(0, rawName.length() - " [Silver]".length());
        }
        if (!isAnimalProductName(base)) return null;
        return new objAnimalProduct(gp, base, q);
    }

    @Override
    public boolean use(Entity entity) {
        if (HAY.equals(baseProductName)) {
            if (gp.ranch != null) {
                gp.ranch.hayStock++;
                gp.playSE(Sounclass.Sounds.SFX_ACTION_POP);
                gp.ui.addMessage("Stored 1 Hay in Ranch Feed Silo (Total: " + gp.ranch.hayStock + ").",
                        new Color(246, 224, 128));
                return true;
            }
            return false;
        }
        entity.life = Math.min(entity.maxLife, entity.life + value);
        gp.player.restoreStamina(staminaRestore);
        gp.playSE(Sounclass.Sounds.SFX_ACTION_POP);
        gp.ui.addMessage("Ate " + name + " (+" + value + " HP, +" + staminaRestore + " EN)", new Color(172, 250, 160));
        return true;
    }
}
