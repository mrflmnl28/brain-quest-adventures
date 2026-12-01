package crafting;

import entity.Player;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import systems.FieldJournal;
import systems.SkillSystem;

/**
 * Data-driven recipe definition modeled on StardewValley.CraftingRecipe
 * (REA ref: ev_3ff1a518... TryParseLevelRequirement, doesFarmerHaveIngredientsInInventory, consumeIngredients).
 */
public class CraftingRecipe {
    public static final class Ingredient {
        public final String itemName;
        public final int qty;

        public Ingredient(String itemName, int qty) {
            this.itemName = itemName;
            this.qty = qty;
        }
    }

    public final String id;
    public final String displayName;
    public final String summary;
    public final boolean isCooking;
    public final String outputItemName;
    public final int outputQty;
    public final List<Ingredient> ingredients;
    public final int reqSkill;
    public final int reqLevel;
    public final String reqJournalId;
    public final int xpSkill;
    public final int xpReward;
    public final String iconKey;

    public CraftingRecipe(String id, String displayName, String summary, boolean isCooking,
                          String outputItemName, int outputQty, List<Ingredient> ingredients,
                          int reqSkill, int reqLevel, String reqJournalId,
                          int xpSkill, int xpReward, String iconKey) {
        this.id = id;
        this.displayName = displayName;
        this.summary = summary;
        this.isCooking = isCooking;
        this.outputItemName = outputItemName;
        this.outputQty = Math.max(1, outputQty);
        this.ingredients = Collections.unmodifiableList(new ArrayList<>(ingredients));
        this.reqSkill = reqSkill;
        this.reqLevel = Math.max(0, reqLevel);
        this.reqJournalId = reqJournalId;
        this.xpSkill = xpSkill;
        this.xpReward = Math.max(0, xpReward);
        this.iconKey = iconKey;
    }

    /** Matches Stardew's level requirement check OR optional Field Journal milestone unlock. */
    public boolean isUnlocked(Player player) {
        if (reqLevel <= 0 && (reqJournalId == null || reqJournalId.isEmpty())) {
            return true;
        }
        if (player == null) return false;
        boolean skillMet = reqSkill >= 0 && reqLevel > 0 && player.skills.getLevel(reqSkill) >= reqLevel;
        boolean journalMet = false;
        if (reqJournalId != null && !reqJournalId.isEmpty()) {
            for (FieldJournal.Entry e : player.fieldJournal.getEntries()) {
                if (e.id.equals(reqJournalId) && e.isCompleted()) {
                    journalMet = true;
                    break;
                }
            }
        }
        return skillMet || journalMet;
    }

    public String unlockRequirementText() {
        if (reqLevel <= 0 && (reqJournalId == null || reqJournalId.isEmpty())) {
            return "Unlocked";
        }
        String skillStr = (reqSkill >= 0 && reqSkill < SkillSystem.SKILL_COUNT && reqLevel > 0)
                ? SkillSystem.SKILL_NAMES[reqSkill] + " Lv " + reqLevel
                : "";
        if (reqJournalId != null && !reqJournalId.isEmpty()) {
            return skillStr.isEmpty() ? "Journal: " + reqJournalId : skillStr + " (or Journal)";
        }
        return skillStr;
    }
}
