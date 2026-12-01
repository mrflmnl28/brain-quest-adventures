package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objGoldOre extends Entity {
    public static final String objName = "Gold Ore";

    public objGoldOre(Gamepanel gp) {
        super(gp);
        type = type_resource;
        name = objName;
        price = 60;
        stackable = true;
        down1 = PixelArtIcons.get("gold_ore", gp.PlayerTileSize);
        description = "[" + name + "]\nLustrous Ember Depths ore.\nSmelt 5 + 1 Coal in a Furnace.";
    }
}
