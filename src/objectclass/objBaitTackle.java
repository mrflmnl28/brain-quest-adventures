package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

/**
 * Fishing Bait & Tackle items for Pillar 4:
 * - Bait (-50% bite time), Wild Bait (-60% bite time + 20% double fish!)
 * - Trap Bobber (-33% escape drain), Cork Bobber (+24px catch bar),
 *   Spinner (-25% bite wait), Treasure Hunter (+25% treasure + pause drain on chest)
 */
public class objBaitTackle extends Entity {
    public static final String BAIT = "Bait";
    public static final String WILD_BAIT = "Wild Bait";
    public static final String TRAP_BOBBER = "Trap Bobber";
    public static final String CORK_BOBBER = "Cork Bobber";
    public static final String SPINNER = "Spinner";
    public static final String TREASURE_HUNTER = "Treasure Hunter";

    public static final int DEFAULT_TACKLE_USES = 20;

    public objBaitTackle(Gamepanel gp, String itemName) {
        super(gp);
        this.name = itemName;
        switch (itemName) {
            case WILD_BAIT:
                this.type = type_bait;
                this.stackable = true;
                this.price = 25;
                this.down1 = PixelArtIcons.get("bait_wild", gp.PlayerTileSize);
                this.description = "[" + name + "]\nAttaches to Fiberglass or Iridium Rod.\n-60% bite wait & 20% chance for double fish!";
                break;
            case TRAP_BOBBER:
                this.type = type_tackle;
                this.stackable = false;
                this.price = 500;
                this.down1 = PixelArtIcons.get("tackle_trap_bobber", gp.PlayerTileSize);
                this.description = "[" + name + "]\nIridium Rod Tackle (20 uses).\nFish escape 33% slower while outside your bar.";
                break;
            case CORK_BOBBER:
                this.type = type_tackle;
                this.stackable = false;
                this.price = 750;
                this.down1 = PixelArtIcons.get("tackle_cork_bobber", gp.PlayerTileSize);
                this.description = "[" + name + "]\nIridium Rod Tackle (20 uses).\nAdds +24px height to your green catch bar!";
                break;
            case SPINNER:
                this.type = type_tackle;
                this.stackable = false;
                this.price = 500;
                this.down1 = PixelArtIcons.get("tackle_spinner", gp.PlayerTileSize);
                this.description = "[" + name + "]\nIridium Rod Tackle (20 uses).\nCuts bite waiting time by an extra 25%!";
                break;
            case TREASURE_HUNTER:
                this.type = type_tackle;
                this.stackable = false;
                this.price = 750;
                this.down1 = PixelArtIcons.get("tackle_treasure", gp.PlayerTileSize);
                this.description = "[" + name + "]\nIridium Rod Tackle (20 uses).\n+25% treasure odds & pauses fish drain on chests!";
                break;
            case BAIT:
            default:
                this.name = BAIT;
                this.type = type_bait;
                this.stackable = true;
                this.price = 5;
                this.down1 = PixelArtIcons.get("bait_basic", gp.PlayerTileSize);
                this.description = "[" + this.name + "]\nAttaches to Fiberglass or Iridium Rod.\n-50% bite wait time; also baits Crab Pots!";
                break;
        }
    }

    public static boolean isBaitName(String raw) {
        return BAIT.equals(raw) || WILD_BAIT.equals(raw);
    }

    public static boolean isTackleName(String raw) {
        return TRAP_BOBBER.equals(raw) || CORK_BOBBER.equals(raw)
                || SPINNER.equals(raw) || TREASURE_HUNTER.equals(raw);
    }

    public static objBaitTackle forName(Gamepanel gp, String raw) {
        if (isBaitName(raw) || isTackleName(raw)) {
            return new objBaitTackle(gp, raw);
        }
        return null;
    }
}
