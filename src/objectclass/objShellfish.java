package objectclass;

import entity.Entity;
import java.awt.Color;
import my2dgame.Gamepanel;

/**
 * Crab Pot Shellfish & Driftwood loot items for Pillar 4:
 * - Ocean: Lobster, Crab, Shrimp, Oyster, Clam
 * - Freshwater: Crayfish, Snail, Periwinkle
 * - Trash: Driftwood (recyclable wood resource)
 */
public class objShellfish extends Entity {
    public static final String LOBSTER = "Lobster";
    public static final String CRAB = "Crab";
    public static final String SHRIMP = "Shrimp";
    public static final String OYSTER = "Oyster";
    public static final String CLAM = "Clam";
    public static final String CRAYFISH = "Crayfish";
    public static final String SNAIL = "Snail";
    public static final String PERIWINKLE = "Periwinkle";
    public static final String DRIFTWOOD = "Driftwood";

    public objShellfish(Gamepanel gp, String itemName) {
        super(gp);
        this.name = itemName;
        this.stackable = true;
        switch (itemName) {
            case LOBSTER:
                this.type = type_consumable;
                this.price = 120;
                this.value = 3;
                this.staminaRestore = 45;
                this.down1 = PixelArtIcons.get("shell_lobster", gp.PlayerTileSize);
                this.description = "[" + name + "]\nPrized ocean crustacean caught in a Crab Pot.\nSells for " + price + "g.";
                break;
            case CRAB:
                this.type = type_consumable;
                this.price = 100;
                this.value = 2;
                this.staminaRestore = 35;
                this.down1 = PixelArtIcons.get("shell_crab", gp.PlayerTileSize);
                this.description = "[" + name + "]\nSnappy red harbor crab caught in a Crab Pot.\nSells for " + price + "g.";
                break;
            case SHRIMP:
                this.type = type_consumable;
                this.price = 60;
                this.value = 2;
                this.staminaRestore = 25;
                this.down1 = PixelArtIcons.get("shell_shrimp", gp.PlayerTileSize);
                this.description = "[" + name + "]\nSweet pink coastal shrimp caught in a Crab Pot.\nSells for " + price + "g.";
                break;
            case OYSTER:
                this.type = type_consumable;
                this.price = 40;
                this.value = 1;
                this.staminaRestore = 20;
                this.down1 = PixelArtIcons.get("shell_oyster", gp.PlayerTileSize);
                this.description = "[" + name + "]\nOcean bivalve cradling a lustrous pearl.\nSells for " + price + "g.";
                break;
            case CLAM:
                this.type = type_consumable;
                this.price = 50;
                this.value = 1;
                this.staminaRestore = 22;
                this.down1 = PixelArtIcons.get("shell_clam", gp.PlayerTileSize);
                this.description = "[" + name + "]\nViolet ribbed sea clam from coastal waters.\nSells for " + price + "g.";
                break;
            case CRAYFISH:
                this.type = type_consumable;
                this.price = 75;
                this.value = 2;
                this.staminaRestore = 28;
                this.down1 = PixelArtIcons.get("shell_crayfish", gp.PlayerTileSize);
                this.description = "[" + name + "]\nFreshwater river crustacean caught in a Crab Pot.\nSells for " + price + "g.";
                break;
            case SNAIL:
                this.type = type_consumable;
                this.price = 65;
                this.value = 1;
                this.staminaRestore = 24;
                this.down1 = PixelArtIcons.get("shell_snail", gp.PlayerTileSize);
                this.description = "[" + name + "]\nSpiral-shelled pond snail caught in a Crab Pot.\nSells for " + price + "g.";
                break;
            case PERIWINKLE:
                this.type = type_consumable;
                this.price = 20;
                this.value = 1;
                this.staminaRestore = 15;
                this.down1 = PixelArtIcons.get("shell_periwinkle", gp.PlayerTileSize);
                this.description = "[" + name + "]\nTiny turquoise freshwater snail from a Crab Pot.\nSells for " + price + "g.";
                break;
            case DRIFTWOOD:
            default:
                this.name = DRIFTWOOD;
                this.type = type_resource;
                this.price = 10;
                this.value = 0;
                this.staminaRestore = 0;
                this.down1 = PixelArtIcons.get("fish_driftwood", gp.PlayerTileSize);
                this.description = "[" + this.name + "]\nSalt-bleached branch snagged in a Crab Pot.\nSells for " + price + "g.";
                break;
        }
    }

    public static boolean isShellfishName(String raw) {
        if (raw == null) return false;
        switch (raw) {
            case LOBSTER:
            case CRAB:
            case SHRIMP:
            case OYSTER:
            case CLAM:
            case CRAYFISH:
            case SNAIL:
            case PERIWINKLE:
            case DRIFTWOOD:
                return true;
            default:
                return false;
        }
    }

    public static objShellfish forName(Gamepanel gp, String raw) {
        return isShellfishName(raw) ? new objShellfish(gp, raw) : null;
    }

    @Override
    public boolean use(Entity entity) {
        if (DRIFTWOOD.equals(name)) return false;
        entity.life = Math.min(entity.maxLife, entity.life + value);
        gp.player.restoreStamina(staminaRestore);
        gp.playSE(Sounclass.Sounds.SFX_ACTION_POP);
        gp.ui.addMessage("Ate " + name + " (+" + value + " HP, +" + staminaRestore + " EN)", new Color(148, 234, 255));
        return true;
    }
}
