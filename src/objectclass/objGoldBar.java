package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objGoldBar extends Entity {
    public static final String objName = "Gold Bar";

    public objGoldBar(Gamepanel gp) {
        super(gp);
        type = type_resource;
        name = objName;
        price = 350;
        stackable = true;
        down1 = PixelArtIcons.get("gold_bar", gp.PlayerTileSize);
        description = "[" + name + "]\nRefined golden ingot.\nUsed for Tier-3 Gold tool upgrades.";
    }
}
