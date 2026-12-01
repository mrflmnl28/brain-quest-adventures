package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objLooseStone extends Entity {
    public static final String objName = "Loose Stone";

    public objLooseStone(Gamepanel gp) {
        super(gp);
        type = type_resource;
        name = objName;
        stackable = true;
        price = 2;
        down1 = PixelArtIcons.get("stone", gp.PlayerTileSize);
        description = "[" + name + "]\nRough island stone used for\nfurnaces, paths, and tools.";
    }
}
