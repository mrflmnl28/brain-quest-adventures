package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objSunturnipSeeds extends Entity {
    public static final String objName = "Sunturnip Seeds";

    public objSunturnipSeeds(Gamepanel gp) {
        super(gp);
        type = type_seed;
        cropId = "sunturnip";
        name = objName;
        stackable = true;
        price = 20;
        down1 = PixelArtIcons.get("seed_turnip", gp.PlayerTileSize);
        description = "[" + name + "]\nGrows in 4 watered days.\nSeasons: Spring, Summer, Autumn.";
    }
}
