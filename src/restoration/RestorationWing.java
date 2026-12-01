package restoration;

import java.util.ArrayList;
import java.util.List;

/**
 * Single Island Restoration Hall Wing & its Bundle Slots modeled on StardewValley.GameData.Bundles.BundleData
 * (REA ref: ev_8f9aa511... CommunityCenter, BundleGenerator, JunimoNoteMenu).
 */
public class RestorationWing {
    public enum SlotKind { ITEM, COINS, JOURNAL_MASTERED }

    public static final class BundleSlot {
        public final SlotKind kind;
        public final String itemName; // base name for ITEM, label for COINS/JOURNAL
        public final int requiredQty; // item count, coin amount, or mastered entries threshold
        public boolean donated = false;

        public BundleSlot(SlotKind kind, String itemName, int requiredQty) {
            this.kind = kind;
            this.itemName = itemName;
            this.requiredQty = Math.max(1, requiredQty);
        }

        public String displayRequirement() {
            if (kind == SlotKind.COINS) return requiredQty + "g Coin Contribution";
            if (kind == SlotKind.JOURNAL_MASTERED) return "Field Journal: " + requiredQty + "+ Mastered Notes";
            return itemName + " x" + requiredQty;
        }
    }

    public final String id;
    public final String displayName;
    public final String upgradeTitle;
    public final String upgradeDescription;
    public final String educationalTip;
    public final int rewardSkill;
    public final int rewardXp;
    public final List<BundleSlot> slots = new ArrayList<>();

    public boolean completed = false;
    public boolean rewardApplied = false;

    public RestorationWing(String id, String displayName, String upgradeTitle,
                           String upgradeDescription, String educationalTip,
                           int rewardSkill, int rewardXp) {
        this.id = id;
        this.displayName = displayName;
        this.upgradeTitle = upgradeTitle;
        this.upgradeDescription = upgradeDescription;
        this.educationalTip = educationalTip;
        this.rewardSkill = rewardSkill;
        this.rewardXp = rewardXp;
    }

    public RestorationWing addItemSlot(String baseItemName, int qty) {
        slots.add(new BundleSlot(SlotKind.ITEM, baseItemName, qty));
        return this;
    }

    public RestorationWing addCoinSlot(int coins) {
        slots.add(new BundleSlot(SlotKind.COINS, "Coins", coins));
        return this;
    }

    public RestorationWing addJournalSlot(int minMastered) {
        slots.add(new BundleSlot(SlotKind.JOURNAL_MASTERED, "Field Journal Mastery", minMastered));
        return this;
    }

    public int donatedCount() {
        int c = 0;
        for (BundleSlot s : slots) {
            if (s.donated) c++;
        }
        return c;
    }

    public boolean allSlotsDonated() {
        for (BundleSlot s : slots) {
            if (!s.donated) return false;
        }
        return !slots.isEmpty();
    }
}
