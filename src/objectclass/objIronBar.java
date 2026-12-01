package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objIronBar extends Entity {
    public static final String objName = "Iron Bar";

    public objIronBar(Gamepanel gp) {
        super(gp);
        type = type_resource;
        name = objName;
        price = 180;
        stackable = true;
        down1 = PixelArtIcons.get("iron_bar", gp.PlayerTileSize);
        description = "[" + name + "]\nRefined iron ingot.\nUsed for Quality Sprinklers & upgrades.";
    }
}
