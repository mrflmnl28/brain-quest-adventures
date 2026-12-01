package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objHoe extends Entity {
    public static final String objName = "Starter Hoe";

    public objHoe(Gamepanel gp) {
        super(gp);
        type = type_hoe;
        toolTier = 0;
        name = objName;
        down1 = PixelArtIcons.get("hoe", gp.PlayerTileSize);
        attackValue = 1;
        attackArea.width = 40;
        attackArea.height = 40;
        price = 20;
        description = "[" + name + "]\nUncovers wiggly dig spots\nand tills farm soil.";
    }
}
