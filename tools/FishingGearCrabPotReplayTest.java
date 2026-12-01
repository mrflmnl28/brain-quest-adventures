import entity.Entity;
import fishing.BobberBar;
import fishing.FishDefinition;
import fishing.FishingSystem;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import javax.imageio.ImageIO;
import my2dgame.Gamepanel;
import objectclass.objBaitTackle;
import objectclass.objFishingRod;
import objectclass.objPlaceableItem;
import objectclass.objShellfish;
import systems.SkillSystem;
import world.CrabPotNode;
import world.WorldNode;

/**
 * Headless verification + Derby persistence + Live Visual Gate #2C for Pillar 4:
 * Fiberglass & Iridium Rods, Bait & Wild Bait, 4 Tackles (Trap/Cork/Spinner/Treasure Hunter)
 * with 20-use durability, Placeable Water Crab Pots (Ocean vs Freshwater shellfish),
 * and interactive Harbor Bait & Tackle Shop at South Pier m0_pier_shack (37, 38).
 */
public class FishingGearCrabPotReplayTest {
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        boolean withDerby = false;
        String shotsDir = null;
        for (int i = 0; i < args.length; i++) {
            if ("--derby".equals(args[i])) withDerby = true;
            if ("--shots".equals(args[i]) && i + 1 < args.length) shotsDir = args[++i];
        }

        testHarborShopAndRodUpgrades();
        testBaitTacklePhysicsAndDurability();
        testCrabPotsOceanAndFreshwater();

        if (withDerby) {
            testDerbyPersistenceRoundTrip();
        }
        if (shotsDir != null) {
            captureVisualGate2C(shotsDir);
        }
        System.out.println("FishingGearCrabPotReplayTest PASS (checks=" + checks + " derby=" + withDerby + ")");
    }

    private static void testHarborShopAndRodUpgrades() {
        Gamepanel gp = createHeadlessGame();
        gp.player.coin = 10000;

        // Interacting with existing South Pier Shack (37, 38) opens Tackle Shop!
        WorldNode shack = gp.worldNodes.findById("m0_pier_shack");
        expect(shack != null && shack.onInteract(gp.player), "Harbor Pier Shack interacts cleanly");
        expect(gp.gameState == gp.tackleShopState, "Pier Shack opens Harbor Bait & Tackle Shop");
        expect(gp.ui.getTackleShopOfferCount() == 9, "Tackle Shop exposes 9 fishing offers");
        expect(gp.crafting.getRecipesForTab(0).size() >= 28, "Crafting includes Bait, Wild Bait, 4 Tackles & Crab Pot");

        // Bamboo Rod cannot attach Bait or Tackle
        Entity bait = new objBaitTackle(gp, objBaitTackle.BAIT);
        bait.amount = 5;
        gp.player.canObtainItem(bait);
        expect(!gp.player.attachBait(gp.player.inventory.get(gp.player.searchItemInInventory(objBaitTackle.BAIT))),
                "Bamboo Rod rejects Bait attachment");

        // Buy Fiberglass Rod (1200g) -> Bait attaches, Tackle still rejected!
        expect(gp.ui.purchaseTackleShopOffer(0), "Purchase Fiberglass Rod succeeds");
        expect(gp.player.countItem(objFishingRod.FIBERGLASS_ROD) == 1, "Fiberglass Rod added to backpack");
        expect(gp.player.attachBait(gp.player.inventory.get(gp.player.searchItemInInventory(objBaitTackle.BAIT))),
                "Fiberglass Rod accepts Bait attachment");
        expect(objBaitTackle.BAIT.equals(gp.player.equippedBaitName) && gp.player.equippedBaitCount == 5,
                "Rigged 5 Bait onto Rod");

        expect(gp.ui.purchaseTackleShopOffer(5), "Purchase Cork Bobber succeeds");
        expect(!gp.player.attachTackle(gp.player.inventory.get(gp.player.searchItemInInventory(objBaitTackle.CORK_BOBBER))),
                "Fiberglass Rod rejects Tackle (requires Iridium Rod)");

        // Buy Iridium Rod (4000g) -> Tackle attaches with 20 uses!
        expect(gp.ui.purchaseTackleShopOffer(1), "Purchase Iridium Rod succeeds");
        expect(gp.player.attachTackle(gp.player.inventory.get(gp.player.searchItemInInventory(objBaitTackle.CORK_BOBBER))),
                "Iridium Rod accepts Cork Bobber");
        expect(objBaitTackle.CORK_BOBBER.equals(gp.player.equippedTackleName) && gp.player.tackleDurability == 20,
                "Cork Bobber rigged with 20 durability uses");
    }

    private static void testBaitTacklePhysicsAndDurability() {
        Gamepanel gp = createHeadlessGame();
        gp.player.canObtainItem(new objFishingRod(gp, 2)); // Iridium Rod
        int iridSlot = gp.player.searchItemInInventory(objFishingRod.IRIDIUM_ROD);
        gp.player.hotbarIndex = iridSlot;

        // Place hero on South Pier head facing south over deep ocean (col 39, row 44 -> water at 45..49)
        gp.player.worldx = 39 * gp.PlayerTileSize;
        gp.player.worldy = 44 * gp.PlayerTileSize;
        gp.player.direction = "down";

        // 1. Compare bite wait time: unbaited vs Bait vs Wild Bait + Spinner
        gp.fishing.castCounter = 10;
        gp.fishing.beginCharge();
        gp.fishing.castingPower = 1.0;
        expect(gp.fishing.releaseCast(), "Iridium Rod casts cleanly off South Pier");
        int waitPlain = gp.fishing.biteWaitTicks;
        gp.fishing.cancel();

        gp.player.equippedBaitName = objBaitTackle.BAIT;
        gp.player.equippedBaitCount = 5;
        gp.fishing.castCounter = 10;
        gp.fishing.beginCharge();
        gp.fishing.castingPower = 1.0;
        gp.fishing.releaseCast();
        int waitBaited = gp.fishing.biteWaitTicks;
        gp.fishing.cancel();
        expect(waitBaited < waitPlain, "Bait strictly reduces bite waiting time (" + waitBaited + " < " + waitPlain + ")");

        gp.player.equippedBaitName = objBaitTackle.WILD_BAIT;
        gp.player.equippedTackleName = objBaitTackle.SPINNER;
        gp.player.tackleDurability = 20;
        gp.fishing.castCounter = 10;
        gp.fishing.beginCharge();
        gp.fishing.castingPower = 1.0;
        gp.fishing.releaseCast();
        int waitWildSpinner = gp.fishing.biteWaitTicks;
        gp.fishing.cancel();
        expect(waitWildSpinner < waitBaited, "Wild Bait + Spinner further reduces bite wait (" + waitWildSpinner + " < " + waitBaited + ")");

        // 2. Cork Bobber adds +24px height to BobberBar
        FishDefinition tuna = FishDefinition.byId("azure_tuna");
        gp.player.equippedTackleName = "";
        gp.player.tackleDurability = 0;
        BobberBar plainBar = gp.fishing.hookFish(tuna, false);
        double plainH = plainBar.bobberBarHeight;
        gp.fishing.cancel();

        gp.player.equippedTackleName = objBaitTackle.CORK_BOBBER;
        gp.player.tackleDurability = 20;
        BobberBar corkBar = gp.fishing.hookFish(tuna, false);
        expect(Math.abs((corkBar.bobberBarHeight - plainH) - 24.0) < 0.01, "Cork Bobber adds exactly +24px bar height");
        gp.fishing.cancel();

        // 3. Trap Bobber slows catch drain by 33%
        BobberBar normalDrain = new BobberBar(tuna, 0, 3, false, 123L, 0.0, 1.0, false);
        BobberBar trapDrain = new BobberBar(tuna, 0, 3, false, 123L, 0.0, 0.67, false);
        normalDrain.fishPos = 5.0; // outside bar at bottom
        trapDrain.fishPos = 5.0;
        double startProg = normalDrain.distanceFromCatching;
        normalDrain.step(false);
        trapDrain.step(false);
        expect((startProg - trapDrain.distanceFromCatching) < (startProg - normalDrain.distanceFromCatching),
                "Trap Bobber drains catch progress slower than normal");

        // 4. Treasure Hunter pauses drain while overlapping Treasure Chest!
        BobberBar thBar = new BobberBar(tuna, 0, 3, true, 123L, 0.0, 1.0, true);
        thBar.bobberBarPos = thBar.treasurePos; // bar overlaps treasure
        thBar.fishPos = BobberBar.TRACK_HEIGHT - BobberBar.FISH_SIZE; // fish far from bar
        thBar.fishSpeed = 0;
        double progBefore = thBar.distanceFromCatching;
        thBar.step(false);
        expect(thBar.distanceFromCatching == progBefore && thBar.treasureCatchLevel > 0,
                "Treasure Hunter pauses fish escape drain while capturing Treasure Chest");

        // 5. Completing a catch consumes 1 Bait and 1 Tackle durability!
        gp.player.equippedBaitName = objBaitTackle.BAIT;
        gp.player.equippedBaitCount = 3;
        gp.player.equippedTackleName = objBaitTackle.TRAP_BOBBER;
        gp.player.tackleDurability = 2;
        BobberBar catchBar = gp.fishing.hookFish(tuna, false);
        catchBar.distanceFromCatching = 0.999;
        catchBar.fishPos = catchBar.bobberBarPos + 10.0;
        gp.fishing.update();
        expect(gp.player.equippedBaitCount == 2, "Catch consumes 1 equipped Bait");
        expect(gp.player.tackleDurability == 1, "Catch consumes 1 Tackle durability (2 -> 1)");
    }

    private static void testCrabPotsOceanAndFreshwater() {
        Gamepanel gp = createHeadlessGame();
        // Place Ocean Crab Pot at South Pier water (Map 0 pier deck ends at row 45 -> ocean at row 46!)
        gp.player.worldx = 38 * gp.PlayerTileSize;
        gp.player.worldy = 45 * gp.PlayerTileSize;
        gp.player.direction = "down";
        gp.player.canObtainItem(objPlaceableItem.forName(gp, objPlaceableItem.CRAB_POT));
        gp.player.hotbarIndex = gp.player.searchItemInInventory(objPlaceableItem.CRAB_POT);
        expect(gp.player.startAttack(false), "Places Crab Pot on adjacent South Pier ocean water");
        CrabPotNode oceanPot = (CrabPotNode) gp.placeables.getAt(0, 38, 46);
        expect(oceanPot != null && oceanPot.isOceanWater() && oceanPot.state == CrabPotNode.State.EMPTY,
                "Ocean Crab Pot placed in EMPTY state");

        // Bait Crab Pot with Bait
        Entity bait = new objBaitTackle(gp, objBaitTackle.BAIT);
        bait.amount = 4;
        gp.player.canObtainItem(bait);
        expect(oceanPot.onInteract(gp.player) && oceanPot.state == CrabPotNode.State.BAITED,
                "Interacting baits Crab Pot");

        // Advance day -> catches Ocean Shellfish (or Driftwood) and transitions to READY
        gp.dayNumber = 5;
        oceanPot.onNewDay();
        expect(oceanPot.state == CrabPotNode.State.READY && objShellfish.isShellfishName(oceanPot.caughtItemName),
                "Baited Ocean Crab Pot yields valid shellfish/driftwood at dawn (" + oceanPot.caughtItemName + ")");
        String caughtName = oceanPot.caughtItemName;
        int xpBefore = gp.player.skills.getXp(SkillSystem.FISHING);
        expect(oceanPot.onInteract(gp.player) && oceanPot.state == CrabPotNode.State.EMPTY,
                "Collecting Crab Pot resets state to EMPTY");
        expect(gp.player.countItem(caughtName) >= 1 && gp.player.skills.getXp(SkillSystem.FISHING) == xpBefore + 5,
                "Collecting Crab Pot grants item + 5 Fishing XP");
        expect("Fishing".equals(farming.ShippingSystem.classifyCategory(gp.eGenerator.getObject(objShellfish.LOBSTER))),
                "Shellfish ships under Fishing category");

        // Freshwater Crab Pot on Map 2 river (10, 44) catches Freshwater loot (Crayfish/Snail/Periwinkle/Driftwood)
        CrabPotNode riverPot = (CrabPotNode) gp.placeables.placeDirect(objPlaceableItem.KIND_CRAB_POT, 2, 10, 44);
        riverPot.state = CrabPotNode.State.BAITED;
        gp.dayNumber = 3;
        riverPot.onNewDay();
        expect(!riverPot.isOceanWater() && riverPot.state == CrabPotNode.State.READY
                && (objShellfish.CRAYFISH.equals(riverPot.caughtItemName)
                || objShellfish.SNAIL.equals(riverPot.caughtItemName)
                || objShellfish.PERIWINKLE.equals(riverPot.caughtItemName)
                || objShellfish.DRIFTWOOD.equals(riverPot.caughtItemName)),
                "Freshwater Crab Pot yields freshwater shellfish (" + riverPot.caughtItemName + ")");
    }

    private static void testDerbyPersistenceRoundTrip() throws Exception {
        String testId = "9804";
        try (Connection c = DriverManager.getConnection("jdbc:derby://localhost:1527/Player_account", "root", "root")) {
            cleanupUser(c, testId);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO USERS (PLAYERID, USERNAME, PASSWORD, USERCHARACTER) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, testId);
                ps.setString(2, "p4fish");
                ps.setString(3, "pw");
                ps.setString(4, "FIGHTER");
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO PLAYER_STATS (PLAYER_ID, LEVEL, MAXLIFE, LIFE, STRENGTH, DEXTERITY, EXP, NEXTLVLEXP, COIN) "
                            + "VALUES (?, 1, 6, 6, 1, 1, 0, 5, 2500)")) {
                ps.setString(1, testId);
                ps.executeUpdate();
            }

            Gamepanel gp = createHeadlessGame();
            gp.player.userid = testId;
            gp.player.canObtainItem(new objFishingRod(gp, 2));
            gp.player.canObtainItem(new objShellfish(gp, objShellfish.LOBSTER));
            gp.player.equippedBaitName = objBaitTackle.WILD_BAIT;
            gp.player.equippedBaitCount = 14;
            gp.player.equippedTackleName = objBaitTackle.TREASURE_HUNTER;
            gp.player.tackleDurability = 17;
            CrabPotNode pot = (CrabPotNode) gp.placeables.placeDirect(objPlaceableItem.KIND_CRAB_POT, 0, 38, 46);
            pot.state = CrabPotNode.State.READY;
            pot.caughtItemName = objShellfish.CRAB;
            gp.saveLoad.saveToDatabase(testId);
            gp.saveLoad.savePlayerItems(testId);

            Gamepanel gp2 = createHeadlessGame();
            gp2.player.userid = testId;
            gp2.saveLoad.loadFromDatabase(testId);
            expect(objBaitTackle.WILD_BAIT.equals(gp2.player.equippedBaitName) && gp2.player.equippedBaitCount == 14,
                    "Derby restores equipped Wild Bait x14");
            expect(objBaitTackle.TREASURE_HUNTER.equals(gp2.player.equippedTackleName) && gp2.player.tackleDurability == 17,
                    "Derby restores Treasure Hunter Tackle durability=17");
            expect(gp2.player.countItem(objFishingRod.IRIDIUM_ROD) == 1 && gp2.player.countItem(objShellfish.LOBSTER) == 1,
                    "Derby restores Iridium Rod & Lobster inventory items");
            CrabPotNode pot2 = (CrabPotNode) gp2.placeables.getAt(0, 38, 46);
            expect(pot2 != null && pot2.state == CrabPotNode.State.READY && objShellfish.CRAB.equals(pot2.caughtItemName),
                    "Derby restores placed READY Crab Pot with Crab");

            cleanupUser(c, testId);
        }
    }

    private static void captureVisualGate2C(String outDir) throws Exception {
        File dir = new File(outDir);
        dir.mkdirs();

        // 1. Live Harbor Bait & Tackle Shop Modal at South Pier m0_pier_shack (37, 38)
        Gamepanel gp1 = createHeadlessGame();
        gp1.player.coin = 5200;
        gp1.player.equippedBaitName = objBaitTackle.WILD_BAIT;
        gp1.player.equippedBaitCount = 12;
        gp1.player.equippedTackleName = objBaitTackle.CORK_BOBBER;
        gp1.player.tackleDurability = 18;
        gp1.player.worldx = 38 * gp1.PlayerTileSize;
        gp1.player.worldy = 39 * gp1.PlayerTileSize;
        gp1.player.direction = "up";
        gp1.player.adjustCameraForMapBoundaries();
        gp1.ui.openTackleShop();
        gp1.ui.tackleShopCursor = 1; // Iridium Rod highlighted
        gp1.drawToTempScreen();
        ImageIO.write(gp1.captureFrame(), "png", new File(dir, "live_p4_tackle_shop.png"));

        // 2. Live South Pier: 3 Crab Pots (Empty, Baited, Ready with Lobster bubble!) + Iridium Rod Reeling with Cork Bobber!
        Gamepanel gp2 = createHeadlessGame();
        gp2.player.canObtainItem(new objFishingRod(gp2, 2));
        gp2.player.hotbarIndex = gp2.player.searchItemInInventory(objFishingRod.IRIDIUM_ROD);
        gp2.player.equippedBaitName = objBaitTackle.WILD_BAIT;
        gp2.player.equippedBaitCount = 9;
        gp2.player.equippedTackleName = objBaitTackle.CORK_BOBBER;
        gp2.player.tackleDurability = 19;
        gp2.player.worldx = 39 * gp2.PlayerTileSize;
        gp2.player.worldy = 45 * gp2.PlayerTileSize;
        gp2.player.direction = "down";
        gp2.player.adjustCameraForMapBoundaries();

        CrabPotNode p1 = (CrabPotNode) gp2.placeables.placeDirect(objPlaceableItem.KIND_CRAB_POT, 0, 36, 46);
        p1.state = CrabPotNode.State.EMPTY;
        CrabPotNode p2 = (CrabPotNode) gp2.placeables.placeDirect(objPlaceableItem.KIND_CRAB_POT, 0, 37, 46);
        p2.state = CrabPotNode.State.BAITED;
        CrabPotNode p3 = (CrabPotNode) gp2.placeables.placeDirect(objPlaceableItem.KIND_CRAB_POT, 0, 38, 46);
        p3.state = CrabPotNode.State.READY;
        p3.caughtItemName = objShellfish.LOBSTER;

        gp2.fishing.bobberCol = 39;
        gp2.fishing.bobberRow = 48;
        gp2.fishing.clearWaterDistance = 5;
        gp2.fishing.hookFish(FishDefinition.byId("azure_tuna"), true);
        gp2.drawToTempScreen();
        ImageIO.write(gp2.captureFrame(), "png", new File(dir, "live_p4_pier_crabpots_bobber.png"));
    }

    private static Gamepanel createHeadlessGame() {
        Gamepanel gp = new Gamepanel();
        gp.setupgame();
        gp.gameState = gp.playState;
        gp.currentMap = 0;
        gp.player.worldx = 38 * gp.PlayerTileSize;
        gp.player.worldy = 39 * gp.PlayerTileSize;
        gp.player.adjustCameraForMapBoundaries();
        return gp;
    }

    private static void cleanupUser(Connection c, String id) {
        String[][] targets = {
                {"PLAYER_MASTERY_STATE", "PLAYER_ID"},
                {"PLAYER_RANCH_STATE", "PLAYER_ID"},
                {"PLAYER_GUILD_STATE", "PLAYER_ID"},
                {"PLAYER_EQUIPMENT", "PLAYER_ID"},
                {"PLAYER_RESTORATION", "PLAYER_ID"},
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
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM " + t[0] + " WHERE " + t[1] + " = ?")) {
                ps.setString(1, id);
                ps.executeUpdate();
            } catch (Exception ignored) {
            }
        }
    }

    private static void expect(boolean cond, String msg) {
        checks++;
        if (!cond) throw new AssertionError("FAILED: " + msg);
    }
}
