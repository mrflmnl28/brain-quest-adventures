import entity.Entity;
import my2dgame.Gamepanel;
import objectclass.objAxe;
import objectclass.objClayShard;
import objectclass.objCopperAxe;
import objectclass.objFieldSnack;
import objectclass.objHardwood;
import objectclass.objHoe;
import objectclass.objLooseStone;
import objectclass.objRedPotion;
import objectclass.objSap;
import objectclass.objTimber;
import objectclass.objTreeSeed;
import objectclass.objWildBerry;
import objectclass.objheart;
import objectclass.objkey;
import systems.SkillSystem;
import world.DigSpotNode;
import world.ForageNode;
import world.ResourceClumpNode;
import world.TreeNode;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Arrays;

/**
 * Phase 2 deterministic headless replay suite (Stardew-grounded gathering, energy,
 * multi-stage trees, tool-tier heavy clumps, foraging/dig spots, 5-skill leveling,
 * full-backpack item preservation, and Derby persistence).
 */
public class GatheringReplayTest {
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        boolean runDerby = Arrays.asList(args).contains("--derby");

        testStaminaAndExhaustionPassOut();
        testHotbarSelectionAndSwordZeroEnergy();
        testMultiStageTreeShakeTrunkStumpAndGrowth();
        testResourceClumpToolTierGate();
        testForageDigSpotAndStarterCraft();
        testFullBackpackPreservesGroundAndForageItems();
        testSaveLoadHeartFactoryFix();

        if (runDerby) {
            testPhase2DerbyPersistence();
        }

        System.out.println("PASS gathering-replay checks=" + checks + " derby=" + runDerby);
        System.exit(0);
    }

    private static Gamepanel createHeadlessGame(int mapId) {
        Gamepanel gp = new Gamepanel();
        gp.ui.chosen = "FIGHTER";
        gp.player.setClass();
        gp.setupgame();
        gp.gameState = gp.playState;
        gp.currentMap = mapId;
        gp.currentArea = gp.outside;
        gp.drawToTempScreen();
        return gp;
    }

    private static void stepTicks(Gamepanel gp, int ticks) {
        for (int i = 0; i < ticks; i++) {
            gp.update();
        }
    }

    private static void completeSwing(Gamepanel gp) {
        gp.player.attackCooldown = 0;
        gp.player.startAttack();
        stepTicks(gp, 24);
    }

    private static void testStaminaAndExhaustionPassOut() {
        Gamepanel gp = createHeadlessGame(0);
        int tile = gp.PlayerTileSize;
        gp.player.worldx = 28 * tile;
        gp.player.worldy = 30 * tile;

        // Equip Starter Axe (slot 1 in starter inventory)
        gp.player.selectHotbarSlot(1);
        expect(gp.player.currentWeapon instanceof objAxe, "hotbar slot 1 equips Woodcutter's Axe");

        int staminaStart = gp.player.stamina;
        expect(staminaStart == 100, "player starts with 100 stamina");

        completeSwing(gp);
        expect(gp.player.stamina == 98, "axe swing spends 2 stamina at Foraging Lv 0, got " + gp.player.stamina);

        // Drain stamina to exhaustion warning threshold (<= 15)
        gp.player.stamina = 16;
        gp.player.exhausted = false;
        gp.player.spendStamina(2, SkillSystem.FORAGING);
        expect(gp.player.stamina == 14 && gp.player.exhausted,
                "dropping <= 15 sets exhausted warning state");

        // Eating a Wild Berry restores stamina and clears exhausted
        objWildBerry berry = new objWildBerry(gp);
        gp.player.life = Math.max(1, gp.player.maxLife - 2);
        berry.use(gp.player);
        expect(gp.player.stamina == 39 && !gp.player.exhausted,
                "eating Wild Berry restores +25 stamina and clears exhaustion");

        // Hitting 0 stamina triggers pass-out day rollover with half stamina
        int dayBefore = gp.dayNumber;
        gp.player.stamina = 2;
        gp.player.spendStamina(2, SkillSystem.FORAGING);
        expect(gp.dayNumber == dayBefore + 1, "reaching 0 stamina advances dayNumber");
        expect(gp.player.passOutCount == 1, "pass-out increments passOutCount");
        expect(gp.player.stamina == gp.player.maxStamina / 2,
                "waking from pass-out restores half maxStamina (" + gp.player.stamina + ")");
    }

    private static void testHotbarSelectionAndSwordZeroEnergy() {
        Gamepanel gp = createHeadlessGame(0);
        gp.player.selectHotbarSlot(0);
        int staminaBefore = gp.player.stamina;
        completeSwing(gp);
        expect(gp.player.stamina == staminaBefore, "melee sword swing spends 0 stamina");

        gp.player.cycleHotbar(1);
        expect(gp.player.hotbarIndex == 1 && gp.player.currentWeapon instanceof objAxe,
                "cycleHotbar(+1) moves to slot 1 (Axe)");
        gp.player.cycleHotbar(1);
        expect(gp.player.hotbarIndex == 2 && gp.player.currentWeapon instanceof objHoe,
                "cycleHotbar(+1) moves to slot 2 (Starter Hoe)");
    }

    private static void testMultiStageTreeShakeTrunkStumpAndGrowth() {
        Gamepanel gp = createHeadlessGame(0);
        int tile = gp.PlayerTileSize;

        TreeNode tree = new TreeNode(gp, "test_tree_mature", 0, 26, 28, TreeNode.STAGE_MATURE);
        TreeNode sapling = new TreeNode(gp, "test_tree_sapling", 0, 29, 28, TreeNode.STAGE_SPROUT);
        gp.worldNodes.addNodeDirect(tree);
        gp.worldNodes.addNodeDirect(sapling);

        // Position player one tile south facing up at the tree
        gp.player.worldx = 26 * tile;
        gp.player.worldy = 29 * tile;
        gp.player.direction = "up";

        // 1. Shake mature tree once -> drops Tree Seed + 2 Foraging XP; second shake does not duplicate
        int objsBeforeShake = countMapObjects(gp, 0, objTreeSeed.objName);
        int xpBefore = gp.player.skills.getXp(SkillSystem.FORAGING);
        expect(tree.onInteract(gp.player), "shaking mature tree succeeds");
        expect(countMapObjects(gp, 0, objTreeSeed.objName) == objsBeforeShake + 1,
                "shaking mature tree drops 1 Tree Seed");
        expect(gp.player.skills.getXp(SkillSystem.FORAGING) == xpBefore + 2,
                "shaking tree awards +2 Foraging XP");

        int xpAfterFirstShake = gp.player.skills.getXp(SkillSystem.FORAGING);
        tree.onInteract(gp.player);
        expect(countMapObjects(gp, 0, objTreeSeed.objName) == objsBeforeShake + 1
                        && gp.player.skills.getXp(SkillSystem.FORAGING) == xpAfterFirstShake,
                "second shake same day drops no duplicate seed or XP");

        // 2. Equip Starter Axe (2 dmg/swing) and chop trunk (10 HP -> 5 swings)
        gp.player.selectHotbarSlot(1);
        int timberGroundBefore = countMapObjects(gp, 0, objTimber.objName);
        int sapGroundBefore = countMapObjects(gp, 0, objSap.objName);

        for (int s = 0; s < 4; s++) {
            completeSwing(gp);
        }
        expect(tree.alive && !tree.stump && tree.health == 2,
                "4 starter-axe swings leave trunk at 2 HP before felling, got hp=" + tree.health);

        completeSwing(gp); // 5th swing fells trunk -> stump
        expect(tree.alive && tree.stump && tree.health == TreeNode.STUMP_MAX_HP,
                "5th swing fells trunk into stump with 4 HP");
        expect(countMapObjects(gp, 0, objTimber.objName) == timberGroundBefore + 4,
                "felling trunk drops 4 Timber");
        expect(countMapObjects(gp, 0, objSap.objName) == sapGroundBefore + 2,
                "felling trunk drops 2 Sap");
        expect(gp.player.fieldJournal.treesChopped == 1, "FieldJournal records 1 felled tree");

        // 3. Finish chopping the stump (4 HP -> 2 starter-axe swings)
        completeSwing(gp);
        expect(tree.alive && tree.stump && tree.health == 2, "1 swing leaves stump at 2 HP");
        completeSwing(gp);
        expect(!tree.alive && !tree.collision, "2nd stump swing clears stump and collision");
        expect(countMapObjects(gp, 0, objTimber.objName) == timberGroundBefore + 6,
                "clearing stump drops +2 Timber (6 total)");
        expect(gp.player.fieldJournal.stumpsCleared == 1, "FieldJournal records 1 cleared stump");

        // 4. Day rollover advances sapling growth stage
        int stageBefore = sapling.growthStage;
        gp.advanceDay(false);
        expect(sapling.growthStage == stageBefore + 1,
                "advanceDay grows sapling by +1 stage");
    }

    private static void testResourceClumpToolTierGate() {
        Gamepanel gp = createHeadlessGame(2);
        int tile = gp.PlayerTileSize;

        ResourceClumpNode stump = new ResourceClumpNode(
                gp, "test_clump_hw", 2, 24, 34, ResourceClumpNode.ClumpKind.HARDWOOD_STUMP);
        gp.worldNodes.addNodeDirect(stump);

        gp.player.worldx = 24 * tile;
        gp.player.worldy = 36 * tile;
        gp.player.direction = "up";

        // Starter Axe (Tier 0) must clank and deal 0 damage
        gp.player.selectHotbarSlot(1);
        int hpBefore = stump.health;
        completeSwing(gp);
        expect(stump.health == hpBefore && stump.alive,
                "Tier-0 Woodcutter's Axe deals 0 damage to Hardwood Stump");

        // Copper Axe (Tier 1) deals 6 dmg/swing -> clears 12 HP stump in 2 swings
        objCopperAxe copperAxe = new objCopperAxe(gp);
        gp.player.inventory.set(1, copperAxe);
        gp.player.selectHotbarSlot(1);
        int hwBefore = countMapObjects(gp, 2, objHardwood.objName);
        int xpBefore = gp.player.skills.getXp(SkillSystem.FORAGING);

        completeSwing(gp);
        expect(stump.alive && stump.health == 6, "Copper Axe swing 1 lowers Hardwood Stump to 6 HP");
        completeSwing(gp);
        expect(!stump.alive && !stump.collision, "Copper Axe swing 2 clears Hardwood Stump");
        expect(countMapObjects(gp, 2, objHardwood.objName) == hwBefore + 3,
                "clearing Hardwood Stump drops 3 Hardwood");
        expect(gp.player.skills.getXp(SkillSystem.FORAGING) == xpBefore + 25,
                "clearing Hardwood Stump awards +25 Foraging XP");
    }

    private static void testForageDigSpotAndStarterCraft() {
        Gamepanel gp = createHeadlessGame(0);
        int tile = gp.PlayerTileSize;

        ForageNode berryNode = new ForageNode(gp, "test_forage_1", 0, 27, 29, objWildBerry.objName);
        DigSpotNode digSpot = new DigSpotNode(gp, "test_dig_1", 0, 27, 28, objClayShard.objName);
        gp.worldNodes.addNodeDirect(berryNode);
        gp.worldNodes.addNodeDirect(digSpot);

        gp.player.worldx = 27 * tile;
        gp.player.worldy = 29 * tile;
        gp.player.direction = "up";

        int berriesBefore = gp.player.countItem(objWildBerry.objName);
        expect(berryNode.onInteract(gp.player) && !berryNode.alive, "interacting collects ForageNode");
        expect(gp.player.countItem(objWildBerry.objName) == berriesBefore + 1,
                "ForageNode adds Wild Berry to inventory");

        // Swing Starter Hoe (slot 2) at dig spot
        gp.player.selectHotbarSlot(2);
        int clayGroundBefore = countMapObjects(gp, 0, objClayShard.objName);
        completeSwing(gp);
        expect(!digSpot.alive, "Starter Hoe clears DigSpotNode");
        expect(countMapObjects(gp, 0, objClayShard.objName) == clayGroundBefore + 1,
                "DigSpotNode drops Clay Shard");
        expect(gp.player.fieldJournal.digSpotsDug == 1, "FieldJournal records 1 dig spot");

        // Overnight advance respawns wild forage and dig spot
        gp.advanceDay(false);
        expect(berryNode.alive && digSpot.alive, "advanceDay respawns daily forage and dig spots");

        // Craft starter Field Snack (1 Tree Seed + 1 Sap + 1 Timber)
        gp.player.canObtainItem(new objTreeSeed(gp));
        gp.player.canObtainItem(new objSap(gp));
        gp.player.canObtainItem(new objTimber(gp));
        expect(gp.player.craftFieldSnack(), "craftFieldSnack succeeds with required ingredients");
        expect(gp.player.countItem(objFieldSnack.objName) == 1, "player receives 1 Field Snack");
        expect(gp.player.countItem(objTreeSeed.objName) == 0
                        && gp.player.countItem(objSap.objName) == 0
                        && gp.player.countItem(objTimber.objName) == 0,
                "craftFieldSnack consumes exact ingredients");

        // Verify SkillSystem level-up curve (100 XP -> Lv 1)
        gp.player.skills.reset();
        int lvGained = gp.player.skills.gainXp(SkillSystem.FORAGING, 105);
        expect(lvGained == 1 && gp.player.skills.getLevel(SkillSystem.FORAGING) == 1,
                "105 Foraging XP promotes Foraging to Lv 1");
        expect(gp.player.skills.hasPendingLevelUps(), "level-up queues pending notification");
    }

    private static void testFullBackpackPreservesGroundAndForageItems() {
        Gamepanel gp = createHeadlessGame(0);
        int tile = gp.PlayerTileSize;

        // Fill all 20 inventory slots with non-stackable keys
        gp.player.inventory.clear();
        for (int i = 0; i < gp.player.maxinventorySize; i++) {
            gp.player.inventory.add(new objkey(gp));
        }
        expect(gp.player.inventory.size() == 20, "inventory filled to max 20 slots");

        // Place a stackable Red Potion on the ground and walk onto it
        int slot = findFreeObjSlot(gp, 0);
        objRedPotion groundPotion = new objRedPotion(gp);
        groundPotion.worldx = 28 * tile;
        groundPotion.worldy = 32 * tile;
        gp.obj[0][slot] = groundPotion;

        gp.player.worldx = 28 * tile;
        gp.player.worldy = 31 * tile;
        gp.keyH.downPressed = true;
        stepTicks(gp, 12);
        gp.keyH.downPressed = false;

        expect(gp.obj[0][slot] == groundPotion,
                "full backpack preserves ground Red Potion instead of deleting it");

        // Also verify ForageNode stays alive when backpack is full
        ForageNode fullTestBerry = new ForageNode(gp, "test_full_berry", 0, 28, 33, objWildBerry.objName);
        fullTestBerry.onInteract(gp.player);
        expect(fullTestBerry.alive, "full backpack preserves ForageNode on ground");

        // Free 1 slot -> now both can be picked up cleanly (after freeing 2 slots)
        gp.player.inventory.remove(gp.player.inventory.size() - 1);
        gp.player.pickobject(slot);
        expect(gp.obj[0][slot] == null && gp.player.countItem(objRedPotion.objName) == 1,
                "freeing 1 slot lets player recover preserved ground item");
    }

    private static void testSaveLoadHeartFactoryFix() {
        Gamepanel gp = createHeadlessGame(0);
        Entity h = gp.saveLoad.getObject("heart");
        expect(h instanceof objheart, "SaveLoad.getObject(\"heart\") returns objheart (not objdoor)");
    }

    private static void testPhase2DerbyPersistence() throws Exception {
        final String url = "jdbc:derby://localhost:1527/Player_account";
        final String user = "root";
        final String pass = "root";
        final String testId = "PHASE2_TEST_1";

        Gamepanel gp = createHeadlessGame(0);
        try (Connection c = DriverManager.getConnection(url, user, pass)) {
            cleanupUser(c, testId);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO USERS (PLAYERID, USERNAME, PASSWORD, USERCHARACTER) VALUES (?, 'P2USER', 'p2', 'FIGHTER')")) {
                ps.setString(1, testId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO PLAYER_STATS (PLAYER_ID, LEVEL, MAXLIFE, LIFE, STRENGTH, DEXTERITY, EXP, NEXTLVLEXP, COIN) "
                            + "VALUES (?, 1, 6, 6, 1, 1, 0, 5, 50)")) {
                ps.setString(1, testId);
                ps.executeUpdate();
            }

            gp.player.userid = testId;
            gp.player.stamina = 64;
            gp.player.maxStamina = 110;
            gp.dayNumber = 5;
            gp.player.skills.gainXp(SkillSystem.FORAGING, 145); // Lv 1, 145 XP
            gp.player.skills.gainXp(SkillSystem.COMBAT, 40);
            gp.player.fieldJournal.recordTreeChopped();
            gp.player.fieldJournal.recordForageGathered();
            gp.player.fieldJournal.recordClumpCleared();

            TreeNode m0Tree = (TreeNode) gp.worldNodes.findById("m0_tree_1");
            expect(gp.worldNodes.getNodesForMap(0).size() >= 10,
                    "all default map-0 world nodes placed on walkable tiles, got " + gp.worldNodes.getNodesForMap(0).size());
            expect(gp.worldNodes.getNodesForMap(2).size() >= 11,
                    "all default map-2 world nodes placed on walkable tiles, got " + gp.worldNodes.getNodesForMap(2).size());
            expect(m0Tree != null, "default m0_tree_1 exists on map 0");
            m0Tree.stump = true;
            m0Tree.health = 2;

            gp.player.inventory.clear();
            Entity timber = new objTimber(gp);
            timber.amount = 12;
            gp.player.inventory.add(timber);
            gp.player.inventory.add(new objCopperAxe(gp));

            gp.saveLoad.saveToDatabase(testId);
            gp.saveLoad.savePlayerItems(testId);

            // Reset everything in memory and reload from Derby
            gp.dayNumber = 1;
            gp.player.stamina = 100;
            gp.player.maxStamina = 100;
            gp.player.skills.reset();
            gp.player.fieldJournal.reset();
            gp.worldNodes.populateDefaults();
            gp.player.inventory.clear();

            gp.saveLoad.loadFromDatabase(testId);

            expect(gp.player.stamina == 64 && gp.player.maxStamina == 110 && gp.dayNumber == 5,
                    "Derby round-trip restores stamina/maxStamina/dayNumber");
            expect(gp.player.skills.getLevel(SkillSystem.FORAGING) == 1
                            && gp.player.skills.getXp(SkillSystem.FORAGING) == 145
                            && gp.player.skills.getXp(SkillSystem.COMBAT) == 40,
                    "Derby round-trip restores 5-skill levels and XP");
            expect(gp.player.fieldJournal.treesChopped == 1
                            && gp.player.fieldJournal.forageGathered == 1
                            && gp.player.fieldJournal.clumpsCleared == 1,
                    "Derby round-trip restores FieldJournal progress");

            TreeNode reloadedTree = (TreeNode) gp.worldNodes.findById("m0_tree_1");
            expect(reloadedTree != null && reloadedTree.stump && reloadedTree.health == 2,
                    "Derby round-trip restores chopped TreeNode stump state");
            expect(gp.player.countItem(objTimber.objName) == 12
                            && gp.player.countItem(objCopperAxe.objName) == 1,
                    "Derby round-trip restores stackable Timber x12 and Copper Axe");

            cleanupUser(c, testId);
        }
    }

    private static void cleanupUser(Connection c, String id) {
        String[][] targets = {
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
                // Table may not exist yet before first ensurePhase2Tables run
            }
        }
    }

    private static int findFreeObjSlot(Gamepanel gp, int map) {
        for (int i = 0; i < gp.obj[map].length; i++) {
            if (gp.obj[map][i] == null) return i;
        }
        return -1;
    }

    private static int countMapObjects(Gamepanel gp, int map, String itemName) {
        int total = 0;
        for (int i = 0; i < gp.obj[map].length; i++) {
            Entity e = gp.obj[map][i];
            if (e != null && itemName.equals(e.name)) {
                total += e.stackable ? Math.max(1, e.amount) : 1;
            }
        }
        return total;
    }

    private static void expect(boolean ok, String what) {
        checks++;
        if (!ok) {
            throw new AssertionError("FAIL: " + what);
        }
    }
}
