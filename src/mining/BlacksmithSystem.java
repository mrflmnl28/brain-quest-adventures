package mining;

import entity.Entity;
import entity.HeroClass;
import entity.Player;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import my2dgame.Gamepanel;
import objectclass.objAxe;
import objectclass.objCoal;
import objectclass.objCopperAxe;
import objectclass.objCopperBar;
import objectclass.objCopperHoe;
import objectclass.objCopperOre;
import objectclass.objCopperWateringCan;
import objectclass.objGeode;
import objectclass.objGoldBar;
import objectclass.objGoldOre;
import objectclass.objHeroGear;
import objectclass.objHoe;
import objectclass.objIronBar;
import objectclass.objIronOre;
import objectclass.objMineGem;
import objectclass.objPickaxe;
import objectclass.objUpgradedTool;
import objectclass.objWateringCan;
import systems.SkillSystem;

/**
 * Blacksmith Tool Upgrade & Geode Cracking service modeled on StardewValley.GameData.Tools.ToolUpgradeData
 * and ObjectGeodeDropData (REA ref: ev_af59bcc0...).
 */
public class BlacksmithSystem {
    public static final int GEODE_CRACK_COST = 25;

    public static final class UpgradeOffer {
        public final String family; // Pickaxe, Axe, Hoe, Watering Can
        public final String fromName;
        public final String toName;
        public final int toTier;
        public final String barName;
        public final int barQty;
        public final int goldCost;
        public final String iconKey;
        public final String benefit;

        public UpgradeOffer(String family, String fromName, String toName, int toTier,
                            String barName, int barQty, int goldCost, String iconKey, String benefit) {
            this.family = family;
            this.fromName = fromName;
            this.toName = toName;
            this.toTier = toTier;
            this.barName = barName;
            this.barQty = barQty;
            this.goldCost = goldCost;
            this.iconKey = iconKey;
            this.benefit = benefit;
        }
    }

    private final Gamepanel gp;

    public BlacksmithSystem(Gamepanel gp) {
        this.gp = gp;
    }

    /** Returns the next available upgrade offer for each of the 4 tool families the player carries. */
    public List<UpgradeOffer> getAvailableUpgrades(Player player) {
        List<UpgradeOffer> list = new ArrayList<>();
        addNextOfferForFamily(list, player, "Pickaxe",
                new String[]{objPickaxe.STARTER_PICKAXE, objPickaxe.COPPER_PICKAXE, objPickaxe.IRON_PICKAXE, objPickaxe.GOLD_PICKAXE},
                new String[]{"pickaxe_copper", "pickaxe_iron", "pickaxe_gold"},
                new String[]{"Breaks Dense Boulders & Iron Veins", "Breaks Volcanic Boulders & Gold Veins", "Max Mining Power (12 DMG)"});

        addNextOfferForFamily(list, player, "Axe",
                new String[]{objAxe.objName, objCopperAxe.objName, objUpgradedTool.IRON_AXE, objUpgradedTool.GOLD_AXE},
                new String[]{"copper_axe", "iron_axe", "gold_axe"},
                new String[]{"Clears 2x2 Hardwood Stumps", "Heavy Timber & Fast Chop (Tier 2)", "Master Forestry Axe (Tier 3)"});

        addNextOfferForFamily(list, player, "Hoe",
                new String[]{objHoe.objName, objCopperHoe.objName, objUpgradedTool.IRON_HOE, objUpgradedTool.GOLD_HOE},
                new String[]{"copper_hoe", "iron_hoe", "gold_hoe"},
                new String[]{"[R] Charged 1x3 Tilling", "[R] Charged 1x5 Tilling", "[R] Charged 3x3 Tilling"});

        addNextOfferForFamily(list, player, "Watering Can",
                new String[]{objWateringCan.objName, objCopperWateringCan.objName, objUpgradedTool.IRON_WATERING_CAN, objUpgradedTool.GOLD_WATERING_CAN},
                new String[]{"copper_watering_can", "iron_watering_can", "gold_watering_can"},
                new String[]{"55 Water & [R] 1x3 AoE", "70 Water & [R] 1x5 AoE", "100 Water & [R] 3x3 AoE"});

        return list;
    }

    private void addNextOfferForFamily(List<UpgradeOffer> out, Player player, String family,
                                       String[] tierNames, String[] nextIcons, String[] benefits) {
        int currentTier = -1;
        for (int t = tierNames.length - 1; t >= 0; t--) {
            if (player.searchItemInInventory(tierNames[t]) != 999) {
                currentTier = t;
                break;
            }
        }
        if (currentTier < 0 || currentTier >= 3) return;
        int nextTier = currentTier + 1;
        String bar = nextTier == 1 ? objCopperBar.objName : (nextTier == 2 ? objIronBar.objName : objGoldBar.objName);
        int gold = nextTier == 1 ? 250 : (nextTier == 2 ? 600 : 1200);
        out.add(new UpgradeOffer(family, tierNames[currentTier], tierNames[nextTier], nextTier,
                bar, 5, gold, nextIcons[nextTier - 1], benefits[nextTier - 1]));
    }

    public boolean canAffordUpgrade(Player player, UpgradeOffer offer) {
        if (player == null || offer == null) return false;
        return player.searchItemInInventory(offer.fromName) != 999
                && player.countItem(offer.barName) >= offer.barQty
                && player.coin >= offer.goldCost;
    }

    /** Upgrades the player's tool in-place, consuming exact 5 Bars + Gold coins permanently. */
    public boolean performUpgrade(Player player, UpgradeOffer offer) {
        if (player == null || offer == null) return false;
        int toolIdx = player.searchItemInInventory(offer.fromName);
        if (toolIdx == 999) {
            gp.ui.addMessage("Carry your " + offer.fromName + " to upgrade it.", new Color(255, 186, 108));
            return false;
        }
        if (player.countItem(offer.barName) < offer.barQty) {
            gp.ui.addMessage("Need " + offer.barQty + " " + offer.barName + " to forge " + offer.toName + ".",
                    new Color(255, 168, 108));
            return false;
        }
        if (player.coin < offer.goldCost) {
            gp.ui.addMessage("Need " + offer.goldCost + "g to forge " + offer.toName + ".",
                    new Color(255, 168, 108));
            return false;
        }

        Entity upgraded = gp.eGenerator.getObject(offer.toName);
        if (upgraded == null) return false;

        Entity oldTool = player.inventory.get(toolIdx);
        player.coin -= offer.goldCost;
        player.consumeItem(offer.barName, offer.barQty);

        // Re-locate oldTool index after bar consumption (which may shift indices)
        int newIdx = player.inventory.indexOf(oldTool);
        if (newIdx >= 0) {
            player.inventory.set(newIdx, upgraded);
        } else {
            player.inventory.add(upgraded);
        }
        if (player.currentWeapon == oldTool) {
            player.currentWeapon = upgraded;
            player.attack = player.getAttack();
        }
        player.gainSkillXp(SkillSystem.MINING, 20);
        player.fieldJournal.recordToolUpgraded();
        gp.playSE(14);
        gp.ui.addMessage("Forged " + offer.toName + "! (Tier " + offer.toTier + ")", new Color(255, 224, 86));
        return true;
    }

    /** Cracks 1 River Geode for 25g, awarding deterministic mineral/ore/artifact loot. */
    public Entity crackGeode(Player player) {
        if (player == null) return null;
        if (player.countItem(objGeode.objName) < 1) {
            gp.ui.addMessage("Bring a River Geode from mines or fishing treasure to crack!", new Color(255, 186, 108));
            return null;
        }
        if (player.coin < GEODE_CRACK_COST) {
            gp.ui.addMessage("Need " + GEODE_CRACK_COST + "g to crack a Geode.", new Color(255, 168, 108));
            return null;
        }
        if (player.inventory.size() >= player.maxinventorySize && player.countItem(objGeode.objName) > 1) {
            gp.ui.addMessage("Backpack full! Free a slot before cracking a Geode.", new Color(255, 168, 108));
            return null;
        }

        gp.mine.geodeCrackSeedCounter++;
        long seed = gp.dayNumber * 97L + gp.mine.geodeCrackSeedCounter * 313L;
        Entity reward = rollGeodeDrop(seed);
        if (reward == null) return null;

        player.coin -= GEODE_CRACK_COST;
        player.consumeItem(objGeode.objName, 1);
        player.canObtainItem(reward);
        gp.mine.geodesCracked++;
        player.gainSkillXp(SkillSystem.MINING, 10);
        player.fieldJournal.recordGeodeCracked();
        gp.playSE(14);
        String qty = (reward.stackable && reward.amount > 1) ? " x" + reward.amount : "";
        gp.ui.addMessage("Cracked Geode -> " + reward.name + qty + "!", new Color(138, 232, 255));
        return reward;
    }

    public static final class HeroGearOffer {
        public final HeroClass hero;
        public final objHeroGear.Slot slot;
        public final String slotLabel;
        public final String fromName;
        public final String toName;
        public final int toTier;
        public final int maxTier;
        public final String layerId;
        public final String barName;
        public final int barQty;
        public final int goldCost;
        public final String statSummary;

        public HeroGearOffer(HeroClass hero, objHeroGear.Slot slot, String slotLabel,
                             String fromName, String toName, int toTier, int maxTier,
                             String layerId, String barName, int barQty, int goldCost, String statSummary) {
            this.hero = hero;
            this.slot = slot;
            this.slotLabel = slotLabel;
            this.fromName = fromName;
            this.toName = toName;
            this.toTier = toTier;
            this.maxTier = maxTier;
            this.layerId = layerId;
            this.barName = barName;
            this.barQty = barQty;
            this.goldCost = goldCost;
            this.statSummary = statSummary;
        }
    }

    private static final String[] FIGHTER_SHIELD_PROGRESSION = {
            "shield", "Iron Kite Shield", "Sovereign Aegis"
    };

    private static final String[] RANGER_QUIVER_PROGRESSION = {
            "shield", "Ember Quiver", "Valkyrie Quiver", "Royal Warquiver"
    };

    private static final String[] SCHOLAR_GRIMOIRE_PROGRESSION = {
            "shield", "Frost Codex", "Ember Grimoire", "Astral Lexicon"
    };

    private static final String[] WANDERER_CLOAK_PROGRESSION = {
            "shield", "Nightblade Mantle", "Phantom Cape", "Eclipse Cloak"
    };

    /** Returns the next forgeable Weapon, Armor, Headgear (and Fighter Shield / Ranger Quiver / Scholar Grimoire / Wanderer Cloak) tier. */
    public List<HeroGearOffer> getAvailableHeroGearOffers(Player player) {
        List<HeroGearOffer> out = new ArrayList<>();
        if (player == null) return out;
        HeroClass hero = player.heroClass != null ? player.heroClass : HeroClass.FIGHTER;
        addHeroGearOffer(out, player, hero, objHeroGear.Slot.WEAPON, "Weapon", hero.weaponProgression);
        addHeroGearOffer(out, player, hero, objHeroGear.Slot.ARMOR, "Armor", hero.armorProgression);
        addHeroGearOffer(out, player, hero, objHeroGear.Slot.HEADGEAR, "Headgear", hero.headProgression);
        if (hero == HeroClass.FIGHTER) {
            addHeroGearOffer(out, player, hero, objHeroGear.Slot.SHIELD, "Shield", FIGHTER_SHIELD_PROGRESSION);
        } else if (hero == HeroClass.RANGER) {
            addHeroGearOffer(out, player, hero, objHeroGear.Slot.SHIELD, "Quiver", RANGER_QUIVER_PROGRESSION);
        } else if (hero == HeroClass.SCHOLAR) {
            addHeroGearOffer(out, player, hero, objHeroGear.Slot.SHIELD, "Grimoire", SCHOLAR_GRIMOIRE_PROGRESSION);
        } else if (hero == HeroClass.WANDERER) {
            addHeroGearOffer(out, player, hero, objHeroGear.Slot.SHIELD, "Cloak", WANDERER_CLOAK_PROGRESSION);
        }
        return out;
    }

    private void addHeroGearOffer(List<HeroGearOffer> out, Player player, HeroClass hero,
                                  objHeroGear.Slot slot, String slotLabel, String[] progression) {
        int currentIdx = 0;
        for (int i = progression.length - 1; i >= 0; i--) {
            String name = progression[i];
            boolean owned = player.searchItemInInventory(name) != 999
                    || (player.currentWeapon != null && name.equals(player.currentWeapon.name))
                    || (player.currentArmor != null && name.equals(player.currentArmor.name))
                    || (player.currentHeadgear != null && name.equals(player.currentHeadgear.name))
                    || (player.currentShield != null && name.equals(player.currentShield.name));
            if (owned) {
                currentIdx = i;
                break;
            }
        }
        if (currentIdx >= progression.length - 1) return;

        int nextIdx = currentIdx + 1;
        String fromName = progression[currentIdx];
        String toName = progression[nextIdx];
        objHeroGear.GearSpec spec = objHeroGear.specForName(toName);
        if (spec == null) return;

        // Normalize cost progression nicely across both 5-tier (Fighter) and 6-7-tier heroes
        int totalSteps = progression.length - 1; // 4..6
        double progress = nextIdx / (double) Math.max(1, totalSteps);
        String barName;
        int barQty;
        int goldCost;
        if (progress <= 0.36) {
            barName = objCopperBar.objName;
            barQty = (nextIdx == 1) ? 2 : 4;
            goldCost = (nextIdx == 1) ? 120 : 240;
        } else if (progress <= 0.72) {
            barName = objIronBar.objName;
            barQty = (progress <= 0.55) ? 3 : 5;
            goldCost = (progress <= 0.55) ? 380 : 560;
        } else {
            barName = objGoldBar.objName;
            barQty = (nextIdx == progression.length - 1) ? 6 : 4;
            goldCost = (nextIdx == progression.length - 1) ? 1100 : 820;
        }

        String statSummary = (slot == objHeroGear.Slot.WEAPON)
                ? ("ATK " + spec.statValue + "  •  " + spec.flavor)
                : ("DEF +" + spec.statValue + "  •  " + spec.flavor);
        out.add(new HeroGearOffer(hero, slot, slotLabel, fromName, toName,
                nextIdx + 1, progression.length, spec.layerId, barName, barQty, goldCost, statSummary));
    }

    public boolean canAffordHeroGear(Player player, HeroGearOffer offer) {
        if (player == null || offer == null) return false;
        return player.countItem(offer.barName) >= offer.barQty && player.coin >= offer.goldCost;
    }

    /** Forges the next hero equipment tier, consumes Bars + Coins, equips it live, and refreshes 4-layer sprites. */
    public boolean forgeHeroGear(Player player, HeroGearOffer offer) {
        if (player == null || offer == null) return false;
        if (player.countItem(offer.barName) < offer.barQty) {
            gp.ui.addMessage("Need " + offer.barQty + " " + offer.barName + " to forge " + offer.toName + ".",
                    new Color(255, 168, 108));
            return false;
        }
        if (player.coin < offer.goldCost) {
            gp.ui.addMessage("Need " + offer.goldCost + "g to forge " + offer.toName + ".",
                    new Color(255, 168, 108));
            return false;
        }

        Entity forged = objHeroGear.forName(gp, offer.toName);
        if (forged == null) return false;

        int existingPrevIdx = player.searchItemInInventory(offer.fromName);
        boolean freesBarSlot = player.countItem(offer.barName) == offer.barQty;
        if (existingPrevIdx == 999 && !freesBarSlot && player.inventory.size() >= player.maxinventorySize) {
            gp.ui.addMessage("Backpack is full! Free a slot to forge " + offer.toName + ".",
                    new Color(255, 168, 108));
            return false;
        }

        Entity oldRef = existingPrevIdx != 999 ? player.inventory.get(existingPrevIdx) : null;
        player.coin -= offer.goldCost;
        player.consumeItem(offer.barName, offer.barQty);

        if (offer.slot == objHeroGear.Slot.WEAPON) {
            int newIdx = oldRef != null ? player.inventory.indexOf(oldRef) : -1;
            if (newIdx >= 0) {
                player.inventory.set(newIdx, forged);
            } else if (player.inventory.size() < player.maxinventorySize) {
                player.inventory.add(forged);
            }
            player.currentWeapon = forged;
            player.attack = player.getAttack();
        } else if (offer.slot == objHeroGear.Slot.ARMOR) {
            int newIdx = oldRef != null ? player.inventory.indexOf(oldRef) : -1;
            if (newIdx >= 0) {
                player.inventory.set(newIdx, forged);
            } else if (player.inventory.size() < player.maxinventorySize) {
                player.inventory.add(forged);
            }
            player.currentArmor = forged;
            player.defense = player.getDefense();
        } else if (offer.slot == objHeroGear.Slot.SHIELD) {
            int newIdx = oldRef != null ? player.inventory.indexOf(oldRef) : -1;
            if (newIdx >= 0) {
                player.inventory.set(newIdx, forged);
            } else if (player.inventory.size() < player.maxinventorySize) {
                player.inventory.add(forged);
            }
            player.currentShield = forged;
            player.defense = player.getDefense();
        } else {
            int newIdx = oldRef != null ? player.inventory.indexOf(oldRef) : -1;
            if (newIdx >= 0) {
                player.inventory.set(newIdx, forged);
            } else if (player.inventory.size() < player.maxinventorySize) {
                player.inventory.add(forged);
            }
            player.currentHeadgear = forged;
            player.defense = player.getDefense();
        }

        player.refreshHeroSprites();
        player.gainSkillXp(SkillSystem.MINING, 15);
        gp.playSE(14);
        gp.ui.addMessage("Forged & Equipped " + offer.toName + "! (T" + offer.toTier + ")",
                new Color(255, 224, 96));
        return true;
    }

    private Entity rollGeodeDrop(long seed) {
        int roll = (int) Math.floorMod(seed, 9);
        Entity e;
        switch (roll) {
            case 0: e = new objCopperOre(gp); e.amount = 4; return e;
            case 1: e = new objIronOre(gp); e.amount = 3; return e;
            case 2: e = new objGoldOre(gp); e.amount = 2; return e;
            case 3: e = new objCoal(gp); e.amount = 3; return e;
            case 4: return objMineGem.forName(gp, objMineGem.QUARTZ);
            case 5: return objMineGem.forName(gp, objMineGem.AMETHYST);
            case 6: return objMineGem.forName(gp, objMineGem.FROST_CRYSTAL);
            case 7: return objMineGem.forName(gp, objMineGem.RUBY);
            default: return objMineGem.forName(gp, objMineGem.ANCIENT_RELIC);
        }
    }
}
