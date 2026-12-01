package objectclass;

import entity.Entity;
import farming.HoeDirtPlot;
import my2dgame.Gamepanel;

public class objSwiftMulch extends Entity {
    public static final String objName = "Swift Mulch";

    public objSwiftMulch(Gamepanel gp) {
        super(gp);
        type = type_fertilizer;
        fertilizerKind = HoeDirtPlot.FERT_SWIFT;
        name = objName;
        stackable = true;
        price = 35;
        down1 = PixelArtIcons.get("fert_swift", gp.PlayerTileSize);
        description = "[" + name + "]\nApply to tilled soil to cut\ncrop growth time by 25%.";
    }
}
