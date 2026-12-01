import crafting.CraftingRecipe;
import entity.Entity;
import farming.HoeDirtPlot;
import farming.ShippingSystem;
import my2dgame.Gamepanel;
import objectclass.objArtisanPreserve;
import objectclass.objClayShard;
import objectclass.objCoal;
import objectclass.objCookedMeal;
import objectclass.objCopperBar;
import objectclass.objCopperOre;
import objectclass.objDewberry;
import objectclass.objIronBar;
import objectclass.objIslandHerb;
import objectclass.objLooseStone;
import objectclass.objPlaceableItem;
import objectclass.objSunturnip;
import objectclass.objTimber;
import objectclass.objWildBerry;
import systems.CalendarWeather;
import systems.SkillSystem;
import world.MachineNode;
import world.PlaceableNode;
import world.ShippingBinNode;
import world.SprinklerNode;
import world.StorageChestNode;

import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Arrays;

/**
 * Phase 4 deterministic headless replay suite:
 * - Crafting Menu ([B]) unlock gates, ingredient validation & exact consumption
 * - Placeable 24-slot Storage Chest quick-transfer & tool pickup guard
 * - Timed Machines (Furnace smelting & Preserve Jar 2x+50g Artisan goods: IDLE -> PROCESSING -> READY)
 * - Basic (4-cardinal) & Quality (8-surrounding) Sprinklers on day rollover
 * - Cooking & Timed Food Buffs (stat application, clean replacement without stacking, expiry revert)
 * - Derby persistence round-trip for PLAYER_PLACEABLES
 */
public class CraftingMachineReplayTest {
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        boolean runDerby = Arrays.asList(args).contains("--derby");

        testCraftingValidationUnlocksAndMenuKeys();
        testStorageChestPlacementTransferAndPickupGuard();
        testFurnaceAndPreserveJarStateMachines();
        testBasicAndQualitySprinklersOnDayRollover();
        testCookingAndTimedBuffReplaceAndExpiry();

        if (runDerby) {
            testPhase4DerbyPersistence();
        }

        System.out.println("PASS crafting-machine-replay checks=" + checks + " derby=" + runDerby);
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

    private static void testCraftingValidationUnlocksAndMenuKeys() {
        Gamepanel gp = createHeadlessGame();
        CraftingRecipe chestRec = gp.crafting.findById("storage_chest");
        CraftingRecipe qualSprinkler = gp.crafting.findById("quality_sprinkler");
        expect(chestRec != null && qualSprinkler != null, "Crafting recipes registered");

        // Missing ingredients block craft cleanly without partial consumption
        addStack(gp, new objTimber(gp), 5);
        addStack(gp, new objLooseStone(gp), 1); // need 2
        expect(!gp.crafting.craft(gp.player, chestRec), "missing 1 stone blocks Storage Chest craft");
        expect(gp.player.countItem(objTimber.objName) == 5 && gp.player.countItem(objLooseStone.objName) == 1,
                "blocked craft does not consume partial ingredients");

        // Add 2nd stone -> exact craft succeeds
        addStack(gp, new objLooseStone(gp), 1);
        int xpBefore = gp.player.skills.getXp(SkillSystem.FORAGING);
        expect(gp.crafting.craft(gp.player, chestRec), "Storage Chest crafts with exact ingredients");
        expect(gp.player.countItem(objTimber.objName) == 0 && gp.player.countItem(objLooseStone.objName) == 0,
                "craft consumes exact ingredient counts");
        expect(gp.player.countItem(objPlaceableItem.STORAGE_CHEST) == 1, "crafted Storage Chest added to inventory");
        expect(gp.player.skills.getXp(SkillSystem.FORAGING) == xpBefore + chestRec.xpReward,
                "crafting awards exact Foraging XP");

        // Skill-locked recipe (Quality Sprinkler requires Farming Lv 3)
        addStack(gp, new objCopperBar(gp), 1);
        addStack(gp, new objIronBar(gp), 1);
        addStack(gp, new objClayShard(gp), 2);
        expect(!qualSprinkler.isUnlocked(gp.player), "Quality Sprinkler is locked at Farming Lv 0");
        expect(!gp.crafting.craft(gp.player, qualSprinkler), "locked Quality Sprinkler refuses craft");
        expect(gp.player.countItem(objCopperBar.objName) == 1, "locked craft preserves ingredients");

        // Reach Farming Lv 3 -> unlocks cleanly
        gp.player.gainSkillXp(SkillSystem.FARMING, SkillSystem.LEVEL_XP[3]);
        expect(qualSprinkler.isUnlocked(gp.player), "Quality Sprinkler unlocks at Farming Lv 3");
        expect(gp.crafting.craft(gp.player, qualSprinkler), "unlocked Quality Sprinkler crafts");
        expect(gp.player.countItem(objPlaceableItem.QUALITY_SPRINKLER) == 1,
                "Quality Sprinkler added to inventory");

        // KeyHandler [B] menu open, tab switch, render & close
        gp.keyH.playState(KeyEvent.VK_B);
        expect(gp.gameState == gp.craftingState && gp.ui.craftingTab == 0, "[B] opens Crafting tab");
        gp.drawToTempScreen();
        gp.keyH.craftingState(KeyEvent.VK_D);
        expect(gp.ui.craftingTab == 1, "[D] switches to Cooking tab");
        gp.drawToTempScreen();
        gp.keyH.craftingState(KeyEvent.VK_ESCAPE);
        expect(gp.gameState == gp.playState, "[Esc] closes Crafting menu back to playState");
    }

    private static void testStorageChestPlacementTransferAndPickupGuard() {
        Gamepanel gp = createHeadlessGame();
        int tile = gp.PlayerTileSize;

        // Place a Storage Chest from hotbar onto (21, 31)
        gp.player.inventory.set(0, objPlaceableItem.forName(gp, objPlaceableItem.STORAGE_CHEST));
        gp.player.selectHotbarSlot(0);
        gp.player.worldx = 20 * tile;
        gp.player.worldy = 31 * tile;
        gp.player.direction = "right";
        expect(gp.player.startAttack(false), "placing Storage Chest from hotbar succeeds");
        PlaceableNode node = gp.placeables.getAt(0, 21, 31);
        expect(node instanceof StorageChestNode, "StorageChestNode created at (21,31)");
        StorageChestNode chest = (StorageChestNode) node;

        // Put Timber x10 in backpack slot 0, open chest, deposit & withdraw
        Entity timber = new objTimber(gp);
        timber.amount = 10;
        gp.player.inventory.set(0, timber);
        expect(chest.onInteract(gp.player) && gp.gameState == gp.chestState,
                "interacting with Storage Chest opens chestState");
        gp.drawToTempScreen();

        expect(chest.depositFromPlayer(gp.player, 0), "depositFromPlayer stores Timber x10 into chest");
        expect(chest.countItem(objTimber.objName) == 10 && gp.player.countItem(objTimber.objName) == 0,
                "chest holds Timber x10 and backpack count is 0");

        // Non-empty chest cannot be picked up with tool hit
        gp.gameState = gp.playState;
        expect(!chest.canPickUp(), "non-empty chest refuses pickup");
        chest.onToolHit(gp.player, gp.player.inventory.get(0));
        expect(gp.placeables.getAt(0, 21, 31) == chest, "non-empty chest stays placed");

        // Withdraw back to backpack -> now empty chest can be picked up cleanly
        expect(chest.withdrawToPlayer(gp.player, 0), "withdrawToPlayer returns Timber x10");
        expect(gp.player.countItem(objTimber.objName) == 10 && chest.items.isEmpty(),
                "Timber x10 returned and chest is empty");
        expect(chest.canPickUp(), "empty chest allows pickup");
        chest.onToolHit(gp.player, new objectclass.objAxe(gp));
        expect(gp.placeables.getAt(0, 21, 31) == null, "empty chest picked up from world");
        expect(gp.player.countItem(objPlaceableItem.STORAGE_CHEST) == 1,
                "picked-up Storage Chest returned to backpack");
    }

    private static void testFurnaceAndPreserveJarStateMachines() {
        Gamepanel gp = createHeadlessGame();
        MachineNode furnace = (MachineNode) gp.placeables.placeDirect(objPlaceableItem.KIND_FURNACE, 0, 22, 31);
        MachineNode jar = (MachineNode) gp.placeables.placeDirect(objPlaceableItem.KIND_PRESERVE_JAR, 0, 23, 31);
        expect(furnace.state == MachineNode.State.IDLE && jar.state == MachineNode.State.IDLE,
                "Furnace and Preserve Jar start IDLE");

        // Furnace rejects insufficient Copper Ore (only 4) or missing Coal
        Entity ore4 = new objCopperOre(gp);
        ore4.amount = 4;
        gp.player.inventory.set(0, ore4);
        gp.player.selectHotbarSlot(0);
        expect(!furnace.tryLoadInput(gp.player, gp.player.getActiveHotbarItem()),
                "Furnace rejects 4 Copper Ore (needs 5)");
        expect(furnace.state == MachineNode.State.IDLE && gp.player.countItem(objCopperOre.objName) == 4,
                "rejected smelt leaves Furnace IDLE and consumes nothing");

        // Add 1 more Copper Ore (5 total), still missing Coal
        addStack(gp, new objCopperOre(gp), 1);
        expect(!furnace.tryLoadInput(gp.player, gp.player.getActiveHotbarItem()),
                "Furnace rejects 5 Copper Ore without Coal");
        expect(furnace.state == MachineNode.State.IDLE && gp.player.countItem(objCopperOre.objName) == 5,
                "missing Coal leaves Furnace IDLE and consumes no Ore");

        // Add 1 Coal -> loads deterministically into PROCESSING
        addStack(gp, new objCoal(gp), 1);
        expect(furnace.tryLoadInput(gp.player, gp.player.getActiveHotbarItem()),
                "Furnace accepts 5 Copper Ore + 1 Coal");
        expect(furnace.state == MachineNode.State.PROCESSING
                        && furnace.ticksRemaining == MachineNode.FURNACE_COPPER_TICKS,
                "Furnace enters PROCESSING for exact FURNACE_COPPER_TICKS");
        expect(gp.player.countItem(objCopperOre.objName) == 0 && gp.player.countItem(objCoal.objName) == 0,
                "Furnace consumes exact 5 Copper Ore and 1 Coal");

        // Tick FURNACE_COPPER_TICKS - 1 -> still PROCESSING; 1 more tick -> READY
        for (int i = 0; i < MachineNode.FURNACE_COPPER_TICKS - 1; i++) {
            gp.placeables.updateAll();
        }
        expect(furnace.state == MachineNode.State.PROCESSING && furnace.ticksRemaining == 1,
                "Furnace stays PROCESSING until final tick");
        gp.placeables.updateAll();
        expect(furnace.state == MachineNode.State.READY, "Furnace transitions deterministically to READY");
        gp.drawToTempScreen();

        int miningXpBefore = gp.player.skills.getXp(SkillSystem.MINING);
        expect(furnace.onInteract(gp.player), "collecting READY Furnace succeeds");
        expect(furnace.state == MachineNode.State.IDLE, "Furnace returns to IDLE after collection");
        expect(gp.player.countItem(objCopperBar.objName) == 1, "Furnace outputs 1 Copper Bar");
        expect(gp.player.skills.getXp(SkillSystem.MINING) == miningXpBefore + 12,
                "Furnace awards +12 Mining XP");

        // Preserve Jar: 1 Sunturnip (45g base) -> Sunturnip Pickles (2*45 + 50 = 140g) overnight
        gp.player.inventory.set(0, new objSunturnip(gp, 0));
        gp.player.selectHotbarSlot(0);
        expect(jar.onInteract(gp.player) && jar.state == MachineNode.State.PROCESSING,
                "Preserve Jar accepts 1 Sunturnip and enters PROCESSING");

        // Overnight rollover finishes Preserve Jar
        gp.calendarWeather.tomorrowWeather = CalendarWeather.WEATHER_SUNNY;
        gp.advanceDay(false);
        expect(jar.state == MachineNode.State.READY, "Preserve Jar completes overnight on advanceDay");

        int farmXpBefore = gp.player.skills.getXp(SkillSystem.FARMING);
        expect(jar.onInteract(gp.player), "collecting READY Preserve Jar succeeds");
        expect(jar.state == MachineNode.State.IDLE, "Preserve Jar resets to IDLE");
        expect(gp.player.countItem(objArtisanPreserve.SUNTURNIP_PICKLES) == 1,
                "Preserve Jar outputs 1 Sunturnip Pickles");
        expect(gp.player.skills.getXp(SkillSystem.FARMING) == farmXpBefore + 12,
                "Preserve Jar awards +12 Farming XP");

        // Verify 2x + 50g price & Artisan Shipping Bin category
        Entity pickles = gp.eGenerator.getObject(objArtisanPreserve.SUNTURNIP_PICKLES);
        expect(pickles != null && pickles.sellPrice() == 140,
                "Sunturnip Pickles sell price equals 2*45 + 50 = 140g");
        ShippingBinNode bin = (ShippingBinNode) gp.worldNodes.findById("m0_shipbin");
        int slotIdx = gp.player.searchItemInInventory(objArtisanPreserve.SUNTURNIP_PICKLES);
        gp.player.inventory.set(0, gp.player.inventory.remove(slotIdx));
        gp.player.selectHotbarSlot(0);
        bin.onInteract(gp.player);
        int coinBefore = gp.player.coin;
        gp.advanceDay(false);
        ShippingSystem.DaySummary sum = gp.shipping.lastSummary;
        expect(gp.player.coin == coinBefore + 140 && sum != null && sum.artisanGold == 140,
                "Shipping Sunturnip Pickles credits +140g under Artisan category");
    }

    private static void testBasicAndQualitySprinklersOnDayRollover() {
        Gamepanel gp = createHeadlessGame();
        gp.calendarWeather.weather = CalendarWeather.WEATHER_SUNNY;
        gp.calendarWeather.tomorrowWeather = CalendarWeather.WEATHER_SUNNY;

        // Find a verified 3x3 farmable clearing on Map 0
        int cx = -1, cy = -1;
        outer:
        for (int r = 10; r < 40; r++) {
            for (int c = 10; c < 40; c++) {
                boolean allOk = true;
                for (int dc = -1; dc <= 1 && allOk; dc++) {
                    for (int dr = -1; dr <= 1 && allOk; dr++) {
                        if (!gp.farmManager.isTileFarmable(0, c + dc, r + dr)) {
                            allOk = false;
                        }
                    }
                }
                if (allOk) {
                    cx = c;
                    cy = r;
                    break outer;
                }
            }
        }
        expect(cx > 0 && cy > 0, "found a 3x3 farmable clearing on Map 0 (" + cx + "," + cy + ")");
        for (int dc = -1; dc <= 1; dc++) {
            for (int dr = -1; dr <= 1; dr++) {
                if (dc == 0 && dr == 0) continue;
                int c = cx + dc, r = cy + dr;
                gp.player.worldx = (c - 1) * gp.PlayerTileSize;
                gp.player.worldy = r * gp.PlayerTileSize;
                gp.player.direction = "right";
                gp.farmManager.tillWithHoe(gp.player, new objectclass.objHoe(gp), false);
            }
        }
        // Verify all 8 plots exist and are dry
        for (int dc = -1; dc <= 1; dc++) {
            for (int dr = -1; dr <= 1; dr++) {
                if (dc == 0 && dr == 0) continue;
                HoeDirtPlot p = gp.farmManager.getPlot(0, cx + dc, cy + dr);
                expect(p != null && !p.watered, "ring plot (" + (cx + dc) + "," + (cy + dr) + ") starts dry");
            }
        }

        // Place Basic Sprinkler at center (25, 31) -> sunny dawn waters EXACTLY 4 cardinal tiles
        PlaceableNode basic = gp.placeables.placeDirect(objPlaceableItem.KIND_BASIC_SPRINKLER, 0, cx, cy);
        expect(basic instanceof SprinklerNode, "Basic Sprinkler placed at center");
        gp.calendarWeather.tomorrowWeather = CalendarWeather.WEATHER_SUNNY;
        gp.advanceDay(false);

        int cardinalWatered = 0;
        int diagWatered = 0;
        for (int dc = -1; dc <= 1; dc++) {
            for (int dr = -1; dr <= 1; dr++) {
                if (dc == 0 && dr == 0) continue;
                HoeDirtPlot p = gp.farmManager.getPlot(0, cx + dc, cy + dr);
                boolean isCardinal = (dc == 0 || dr == 0);
                if (isCardinal && p.watered) cardinalWatered++;
                if (!isCardinal && p.watered) diagWatered++;
            }
        }
        expect(cardinalWatered == 4 && diagWatered == 0,
                "Basic Sprinkler waters exact 4 cardinal neighbors and 0 diagonals (" + cardinalWatered + "/" + diagWatered + ")");

        // Swap to Quality Sprinkler -> sunny dawn waters ALL 8 surrounding tiles
        gp.placeables.removeAt(0, cx, cy);
        gp.placeables.placeDirect(objPlaceableItem.KIND_QUALITY_SPRINKLER, 0, cx, cy);
        for (int dc = -1; dc <= 1; dc++) {
            for (int dr = -1; dr <= 1; dr++) {
                if (dc == 0 && dr == 0) continue;
                gp.farmManager.getPlot(0, cx + dc, cy + dr).watered = false;
            }
        }
        gp.calendarWeather.tomorrowWeather = CalendarWeather.WEATHER_SUNNY;
        gp.advanceDay(false);

        int allWatered = 0;
        for (int dc = -1; dc <= 1; dc++) {
            for (int dr = -1; dr <= 1; dr++) {
                if (dc == 0 && dr == 0) continue;
                if (gp.farmManager.getPlot(0, cx + dc, cy + dr).watered) allWatered++;
            }
        }
        expect(allWatered == 8, "Quality Sprinkler waters all 8 surrounding plots (" + allWatered + "/8)");
    }

    private static void testCookingAndTimedBuffReplaceAndExpiry() {
        Gamepanel gp = createHeadlessGame();
        int baseSpeed = gp.player.speed;
        int baseMaxStamina = gp.player.maxStamina;
        int baseAttack = gp.player.getAttack();
        int baseFishing = gp.player.getEffectiveFishingLevel();

        // Cook Sunturnip Soup (accepts Silver-quality Sunturnip too!) & Dewberry Tart
        addStack(gp, new objSunturnip(gp, 1), 1);
        addStack(gp, new objIslandHerb(gp), 1);
        addStack(gp, new objDewberry(gp, 0), 1);
        addStack(gp, new objWildBerry(gp), 1);

        CraftingRecipe soupRec = gp.crafting.findById("sunturnip_soup");
        CraftingRecipe tartRec = gp.crafting.findById("dewberry_tart");
        expect(gp.crafting.craft(gp.player, soupRec), "cooking Sunturnip Soup succeeds with Silver Sunturnip");
        expect(gp.crafting.craft(gp.player, tartRec), "cooking Dewberry Tart succeeds");
        expect(gp.player.fieldJournal.mealsCooked == 2, "FieldJournal records 2 cooked meals");

        // Eat Sunturnip Soup: +2 SPD, +20 MAX EN
        objCookedMeal soup = objCookedMeal.forName(gp, objCookedMeal.SUNTURNIP_SOUP);
        gp.player.stamina = 30;
        soup.use(gp.player);
        expect(gp.player.buffs.hasActiveFoodBuff(), "Sunturnip Soup activates food buff");
        expect(gp.player.speed == baseSpeed + 2, "Sunturnip Soup adds +2 Speed");
        expect(gp.player.maxStamina == baseMaxStamina + 20, "Sunturnip Soup adds +20 Max Stamina");
        gp.drawToTempScreen(); // verify HUD buff pill renders cleanly

        // Eat Dewberry Tart while Soup is still active -> cleanly REPLACES without stacking!
        objCookedMeal tart = objCookedMeal.forName(gp, objCookedMeal.DEWBERRY_TART);
        tart.use(gp.player);
        expect(gp.player.speed == baseSpeed, "new food buff reverts previous +2 Speed cleanly (no stacking)");
        expect(gp.player.maxStamina == baseMaxStamina, "new food buff reverts previous +20 Max Stamina cleanly");
        expect(gp.player.attack == baseAttack + 2 && gp.player.getEffectiveFishingLevel() == baseFishing + 2,
                "Dewberry Tart applies +2 Attack and +2 Fishing");

        // Tick down to exact expiry -> all stats revert cleanly
        int ticks = gp.player.buffs.getActiveFoodBuff().remainingTicks;
        for (int i = 0; i < ticks; i++) {
            gp.update();
        }
        expect(!gp.player.buffs.hasActiveFoodBuff(), "food buff expires cleanly at 0 remaining ticks");
        expect(gp.player.attack == baseAttack
                        && gp.player.speed == baseSpeed
                        && gp.player.maxStamina == baseMaxStamina
                        && gp.player.getEffectiveFishingLevel() == baseFishing,
                "all stats revert cleanly to base values on buff expiry");
    }

    private static void testPhase4DerbyPersistence() throws Exception {
        final String url = "jdbc:derby://localhost:1527/Player_account";
        final String user = "root";
        final String pass = "root";
        final String testId = "PHASE4_TEST_1";

        Gamepanel gp = createHeadlessGame();
        try (Connection c = DriverManager.getConnection(url, user, pass)) {
            cleanupUser(c, testId);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO USERS (PLAYERID, USERNAME, PASSWORD, USERCHARACTER) VALUES (?, 'P4USER', 'p4', 'FIGHTER')")) {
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

            // 1. Placed Storage Chest with Copper Bar x3 + Sunturnip [Gold] x2
            StorageChestNode chest = (StorageChestNode) gp.placeables.placeDirect(objPlaceableItem.KIND_CHEST, 0, 21, 31);
            Entity bars = new objCopperBar(gp);
            bars.amount = 3;
            Entity goldCrop = new objSunturnip(gp, 2);
            goldCrop.amount = 2;
            chest.addItem(bars);
            chest.addItem(goldCrop);

            // 2. Placed PROCESSING Furnace
            MachineNode furnace = (MachineNode) gp.placeables.placeDirect(objPlaceableItem.KIND_FURNACE, 0, 22, 31);
            furnace.state = MachineNode.State.PROCESSING;
            furnace.outputItemName = objIronBar.objName;
            furnace.ticksRemaining = 175;
            furnace.totalTicks = MachineNode.FURNACE_IRON_TICKS;
            furnace.outputXpSkill = SkillSystem.MINING;
            furnace.outputXp = 18;

            // 3. Placed READY Preserve Jar & Quality Sprinkler
            MachineNode jar = (MachineNode) gp.placeables.placeDirect(objPlaceableItem.KIND_PRESERVE_JAR, 0, 23, 31);
            jar.state = MachineNode.State.READY;
            jar.outputItemName = objArtisanPreserve.DEWBERRY_JAM;
            jar.outputXpSkill = SkillSystem.FARMING;
            jar.outputXp = 12;

            gp.placeables.placeDirect(objPlaceableItem.KIND_QUALITY_SPRINKLER, 0, 25, 31);

            gp.saveLoad.saveToDatabase(testId);
            gp.saveLoad.savePlayerItems(testId);

            // Wipe in-memory placeables and reload from Derby
            gp.placeables.clear();
            expect(gp.placeables.count() == 0, "cleared in-memory placeables");

            gp.saveLoad.loadFromDatabase(testId);
            expect(gp.placeables.count() == 4, "Derby round-trip restores all 4 placeables");

            StorageChestNode reloadedChest = (StorageChestNode) gp.placeables.getAt(0, 21, 31);
            expect(reloadedChest != null
                            && reloadedChest.countItem(objCopperBar.objName) == 3
                            && reloadedChest.countItem("Sunturnip [Gold]") == 2,
                    "Derby round-trip restores Storage Chest contents (Copper Bar x3, Sunturnip [Gold] x2)");

            MachineNode reloadedFurnace = (MachineNode) gp.placeables.getAt(0, 22, 31);
            expect(reloadedFurnace != null
                            && reloadedFurnace.state == MachineNode.State.PROCESSING
                            && reloadedFurnace.ticksRemaining == 175
                            && objIronBar.objName.equals(reloadedFurnace.outputItemName),
                    "Derby round-trip restores PROCESSING Furnace ticks and output");

            MachineNode reloadedJar = (MachineNode) gp.placeables.getAt(0, 23, 31);
            expect(reloadedJar != null
                            && reloadedJar.state == MachineNode.State.READY
                            && objArtisanPreserve.DEWBERRY_JAM.equals(reloadedJar.outputItemName),
                    "Derby round-trip restores READY Preserve Jar");

            SprinklerNode reloadedSprinkler = (SprinklerNode) gp.placeables.getAt(0, 25, 31);
            expect(reloadedSprinkler != null && reloadedSprinkler.qualityTier,
                    "Derby round-trip restores Quality Sprinkler");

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
