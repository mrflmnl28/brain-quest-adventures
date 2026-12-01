import Sounclass.Sounds;
import entity.Entity;
import farming.CropDefinition;
import farming.FarmManager;
import farming.HoeDirtPlot;
import my2dgame.Gamepanel;
import objectclass.PixelArtIcons;
import objectclass.WorldPixelSprites;
import objectclass.objArtisanDrink;
import objectclass.objIslandHerb;
import objectclass.objPlaceableItem;
import objectclass.objTreeResin;
import systems.CalendarWeather;
import systems.SkillSystem;
import world.CampfireScarecrowNode;
import world.MachineNode;
import world.RanchSeedStallNode;
import world.TreeNode;
import world.WorldNode;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Arrays;
import javax.imageio.ImageIO;

/**
 * Comprehensive headless replay & visual proof suite for Pillar 2 (Expanded Farming):
 * 1) 12 Seasonal Crops including multi-season Sunburst Corn (Summer+Autumn) & regrowable crops
 * 2) 3x3 Giant Crops (Cauliflower, Golden Melon, Pumpkin) — overnight merge, solid collision, 3 Axe chops -> 15-21 yield + 60 XP
 * 3) Real Crow Raids (>= 16 planted crops only!) vs Scarecrow 8.9-tile guard (crowsScared counter)
 * 4) Artisan Expansion: Keg (3x Wine / 2.25x Juice / Forest Ale), Tree Tapper (Oak Resin / Pine Tar + safe Axe pop-off),
 *    Seed Maker (1-3 matching seeds from any crop)
 * 5) Hometown Seed & Ranch Supply Stall at Map 0 (21, 22) + Derby persistence round-trip + --shots live proof
 */
public class ExpandedFarmingReplayTest {
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        boolean runDerby = Arrays.asList(args).contains("--derby");
        String shotsDir = null;
        for (int i = 0; i < args.length - 1; i++) {
            if ("--shots".equals(args[i])) shotsDir = args[i + 1];
        }

        testCatalogIconsAndSeedStall();
        testMultiSeasonAndRegrowCrops();
        testGiantCropMergeCollisionAndAxeHarvest();
        testRealCrowRaidsAndScarecrowProtection();
        testKegTapperAndSeedMaker();

        if (runDerby) {
            testDerbyPersistenceRoundTrip();
        }
        if (shotsDir != null) {
            captureVisualGate2A(shotsDir);
        }

        System.out.println("PASS expanded-farming-replay checks=" + checks + " derby=" + runDerby);
        System.exit(0);
    }

    private static void testCatalogIconsAndSeedStall() {
        Gamepanel gp = createHeadlessGame();
        expect(CropDefinition.all().size() == 12, "Exactly 12 seasonal crops registered");
        for (CropDefinition def : CropDefinition.all()) {
            expect(PixelArtIcons.get(def.iconKey, 48) != null, "Crop icon renders: " + def.iconKey);
            expect(PixelArtIcons.get(def.seedIconKey, 48) != null, "Seed icon renders: " + def.seedIconKey);
            expect(WorldPixelSprites.get(def.ripeSpriteKey, 48, 48) != null, "World ripe sprite renders: " + def.ripeSpriteKey);
            Entity seed = gp.eGenerator.getObject(def.seedItemName);
            Entity crop = gp.eGenerator.getObject(def.harvestItemName);
            expect(seed != null && seed.type == seed.type_seed, "EntityGenerator builds seed: " + def.seedItemName);
            expect(crop != null && crop.price == def.baseSellPrice, "EntityGenerator builds crop: " + def.harvestItemName);
        }

        WorldNode stall = gp.worldNodes.findById("m0_ranch_stall");
        expect(stall instanceof RanchSeedStallNode && stall.tileCol == 21 && stall.tileRow == 22,
                "Hometown Seed & Ranch Supply Stall placed at Map 0 (21, 22)");
        stall.onInteract(gp.player);
        expect(gp.gameState == gp.ranchShopState, "Interacting with stall opens ranchShopState");
        expect(gp.ui.getRanchShopOfferCount(0) >= 15, "Seed & Farm tab offers all 12 seeds + 3 fertilizers");

        gp.player.coin = 500;
        int beforeGold = gp.player.coin;
        boolean bought = gp.ui.purchaseRanchShopOffer(0, 3); // Cauliflower Seeds
        expect(bought && gp.player.coin < beforeGold, "Purchasing seeds from ranchShopState deducts gold & adds seed");
        expect(!Sounds.isMusicSlot(Sounds.SFX_CROW_CAW), "SFX_CROW_CAW is a non-music SFX slot");
    }

    private static void testMultiSeasonAndRegrowCrops() {
        Gamepanel gp = createHeadlessGame();
        gp.calendarWeather.season = CalendarWeather.SPRING;

        CropDefinition strawDef = CropDefinition.get("strawberry");
        HoeDirtPlot straw = gp.farmManager.getOrCreatePlot(0, 18, 25);
        expect(straw.plant(strawDef.id, CalendarWeather.SPRING, false), "Strawberry plants cleanly in Spring");
        for (int d = 0; d < strawDef.totalGrowDays(); d++) {
            straw.watered = true;
            straw.onNewDay(CalendarWeather.SPRING, false, d + 2, false);
        }
        expect(straw.fullyGrown && !straw.withered, "Strawberry matures in " + strawDef.totalGrowDays() + " watered Spring days");

        gp.player.worldx = 18 * gp.PlayerTileSize;
        gp.player.worldy = 24 * gp.PlayerTileSize;
        gp.player.direction = "down";
        expect(gp.farmManager.harvestAtPlayer(gp.player), "Harvesting ripe Strawberry succeeds");
        expect(straw.hasCrop() && straw.regrowCountdown == 3,
                "Strawberry stays planted and enters 3-day regrow countdown");
        for (int d = 0; d < 3; d++) {
            straw.watered = true;
            straw.onNewDay(CalendarWeather.SPRING, false, d + 10, false);
        }
        expect(straw.isReadyForHarvest(), "Strawberry regrows ripe after 3 watered days");

        // Multi-season Sunburst Corn: survives Summer -> Autumn transition, withers in Winter!
        gp.calendarWeather.season = CalendarWeather.SUMMER;
        HoeDirtPlot corn = gp.farmManager.getOrCreatePlot(0, 19, 25);
        expect(corn.plant("sunburst_corn", CalendarWeather.SUMMER, false), "Sunburst Corn plants in Summer");
        corn.watered = true;
        corn.onNewDay(CalendarWeather.AUTUMN, false, 20, false);
        expect(corn.hasCrop() && !corn.withered, "Sunburst Corn survives Summer -> Autumn transition");
        corn.onNewDay(CalendarWeather.WINTER, false, 35, false);
        expect(corn.withered, "Sunburst Corn withers in Winter without Greenhouse");
    }

    private static void testGiantCropMergeCollisionAndAxeHarvest() {
        Gamepanel gp = createHeadlessGame();
        gp.calendarWeather.season = CalendarWeather.SPRING;
        CropDefinition cauli = CropDefinition.get("cauliflower");
        for (int dr = 0; dr < 3; dr++) {
            for (int dc = 0; dc < 3; dc++) {
                HoeDirtPlot p = gp.farmManager.getOrCreatePlot(0, 14 + dc, 24 + dr);
                p.plant(cauli.id, CalendarWeather.SPRING, false);
                p.daysGrown = cauli.totalGrowDays();
                p.fullyGrown = true;
                p.watered = true;
            }
        }
        int formed = gp.farmManager.checkGiantCropMerges(gp.dayNumber, true);
        expect(formed == 1 && gp.farmManager.getGiantCrops().size() == 1,
                "3x3 fully-grown watered Cauliflower merges into 1 Giant Crop");
        FarmManager.GiantCrop gc = gp.farmManager.getGiantCrops().get(0);
        expect(gp.farmManager.checkGiantCropCollision(gc.getWorldHitbox(gp.PlayerTileSize)),
                "Giant Crop presents solid collision hitbox");

        Entity axe = gp.eGenerator.getObject("Woodcutter's Axe");
        int xpBefore = gp.player.skills.getXp(SkillSystem.FARMING);
        int cauliBefore = gp.player.countItem(cauli.harvestItemName);
        java.awt.Rectangle box = gc.getWorldHitbox(gp.PlayerTileSize);
        expect(gp.farmManager.handleGiantCropAxeSwing(gp.player, axe, box), "Axe hit 1 damages Giant Crop");
        expect(gc.hp == 2, "Giant Crop has 2 HP after 1 chop");
        expect(gp.farmManager.handleGiantCropAxeSwing(gp.player, axe, box), "Axe hit 2 damages Giant Crop");
        expect(gp.farmManager.handleGiantCropAxeSwing(gp.player, axe, box), "Axe hit 3 breaks Giant Crop");
        expect(gp.farmManager.getGiantCrops().isEmpty(), "Giant Crop removed after 3 chops");
        int gained = gp.player.countItem(cauli.harvestItemName) - cauliBefore;
        expect(gained >= 15 && gained <= 21, "Giant Crop yields 15-21 Cauliflower (got " + gained + ")");
        expect(gp.player.skills.getXp(SkillSystem.FARMING) - xpBefore == 60, "Giant Crop grants +60 Farming XP");
    }

    private static void testRealCrowRaidsAndScarecrowProtection() {
        Gamepanel gp = createHeadlessGame();
        for (int i = 0; i < 15; i++) {
            HoeDirtPlot p = gp.farmManager.getOrCreatePlot(0, 12 + (i % 5), 25 + (i / 5));
            p.plant("kale", CalendarWeather.SPRING, false);
        }
        int ateUnder16 = gp.farmManager.runRealCrowRaids(gp.dayNumber, true);
        expect(ateUnder16 == 0, "Crows NEVER raid farms with < 16 planted crops");

        gp.farmManager.getOrCreatePlot(0, 17, 25).plant("kale", CalendarWeather.SPRING, false);
        int ateUnprotected = gp.farmManager.runRealCrowRaids(gp.dayNumber, true);
        expect(ateUnprotected >= 1, "Unprotected farm with >= 16 crops experiences a Crow raid");

        for (int i = 0; i < 16; i++) {
            HoeDirtPlot p = gp.farmManager.getOrCreatePlot(0, 12 + (i % 4), 25 + (i / 4));
            if (!p.hasCrop()) p.plant("kale", CalendarWeather.SPRING, false);
        }
        CampfireScarecrowNode scarecrow = (CampfireScarecrowNode) gp.placeables.placeDirect(
                objPlaceableItem.KIND_SCARECROW, 0, 14, 26);
        int ateProtected = gp.farmManager.runRealCrowRaids(gp.dayNumber + 1, true);
        expect(ateProtected == 0 && scarecrow.crowsScared >= 1,
                "Scarecrow protects all crops within 8.9 tiles & increments crowsScared (" + scarecrow.crowsScared + ")");
    }

    private static void testKegTapperAndSeedMaker() {
        Gamepanel gp = createHeadlessGame();
        // 1. Keg: Starfruit (480g) -> Starfruit Wine (1440g = 3x!), Island Herb -> Forest Ale!
        MachineNode keg = (MachineNode) gp.placeables.placeDirect(objPlaceableItem.KIND_KEG, 0, 16, 22);
        Entity star = gp.eGenerator.getObject("Starfruit");
        gp.player.canObtainItem(star);
        gp.player.hotbarIndex = gp.player.searchItemInInventory("Starfruit");
        expect(keg.onInteract(gp.player) && keg.state == MachineNode.State.PROCESSING, "Keg loads Starfruit");
        keg.ticksRemaining = 1;
        keg.update();
        expect(keg.state == MachineNode.State.READY && "Starfruit Wine".equals(keg.outputItemName), "Keg finishes Starfruit Wine");
        expect(keg.onInteract(gp.player) && gp.player.countItem("Starfruit Wine") == 1, "Player collects Starfruit Wine");
        Entity wine = gp.eGenerator.getObject("Starfruit Wine");
        expect(wine != null && wine.price == 1440 && gp.shipping.shipItem(wine, 1) > 0,
                "Starfruit Wine sells for 1440g (3x) and ships cleanly");

        Entity herb = new objIslandHerb(gp);
        gp.player.canObtainItem(herb);
        gp.player.hotbarIndex = gp.player.searchItemInInventory(objIslandHerb.objName);
        expect(keg.onInteract(gp.player), "Keg loads Island Herb for Forest Ale");
        keg.ticksRemaining = 1;
        keg.update();
        expect(keg.state == MachineNode.State.READY && objArtisanDrink.FOREST_ALE.equals(keg.outputItemName), "Keg brews Forest Ale");
        keg.onInteract(gp.player);

        // 2. Seed Maker: Cauliflower -> 1-3 Cauliflower Seeds
        MachineNode sm = (MachineNode) gp.placeables.placeDirect(objPlaceableItem.KIND_SEED_MAKER, 0, 17, 22);
        Entity cauli = gp.eGenerator.getObject("Cauliflower");
        gp.player.canObtainItem(cauli);
        gp.player.hotbarIndex = gp.player.searchItemInInventory("Cauliflower");
        int seedsBefore = gp.player.countItem("Cauliflower Seeds");
        expect(sm.onInteract(gp.player) && sm.state == MachineNode.State.PROCESSING, "Seed Maker loads Cauliflower");
        sm.ticksRemaining = 1;
        sm.update();
        expect(sm.state == MachineNode.State.READY && "Cauliflower Seeds".equals(sm.outputItemName)
                && sm.outputQty >= 1 && sm.outputQty <= 3, "Seed Maker extracts 1-3 Cauliflower Seeds");
        sm.onInteract(gp.player);
        expect(gp.player.countItem("Cauliflower Seeds") >= seedsBefore + 1, "Player collects extracted seeds");

        // 3. Tree Tapper: mounts on mature Map 0 Tree (22, 22), yields Oak Resin after 3 days, pops off cleanly on Axe chop!
        TreeNode tree = gp.worldNodes.findMatureTreeNear(0, 22, 22);
        expect(tree != null, "Found mature TreeNode near (22, 22)");
        expect(tree.attachTapper(gp.player), "Tapper mounts cleanly onto mature TreeNode");
        for (int d = 0; d < 3; d++) {
            tree.onNewDay();
        }
        expect(tree.tapperReady, "Tapper becomes ready after 3 days");
        int resinBefore = gp.player.countItem(objTreeResin.OAK_RESIN);
        expect(tree.onInteract(gp.player) && gp.player.countItem(objTreeResin.OAK_RESIN) == resinBefore + 1,
                "Harvesting ready Tapper yields Oak Resin");
        expect(tree.hasTapper && !tree.tapperReady && tree.tapperDaysLeft == 3,
                "Tapper remains mounted and resets 3-day timer");

        int tappersBefore = gp.player.countItem(objPlaceableItem.TAPPER);
        Entity axe = gp.eGenerator.getObject("Woodcutter's Axe");
        tree.onToolHit(gp.player, axe);
        expect(!tree.hasTapper && gp.player.countItem(objPlaceableItem.TAPPER) == tappersBefore + 1,
                "Chopping a tapped tree safely pops the Tapper back into inventory");
    }

    private static void testDerbyPersistenceRoundTrip() throws Exception {
        String testId = "9802";
        try (Connection c = DriverManager.getConnection("jdbc:derby://localhost:1527/Player_account", "root", "root")) {
            cleanupUser(c, testId);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO USERS (PLAYERID, USERNAME, PASSWORD, USERCHARACTER) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, testId);
                ps.setString(2, "p2farm");
                ps.setString(3, "pw");
                ps.setString(4, "FIGHTER");
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO PLAYER_STATS (PLAYER_ID, LEVEL, MAXLIFE, LIFE, STRENGTH, DEXTERITY, EXP, NEXTLVLEXP, COIN) "
                            + "VALUES (?, 1, 6, 6, 1, 1, 0, 5, 500)")) {
                ps.setString(1, testId);
                ps.executeUpdate();
            }

            Gamepanel gp = createHeadlessGame();
            gp.player.userid = testId;
            CropDefinition pump = CropDefinition.get("pumpkin");
            for (int dr = 0; dr < 3; dr++) {
                for (int dc = 0; dc < 3; dc++) {
                    HoeDirtPlot p = gp.farmManager.getOrCreatePlot(0, 14 + dc, 24 + dr);
                    p.plant(pump.id, CalendarWeather.AUTUMN, false);
                    p.daysGrown = pump.totalGrowDays();
                    p.fullyGrown = true;
                    p.watered = true;
                }
            }
            gp.farmManager.checkGiantCropMerges(gp.dayNumber, true);
            TreeNode tree = gp.worldNodes.findMatureTreeNear(0, 22, 22);
            tree.attachTapper(gp.player);
            tree.tapperReady = true;
            CampfireScarecrowNode sc = (CampfireScarecrowNode) gp.placeables.placeDirect(
                    objPlaceableItem.KIND_SCARECROW, 0, 13, 24);
            sc.crowsScared = 4;
            gp.placeables.placeDirect(objPlaceableItem.KIND_KEG, 0, 18, 22);
            gp.player.canObtainItem(gp.eGenerator.getObject("Starfruit Wine"));
            gp.player.canObtainItem(gp.eGenerator.getObject(objTreeResin.OAK_RESIN));
            gp.saveLoad.saveToDatabase(testId);
            gp.saveLoad.savePlayerItems(testId);

            Gamepanel gp2 = createHeadlessGame();
            gp2.player.userid = testId;
            gp2.saveLoad.loadFromDatabase(testId);
            expect(gp2.farmManager.getGiantCrops().size() == 1
                            && "pumpkin".equals(gp2.farmManager.getGiantCrops().get(0).cropId),
                    "Derby round-trip restores 3x3 Giant Pumpkin");
            TreeNode tree2 = gp2.worldNodes.findMatureTreeNear(0, 22, 22);
            expect(tree2 != null && tree2.hasTapper && tree2.tapperReady,
                    "Derby round-trip restores mounted ready Tree Tapper");
            expect(gp2.player.countItem("Starfruit Wine") == 1 && gp2.player.countItem(objTreeResin.OAK_RESIN) == 1,
                    "Derby round-trip restores Starfruit Wine & Oak Resin");
            CampfireScarecrowNode sc2 = gp2.placeables.findProtectingScarecrow(0, 14, 24);
            expect(sc2 != null && sc2.crowsScared == 4, "Derby round-trip restores Scarecrow crowsScared=4");

            cleanupUser(c, testId);
        }
    }

    private static void captureVisualGate2A(String outDir) throws Exception {
        File dir = new File(outDir);
        dir.mkdirs();

        // 1. Live Seed & Ranch Supply Shop Modal at Map 0 (21, 22)
        Gamepanel gp1 = createHeadlessGame();
        gp1.player.worldx = 21 * gp1.PlayerTileSize;
        gp1.player.worldy = 23 * gp1.PlayerTileSize;
        gp1.player.direction = "up";
        gp1.player.coin = 1250;
        gp1.player.adjustCameraForMapBoundaries();
        gp1.ui.openRanchShop(0);
        gp1.ui.ranchShopCursor = 3; // Cauliflower Seeds highlighted
        gp1.drawToTempScreen();
        ImageIO.write(gp1.captureFrame(), "png", new File(dir, "live_p2_seed_shop_modal.png"));

        // 2. Live Farmyard: 3x3 Giant Cauliflower + Ripe Seasonal Crops + Keg + Seed Maker + Tapper on Tree + Stall
        // Placed on verified Map 0 pure grass tiles (cols 15..20, rows 24..28) clear of map trees!
        Gamepanel gp2 = createHeadlessGame();
        gp2.player.worldx = 19 * gp2.PlayerTileSize;
        gp2.player.worldy = 24 * gp2.PlayerTileSize;
        gp2.player.direction = "down";
        gp2.player.adjustCameraForMapBoundaries();
        CropDefinition cauli = CropDefinition.get("cauliflower");
        for (int dr = 0; dr < 3; dr++) {
            for (int dc = 0; dc < 3; dc++) {
                HoeDirtPlot p = gp2.farmManager.getOrCreatePlot(0, 15 + dc, 24 + dr);
                p.plant(cauli.id, CalendarWeather.SPRING, false);
                p.daysGrown = cauli.totalGrowDays();
                p.fullyGrown = true;
                p.watered = true;
            }
        }
        gp2.farmManager.checkGiantCropMerges(gp2.dayNumber, true);

        String[] sampleCrops = {"kale", "strawberry", "hot_pepper", "sunburst_corn", "starfruit", "cranberry", "pumpkin", "sweet_gem_berry"};
        for (int i = 0; i < sampleCrops.length; i++) {
            HoeDirtPlot p = gp2.farmManager.getOrCreatePlot(0, 15 + (i % 4), 27 + (i / 4));
            CropDefinition cd = CropDefinition.get(sampleCrops[i]);
            p.plant(cd.id, CalendarWeather.SPRING, true);
            p.daysGrown = cd.totalGrowDays();
            p.fullyGrown = true;
            p.watered = true;
        }
        gp2.placeables.placeDirect(objPlaceableItem.KIND_KEG, 0, 18, 23);
        gp2.placeables.placeDirect(objPlaceableItem.KIND_SEED_MAKER, 0, 19, 23);
        gp2.placeables.placeDirect(objPlaceableItem.KIND_SCARECROW, 0, 19, 25);
        TreeNode t = gp2.worldNodes.findMatureTreeNear(0, 22, 22);
        if (t != null) {
            t.attachTapper(gp2.player);
            t.tapperReady = true;
        }
        gp2.drawToTempScreen();
        ImageIO.write(gp2.captureFrame(), "png", new File(dir, "live_p2_giant_crops_and_machines.png"));
    }

    private static Gamepanel createHeadlessGame() {
        Gamepanel gp = new Gamepanel();
        gp.setupgame();
        gp.gameState = gp.playState;
        gp.currentMap = 0;
        gp.player.worldx = 20 * gp.PlayerTileSize;
        gp.player.worldy = 23 * gp.PlayerTileSize;
        gp.player.adjustCameraForMapBoundaries();
        return gp;
    }

    private static void cleanupUser(Connection c, String id) {
        String[][] targets = {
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
