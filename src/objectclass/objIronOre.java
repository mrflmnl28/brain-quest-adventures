package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objIronOre extends Entity {
    public static final String objName = "Iron Ore";

    public objIronOre(Gamepanel gp) {
        super(gp);
        type = type_resource;
        name = objName;
        price = 30;
        stackable = true;
        down1 = PixelArtIcons.get("iron_ore", gp.PlayerTileSize);
        description = "[" + name + "]\nDense grey ore.\nSmelt 5 + 1 Coal in a Furnace.";
    }
}
