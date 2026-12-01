import entity.Entity;
import environment.Lighting;
import my2dgame.Gamepanel;
import my2dgame.PlayerLocation;
import objectclass.objCoinBronze;
import objectclass.objRedPotion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Arrays;

/**
 * Phase 0 deterministic headless baseline replay suite.
 *
 * Verifies core systems we will build on in Phases 1-6:
 *   1. Fixed-tick movement and tile collision determinism.
 *   2. Item pickup (coin value + stackable inventory item).
 *   3. Map transitions via EventHandler (town <-> extension hub).
 *   4. Day/night cycle progression via Lighting.
 *   5. Optional (--derby) Apache Derby save/load round-trip on an isolated test profile.
 */
public class BaselineReplayTest {
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        boolean runDerby = Arrays.asList(args).contains("--derby");

        Gamepanel gp = createHeadlessGame();
        testMovementDeterminism(gp);
        testItemPickup(gp);
        testMapTransition(gp);
        testDayCycleProgression(gp);

        if (runDerby) {
            testDerbyRoundTrip(gp);
        }

        System.out.println("PASS baseline-replay checks=" + checks + " derby=" + runDerby);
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

    private static void clearInputs(Gamepanel gp) {
        gp.keyH.upPressed = false;
        gp.keyH.downPressed = false;
        gp.keyH.leftPressed = false;
        gp.keyH.rightPressed = false;
        gp.keyH.enterPressed = false;
    }

    private static void testMovementDeterminism(Gamepanel gp) {
        clearInputs(gp);
        gp.currentMap = 0;
        gp.gameState = gp.playState;
        int tile = gp.PlayerTileSize;

        // Open road in town (same starting spot used by CHEAT1).
        gp.player.worldx = 28 * tile;
        gp.player.worldy = 30 * tile;
        gp.player.direction = "down";
        double startX = gp.player.worldx;
        double startY = gp.player.worldy;

        gp.keyH.downPressed = true;
        int ticks = 10;
        for (int i = 0; i < ticks; i++) {
            gp.update();
        }
        clearInputs(gp);

        expect(gp.player.worldx == startX, "walking down keeps worldx unchanged");
        expect(gp.player.worldy == startY + (ticks * gp.player.speed),
                "walking down 10 ticks advances worldy by 10 * speed ("
                        + (ticks * gp.player.speed) + "), got " + (gp.player.worldy - startY));
        expect("down".equals(gp.player.direction), "player faces down after walking down");
    }

    private static void testItemPickup(Gamepanel gp) {
        clearInputs(gp);
        gp.currentMap = 0;
        gp.gameState = gp.playState;
        int tile = gp.PlayerTileSize;

        int slot = findFreeObjSlot(gp, 0);
        expect(slot >= 0, "free object slot available on map 0");

        int coinsBefore = gp.player.coin;
        objCoinBronze coin = new objCoinBronze(gp, 7);
        coin.worldx = 28 * tile;
        coin.worldy = 32 * tile;
        gp.obj[0][slot] = coin;

        gp.player.worldx = 28 * tile;
        gp.player.worldy = 31 * tile;
        gp.keyH.downPressed = true;
        for (int i = 0; i < 12 && gp.obj[0][slot] != null; i++) {
            gp.update();
        }
        clearInputs(gp);

        expect(gp.obj[0][slot] == null, "picked-up coin is removed from map");
        expect(gp.player.coin == coinsBefore + 7,
                "coin pickup adds exact value (+7): before=" + coinsBefore + " after=" + gp.player.coin);

        // Verify inventory item pickup via pickobject path.
        int potionSlot = findFreeObjSlot(gp, 0);
        int redBefore = countItemAmount(gp, objRedPotion.objName);
        objRedPotion potion = new objRedPotion(gp);
        potion.worldx = 28 * tile;
        potion.worldy = 33 * tile;
        gp.obj[0][potionSlot] = potion;

        gp.player.worldx = 28 * tile;
        gp.player.worldy = 32 * tile;
        gp.keyH.downPressed = true;
        for (int i = 0; i < 12 && gp.obj[0][potionSlot] != null; i++) {
            gp.update();
        }
        clearInputs(gp);

        expect(gp.obj[0][potionSlot] == null, "picked-up potion is removed from map");
        expect(countItemAmount(gp, objRedPotion.objName) == redBefore + 1,
                "Red Potion count increments by 1 after pickup");
    }

    private static void testMapTransition(Gamepanel gp) {
        clearInputs(gp);
        gp.currentMap = 0;
        gp.gameState = gp.playState;
        int tile = gp.PlayerTileSize;

        // Place player one tile south of the map 0 -> map 2 north exit at (36, 1) and walk up.
        gp.player.worldx = 36 * tile;
        gp.player.worldy = 2 * tile;
        gp.player.direction = "up";

        // Step until EventHandler enters transitionState, then drive transition frames via drawToTempScreen.
        gp.keyH.upPressed = true;
        for (int i = 0; i < 30 && gp.gameState == gp.playState; i++) {
            gp.update();
        }
        clearInputs(gp);
        expect(gp.gameState == gp.transitionState,
                "stepping onto map 0 (36,1) enters transitionState, got state=" + gp.gameState);

        for (int i = 0; i < 120 && gp.gameState == gp.transitionState; i++) {
            gp.update();
            gp.drawToTempScreen();
        }

        expect(gp.gameState == gp.playState && gp.currentMap == 2,
                "transition completes on map 2 in playState, got map=" + gp.currentMap + " state=" + gp.gameState);
        expect(Math.round(gp.player.worldx / tile) == 24 && Math.round(gp.player.worldy / tile) == 47,
                "map 2 arrival tile is (24, 47), got ("
                        + Math.round(gp.player.worldx / tile) + "," + Math.round(gp.player.worldy / tile) + ")");

        // Step north into map 2 so EventHandler.canTouchEvent re-arms (> 1 tile from arrival),
        // then walk back south onto (24, 48) to return to map 0.
        gp.keyH.upPressed = true;
        for (int i = 0; i < 12; i++) {
            gp.update();
        }
        clearInputs(gp);

        gp.keyH.downPressed = true;
        for (int i = 0; i < 40 && gp.gameState == gp.playState; i++) {
            gp.update();
        }
        clearInputs(gp);
        expect(gp.gameState == gp.transitionState,
                "stepping onto map 2 (24,48) enters transitionState, got state=" + gp.gameState);

        for (int i = 0; i < 120 && gp.gameState == gp.transitionState; i++) {
            gp.update();
            gp.drawToTempScreen();
        }

        expect(gp.gameState == gp.playState && gp.currentMap == 0,
                "return transition completes on map 0, got map=" + gp.currentMap + " state=" + gp.gameState);
    }

    private static void testDayCycleProgression(Gamepanel gp) {
        clearInputs(gp);
        gp.gameState = gp.playState;
        Lighting lighting = gp.eManager.lighting;

        lighting.dayCounter = 0;
        lighting.recalculateDayStateFromCounter();
        expect(lighting.dayState == lighting.day && lighting.filterAlpha == 0f,
                "dayCounter=0 starts in day with alpha=0");

        for (int i = 0; i < 120; i++) {
            gp.update();
        }
        expect(lighting.dayCounter == 120,
                "120 playState updates advance dayCounter by 120, got " + lighting.dayCounter);

        lighting.dayCounter = Lighting.DAY_LENGTH + (Lighting.DUSK_LENGTH / 2);
        lighting.recalculateDayStateFromCounter();
        expect(lighting.dayState == lighting.dusk && lighting.filterAlpha > 0.4f && lighting.filterAlpha < 0.6f,
                "mid-dusk sets dayState=dusk and intermediate alpha");

        lighting.dayCounter = Lighting.DAY_LENGTH + Lighting.DUSK_LENGTH + 10;
        lighting.recalculateDayStateFromCounter();
        expect(lighting.dayState == lighting.night && lighting.filterAlpha == 1f,
                "night phase sets dayState=night and alpha=1");

        lighting.dayCounter = Lighting.CYCLE_LENGTH - 1;
        gp.update();
        expect(lighting.dayCounter == 0 && lighting.dayState == lighting.day,
                "dayCounter wraps cleanly at CYCLE_LENGTH back to 0");
    }

    private static void testDerbyRoundTrip(Gamepanel gp) throws Exception {
        final String url = "jdbc:derby://localhost:1527/Player_account";
        final String user = "root";
        final String pass = "root";
        final String testId = "PHASE0_TEST_1";
        final String testUser = "PHASE0_TEST";
        final String testPass = "phase0";

        try (Connection c = DriverManager.getConnection(url, user, pass)) {
            cleanupUser(c, testId);

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO USERS (PLAYERID, USERNAME, PASSWORD, USERCHARACTER) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, testId);
                ps.setString(2, testUser);
                ps.setString(3, testPass);
                ps.setString(4, "FIGHTER");
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO PLAYER_STATS (PLAYER_ID, LEVEL, MAXLIFE, LIFE, STRENGTH, DEXTERITY, "
                            + "EXP, NEXTLVLEXP, COIN) VALUES (?, 1, 6, 6, 1, 1, 0, 5, 50)")) {
                ps.setString(1, testId);
                ps.executeUpdate();
            }

            // Save custom stats, stackable items, and savepoint through SaveLoad.
            gp.player.userid = testId;
            gp.player.level = 7;
            gp.player.maxLife = 18;
            gp.player.life = 15;
            gp.player.strength = 9;
            gp.player.dexterity = 6;
            gp.player.exp = 42;
            gp.player.nextlvlexp = 100;
            gp.player.coin = 321;

            gp.player.inventory.clear();
            Entity potions = new objRedPotion(gp);
            potions.amount = 4;
            gp.player.inventory.add(potions);

            gp.saveLoad.saveToDatabase(testId);
            gp.saveLoad.savePlayerItems(testId);
            gp.saveLoad.saveAtSavepoint(testId, 2, 24, 46, "up", 12345);

            // Clobber in-memory state, then reload from Derby and assert exact match.
            gp.player.level = 1;
            gp.player.maxLife = 6;
            gp.player.life = 1;
            gp.player.strength = 1;
            gp.player.dexterity = 1;
            gp.player.exp = 0;
            gp.player.nextlvlexp = 5;
            gp.player.coin = 0;
            gp.player.inventory.clear();

            gp.saveLoad.loadFromDatabase(testId);
            PlayerLocation loc = gp.saveLoad.loadPlayerLocation(testId);

            expect(gp.player.level == 7 && gp.player.life == 15 && gp.player.maxLife == 18,
                    "Derby round-trip restores level/life/maxLife");
            expect(gp.player.strength == 9 && gp.player.dexterity == 6 && gp.player.coin == 321,
                    "Derby round-trip restores strength/dexterity/coin");
            expect(gp.player.exp == 42 && gp.player.nextlvlexp == 100,
                    "Derby round-trip restores exp/nextlvlexp");
            expect(countItemAmount(gp, objRedPotion.objName) == 4,
                    "Derby round-trip restores stackable Red Potion x4");
            expect(loc != null && loc.mapId == 2 && loc.posX == 24 && loc.posY == 46
                            && "up".equals(loc.direction) && loc.dayCounter == 12345,
                    "Derby round-trip restores PLAYER_SAVE map/pos/direction/dayCounter");

            cleanupUser(c, testId);
        }
    }

    private static void cleanupUser(Connection c, String id) throws Exception {
        String[][] targets = {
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
            }
        }
    }

    private static int findFreeObjSlot(Gamepanel gp, int map) {
        for (int i = 0; i < gp.obj[map].length; i++) {
            if (gp.obj[map][i] == null) {
                return i;
            }
        }
        return -1;
    }

    private static int countItemAmount(Gamepanel gp, String name) {
        int total = 0;
        for (Entity item : gp.player.inventory) {
            if (item != null && name.equals(item.name)) {
                total += item.stackable ? item.amount : 1;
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
