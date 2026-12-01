package objectclass;

import entity.Entity;
import farming.CropDefinition;
import my2dgame.Gamepanel;

/**
 * Data-driven seed packet item for all 9 expanded seasonal crops.
 */
public class objCropSeed extends Entity {
    public objCropSeed(Gamepanel gp, CropDefinition def) {
        super(gp);
        this.type = type_seed;
        this.cropId = def.id;
        this.name = def.seedItemName;
        this.price = def.seedPrice;
        this.stackable = true;
        this.down1 = PixelArtIcons.get(def.seedIconKey, gp.PlayerTileSize);
        String regrow = def.regrowsAfterHarvest() ? (" Regrows every " + def.regrowDays + "d!") : "";
        String giant = def.canBecomeGiant ? " Can grow 3x3 Giant!" : "";
        this.description = "[" + this.name + "]\nSeasons: " + def.seasonsLabel()
                + " (" + def.totalGrowDays() + " watered days)." + regrow + giant;
    }

    public static objCropSeed forName(Gamepanel gp, String seedName) {
        if (seedName == null) return null;
        if (objSunturnipSeeds.objName.equals(seedName)
                || objDewberrySeeds.objName.equals(seedName)
                || objGoldenMelonSeeds.objName.equals(seedName)) {
            return null;
        }
        CropDefinition def = CropDefinition.bySeedItemName(seedName);
        if (def == null) return null;
        return new objCropSeed(gp, def);
    }
}
