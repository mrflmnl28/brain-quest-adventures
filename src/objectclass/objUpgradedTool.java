package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

/**
 * Tier 2 (Iron) and Tier 3 (Gold) upgrades for Axe, Hoe, and Watering Can.
 */
public final class objUpgradedTool {
    public static final String IRON_AXE = "Iron Axe";
    public static final String GOLD_AXE = "Gold Axe";
    public static final String IRON_HOE = "Iron Hoe";
    public static final String GOLD_HOE = "Gold Hoe";
    public static final String IRON_WATERING_CAN = "Iron Watering Can";
    public static final String GOLD_WATERING_CAN = "Gold Watering Can";

    private objUpgradedTool() {}

    public static Entity forName(Gamepanel gp, String name) {
        if (name == null) return null;
        switch (name) {
            case IRON_AXE: return createAxe(gp, 2, IRON_AXE, 7, 450, "iron_axe");
            case GOLD_AXE: return createAxe(gp, 3, GOLD_AXE, 10, 900, "gold_axe");
            case IRON_HOE: return createHoe(gp, 2, IRON_HOE, 4, 450, "iron_hoe");
            case GOLD_HOE: return createHoe(gp, 3, GOLD_HOE, 6, 900, "gold_hoe");
            case IRON_WATERING_CAN: return createCan(gp, 2, IRON_WATERING_CAN, 70, 450, "iron_watering_can");
            case GOLD_WATERING_CAN: return createCan(gp, 3, GOLD_WATERING_CAN, 100, 900, "gold_watering_can");
            default: return null;
        }
    }

    private static Entity createAxe(Gamepanel gp, int tier, String name, int atk, int price, String icon) {
        Entity e = new Entity(gp);
        e.type = e.type_axe;
        e.toolTier = tier;
        e.name = name;
        e.attackValue = atk;
        e.price = price;
        e.attackArea.width = 42;
        e.attackArea.height = 42;
        e.down1 = PixelArtIcons.get(icon, gp.PlayerTileSize);
        e.description = "[" + name + " · Tier " + tier + "]\nFells trees and heavy\nhardwood clumps swiftly.";
        return e;
    }

    private static Entity createHoe(Gamepanel gp, int tier, String name, int atk, int price, String icon) {
        Entity e = new Entity(gp);
        e.type = e.type_hoe;
        e.toolTier = tier;
        e.name = name;
        e.attackValue = atk;
        e.price = price;
        e.attackArea.width = 42;
        e.attackArea.height = 42;
        e.down1 = PixelArtIcons.get(icon, gp.PlayerTileSize);
        String aoe = tier >= 3 ? "3x3" : "1x5";
        e.description = "[" + name + " · Tier " + tier + "]\nPress [R] for charged " + aoe + "\ntilling across farm soil.";
        return e;
    }

    private static objWateringCan createCan(Gamepanel gp, int tier, String name, int maxWater, int price, String icon) {
        objWateringCan can = new objWateringCan(gp);
        can.toolTier = tier;
        can.name = name;
        can.waterCanMax = maxWater;
        can.waterLeft = maxWater;
        can.price = price;
        can.down1 = PixelArtIcons.get(icon, gp.PlayerTileSize);
        can.updateDescription();
        return can;
    }
}
