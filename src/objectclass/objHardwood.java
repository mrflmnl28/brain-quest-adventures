package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objHardwood extends Entity {
    public static final String objName = "Hardwood";

    public objHardwood(Gamepanel gp) {
        super(gp);
        type = type_resource;
        name = objName;
        stackable = true;
        price = 15;
        down1 = PixelArtIcons.get("hardwood", gp.PlayerTileSize);
        description = "[" + name + "]\nDense timber harvested from\nlarge stumps (Copper Axe+).";
    }
}
