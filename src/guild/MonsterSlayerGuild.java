package guild;

import Sounclass.Sounds;
import entity.Entity;
import entity.Player;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import mining.MineFloor;
import my2dgame.Gamepanel;
import objectclass.objBomb;
import objectclass.objRing;

/**
 * Adventurer's Guild Monster Slayer Eradication Goals & Guild Supply Shop,
 * modeled on Stardew Valley's Adventurer's Guild (Marlon & Gil).
 *
 * All 6 goals map 1-to-1 to real monsters spawned in assetsetter.java & MineFloor.java
 * so every single bounty is 100% completable in normal play.
 */
public class MonsterSlayerGuild {
    public static final class SlayerGoal {
        public final String id;
        public final String title;
        public final String targetLabel;
        public final int target;
        public final String rewardRingName;
        public final String bonusItemName;
        public final int bonusItemQty;
        public final int rewardCoins;
        public final String iconKey;
        public int progress;
        public boolean claimed;

        public SlayerGoal(String id, String title, String targetLabel, int target,
                          String rewardRingName, String bonusItemName, int bonusItemQty,
                          int rewardCoins, String iconKey) {
            this.id = id;
            this.title = title;
            this.targetLabel = targetLabel;
            this.target = target;
            this.rewardRingName = rewardRingName;
            this.bonusItemName = bonusItemName;
            this.bonusItemQty = bonusItemQty;
            this.rewardCoins = rewardCoins;
            this.iconKey = iconKey;
        }

        public boolean isCompleted() {
            return progress >= target;
        }

        public boolean isReadyToClaim() {
            return isCompleted() && !claimed;
        }

        public String rewardSummary() {
            StringBuilder sb = new StringBuilder();
            if (rewardRingName != null && !rewardRingName.isBlank()) {
                sb.append(rewardRingName);
            }
            if (bonusItemName != null && !bonusItemName.isBlank() && bonusItemQty > 0) {
                if (sb.length() > 0) sb.append(" + ");
                sb.append(bonusItemName).append(" x").append(bonusItemQty);
            }
            if (rewardCoins > 0) {
                if (sb.length() > 0) sb.append(" + ");
                sb.append(rewardCoins).append("g");
            }
            return sb.toString();
        }
    }

    public static final class ShopOffer {
        public final String itemName;
        public final String iconKey;
        public final int price;
        public final String category;
        public final String summary;

        public ShopOffer(String itemName, String iconKey, int price, String category, String summary) {
            this.itemName = itemName;
            this.iconKey = iconKey;
            this.price = price;
            this.category = category;
            this.summary = summary;
        }
    }

    private final Gamepanel gp;
    private final List<SlayerGoal> goals = new ArrayList<>();
    public int totalMonstersSlain = 0;

    public MonsterSlayerGuild(Gamepanel gp) {
        this.gp = gp;
        reset();
    }

    public void reset() {
        totalMonstersSlain = 0;
        goals.clear();
        goals.add(new SlayerGoal(
                "slimes", "Slime Eradication",
                "Green, Cavern, Frost & Ember Slimes", 10,
                objRing.CRABSHELL_RING, null, 0, 150, "ring_crabshell"));
        goals.add(new SlayerGoal(
                "deep_slimes", "Deep Cavern Purge",
                "Frost Slimes (F11-20) & Ember Slimes (F21-30)", 8,
                objRing.VAMPIRE_RING, null, 0, 250, "ring_vampire"));
        goals.add(new SlayerGoal(
                "orcs", "Forest Orc Warband",
                "Orcs & Orc Warriors (Whispering Grove)", 10,
                objRing.SAVAGE_RING, null, 0, 250, "ring_savage"));
        goals.add(new SlayerGoal(
                "winter", "Frostbite Raiders",
                "Winter Assassins & Warriors (Glacial Depths)", 10,
                objRing.BURGLAR_RING, null, 0, 300, "ring_burglar"));
        goals.add(new SlayerGoal(
                "crypt", "Crypt & Cavern Foes",
                "Reptiles, Zombies & Skeletons (Dungeons)", 12,
                objRing.RUBY_RING, objBomb.BOMB, 3, 350, "ring_ruby"));
        goals.add(new SlayerGoal(
                "bosses", "Island Titan Slayer",
                "Any Biome Boss (Forest, Cave, Winter, Cliff, Desert)", 1,
                objRing.IRIDIUM_BAND, objBomb.MEGA_BOMB, 2, 500, "ring_iridium"));
    }

    public List<SlayerGoal> getGoals() {
        return Collections.unmodifiableList(goals);
    }

    public SlayerGoal findGoal(String id) {
        if (id == null) return null;
        for (SlayerGoal g : goals) {
            if (g.id.equals(id)) return g;
        }
        return null;
    }

    public int getClaimableCount() {
        int c = 0;
        for (SlayerGoal g : goals) {
            if (g.isReadyToClaim()) c++;
        }
        return c;
    }

    public int getCompletedCount() {
        int c = 0;
        for (SlayerGoal g : goals) {
            if (g.isCompleted()) c++;
        }
        return c;
    }

    /** Records an Overworld or QnA monster defeat into matching Slayer Goals. */
    public void recordOverworldKill(Entity monster) {
        if (monster == null) return;
        totalMonstersSlain++;
        int t = monster.type;
        String n = monster.name != null ? monster.name.toLowerCase() : "";
        if (t == monster.type_boss || n.contains("boss")) {
            advanceGoal("bosses", 1);
            return;
        }
        if (t == monster.type_monster || n.contains("slime")) {
            advanceGoal("slimes", 1);
        } else if (t == monster.type_Orc || t == monster.type_orcWarrior) {
            advanceGoal("orcs", 1);
        } else if (t == monster.type_winterAssasin || t == monster.type_winterWarrior) {
            advanceGoal("winter", 1);
        } else if (t == monster.type_Reptile || t == monster.type_ReptileWarrior
                || t == monster.type_Zombie || t == monster.type_ZombieWarrior
                || t == monster.type_Skeleton || t == monster.type_SkeletonWarrior) {
            advanceGoal("crypt", 1);
        }
    }

    /** Records a Mine enemy defeat into matching Slayer Goals. */
    public void recordMineKill(MineFloor.MineEnemy enemy) {
        if (enemy == null) return;
        totalMonstersSlain++;
        String n = enemy.name != null ? enemy.name.toLowerCase() : "";
        if (n.contains("slime")) {
            advanceGoal("slimes", 1);
            if (n.contains("frost") || n.contains("ember")) {
                advanceGoal("deep_slimes", 1);
            }
        }
    }

    private void advanceGoal(String id, int delta) {
        SlayerGoal g = findGoal(id);
        if (g == null || delta <= 0) return;
        boolean wasDone = g.isCompleted();
        g.progress = Math.min(g.target, g.progress + delta);
        if (!wasDone && g.isCompleted() && gp.ui != null) {
            gp.playSE(Sounds.SFX_LEVEL_UP);
            gp.ui.addMessage("GUILD GOAL DONE: " + g.title + "! Claim " + g.rewardRingName + " at the Guild!",
                    new Color(255, 224, 86));
        }
    }

    public boolean claimGoalReward(Player player, SlayerGoal goal) {
        if (player == null || goal == null) return false;
        if (!goal.isCompleted()) {
            if (gp.ui != null) {
                gp.ui.addMessage("Slay " + (goal.target - goal.progress) + " more for " + goal.title + ".",
                        new Color(255, 186, 108));
            }
            return false;
        }
        if (goal.claimed) {
            if (gp.ui != null) {
                gp.ui.addMessage("Already claimed reward for " + goal.title + ".", new Color(180, 210, 180));
            }
            return false;
        }

        // Verify backpack capacity BEFORE mutating state so rewards are never lost!
        int slotsNeeded = 0;
        if (goal.rewardRingName != null && !goal.rewardRingName.isBlank()) {
            slotsNeeded++;
        }
        if (goal.bonusItemName != null && !goal.bonusItemName.isBlank() && goal.bonusItemQty > 0) {
            Entity probe = gp.eGenerator.getObject(goal.bonusItemName);
            boolean stacksExisting = probe != null && probe.stackable
                    && player.searchItemInInventory(probe.name) != 999;
            if (!stacksExisting) slotsNeeded++;
        }
        if (player.inventory.size() + slotsNeeded > player.maxinventorySize) {
            if (gp.ui != null) {
                gp.ui.addMessage("Need " + slotsNeeded + " free bag slot(s) to claim " + goal.rewardRingName + "!",
                        new Color(255, 168, 108));
            }
            return false;
        }

        if (goal.rewardRingName != null && !goal.rewardRingName.isBlank()) {
            Entity ring = gp.eGenerator.getObject(goal.rewardRingName);
            if (ring != null) player.canObtainItem(ring);
        }
        if (goal.bonusItemName != null && !goal.bonusItemName.isBlank() && goal.bonusItemQty > 0) {
            Entity bonus = gp.eGenerator.getObject(goal.bonusItemName);
            if (bonus != null) {
                bonus.amount = bonus.stackable ? goal.bonusItemQty : 1;
                player.canObtainItem(bonus);
            }
        }
        if (goal.rewardCoins > 0) {
            player.coin += goal.rewardCoins;
        }
        goal.claimed = true;
        gp.playSE(Sounds.SFX_FANFARE);
        if (gp.ui != null) {
            gp.ui.addMessage("Claimed Guild Reward: " + goal.rewardSummary() + "!", new Color(255, 226, 92));
        }
        return true;
    }

    /** Returns live Adventurer's Guild shop inventory (Bombs + Starter Rings + unlocked Slayer Rings). */
    public List<ShopOffer> getShopOffers() {
        List<ShopOffer> list = new ArrayList<>();
        list.add(new ShopOffer(objBomb.CHERRY_BOMB, "bomb_cherry", 150, "EXPLOSIVE",
                "2.2-tile mine blast. Shatters rocks, veins & crates."));
        list.add(new ShopOffer(objBomb.BOMB, "bomb_black", 350, "EXPLOSIVE",
                "3.5-tile blast. Shatters ALL boulders & heavy veins."));
        list.add(new ShopOffer(objBomb.MEGA_BOMB, "bomb_mega", 750, "EXPLOSIVE",
                "5.2-tile cavern-clearing blast. Huge radius & damage."));
        list.add(new ShopOffer(objRing.GLOW_RING, "ring_glow", 250, "RING",
                "Personal warm light aura (175px) in Mines & Night."));
        list.add(new ShopOffer(objRing.MAGNET_RING, "ring_magnet", 300, "RING",
                "Auto-pulls ground drops (4.5 tiles) + +15% Mine ore."));
        list.add(new ShopOffer(objRing.RUBY_RING, "ring_ruby", 400, "RING",
                "+2 Attack power on melee, bows, spells & skills."));

        // Re-purchase exclusive Slayer Reward rings once unlocked (allows dual-ring builds!)
        if (isGoalClaimed("slimes")) {
            list.add(new ShopOffer(objRing.CRABSHELL_RING, "ring_crabshell", 500, "SLAYER RING",
                    "+3 Defense against monsters & bomb blasts."));
        }
        if (isGoalClaimed("orcs")) {
            list.add(new ShopOffer(objRing.SAVAGE_RING, "ring_savage", 600, "SLAYER RING",
                    "+2 Move Speed burst (3s) after defeating any foe."));
        }
        if (isGoalClaimed("deep_slimes")) {
            list.add(new ShopOffer(objRing.VAMPIRE_RING, "ring_vampire", 650, "SLAYER RING",
                    "Restores +1 HP on every monster kill."));
        }
        if (isGoalClaimed("winter")) {
            list.add(new ShopOffer(objRing.BURGLAR_RING, "ring_burglar", 750, "SLAYER RING",
                    "Guaranteed bonus coins, ores, coal or gems on kills."));
        }
        if (isGoalClaimed("bosses")) {
            list.add(new ShopOffer(objRing.IRIDIUM_BAND, "ring_iridium", 1800, "LEGENDARY RING",
                    "Glow (230px) + Magnet (5.0 tiles) + +3 Attack!"));
        }
        return list;
    }

    public boolean isGoalClaimed(String id) {
        SlayerGoal g = findGoal(id);
        return g != null && g.claimed;
    }

    public boolean buyShopOffer(Player player, ShopOffer offer) {
        if (player == null || offer == null) return false;
        if (player.coin < offer.price) {
            if (gp.ui != null) {
                gp.ui.addMessage("Need " + offer.price + "g to buy " + offer.itemName + ".",
                        new Color(255, 168, 108));
            }
            return false;
        }
        Entity item = gp.eGenerator.getObject(offer.itemName);
        if (item == null) return false;
        if (!player.canObtainItem(item)) {
            if (gp.ui != null) {
                gp.ui.addMessage("Backpack full! Free a slot to buy " + offer.itemName + ".",
                        new Color(255, 168, 108));
            }
            return false;
        }
        player.coin -= offer.price;
        gp.playSE(Sounds.SFX_COIN);
        if (gp.ui != null) {
            gp.ui.addMessage("Bought " + offer.itemName + " (-" + offer.price + "g)",
                    new Color(255, 224, 96));
        }
        return true;
    }

    public String serialize() {
        StringBuilder sb = new StringBuilder();
        sb.append("total=").append(totalMonstersSlain);
        for (SlayerGoal g : goals) {
            sb.append(';').append(g.id).append(':').append(g.progress).append(':').append(g.claimed ? '1' : '0');
        }
        return sb.toString();
    }

    public void deserialize(String data) {
        reset();
        if (data == null || data.isBlank()) return;
        for (String tok : data.split(";")) {
            String t = tok.trim();
            if (t.startsWith("total=")) {
                try {
                    totalMonstersSlain = Math.max(0, Integer.parseInt(t.substring(6).trim()));
                } catch (NumberFormatException ignored) {
                }
                continue;
            }
            String[] p = t.split(":");
            if (p.length >= 3) {
                SlayerGoal g = findGoal(p[0].trim());
                if (g != null) {
                    try {
                        g.progress = Math.max(0, Math.min(g.target, Integer.parseInt(p[1].trim())));
                    } catch (NumberFormatException ignored) {
                    }
                    g.claimed = "1".equals(p[2].trim());
                }
            }
        }
    }
}
