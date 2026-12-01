package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objCoal extends Entity {
    public static final String objName = "Coal";

    public objCoal(Gamepanel gp) {
        super(gp);
        type = type_resource;
        name = objName;
        price = 20;
        stackable = true;
        down1 = PixelArtIcons.get("coal", gp.PlayerTileSize);
        description = "[" + name + "]\nHigh-heat furnace fuel.\nUsed for smelting bars & crafting.";
    }
}
