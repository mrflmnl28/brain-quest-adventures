package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

/**
 * Multi-tier Pickaxe (Starter Tier 0 -> Copper Tier 1 -> Iron Tier 2 -> Gold Tier 3)
 * modeled on StardewValley.Tools.Pickaxe (REA ref: ev_9b461579...).
 */
public class objPickaxe extends Entity {
    public static final String STARTER_PICKAXE = "Starter Pickaxe";
    public static final String COPPER_PICKAXE = "Copper Pickaxe";
    public static final String IRON_PICKAXE = "Iron Pickaxe";
    public static final String GOLD_PICKAXE = "Gold Pickaxe";

    public objPickaxe(Gamepanel gp) {
        this(gp, 0);
    }

    public objPickaxe(Gamepanel gp, int tier) {
        super(gp);
        type = type_pickaxe;
        toolTier = Math.max(0, Math.min(3, tier));
        attackArea.width = 40;
        attackArea.height = 40;
        switch (toolTier) {
            case 1:
                name = COPPER_PICKAXE;
                attackValue = 5;
                price = 200;
                down1 = PixelArtIcons.get("pickaxe_copper", gp.PlayerTileSize);
                description = "[" + name + " · Tier 1]\nBreaks Dense Boulders &\nsmeltable Iron Ore veins.";
                break;
            case 2:
                name = IRON_PICKAXE;
                attackValue = 8;
                price = 450;
                down1 = PixelArtIcons.get("pickaxe_iron", gp.PlayerTileSize);
                description = "[" + name + " · Tier 2]\nShatters Volcanic Boulders &\nEmber Depths Gold veins.";
                break;
            case 3:
                name = GOLD_PICKAXE;
                attackValue = 12;
                price = 900;
                down1 = PixelArtIcons.get("pickaxe_gold", gp.PlayerTileSize);
                description = "[" + name + " · Tier 3]\nMaster pickaxe — cleaves\nthrough any deep ore vein.";
                break;
            default:
                name = STARTER_PICKAXE;
                attackValue = 3;
                price = 80;
                down1 = PixelArtIcons.get("pickaxe_starter", gp.PlayerTileSize);
                description = "[" + name + " · Tier 0]\nMines stone & Copper veins.\nUpgrade at the Blacksmith.";
                break;
        }
    }

    public static objPickaxe forName(Gamepanel gp, String itemName) {
        if (itemName == null) return null;
        switch (itemName) {
            case STARTER_PICKAXE: return new objPickaxe(gp, 0);
            case COPPER_PICKAXE: return new objPickaxe(gp, 1);
            case IRON_PICKAXE: return new objPickaxe(gp, 2);
            case GOLD_PICKAXE: return new objPickaxe(gp, 3);
            default: return null;
        }
    }
}
