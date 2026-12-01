package systems;

import java.util.ArrayList;
import java.util.List;

/**
 * Educational Field Journal tracking applied learning milestones and gathering progress.
 * Follows: Worked Example -> Independent Practice -> Applied Mastery.
 */
public class FieldJournal {
    public static class Entry {
        public final String id;
        public final String title;
        public final String example;
        public final String goalText;
        public final int target;
        public int progress;

        public Entry(String id, String title, String example, String goalText, int target) {
            this.id = id;
            this.title = title;
            this.example = example;
            this.goalText = goalText;
            this.target = target;
            this.progress = 0;
        }

        public boolean isCompleted() {
            return progress >= target;
        }

        public String statusLabel() {
            if (progress <= 0) return "NEW";
            if (progress < target) return progress + " / " + target;
            return "MASTERED";
        }
    }

    public int treesChopped = 0;
    public int stumpsCleared = 0;
    public int clumpsCleared = 0;
    public int forageGathered = 0;
    public int digSpotsDug = 0;
    public int snacksCrafted = 0;
    public int cropsHarvested = 0;
    public int goldShipped = 0;
    public int itemsCrafted = 0;
    public int machinesProcessed = 0;
    public int mealsCooked = 0;
    public int fishCaught = 0;
    public int perfectCatches = 0;
    public int treasuresClaimed = 0;
    public int deepestMineFloor = 0;
    public int toolsUpgraded = 0;
    public int geodesCracked = 0;
    public int wingsRestored = 0;
    public int noticeboardCompleted = 0;

    private final List<Entry> entries = new ArrayList<>();

    public FieldJournal() {
        reset();
    }

    public void reset() {
        treesChopped = 0;
        stumpsCleared = 0;
        clumpsCleared = 0;
        forageGathered = 0;
        digSpotsDug = 0;
        snacksCrafted = 0;
        cropsHarvested = 0;
        goldShipped = 0;
        itemsCrafted = 0;
        machinesProcessed = 0;
        mealsCooked = 0;
        fishCaught = 0;
        perfectCatches = 0;
        treasuresClaimed = 0;
        deepestMineFloor = 0;
        toolsUpgraded = 0;
        geodesCracked = 0;
        wingsRestored = 0;
        noticeboardCompleted = 0;
        entries.clear();
        entries.add(new Entry(
                "woodcutting",
                "Forestry: Trunks, Stumps & Seeds",
                "Example: 1 mature tree = 4 Timber (trunk) + 2 Timber (stump) = 6 total. Shake [Enter] first for a seed!",
                "Fell 2 mature trees with an Axe [Space/J]",
                2));
        entries.add(new Entry(
                "stamina",
                "Energy Pacing & Trail Rations",
                "Example: Tools cost 2 Stamina per swing. Wild Berries (+25) or Field Snacks (+45) prevent exhaustion at 0.",
                "Craft 1 Field Snack (Seed+Sap+Timber) or eat forage",
                1));
        entries.add(new Entry(
                "foraging",
                "Island Foraging & Dig Spots",
                "Example: Wild berries/herbs regrow each morning. Equip Starter Hoe to uncover wiggly soil dig spots.",
                "Gather 3 wild forage items or dig spots",
                3));
        entries.add(new Entry(
                "tool_tiers",
                "Tool Tiers & Hardwood Clumps",
                "Example: Tier-0 Woodcutter's Axe clanks on 2x2 Hardwood Stumps. Upgrade to Tier-1 Copper Axe to harvest Hardwood.",
                "Clear 1 heavy 2x2 Hardwood Stump",
                1));
        entries.add(new Entry(
                "farming_water",
                "Farming: Watering & Growth Days",
                "Example: Sunturnip needs 4 watered days; unwatered plots stall. Rainy days auto-water outdoor crops!",
                "Harvest 2 farm crops",
                2));
        entries.add(new Entry(
                "shipping_economy",
                "Quality Crops & Overnight Shipping",
                "Example: Silver crops sell for 1.25x & Gold for 1.5x. Drop crops into the Shipping Bin [Enter] for overnight gold!",
                "Earn 100g from the Shipping Bin",
                100));
        entries.add(new Entry(
                "crafting_machines",
                "Artisan Machines & Smelting",
                "Example: 5 Copper Ore + 1 Coal in a Furnace -> 1 Copper Bar. 1 Crop in a Preserve Jar -> 2x+50g Preserve!",
                "Craft or run 2 machines/containers [B]",
                2));
        entries.add(new Entry(
                "cooking_buffs",
                "Cooking & Timed Stat Buffs",
                "Example: Press [B] -> Cooking. Meals restore Energy and grant timed +Speed/+Attack/+Defense buffs!",
                "Cook 1 buff meal",
                1));
        entries.add(new Entry(
                "fishing_mastery",
                "Angler's Art: Casting, Bite & BobberBar",
                "Example: Hold [Space/J] at water to cast, press on [!] to hook. Zero non-overlap = Perfect Catch (+1 quality, 2.4x XP)!",
                "Catch 2 fish across the island waters",
                2));
        entries.add(new Entry(
                "mine_delving",
                "Deep Mines, Elevators & Blacksmith Upgrades",
                "Example: Elevators unlock every 5 floors (5..30). Smelt 5 Bars + Gold at the Blacksmith Forge to upgrade tools!",
                "Reach Mine Floor 5 (Elevator Unlock)",
                5));
        entries.add(new Entry(
                "island_restoration",
                "Island Restoration Hall (5 Wings)",
                "Example: Donate Timber, Crops, Fish, Bars & Scholar Notes to unlock Bridge, Greenhouse, Cove, Minecarts & Ferry!",
                "Restore all 5 Island Restoration Wings",
                5));
    }

    public int getMasteredCount() {
        int c = 0;
        for (Entry e : entries) {
            if (e.isCompleted()) c++;
        }
        return c;
    }

    public List<Entry> getEntries() {
        return entries;
    }

    private void syncEntries() {
        setProgress("woodcutting", treesChopped);
        setProgress("stamina", snacksCrafted);
        setProgress("foraging", forageGathered + digSpotsDug);
        setProgress("tool_tiers", clumpsCleared);
        setProgress("farming_water", cropsHarvested);
        setProgress("shipping_economy", goldShipped);
        setProgress("crafting_machines", itemsCrafted + machinesProcessed);
        setProgress("cooking_buffs", mealsCooked);
        setProgress("fishing_mastery", fishCaught);
        setProgress("mine_delving", deepestMineFloor);
        setProgress("island_restoration", wingsRestored);
    }

    private void setProgress(String id, int value) {
        for (Entry e : entries) {
            if (e.id.equals(id)) {
                e.progress = Math.min(e.target, Math.max(0, value));
                break;
            }
        }
    }

    public void recordTreeChopped() {
        treesChopped++;
        syncEntries();
    }

    public void recordStumpCleared() {
        stumpsCleared++;
        syncEntries();
    }

    public void recordClumpCleared() {
        clumpsCleared++;
        syncEntries();
    }

    public void recordForageGathered() {
        forageGathered++;
        syncEntries();
    }

    public void recordDigSpotDug() {
        digSpotsDug++;
        syncEntries();
    }

    public void recordSnackCraftedOrEaten() {
        snacksCrafted++;
        syncEntries();
    }

    public void recordCropHarvested() {
        cropsHarvested++;
        syncEntries();
    }

    public void recordGoldShipped(int gold) {
        if (gold > 0) {
            goldShipped += gold;
            syncEntries();
        }
    }

    public void recordItemCrafted() {
        itemsCrafted++;
        syncEntries();
    }

    public void recordMachineProcessed() {
        machinesProcessed++;
        syncEntries();
    }

    public void recordMealCooked() {
        mealsCooked++;
        syncEntries();
    }

    public void recordFishCaught(boolean perfect, boolean treasure) {
        fishCaught++;
        if (perfect) perfectCatches++;
        if (treasure) treasuresClaimed++;
        syncEntries();
    }

    public void recordMineFloorReached(int floor) {
        if (floor > deepestMineFloor) {
            deepestMineFloor = floor;
            syncEntries();
        }
    }

    public void recordToolUpgraded() {
        toolsUpgraded++;
        syncEntries();
    }

    public void recordGeodeCracked() {
        geodesCracked++;
        syncEntries();
    }

    public void recordWingRestored(int totalRestored) {
        wingsRestored = Math.max(wingsRestored, totalRestored);
        syncEntries();
    }

    public void recordNoticeboardCompleted() {
        noticeboardCompleted++;
        syncEntries();
    }

    public String serialize() {
        return treesChopped + "," + stumpsCleared + "," + clumpsCleared + ","
                + forageGathered + "," + digSpotsDug + "," + snacksCrafted + ","
                + cropsHarvested + "," + goldShipped + ","
                + itemsCrafted + "," + machinesProcessed + "," + mealsCooked + ","
                + fishCaught + "," + perfectCatches + "," + treasuresClaimed + ","
                + deepestMineFloor + "," + toolsUpgraded + "," + geodesCracked + ","
                + wingsRestored + "," + noticeboardCompleted;
    }

    public void deserialize(String data) {
        reset();
        if (data == null || data.isBlank()) {
            return;
        }
        String[] p = data.split(",");
        try {
            if (p.length > 0) treesChopped = Integer.parseInt(p[0].trim());
            if (p.length > 1) stumpsCleared = Integer.parseInt(p[1].trim());
            if (p.length > 2) clumpsCleared = Integer.parseInt(p[2].trim());
            if (p.length > 3) forageGathered = Integer.parseInt(p[3].trim());
            if (p.length > 4) digSpotsDug = Integer.parseInt(p[4].trim());
            if (p.length > 5) snacksCrafted = Integer.parseInt(p[5].trim());
            if (p.length > 6) cropsHarvested = Integer.parseInt(p[6].trim());
            if (p.length > 7) goldShipped = Integer.parseInt(p[7].trim());
            if (p.length > 8) itemsCrafted = Integer.parseInt(p[8].trim());
            if (p.length > 9) machinesProcessed = Integer.parseInt(p[9].trim());
            if (p.length > 10) mealsCooked = Integer.parseInt(p[10].trim());
            if (p.length > 11) fishCaught = Integer.parseInt(p[11].trim());
            if (p.length > 12) perfectCatches = Integer.parseInt(p[12].trim());
            if (p.length > 13) treasuresClaimed = Integer.parseInt(p[13].trim());
            if (p.length > 14) deepestMineFloor = Integer.parseInt(p[14].trim());
            if (p.length > 15) toolsUpgraded = Integer.parseInt(p[15].trim());
            if (p.length > 16) geodesCracked = Integer.parseInt(p[16].trim());
            if (p.length > 17) wingsRestored = Integer.parseInt(p[17].trim());
            if (p.length > 18) noticeboardCompleted = Integer.parseInt(p[18].trim());
        } catch (NumberFormatException ignored) {
            // keep parsed values so far
        }
        syncEntries();
    }
}
