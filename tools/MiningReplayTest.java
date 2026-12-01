import entity.Entity;
import mining.BlacksmithSystem;
import mining.MineFloor;
import my2dgame.Gamepanel;
import objectclass.objCopperBar;
import objectclass.objGeode;
import objectclass.objGoldBar;
import objectclass.objIronBar;
import objectclass.objMineGear;
import objectclass.objPickaxe;
import objectclass.objUpgradedTool;
import systems.SkillSystem;
import world.BlacksmithAnvilNode;
import world.MineEntranceNode;
import world.ResourceClumpNode;

import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Arrays;
import java.util.List;

/**
 * Phase 6 deterministic headless replay suite:
 * - Seeded floor reproducibility across 3 strata (Copper Galleries 1-10, Frost Caverns 11-20, Ember Depths 21-30)
 * - Guaranteed Ladder Down spawn before/at final breakable rock
 * - 5-floor Mine Elevator unlocks (5, 10, 15, 20, 25, 30) & one-time Milestone Chests (10, 20, 30)
 * - Pickaxe tier gating on Dense & Volcanic Boulders (both Mine & overworld ResourceClumpNode)
 * - Blacksmith Tool Upgrades (Starter -> Copper -> Iron -> Gold, 5 Bars + Gold) & Gold Hoe 3x3 AoE
 * - Deterministic River Geode cracking
 * - Derby persistence round-trip for PLAYER_MINE_STATE & upgraded tools
 */
public class MiningReplayTest {
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        boolean runDerby = Arrays.asList(args).contains("--derby");

        testSeededFloorReproducibilityAndGuaranteedLadder();
        testPickaxeTierGatingMineAndOverworld();
        testElevatorUnlocksAndOneTimeMilestoneChests();
        testBlacksmithUpgradesGoldAoEAndGeodeCracking();

        if (runDerby) {
            testPhase6DerbyPersistence();
        }

        System.out.println("PASS mining-replay checks=" + checks + " derby=" + runDerby);
        System.exit(0);
    }

    private static Gamepanel createHeadlessGame() {
        Gamepanel gp = new Gamepanel();
        gp.ui.chosen = "FIGHTER";
        gp.player.setClass();
        gp.setupgame();
        gp.gameState = gp.playState;
        gp.currentMap = 0;
        gp.currentArea = gp.outside;
        gp.drawToTempScreen();
        return gp;
    }

    private static void addStack(Gamepanel gp, Entity item, int qty) {
        item.amount = qty;
        gp.player.canObtainItem(item);
    }

    private static void testSeededFloorReproducibilityAndGuaranteedLadder() {
        Gamepanel gp = createHeadlessGame();

        // 1. Seeded floor layouts are 100% reproducible across repeated generations
        MineFloor a1 = MineFloor.generate(3, 1L, false);
        MineFloor a2 = MineFloor.generate(3, 1L, false);
        MineFloor f14 = MineFloor.generate(14, 1L, false);
        MineFloor f25 = MineFloor.generate(25, 1L, false);
        expect(a1.layoutFingerprint().equals(a2.layoutFingerprint()),
                "seeded MineFloor(3, seed=1) layout is 100% reproducible");
        expect(a1.stratum == 0 && f14.stratum == 1 && f25.stratum == 2,
                "floors 3/14/25 map to Copper Galleries / Frost Caverns / Ember Depths");

        // 2. Overworld Mine Entrance enters Floor 1 cleanly
        MineEntranceNode entrance = (MineEntranceNode) gp.worldNodes.findById("m0_mine");
        expect(entrance != null, "Mine Shaft Entrance node exists on Map 0");
        entrance.onInteract(gp.player);
        expect(gp.gameState == gp.mineState && gp.mine.currentFloor != null && gp.mine.currentFloor.floorNumber == 1,
                "interacting with Mine Entrance enters Floor 1");
        gp.drawToTempScreen();

        // 3. Clearing breakable rocks guarantees Ladder Down spawns before or at the final breakable rock!
        Entity pick = new objPickaxe(gp, 1); // Copper Pickaxe breaks all Floor 1 rocks
        MineFloor fl1 = gp.mine.currentFloor;
        int rocksCleared = 0;
        for (MineFloor.MineRock rk : fl1.rocks) {
            if (fl1.ladderSpawned) break;
            if (rk.requiredPickaxeTier > pick.toolTier) continue;
            gp.player.stamina = gp.player.maxStamina; // keep rested while clearing floor
            while (rk.alive) {
                expect(gp.mine.strikeRock(gp.player, pick, rk), "Copper Pickaxe strikes Floor 1 rock");
            }
            rocksCleared++;
        }
        expect(fl1.ladderSpawned && fl1.ladderCol > 0 && fl1.ladderRow > 0,
                "Ladder Down guaranteed to spawn before/at final rock (spawned after " + rocksCleared + " rocks)");

        // Stand beside ladder and interact -> descends to Floor 2!
        gp.mine.playerX = fl1.ladderCol * 48.0;
        gp.mine.playerY = fl1.ladderRow * 48.0;
        expect(gp.mine.interact() && gp.mine.currentFloor.floorNumber == 2,
                "interacting at Ladder Down descends from Floor 1 to Floor 2");
    }

    private static void testPickaxeTierGatingMineAndOverworld() {
        Gamepanel gp = createHeadlessGame();

        // Starter Pickaxe is in starter hotbar slot 6
        gp.player.selectHotbarSlot(6);
        Entity starterPick = gp.player.getActiveHotbarItem();
        expect(starterPick instanceof objPickaxe && starterPick.toolTier == 0,
                "Starter Pickaxe (Tier 0) is equipped in starter hotbar slot 6");

        // 1. Mine Dense Boulder (Tier 1+) & Volcanic Boulder (Tier 2+) gating
        gp.mine.enterFloor(2);
        MineFloor.MineRock dense = new MineFloor.MineRock(8, 5, MineFloor.RockKind.DENSE_BOULDER, 1, 16);
        MineFloor.MineRock volcanic = new MineFloor.MineRock(9, 5, MineFloor.RockKind.VOLCANIC_BOULDER, 2, 24);
        gp.mine.currentFloor.rocks.add(dense);
        gp.mine.currentFloor.rocks.add(volcanic);

        expect(!gp.mine.strikeRock(gp.player, starterPick, dense) && dense.hp == dense.maxHp,
                "Starter Pickaxe (Tier 0) is blocked on Mine Dense Boulder (0 damage)");

        Entity copperPick = new objPickaxe(gp, 1);
        expect(gp.mine.strikeRock(gp.player, copperPick, dense) && dense.hp < dense.maxHp,
                "Copper Pickaxe (Tier 1) damages Mine Dense Boulder");
        expect(!gp.mine.strikeRock(gp.player, copperPick, volcanic) && volcanic.hp == volcanic.maxHp,
                "Copper Pickaxe (Tier 1) is blocked on Volcanic Boulder (needs Tier 2 Iron Pickaxe)");

        Entity ironPick = new objPickaxe(gp, 2);
        expect(gp.mine.strikeRock(gp.player, ironPick, volcanic) && volcanic.hp < volcanic.maxHp,
                "Iron Pickaxe (Tier 2) damages Volcanic Boulder");

        // 2. Overworld 2x2 Dense Island Boulder on Map 2 also gated by Copper Pickaxe (Tier 1+)
        gp.mine.exitMine();
        gp.currentMap = 2;
        ResourceClumpNode boulder = (ResourceClumpNode) gp.worldNodes.findById("m2_boulder_1");
        expect(boulder != null && boulder.alive, "Dense Island Boulder exists on Map 2");
        int hpBefore = boulder.health;
        boulder.onToolHit(gp.player, starterPick);
        expect(boulder.health == hpBefore, "Starter Pickaxe clanks on overworld Dense Boulder (0 damage)");
        boulder.onToolHit(gp.player, copperPick);
        expect(boulder.health < hpBefore, "Copper Pickaxe damages overworld Dense Boulder");
    }

    private static void testElevatorUnlocksAndOneTimeMilestoneChests() {
        Gamepanel gp = createHeadlessGame();
        expect(gp.mine.getUnlockedElevatorFloors().equals(Arrays.asList(1)),
                "fresh save only has Floor 1 unlocked on elevator");

        // Descend through milestones 5, 10, 20, 30
        gp.mine.enterFloor(5);
        expect(gp.mine.isElevatorFloorUnlocked(5) && !gp.mine.isElevatorFloorUnlocked(10),
                "reaching Floor 5 unlocks Elevator Stop 5 (and not 10)");

        gp.mine.enterFloor(10);
        expect(gp.mine.getUnlockedElevatorFloors().equals(Arrays.asList(1, 5, 10)),
                "reaching Floor 10 unlocks Elevator Stops [1, 5, 10]");
        expect(gp.mine.currentFloor.hasMilestoneChest && !gp.mine.currentFloor.milestoneChestOpened,
                "Floor 10 spawns unopened Milestone Chest");

        // Claim Floor 10 chest -> Steel Cutlass; re-entering Floor 10 cannot double-claim!
        expect(gp.mine.claimMilestoneChest(gp.player), "Floor 10 Milestone Chest claims cleanly");
        expect(gp.player.countItem(objMineGear.STEEL_CUTLASS) == 1, "Floor 10 Chest awards Steel Cutlass");
        expect(!gp.mine.claimMilestoneChest(gp.player), "Floor 10 Chest cannot be claimed twice");
        gp.mine.enterFloor(10);
        expect(gp.mine.currentFloor.milestoneChestOpened, "re-entering Floor 10 keeps Milestone Chest opened");

        // Claim Floor 20 (Frostguard Shield) & Floor 30 (Emberblade +2 Max HP)
        gp.mine.enterFloor(20);
        expect(gp.mine.claimMilestoneChest(gp.player)
                        && gp.player.countItem(objMineGear.FROSTGUARD_SHIELD) == 1,
                "Floor 20 Milestone Chest awards Frostguard Shield");

        int maxHpBefore = gp.player.maxLife;
        gp.mine.enterFloor(30);
        expect(gp.mine.claimMilestoneChest(gp.player)
                        && gp.player.countItem(objMineGear.EMBERBLADE) == 1
                        && gp.player.maxLife == maxHpBefore + 2,
                "Floor 30 Milestone Chest awards Emberblade and +2 Max HP");

        // Verify Elevator UI opens via Tab and renders cleanly
        gp.keyH.mineState(KeyEvent.VK_TAB);
        expect(gp.mine.elevatorMenuOpen, "[Tab] opens Mine Elevator overlay");
        gp.drawToTempScreen();
        gp.keyH.mineState(KeyEvent.VK_ESCAPE);
        expect(!gp.mine.elevatorMenuOpen, "[Esc] closes Elevator overlay");
    }

    private static void testBlacksmithUpgradesGoldAoEAndGeodeCracking() {
        Gamepanel gp = createHeadlessGame();
        BlacksmithAnvilNode anvil = (BlacksmithAnvilNode) gp.worldNodes.findById("m0_blacksmith");
        expect(anvil != null, "Blacksmith Forge node exists on Map 0");
        anvil.onInteract(gp.player);
        expect(gp.gameState == gp.blacksmithState, "interacting with Blacksmith opens blacksmithState");
        gp.drawToTempScreen();

        // Find Pickaxe upgrade offer (Starter -> Copper: 5 Copper Bars + 250g)
        List<BlacksmithSystem.UpgradeOffer> offers = gp.blacksmith.getAvailableUpgrades(gp.player);
        BlacksmithSystem.UpgradeOffer pickOffer = offers.stream()
                .filter(o -> "Pickaxe".equals(o.family)).findFirst().orElse(null);
        expect(pickOffer != null && objPickaxe.COPPER_PICKAXE.equals(pickOffer.toName),
                "Blacksmith offers Starter Pickaxe -> Copper Pickaxe");

        // Insufficient bars/coins blocks upgrade cleanly
        gp.player.coin = 250;
        addStack(gp, new objCopperBar(gp), 4); // need 5
        expect(!gp.blacksmith.performUpgrade(gp.player, pickOffer),
                "Blacksmith refuses upgrade with only 4 Copper Bars");
        expect(gp.player.coin == 250 && gp.player.countItem(objCopperBar.objName) == 4,
                "refused upgrade consumes 0 coins and 0 bars");

        // Add 5th Copper Bar -> upgrades Starter Pickaxe -> Copper Pickaxe in-place!
        addStack(gp, new objCopperBar(gp), 1);
        expect(gp.blacksmith.performUpgrade(gp.player, pickOffer),
                "Blacksmith upgrades Starter Pickaxe -> Copper Pickaxe for 5 Copper Bars + 250g");
        expect(gp.player.coin == 0 && gp.player.countItem(objCopperBar.objName) == 0,
                "Blacksmith consumes exact 5 Copper Bars and 250g");
        expect(gp.player.searchItemInInventory(objPickaxe.COPPER_PICKAXE) != 999
                        && gp.player.searchItemInInventory(objPickaxe.STARTER_PICKAXE) == 999,
                "Starter Pickaxe permanently replaced by Copper Pickaxe");

        // Upgrade Hoe all the way to Gold Hoe (Tier 3) and verify charged 3x3 AoE!
        gp.player.coin = 3000;
        addStack(gp, new objCopperBar(gp), 5);
        addStack(gp, new objIronBar(gp), 5);
        addStack(gp, new objGoldBar(gp), 5);
        for (int tier = 1; tier <= 3; tier++) {
            BlacksmithSystem.UpgradeOffer hoeOffer = gp.blacksmith.getAvailableUpgrades(gp.player).stream()
                    .filter(o -> "Hoe".equals(o.family)).findFirst().orElse(null);
            expect(hoeOffer != null && gp.blacksmith.performUpgrade(gp.player, hoeOffer),
                    "Blacksmith upgrades Hoe to tier " + tier);
        }
        int goldHoeIdx = gp.player.searchItemInInventory(objUpgradedTool.GOLD_HOE);
        expect(goldHoeIdx != 999, "Gold Hoe (Tier 3) forged permanently");
        Entity goldHoe = gp.player.inventory.get(goldHoeIdx);
        List<int[]> goldTargets = gp.farmManager.computeTargetTiles(gp.player, goldHoe.toolTier, true);
        expect(goldTargets.size() == 9, "charged Gold Hoe targets 3x3 (9 tiles)");

        // Geode cracking: switch to Geode tab, render, and crack 1 River Geode for 25g
        gp.keyH.blacksmithState(KeyEvent.VK_D);
        expect(gp.ui.blacksmithTab == 1, "[D] switches Blacksmith to Geodes tab");
        gp.drawToTempScreen();

        addStack(gp, new objGeode(gp), 1);
        int coinBeforeCrack = gp.player.coin;
        int xpBeforeCrack = gp.player.skills.getXp(SkillSystem.MINING);
        Entity drop = gp.blacksmith.crackGeode(gp.player);
        expect(drop != null, "cracking River Geode yields a mineral/ore/relic reward (" + (drop != null ? drop.name : "null") + ")");
        expect(gp.player.coin == coinBeforeCrack - BlacksmithSystem.GEODE_CRACK_COST,
                "cracking Geode consumes exact 25g");
        expect(gp.player.countItem(objGeode.objName) == 0, "cracking Geode consumes 1 River Geode");
        expect(gp.player.skills.getXp(SkillSystem.MINING) == xpBeforeCrack + 10,
                "cracking Geode awards +10 Mining XP");
    }

    private static void testPhase6DerbyPersistence() throws Exception {
        final String url = "jdbc:derby://localhost:1527/Player_account";
        final String user = "root";
        final String pass = "root";
        final String testId = "PHASE6_TEST_1";

        Gamepanel gp = createHeadlessGame();
        try (Connection c = DriverManager.getConnection(url, user, pass)) {
            cleanupUser(c, testId);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO USERS (PLAYERID, USERNAME, PASSWORD, USERCHARACTER) VALUES (?, 'P6USER', 'p6', 'FIGHTER')")) {
                ps.setString(1, testId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO PLAYER_STATS (PLAYER_ID, LEVEL, MAXLIFE, LIFE, STRENGTH, DEXTERITY, EXP, NEXTLVLEXP, COIN) "
                            + "VALUES (?, 1, 6, 6, 1, 1, 0, 5, 500)")) {
                ps.setString(1, testId);
                ps.executeUpdate();
            }

            gp.player.userid = testId;
            gp.mine.enterFloor(10);
            gp.mine.claimMilestoneChest(gp.player);
            gp.mine.enterFloor(15);
            gp.mine.rocksBroken = 24;
            gp.mine.laddersFound = 7;
            gp.mine.geodesCracked = 3;
            gp.player.inventory.set(6, new objPickaxe(gp, 2)); // Iron Pickaxe

            gp.saveLoad.saveToDatabase(testId);
            gp.saveLoad.savePlayerItems(testId);

            // Wipe and reload from Derby
            gp.mine.reset();
            gp.player.inventory.clear();
            gp.saveLoad.loadFromDatabase(testId);

            expect(gp.mine.highestFloorReached == 15
                            && gp.mine.getUnlockedElevatorFloors().equals(Arrays.asList(1, 5, 10, 15)),
                    "Derby round-trip restores Mine Elevator unlocks [1, 5, 10, 15]");
            expect(gp.mine.claimedMilestoneFloors.contains(10) && !gp.mine.claimedMilestoneFloors.contains(20),
                    "Derby round-trip restores claimed Milestone Chest floor 10");
            expect(gp.mine.rocksBroken == 24 && gp.mine.laddersFound == 7 && gp.mine.geodesCracked == 3,
                    "Derby round-trip restores mine stats");
            expect(gp.player.searchItemInInventory(objPickaxe.IRON_PICKAXE) != 999
                            && gp.player.searchItemInInventory(objMineGear.STEEL_CUTLASS) != 999,
                    "Derby round-trip restores upgraded Iron Pickaxe and Floor 10 Steel Cutlass");

            cleanupUser(c, testId);
        }
    }

    private static void cleanupUser(Connection c, String id) {
        String[][] targets = {
                {"PLAYER_MINE_STATE", "PLAYER_ID"},
                {"PLAYER_PLACEABLES", "PLAYER_ID"},
                {"PLAYER_FARM_STATE", "PLAYER_ID"},
                {"PLAYER_WORLD_STATE", "PLAYER_ID"},
                {"PLAYER_SKILLS", "PLAYER_ID"},
                {"PLAYER_ITEMS", "PLAYER_ID"},
                {"PLAYER_SAVE", "PLAYERID"},
                {"PLAYER_STATS", "PLAYER_ID"},
                {"USERS", "PLAYERID"}
        };
        for (String[] t : targets) {
            try (PreparedStatement ps = c.prepareStatement(
                    "DELETE FROM " + t[0] + " WHERE " + t[1] + " = ?")) {
                ps.setString(1, id);
                ps.executeUpdate();
            } catch (Exception ignored) {
            }
        }
    }

    private static void expect(boolean ok, String what) {
        checks++;
        if (!ok) {
            System.err.println("FAIL: " + what);
            System.exit(1);
        }
    }
}
