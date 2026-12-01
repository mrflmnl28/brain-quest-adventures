import Questions.Question;
import entity.Entity;
import farming.HoeDirtPlot;
import fishing.FishDefinition;
import my2dgame.Gamepanel;
import objectclass.objArtisanPreserve;
import objectclass.objCoal;
import objectclass.objCopperBar;
import objectclass.objDewberry;
import objectclass.objFish;
import objectclass.objGoldenMelon;
import objectclass.objHardwood;
import objectclass.objIronBar;
import objectclass.objMineGem;
import objectclass.objSap;
import objectclass.objSunturnip;
import objectclass.objSunturnipSeeds;
import objectclass.objTicketForest;
import objectclass.objTimber;
import objectclass.objWildBerry;
import restoration.NoticeboardSystem;
import restoration.RestorationSystem;
import restoration.RestorationWing;
import systems.CalendarWeather;
import world.NoticeboardNode;
import world.RestorationHallNode;

import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Arrays;

/**
 * Phase 7 deterministic headless end-to-end replay suite:
 * - Partial & full Island Restoration Hall bundle donations across all 5 Wings
 * - Exact one-time permanent island upgrades (Broken Bridge -> Mine Floor 5, Greenhouse -> Winter Farming,
 *   Glittering Boulder -> Daily Ore Panning, Minecarts -> Fast Travel, Expedition Ferry -> Dungeon Tickets)
 * - Strictly Optional Town Noticeboard Weekly Special Orders & QnA Quiz Challenges (one-time bonus, zero penalty)
 * - Forest Gate typo fix verification ("Forest Dungeon!")
 * - Derby persistence round-trip for partial/full bundles & noticeboard claims without double-triggering upgrades
 */
public class RestorationLoopReplayTest {
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        boolean runDerby = Arrays.asList(args).contains("--derby");

        testPartialAndFullFiveWingRestorationAndUpgrades();
        testOptionalNoticeboardOrdersAndQuizBonuses();
        testForestGateTypoFixAndFerryAccess();

        if (runDerby) {
            testPhase7DerbyPersistenceAndNoDoubleReward();
        }

        System.out.println("PASS restoration-loop-replay checks=" + checks + " derby=" + runDerby);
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

    private static void testPartialAndFullFiveWingRestorationAndUpgrades() {
        Gamepanel gp = createHeadlessGame();
        RestorationHallNode hall = (RestorationHallNode) gp.worldNodes.findById("m0_restoration");
        expect(hall != null, "Island Restoration Hall node exists on Map 0");
        hall.onInteract(gp.player);
        expect(gp.gameState == gp.restorationState, "interacting with Restoration Hall opens restorationState");
        gp.drawToTempScreen();

        // 1. Timber & Crafts Wing -> Broken Bridge Repaired (Mine Floor 5 shortcut)
        RestorationWing timberWing = gp.restoration.getWing(RestorationSystem.WING_TIMBER);
        addStack(gp, new objTimber(gp), 10);
        addStack(gp, new objHardwood(gp), 3);
        addStack(gp, new objWildBerry(gp), 2);
        addStack(gp, new objSap(gp), 5);
        expect(gp.restoration.donateSlot(gp.player, timberWing, 0), "partial Timber slot donation succeeds");
        expect(!timberWing.completed && timberWing.donatedCount() == 1, "wing remains incomplete after 1/4 slots");
        expect(gp.restoration.donateSlot(gp.player, timberWing, 1)
                        && gp.restoration.donateSlot(gp.player, timberWing, 2)
                        && gp.restoration.donateSlot(gp.player, timberWing, 3),
                "remaining Timber & Crafts slots donate cleanly");
        expect(gp.restoration.isBridgeRepaired() && gp.mine.isElevatorFloorUnlocked(5),
                "Timber & Crafts Wing repairs Broken Bridge and unlocks Mine Floor 5 shortcut");
        expect(!gp.restoration.donateSlot(gp.player, timberWing, 0), "cannot re-donate completed slot");

        // 2. Harvest Pantry Wing -> Island Greenhouse Restored (all-season Winter farming!)
        gp.calendarWeather.season = CalendarWeather.WINTER;
        HoeDirtPlot winterPlot = new HoeDirtPlot(0, 21, 31);
        expect(!winterPlot.plant("sunturnip", CalendarWeather.WINTER, false),
                "without Greenhouse, Sunturnip cannot be planted in Winter");

        RestorationWing pantry = gp.restoration.getWing(RestorationSystem.WING_PANTRY);
        addStack(gp, new objSunturnip(gp, 1), 2); // accepts Silver quality!
        addStack(gp, new objDewberry(gp, 0), 2);
        addStack(gp, new objGoldenMelon(gp, 0), 1);
        addStack(gp, objArtisanPreserve.forName(gp, objArtisanPreserve.SUNTURNIP_PICKLES), 1);
        for (int i = 0; i < pantry.slots.size(); i++) {
            expect(gp.restoration.donateSlot(gp.player, pantry, i), "Pantry slot " + i + " donates");
        }
        expect(gp.restoration.isGreenhouseRestored(), "Harvest Pantry Wing restores Island Greenhouse");
        expect(winterPlot.plant("sunturnip", CalendarWeather.WINTER, true),
                "with Greenhouse restored, Sunturnip plants cleanly even in Winter");
        winterPlot.water();
        winterPlot.onNewDay(CalendarWeather.WINTER, false, 2, true);
        expect(!winterPlot.withered && winterPlot.daysGrown == 1,
                "with Greenhouse restored, Winter crops grow instead of withering");

        // 3. Angler's Basin Wing -> Clears Glittering Boulder (Daily Ore Panning)
        expect(gp.restoration.panForOre(gp.player) == null, "cannot pan before Glittering Boulder is cleared");
        RestorationWing angler = gp.restoration.getWing(RestorationSystem.WING_ANGLER);
        addStack(gp, new objFish(gp, FishDefinition.byId("sunfish_perch"), 0), 1);
        addStack(gp, new objFish(gp, FishDefinition.byId("river_trout"), 1), 1);
        addStack(gp, new objFish(gp, FishDefinition.byId("rain_catfish"), 2), 1);
        for (int i = 0; i < angler.slots.size(); i++) {
            expect(gp.restoration.donateSlot(gp.player, angler, i), "Angler slot " + i + " donates");
        }
        expect(gp.restoration.isBoulderCleared(), "Angler's Basin Wing clears Glittering Boulder");
        Entity panned = gp.restoration.panForOre(gp.player);
        expect(panned != null, "Ore Panning yields daily mineral/ore after boulder clears");
        expect(gp.restoration.panForOre(gp.player) == null, "Ore Panning is once per day");

        // 4. Foundry Wing -> Repairs Island Minecarts (Fast Travel!)
        expect(!gp.restoration.minecartFastTravel(gp.player, 1), "Minecarts refuse travel before Foundry Wing");
        RestorationWing foundry = gp.restoration.getWing(RestorationSystem.WING_FOUNDRY);
        addStack(gp, new objCopperBar(gp), 2);
        addStack(gp, new objIronBar(gp), 2);
        addStack(gp, objMineGem.forName(gp, objMineGem.QUARTZ), 1);
        addStack(gp, new objCoal(gp), 5);
        for (int i = 0; i < foundry.slots.size(); i++) {
            expect(gp.restoration.donateSlot(gp.player, foundry, i), "Foundry slot " + i + " donates");
        }
        expect(gp.restoration.isMinecartsRepaired(), "Foundry Wing repairs Island Minecarts");
        expect(gp.restoration.minecartFastTravel(gp.player, 1) && gp.currentMap == 2,
                "Minecart fast travel warps cleanly to Extension Hub (Map 2)");
        expect(gp.restoration.minecartFastTravel(gp.player, 3) && gp.currentMap == 6,
                "Minecart fast travel warps cleanly to Forest Clearing (Map 6)");

        // 5. Scholar's Vault Wing -> Repairs Expedition Ferry (requires 500g + Ancient Relic + 2 Mastered Journal Notes)
        RestorationWing vault = gp.restoration.getWing(RestorationSystem.WING_VAULT);
        gp.player.coin = 500;
        addStack(gp, objMineGem.forName(gp, objMineGem.ANCIENT_RELIC), 1);
        // Master 2 Field Journal entries (stamina + woodcutting)
        gp.player.fieldJournal.recordSnackCraftedOrEaten();
        gp.player.fieldJournal.recordTreeChopped();
        gp.player.fieldJournal.recordTreeChopped();
        expect(gp.player.fieldJournal.getMasteredCount() >= 2, "Field Journal tracks >= 2 mastered notes");

        for (int i = 0; i < vault.slots.size(); i++) {
            expect(gp.restoration.donateSlot(gp.player, vault, i), "Scholar's Vault slot " + i + " donates");
        }
        expect(gp.restoration.isFerryRepaired() && gp.restoration.areAllWingsComplete(),
                "Scholar's Vault completes all 5 wings and repairs Expedition Ferry");
        expect(gp.restoration.upgradeApplyCount == 5, "exact 5 one-time island upgrades applied");
        expect(gp.player.searchItemInInventory(objTicketForest.objName) != 999,
                "Expedition Ferry grants outer island Forest Ticket");
        gp.gameState = gp.restorationState;
        gp.drawToTempScreen();
    }

    private static void testOptionalNoticeboardOrdersAndQuizBonuses() {
        Gamepanel gp = createHeadlessGame();
        NoticeboardNode board = (NoticeboardNode) gp.worldNodes.findById("m0_noticeboard");
        expect(board != null, "Town Noticeboard node exists on Map 0");
        board.onInteract(gp.player);
        expect(gp.gameState == gp.noticeboardState, "interacting with Noticeboard opens noticeboardState");
        gp.drawToTempScreen();

        // 1. Weekly Special Order: Bridge Builder's Timber Order (8 Timber -> +150g & Quality Soil x3)
        NoticeboardSystem.SpecialOrder timberOrder = gp.noticeboard.getOrders().get(0);
        expect(!gp.noticeboard.completeOrder(gp.player, timberOrder),
                "Special Order refuses completion without required Timber");
        addStack(gp, new objTimber(gp), 8);
        int coinBefore = gp.player.coin;
        expect(gp.noticeboard.completeOrder(gp.player, timberOrder), "Special Order completes with 8 Timber");
        expect(gp.player.coin == coinBefore + timberOrder.rewardCoins
                        && gp.player.countItem(timberOrder.rewardItemName) == timberOrder.rewardItemQty,
                "Special Order awards exact bonus coins and items");
        // One-time guard: cannot claim same order twice
        addStack(gp, new objTimber(gp), 8);
        expect(!gp.noticeboard.completeOrder(gp.player, timberOrder),
                "completed Special Order cannot be claimed a second time");

        // 2. Optional Quiz Challenge (strictly optional, zero penalty on wrong answer, one-time bonus on right answer!)
        gp.keyH.noticeboardState(KeyEvent.VK_D);
        expect(gp.ui.noticeboardTab == 1, "[D] switches Noticeboard to Quiz Bonuses tab");
        gp.drawToTempScreen();

        NoticeboardSystem.QuizChallenge mathQuiz = gp.noticeboard.getQuizzes().get(3);
        Question q = gp.noticeboard.startQuiz(mathQuiz);
        expect(q != null && gp.noticeboard.activeQuestion == q, "starting optional Noticeboard quiz loads question");
        gp.drawToTempScreen();

        int hpBefore = gp.player.life;
        int wrongIdx = (q.correctAnswerIndex + 1) % q.choices.length;
        expect(!gp.noticeboard.submitQuizAnswer(gp.player, wrongIdx), "wrong quiz answer returns false");
        expect(gp.player.life == hpBefore && !gp.noticeboard.isQuizCompleted(mathQuiz.id),
                "wrong quiz answer deals 0 damage and allows retry");

        int coinBeforeQuiz = gp.player.coin;
        expect(gp.noticeboard.submitQuizAnswer(gp.player, q.correctAnswerIndex),
                "correct quiz answer claims one-time bonus");
        expect(gp.player.coin == coinBeforeQuiz + mathQuiz.rewardCoins
                        && gp.noticeboard.isQuizCompleted(mathQuiz.id),
                "optional quiz awards bonus coins and marks completed");
        expect(gp.noticeboard.startQuiz(mathQuiz) == null, "completed optional quiz cannot be re-farmed");
    }

    private static void testForestGateTypoFixAndFerryAccess() {
        Gamepanel gp = createHeadlessGame();
        // Verify EventHandler forest gate dialogue prints "Forest Dungeon!" instead of the legacy "Winter Dungeon!" typo
        gp.currentMap = 2;
        gp.player.worldx = 1 * gp.PlayerTileSize;
        gp.player.worldy = 25 * gp.PlayerTileSize - 8; // overlaps center eventRect(23,23,2,2) on tile (1,25)
        gp.ehandler.checkEvent();
        expect(gp.ui.currentdialogue != null && gp.ui.currentdialogue.contains("Forest Dungeon!"),
                "Forest gate missing-ticket dialogue fixed to 'Forest Dungeon!' (got: " + gp.ui.currentdialogue + ")");
    }

    private static void testPhase7DerbyPersistenceAndNoDoubleReward() throws Exception {
        final String url = "jdbc:derby://localhost:1527/Player_account";
        final String user = "root";
        final String pass = "root";
        final String testId = "PHASE7_TEST_1";

        Gamepanel gp = createHeadlessGame();
        try (Connection c = DriverManager.getConnection(url, user, pass)) {
            cleanupUser(c, testId);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO USERS (PLAYERID, USERNAME, PASSWORD, USERCHARACTER) VALUES (?, 'P7USER', 'p7', 'FIGHTER')")) {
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
            // Partially donate 2/4 Timber & Crafts slots, fully complete Harvest Pantry Wing, and claim 1 Order + 1 Quiz
            RestorationWing timber = gp.restoration.getWing(RestorationSystem.WING_TIMBER);
            addStack(gp, new objTimber(gp), 10);
            addStack(gp, new objHardwood(gp), 3);
            gp.restoration.donateSlot(gp.player, timber, 0);
            gp.restoration.donateSlot(gp.player, timber, 1);

            RestorationWing pantry = gp.restoration.getWing(RestorationSystem.WING_PANTRY);
            addStack(gp, new objSunturnip(gp, 0), 2);
            addStack(gp, new objDewberry(gp, 0), 2);
            addStack(gp, new objGoldenMelon(gp, 0), 1);
            addStack(gp, objArtisanPreserve.forName(gp, objArtisanPreserve.SUNTURNIP_PICKLES), 1);
            for (int i = 0; i < pantry.slots.size(); i++) {
                gp.restoration.donateSlot(gp.player, pantry, i);
            }

            addStack(gp, new objTimber(gp), 8);
            gp.noticeboard.completeOrder(gp.player, gp.noticeboard.getOrders().get(0));
            Question q = gp.noticeboard.startQuiz(gp.noticeboard.getQuizzes().get(3));
            gp.noticeboard.submitQuizAnswer(gp.player, q.correctAnswerIndex);

            gp.saveLoad.saveToDatabase(testId);
            gp.saveLoad.savePlayerItems(testId);

            // Wipe in-memory restoration & noticeboard state and reload from Derby
            gp.restoration.reset();
            gp.noticeboard.reset();
            gp.saveLoad.loadFromDatabase(testId);

            RestorationWing relTimber = gp.restoration.getWing(RestorationSystem.WING_TIMBER);
            RestorationWing relPantry = gp.restoration.getWing(RestorationSystem.WING_PANTRY);
            expect(relTimber.donatedCount() == 2 && !relTimber.completed,
                    "Derby round-trip preserves partial 2/4 Timber & Crafts bundle donations");
            expect(relPantry.completed && relPantry.rewardApplied && gp.restoration.isGreenhouseRestored(),
                    "Derby round-trip preserves completed Harvest Pantry Wing & Greenhouse unlock");
            expect(gp.restoration.upgradeApplyCount == 0,
                    "reloading completed wing does NOT re-trigger one-time MakeMapModifications reward");
            expect(gp.noticeboard.isOrderCompleted("order_timber")
                            && gp.noticeboard.isQuizCompleted("quiz_master"),
                    "Derby round-trip preserves completed Noticeboard Special Order & Optional Quiz");

            cleanupUser(c, testId);
        }
    }

    private static void cleanupUser(Connection c, String id) {
        String[][] targets = {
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
