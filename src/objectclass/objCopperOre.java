package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objCopperOre extends Entity {
    public static final String objName = "Copper Ore";

    public objCopperOre(Gamepanel gp) {
        super(gp);
        type = type_resource;
        name = objName;
        price = 15;
        stackable = true;
        down1 = PixelArtIcons.get("copper_ore", gp.PlayerTileSize);
        description = "[" + name + "]\nRaw copper chunk.\nSmelt 5 + 1 Coal in a Furnace.";
    }
}
