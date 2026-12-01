package systems;

import java.awt.Color;

/**
 * Deterministic 5-Tier Daily Luck Fortune System (Pillar 5):
 * - Year 1 Spring Day 1 is STRICTLY Neutral (0.0) so day-1 replay tests stay 100% deterministic.
 * - Rolls deterministically on each advanceDay() across 5 Stardew-inspired luck tiers.
 */
public class LuckSystem {
    public static final int TIER_DISPLEASED = 0;
    public static final int TIER_PERTURBED = 1;
    public static final int TIER_NEUTRAL = 2;
    public static final int TIER_GOOD = 3;
    public static final int TIER_VERY_HAPPY = 4;

    private static final double[] TIER_LUCK = {-0.07, -0.04, 0.00, 0.04, 0.08};
    private static final String[] TIER_NAMES = {
            "Very Displeased", "Mildly Perturbed", "Neutral", "Good Humor", "Very Happy"
    };
    private static final String[] TIER_ICONS = {
            "luck_displeased", "luck_perturbed", "luck_neutral", "luck_good", "luck_very_happy"
    };
    private static final String[] TIER_FORECASTS = {
            "The spirits are very displeased today. Tread carefully!",
            "The spirits are mildly perturbed today.",
            "The spirits feel neutral today. The day is in your hands.",
            "The spirits are in good humor! A little extra fortune awaits.",
            "The spirits are very happy today! Showering everyone in good fortune!"
    };
    private static final Color[] TIER_COLORS = {
            new Color(244, 118, 110),
            new Color(236, 174, 108),
            new Color(206, 214, 226),
            new Color(148, 240, 154),
            new Color(255, 224, 92)
    };

    private int tier = TIER_NEUTRAL;
    private double dailyLuck = 0.0;

    public void reset() {
        tier = TIER_NEUTRAL;
        dailyLuck = 0.0;
    }

    /** Deterministically computes Daily Luck for the given calendar day. Day 1 is strictly Neutral. */
    public void rollForDay(int year, int season, int dayOfSeason, int absoluteDay) {
        if (absoluteDay <= 1 || (year <= 1 && season == 0 && dayOfSeason <= 1)) {
            tier = TIER_NEUTRAL;
            dailyLuck = 0.0;
            return;
        }
        long h = (long) year * 73856093L ^ (long) season * 19349663L
                ^ (long) dayOfSeason * 83492791L ^ (long) absoluteDay * 2654435761L;
        h ^= (h >>> 16);
        int idx = (int) Math.floorMod(h, 5);
        setTier(idx);
    }

    public void setTier(int newTier) {
        tier = Math.max(TIER_DISPLEASED, Math.min(TIER_VERY_HAPPY, newTier));
        dailyLuck = TIER_LUCK[tier];
    }

    public int getTier() { return tier; }
    public double getDailyLuck() { return dailyLuck; }
    public String getTitle() { return TIER_NAMES[tier]; }
    public String getIconKey() { return TIER_ICONS[tier]; }
    public String getForecastText() { return TIER_FORECASTS[tier]; }
    public Color getColor() { return TIER_COLORS[tier]; }

    public String getLuckPercentText() {
        int pct = (int) Math.round(dailyLuck * 100.0);
        return pct > 0 ? ("+" + pct + "%") : (pct + "%");
    }
}
