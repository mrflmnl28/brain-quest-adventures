import entity.Entity;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import javax.imageio.ImageIO;
import my2dgame.Gamepanel;
import objectclass.objAnimalProduct;
import objectclass.objGoldBar;
import objectclass.objMilkPail;
import objectclass.objPlaceableItem;
import objectclass.objWateringCan;
import ranch.FarmAnimal;
import ranch.PetCompanion;
import ranch.RanchManager;
import systems.CalendarWeather;
import systems.SkillSystem;
import world.MachineNode;

/**
 * Headless verification + Derby persistence + Live Visual Gate #2B for Pillar 3:
 * Coop & Barn buildings, White/Brown Chickens & Cows, Hay vs Grazing, Petting,
 * Milk Pail, Mayonnaise Machine & Cheese Press, Loyal Dog/Cat Pet & Water Bowl.
 */
public class RanchAnimalsPetReplayTest {
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        boolean withDerby = false;
        String shotsDir = null;
        for (int i = 0; i < args.length; i++) {
            if ("--derby".equals(args[i])) withDerby = true;
            if ("--shots".equals(args[i]) && i + 1 < args.length) shotsDir = args[++i];
        }

        testBuildingsAnimalsAndLimits();
        testGrazingHayPettingMilkPailAndLargeProducts();
        testMayoMachineCheesePressAndShipping();
        testPetFollowBowlAndFiveHeartGift();

        if (withDerby) {
            testDerbyPersistenceRoundTrip();
        }
        if (shotsDir != null) {
            captureVisualGate2B(shotsDir);
        }
        System.out.println("RanchAnimalsPetReplayTest PASS (checks=" + checks + " derby=" + withDerby + ")");
    }

    private static void testBuildingsAnimalsAndLimits() {
        Gamepanel gp = createHeadlessGame();
        gp.player.coin = 8000;
        gp.ui.openRanchShop(1);
        expect(gp.ui.getRanchShopOfferCount(1) == 10, "Ranch & Pet tab exposes 10 offers");

        // Cannot buy animals before building Coop/Barn
        expect(!gp.ranch.buyChicken(gp.player, false), "Cannot buy Chicken before building Coop");
        expect(!gp.ranch.buyCow(gp.player, false), "Cannot buy Cow before building Barn");

        // Build Coop (800g) & Barn (1500g)
        int coinsBefore = gp.player.coin;
        expect(gp.ui.purchaseRanchShopOffer(1, 0), "Purchase Chicken Coop succeeds");
        expect(gp.ranch.coopBuilt && gp.worldNodes.findById("m0_ranch_coop") != null,
                "Coop built and world node registered");
        expect(gp.ui.purchaseRanchShopOffer(1, 1), "Purchase Dairy Barn succeeds");
        expect(gp.ranch.barnBuilt && gp.worldNodes.findById("m0_ranch_barn") != null,
                "Barn built and world node registered");
        expect(gp.player.coin == coinsBefore - RanchManager.COOP_COST - RanchManager.BARN_COST,
                "Exact gold deducted for Coop + Barn");

        // Buy 4 Chickens (2 white, 2 brown) and verify 5th blocked
        expect(gp.ranch.buyChicken(gp.player, false), "Chicken #1 White");
        expect(gp.ranch.buyChicken(gp.player, true), "Chicken #2 Brown");
        expect(gp.ranch.buyChicken(gp.player, false), "Chicken #3 White");
        expect(gp.ranch.buyChicken(gp.player, true), "Chicken #4 Brown");
        expect(!gp.ranch.buyChicken(gp.player, false), "Coop caps cleanly at 4 Chickens");

        // Buy 4 Cows (2 white, 2 brown) and verify 5th blocked
        expect(gp.ranch.buyCow(gp.player, false), "Cow #1 White");
        expect(gp.ranch.buyCow(gp.player, true), "Cow #2 Brown");
        expect(gp.ranch.buyCow(gp.player, false), "Cow #3 White");
        expect(gp.ranch.buyCow(gp.player, true), "Cow #4 Brown");
        expect(!gp.ranch.buyCow(gp.player, true), "Barn caps cleanly at 4 Cows");

        // Buy Milk Pail & Hay Pack
        expect(gp.ui.purchaseRanchShopOffer(1, 6), "Buy Milk Pail succeeds");
        expect(gp.player.countItem(objMilkPail.objName) == 1, "Milk Pail enters inventory");
        int hayBefore = gp.ranch.hayStock;
        expect(gp.ui.purchaseRanchShopOffer(1, 7), "Buy Hay Pack x5 succeeds");
        expect(gp.ranch.hayStock == hayBefore + 5, "Hay Silo increases by 5");
    }

    private static void testGrazingHayPettingMilkPailAndLargeProducts() {
        Gamepanel gp = createHeadlessGame();
        gp.player.coin = 5000;
        gp.ranch.buildCoop(gp.player);
        gp.ranch.buildBarn(gp.player);
        gp.ranch.buyChicken(gp.player, false);
        gp.ranch.buyCow(gp.player, true);
        gp.ranch.buyMilkPail(gp.player);

        FarmAnimal hen = gp.ranch.animals.get(0);
        FarmAnimal cow = gp.ranch.animals.get(1);
        int hayStart = gp.ranch.hayStock;

        // Sunny Spring rollover -> outdoor grazing (0 Hay used!), produces Egg & Milk
        gp.ranch.onNewDay(CalendarWeather.SPRING, false);
        expect(gp.ranch.hayStock == hayStart, "Sunny Spring grazing consumes 0 Hay");
        expect(hen.fedToday && objAnimalProduct.EGG.equals(hen.productReady), "Sunny hen lays normal Egg");
        expect(cow.fedToday && objAnimalProduct.MILK.equals(cow.productReady), "Sunny cow produces normal Milk");

        // Pet hen & collect Egg via [Enter] interaction
        int farmXpBefore = gp.player.skills.getXp(SkillSystem.FARMING);
        int friendBefore = hen.friendship;
        expect(hen.onInteract(gp.player), "Interacting with hen pets and collects Egg");
        expect(hen.pettedToday && hen.friendship >= friendBefore + 20, "Petting raises friendship +20");
        expect(!hen.hasReadyProduct(), "Egg collected from hen");
        expect(gp.player.skills.getXp(SkillSystem.FARMING) > farmXpBefore, "Petting + Egg collection grants Farming XP");
        expect(hasBaseItem(gp, objAnimalProduct.EGG), "Player received Egg in backpack");

        // Milk cow via Milk Pail hotbar action
        gp.player.worldx = cow.worldx;
        gp.player.worldy = cow.worldy + gp.PlayerTileSize * 0.6;
        gp.player.direction = "up";
        gp.player.hotbarIndex = gp.player.searchItemInInventory(objMilkPail.objName);
        int stamBefore = gp.player.stamina;
        expect(gp.player.startAttack(false), "Milk Pail hotbar swing milks adjacent Cow");
        expect(!cow.hasReadyProduct(), "Milk collected from cow");
        expect(gp.player.stamina < stamBefore, "Milking spends Farming stamina");
        expect(hasBaseItem(gp, objAnimalProduct.MILK), "Player received Milk in backpack");

        // Rainy Spring rollover -> consumes 2 Hay (1 per animal)
        gp.ranch.onNewDay(CalendarWeather.SPRING, true);
        expect(gp.ranch.hayStock == hayStart - 2, "Rainy day consumes 1 Hay per animal");
        expect(hen.hasReadyProduct() && cow.hasReadyProduct(), "Hay-fed animals still produce on rainy days");

        // Winter with 0 Hay -> animals go hungry and produce nothing
        hen.productReady = "";
        cow.productReady = "";
        gp.ranch.hayStock = 0;
        gp.ranch.onNewDay(CalendarWeather.WINTER, false);
        expect(!hen.fedToday && !cow.fedToday, "Winter with 0 Hay leaves animals unfed");
        expect(!hen.hasReadyProduct() && !cow.hasReadyProduct(), "Unfed animals do not produce");

        // 3+ Hearts (friendship >= 600) -> Large Egg & Large Milk!
        hen.friendship = 640;
        cow.friendship = 640;
        gp.ranch.hayStock = 4;
        gp.ranch.onNewDay(CalendarWeather.WINTER, false);
        expect(objAnimalProduct.LARGE_EGG.equals(hen.productReady), "3+ Heart hen lays Large Egg");
        expect(objAnimalProduct.LARGE_MILK.equals(cow.productReady), "3+ Heart cow produces Large Milk");
    }

    private static void testMayoMachineCheesePressAndShipping() {
        Gamepanel gp = createHeadlessGame();
        expect(gp.crafting.getRecipesForTab(0).size() >= 21, "Crafting includes Mayo Machine (19) & Cheese Press (20)");

        // Mayonnaise Machine: Egg -> Mayonnaise, Large Egg -> Mayonnaise [Gold]
        MachineNode mayoM = (MachineNode) gp.placeables.placeDirect(objPlaceableItem.KIND_MAYO_MACHINE, 0, 15, 23);
        gp.player.canObtainItem(new objAnimalProduct(gp, objAnimalProduct.EGG, 0));
        gp.player.hotbarIndex = gp.player.searchItemInInventory(objAnimalProduct.EGG);
        expect(mayoM.onInteract(gp.player) && mayoM.state == MachineNode.State.PROCESSING,
                "Mayonnaise Machine loads Egg");
        mayoM.ticksRemaining = 1;
        mayoM.update();
        expect(mayoM.state == MachineNode.State.READY && objAnimalProduct.MAYONNAISE.equals(mayoM.outputItemName),
                "Egg churns into Mayonnaise");
        expect(mayoM.onInteract(gp.player) && gp.player.countItem(objAnimalProduct.MAYONNAISE) == 1,
                "Collect Mayonnaise from machine");

        gp.player.canObtainItem(new objAnimalProduct(gp, objAnimalProduct.LARGE_EGG, 0));
        gp.player.hotbarIndex = gp.player.searchItemInInventory(objAnimalProduct.LARGE_EGG);
        expect(mayoM.onInteract(gp.player), "Mayonnaise Machine loads Large Egg");
        mayoM.onNewDay();
        expect(mayoM.state == MachineNode.State.READY
                && (objAnimalProduct.MAYONNAISE + " [Gold]").equals(mayoM.outputItemName),
                "Large Egg churns into Gold Mayonnaise");
        mayoM.onInteract(gp.player);

        // Cheese Press: Milk -> Cheese, Large Milk -> Cheese [Gold]
        MachineNode cheeseP = (MachineNode) gp.placeables.placeDirect(objPlaceableItem.KIND_CHEESE_PRESS, 0, 16, 23);
        gp.player.canObtainItem(new objAnimalProduct(gp, objAnimalProduct.LARGE_MILK, 0));
        gp.player.hotbarIndex = gp.player.searchItemInInventory(objAnimalProduct.LARGE_MILK);
        expect(cheeseP.onInteract(gp.player), "Cheese Press loads Large Milk");
        cheeseP.ticksRemaining = 1;
        cheeseP.update();
        expect(cheeseP.state == MachineNode.State.READY
                && (objAnimalProduct.CHEESE + " [Gold]").equals(cheeseP.outputItemName),
                "Large Milk presses into Gold Cheese");
        cheeseP.onInteract(gp.player);

        // Shipping bin categories: Gold Cheese = Artisan, Egg = Farming
        Entity goldCheese = gp.eGenerator.getObject(objAnimalProduct.CHEESE + " [Gold]");
        Entity rawEgg = gp.eGenerator.getObject(objAnimalProduct.EGG);
        expect("Artisan".equals(gp.shipping.classifyCategory(goldCheese)), "Gold Cheese ships as Artisan");
        expect("Farming".equals(gp.shipping.classifyCategory(rawEgg)), "Egg ships as Farming");
        expect(goldCheese.sellPrice() == Math.round(230 * 1.5f), "Gold Cheese sells for 345g (1.5x)");
    }

    private static void testPetFollowBowlAndFiveHeartGift() {
        Gamepanel gp = createHeadlessGame();
        expect(gp.ranch.adoptPet(gp.player, PetCompanion.DOG), "Adopt Golden Farm Dog free");
        expect(gp.ranch.pet.adopted && "Biscuit".equals(gp.ranch.pet.name) && !gp.ranch.pet.collision,
                "Dog Biscuit adopted and strictly non-blocking");

        // Follow AI closes distance on outdoor Map 0
        gp.ranch.pet.worldx = 16 * gp.PlayerTileSize;
        gp.ranch.pet.worldy = 23 * gp.PlayerTileSize;
        gp.player.worldx = 20 * gp.PlayerTileSize;
        gp.player.worldy = 23 * gp.PlayerTileSize;
        double distBefore = Math.hypot(gp.player.worldx - gp.ranch.pet.worldx, gp.player.worldy - gp.ranch.pet.worldy);
        for (int i = 0; i < 45; i++) gp.ranch.update();
        double distAfter = Math.hypot(gp.player.worldx - gp.ranch.pet.worldx, gp.player.worldy - gp.ranch.pet.worldy);
        expect(distAfter < distBefore, "Loyal Pet follows player smoothly outdoors");

        // Watering Can facing Pet Bowl (23, 22) fills bowl & gives +25 friendship
        gp.player.worldx = 23 * gp.PlayerTileSize;
        gp.player.worldy = 23 * gp.PlayerTileSize;
        gp.player.direction = "up";
        objWateringCan can = null;
        for (Entity e : gp.player.inventory) {
            if (e instanceof objWateringCan) { can = (objWateringCan) e; break; }
        }
        expect(can != null, "Player starts with Watering Can");
        int friendBefore = gp.ranch.pet.friendship;
        int res = gp.farmManager.useWateringCan(gp.player, can, false);
        expect(res > 0 && gp.ranch.petBowlFilled && gp.ranch.pet.friendship == friendBefore + 25,
                "Watering Pet Bowl fills bowl and adds +25 pet friendship");

        // 5-Heart (1000) milestone brings one-time Gold Bar x2 gift!
        int goldBefore = gp.player.countItem(objGoldBar.objName);
        gp.ranch.pet.friendship = 985;
        gp.ranch.pet.pettedToday = false;
        gp.ranch.pet.onInteract(gp.player);
        expect(gp.ranch.pet.getHearts() == 5 && gp.ranch.pet.maxHeartGiftClaimed,
                "Pet hits 5 Hearts and flags max-heart gift claimed");
        expect(gp.player.countItem(objGoldBar.objName) == goldBefore + 2,
                "5-Heart Pet delivers Gold Bar x2 gift");
    }

    private static void testDerbyPersistenceRoundTrip() throws Exception {
        String testId = "9803";
        try (Connection c = DriverManager.getConnection("jdbc:derby://localhost:1527/Player_account", "root", "root")) {
            cleanupUser(c, testId);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO USERS (PLAYERID, USERNAME, PASSWORD, USERCHARACTER) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, testId);
                ps.setString(2, "p3ranch");
                ps.setString(3, "pw");
                ps.setString(4, "FIGHTER");
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO PLAYER_STATS (PLAYER_ID, LEVEL, MAXLIFE, LIFE, STRENGTH, DEXTERITY, EXP, NEXTLVLEXP, COIN) "
                            + "VALUES (?, 1, 6, 6, 1, 1, 0, 5, 4500)")) {
                ps.setString(1, testId);
                ps.executeUpdate();
            }

            Gamepanel gp = createHeadlessGame();
            gp.player.userid = testId;
            gp.player.coin = 4500;
            gp.ranch.buildCoop(gp.player);
            gp.ranch.buildBarn(gp.player);
            gp.ranch.buyChicken(gp.player, true);
            gp.ranch.buyCow(gp.player, false);
            gp.ranch.animals.get(0).friendship = 720;
            gp.ranch.animals.get(0).productReady = objAnimalProduct.LARGE_EGG;
            gp.ranch.hayStock = 19;
            gp.ranch.adoptPet(gp.player, PetCompanion.CAT);
            gp.ranch.pet.friendship = 840;
            gp.ranch.petBowlFilled = true;
            gp.player.canObtainItem(new objMilkPail(gp));
            gp.player.canObtainItem(new objAnimalProduct(gp, objAnimalProduct.CHEESE, 2));
            gp.saveLoad.saveToDatabase(testId);
            gp.saveLoad.savePlayerItems(testId);

            Gamepanel gp2 = createHeadlessGame();
            gp2.player.userid = testId;
            gp2.saveLoad.loadFromDatabase(testId);
            expect(gp2.ranch.coopBuilt && gp2.ranch.barnBuilt, "Derby restores built Coop & Barn");
            expect(gp2.worldNodes.findById("m0_ranch_coop") != null && gp2.worldNodes.findById("m0_ranch_barn") != null,
                    "Derby syncs Coop & Barn WorldNodes cleanly");
            expect(gp2.ranch.animals.size() == 2 && gp2.ranch.countChickens() == 1 && gp2.ranch.countCows() == 1,
                    "Derby restores Chickens & Cows");
            expect(gp2.ranch.animals.get(0).friendship == 720
                    && objAnimalProduct.LARGE_EGG.equals(gp2.ranch.animals.get(0).productReady),
                    "Derby restores animal hearts & ready Large Egg");
            expect(gp2.ranch.hayStock == 19 && gp2.ranch.petBowlFilled, "Derby restores Hay stock & Pet Bowl");
            expect(gp2.ranch.pet.adopted && PetCompanion.CAT.equals(gp2.ranch.pet.species) && gp2.ranch.pet.friendship == 840,
                    "Derby restores adopted Cat Mochi & friendship");
            expect(gp2.player.countItem(objMilkPail.objName) == 1
                    && gp2.player.countItem(objAnimalProduct.CHEESE + " [Gold]") == 1,
                    "Derby restores Milk Pail & Gold Cheese inventory items");

            cleanupUser(c, testId);
        }
    }

    private static void captureVisualGate2B(String outDir) throws Exception {
        File dir = new File(outDir);
        dir.mkdirs();

        // 1. Live Map 0 West Meadow: Coop, Barn, White/Brown Chickens & Cows, Golden Dog, Mayo Machine & Cheese Press
        Gamepanel gp1 = createHeadlessGame();
        gp1.player.coin = 9000;
        gp1.ranch.buildCoop(gp1.player);
        gp1.ranch.buildBarn(gp1.player);
        gp1.ranch.buyChicken(gp1.player, false);
        gp1.ranch.buyChicken(gp1.player, true);
        gp1.ranch.buyCow(gp1.player, false);
        gp1.ranch.buyCow(gp1.player, true);
        // Position neatly across the open meadow in front of Coop (14,17) and Barn (18,17)
        gp1.ranch.animals.get(0).worldx = 13.8 * gp1.PlayerTileSize;
        gp1.ranch.animals.get(0).worldy = 18.4 * gp1.PlayerTileSize;
        gp1.ranch.animals.get(0).productReady = objAnimalProduct.EGG;
        gp1.ranch.animals.get(1).worldx = 15.2 * gp1.PlayerTileSize;
        gp1.ranch.animals.get(1).worldy = 18.8 * gp1.PlayerTileSize;
        gp1.ranch.animals.get(2).worldx = 17.6 * gp1.PlayerTileSize;
        gp1.ranch.animals.get(2).worldy = 18.5 * gp1.PlayerTileSize;
        gp1.ranch.animals.get(2).productReady = objAnimalProduct.MILK;
        gp1.ranch.animals.get(3).worldx = 19.3 * gp1.PlayerTileSize;
        gp1.ranch.animals.get(3).worldy = 18.8 * gp1.PlayerTileSize;
        gp1.placeables.placeDirect(objPlaceableItem.KIND_MAYO_MACHINE, 0, 16, 17);
        gp1.placeables.placeDirect(objPlaceableItem.KIND_CHEESE_PRESS, 0, 17, 17);
        gp1.player.worldx = 16.5 * gp1.PlayerTileSize;
        gp1.player.worldy = 19.3 * gp1.PlayerTileSize;
        gp1.player.direction = "up";
        gp1.ranch.adoptPet(gp1.player, PetCompanion.DOG);
        gp1.ranch.pet.worldx = 15.5 * gp1.PlayerTileSize;
        gp1.ranch.pet.worldy = 19.5 * gp1.PlayerTileSize;
        gp1.ranch.pet.sitting = true;
        gp1.player.adjustCameraForMapBoundaries();
        gp1.drawToTempScreen();
        ImageIO.write(gp1.captureFrame(), "png", new File(dir, "live_p3_ranch_meadow.png"));

        // 2. Live Ranch & Pet Shop Tab Modal (Tab 1)
        Gamepanel gp2 = createHeadlessGame();
        gp2.player.coin = 3200;
        gp2.ranch.buildCoop(gp2.player);
        gp2.ranch.buildBarn(gp2.player);
        gp2.player.worldx = 21 * gp2.PlayerTileSize;
        gp2.player.worldy = 23 * gp2.PlayerTileSize;
        gp2.player.direction = "up";
        gp2.player.adjustCameraForMapBoundaries();
        gp2.ui.openRanchShop(1);
        gp2.ui.ranchShopCursor = 4; // White Dairy Cow highlighted
        gp2.drawToTempScreen();
        ImageIO.write(gp2.captureFrame(), "png", new File(dir, "live_p3_ranch_shop_tab.png"));

        // 3. Live Hub Row 22: Watered Pet Bowl + Sitting Tabby Cat + Seed & Ranch Stall
        Gamepanel gp3 = createHeadlessGame();
        gp3.ranch.adoptPet(gp3.player, PetCompanion.CAT);
        gp3.ranch.petBowlFilled = true;
        gp3.player.worldx = 22 * gp3.PlayerTileSize;
        gp3.player.worldy = 23.2 * gp3.PlayerTileSize;
        gp3.player.direction = "up";
        gp3.ranch.pet.worldx = 23.2 * gp3.PlayerTileSize;
        gp3.ranch.pet.worldy = 23.1 * gp3.PlayerTileSize;
        gp3.ranch.pet.sitting = true;
        gp3.ranch.pet.heartFxTicks = 40;
        gp3.player.adjustCameraForMapBoundaries();
        gp3.drawToTempScreen();
        ImageIO.write(gp3.captureFrame(), "png", new File(dir, "live_p3_pet_bowl_hub.png"));
    }

    private static boolean hasBaseItem(Gamepanel gp, String baseName) {
        for (Entity e : gp.player.inventory) {
            if (e != null && e.name != null && e.name.startsWith(baseName)) return true;
        }
        return false;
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
