package fishing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Original fish species catalog modeled on StardewValley.GameData.Locations.SpawnFishData
 * & FishAreaData (REA ref: ev_af59bcc0..., ev_05e030c5...).
 */
public final class FishDefinition {
    public enum MotionType { SMOOTH, MIXED, SINK, FLOATER, DART }

    public static final String AREA_TOWN_POND = "Town Pond";
    public static final String AREA_OPEN_SEA = "Open Sea";
    public static final String AREA_RIVER = "River";
    public static final String AREA_FOREST_LAKE = "Forest Lake";
    public static final String AREA_CAVE_POOL = "Cave Pool";

    public final String id;
    public final String displayName;
    public final MotionType motionType;
    public final int difficulty; // 20..85
    public final int basePrice;
    public final int baseXp;
    public final int hpRestore;
    public final int staminaRestore;
    public final boolean rainOnly;
    public final String[] areas;
    public final String iconKey;

    private static final Map<String, FishDefinition> BY_ID = new LinkedHashMap<>();
    private static final Map<String, FishDefinition> BY_NAME = new LinkedHashMap<>();

    static {
        register(new FishDefinition("sunfish_perch", "Sunfish Perch", MotionType.SMOOTH,
                28, 45, 14, 2, 25, false, new String[]{AREA_TOWN_POND, AREA_RIVER}, "fish_gold"));
        register(new FishDefinition("silver_minnow", "Silver Minnow", MotionType.MIXED,
                36, 55, 16, 2, 28, false, new String[]{AREA_TOWN_POND}, "fish_silver"));
        register(new FishDefinition("river_trout", "River Trout", MotionType.MIXED,
                45, 75, 20, 3, 34, false, new String[]{AREA_RIVER, AREA_TOWN_POND}, "fish_blue"));
        register(new FishDefinition("rain_catfish", "Rainwhisker Catfish", MotionType.SINK,
                62, 140, 30, 4, 48, true, new String[]{AREA_TOWN_POND, AREA_RIVER}, "fish_catfish"));
        register(new FishDefinition("emerald_carp", "Emerald Carp", MotionType.FLOATER,
                42, 80, 22, 3, 36, false, new String[]{AREA_FOREST_LAKE}, "fish_green"));
        register(new FishDefinition("canopy_pike", "Canopy Pike", MotionType.DART,
                68, 155, 34, 4, 50, false, new String[]{AREA_FOREST_LAKE}, "fish_green"));
        register(new FishDefinition("stormfin_salmon", "Stormfin Salmon", MotionType.DART,
                65, 165, 36, 5, 55, true, new String[]{AREA_RIVER, AREA_FOREST_LAKE, AREA_OPEN_SEA}, "fish_blue"));
        register(new FishDefinition("coral_snapper", "Coral Snapper", MotionType.SMOOTH,
                34, 85, 22, 3, 34, false, new String[]{AREA_OPEN_SEA}, "fish_snapper"));
        register(new FishDefinition("emerald_seabass", "Emerald Sea Bass", MotionType.MIXED,
                48, 115, 28, 3, 40, false, new String[]{AREA_OPEN_SEA}, "fish_seabass"));
        register(new FishDefinition("azure_tuna", "Azure Tuna", MotionType.DART,
                66, 195, 40, 5, 58, false, new String[]{AREA_OPEN_SEA}, "fish_tuna"));
        register(new FishDefinition("golden_puffer", "Golden Pufferfish", MotionType.FLOATER,
                72, 225, 45, 4, 54, false, new String[]{AREA_OPEN_SEA}, "fish_puffer"));
        register(new FishDefinition("cavern_ghostfish", "Cavern Ghostfish", MotionType.MIXED,
                52, 115, 26, 3, 42, false, new String[]{AREA_CAVE_POOL}, "fish_silver"));
        register(new FishDefinition("lantern_eel", "Lantern Eel", MotionType.FLOATER,
                58, 130, 28, 4, 46, false, new String[]{AREA_CAVE_POOL}, "fish_purple"));
        register(new FishDefinition("obsidian_sturgeon", "Obsidian Sturgeon", MotionType.DART,
                78, 210, 42, 5, 62, false, new String[]{AREA_CAVE_POOL}, "fish_purple"));
    }

    private FishDefinition(String id, String displayName, MotionType motionType,
                           int difficulty, int basePrice, int baseXp,
                           int hpRestore, int staminaRestore, boolean rainOnly,
                           String[] areas, String iconKey) {
        this.id = id;
        this.displayName = displayName;
        this.motionType = motionType;
        this.difficulty = difficulty;
        this.basePrice = basePrice;
        this.baseXp = baseXp;
        this.hpRestore = hpRestore;
        this.staminaRestore = staminaRestore;
        this.rainOnly = rainOnly;
        this.areas = areas;
        this.iconKey = iconKey;
    }

    private static void register(FishDefinition def) {
        BY_ID.put(def.id, def);
        BY_NAME.put(def.displayName, def);
    }

    public static FishDefinition byId(String id) {
        return id == null ? null : BY_ID.get(id);
    }

    public static FishDefinition byName(String name) {
        return name == null ? null : BY_NAME.get(name);
    }

    public static boolean isFishName(String rawName) {
        if (rawName == null) return false;
        String base = rawName;
        if (base.endsWith(" [Gold]")) base = base.substring(0, base.length() - " [Gold]".length());
        else if (base.endsWith(" [Silver]")) base = base.substring(0, base.length() - " [Silver]".length());
        return BY_NAME.containsKey(base);
    }

    public static List<FishDefinition> all() {
        return Collections.unmodifiableList(new ArrayList<>(BY_ID.values()));
    }

    public static String areaForMap(int mapId) {
        if (mapId == 0) return AREA_TOWN_POND;
        if (mapId == 2 || mapId == 10) return AREA_RIVER;
        if (mapId == 8 || mapId == 16) return AREA_CAVE_POOL;
        return AREA_FOREST_LAKE;
    }

    /** Returns the water zone for a cast landing tile (e.g. Map 0's southern ocean vs town pond). */
    public static String areaForCast(int mapId, int bobberCol, int bobberRow) {
        if (mapId == 0 && bobberRow >= 35) {
            return AREA_OPEN_SEA;
        }
        return areaForMap(mapId);
    }

    public boolean livesInArea(String area) {
        for (String a : areas) {
            if (a.equals(area)) return true;
        }
        return false;
    }

    /** Deterministic regional & weather fish selection weighted by clearWaterDistance. */
    public static FishDefinition selectFor(int mapId, boolean rainy, int clearWaterDistance, long seed) {
        return selectForArea(areaForMap(mapId), rainy, clearWaterDistance, seed);
    }

    public static FishDefinition selectForArea(String area, boolean rainy, int clearWaterDistance, long seed) {
        List<FishDefinition> pool = new ArrayList<>();
        for (FishDefinition f : BY_ID.values()) {
            if (!f.livesInArea(area)) continue;
            if (f.rainOnly && !rainy) continue;
            pool.add(f);
        }
        if (pool.isEmpty()) {
            return BY_ID.get("sunfish_perch");
        }
        // Favor deeper/rain-special fish when clearWaterDistance >= 3 or rainy
        List<FishDefinition> weighted = new ArrayList<>();
        for (FishDefinition f : pool) {
            int weight = 2;
            if (f.rainOnly && rainy) weight += 3;
            if (clearWaterDistance >= 3 && f.difficulty >= 50) weight += 2;
            for (int i = 0; i < weight; i++) weighted.add(f);
        }
        int idx = (int) Math.floorMod(seed * 1103515245L + 12345L, weighted.size());
        return weighted.get(idx);
    }
}
