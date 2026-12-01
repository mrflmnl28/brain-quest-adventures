package fishing;

/**
 * Pure, deterministic 60 Hz real-time catch minigame modeled on StardewValley.Menus.BobberBar
 * (REA ref: ev_05e030c5... bobberBarHeight, bobberBarPos, bobberBarSpeed, distanceFromCatching,
 * perfect, treasure, treasureCatchLevel, motionType).
 */
public class BobberBar {
    public enum Outcome { ACTIVE, CAUGHT, ESCAPED }

    public static final double TRACK_HEIGHT = 360.0;
    public static final double FISH_SIZE = 26.0;
    public static final double TREASURE_SIZE = 24.0;
    public static final double INITIAL_CATCH_PROGRESS = 0.30;
    public static final double PERFECT_XP_MULTIPLIER = 2.4;

    public final FishDefinition fish;
    public final int effectiveFishingLevel;
    public final int clearWaterDistance;

    // Capture bar physics (0 = top, TRACK_HEIGHT - bobberBarHeight = bottom)
    public final double bobberBarHeight;
    public final double drainMultiplier;
    public final boolean pauseDrainOnTreasure;
    public double bobberBarPos;
    public double bobberBarSpeed;
    public boolean bobberInBar;

    // Fish AI physics
    public double fishPos;
    public double fishSpeed;
    public double fishTarget;
    private int fishRetargetTimer;
    private long rngState;

    // Progress & bonuses
    public double distanceFromCatching;
    public boolean perfectCatch;
    public int elapsedTicks;
    public Outcome outcome = Outcome.ACTIVE;

    // Optional Treasure Chest on the track
    public boolean treasurePresent;
    public double treasurePos;
    public double treasureCatchLevel;
    public boolean treasureCaught;

    public BobberBar(FishDefinition fish, int effectiveFishingLevel, int clearWaterDistance,
                     boolean spawnTreasure, long seed) {
        this(fish, effectiveFishingLevel, clearWaterDistance, spawnTreasure, seed, 0.0, 1.0, false);
    }

    public BobberBar(FishDefinition fish, int effectiveFishingLevel, int clearWaterDistance,
                     boolean spawnTreasure, long seed, double extraBarPx,
                     double drainMultiplier, boolean pauseDrainOnTreasure) {
        this.fish = fish;
        this.effectiveFishingLevel = Math.max(0, effectiveFishingLevel);
        this.clearWaterDistance = Math.max(1, Math.min(5, clearWaterDistance));
        this.rngState = seed == 0 ? 0x9E3779B97F4A7C15L : seed;
        this.drainMultiplier = Math.max(0.25, Math.min(2.0, drainMultiplier));
        this.pauseDrainOnTreasure = pauseDrainOnTreasure;

        this.bobberBarHeight = Math.min(210.0, Math.min(180.0, 82.0 + this.effectiveFishingLevel * 8.0) + Math.max(0.0, extraBarPx));
        this.bobberBarPos = TRACK_HEIGHT - this.bobberBarHeight;
        this.bobberBarSpeed = 0.0;

        this.fishPos = Math.max(10.0, Math.min(TRACK_HEIGHT - FISH_SIZE - 10.0, this.bobberBarPos + 12.0));
        this.fishSpeed = 0.0;
        this.fishTarget = this.fishPos;
        this.fishRetargetTimer = 20;

        this.distanceFromCatching = INITIAL_CATCH_PROGRESS;
        this.perfectCatch = true;
        this.elapsedTicks = 0;

        this.treasurePresent = spawnTreasure;
        this.treasureCaught = false;
        this.treasureCatchLevel = 0.0;
        if (spawnTreasure) {
            // Place treasure in the upper/mid half away from initial bottom bar start
            double minT = 24.0;
            double maxT = Math.max(minT + 10.0, TRACK_HEIGHT * 0.55);
            this.treasurePos = minT + nextUnit() * (maxT - minT);
        } else {
            this.treasurePos = -100.0;
        }
        this.bobberInBar = isFishOverlappingBar();
    }

    /** Advances the BobberBar simulation by exactly 1 fixed 60 Hz tick. */
    public Outcome step(boolean holdingReel) {
        if (outcome != Outcome.ACTIVE) {
            return outcome;
        }
        elapsedTicks++;

        // 1. Capture bar vertical physics (lift vs gravity + bottom bounce damping)
        double accel = holdingReel ? -0.42 : 0.36;
        bobberBarSpeed = clamp(bobberBarSpeed + accel, -8.0, 8.0);
        bobberBarPos += bobberBarSpeed;

        double maxBarPos = TRACK_HEIGHT - bobberBarHeight;
        if (bobberBarPos < 0.0) {
            bobberBarPos = 0.0;
            bobberBarSpeed = 0.0;
        } else if (bobberBarPos > maxBarPos) {
            bobberBarPos = maxBarPos;
            if (bobberBarSpeed > 0.0) {
                bobberBarSpeed = -bobberBarSpeed * 0.45;
                if (Math.abs(bobberBarSpeed) < 0.35) {
                    bobberBarSpeed = 0.0;
                }
            }
        }

        // 2. Deterministic fish AI movement across the 5 motion behaviors
        stepFishAi();

        // 3. Overlap check & catch progress update
        bobberInBar = isFishOverlappingBar();
        boolean treasureOverlap = treasurePresent && !treasureCaught && isTreasureOverlappingBar();
        if (bobberInBar) {
            distanceFromCatching = Math.min(1.0, distanceFromCatching + 0.0055);
        } else {
            perfectCatch = false;
            if (!(pauseDrainOnTreasure && treasureOverlap)) {
                distanceFromCatching = Math.max(0.0, distanceFromCatching - 0.0045 * drainMultiplier);
            }
        }

        // 4. Optional Treasure Chest capture fill
        if (treasureOverlap) {
            treasureCatchLevel = Math.min(1.0, treasureCatchLevel + 0.0085);
            if (treasureCatchLevel >= 1.0) {
                treasureCaught = true;
            }
        }

        if (distanceFromCatching >= 1.0) {
            outcome = Outcome.CAUGHT;
        } else if (distanceFromCatching <= 0.0) {
            outcome = Outcome.ESCAPED;
        }
        return outcome;
    }

    private void stepFishAi() {
        double maxFishPos = TRACK_HEIGHT - FISH_SIZE;
        double diffScale = 0.55 + (fish.difficulty / 100.0) * 1.15;

        fishRetargetTimer--;
        if (fishRetargetTimer <= 0 || Math.abs(fishTarget - fishPos) < 6.0) {
            double range;
            int minWait, maxWait;
            switch (fish.motionType) {
                case SMOOTH:
                    range = 85.0 * diffScale;
                    minWait = 45; maxWait = 95;
                    break;
                case SINK:
                    range = 110.0 * diffScale;
                    minWait = 35; maxWait = 75;
                    break;
                case FLOATER:
                    range = 110.0 * diffScale;
                    minWait = 35; maxWait = 75;
                    break;
                case DART:
                    range = 190.0 * diffScale;
                    minWait = 18; maxWait = 48;
                    break;
                case MIXED:
                default:
                    range = 135.0 * diffScale;
                    minWait = 28; maxWait = 68;
                    break;
            }
            double delta = (nextUnit() * 2.0 - 1.0) * range;
            fishTarget = clamp(fishPos + delta, 8.0, maxFishPos - 8.0);
            fishRetargetTimer = minWait + (int) Math.floor(nextUnit() * (maxWait - minWait + 1));
        }

        double maxSpeed = (fish.motionType == FishDefinition.MotionType.DART ? 4.4 : 2.6) * diffScale;
        double accel = (fish.motionType == FishDefinition.MotionType.SMOOTH ? 0.14 : 0.24) * diffScale;
        double dir = Math.signum(fishTarget - fishPos);
        fishSpeed += dir * accel;

        if (fish.motionType == FishDefinition.MotionType.SINK) {
            fishSpeed += 0.08;
        } else if (fish.motionType == FishDefinition.MotionType.FLOATER) {
            fishSpeed -= 0.08;
        }
        fishSpeed *= 0.94;
        fishSpeed = clamp(fishSpeed, -maxSpeed, maxSpeed);
        fishPos += fishSpeed;

        if (fishPos < 0.0) {
            fishPos = 0.0;
            fishSpeed = Math.abs(fishSpeed) * 0.4;
        } else if (fishPos > maxFishPos) {
            fishPos = maxFishPos;
            fishSpeed = -Math.abs(fishSpeed) * 0.4;
        }
    }

    public boolean isFishOverlappingBar() {
        double fishCenter = fishPos + FISH_SIZE * 0.5;
        return fishCenter >= (bobberBarPos - 4.0) && fishCenter <= (bobberBarPos + bobberBarHeight + 4.0);
    }

    public boolean isTreasureOverlappingBar() {
        double center = treasurePos + TREASURE_SIZE * 0.5;
        return center >= bobberBarPos && center <= (bobberBarPos + bobberBarHeight);
    }

    /** Quality tier: 0 = Normal, 1 = Silver, 2 = Gold (Perfect Catch awards +1 tier!). */
    public int computeCatchQuality() {
        int q = 0;
        if (clearWaterDistance >= 4 || (clearWaterDistance >= 3 && effectiveFishingLevel >= 3)) {
            q = 1;
        }
        if (clearWaterDistance >= 5 && effectiveFishingLevel >= 5) {
            q = 2;
        }
        if (perfectCatch) {
            q = Math.min(2, q + 1);
        }
        return q;
    }

    /** Fishing XP reward (Perfect Catch applies Stardew's 2.4x bonus!). */
    public int computeXpReward() {
        int base = fish.baseXp + computeCatchQuality() * 4;
        return perfectCatch ? (int) Math.round(base * PERFECT_XP_MULTIPLIER) : base;
    }

    private double nextUnit() {
        rngState = rngState * 6364136223846793005L + 1442695040888963407L;
        long bits = (rngState >>> 11) & ((1L << 53) - 1);
        return bits / (double) (1L << 53);
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
