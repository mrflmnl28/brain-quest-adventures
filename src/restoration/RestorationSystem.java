package restoration;

import crafting.CraftingSystem;
import entity.Entity;
import entity.Player;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import my2dgame.Gamepanel;
import objectclass.objArtisanPreserve;
import objectclass.objCoal;
import objectclass.objCopperBar;
import objectclass.objDewberry;
import objectclass.objGoldenMelon;
import objectclass.objHardwood;
import objectclass.objIronBar;
import objectclass.objMineGem;
import objectclass.objSap;
import objectclass.objSunturnip;
import objectclass.objTicketCave;
import objectclass.objTicketCliff;
import objectclass.objTicketDesert;
import objectclass.objTicketForest;
import objectclass.objTicketWinter;
import objectclass.objTimber;
import objectclass.objWildBerry;
import systems.SkillSystem;

/**
 * 5-Wing Island Restoration Hall modeled on StardewValley.Locations.CommunityCenter
 * (REA ref: ev_8f9aa511... MakeMapModifications, completeBundle, areAllAreasComplete).
 */
public class RestorationSystem {
    public static final String WING_TIMBER = "timber_crafts";
    public static final String WING_PANTRY = "harvest_pantry";
    public static final String WING_ANGLER = "anglers_basin";
    public static final String WING_FOUNDRY = "foundry";
    public static final String WING_VAULT = "scholars_vault";

    private final Gamepanel gp;
    private final List<RestorationWing> wings = new ArrayList<>();
    public int lastPanDay = 0;
    public int upgradeApplyCount = 0; // Telemetry verifying one-time MakeMapModifications

    public RestorationSystem(Gamepanel gp) {
        this.gp = gp;
        reset();
    }

    public void reset() {
        wings.clear();
        lastPanDay = 0;
        upgradeApplyCount = 0;

        wings.add(new RestorationWing(
                WING_TIMBER, "Timber & Crafts Wing",
                "Broken Bridge Repaired",
                "Opens the Quarry & Mine Floor 5 shortcut immediately.",
                "Bridge Span Math: 10 Timber + 3 Hardwood = sturdy 4-beam quarry trestle.",
                SkillSystem.FORAGING, 40)
                .addItemSlot(objTimber.objName, 10)
                .addItemSlot(objHardwood.objName, 3)
                .addItemSlot(objWildBerry.objName, 2)
                .addItemSlot(objSap.objName, 5));

        wings.add(new RestorationWing(
                WING_PANTRY, "Harvest Pantry Wing",
                "Island Greenhouse Restored",
                "Enables all-season farming (grow any crop even in Winter!).",
                "Crop Planning: Sunturnip (4d) + Dewberry (6d, regrows 3d) + Preserve Jar (2x+50g).",
                SkillSystem.FARMING, 40)
                .addItemSlot(objSunturnip.objName, 2)
                .addItemSlot(objDewberry.objName, 2)
                .addItemSlot(objGoldenMelon.objName, 1)
                .addItemSlot(objArtisanPreserve.SUNTURNIP_PICKLES, 1));

        wings.add(new RestorationWing(
                WING_ANGLER, "Angler's Basin Wing",
                "Glittering Boulder Cleared",
                "Unlocks the Hidden Cove & daily Ore Panning at water tiles.",
                "Watershed Ecology: Town Pond, River & Rainy weather host distinct species.",
                SkillSystem.FISHING, 40)
                .addItemSlot("Sunfish Perch", 1)
                .addItemSlot("River Trout", 1)
                .addItemSlot("Rainwhisker Catfish", 1));

        wings.add(new RestorationWing(
                WING_FOUNDRY, "Foundry Wing",
                "Island Minecarts Repaired",
                "Unlocks instant Fast Travel between Hometown, Hub, Mine & Forest!",
                "Smelting Ratios: 5 Ore + 1 Coal = 1 Bar -> 2 Copper + 2 Iron Bars = 20 Ore + 4 Coal.",
                SkillSystem.MINING, 40)
                .addItemSlot(objCopperBar.objName, 2)
                .addItemSlot(objIronBar.objName, 2)
                .addItemSlot(objMineGem.QUARTZ, 1)
                .addItemSlot(objCoal.objName, 5));

        wings.add(new RestorationWing(
                WING_VAULT, "Scholar's Vault Wing",
                "Expedition Ferry Repaired",
                "Unlocks free passage to all outer dungeon islands (Forest, Winter, Cave, Cliff, Desert)!",
                "Cross-Skill Mastery: Combine Field Journal mastery, relics, and island treasury.",
                SkillSystem.COMBAT, 50)
                .addCoinSlot(500)
                .addItemSlot(objMineGem.ANCIENT_RELIC, 1)
                .addJournalSlot(2));
    }

    public List<RestorationWing> getWings() {
        return Collections.unmodifiableList(wings);
    }

    public RestorationWing getWing(String id) {
        for (RestorationWing w : wings) {
            if (w.id.equals(id)) return w;
        }
        return null;
    }

    public boolean isBridgeRepaired() { return isWingComplete(WING_TIMBER); }
    public boolean isGreenhouseRestored() { return isWingComplete(WING_PANTRY); }
    public boolean isBoulderCleared() { return isWingComplete(WING_ANGLER); }
    public boolean isMinecartsRepaired() { return isWingComplete(WING_FOUNDRY); }
    public boolean isFerryRepaired() { return isWingComplete(WING_VAULT); }

    public boolean isWingComplete(String wingId) {
        RestorationWing w = getWing(wingId);
        return w != null && w.completed;
    }

    public int getCompletedWingCount() {
        int c = 0;
        for (RestorationWing w : wings) {
            if (w.completed) c++;
        }
        return c;
    }

    public boolean areAllWingsComplete() {
        return getCompletedWingCount() == wings.size();
    }

    /** Checks whether the player currently meets the requirement for a specific bundle slot. */
    public boolean canDonateSlot(Player player, RestorationWing wing, int slotIndex) {
        if (player == null || wing == null || slotIndex < 0 || slotIndex >= wing.slots.size()) return false;
        RestorationWing.BundleSlot slot = wing.slots.get(slotIndex);
        if (slot.donated) return false;
        switch (slot.kind) {
            case ITEM:
                return CraftingSystem.countMatching(player, slot.itemName) >= slot.requiredQty;
            case COINS:
                return player.coin >= slot.requiredQty;
            case JOURNAL_MASTERED:
                return player.fieldJournal.getMasteredCount() >= slot.requiredQty;
            default:
                return false;
        }
    }

    /** Donates to one bundle slot; if this completes the wing, triggers its permanent upgrade once. */
    public boolean donateSlot(Player player, RestorationWing wing, int slotIndex) {
        if (!canDonateSlot(player, wing, slotIndex)) {
            if (wing != null && slotIndex >= 0 && slotIndex < wing.slots.size()) {
                RestorationWing.BundleSlot s = wing.slots.get(slotIndex);
                if (s.donated) {
                    gp.ui.addMessage("Already donated " + s.displayRequirement() + ".", new Color(210, 210, 220));
                } else {
                    gp.ui.addMessage("Need " + s.displayRequirement() + " to donate.", new Color(255, 186, 108));
                }
            }
            return false;
        }

        RestorationWing.BundleSlot slot = wing.slots.get(slotIndex);
        if (slot.kind == RestorationWing.SlotKind.ITEM) {
            CraftingSystem.consumeMatching(player, slot.itemName, slot.requiredQty);
        } else if (slot.kind == RestorationWing.SlotKind.COINS) {
            player.coin -= slot.requiredQty;
        }
        slot.donated = true;
        gp.playSE(14);
        gp.ui.addMessage("Donated " + slot.displayRequirement() + " to " + wing.displayName + "!",
                new Color(165, 250, 165));

        if (wing.allSlotsDonated() && !wing.completed) {
            wing.completed = true;
            applyWingUpgradeOnce(player, wing);
        }
        return true;
    }

    /** Applies the permanent island upgrade (`MakeMapModifications`) exactly once per completed wing. */
    private void applyWingUpgradeOnce(Player player, RestorationWing wing) {
        if (wing.rewardApplied) return;
        wing.rewardApplied = true;
        upgradeApplyCount++;

        player.gainSkillXp(wing.rewardSkill, wing.rewardXp);
        player.fieldJournal.recordWingRestored(getCompletedWingCount());

        switch (wing.id) {
            case WING_TIMBER:
                // Broken Bridge Repaired -> immediate Mine Floor 5 quarry shortcut
                if (gp.mine != null && gp.mine.highestFloorReached < 5) {
                    gp.mine.highestFloorReached = 5;
                }
                break;
            case WING_PANTRY:
                // Island Greenhouse Restored -> FarmManager allows all-season planting/growth
                break;
            case WING_ANGLER:
                // Glittering Boulder Cleared -> daily ore panning unlocked
                break;
            case WING_FOUNDRY:
                // Minecarts Repaired -> fast travel unlocked
                break;
            case WING_VAULT:
                // Expedition Ferry Repaired -> grant outer island passes if not already carried
                grantTicketIfMissing(player, new objTicketForest(gp));
                grantTicketIfMissing(player, new objTicketWinter(gp));
                grantTicketIfMissing(player, new objTicketCave(gp));
                grantTicketIfMissing(player, new objTicketCliff(gp));
                grantTicketIfMissing(player, new objTicketDesert(gp));
                break;
            default:
                break;
        }

        gp.ui.addMessage("WING RESTORED: " + wing.upgradeTitle + "!", new Color(255, 224, 86));
        if (areAllWingsComplete()) {
            gp.ui.addMessage("ISLAND RESTORATION COMPLETE! All 5 wings restored!", new Color(255, 236, 112));
        }
    }

    private void grantTicketIfMissing(Player player, Entity ticket) {
        if (ticket != null && player.searchItemInInventory(ticket.name) == 999) {
            player.canObtainItem(ticket);
        }
    }

    /** Minecart Fast Travel destinations unlocked once Foundry Wing is complete. */
    public boolean minecartFastTravel(Player player, int destinationIdx) {
        if (!isMinecartsRepaired()) {
            gp.ui.addMessage("Complete the Foundry Wing to repair the Island Minecarts!", new Color(255, 186, 108));
            return false;
        }
        int tile = gp.PlayerTileSize;
        switch (destinationIdx) {
            case 0: // Hometown Square
                gp.currentMap = 0;
                gp.currentArea = gp.outside;
                player.worldx = 26 * tile;
                player.worldy = 23 * tile;
                gp.gameState = gp.playState;
                gp.ui.addMessage("Minecart arrived at Hometown Square.", new Color(165, 240, 255));
                return true;
            case 1: // Extension Hub
                gp.currentMap = 2;
                gp.currentArea = gp.lobby;
                player.worldx = 24 * tile;
                player.worldy = 44 * tile;
                gp.gameState = gp.playState;
                gp.ui.addMessage("Minecart arrived at Extension Hub.", new Color(165, 240, 255));
                return true;
            case 2: // Deep Mine Elevator
                gp.mine.openMineEntrance();
                return true;
            case 3: // Forest Clearing
                gp.currentMap = 6;
                gp.currentArea = gp.outside;
                player.worldx = 46 * tile;
                player.worldy = 37 * tile;
                gp.gameState = gp.playState;
                gp.ui.addMessage("Minecart arrived at Forest Clearing.", new Color(165, 240, 255));
                return true;
            default:
                return false;
        }
    }

    /** Daily Ore Panning reward unlocked after clearing the Glittering Boulder (Angler's Basin). */
    public Entity panForOre(Player player) {
        if (!isBoulderCleared()) {
            gp.ui.addMessage("Complete the Angler's Basin Wing to clear the Glittering Boulder!",
                    new Color(255, 186, 108));
            return null;
        }
        if (lastPanDay == gp.dayNumber) {
            gp.ui.addMessage("Already panned the shimmering cove today. Come back tomorrow!",
                    new Color(210, 220, 230));
            return null;
        }
        lastPanDay = gp.dayNumber;
        Entity reward = (gp.dayNumber % 2 == 0)
                ? objMineGem.forName(gp, objMineGem.FROST_CRYSTAL)
                : new objectclass.objGoldOre(gp);
        if (reward != null) {
            reward.amount = reward.stackable ? 2 : 1;
            player.canObtainItem(reward);
            player.gainSkillXp(SkillSystem.MINING, 12);
            gp.ui.addMessage("Panned shimmering water: found " + reward.name + " x" + reward.amount + "!",
                    new Color(255, 224, 96));
        }
        return reward;
    }

    public String serialize() {
        StringBuilder sb = new StringBuilder();
        sb.append(lastPanDay);
        for (RestorationWing w : wings) {
            sb.append(';').append(w.id).append('|')
                    .append(w.completed ? '1' : '0').append('|')
                    .append(w.rewardApplied ? '1' : '0').append('|');
            for (int i = 0; i < w.slots.size(); i++) {
                sb.append(w.slots.get(i).donated ? '1' : '0');
            }
        }
        return sb.toString();
    }

    public void deserialize(String data) {
        reset();
        if (data == null || data.isBlank()) return;
        String[] parts = data.split(";");
        try {
            if (parts.length > 0 && !parts[0].isEmpty()) {
                lastPanDay = Integer.parseInt(parts[0].trim());
            }
        } catch (NumberFormatException ignored) {
        }
        for (int idx = 1; idx < parts.length; idx++) {
            String[] p = parts[idx].split("\\|");
            if (p.length < 4) continue;
            RestorationWing w = getWing(p[0].trim());
            if (w == null) continue;
            w.completed = "1".equals(p[1].trim());
            w.rewardApplied = "1".equals(p[2].trim());
            String bits = p[3].trim();
            for (int i = 0; i < Math.min(bits.length(), w.slots.size()); i++) {
                w.slots.get(i).donated = (bits.charAt(i) == '1');
            }
        }
    }
}
