package systems;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 5-skill XP and leveling engine modeled on Stardew Valley's Farmer skills
 * (REA ref: StardewValley.Farmer ev_8f9aa511... farming/foraging/mining/fishing/combat).
 */
public class SkillSystem {
    public static final int FARMING = 0;
    public static final int FORAGING = 1;
    public static final int MINING = 2;
    public static final int FISHING = 3;
    public static final int COMBAT = 4;
    public static final int SKILL_COUNT = 5;
    public static final int MAX_LEVEL = 10;

    public static final String[] SKILL_NAMES = {
            "Farming", "Foraging", "Mining", "Fishing", "Combat"
    };

    /** Cumulative XP thresholds for levels 0..10 (matching Stardew's progression cadence). */
    public static final int[] LEVEL_XP = {
            0, 100, 380, 770, 1300, 2150, 3300, 4800, 6900, 10000, 15000
    };

    private final int[] xp = new int[SKILL_COUNT];
    private final int[] level = new int[SKILL_COUNT];
    private final List<String> pendingLevelUps = new ArrayList<>();

    public void reset() {
        Arrays.fill(xp, 0);
        Arrays.fill(level, 0);
        pendingLevelUps.clear();
    }

    public int getXp(int skill) {
        if (skill < 0 || skill >= SKILL_COUNT) return 0;
        return xp[skill];
    }

    public int getLevel(int skill) {
        if (skill < 0 || skill >= SKILL_COUNT) return 0;
        return level[skill];
    }

    public int getNextLevelXp(int skill) {
        int lv = getLevel(skill);
        if (lv >= MAX_LEVEL) return LEVEL_XP[MAX_LEVEL];
        return LEVEL_XP[lv + 1];
    }

    public int getCurrentLevelFloorXp(int skill) {
        int lv = getLevel(skill);
        return LEVEL_XP[Math.max(0, Math.min(MAX_LEVEL, lv))];
    }

    /**
     * Awards XP to the given skill and returns the number of levels gained (usually 0 or 1).
     */
    public int gainXp(int skill, int amount) {
        if (skill < 0 || skill >= SKILL_COUNT || amount <= 0) {
            return 0;
        }
        xp[skill] += amount;
        int gainedLevels = 0;
        while (level[skill] < MAX_LEVEL && xp[skill] >= LEVEL_XP[level[skill] + 1]) {
            level[skill]++;
            gainedLevels++;
            String unlock = getLevelUnlockSummary(skill, level[skill]);
            pendingLevelUps.add(SKILL_NAMES[skill] + " Lv " + level[skill]
                    + (unlock.isEmpty() ? "" : " — " + unlock));
        }
        return gainedLevels;
    }

    /** Higher skill levels reduce tool stamina drain (min 1 when baseCost > 0). */
    public int adjustedToolCost(int baseCost, int skill) {
        if (baseCost <= 0) return 0;
        int discount = getLevel(skill) / 4;
        return Math.max(1, baseCost - discount);
    }

    /** Bonus chance/yield helper used by foraging/woodcutting/farming. */
    public int bonusDropCount(int skill) {
        return getLevel(skill) >= 4 ? 1 : 0;
    }

    public List<String> consumePendingLevelUps() {
        List<String> out = new ArrayList<>(pendingLevelUps);
        pendingLevelUps.clear();
        return out;
    }

    public boolean hasPendingLevelUps() {
        return !pendingLevelUps.isEmpty();
    }

    public static String getLevelUnlockSummary(int skill, int newLevel) {
        if (skill == FORAGING) {
            if (newLevel == 1) return "Field Snack mastery & +1 tree seed luck";
            if (newLevel == 2) return "Wild forage energy bonus";
            if (newLevel == 4) return "+1 bonus Timber from mature trees";
        } else if (skill == FARMING) {
            if (newLevel == 1) return "Scarecrow & Basic Fertilizer unlocked";
            if (newLevel == 2) return "Basic Sprinkler unlocked";
        } else if (skill == MINING) {
            if (newLevel == 1) return "Furnace smelting efficiency";
            if (newLevel == 2) return "Bonus ore vein yield";
        } else if (skill == FISHING) {
            if (newLevel == 1) return "Wider BobberBar capture zone";
        } else if (skill == COMBAT) {
            if (newLevel == 1) return "+1 Max HP & sharper counter timing";
        }
        return "";
    }

    public String serialize() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < SKILL_COUNT; i++) {
            if (i > 0) sb.append(';');
            sb.append(level[i]).append(',').append(xp[i]);
        }
        return sb.toString();
    }

    public void deserialize(String data) {
        reset();
        if (data == null || data.isBlank()) {
            return;
        }
        String[] parts = data.split(";");
        for (int i = 0; i < Math.min(parts.length, SKILL_COUNT); i++) {
            String[] pair = parts[i].split(",");
            if (pair.length == 2) {
                try {
                    level[i] = Math.max(0, Math.min(MAX_LEVEL, Integer.parseInt(pair[0].trim())));
                    xp[i] = Math.max(0, Integer.parseInt(pair[1].trim()));
                } catch (NumberFormatException ignored) {
                    // keep default 0
                }
            }
        }
    }
}
