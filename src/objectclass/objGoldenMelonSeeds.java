package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objGoldenMelonSeeds extends Entity {
    public static final String objName = "Golden Melon Seeds";

    public objGoldenMelonSeeds(Gamepanel gp) {
        super(gp);
        type = type_seed;
        cropId = "golden_melon";
        name = objName;
        stackable = true;
        price = 80;
        down1 = PixelArtIcons.get("seed_melon", gp.PlayerTileSize);
        description = "[" + name + "]\nHigh-value 10-day crop.\nSeasons: Summer, Autumn.";
    }
}
