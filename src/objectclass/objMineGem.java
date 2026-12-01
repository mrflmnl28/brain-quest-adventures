package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

/**
 * Stackable mine minerals, gems, and journal artifacts from deep veins & Geode cracking.
 */
public class objMineGem extends Entity {
    public static final String QUARTZ = "Quartz";
    public static final String AMETHYST = "Amethyst";
    public static final String FROST_CRYSTAL = "Frost Crystal";
    public static final String RUBY = "Ruby";
    public static final String ANCIENT_RELIC = "Ancient Relic";

    public objMineGem(Gamepanel gp, String gemName, int sellPrice, String iconKey, String desc) {
        super(gp);
        type = type_resource;
        name = gemName;
        price = sellPrice;
        stackable = true;
        down1 = PixelArtIcons.get(iconKey, gp.PlayerTileSize);
        description = "[" + gemName + "]\n" + desc + "\nSells for " + sellPrice + "g.";
    }

    public static objMineGem forName(Gamepanel gp, String itemName) {
        if (itemName == null) return null;
        switch (itemName) {
            case QUARTZ:
                return new objMineGem(gp, QUARTZ, 40, "gem_quartz", "Clear crystal found across all mine strata.");
            case AMETHYST:
                return new objMineGem(gp, AMETHYST, 110, "gem_amethyst", "Violet gemstone prized by collectors.");
            case FROST_CRYSTAL:
                return new objMineGem(gp, FROST_CRYSTAL, 150, "gem_frost", "Chilled prism from the Frost Caverns.");
            case RUBY:
                return new objMineGem(gp, RUBY, 250, "gem_ruby", "Deep crimson jewel from the Ember Depths.");
            case ANCIENT_RELIC:
                return new objMineGem(gp, ANCIENT_RELIC, 220, "ancient_relic", "Rare island artifact cracked from a geode.");
            default:
                return null;
        }
    }

    public static boolean isMineGemOrOre(String name) {
        if (name == null) return false;
        return QUARTZ.equals(name) || AMETHYST.equals(name) || FROST_CRYSTAL.equals(name)
                || RUBY.equals(name) || ANCIENT_RELIC.equals(name)
                || objCopperOre.objName.equals(name) || objIronOre.objName.equals(name)
                || objGoldOre.objName.equals(name) || objCoal.objName.equals(name)
                || objCopperBar.objName.equals(name) || objIronBar.objName.equals(name)
                || objGoldBar.objName.equals(name) || objGeode.objName.equals(name);
    }
}
