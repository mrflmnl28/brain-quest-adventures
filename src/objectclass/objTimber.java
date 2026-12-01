package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objTimber extends Entity {
    public static final String objName = "Timber";

    public objTimber(Gamepanel gp) {
        super(gp);
        type = type_resource;
        name = objName;
        stackable = true;
        price = 2;
        down1 = PixelArtIcons.get("timber", gp.PlayerTileSize);
        description = "[" + name + "]\nSturdy island timber used\nfor crafting and repairs.";
    }
}
