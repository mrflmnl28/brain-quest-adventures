package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objClayShard extends Entity {
    public static final String objName = "Clay Shard";

    public objClayShard(Gamepanel gp) {
        super(gp);
        type = type_resource;
        name = objName;
        stackable = true;
        price = 25;
        down1 = PixelArtIcons.get("clay_shard", gp.PlayerTileSize);
        description = "[" + name + "]\nAncient pottery shard dug\nfrom wiggly island soil.";
    }
}
