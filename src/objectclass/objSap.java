package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objSap extends Entity {
    public static final String objName = "Sap";

    public objSap(Gamepanel gp) {
        super(gp);
        type = type_resource;
        name = objName;
        stackable = true;
        price = 2;
        down1 = PixelArtIcons.get("sap", gp.PlayerTileSize);
        description = "[" + name + "]\nSticky tree resin used for\nField Snacks & fertilizers.";
    }
}
