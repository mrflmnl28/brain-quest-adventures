package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objCopperBar extends Entity {
    public static final String objName = "Copper Bar";

    public objCopperBar(Gamepanel gp) {
        super(gp);
        type = type_resource;
        name = objName;
        price = 90;
        stackable = true;
        down1 = PixelArtIcons.get("copper_bar", gp.PlayerTileSize);
        description = "[" + name + "]\nSmelted copper ingot.\nUsed for Sprinklers & tool upgrades.";
    }
}
