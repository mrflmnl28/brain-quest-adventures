package entity;

/**
 * Canonical 4-hero roster for Brain Quest Adventures.
 * Preserves legacy database/test character IDs ("FIGHTER", "GIRL", "SCHOOLGIRL", "BLACKHAIR")
 * while driving the native 24x24 4-layer equipment sprite system.
 */
public enum HeroClass {
    FIGHTER(
            "FIGHTER",
            "Fighter",
            "Blade",
            "THE FIGHTER",
            "fighter",
            "wpn",
            "strike",
            "stick",
            "tunic",
            "hair",
            "A resolute front-line warrior who grows from a humble stick into obsidian Sovereign plate.",
            "A resolute blade-master forged for the front lines. Starting with a weathered stick and rough tunic, the Fighter tempers steel, horned helms, and obsidian armor to shatter every trial standing in Veridale's path.",
            new String[]{"Wooden Stick", "Iron Blade", "Steel Broadsword", "Gold Greatsword", "Sovereign Blade"},
            new String[]{"Rough Tunic", "Leather Vest", "Vanguard Coat", "Steel Plate", "Obsidian Plate"},
            new String[]{"Spiky Hair", "Raider Cap", "Knight Coif", "Horned Helm", "Sovereign Helm"}
    ),
    RANGER(
            "GIRL",
            "Ranger",
            "Scout",
            "THE RANGER",
            "ranger",
            "bow",
            "aim",
            "twig",
            "wrap",
            "topknot",
            "A keen-eyed trailblazer wielding crafted bows from twig shortbows to winged Valkyrie and Royal warbows.",
            "A nimble woodland scout with sharp eyes and steady hands. Armed with hand-carved bows, cloaks, and winged Valkyrie crests, the Ranger tracks secrets across forests, cliffs, and frozen ridges.",
            new String[]{"Twig Bow", "Hunter Shortbow", "Recurve Bow", "Emberbow", "Valkyrie Bow", "Royal Warbow"},
            new String[]{"Forager Wrap", "Scout Tunic", "Woodsman Poncho", "Falconer Coat", "Shadow Cloak", "Valkyrie Mail", "Royal Cloak"},
            new String[]{"Ranger Topknot", "Scout Tricorn", "Falconer Plume", "Shadow Hood", "Valkyrie Wings", "Royal Hood"}
    ),
    SCHOLAR(
            "SCHOOLGIRL",
            "Scholar",
            "Sage",
            "THE SCHOLAR",
            "scholar",
            "wand",
            "cast",
            "wood_wand",
            "novice",
            "ginger",
            "An arcane sage channeling elemental wands, robes, and the endgame Starlight Wand.",
            "An inquisitive arcane sage who turns every puzzle into power. Progressing from a simple wood wand to crystal, frost, ember, and Starlight wands, the Scholar commands wisdom and elemental craft.",
            new String[]{"Wood Wand", "Sapphire Wand", "Amethyst Wand", "Verdant Wand", "Frost Wand", "Ember Wand", "Starlight Wand"},
            new String[]{"Novice Robe", "Acolyte Robe", "Mystic Mantle", "Druid Vestments", "Cryo Robe", "Pyro Mantle", "Archmage Regalia"},
            new String[]{"Ginger Locks", "Silver Circlet", "Mystic Half-Hood", "Druid Cowl", "Cryo Hood", "Pyro Hood", "Archmage Hat"}
    ),
    WANDERER(
            "BLACKHAIR",
            "Wanderer",
            "Rogue",
            "THE WANDERER",
            "wanderer",
            "wpn",
            "slash",
            "twin_sticks",
            "drifter",
            "tousled",
            "A swift dual-wielding rogue striking with paired sticks, shivs, kukris, and Eclipse Blades.",
            "A quick-footed drifter who fights with paired weapons in both hands. Starting with twin sticks and mastering shivs, dirks, venom fangs, and Eclipse Blades, the Wanderer stays two steps ahead of every foe.",
            new String[]{"Twin Sticks", "Iron Shivs", "Steel Dirks", "Curved Kukris", "Venom Fangs", "Ruby Kris", "Eclipse Blades"},
            new String[]{"Drifter Tunic", "Cutpurse Vest", "Brigand Garb", "Corsair Coat", "Nightblade Suit", "Phantom Garb", "Eclipse Shroud"},
            new String[]{"Tousled Hair", "Rogue Bandana", "Brigand Mask", "Nomad Hood", "Nightblade Cowl", "Phantom Hood", "Eclipse Hood"}
    );

    public final String legacyId;
    public final String displayName;
    public final String role;
    public final String title;
    public final String assetFolder;
    public final String weaponPrefix;
    public final String attackPoseSuffix;
    public final String starterWeaponLayer;
    public final String starterArmorLayer;
    public final String starterHeadLayer;
    public final String shortSummary;
    public final String fullDescription;
    public final String[] weaponProgression;
    public final String[] armorProgression;
    public final String[] headProgression;

    HeroClass(String legacyId,
              String displayName,
              String role,
              String title,
              String assetFolder,
              String weaponPrefix,
              String attackPoseSuffix,
              String starterWeaponLayer,
              String starterArmorLayer,
              String starterHeadLayer,
              String shortSummary,
              String fullDescription,
              String[] weaponProgression,
              String[] armorProgression,
              String[] headProgression) {
        this.legacyId = legacyId;
        this.displayName = displayName;
        this.role = role;
        this.title = title;
        this.assetFolder = assetFolder;
        this.weaponPrefix = weaponPrefix;
        this.attackPoseSuffix = attackPoseSuffix;
        this.starterWeaponLayer = starterWeaponLayer;
        this.starterArmorLayer = starterArmorLayer;
        this.starterHeadLayer = starterHeadLayer;
        this.shortSummary = shortSummary;
        this.fullDescription = fullDescription;
        this.weaponProgression = weaponProgression;
        this.armorProgression = armorProgression;
        this.headProgression = headProgression;
    }

    public static HeroClass fromId(String raw) {
        if (raw == null || raw.isBlank()) {
            return FIGHTER;
        }
        String key = raw.trim().toUpperCase();
        switch (key) {
            case "FIGHTER":
            case "BLADE":
            case "RICHKID":
                return FIGHTER;
            case "GIRL":
            case "RANGER":
            case "SCOUT":
                return RANGER;
            case "SCHOOLGIRL":
            case "SCHOLAR":
            case "SAGE":
                return SCHOLAR;
            case "BLACKHAIR":
            case "WANDERER":
            case "ROGUE":
            case "REDHEAD":
                return WANDERER;
            default:
                return FIGHTER;
        }
    }

    public static HeroClass byRosterIndex(int index) {
        HeroClass[] all = values();
        return all[Math.floorMod(index, all.length)];
    }

    public String starterWeaponItemName() {
        return weaponProgression[0];
    }

    public String starterArmorItemName() {
        return armorProgression[0];
    }

    public String starterHeadItemName() {
        return headProgression[0];
    }

    /** Visual weapon layer equivalent for non-class mine milestone swords (e.g. Steel Cutlass, Emberblade). */
    public String visualWeaponForMilestone(String itemName) {
        if (itemName == null) return starterWeaponLayer;
        if ("Steel Cutlass".equals(itemName)) {
            switch (this) {
                case FIGHTER: return "steel_blade";
                case RANGER: return "recurve";
                case SCHOLAR: return "amethyst_wand";
                case WANDERER: return "steel_dirks";
            }
        }
        if ("Emberblade".equals(itemName)) {
            switch (this) {
                case FIGHTER: return "gold_blade";
                case RANGER: return "emberbow";
                case SCHOLAR: return "ember_wand";
                case WANDERER: return "ruby_kris";
            }
        }
        return starterWeaponLayer;
    }
}
