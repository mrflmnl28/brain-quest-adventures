package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objTreeSeed extends Entity {
    public static final String objName = "Tree Seed";

    public objTreeSeed(Gamepanel gp) {
        super(gp);
        type = type_resource;
        name = objName;
        stackable = true;
        price = 5;
        down1 = PixelArtIcons.get("tree_seed", gp.PlayerTileSize);
        description = "[" + name + "]\nDropped by trees. Used for\nField Snacks or replanting.";
    }
}
