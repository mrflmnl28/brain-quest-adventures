package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objCopperHoe extends Entity {
    public static final String objName = "Copper Hoe";

    public objCopperHoe(Gamepanel gp) {
        super(gp);
        type = type_hoe;
        toolTier = 1;
        name = objName;
        down1 = PixelArtIcons.get("copper_hoe", gp.PlayerTileSize);
        attackValue = 2;
        attackArea.width = 40;
        attackArea.height = 40;
        price = 180;
        description = "[" + name + " · Tier 1]\nHold [Space/J] to charge\nand till 3 tiles in a row.";
    }
}
