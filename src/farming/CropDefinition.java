package farming;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import objectclass.objDewberry;
import objectclass.objDewberrySeeds;
import objectclass.objGoldenMelon;
import objectclass.objGoldenMelonSeeds;
import objectclass.objSunturnip;
import objectclass.objSunturnipSeeds;
import systems.CalendarWeather;

/**
 * Stardew-balanced 12-crop seasonal catalog (scaled cleanly to 14-day seasons):
 * Preserves the 3 baseline crops (Sunturnip, Dewberry, Golden Melon) 100% identically
 * and adds 9 iconic seasonal crops across Spring, Summer, Autumn & Greenhouse play.
 */
public class CropDefinition {
    public final String id;
    public final String displayName;
    public final String harvestItemName;
    public final String seedItemName;
    public final int seedPrice;
    public final int baseSellPrice;
    public final int[] seasons;
    public final int[] phaseDays;
    public final int regrowDays; // -1 for single harvest
    public final int harvestMinStack;
    public final int harvestMaxStack;
    public final int farmingXp;
    public final boolean canBecomeGiant;
    public final boolean isFruit; // true -> Keg Wine (3x), false -> Keg Juice (2.25x)
    public final boolean kegAllowed;
    public final Color sproutColor;
    public final Color fruitColor;
    public final String iconKey;
    public final String seedIconKey;
    public final String ripeSpriteKey;
    public final String preserveIconKey;
    public final String kegIconKey;
    public final String giantSpriteKey;

    public CropDefinition(String id, String displayName, String harvestItemName,
            String seedItemName, int seedPrice, int baseSellPrice,
            int[] seasons, int[] phaseDays, int regrowDays,
            int harvestMinStack, int harvestMaxStack, int farmingXp,
            boolean canBecomeGiant, boolean isFruit, boolean kegAllowed,
            Color sproutColor, Color fruitColor,
            String iconKey, String seedIconKey, String ripeSpriteKey,
            String preserveIconKey, String kegIconKey, String giantSpriteKey) {
        this.id = id;
        this.displayName = displayName;
        this.harvestItemName = harvestItemName;
        this.seedItemName = seedItemName;
        this.seedPrice = seedPrice;
        this.baseSellPrice = baseSellPrice;
        this.seasons = seasons;
        this.phaseDays = phaseDays;
        this.regrowDays = regrowDays;
        this.harvestMinStack = harvestMinStack;
        this.harvestMaxStack = harvestMaxStack;
        this.farmingXp = farmingXp;
        this.canBecomeGiant = canBecomeGiant;
        this.isFruit = isFruit;
        this.kegAllowed = kegAllowed;
        this.sproutColor = sproutColor;
        this.fruitColor = fruitColor;
        this.iconKey = iconKey;
        this.seedIconKey = seedIconKey;
        this.ripeSpriteKey = ripeSpriteKey;
        this.preserveIconKey = preserveIconKey;
        this.kegIconKey = kegIconKey;
        this.giantSpriteKey = giantSpriteKey;
    }

    public boolean isInSeason(int season) {
        for (int s : seasons) {
            if (s == season) return true;
        }
        return false;
    }

    public String seasonsLabel() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < seasons.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(CalendarWeather.SEASON_NAMES[seasons[i]]);
        }
        return sb.toString();
    }

    public int totalGrowDays() {
        int sum = 0;
        for (int d : phaseDays) sum += d;
        return sum;
    }

    public boolean regrowsAfterHarvest() {
        return regrowDays > 0;
    }

    private static final Map<String, CropDefinition> REGISTRY = new LinkedHashMap<>();
    private static final Map<String, CropDefinition> BY_HARVEST = new LinkedHashMap<>();
    private static final Map<String, CropDefinition> BY_SEED = new LinkedHashMap<>();

    static {
        // --- 3 BASELINE CROPS (unchanged behavior & exact XP/days for FarmingReplayTest) ---
        register(new CropDefinition(
                "sunturnip", "Sunturnip", objSunturnip.objName, objSunturnipSeeds.objName,
                20, 45,
                new int[]{CalendarWeather.SPRING, CalendarWeather.SUMMER, CalendarWeather.AUTUMN},
                new int[]{1, 1, 1, 1}, -1, 1, 1, 10,
                false, false, true,
                new Color(108, 198, 72), new Color(246, 206, 82),
                "sunturnip", "seed_turnip", "crop_ripe_sunturnip",
                "preserve_gold", "artisan_juice_gold", null));

        register(new CropDefinition(
                "kale", "Kale", "Kale", "Kale Seeds",
                55, 110,
                new int[]{CalendarWeather.SPRING},
                new int[]{1, 1, 2, 1}, -1, 1, 1, 15,
                false, false, true,
                new Color(62, 168, 92), new Color(56, 178, 102),
                "crop_kale", "seed_kale", "crop_ripe_kale",
                "preserve_green", "artisan_juice_green", null));

        register(new CropDefinition(
                "strawberry", "Strawberry", "Strawberry", "Strawberry Seeds",
                100, 120,
                new int[]{CalendarWeather.SPRING},
                new int[]{1, 2, 2, 1}, 3, 1, 1, 16,
                false, true, true,
                new Color(74, 178, 86), new Color(235, 58, 76),
                "crop_strawberry", "seed_strawberry", "crop_ripe_strawberry",
                "preserve_red", "artisan_wine_red", null));

        register(new CropDefinition(
                "cauliflower", "Cauliflower", "Cauliflower", "Cauliflower Seeds",
                80, 175,
                new int[]{CalendarWeather.SPRING},
                new int[]{2, 2, 2, 2}, -1, 1, 1, 22,
                true, false, true,
                new Color(72, 172, 104), new Color(246, 240, 226),
                "crop_cauliflower", "seed_cauliflower", "crop_ripe_cauliflower",
                "preserve_green", "artisan_juice_green", "giant_cauliflower_144"));

        register(new CropDefinition(
                "dewberry", "Dewberry", objDewberry.objName, objDewberrySeeds.objName,
                50, 40,
                new int[]{CalendarWeather.SPRING, CalendarWeather.SUMMER},
                new int[]{1, 2, 2, 1}, 3, 1, 2, 12,
                false, true, true,
                new Color(72, 174, 88), new Color(96, 174, 248),
                "dewberry", "seed_berry", "crop_ripe_dewberry",
                "preserve_blue", "artisan_wine_blue", null));

        register(new CropDefinition(
                "hot_pepper", "Hot Pepper", "Hot Pepper", "Hot Pepper Seeds",
                40, 45,
                new int[]{CalendarWeather.SUMMER},
                new int[]{1, 1, 1, 1}, 3, 1, 1, 11,
                false, true, true,
                new Color(88, 182, 68), new Color(238, 62, 42),
                "crop_hot_pepper", "seed_hot_pepper", "crop_ripe_hot_pepper",
                "preserve_red", "artisan_wine_red", null));

        register(new CropDefinition(
                "golden_melon", "Golden Melon", objGoldenMelon.objName, objGoldenMelonSeeds.objName,
                80, 220,
                new int[]{CalendarWeather.SUMMER, CalendarWeather.AUTUMN},
                new int[]{2, 2, 3, 3}, -1, 1, 1, 24,
                true, true, true,
                new Color(86, 166, 62), new Color(252, 184, 52),
                "golden_melon", "seed_melon", "crop_ripe_golden_melon",
                "preserve_gold", "artisan_wine_gold", "giant_golden_melon_144"));

        register(new CropDefinition(
                "sunburst_corn", "Sunburst Corn", "Sunburst Corn", "Sunburst Corn Seeds",
                120, 65,
                new int[]{CalendarWeather.SUMMER, CalendarWeather.AUTUMN},
                new int[]{2, 2, 2, 2}, 4, 1, 1, 14,
                false, false, true,
                new Color(92, 176, 62), new Color(248, 212, 58),
                "crop_corn", "seed_corn", "crop_ripe_corn",
                "preserve_gold", "artisan_juice_gold", null));

        register(new CropDefinition(
                "starfruit", "Starfruit", "Starfruit", "Starfruit Seeds",
                250, 480,
                new int[]{CalendarWeather.SUMMER},
                new int[]{2, 3, 3, 3}, -1, 1, 1, 36,
                false, true, true,
                new Color(102, 194, 72), new Color(255, 216, 64),
                "crop_starfruit", "seed_starfruit", "crop_ripe_starfruit",
                "preserve_gold", "artisan_wine_gold", null));

        register(new CropDefinition(
                "cranberry", "Cranberry", "Cranberry", "Cranberry Seeds",
                160, 75,
                new int[]{CalendarWeather.AUTUMN},
                new int[]{1, 2, 2, 1}, 4, 2, 2, 16,
                false, true, true,
                new Color(76, 146, 72), new Color(208, 36, 72),
                "crop_cranberry", "seed_cranberry", "crop_ripe_cranberry",
                "preserve_red", "artisan_wine_red", null));

        register(new CropDefinition(
                "pumpkin", "Pumpkin", "Pumpkin", "Pumpkin Seeds",
                100, 240,
                new int[]{CalendarWeather.AUTUMN},
                new int[]{2, 2, 3, 2}, -1, 1, 1, 28,
                true, false, true,
                new Color(84, 158, 62), new Color(238, 122, 38),
                "crop_pumpkin", "seed_pumpkin", "crop_ripe_pumpkin",
                "preserve_gold", "artisan_juice_orange", "giant_pumpkin_144"));

        register(new CropDefinition(
                "sweet_gem_berry", "Sweet Gem Berry", "Sweet Gem Berry", "Sweet Gem Seeds",
                400, 950,
                new int[]{CalendarWeather.AUTUMN},
                new int[]{3, 3, 3, 3}, -1, 1, 1, 45,
                false, true, false,
                new Color(68, 162, 82), new Color(224, 48, 138),
                "crop_sweet_gem", "seed_sweet_gem", "crop_ripe_sweet_gem",
                "preserve_red", "artisan_wine_red", null));
    }

    private static void register(CropDefinition def) {
        REGISTRY.put(def.id, def);
        BY_HARVEST.put(def.harvestItemName, def);
        BY_SEED.put(def.seedItemName, def);
    }

    public static CropDefinition get(String id) {
        return id == null ? null : REGISTRY.get(id);
    }

    public static CropDefinition byHarvestItemName(String rawName) {
        if (rawName == null) return null;
        return BY_HARVEST.get(stripQuality(rawName));
    }

    public static CropDefinition bySeedItemName(String seedName) {
        return seedName == null ? null : BY_SEED.get(seedName);
    }

    public static boolean isCropName(String rawName) {
        return byHarvestItemName(rawName) != null;
    }

    public static List<CropDefinition> all() {
        return Collections.unmodifiableList(new ArrayList<>(REGISTRY.values()));
    }

    public static String stripQuality(String name) {
        if (name == null) return "";
        if (name.endsWith(" [Gold]")) return name.substring(0, name.length() - " [Gold]".length());
        if (name.endsWith(" [Silver]")) return name.substring(0, name.length() - " [Silver]".length());
        return name;
    }
}
