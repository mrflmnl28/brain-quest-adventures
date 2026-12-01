package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objDewberrySeeds extends Entity {
    public static final String objName = "Dewberry Seeds";

    public objDewberrySeeds(Gamepanel gp) {
        super(gp);
        type = type_seed;
        cropId = "dewberry";
        name = objName;
        stackable = true;
        price = 50;
        down1 = PixelArtIcons.get("seed_berry", gp.PlayerTileSize);
        description = "[" + name + "]\n6 watered days; regrows every\n3 watered days! Spring/Summer.";
    }
}
