package objectclass;

import entity.Entity;
import farming.HoeDirtPlot;
import my2dgame.Gamepanel;

public class objMoistureGel extends Entity {
    public static final String objName = "Moisture Gel";

    public objMoistureGel(Gamepanel gp) {
        super(gp);
        type = type_fertilizer;
        fertilizerKind = HoeDirtPlot.FERT_MOISTURE;
        name = objName;
        stackable = true;
        price = 30;
        down1 = PixelArtIcons.get("fert_moisture", gp.PlayerTileSize);
        description = "[" + name + "]\nApply to tilled soil for a 50%\nchance to stay watered overnight.";
    }
}
