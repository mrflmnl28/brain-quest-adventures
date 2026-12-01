package objectclass;

import my2dgame.Gamepanel;

public class objCopperWateringCan extends objWateringCan {
    public static final String objName = "Copper Watering Can";

    public objCopperWateringCan(Gamepanel gp) {
        super(gp);
        toolTier = 1;
        name = objName;
        waterCanMax = 55;
        waterLeft = 55;
        price = 180;
        down1 = PixelArtIcons.get("copper_watering_can", gp.PlayerTileSize);
        updateDescription();
    }
}
