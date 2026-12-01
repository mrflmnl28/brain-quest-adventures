import entity.Entity;
import farming.ShippingSystem;
import fishing.BobberBar;
import fishing.FishDefinition;
import fishing.FishingSystem;
import my2dgame.Gamepanel;
import objectclass.objCookedMeal;
import objectclass.objFish;
import objectclass.objFishingRod;
import objectclass.objGeode;
import systems.SkillSystem;
import world.ShippingBinNode;

import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Arrays;

/**
 * Phase 5 deterministic headless replay suite:
 * - Casting power oscillation & clean non-water cancellation
 * - Bite wait & missed nibble cancellation without starting minigame
 * - Deterministic 60 Hz BobberBar physics: win, escape, perfect-catch (+1 quality, 2.4x XP),
 *   treasure chest claim, bar-height scaling with Fishing skill + food buff, and all 5 fish AI modes
 * - Regional/weather fish tables & Fishing shipping category
 * - Derby persistence round-trip for Fishing XP, FieldJournal fishing counters, and caught fish
 */
public class FishingReplayTest {
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        boolean runDerby = Arrays.asList(args).contains("--derby");

        testCastNonWaterCancelsAndMissedNibble();
        testBobberBarPhysicsWinEscapePerfectAndTreasure();
        testRegionalWeatherTablesSkillBuffScalingAndShipping();

        if (runDerby) {
            testPhase5DerbyPersistence();
        }

        System.out.println("PASS fishing-replay checks=" + checks + " derby=" + runDerby);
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

    private static void testCastNonWaterCancelsAndMissedNibble() {
        Gamepanel gp = createHeadlessGame();
        int tile = gp.PlayerTileSize;

        // Bamboo Fishing Rod is in starter slot 5
        gp.player.selectHotbarSlot(5);
        expect(gp.player.getActiveHotbarItem() instanceof objFishingRod,
                "Bamboo Fishing Rod is equipped in starter hotbar slot 5");

        // 1. Cast onto non-water (land at 20,22 facing right toward grass) -> cancels cleanly with 0 stamina spent
        gp.player.worldx = 20 * tile;
        gp.player.worldy = 22 * tile;
        gp.player.direction = "right";
        int staminaBefore = gp.player.stamina;

        gp.keyH.playState(KeyEvent.VK_SPACE);
        expect(gp.gameState == gp.fishingState && gp.fishing.phase == FishingSystem.Phase.CHARGING,
                "pressing Space with Fishing Rod enters CHARGING state");
        double p0 = gp.fishing.castingPower;
        for (int i = 0; i < 15; i++) gp.update();
        expect(gp.fishing.castingPower > p0, "castingPower oscillates upward while holding charge");
        gp.drawToTempScreen();

        gp.keyH.fishingStateReleased(KeyEvent.VK_SPACE);
        expect(gp.gameState == gp.playState && gp.fishing.phase == FishingSystem.Phase.IDLE,
                "casting onto non-water cancels cleanly back to playState/IDLE");
        expect(gp.player.stamina == staminaBefore, "cancelled non-water cast spends 0 stamina");

        // 2. Face water trough at (19, 22) from (20, 22) facing left -> lands on water, enters WAITING_BITE
        gp.player.direction = "left";
        gp.keyH.playState(KeyEvent.VK_SPACE);
        for (int i = 0; i < 10; i++) gp.update();
        gp.keyH.fishingStateReleased(KeyEvent.VK_SPACE);
        expect(gp.gameState == gp.fishingState && gp.fishing.phase == FishingSystem.Phase.WAITING_BITE,
                "casting onto water enters WAITING_BITE");
        expect(gp.player.stamina == staminaBefore - 2, "valid water cast spends 2 stamina");
        gp.drawToTempScreen();

        // Advance until NIBBLE_ALERT
        int wait = gp.fishing.biteWaitTicks;
        for (int i = 0; i < wait; i++) gp.update();
        expect(gp.fishing.phase == FishingSystem.Phase.NIBBLE_ALERT,
                "waiting out biteWaitTicks triggers NIBBLE_ALERT (!)");
        gp.drawToTempScreen();

        // Miss the nibble window completely -> loses bite cleanly WITHOUT starting BobberBar minigame!
        for (int i = 0; i < FishingSystem.MAX_TIME_TO_NIBBLE_TICKS; i++) gp.update();
        expect(gp.gameState == gp.playState && gp.fishing.phase == FishingSystem.Phase.IDLE
                        && gp.fishing.activeBar == null,
                "missing nibble loses bite and returns to playState without starting BobberBar");
    }

    private static void testBobberBarPhysicsWinEscapePerfectAndTreasure() {
        Gamepanel gp = createHeadlessGame();

        // 1. Escape trace: force fish near top while never pressing reel -> bar sits at bottom, fish escapes
        FishDefinition eel = FishDefinition.byId("lantern_eel"); // FLOATER
        BobberBar escapeBar = new BobberBar(eel, 0, 2, false, 42L);
        escapeBar.fishPos = 10.0;
        escapeBar.fishTarget = 10.0;
        for (int i = 0; i < 400 && escapeBar.outcome == BobberBar.Outcome.ACTIVE; i++) {
            escapeBar.step(false);
        }
        expect(escapeBar.outcome == BobberBar.Outcome.ESCAPED && escapeBar.distanceFromCatching <= 0.0,
                "uncontrolled bar lets high floater fish escape deterministically");

        // 2. Perfect Catch win trace through FishingSystem (zero non-overlap -> +1 quality & 2.4x XP!)
        gp.fishing.clearWaterDistance = 2; // base Normal quality (0), Perfect bumps to Silver (1)!
        FishDefinition perch = FishDefinition.byId("sunfish_perch"); // SMOOTH
        BobberBar perfectBar = gp.fishing.hookFish(perch, false);
        expect(gp.gameState == gp.fishingState && gp.fishing.phase == FishingSystem.Phase.REELING,
                "hookFish enters REELING state with active BobberBar");
        gp.drawToTempScreen();

        int expectedXp = (int) Math.round((perch.baseXp + 1 * 4) * BobberBar.PERFECT_XP_MULTIPLIER);
        int xpBefore = gp.player.skills.getXp(SkillSystem.FISHING);

        // Simple proportional tracking controller keeps bar centered over fish every 60 Hz tick
        for (int tick = 0; tick < 600 && gp.fishing.phase == FishingSystem.Phase.REELING; tick++) {
            double barCenter = perfectBar.bobberBarPos + perfectBar.bobberBarHeight * 0.5;
            double fishCenter = perfectBar.fishPos + BobberBar.FISH_SIZE * 0.5;
            gp.fishing.reelHeld = (barCenter > fishCenter - 2.0);
            gp.update();
        }
        expect(gp.gameState == gp.playState && perfectBar.outcome == BobberBar.Outcome.CAUGHT,
                "closed-loop controller catches Sunfish Perch cleanly");
        expect(perfectBar.perfectCatch && gp.fishing.lastCatchWasPerfect,
                "zero non-overlap catch earns Perfect Catch");
        expect(gp.fishing.lastCatchQuality == 1 && gp.player.countItem("Sunfish Perch [Silver]") == 1,
                "Perfect Catch bumps base Normal Sunfish Perch to Silver quality (+1 tier)");
        expect(gp.player.skills.getXp(SkillSystem.FISHING) == xpBefore + expectedXp,
                "Perfect Catch awards exact 2.4x Fishing XP (" + expectedXp + ")");

        // 3. Treasure Chest claim trace: hold bar over treasure until treasureCaught, then catch fish!
        gp.fishing.clearWaterDistance = 4;
        BobberBar treasureBar = gp.fishing.hookFish(perch, true);
        expect(treasureBar.treasurePresent && !treasureBar.treasureCaught,
                "forced treasure spawns Treasure Chest on track");
        // Build catch buffer to >= 0.72 with hysteresis, hold over treasure until claimed, then finish fish!
        int treasuresBefore = gp.player.fieldJournal.treasuresClaimed;
        boolean chasingTreasure = false;
        for (int tick = 0; tick < 1800 && gp.fishing.phase == FishingSystem.Phase.REELING; tick++) {
            if (!treasureBar.treasureCaught) {
                if (!chasingTreasure && treasureBar.distanceFromCatching >= 0.72) {
                    chasingTreasure = true;
                } else if (chasingTreasure && treasureBar.distanceFromCatching <= 0.20) {
                    chasingTreasure = false;
                }
            } else {
                chasingTreasure = false;
            }
            double barCenter = treasureBar.bobberBarPos + treasureBar.bobberBarHeight * 0.5;
            double predictedCenter = barCenter + treasureBar.bobberBarSpeed * 6.0;
            double targetY = chasingTreasure
                    ? (treasureBar.treasurePos + BobberBar.TREASURE_SIZE * 0.5)
                    : (treasureBar.fishPos + BobberBar.FISH_SIZE * 0.5);
            gp.fishing.reelHeld = (predictedCenter > targetY);
            gp.update();
        }
        expect(treasureBar.outcome == BobberBar.Outcome.CAUGHT && treasureBar.treasureCaught,
                "treasure-claim trace fills treasureCatchLevel and catches fish");
        expect(gp.player.fieldJournal.treasuresClaimed == treasuresBefore + 1
                        && !gp.fishing.lastTreasureReward.isEmpty(),
                "claiming treasure grants bonus loot (" + gp.fishing.lastTreasureReward + ") and records in FieldJournal");

        // 4. Verify all 5 Fish AI motion behaviors run deterministically in bounds
        for (FishDefinition.MotionType mt : FishDefinition.MotionType.values()) {
            FishDefinition sample = FishDefinition.all().stream()
                    .filter(f -> f.motionType == mt).findFirst().orElse(perch);
            BobberBar b = new BobberBar(sample, 3, 3, false, 777L + mt.ordinal());
            for (int t = 0; t < 180; t++) {
                b.step((t % 30) < 15);
                expect(b.fishPos >= 0.0 && b.fishPos <= BobberBar.TRACK_HEIGHT - BobberBar.FISH_SIZE,
                        "fishPos stays in bounds for motionType=" + mt);
                expect(b.bobberBarPos >= 0.0 && b.bobberBarPos <= BobberBar.TRACK_HEIGHT - b.bobberBarHeight,
                        "bobberBarPos stays in bounds for motionType=" + mt);
            }
        }
    }

    private static void testRegionalWeatherTablesSkillBuffScalingAndShipping() {
        Gamepanel gp = createHeadlessGame();

        // Bar height scales with Fishing skill level + Dewberry Tart (+2 Fishing food buff)
        FishDefinition perch = FishDefinition.byId("sunfish_perch");
        BobberBar lv0 = new BobberBar(perch, gp.player.getEffectiveFishingLevel(), 1, false, 1L);
        gp.player.gainSkillXp(SkillSystem.FISHING, SkillSystem.LEVEL_XP[2]); // Fishing Lv 2
        BobberBar lv2 = new BobberBar(perch, gp.player.getEffectiveFishingLevel(), 1, false, 1L);
        objCookedMeal.forName(gp, objCookedMeal.DEWBERRY_TART).use(gp.player); // +2 Fishing buff -> effective Lv 4
        BobberBar lv2Buffed = new BobberBar(perch, gp.player.getEffectiveFishingLevel(), 1, false, 1L);
        expect(lv2.bobberBarHeight > lv0.bobberBarHeight && lv2Buffed.bobberBarHeight > lv2.bobberBarHeight,
                "BobberBar capture height scales with Fishing skill + Fishing food buff ("
                        + lv0.bobberBarHeight + " -> " + lv2.bobberBarHeight + " -> " + lv2Buffed.bobberBarHeight + ")");

        // Regional & weather fish table verification
        boolean sawRainCatfish = false;
        boolean sawSunnyCatfish = false;
        boolean sawCaveFish = false;
        boolean sawForestFish = false;
        for (int s = 1; s <= 40; s++) {
            FishDefinition sunnyTown = FishDefinition.selectFor(0, false, 3, s);
            if (sunnyTown.rainOnly) sawSunnyCatfish = true;
            FishDefinition rainyTown = FishDefinition.selectFor(0, true, 3, s);
            if ("rain_catfish".equals(rainyTown.id)) sawRainCatfish = true;
            FishDefinition forest = FishDefinition.selectFor(6, false, 3, s);
            if (forest.livesInArea(FishDefinition.AREA_FOREST_LAKE)) sawForestFish = true;
            FishDefinition cave = FishDefinition.selectFor(8, false, 4, s);
            if (cave.livesInArea(FishDefinition.AREA_CAVE_POOL)) sawCaveFish = true;
        }
        expect(!sawSunnyCatfish && sawRainCatfish, "Rain-only Catfish appears in Rainy Town Pond and never on Sunny days");
        expect(sawForestFish && sawCaveFish, "Forest Lake and Cave Pool spawn their regional fish species");

        // Shipping a Gold Obsidian Sturgeon (210 * 1.5 = 315g) credits Fishing category
        objFish goldSturgeon = new objFish(gp, FishDefinition.byId("obsidian_sturgeon"), 2);
        expect(goldSturgeon.sellPrice() == 315, "Gold Obsidian Sturgeon sells for 315g");
        gp.player.inventory.set(0, goldSturgeon);
        gp.player.selectHotbarSlot(0);
        ShippingBinNode bin = (ShippingBinNode) gp.worldNodes.findById("m0_shipbin");
        bin.onInteract(gp.player);
        int coinBefore = gp.player.coin;
        gp.advanceDay(false);
        ShippingSystem.DaySummary sum = gp.shipping.lastSummary;
        expect(gp.player.coin == coinBefore + 315 && sum != null && sum.fishingGold == 315,
                "Shipping Gold fish credits +315g under Fishing category");
    }

    private static void testPhase5DerbyPersistence() throws Exception {
        final String url = "jdbc:derby://localhost:1527/Player_account";
        final String user = "root";
        final String pass = "root";
        final String testId = "PHASE5_TEST_1";

        Gamepanel gp = createHeadlessGame();
        try (Connection c = DriverManager.getConnection(url, user, pass)) {
            cleanupUser(c, testId);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO USERS (PLAYERID, USERNAME, PASSWORD, USERCHARACTER) VALUES (?, 'P5USER', 'p5', 'FIGHTER')")) {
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
            gp.player.gainSkillXp(SkillSystem.FISHING, 420); // Fishing Lv 2
            gp.player.fieldJournal.recordFishCaught(true, true);
            gp.player.fieldJournal.recordFishCaught(false, false);

            gp.player.inventory.clear();
            Entity goldCatfish = new objFish(gp, FishDefinition.byId("rain_catfish"), 2);
            goldCatfish.amount = 2;
            gp.player.inventory.add(goldCatfish);
            gp.player.inventory.add(new objGeode(gp));

            gp.saveLoad.saveToDatabase(testId);
            gp.saveLoad.savePlayerItems(testId);

            // Wipe and reload from Derby
            gp.player.skills.reset();
            gp.player.fieldJournal.reset();
            gp.player.inventory.clear();
            gp.saveLoad.loadFromDatabase(testId);

            expect(gp.player.skills.getXp(SkillSystem.FISHING) == 420
                            && gp.player.skills.getLevel(SkillSystem.FISHING) == 2,
                    "Derby round-trip restores Fishing skill XP (420) and Level (2)");
            expect(gp.player.fieldJournal.fishCaught == 2
                            && gp.player.fieldJournal.perfectCatches == 1
                            && gp.player.fieldJournal.treasuresClaimed == 1,
                    "Derby round-trip restores FieldJournal fishing stats");
            expect(gp.player.countItem("Rainwhisker Catfish [Gold]") == 2
                            && gp.player.countItem(objGeode.objName) == 1,
                    "Derby round-trip restores caught Gold Rainwhisker Catfish x2 and River Geode");

            cleanupUser(c, testId);
        }
    }

    private static void cleanupUser(Connection c, String id) {
        String[][] targets = {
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
            throw new AssertionError("FAIL: " + what);
        }
    }
}
