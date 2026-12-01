package mining;

import java.util.ArrayList;
import java.util.List;

/**
 * Deterministic seeded mine floor layout modeled on StardewValley.Locations.MineShaft
 * (REA ref: ev_3ff1a518... mineLevel, mineRandom, createLadderAt, getMineArea).
 *
 * 30 floors across 3 strata:
 * - Floors  1..10: Copper Galleries (Copper Ore, Coal, Quartz, Geodes, Cavern Slimes)
 * - Floors 11..20: Frost Caverns    (Iron Ore, Dense Boulders [Tier 1+], Frost Crystal, Frost Slimes)
 * - Floors 21..30: Ember Depths     (Gold Ore, Volcanic Boulders [Tier 2+], Ruby, Ember Slimes)
 */
public class MineFloor {
    public static final int COLS = 16;
    public static final int ROWS = 12;
    public static final int MAX_FLOOR = 30;

    public static final int ENTRY_COL = 2;
    public static final int ENTRY_ROW = 2;
    public static final int SPAWN_COL = 2;
    public static final int SPAWN_ROW = 3;

    public enum RockKind {
        STONE,
        COPPER_VEIN,
        IRON_VEIN,
        GOLD_VEIN,
        DENSE_BOULDER,     // Requires Copper Pickaxe (Tier >= 1)
        VOLCANIC_BOULDER,  // Requires Iron Pickaxe (Tier >= 2)
        GEM_NODE,
        SUPPLY_CRATE
    }

    public static final class MineRock {
        public final int col;
        public final int row;
        public final RockKind kind;
        public final int requiredPickaxeTier;
        public int hp;
        public final int maxHp;
        public boolean alive = true;
        public int shakeTicks = 0;

        public MineRock(int col, int row, RockKind kind, int requiredPickaxeTier, int maxHp) {
            this.col = col;
            this.row = row;
            this.kind = kind;
            this.requiredPickaxeTier = requiredPickaxeTier;
            this.maxHp = maxHp;
            this.hp = maxHp;
        }
    }

    public static final class MineEnemy {
        public double x; // in tile-space pixels (48px per tile)
        public double y;
        public final String name;
        public int hp;
        public final int maxHp;
        public final int attack;
        public final int xp;
        public boolean alive = true;
        public int hurtTicks = 0;
        public int hitCooldown = 0;
        public int stunTicks = 0;
        public int markTicks = 0;
        public int slowTicks = 0;
        public int freezeTicks = 0;
        public int resonanceTicks = 0;
        public int bleedTicks = 0;
        public int poisonTicks = 0;

        public MineEnemy(int col, int row, String name, int maxHp, int attack, int xp) {
            this.x = col * 48.0;
            this.y = row * 48.0;
            this.name = name;
            this.maxHp = maxHp;
            this.hp = maxHp;
            this.attack = attack;
            this.xp = xp;
        }
    }

    public final int floorNumber;
    public final int stratum; // 0 = Copper Galleries, 1 = Frost Caverns, 2 = Ember Depths
    public final long seed;
    public final List<MineRock> rocks = new ArrayList<>();
    public final List<MineEnemy> enemies = new ArrayList<>();

    public boolean ladderSpawned = false;
    public int ladderCol = -1;
    public int ladderRow = -1;

    public boolean hasMilestoneChest = false;
    public boolean milestoneChestOpened = false;
    public int chestCol = 8;
    public int chestRow = 5;

    private long rngState;

    private MineFloor(int floorNumber, long worldSeed) {
        this.floorNumber = Math.max(1, Math.min(MAX_FLOOR, floorNumber));
        this.stratum = (this.floorNumber <= 10) ? 0 : (this.floorNumber <= 20 ? 1 : 2);
        this.seed = worldSeed * 1009L + this.floorNumber * 7919L + 0x9E3779B9L;
        this.rngState = this.seed;
    }

    public static MineFloor generate(int floorNumber, long worldSeed, boolean milestoneAlreadyClaimed) {
        MineFloor f = new MineFloor(floorNumber, worldSeed);
        f.populate(milestoneAlreadyClaimed);
        return f;
    }

    public String getStratumName() {
        if (stratum == 0) return "Copper Galleries";
        if (stratum == 1) return "Frost Caverns";
        return "Ember Depths";
    }

    public boolean isMilestoneFloor() {
        return floorNumber == 10 || floorNumber == 20 || floorNumber == 30;
    }

    private void populate(boolean milestoneAlreadyClaimed) {
        boolean[][] occupied = new boolean[COLS][ROWS];
        // Reserve entrance & spawn clearance
        for (int c = 1; c <= 4; c++) {
            for (int r = 1; r <= 4; r++) {
                occupied[c][r] = true;
            }
        }

        if (isMilestoneFloor()) {
            hasMilestoneChest = true;
            milestoneChestOpened = milestoneAlreadyClaimed;
            occupied[chestCol][chestRow] = true;
            // Milestone floors 10 & 20 also provide a clear ladder down to continue delving
            if (floorNumber < MAX_FLOOR) {
                ladderSpawned = true;
                ladderCol = 12;
                ladderRow = 5;
                occupied[ladderCol][ladderRow] = true;
            }
            // Surround with a few rich ore veins and crates for flavor
            addRockIfFree(occupied, 6, 3, stratum == 0 ? RockKind.COPPER_VEIN : (stratum == 1 ? RockKind.IRON_VEIN : RockKind.GOLD_VEIN));
            addRockIfFree(occupied, 10, 3, RockKind.GEM_NODE);
            addRockIfFree(occupied, 6, 7, RockKind.SUPPLY_CRATE);
            addRockIfFree(occupied, 10, 7, RockKind.SUPPLY_CRATE);
            return;
        }

        // Standard seeded floor: 16..24 rocks/veins + 1..2 crates + 1..3 enemies
        int targetRocks = 16 + nextInt(9);
        int attempts = 0;
        while (rocks.size() < targetRocks && attempts < 200) {
            attempts++;
            int c = 1 + nextInt(COLS - 2);
            int r = 1 + nextInt(ROWS - 2);
            if (occupied[c][r]) continue;
            RockKind kind = rollRockKind();
            addRockIfFree(occupied, c, r, kind);
        }

        // Always guarantee at least 1 Dense Boulder on Floor >= 2 (so Pickaxe tier gating is testable & playable)
        if (floorNumber >= 2) {
            boolean hasDense = false;
            for (MineRock rk : rocks) {
                if (rk.kind == RockKind.DENSE_BOULDER || rk.kind == RockKind.VOLCANIC_BOULDER) {
                    hasDense = true;
                    break;
                }
            }
            if (!hasDense) {
                for (int c = 5; c < COLS - 2; c++) {
                    if (!occupied[c][3]) {
                        addRockIfFree(occupied, c, 3, stratum >= 2 ? RockKind.VOLCANIC_BOULDER : RockKind.DENSE_BOULDER);
                        break;
                    }
                }
            }
        }

        // Seed 1..3 mine enemies
        int enemyCount = 1 + (stratum == 0 ? nextInt(2) : nextInt(3));
        for (int i = 0; i < enemyCount; i++) {
            for (int tries = 0; tries < 40; tries++) {
                int c = 5 + nextInt(COLS - 6);
                int r = 2 + nextInt(ROWS - 4);
                if (!occupied[c][r]) {
                    occupied[c][r] = true;
                    if (stratum == 0) {
                        enemies.add(new MineEnemy(c, r, "Cavern Slime", 6, 1, 10));
                    } else if (stratum == 1) {
                        enemies.add(new MineEnemy(c, r, "Frost Slime", 10, 2, 16));
                    } else {
                        enemies.add(new MineEnemy(c, r, "Ember Slime", 15, 3, 24));
                    }
                    break;
                }
            }
        }
    }

    private RockKind rollRockKind() {
        int roll = nextInt(100);
        if (roll < 8) return RockKind.SUPPLY_CRATE;
        if (roll < 15) return RockKind.GEM_NODE;
        if (stratum == 0) {
            if (roll < 42) return RockKind.COPPER_VEIN;
            if (roll < 52) return RockKind.DENSE_BOULDER;
            return RockKind.STONE;
        } else if (stratum == 1) {
            if (roll < 38) return RockKind.IRON_VEIN;
            if (roll < 52) return RockKind.COPPER_VEIN;
            if (roll < 64) return RockKind.DENSE_BOULDER;
            return RockKind.STONE;
        } else {
            if (roll < 36) return RockKind.GOLD_VEIN;
            if (roll < 50) return RockKind.IRON_VEIN;
            if (roll < 62) return RockKind.VOLCANIC_BOULDER;
            return RockKind.STONE;
        }
    }

    private void addRockIfFree(boolean[][] occupied, int c, int r, RockKind kind) {
        if (c <= 0 || c >= COLS - 1 || r <= 0 || r >= ROWS - 1 || occupied[c][r]) return;
        occupied[c][r] = true;
        int reqTier = 0;
        int hp = 6;
        switch (kind) {
            case STONE: reqTier = 0; hp = 6 + stratum * 3; break;
            case COPPER_VEIN: reqTier = 0; hp = 9; break;
            case IRON_VEIN: reqTier = 1; hp = 14; break;
            case GOLD_VEIN: reqTier = 2; hp = 20; break;
            case DENSE_BOULDER: reqTier = 1; hp = 16; break;
            case VOLCANIC_BOULDER: reqTier = 2; hp = 24; break;
            case GEM_NODE: reqTier = stratum; hp = 12 + stratum * 4; break;
            case SUPPLY_CRATE: reqTier = 0; hp = 3; break;
        }
        rocks.add(new MineRock(c, r, kind, reqTier, hp));
    }

    public MineRock getRockAt(int col, int row) {
        for (MineRock r : rocks) {
            if (r.alive && r.col == col && r.row == row) return r;
        }
        return null;
    }

    public int countRemainingRocks(int maxPickaxeTier) {
        int count = 0;
        for (MineRock r : rocks) {
            if (r.alive && r.requiredPickaxeTier <= maxPickaxeTier) count++;
        }
        return count;
    }

    public int countAllRemainingRocks() {
        int count = 0;
        for (MineRock r : rocks) {
            if (r.alive) count++;
        }
        return count;
    }

    /**
     * Rolls for Ladder Down when a rock breaks or an enemy falls.
     * Guaranteed when the last breakable rock on the floor clears if ladder is not yet spawned!
     */
    public boolean trySpawnLadderAt(int col, int row, int playerPickaxeTier) {
        if (ladderSpawned || floorNumber >= MAX_FLOOR) return false;
        int remBreakable = countRemainingRocks(playerPickaxeTier);
        int remAll = countAllRemainingRocks();
        if (remBreakable == 0 || remAll == 0) {
            ladderSpawned = true;
            ladderCol = col;
            ladderRow = row;
            return true;
        }
        double chance = 0.14 + (1.0 / (remBreakable + 2.0));
        if (nextUnit() < chance) {
            ladderSpawned = true;
            ladderCol = col;
            ladderRow = row;
            return true;
        }
        return false;
    }

    /** Deterministic layout fingerprint for reproducibility verification. */
    public String layoutFingerprint() {
        StringBuilder sb = new StringBuilder();
        sb.append("F").append(floorNumber).append(":");
        for (MineRock r : rocks) {
            sb.append(r.col).append(',').append(r.row).append(',').append(r.kind.ordinal()).append(';');
        }
        return sb.toString();
    }

    public int nextInt(int bound) {
        if (bound <= 1) return 0;
        return (int) Math.floorMod(nextLong(), bound);
    }

    public double nextUnit() {
        long bits = (nextLong() >>> 11) & ((1L << 53) - 1);
        return bits / (double) (1L << 53);
    }

    private long nextLong() {
        rngState = rngState * 6364136223846793005L + 1442695040888963407L;
        return rngState;
    }
}
