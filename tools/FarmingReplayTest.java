import entity.Entity;
import farming.HoeDirtPlot;
import farming.ShippingSystem;
import my2dgame.Gamepanel;
import objectclass.objCopperHoe;
import objectclass.objCopperWateringCan;
import objectclass.objDewberry;
import objectclass.objDewberrySeeds;
import objectclass.objMoistureGel;
import objectclass.objQualitySoil;
import objectclass.objSunturnip;
import objectclass.objSunturnipSeeds;
import objectclass.objSwiftMulch;
import objectclass.objTravelRation;
import objectclass.objWateringCan;
import objectclass.objWildBerry;
import systems.CalendarWeather;
import systems.SkillSystem;
import world.ShippingBinNode;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Arrays;

/**
 * Phase 3 deterministic headless replay suite (Stardew-grounded farming, HoeDirt,
 * multi-harvest crops, fertilizers, quality tiers, refillable & charged tools,
 * rain auto-watering, overnight Shipping Bin payout, and Derby persistence).
 */
public class FarmingReplayTest {
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        boolean runDerby = Arrays.asList(args).contains("--derby");

        testWateredVsUnwateredCropGrowthAndHarvest();
        testChargedCopperHoeAndWateringCanRefill();
        testRainAutoWateringAndRegrowCrop();
        testFertilizersSwiftQualityAndMoisture();
        testShippingBinQualityPayoutAndTravelRation();

        if (runDerby) {
            testPhase3DerbyPersistence();
        }

        System.out.println("PASS farming-replay checks=" + checks + " derby=" + runDerby);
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

    private static void completeSwing(Gamepanel gp, boolean charged) {
        gp.player.attackCooldown = 0;
        gp.player.startAttack(charged);
        for (int i = 0; i < 28; i++) {
            gp.update();
        }
    }

    private static void forceSunnyTomorrow(Gamepanel gp) {
        gp.calendarWeather.tomorrowWeather = CalendarWeather.WEATHER_SUNNY;
    }

    private static void testWateredVsUnwateredCropGrowthAndHarvest() {
        Gamepanel gp = createHeadlessGame();
        int tile = gp.PlayerTileSize;

        // Clear sunny weather across test days
        gp.calendarWeather.weather = CalendarWeather.WEATHER_SUNNY;
        forceSunnyTomorrow(gp);

        // Stand at (20, 31) facing right -> till (21, 31) for watered plot
        gp.player.worldx = 20 * tile;
        gp.player.worldy = 31 * tile;
        gp.player.direction = "right";
        gp.player.selectHotbarSlot(2); // Starter Hoe
        completeSwing(gp, false);
        HoeDirtPlot wateredPlot = gp.farmManager.getPlot(0, 21, 31);
        expect(wateredPlot != null && !wateredPlot.watered, "Starter Hoe tills walkable plot (21,31)");

        // Plant Sunturnip Seeds (slot 4) on (21, 31)
        gp.player.selectHotbarSlot(4);
        expect(gp.player.startAttack(false), "planting Sunturnip Seed on tilled plot succeeds");
        expect(wateredPlot.hasCrop() && "sunturnip".equals(wateredPlot.cropId), "plot (21,31) has sunturnip planted");

        // Till and plant a second plot at (23, 31) that stays UNWATERED
        gp.player.worldx = 22 * tile;
        gp.player.worldy = 31 * tile;
        gp.player.direction = "right";
        gp.player.selectHotbarSlot(2);
        completeSwing(gp, false);
        HoeDirtPlot dryPlot = gp.farmManager.getPlot(0, 23, 31);
        gp.player.selectHotbarSlot(4);
        gp.player.attackCooldown = 0;
        expect(gp.player.startAttack(false), "planting second Sunturnip Seed on (23,31) succeeds");
        expect(dryPlot != null && dryPlot.hasCrop(), "dry plot (23,31) has sunturnip planted");

        // Water ONLY plot (21, 31) across 4 days
        gp.player.worldx = 20 * tile;
        gp.player.worldy = 31 * tile;
        gp.player.direction = "right";
        for (int day = 1; day <= 4; day++) {
            gp.player.selectHotbarSlot(3); // Watering Can
            gp.player.attackCooldown = 0;
            expect(gp.player.startAttack(false), "watering plot (21,31) on day " + day + " succeeds");
            expect(wateredPlot.watered && !dryPlot.watered, "only (21,31) is watered on day " + day);
            forceSunnyTomorrow(gp);
            gp.advanceDay(false);
        }

        expect(wateredPlot.isReadyForHarvest(), "watered Sunturnip is ripe after 4 watered days");
        expect(!dryPlot.isReadyForHarvest() && dryPlot.daysGrown == 0,
                "unwatered Sunturnip stalls at 0 days grown");

        // Harvest ripe plot at (21, 31)
        int xpBefore = gp.player.skills.getXp(SkillSystem.FARMING);
        expect(gp.farmManager.harvestAtPlayer(gp.player), "harvesting ripe Sunturnip succeeds");
        expect(!wateredPlot.hasCrop(), "single-harvest Sunturnip clears crop after harvest");
        expect(gp.player.skills.getXp(SkillSystem.FARMING) == xpBefore + 10,
                "harvesting Sunturnip awards +10 Farming XP");
        expect(gp.player.fieldJournal.cropsHarvested == 1, "FieldJournal records 1 crop harvested");
    }

    private static void testChargedCopperHoeAndWateringCanRefill() {
        Gamepanel gp = createHeadlessGame();
        int tile = gp.PlayerTileSize;

        // Swap in Tier-1 Copper Hoe & Copper Watering Can
        objCopperHoe cHoe = new objCopperHoe(gp);
        objCopperWateringCan cCan = new objCopperWateringCan(gp);
        gp.player.inventory.set(2, cHoe);
        gp.player.inventory.set(3, cCan);

        // Stand at (20, 31) facing right -> charged Copper Hoe tills 3 tiles: (21,31), (22,31), (23,31)
        gp.player.worldx = 20 * tile;
        gp.player.worldy = 31 * tile;
        gp.player.direction = "right";
        gp.player.selectHotbarSlot(2);
        completeSwing(gp, true);
        expect(gp.farmManager.getPlot(0, 21, 31) != null
                        && gp.farmManager.getPlot(0, 22, 31) != null
                        && gp.farmManager.getPlot(0, 23, 31) != null,
                "charged Copper Hoe tills 3 tiles in a row");

        // Charged Copper Watering Can waters all 3 plots and spends 3 water
        int waterBefore = cCan.waterLeft;
        gp.player.selectHotbarSlot(3);
        gp.player.attackCooldown = 0;
        expect(gp.player.startAttack(true), "charged Copper Watering Can waters 3 plots");
        expect(cCan.waterLeft == waterBefore - 3, "watering 3 plots consumes 3 water");
        expect(gp.farmManager.getPlot(0, 21, 31).watered
                        && gp.farmManager.getPlot(0, 22, 31).watered
                        && gp.farmManager.getPlot(0, 23, 31).watered,
                "all 3 plots are watered by charged Copper Watering Can");

        // Empty can refuses to water
        cCan.waterLeft = 0;
        gp.farmManager.getPlot(0, 21, 31).watered = false;
        gp.player.attackCooldown = 0;
        expect(!gp.player.startAttack(false), "empty Watering Can refuses watering");
        expect(!gp.farmManager.getPlot(0, 21, 31).watered, "plot remains dry when can is empty");

        // Stand at (20, 22) facing left toward farm water trough at (19, 22) -> refills with 0 stamina spent!
        gp.player.worldx = 20 * tile;
        gp.player.worldy = 22 * tile;
        gp.player.direction = "left";
        int staminaBeforeRefill = gp.player.stamina;
        gp.player.attackCooldown = 0;
        expect(gp.player.startAttack(false), "using empty Watering Can at water trough refills it");
        expect(cCan.waterLeft == cCan.waterCanMax, "Watering Can refills to max capacity (" + cCan.waterCanMax + ")");
        expect(gp.player.stamina == staminaBeforeRefill, "refilling Watering Can spends 0 stamina");
    }

    private static void testRainAutoWateringAndRegrowCrop() {
        Gamepanel gp = createHeadlessGame();
        int tile = gp.PlayerTileSize;

        // Till (25, 31) and plant Dewberry (6 days to mature, regrows every 3 watered days)
        gp.player.worldx = 24 * tile;
        gp.player.worldy = 31 * tile;
        gp.player.direction = "right";
        gp.player.selectHotbarSlot(2);
        completeSwing(gp, false);
        HoeDirtPlot plot = gp.farmManager.getPlot(0, 25, 31);
        expect(plot != null, "plot (25,31) tilled");

        gp.player.inventory.set(4, new objDewberrySeeds(gp));
        gp.player.selectHotbarSlot(4);
        gp.player.attackCooldown = 0;
        expect(gp.player.startAttack(false), "planted Dewberry Seeds");

        // Force Rainy morning -> plot auto-waters without manual watering!
        gp.calendarWeather.tomorrowWeather = CalendarWeather.WEATHER_RAINY;
        gp.advanceDay(false);
        expect(gp.calendarWeather.isRainy() && plot.watered,
                "rainy morning automatically waters outdoor HoeDirt plots");

        // Keep advancing with rainy days so Dewberry reaches 6 watered days
        for (int i = 0; i < 6; i++) {
            gp.calendarWeather.tomorrowWeather = CalendarWeather.WEATHER_RAINY;
            gp.advanceDay(false);
        }
        expect(plot.isReadyForHarvest(), "Dewberry matures after 6 watered days");

        // First harvest -> stays planted with regrowCountdown = 3!
        expect(gp.farmManager.harvestAtPlayer(gp.player), "first Dewberry harvest succeeds");
        expect(plot.hasCrop() && "dewberry".equals(plot.cropId) && plot.regrowCountdown == 3,
                "multi-harvest Dewberry stays planted with regrowCountdown=3");
        expect(!plot.isReadyForHarvest(), "Dewberry is not immediately re-harvestable");

        // 3 more watered days -> ripe again!
        for (int i = 0; i < 3; i++) {
            plot.water();
            forceSunnyTomorrow(gp);
            gp.advanceDay(false);
        }
        expect(plot.isReadyForHarvest(), "Dewberry regrows after 3 watered days");
        expect(gp.farmManager.harvestAtPlayer(gp.player), "second Dewberry harvest succeeds");
    }

    private static void testFertilizersSwiftQualityAndMoisture() {
        Gamepanel gp = createHeadlessGame();
        int tile = gp.PlayerTileSize;

        // Till (26, 31) and apply Swift Mulch before planting Sunturnip (4d -> 3d!)
        gp.player.worldx = 25 * tile;
        gp.player.worldy = 31 * tile;
        gp.player.direction = "right";
        gp.player.selectHotbarSlot(2);
        completeSwing(gp, false);
        HoeDirtPlot swiftPlot = gp.farmManager.getPlot(0, 26, 31);

        gp.player.inventory.set(5, new objSwiftMulch(gp));
        gp.player.selectHotbarSlot(5);
        gp.player.attackCooldown = 0;
        expect(gp.player.startAttack(false), "applying Swift Mulch succeeds");
        expect(swiftPlot.fertilizerKind == HoeDirtPlot.FERT_SWIFT, "Swift Mulch recorded on plot");

        gp.player.selectHotbarSlot(4); // Sunturnip Seeds
        gp.player.attackCooldown = 0;
        expect(gp.player.startAttack(false), "planting Sunturnip on Swift Mulch succeeds");
        expect(swiftPlot.requiredDays == 3, "Swift Mulch reduces Sunturnip grow days from 4 to 3");

        // Verify Quality Soil increases quality tier odds over unfertilized plots across sample grid
        int highQWithSoil = 0;
        int highQPlain = 0;
        for (int c = 0; c < 30; c++) {
            if (HoeDirtPlot.rollQuality(2, HoeDirtPlot.FERT_QUALITY, c, 10, 5) > 0) highQWithSoil++;
            if (HoeDirtPlot.rollQuality(2, HoeDirtPlot.FERT_NONE, c, 10, 5) > 0) highQPlain++;
        }
        expect(highQWithSoil > highQPlain,
                "Quality Soil produces more Silver/Gold crops (" + highQWithSoil + " > " + highQPlain + ")");

        // Verify Moisture Gel retains water on deterministic retention day
        HoeDirtPlot moistPlot = new HoeDirtPlot(0, 2, 2);
        moistPlot.applyFertilizer(HoeDirtPlot.FERT_MOISTURE);
        moistPlot.water();
        // (2*31 + 2*17 + 2) = 98 (even -> retains water!)
        moistPlot.onNewDay(CalendarWeather.SPRING, false, 2);
        expect(moistPlot.watered, "Moisture Gel retains water overnight on deterministic retention roll");
    }

    private static void testShippingBinQualityPayoutAndTravelRation() {
        Gamepanel gp = createHeadlessGame();
        ShippingBinNode bin = (ShippingBinNode) gp.worldNodes.findById("m0_shipbin");
        expect(bin != null, "Hometown Shipping Bin node exists on map 0");

        // Add Normal (45g), Silver (56g), and Gold (68g) Sunturnips and ship them via ShippingBinNode
        objSunturnip normal = new objSunturnip(gp, 0);
        objSunturnip silver = new objSunturnip(gp, 1);
        objSunturnip gold = new objSunturnip(gp, 2);
        expect(normal.sellPrice() == 45 && silver.sellPrice() == 56 && gold.sellPrice() == 68,
                "quality sell prices scale 1.0x/1.25x/1.5x (45/56/68)");

        gp.player.inventory.set(0, normal);
        gp.player.selectHotbarSlot(0);
        bin.onInteract(gp.player);

        gp.player.inventory.add(0, silver);
        gp.player.selectHotbarSlot(0);
        bin.onInteract(gp.player);

        gp.player.inventory.add(0, gold);
        gp.player.selectHotbarSlot(0);
        bin.onInteract(gp.player);

        int expectedGold = 45 + 56 + 68;
        expect(gp.shipping.getQueuedCount() == 3 && gp.shipping.getQueuedValue() == expectedGold,
                "Shipping Bin queues 3 crops worth " + expectedGold + "g");

        int coinBefore = gp.player.coin;
        gp.advanceDay(false);
        expect(gp.player.coin == coinBefore + expectedGold,
                "advanceDay credits exact quality-scaled Shipping Bin payout (+" + expectedGold + "g)");
        ShippingSystem.DaySummary sum = gp.shipping.lastSummary;
        expect(sum != null && sum.farmingGold == expectedGold && sum.totalGold == expectedGold,
                "DaySummary categorizes crop earnings under Farming");
        expect(gp.player.fieldJournal.goldShipped == expectedGold,
                "FieldJournal records total gold shipped");

        // Craft and consume a Travel Ration (1 Sunturnip + 1 Wild Berry -> +6 HP, +75 EN)
        gp.player.canObtainItem(new objSunturnip(gp, 0));
        gp.player.canObtainItem(new objWildBerry(gp));
        expect(gp.player.craftTravelRation(), "craftTravelRation succeeds");
        expect(gp.player.countItem(objTravelRation.objName) == 1, "Travel Ration added to inventory");
        gp.player.stamina = 10;
        gp.player.life = 1;
        new objTravelRation(gp).use(gp.player);
        expect(gp.player.stamina == 85 && gp.player.life == gp.player.maxLife,
                "Travel Ration restores +75 Energy and HP for mine runs");
    }

    private static void testPhase3DerbyPersistence() throws Exception {
        final String url = "jdbc:derby://localhost:1527/Player_account";
        final String user = "root";
        final String pass = "root";
        final String testId = "PHASE3_TEST_1";

        Gamepanel gp = createHeadlessGame();
        try (Connection c = DriverManager.getConnection(url, user, pass)) {
            cleanupUser(c, testId);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO USERS (PLAYERID, USERNAME, PASSWORD, USERCHARACTER) VALUES (?, 'P3USER', 'p3', 'FIGHTER')")) {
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
            gp.calendarWeather.year = 2;
            gp.calendarWeather.season = CalendarWeather.SUMMER;
            gp.calendarWeather.dayOfSeason = 9;
            gp.calendarWeather.weather = CalendarWeather.WEATHER_RAINY;

            // Create tilled watered Dewberry plot with Quality Soil
            gp.player.worldx = 20 * gp.PlayerTileSize;
            gp.player.worldy = 31 * gp.PlayerTileSize;
            gp.player.direction = "right";
            gp.player.selectHotbarSlot(2);
            completeSwing(gp, false);
            HoeDirtPlot plot = gp.farmManager.getPlot(0, 21, 31);
            plot.applyFertilizer(HoeDirtPlot.FERT_QUALITY);
            plot.plant("dewberry", CalendarWeather.SUMMER);
            plot.daysGrown = 4;
            plot.water();

            // Queue 1 Gold Sunturnip in Shipping Bin and put 2 Silver Sunturnips in inventory
            gp.shipping.shipItem(new objSunturnip(gp, 2), 1);
            gp.player.inventory.clear();
            Entity silverCrop = new objSunturnip(gp, 1);
            silverCrop.amount = 2;
            gp.player.inventory.add(silverCrop);

            gp.saveLoad.saveToDatabase(testId);
            gp.saveLoad.savePlayerItems(testId);

            // Clobber in-memory state and reload from Derby
            gp.calendarWeather.reset();
            gp.farmManager.clear();
            gp.shipping.reset();
            gp.player.inventory.clear();

            gp.saveLoad.loadFromDatabase(testId);

            expect(gp.calendarWeather.year == 2
                            && gp.calendarWeather.season == CalendarWeather.SUMMER
                            && gp.calendarWeather.dayOfSeason == 9
                            && gp.calendarWeather.weather == CalendarWeather.WEATHER_RAINY,
                    "Derby round-trip restores CalendarWeather year/season/day/weather");

            HoeDirtPlot reloaded = gp.farmManager.getPlot(0, 21, 31);
            expect(reloaded != null && "dewberry".equals(reloaded.cropId)
                            && reloaded.daysGrown == 4
                            && reloaded.watered
                            && reloaded.fertilizerKind == HoeDirtPlot.FERT_QUALITY,
                    "Derby round-trip restores tilled watered fertilized Dewberry plot");

            expect(gp.shipping.getQueuedCount() == 1 && gp.shipping.getQueuedValue() == 68,
                    "Derby round-trip restores queued Shipping Bin items");

            expect(gp.player.countItem("Sunturnip [Silver]") == 2,
                    "Derby round-trip restores Silver-quality Sunturnip x2");

            cleanupUser(c, testId);
        }
    }

    private static void cleanupUser(Connection c, String id) {
        String[][] targets = {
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
