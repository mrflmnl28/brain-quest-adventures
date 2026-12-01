package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objGeode extends Entity {
    public static final String objName = "River Geode";

    public objGeode(Gamepanel gp) {
        super(gp);
        type = type_resource;
        name = objName;
        price = 65;
        stackable = true;
        down1 = PixelArtIcons.get("geode", gp.PlayerTileSize);
        description = "[" + name + "]\nHollow mineral-rich stone found in\ntreasure chests & mines. Sells for 65g.";
    }
}
