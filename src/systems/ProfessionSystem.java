package systems;

import Sounclass.Sounds;
import entity.Player;
import java.awt.Color;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import my2dgame.Gamepanel;
import objectclass.objStardrop;

/**
 * Skill Professions (all 5 skills x Lv 5 & Lv 10 branching tree = 30 professions)
 * plus 5 Permanent One-Time Stardrop Milestones (+34 Max Energy each: 100 -> 270 EN) for Pillar 5.
 *
 * Combat professions are read-time only and NEVER mutate raw player.speed!
 */
public class ProfessionSystem {
    public static final String STAR_MINE_30 = "mine_30";
    public static final String STAR_RESTORATION = "restoration_5";
    public static final String STAR_GUILD = "guild_slayer_6";
    public static final String STAR_ANGLER = "master_angler";
    public static final String STAR_RANCH = "ranch_bond";
    public static final int MAX_STARDROPS = 5;

    public static final class ProfessionDef {
        public final String id;
        public final String name;
        public final int skillId;
        public final int level; // 5 or 10
        public final String parentId; // null for Lv 5
        public final String summary;
        public final String detail;
        public final String iconKey;

        public ProfessionDef(String id, String name, int skillId, int level, String parentId,
                             String summary, String detail, String iconKey) {
            this.id = id;
            this.name = name;
            this.skillId = skillId;
            this.level = level;
            this.parentId = parentId;
            this.summary = summary;
            this.detail = detail;
            this.iconKey = iconKey;
        }
    }

    public static final class PendingChoice {
        public final int skillId;
        public final int level;
        public final ProfessionDef left;
        public final ProfessionDef right;

        public PendingChoice(int skillId, int level, ProfessionDef left, ProfessionDef right) {
            this.skillId = skillId;
            this.level = level;
            this.left = left;
            this.right = right;
        }
    }

    private static final Map<String, ProfessionDef> BY_ID = new HashMap<>();
    private static final String[] SKILL_CRESTS = {
            "prof_farming", "prof_foraging", "prof_mining", "prof_fishing", "prof_combat"
    };

    static {
        // FARMING (0)
        reg("rancher", "Rancher", 0, 5, null, "+20% Animal Product Value",
                "Eggs, Milk & Ranch products sell for 20% more gold.", "prof_farming");
        reg("tiller", "Tiller", 0, 5, null, "+10% Harvested Crop Value",
                "All harvested seasonal crops sell for 10% more gold.", "prof_farming");
        reg("coopmaster", "Coopmaster", 0, 10, "rancher", "Happy Hens & Gold Eggs+",
                "Chickens gain friendship faster and lay Gold Eggs far more often.", "prof_farming");
        reg("shepherd", "Shepherd", 0, 10, "rancher", "Happy Cows & Gold Milk+",
                "Cows gain friendship faster and produce Gold Milk far more often.", "prof_farming");
        reg("artisan", "Artisan", 0, 10, "tiller", "+40% Artisan Goods Value",
                "Wine, Juice, Preserves, Mayonnaise & Cheese sell for +40% gold!", "prof_farming");
        reg("agriculturist", "Agriculturist", 0, 10, "tiller", "-10% Faster Crop Growth",
                "All newly planted crops mature at least 1 day faster.", "prof_farming");

        // FORAGING (1)
        reg("forester", "Forester", 1, 5, null, "+25% Timber From Trees",
                "Felled trees drop 25% more Timber logs.", "prof_foraging");
        reg("gatherer", "Gatherer", 1, 5, null, "20% Double Wild Forage",
                "Chance to collect double items when gathering wild forage.", "prof_foraging");
        reg("lumberjack", "Lumberjack", 1, 10, "forester", "Trees Drop Hardwood",
                "Every mature felled tree yields bonus Hardwood!", "prof_foraging");
        reg("tapper", "Tapper", 1, 10, "forester", "2-Day Tappers & +25% Resin",
                "Tree Tappers finish in 2 days and Resin/Tar sells for +25%!", "prof_foraging");
        reg("botanist", "Botanist", 1, 10, "gatherer", "Wild Forage Always Gold",
                "All wild foraged items are automatically highest Gold quality.", "prof_foraging");
        reg("tracker", "Tracker", 1, 10, "gatherer", "+30% Foraging XP & Seeds",
                "Earn 30% bonus Foraging XP whenever gathering wild items.", "prof_foraging");

        // MINING (2)
        reg("miner", "Miner", 2, 5, null, "+1 Bonus Ore Per Vein",
                "Copper, Iron & Gold ore veins drop +1 extra ore every break.", "prof_mining");
        reg("geologist", "Geologist", 2, 5, null, "50% Double Gem Drops",
                "Gem nodes in the mine have a 50% chance to drop in pairs!", "prof_mining");
        reg("blacksmith", "Blacksmith", 2, 10, "miner", "+50% Metal Bar Value",
                "Copper, Iron & Gold Bars sell for 50% more gold!", "prof_mining");
        reg("prospector", "Prospector", 2, 10, "miner", "Double Coal Drops",
                "Rocks, boulders & mine crates drop twice as much Coal!", "prof_mining");
        reg("excavator", "Excavator", 2, 10, "geologist", "Double Geode Drops",
                "Find twice as many Geodes when cracking mine rocks!", "prof_mining");
        reg("gemologist", "Gemologist", 2, 10, "geologist", "+30% Gem Sell Value",
                "Amethyst, Frost Crystal, Ruby & Diamonds sell for +30%!", "prof_mining");

        // FISHING (3)
        reg("fisher", "Fisher", 3, 5, null, "+25% Fish Sell Value",
                "All caught fish and shellfish sell for 25% more gold.", "prof_fishing");
        reg("trapper", "Trapper", 3, 5, null, "+25% Shellfish & Pot XP+",
                "Crab Pot shellfish sell for +25% and grant double Fishing XP.", "prof_fishing");
        reg("angler", "Angler", 3, 10, "fisher", "+50% Fish Sell Value",
                "Master angler mastery: all fish sell for +50% gold!", "prof_fishing");
        reg("pirate", "Pirate", 3, 10, "fisher", "2x Treasure Chest Chance",
                "Doubles the chance to hook bonus Treasure Chests while fishing!", "prof_fishing");
        reg("mariner", "Mariner", 3, 10, "trapper", "Crab Pots Never Catch Trash",
                "Crab Pots strictly catch valuable shellfish, never Driftwood.", "prof_fishing");
        reg("luremaster", "Luremaster", 3, 10, "trapper", "Crab Pots Need No Bait",
                "All placed Crab Pots catch shellfish every morning without Bait!", "prof_fishing");

        // COMBAT (4) — strictly read-time combat stats, NEVER mutating player.speed!
        reg("fighter", "Fighter", 4, 5, null, "+10% Attack & +2 Max HP",
                "Boosts weapon attack damage by +10% and grants +2 Max HP.", "prof_combat");
        reg("scout", "Scout", 4, 5, null, "+50% Critical Strike Odds",
                "Increases critical strike chance significantly on all hits.", "prof_combat");
        reg("brute", "Brute", 4, 10, "fighter", "+15% Extra Attack Power",
                "Deals an additional +15% weapon attack damage in all battles.", "prof_combat");
        reg("defender", "Defender", 4, 10, "fighter", "+4 Max HP & +1 Defense",
                "Grants +4 permanent Max HP and +1 Defense against monsters.", "prof_combat");
        reg("acrobat", "Acrobat", 4, 10, "scout", "-25% Skill Cooldowns",
                "Active hero combat skills recharge 25% faster!", "prof_combat");
        reg("desperado", "Desperado", 4, 10, "scout", "2x Critical Strike Damage",
                "Critical hits strike for devastating double damage!", "prof_combat");
    }

    private static void reg(String id, String name, int skill, int level, String parent,
                            String summary, String detail, String icon) {
        BY_ID.put(id, new ProfessionDef(id, name, skill, level, parent, summary, detail, icon));
    }

    private final Gamepanel gp;
    private final String[] lv5 = new String[SkillSystem.SKILL_COUNT];
    private final String[] lv10 = new String[SkillSystem.SKILL_COUNT];
    private final Set<String> grantedStardropMilestones = new LinkedHashSet<>();
    public int stardropsConsumed = 0;

    public ProfessionSystem(Gamepanel gp) {
        this.gp = gp;
        reset();
    }

    public void reset() {
        Arrays.fill(lv5, "");
        Arrays.fill(lv10, "");
        grantedStardropMilestones.clear();
        stardropsConsumed = 0;
    }

    public static ProfessionDef getDef(String id) {
        return id == null ? null : BY_ID.get(id);
    }

    public static String crestForSkill(int skillId) {
        return (skillId >= 0 && skillId < SKILL_CRESTS.length) ? SKILL_CRESTS[skillId] : "prof_farming";
    }

    public boolean has(String profId) {
        if (profId == null || profId.isEmpty()) return false;
        for (int i = 0; i < SkillSystem.SKILL_COUNT; i++) {
            if (profId.equals(lv5[i]) || profId.equals(lv10[i])) return true;
        }
        return false;
    }

    public String getLevel5(int skillId) {
        return (skillId >= 0 && skillId < SkillSystem.SKILL_COUNT) ? lv5[skillId] : "";
    }

    public String getLevel10(int skillId) {
        return (skillId >= 0 && skillId < SkillSystem.SKILL_COUNT) ? lv10[skillId] : "";
    }

    public String getChosenBadgeText(int skillId) {
        ProfessionDef d5 = getDef(getLevel5(skillId));
        ProfessionDef d10 = getDef(getLevel10(skillId));
        if (d5 != null && d10 != null) return d5.name + " -> " + d10.name;
        if (d5 != null) return d5.name;
        return "";
    }

    /** Returns the next unchosen Lv 5 or Lv 10 Profession choice across all 5 skills, or null. */
    public PendingChoice getNextPendingChoice(Player player) {
        if (player == null || player.skills == null) return null;
        for (int s = 0; s < SkillSystem.SKILL_COUNT; s++) {
            int lv = player.skills.getLevel(s);
            if (lv >= 5 && (lv5[s] == null || lv5[s].isEmpty())) {
                ProfessionDef[] pair = optionsFor(s, 5, null);
                if (pair != null) return new PendingChoice(s, 5, pair[0], pair[1]);
            }
            if (lv >= 10 && lv5[s] != null && !lv5[s].isEmpty()
                    && (lv10[s] == null || lv10[s].isEmpty())) {
                ProfessionDef[] pair = optionsFor(s, 10, lv5[s]);
                if (pair != null) return new PendingChoice(s, 10, pair[0], pair[1]);
            }
        }
        return null;
    }

    public boolean hasPendingChoice(Player player) {
        return getNextPendingChoice(player) != null;
    }

    public static ProfessionDef[] optionsFor(int skillId, int level, String parentId) {
        ProfessionDef a = null, b = null;
        // Stable deterministic ordering matching our canonical tree
        String[][] lv5Pairs = {
                {"rancher", "tiller"},
                {"forester", "gatherer"},
                {"miner", "geologist"},
                {"fisher", "trapper"},
                {"fighter", "scout"}
        };
        if (level == 5 && skillId >= 0 && skillId < lv5Pairs.length) {
            return new ProfessionDef[]{BY_ID.get(lv5Pairs[skillId][0]), BY_ID.get(lv5Pairs[skillId][1])};
        }
        if (level == 10 && parentId != null) {
            switch (parentId) {
                case "rancher":  return new ProfessionDef[]{BY_ID.get("coopmaster"), BY_ID.get("shepherd")};
                case "tiller":   return new ProfessionDef[]{BY_ID.get("artisan"), BY_ID.get("agriculturist")};
                case "forester": return new ProfessionDef[]{BY_ID.get("lumberjack"), BY_ID.get("tapper")};
                case "gatherer": return new ProfessionDef[]{BY_ID.get("botanist"), BY_ID.get("tracker")};
                case "miner":    return new ProfessionDef[]{BY_ID.get("blacksmith"), BY_ID.get("prospector")};
                case "geologist":return new ProfessionDef[]{BY_ID.get("excavator"), BY_ID.get("gemologist")};
                case "fisher":   return new ProfessionDef[]{BY_ID.get("angler"), BY_ID.get("pirate")};
                case "trapper":  return new ProfessionDef[]{BY_ID.get("mariner"), BY_ID.get("luremaster")};
                case "fighter":  return new ProfessionDef[]{BY_ID.get("brute"), BY_ID.get("defender")};
                case "scout":    return new ProfessionDef[]{BY_ID.get("acrobat"), BY_ID.get("desperado")};
                default: break;
            }
        }
        return (a != null && b != null) ? new ProfessionDef[]{a, b} : null;
    }

    /** Confirms a Lv 5 or Lv 10 profession choice and applies any immediate permanent HP/stat bonuses. */
    public boolean chooseProfession(Player player, int skillId, int level, String profId) {
        ProfessionDef def = BY_ID.get(profId);
        if (def == null || def.skillId != skillId || def.level != level) return false;
        if (level == 5) {
            if (!lv5[skillId].isEmpty()) return false;
            lv5[skillId] = profId;
            if ("fighter".equals(profId) && player != null) {
                player.maxLife += 2;
                player.life = Math.min(player.maxLife, player.life + 2);
            }
        } else if (level == 10) {
            if (def.parentId == null || !def.parentId.equals(lv5[skillId]) || !lv10[skillId].isEmpty()) return false;
            lv10[skillId] = profId;
            if ("defender".equals(profId) && player != null) {
                player.maxLife += 4;
                player.life = Math.min(player.maxLife, player.life + 4);
            }
        } else {
            return false;
        }
        if (player != null) {
            player.attack = player.getAttack();
            player.defense = player.getDefense();
        }
        gp.playSE(Sounds.SFX_FANFARE);
        if (gp.ui != null) {
            gp.ui.addMessage("Profession Chosen: " + def.name + " (" + def.summary + ")!",
                    new Color(255, 224, 92));
        }
        return true;
    }

    // ==================== 5 PERMANENT STARDROP MILESTONES ====================

    public Set<String> getGrantedStardropMilestones() {
        return Collections.unmodifiableSet(grantedStardropMilestones);
    }

    public void recordStardropConsumed() {
        stardropsConsumed = Math.min(MAX_STARDROPS, stardropsConsumed + 1);
    }

    /** Checks all 5 one-time Stardrop achievements and awards any newly earned Stardrop! */
    public int checkAndGrantMilestones(Player player) {
        if (player == null) return 0;
        int newlyAwarded = 0;

        // 1. Mine Floor 30 reached
        if (!grantedStardropMilestones.contains(STAR_MINE_30)
                && gp.mine != null && gp.mine.highestFloorReached >= 30) {
            if (grantStardrop(player, STAR_MINE_30, "Deep Delver (Mine Floor 30)")) newlyAwarded++;
        }
        // 2. All 5 Restoration Hall Wings complete
        if (!grantedStardropMilestones.contains(STAR_RESTORATION)
                && gp.restoration != null && gp.restoration.getCompletedWingCount() >= 5) {
            if (grantStardrop(player, STAR_RESTORATION, "Village Restorer (5 of 5 Hall Wings)")) newlyAwarded++;
        }
        // 3. All 6 Adventurer's Guild Monster Slayer Goals complete
        if (!grantedStardropMilestones.contains(STAR_GUILD)
                && gp.guild != null && gp.guild.getCompletedCount() >= 6) {
            if (grantStardrop(player, STAR_GUILD, "Monster Eradicator (6 of 6 Slayer Goals)")) newlyAwarded++;
        }
        // 4. Master Angler (Fishing Lv 5+ and 6+ Fish Caught)
        if (!grantedStardropMilestones.contains(STAR_ANGLER)
                && player.skills.getLevel(SkillSystem.FISHING) >= 5
                && player.fieldJournal.fishCaught >= 6) {
            if (grantStardrop(player, STAR_ANGLER, "Master Angler (Fishing Lv 5 & 6+ Catches)")) newlyAwarded++;
        }
        // 5. Beloved Rancher (5 Hearts with Pet OR any Farm Animal)
        boolean fiveHeartBond = gp.ranch != null
                && ((gp.ranch.pet.adopted && gp.ranch.pet.getHearts() >= 5) || gp.ranch.hasAnyFiveHeartAnimal());
        if (!grantedStardropMilestones.contains(STAR_RANCH) && fiveHeartBond) {
            if (grantStardrop(player, STAR_RANCH, "Beloved Rancher (5-Heart Companion Bond)")) newlyAwarded++;
        }
        return newlyAwarded;
    }

    private boolean grantStardrop(Player player, String milestoneKey, String reason) {
        grantedStardropMilestones.add(milestoneKey);
        objStardrop drop = new objStardrop(gp);
        if (!player.canObtainItem(drop)) {
            // If backpack is full, consume immediately so a permanent Stardrop is NEVER lost!
            drop.use(player);
        } else {
            gp.playSE(Sounds.SFX_STARDROP);
            if (gp.ui != null) {
                gp.ui.addMessage("STARDROP EARNED: " + reason + "! Eat from Bag [C] for +34 Max Energy!",
                        new Color(224, 152, 255));
            }
        }
        return true;
    }

    // ==================== SERIALIZATION ====================

    public String serializeProfessions() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < SkillSystem.SKILL_COUNT; i++) {
            if (i > 0) sb.append(';');
            sb.append(lv5[i] == null ? "" : lv5[i]).append(',').append(lv10[i] == null ? "" : lv10[i]);
        }
        return sb.toString();
    }

    public void deserializeProfessions(String data) {
        Arrays.fill(lv5, "");
        Arrays.fill(lv10, "");
        if (data == null || data.isBlank()) return;
        String[] parts = data.split(";", -1);
        for (int i = 0; i < Math.min(parts.length, SkillSystem.SKILL_COUNT); i++) {
            String[] pair = parts[i].split(",", -1);
            if (pair.length >= 1) lv5[i] = pair[0].trim();
            if (pair.length >= 2) lv10[i] = pair[1].trim();
        }
    }

    public String serializeStardrops() {
        StringBuilder sb = new StringBuilder();
        sb.append(stardropsConsumed).append('|');
        int i = 0;
        for (String m : grantedStardropMilestones) {
            if (i++ > 0) sb.append(',');
            sb.append(m);
        }
        return sb.toString();
    }

    public void deserializeStardrops(String data) {
        grantedStardropMilestones.clear();
        stardropsConsumed = 0;
        if (data == null || data.isBlank()) return;
        String[] parts = data.split("\\|", -1);
        try {
            if (parts.length >= 1 && !parts[0].isEmpty()) {
                stardropsConsumed = Math.max(0, Math.min(MAX_STARDROPS, Integer.parseInt(parts[0].trim())));
            }
            if (parts.length >= 2 && !parts[1].isBlank()) {
                for (String m : parts[1].split(",")) {
                    String s = m.trim();
                    if (!s.isEmpty()) grantedStardropMilestones.add(s);
                }
            }
        } catch (Exception ignored) {
        }
    }
}
