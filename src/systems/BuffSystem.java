package systems;

import entity.Player;
import java.awt.Color;
import my2dgame.Gamepanel;

/**
 * Timed Food Buff manager modeled on StardewValley.Buff / StardewValley.GameData.Buffs.BuffData
 * (REA ref: ev_3ff1a518... Buff, BuffAttributesData).
 *
 * Enforces the Stardew single-food-buff rule: eating a new cooked meal cleanly replaces the
 * active food buff (reverting prior bonuses first) so stats never stack infinitely and always
 * revert cleanly when the timer expires.
 */
public class BuffSystem {
    public static final class FoodBuff {
        public final String id;
        public final String displayName;
        public final int speedBonus;
        public final int attackBonus;
        public final int defenseBonus;
        public final int miningBonus;
        public final int fishingBonus;
        public final int maxStaminaBonus;
        public final int durationTicks;
        public int remainingTicks;

        public FoodBuff(String id, String displayName,
                        int speedBonus, int attackBonus, int defenseBonus,
                        int miningBonus, int fishingBonus, int maxStaminaBonus,
                        int durationTicks) {
            this.id = id;
            this.displayName = displayName;
            this.speedBonus = speedBonus;
            this.attackBonus = attackBonus;
            this.defenseBonus = defenseBonus;
            this.miningBonus = miningBonus;
            this.fishingBonus = fishingBonus;
            this.maxStaminaBonus = maxStaminaBonus;
            this.durationTicks = Math.max(1, durationTicks);
            this.remainingTicks = this.durationTicks;
        }

        public FoodBuff copy() {
            return new FoodBuff(id, displayName, speedBonus, attackBonus, defenseBonus,
                    miningBonus, fishingBonus, maxStaminaBonus, durationTicks);
        }

        public String statsSummary() {
            StringBuilder sb = new StringBuilder();
            appendStat(sb, speedBonus, "SPD");
            appendStat(sb, attackBonus, "ATK");
            appendStat(sb, defenseBonus, "DEF");
            appendStat(sb, miningBonus, "MIN");
            appendStat(sb, fishingBonus, "FSH");
            appendStat(sb, maxStaminaBonus, "MAX EN");
            return sb.toString();
        }

        private static void appendStat(StringBuilder sb, int val, String label) {
            if (val == 0) return;
            if (sb.length() > 0) sb.append(" ");
            sb.append(val > 0 ? "+" : "").append(val).append(" ").append(label);
        }
    }

    private FoodBuff activeFoodBuff = null;
    private int appliedSpeed = 0;
    private int appliedMaxStamina = 0;

    public boolean hasActiveFoodBuff() {
        return activeFoodBuff != null && activeFoodBuff.remainingTicks > 0;
    }

    public FoodBuff getActiveFoodBuff() {
        return activeFoodBuff;
    }

    public int getSpeedBonus() {
        return activeFoodBuff != null ? activeFoodBuff.speedBonus : 0;
    }

    public int getAttackBonus() {
        return activeFoodBuff != null ? activeFoodBuff.attackBonus : 0;
    }

    public int getDefenseBonus() {
        return activeFoodBuff != null ? activeFoodBuff.defenseBonus : 0;
    }

    public int getMiningBonus() {
        return activeFoodBuff != null ? activeFoodBuff.miningBonus : 0;
    }

    public int getFishingBonus() {
        return activeFoodBuff != null ? activeFoodBuff.fishingBonus : 0;
    }

    public int getMaxStaminaBonus() {
        return activeFoodBuff != null ? activeFoodBuff.maxStaminaBonus : 0;
    }

    /** Applies a food buff, cleanly replacing any existing active food buff first. */
    public void applyFoodBuff(Gamepanel gp, Player player, FoodBuff nextBuff) {
        if (player == null || nextBuff == null) return;
        clearFoodBuff(gp, player, false);

        activeFoodBuff = nextBuff.copy();
        appliedSpeed = activeFoodBuff.speedBonus;
        appliedMaxStamina = activeFoodBuff.maxStaminaBonus;

        player.speed += appliedSpeed;
        player.maxStamina += appliedMaxStamina;
        if (appliedMaxStamina > 0) {
            player.stamina = Math.min(player.maxStamina, player.stamina + appliedMaxStamina);
        }
        player.attack = player.getAttack();
        player.defense = player.getDefense();

        if (gp != null && gp.ui != null) {
            gp.ui.addMessage("Buff: " + activeFoodBuff.displayName + " (" + activeFoodBuff.statsSummary() + ")",
                    new Color(255, 224, 108));
        }
    }

    /** Ticks the active food buff once per 60 Hz frame and reverts stats cleanly on expiry. */
    public void update(Gamepanel gp, Player player) {
        if (activeFoodBuff == null) return;
        activeFoodBuff.remainingTicks--;
        if (activeFoodBuff.remainingTicks <= 0) {
            String expiredName = activeFoodBuff.displayName;
            clearFoodBuff(gp, player, false);
            if (gp != null && gp.ui != null) {
                gp.ui.addMessage(expiredName + " buff wore off.", new Color(210, 210, 220));
            }
        }
    }

    public void clearFoodBuff(Gamepanel gp, Player player, boolean silent) {
        if (activeFoodBuff == null && appliedSpeed == 0 && appliedMaxStamina == 0) {
            return;
        }
        String prevName = activeFoodBuff != null ? activeFoodBuff.displayName : "";
        activeFoodBuff = null;
        if (player != null) {
            player.speed = Math.max(1, player.speed - appliedSpeed);
            player.maxStamina = Math.max(20, player.maxStamina - appliedMaxStamina);
            player.stamina = Math.min(player.stamina, player.maxStamina);
            appliedSpeed = 0;
            appliedMaxStamina = 0;
            if (player.currentWeapon != null) {
                player.attack = player.getAttack();
            }
            if (player.currentShield != null) {
                player.defense = player.getDefense();
            }
        } else {
            appliedSpeed = 0;
            appliedMaxStamina = 0;
        }
        if (!silent && gp != null && gp.ui != null && !prevName.isEmpty()) {
            gp.ui.addMessage(prevName + " buff cleared.", new Color(200, 200, 210));
        }
    }
}
