package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

/**
 * Equipable Passive Rings (2 dedicated Ring Slots on the Character Screen [C]),
 * modeled on Stardew Valley's iconic ring system.
 * Kept strictly separate from objHeroGear so Blacksmith Hero Gear progression stays untouched.
 */
public class objRing extends Entity {
    public static final String GLOW_RING      = "Glow Ring";
    public static final String MAGNET_RING    = "Magnet Ring";
    public static final String RUBY_RING      = "Ruby Ring";
    public static final String CRABSHELL_RING = "Crabshell Ring";
    public static final String VAMPIRE_RING   = "Vampire Ring";
    public static final String SAVAGE_RING    = "Savage Ring";
    public static final String BURGLAR_RING   = "Burglar's Ring";
    public static final String IRIDIUM_BAND   = "Iridium Band";

    public final String ringId;
    public final String iconKey;
    public final String shortEffect;
    public final int glowRadiusPx;
    public final int magnetRadiusPx;
    public final int bonusAttack;
    public final int bonusDefense;
    public final int vampireHeal;
    public final int savageTicks;
    public final int burglarRolls;

    private objRing(Gamepanel gp, String ringId, String name, String iconKey, int price,
                    String shortEffect, String description,
                    int glowRadiusPx, int magnetRadiusPx, int bonusAttack, int bonusDefense,
                    int vampireHeal, int savageTicks, int burglarRolls) {
        super(gp);
        this.type = type_ring;
        this.stackable = false;
        this.ringId = ringId;
        this.name = name;
        this.iconKey = iconKey;
        this.price = price;
        this.shortEffect = shortEffect;
        this.description = description;
        this.glowRadiusPx = glowRadiusPx;
        this.magnetRadiusPx = magnetRadiusPx;
        this.bonusAttack = bonusAttack;
        this.bonusDefense = bonusDefense;
        this.vampireHeal = vampireHeal;
        this.savageTicks = savageTicks;
        this.burglarRolls = burglarRolls;
        this.down1 = PixelArtIcons.get(iconKey, gp.PlayerTileSize);
    }

    public static objRing forName(Gamepanel gp, String name) {
        if (name == null) return null;
        switch (name) {
            case GLOW_RING:
                return new objRing(gp, "glow", GLOW_RING, "ring_glow", 250,
                        "Warm light aura (175px) in Mines & Night",
                        "[" + GLOW_RING + "]\nEmits a constant warm halo in dark\nMines, Dungeons & Night Overworld.\nStacks when wearing 2 Glow Rings.",
                        175, 0, 0, 0, 0, 0, 0);
            case MAGNET_RING:
                return new objRing(gp, "magnet", MAGNET_RING, "ring_magnet", 300,
                        "Pulls loot (4.5 tiles) & +15% Mine ore",
                        "[" + MAGNET_RING + "]\nMagnetically draws nearby ground\ndrops within 4.5 tiles & +15% extra\nore chance in Mines. Stacks cleanly.",
                        0, 216, 0, 0, 0, 0, 0);
            case RUBY_RING:
                return new objRing(gp, "ruby", RUBY_RING, "ring_ruby", 400,
                        "+2 Attack power (all classes & skills)",
                        "[" + RUBY_RING + "]\nFaceted crimson ruby band.\nPassive: +2 Attack on melee, bows,\nspells & skills. Stacks up to +4.",
                        0, 0, 2, 0, 0, 0, 0);
            case CRABSHELL_RING:
                return new objRing(gp, "crabshell", CRABSHELL_RING, "ring_crabshell", 500,
                        "+3 Defense (reduces monster & blast dmg)",
                        "[" + CRABSHELL_RING + "]\nCarved coral-bronze carapace band.\nPassive: +3 Defense against monsters\nand mining blasts. Guild reward.",
                        0, 0, 0, 3, 0, 0, 0);
            case VAMPIRE_RING:
                return new objRing(gp, "vampire", VAMPIRE_RING, "ring_vampire", 650,
                        "Restores +1 HP on every enemy slain",
                        "[" + VAMPIRE_RING + "]\nObsidian fang-set garnet ring.\nPassive: Siphons +1 HP whenever you\nslay an Overworld or Mine monster.",
                        0, 0, 0, 0, 1, 0, 0);
            case SAVAGE_RING:
                return new objRing(gp, "savage", SAVAGE_RING, "ring_savage", 600,
                        "+2 Speed burst (3s) after slaying a foe",
                        "[" + SAVAGE_RING + "]\nWinged emerald-gold battle band.\nPassive: +2 Move Speed for 3s after\nevery monster defeat (5s if dual).",
                        0, 0, 0, 0, 0, 180, 0);
            case BURGLAR_RING:
                return new objRing(gp, "burglar", BURGLAR_RING, "ring_burglar", 750,
                        "Guaranteed bonus loot on monster kills",
                        "[" + BURGLAR_RING + "]\nGilded sapphire signet of fortune.\nPassive: Monsters drop extra coins,\ncoal, ores, geodes & gems on defeat.",
                        0, 0, 0, 0, 0, 0, 1);
            case IRIDIUM_BAND:
                return new objRing(gp, "iridium", IRIDIUM_BAND, "ring_iridium", 1800,
                        "Glow (230px) + Magnet (5t) + +3 Attack",
                        "[" + IRIDIUM_BAND + "]\nLegendary star-crowned iridium band.\nCombines Glow (230px), Magnet (5.0t),\nand +3 Attack in one ring slot!",
                        230, 240, 3, 0, 0, 0, 0);
            default:
                return null;
        }
    }
}
