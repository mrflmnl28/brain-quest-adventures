package objectclass;

import entity.Entity;
import entity.HeroClass;
import entity.HeroSpriteRenderer;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import my2dgame.Gamepanel;

/**
 * Data-driven factory for all 4 heroes' progressive layered equipment:
 * Weapons (type_sword), Armors/Robes (type_armor), and Headgears/Hair (type_headgear).
 * Every item renders directly from native 24x24 hero sprite layers and generates a crisp icon.
 */
public final class objHeroGear {
    public enum Slot {
        WEAPON,
        ARMOR,
        HEADGEAR,
        SHIELD
    }

    public static final class GearSpec {
        public final String itemName;
        public final HeroClass hero;
        public final Slot slot;
        public final String layerId;
        public final int tier;
        public final int statValue; // attackValue for WEAPON, defenseValue for ARMOR/HEADGEAR
        public final int price;
        public final int attackWidth;
        public final int attackHeight;
        public final String flavor;

        public GearSpec(String itemName, HeroClass hero, Slot slot, String layerId, int tier,
                        int statValue, int price, int attackWidth, int attackHeight, String flavor) {
            this.itemName = itemName;
            this.hero = hero;
            this.slot = slot;
            this.layerId = layerId;
            this.tier = tier;
            this.statValue = statValue;
            this.price = price;
            this.attackWidth = attackWidth;
            this.attackHeight = attackHeight;
            this.flavor = flavor;
        }
    }

    private static final Map<String, GearSpec> REGISTRY = new LinkedHashMap<>();

    static {
        // ===== 1. FIGHTER / BLADE (5 Weapons, 5 Armors, 5 Headgears) =====
        regW("Wooden Stick",      HeroClass.FIGHTER, "stick",           1, 10,   10, 36, 36, "Sturdy training branch. Reliable starter reach.");
        regW("Iron Blade",        HeroClass.FIGHTER, "iron_blade",      2, 12,  140, 40, 40, "Balanced iron sword forged for Veridale roads.");
        regW("Steel Broadsword",  HeroClass.FIGHTER, "steel_blade",     3, 15,  320, 42, 42, "Wide tempered steel blade with crisp cleaving edge.");
        regW("Gold Greatsword",   HeroClass.FIGHTER, "gold_blade",      4, 20,  720, 46, 46, "Gilded champion greatsword forged in deep strata.");
        regW("Sovereign Blade",   HeroClass.FIGHTER, "sovereign_blade", 5, 28, 1400, 50, 50, "Obsidian-and-gold endgame blade of the Sovereign.");

        regA("Rough Tunic",       HeroClass.FIGHTER, "tunic",           1,  0,   10, "Simple travel tunic worn on day one.");
        regA("Leather Vest",      HeroClass.FIGHTER, "leather",         2,  2,  120, "Reinforced boiled leather vest.");
        regA("Vanguard Coat",     HeroClass.FIGHTER, "vanguard",        3,  4,  280, "Armored crimson vanguard surcoat.");
        regA("Steel Plate",       HeroClass.FIGHTER, "plate",           4,  7,  620, "Heavy articulated steel breastplate.");
        regA("Obsidian Plate",    HeroClass.FIGHTER, "sovereign",       5, 11, 1250, "Regal obsidian plate trimmed in Sovereign gold.");

        regH("Spiky Hair",        HeroClass.FIGHTER, "hair",            1,  0,    0, "Default Fighter hairstyle.");
        regH("Raider Cap",        HeroClass.FIGHTER, "raider",          2,  1,  110, "Studded leather-and-iron raider helm.");
        regH("Knight Coif",       HeroClass.FIGHTER, "knight",          3,  3,  260, "Polished steel coif and brow guard.");
        regH("Horned Helm",       HeroClass.FIGHTER, "horned",          4,  5,  540, "Champion's iron helm crowned with twin horns.");
        regH("Sovereign Helm",    HeroClass.FIGHTER, "sovereign",       5,  8, 1100, "Crowned obsidian visor of the Sovereign.");

        regS("Iron Kite Shield",  HeroClass.FIGHTER, "iron",            2,  3,  260, "Riveted steel heater shield forged for heavy guard & parry.");
        regS("Sovereign Aegis",   HeroClass.FIGHTER, "sovereign",       4,  7, 1050, "Obsidian-and-gold winged Sovereign shield of unwavering poise.");

        // ===== 2. RANGER / SCOUT (6 Bows, 7 Armors, 6 Headgears) =====
        regW("Twig Bow",          HeroClass.RANGER, "twig",             1, 10,   10, 40, 40, "Hand-strung woodland branch bow.");
        regW("Hunter Shortbow",   HeroClass.RANGER, "shortbow",         2, 12,  140, 42, 42, "Supple scout shortbow built for quick volleys.");
        regW("Recurve Bow",       HeroClass.RANGER, "recurve",          3, 14,  300, 44, 44, "Laminated recurve bow with keen snap.");
        regW("Emberbow",          HeroClass.RANGER, "emberbow",         4, 18,  560, 46, 46, "Fire-kissed falconer bow glowing with embers.");
        regW("Valkyrie Bow",      HeroClass.RANGER, "valkyrie_bow",     5, 23,  940, 48, 48, "Silver-winged warbow of the Valkyrie order.");
        regW("Royal Warbow",      HeroClass.RANGER, "royal_bow",        6, 28, 1400, 52, 52, "Sovereign gold-inlaid warbow of unmatched precision.");

        regA("Forager Wrap",      HeroClass.RANGER, "wrap",             1,  0,   10, "Light green trail wrap for forest travel.");
        regA("Scout Tunic",       HeroClass.RANGER, "scout",            2,  1,  110, "Belted scout tunic with leather shoulder guard.");
        regA("Woodsman Poncho",   HeroClass.RANGER, "woodsman",         3,  3,  240, "Weathered moss-green ranger poncho.");
        regA("Falconer Coat",     HeroClass.RANGER, "falconer",         4,  5,  420, "Crimson-trimmed falconer's hunting coat.");
        regA("Shadow Cloak",      HeroClass.RANGER, "shadow",           5,  7,  640, "Slate-and-indigo nocturnal scout mantle.");
        regA("Valkyrie Mail",     HeroClass.RANGER, "valkyrie",         6,  9,  920, "Gleaming silver-and-azure Valkyrie scale mail.");
        regA("Royal Cloak",       HeroClass.RANGER, "royal",            7, 11, 1250, "Emerald-and-gold royal ranger mantle.");

        regH("Ranger Topknot",    HeroClass.RANGER, "topknot",          1,  0,    0, "Default Ranger topknot hairstyle.");
        regH("Scout Tricorn",     HeroClass.RANGER, "tricorn",          2,  1,  110, "Wide-brimmed forest tricorn hat.");
        regH("Falconer Plume",    HeroClass.RANGER, "falconer",         3,  3,  260, "Feathered falconer cap with scarlet plume.");
        regH("Shadow Hood",       HeroClass.RANGER, "shadow",           4,  4,  480, "Deep cowl woven for silent woodland tracking.");
        regH("Valkyrie Wings",    HeroClass.RANGER, "valkyrie",         5,  6,  820, "Winged silver helm of the Valkyrie.");
        regH("Royal Hood",        HeroClass.RANGER, "royal",            6,  8, 1100, "Gold-trimmed royal ranger hood.");

        regS("Ember Quiver",      HeroClass.RANGER, "quiver_ember",     2,  2,  260, "Charred leather quiver lined with blazing ember-tipped shafts.");
        regS("Valkyrie Quiver",   HeroClass.RANGER, "quiver_valkyrie",  3,  4,  640, "Silver-winged Valkyrie quiver packed with wind-guided arrows.");
        regS("Royal Warquiver",   HeroClass.RANGER, "quiver_royal",     4,  6, 1100, "Crimson-and-gold Sovereign warquiver of unerring royal volleys.");

        // ===== 3. SCHOLAR / SAGE (7 Wands, 7 Robes, 7 Headgears — Wands only!) =====
        regW("Wood Wand",         HeroClass.SCHOLAR, "wood_wand",       1, 10,   10, 40, 40, "Carved oak focus wand for novice spells.");
        regW("Sapphire Wand",     HeroClass.SCHOLAR, "sapphire_wand",   2, 12,  130, 42, 42, "Wand crowned with a clear azure sapphire.");
        regW("Amethyst Wand",     HeroClass.SCHOLAR, "amethyst_wand",   3, 14,  280, 44, 44, "Arcane wand pulsing with mystic violet crystal.");
        regW("Verdant Wand",      HeroClass.SCHOLAR, "verdant_wand",    4, 16,  460, 46, 46, "Living wood wand set with an emerald seed.");
        regW("Frost Wand",        HeroClass.SCHOLAR, "frost_wand",      5, 20,  680, 48, 48, "Glacial prism wand forged from Frost Caverns.");
        regW("Ember Wand",        HeroClass.SCHOLAR, "ember_wand",      6, 24, 1000, 50, 50, "Cinder-core wand radiating volcanic warmth.");
        regW("Starlight Wand",    HeroClass.SCHOLAR, "starlight_wand",  7, 28, 1400, 52, 52, "Archmage's celestial wand crowned in starlight.");

        regA("Novice Robe",       HeroClass.SCHOLAR, "novice",          1,  0,   10, "Simple woven apprentice tunic.");
        regA("Acolyte Robe",      HeroClass.SCHOLAR, "acolyte",         2,  1,  110, "Cobalt scholar robe with silver sash.");
        regA("Mystic Mantle",     HeroClass.SCHOLAR, "mystic",          3,  3,  240, "Olive-and-amethyst mystic vestments.");
        regA("Druid Vestments",   HeroClass.SCHOLAR, "druid",           4,  5,  420, "Forest-emerald cloak blessed by ancient roots.");
        regA("Cryo Robe",         HeroClass.SCHOLAR, "cryo",            5,  7,  640, "Frost-weave cobalt mantle edged in ice-silver.");
        regA("Pyro Mantle",       HeroClass.SCHOLAR, "pyro",            6,  9,  920, "Flame-forged crimson-and-steel mage coat.");
        regA("Archmage Regalia",  HeroClass.SCHOLAR, "archmage",        7, 11, 1250, "Royal purple, emerald, and gold Archmage robe.");

        regH("Ginger Locks",      HeroClass.SCHOLAR, "ginger",          1,  0,    0, "Default Scholar hairstyle.");
        regH("Silver Circlet",    HeroClass.SCHOLAR, "circlet",         2,  1,  100, "Polished silver band that sharpens focus.");
        regH("Mystic Half-Hood",  HeroClass.SCHOLAR, "mystic",          3,  2,  220, "Violet half-hood paired with silver circlet.");
        regH("Druid Cowl",        HeroClass.SCHOLAR, "druid",           4,  4,  400, "Emerald hooded cowl of the grove.");
        regH("Cryo Hood",         HeroClass.SCHOLAR, "cryo",            5,  5,  600, "Insulated frost-blue scholar hood.");
        regH("Pyro Hood",         HeroClass.SCHOLAR, "pyro",            6,  7,  860, "Gold-rimmed flame cowl with ember mask.");
        regH("Archmage Hat",      HeroClass.SCHOLAR, "archmage",        7,  8, 1100, "Pointed starlit Archmage hat with gilded brim.");

        regS("Frost Codex",       HeroClass.SCHOLAR, "tome_frost",      2,  2,  260, "Floating sapphire codex bound in shimmering frost-silver.");
        regS("Ember Grimoire",    HeroClass.SCHOLAR, "tome_ember",      3,  4,  640, "Volcanic spellbook pulsing with scorching cinder runes.");
        regS("Astral Lexicon",    HeroClass.SCHOLAR, "tome_astral",     4,  6, 1100, "Celestial archmage grimoire hovering in golden starlight.");

        // ===== 4. WANDERER / ROGUE (7 Dual Weapons, 7 Gear Sets, 7 Headgears) =====
        regW("Twin Sticks",       HeroClass.WANDERER, "twin_sticks",    1, 10,   10, 38, 38, "Paired hardwood sticks wielded in both hands.");
        regW("Iron Shivs",        HeroClass.WANDERER, "iron_shivs",     2, 12,  130, 40, 40, "Matched iron shivs balanced for rapid slashes.");
        regW("Steel Dirks",       HeroClass.WANDERER, "steel_dirks",    3, 14,  280, 42, 42, "Twin tempered steel dirks with keen tips.");
        regW("Curved Kukris",     HeroClass.WANDERER, "kukris",         4, 16,  460, 44, 44, "Swept corsair kukris that bite cleanly in tandem.");
        regW("Venom Fangs",       HeroClass.WANDERER, "venom_fangs",    5, 20,  680, 46, 46, "Emerald-edged twin nightblade daggers.");
        regW("Ruby Kris",         HeroClass.WANDERER, "ruby_kris",      6, 24, 1000, 48, 48, "Wavy crimson-forged phantom kris blades.");
        regW("Eclipse Blades",    HeroClass.WANDERER, "eclipse_blades", 7, 28, 1400, 50, 50, "Shadow-gold twin blades of the Eclipse.");

        regA("Drifter Tunic",     HeroClass.WANDERER, "drifter",        1,  0,   10, "Worn road tunic suited for light footwork.");
        regA("Cutpurse Vest",     HeroClass.WANDERER, "cutpurse",       2,  1,  110, "Supple brown vest with quick-draw straps.");
        regA("Brigand Garb",      HeroClass.WANDERER, "brigand",        3,  3,  240, "Reinforced slate leather brigand jerkin.");
        regA("Corsair Coat",      HeroClass.WANDERER, "corsair",        4,  5,  420, "Teal-and-brass sea raider's coat.");
        regA("Nightblade Suit",   HeroClass.WANDERER, "nightblade",     5,  7,  640, "Shadow-weave stealth armor with emerald trim.");
        regA("Phantom Garb",      HeroClass.WANDERER, "phantom",        6,  9,  920, "Crimson-accented twilight duelist attire.");
        regA("Eclipse Shroud",    HeroClass.WANDERER, "eclipse",        7, 11, 1250, "Obsidian-and-gold shadow cloak of the Eclipse.");

        regH("Tousled Hair",      HeroClass.WANDERER, "tousled",        1,  0,    0, "Default Wanderer hairstyle.");
        regH("Rogue Bandana",     HeroClass.WANDERER, "bandana",        2,  1,  100, "Crimson-tied drifter bandana.");
        regH("Brigand Mask",      HeroClass.WANDERER, "brigand",        3,  2,  220, "Dark cloth scarf and half-mask.");
        regH("Nomad Hood",        HeroClass.WANDERER, "nomad",          4,  4,  400, "Weathered corsair travel hood.");
        regH("Nightblade Cowl",   HeroClass.WANDERER, "nightblade",     5,  5,  600, "Shadow cowl stitched for silent movement.");
        regH("Phantom Hood",      HeroClass.WANDERER, "phantom",        6,  7,  860, "Crimson-veiled hood of the Phantom.");
        regH("Eclipse Hood",      HeroClass.WANDERER, "eclipse",        7,  8, 1100, "Winged obsidian hood trimmed in Eclipse gold.");

        regS("Nightblade Mantle", HeroClass.WANDERER, "cloak_nightblade", 2,  2,  260, "Dark slate assassin mantle edged in venomous emerald trim.");
        regS("Phantom Cape",      HeroClass.WANDERER, "cloak_phantom",    3,  4,  640, "Twilight crimson split-tail cape woven for silent ambushes.");
        regS("Eclipse Cloak",     HeroClass.WANDERER, "cloak_eclipse",    4,  6, 1100, "Sovereign obsidian-violet twin-tailed cloak gilded in Eclipse gold.");
    }

    private objHeroGear() {}

    private static void regW(String name, HeroClass hero, String layerId, int tier,
                             int atk, int price, int aw, int ah, String flavor) {
        REGISTRY.put(name, new GearSpec(name, hero, Slot.WEAPON, layerId, tier, atk, price, aw, ah, flavor));
    }

    private static void regA(String name, HeroClass hero, String layerId, int tier,
                             int def, int price, String flavor) {
        REGISTRY.put(name, new GearSpec(name, hero, Slot.ARMOR, layerId, tier, def, price, 0, 0, flavor));
    }

    private static void regH(String name, HeroClass hero, String layerId, int tier,
                             int def, int price, String flavor) {
        REGISTRY.put(name, new GearSpec(name, hero, Slot.HEADGEAR, layerId, tier, def, price, 0, 0, flavor));
    }

    private static void regS(String name, HeroClass hero, String layerId, int tier,
                             int def, int price, String flavor) {
        REGISTRY.put(name, new GearSpec(name, hero, Slot.SHIELD, layerId, tier, def, price, 0, 0, flavor));
    }

    public static GearSpec specForName(String itemName) {
        if (itemName == null) return null;
        return REGISTRY.get(itemName);
    }

    public static Map<String, GearSpec> allSpecs() {
        return Collections.unmodifiableMap(REGISTRY);
    }

    public static Entity forName(Gamepanel gp, String itemName) {
        GearSpec spec = specForName(itemName);
        if (spec == null) return null;
        return buildEntity(gp, spec);
    }

    public static Entity starterWeapon(Gamepanel gp, HeroClass hero) {
        HeroClass h = hero == null ? HeroClass.FIGHTER : hero;
        return forName(gp, h.starterWeaponItemName());
    }

    public static Entity starterArmor(Gamepanel gp, HeroClass hero) {
        HeroClass h = hero == null ? HeroClass.FIGHTER : hero;
        return forName(gp, h.starterArmorItemName());
    }

    public static Entity starterHeadgear(Gamepanel gp, HeroClass hero) {
        HeroClass h = hero == null ? HeroClass.FIGHTER : hero;
        return forName(gp, h.starterHeadItemName());
    }

    private static Entity buildEntity(Gamepanel gp, GearSpec spec) {
        Entity e = new Entity(gp);
        e.name = spec.itemName;
        e.price = spec.price;
        e.heroClassId = spec.hero.name();
        e.visualLayerId = spec.layerId;
        e.gearTier = spec.tier;
        int iconSize = gp != null ? gp.PlayerTileSize : 48;

        if (spec.slot == Slot.WEAPON) {
            e.type = e.type_sword;
            e.attackValue = spec.statValue;
            e.attackArea.width = spec.attackWidth;
            e.attackArea.height = spec.attackHeight;
            e.down1 = HeroSpriteRenderer.createGearIcon(spec.hero, "weapon", spec.layerId, iconSize);
            e.description = "[" + spec.itemName + "] (" + spec.hero.displayName + " T" + spec.tier + ")\n"
                    + spec.flavor + "\nAttack: +" + spec.statValue;
        } else if (spec.slot == Slot.ARMOR) {
            e.type = e.type_armor;
            e.defenseValue = spec.statValue;
            e.down1 = HeroSpriteRenderer.createGearIcon(spec.hero, "armor", spec.layerId, iconSize);
            e.description = "[" + spec.itemName + "] (" + spec.hero.displayName + " Armor T" + spec.tier + ")\n"
                    + spec.flavor + "\nDefense: +" + spec.statValue;
        } else if (spec.slot == Slot.SHIELD) {
            e.type = e.type_shield;
            e.defenseValue = spec.statValue;
            e.down1 = HeroSpriteRenderer.createGearIcon(spec.hero, "shield", spec.layerId, iconSize);
            e.description = "[" + spec.itemName + "] (" + spec.hero.displayName + " Shield T" + spec.tier + ")\n"
                    + spec.flavor + "\nDefense: +" + spec.statValue;
        } else {
            e.type = e.type_headgear;
            e.defenseValue = spec.statValue;
            e.down1 = HeroSpriteRenderer.createGearIcon(spec.hero, "head", spec.layerId, iconSize);
            e.description = "[" + spec.itemName + "] (" + spec.hero.displayName + " Head T" + spec.tier + ")\n"
                    + spec.flavor + "\nDefense: +" + spec.statValue;
        }
        return e;
    }
}
