package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

/**
 * Artisan Tree Tapper outputs: Oak Resin (from Island Oaks, crafts Kegs)
 * and Pine Tar (from Winter Snow Pines, crafts high-tier gear & tackles).
 */
public class objTreeResin extends Entity {
    public static final String OAK_RESIN = "Oak Resin";
    public static final String PINE_TAR = "Pine Tar";

    public objTreeResin(Gamepanel gp, String resinName, int sellPrice, String iconKey, String desc) {
        super(gp);
        this.type = type_resource;
        this.name = resinName;
        this.price = sellPrice;
        this.stackable = true;
        this.down1 = PixelArtIcons.get(iconKey, gp.PlayerTileSize);
        this.description = "[" + name + "]\n" + desc + "\nSells for " + price + "g.";
    }

    public static boolean isResinName(String name) {
        return OAK_RESIN.equals(name) || PINE_TAR.equals(name);
    }

    public static objTreeResin forName(Gamepanel gp, String name) {
        if (OAK_RESIN.equals(name)) {
            return new objTreeResin(gp, OAK_RESIN, 150, "oak_resin",
                    "Sticky golden resin tapped from mature Island Oaks.\nEssential for crafting Kegs!");
        }
        if (PINE_TAR.equals(name)) {
            return new objTreeResin(gp, PINE_TAR, 100, "pine_tar",
                    "Aromatic evergreen tar tapped from Winter Snow Pines.\nUsed for crafting farm & fishing gear.");
        }
        return null;
    }
}
