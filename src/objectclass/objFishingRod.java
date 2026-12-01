package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

/**
 * 3-Tier Fishing Rods (Pillar 4):
 * - Tier 0: Bamboo Fishing Rod (starter, cast range 5)
 * - Tier 1: Fiberglass Rod (1200g, Bait slot, cast range 6)
 * - Tier 2: Iridium Rod (4000g, Bait + Tackle slots, cast range 7)
 */
public class objFishingRod extends Entity {
    public static final String objName = "Bamboo Fishing Rod";
    public static final String FIBERGLASS_ROD = "Fiberglass Rod";
    public static final String IRIDIUM_ROD = "Iridium Rod";

    public objFishingRod(Gamepanel gp) {
        this(gp, 0);
    }

    public objFishingRod(Gamepanel gp, int tier) {
        super(gp);
        type = type_fishingRod;
        toolTier = Math.max(0, Math.min(2, tier));
        attackValue = 1 + toolTier;
        if (toolTier == 2) {
            name = IRIDIUM_ROD;
            price = 4000;
            down1 = PixelArtIcons.get("fishing_rod_iridium", gp.PlayerTileSize);
            description = "[" + name + "]\nMaster angler rod (Bait + Tackle slots, Range 7).\nAttach Bait & Tackle from your Bag [C]!";
        } else if (toolTier == 1) {
            name = FIBERGLASS_ROD;
            price = 1200;
            down1 = PixelArtIcons.get("fishing_rod_fiberglass", gp.PlayerTileSize);
            description = "[" + name + "]\nUpgraded rod (Bait slot, Range 6).\nAttach Bait from your Bag [C] for faster bites!";
        } else {
            name = objName;
            price = 100;
            down1 = PixelArtIcons.get("fishing_rod", gp.PlayerTileSize);
            description = "[" + name + "]\nHold [Space/J] facing water to charge,\nrelease to cast. Press on [!] to hook!";
        }
    }

    public boolean supportsBait() {
        return toolTier >= 1;
    }

    public boolean supportsTackle() {
        return toolTier >= 2;
    }

    public static objFishingRod forName(Gamepanel gp, String rawName) {
        if (FIBERGLASS_ROD.equals(rawName)) return new objFishingRod(gp, 1);
        if (IRIDIUM_ROD.equals(rawName)) return new objFishingRod(gp, 2);
        if (objName.equals(rawName)) return new objFishingRod(gp, 0);
        return null;
    }
}
