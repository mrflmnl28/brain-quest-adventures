package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

/** Galvanized Steel Milk Pail for milking Dairy Cows on the West Meadow. */
public class objMilkPail extends Entity {
    public static final String objName = "Milk Pail";

    public objMilkPail(Gamepanel gp) {
        super(gp);
        this.type = type_milkPail;
        this.name = objName;
        this.price = 450;
        this.toolTier = 0;
        this.attackValue = 0;
        this.down1 = PixelArtIcons.get("milk_pail", gp.PlayerTileSize);
        this.description = "[" + name + "]\nSelect on hotbar & press [Space/J]\nfacing a Dairy Cow to collect Milk!";
    }
}
