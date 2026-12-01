package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objCopperAxe extends Entity {
    public static final String objName = "Copper Axe";

    public objCopperAxe(Gamepanel gp) {
        super(gp);
        type = type_axe;
        toolTier = 1;
        name = objName;
        down1 = PixelArtIcons.get("copper_axe", gp.PlayerTileSize);
        attackValue = 4;
        attackArea.width = 40;
        attackArea.height = 40;
        price = 180;
        description = "[" + name + " · Tier 1]\nChops trees faster and\nbreaks Hardwood Stumps.";
    }
}
