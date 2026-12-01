package objectclass;

import entity.Entity;
import farming.HoeDirtPlot;
import my2dgame.Gamepanel;

public class objQualitySoil extends Entity {
    public static final String objName = "Quality Soil";

    public objQualitySoil(Gamepanel gp) {
        super(gp);
        type = type_fertilizer;
        fertilizerKind = HoeDirtPlot.FERT_QUALITY;
        name = objName;
        stackable = true;
        price = 25;
        down1 = PixelArtIcons.get("fert_quality", gp.PlayerTileSize);
        description = "[" + name + "]\nApply to tilled soil to boost\nSilver & Gold harvest quality.";
    }
}
