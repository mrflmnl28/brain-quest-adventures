import entity.Entity;
import farming.CropDefinition;
import farming.HoeDirtPlot;
import farming.ShippingSystem;
import guild.MonsterSlayerGuild;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.HashSet;
import java.util.Set;
import javax.imageio.ImageIO;
import mining.MineFloor;
import my2dgame.Gamepanel;
import objectclass.objAnimalProduct;
import objectclass.objAxe;
import objectclass.objCoal;
import objectclass.objCopperOre;
import objectclass.objGeode;
import objectclass.objGoldBar;
import objectclass.objHardwood;
import objectclass.objMineGem;
import objectclass.objPickaxe;
import objectclass.objPlaceableItem;
import objectclass.objShellfish;
import objectclass.objStardrop;
import objectclass.objTimber;
import objectclass.objTreeResin;
import objectclass.objWildBerry;
import ranch.FarmAnimal;
import ranch.PetCompanion;
import restoration.RestorationWing;
import systems.CalendarWeather;
import systems.LuckSystem;
import systems.ProfessionSystem;
import systems.SkillSystem;
import world.CrabPotNode;
import world.ForageNode;
import world.TreeNode;

/**
 * Headless verification + Derby persistence + Live Visual Gate #2D for Pillar 5:
 * - Deterministic 5-tier Daily Luck (Neutral strictly on Year 1 Spring Day 1)
 * - All 5 skills x Lv 5 & Lv 10 branching Professions (30 specializations) & dual-card Picker modal
 * - Read-time Combat professions (NEVER mutating raw player.speed!)
 * - 5 Permanent one-time Stardrop milestones (+34 Max Energy each: 100 -> 270 EN)
 */
public class ProfessionsLuckStardropReplayTest {
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        boolean withDerby = false;
        String shotsDir = null;
        for (int i = 0; i < args.length; i++) {
            if ("--derby".equals(args[i])) withDerby = true;
            if ("--shots".equals(args[i]) && i + 1 < args.length) shotsDir = args[++i];
        }

        testDailyLuckSystem();
        testAll30ProfessionsAndGameplayEffects();
        testFiveStardropsAndMaxEnergy();

        if (withDerby) {
            testDerbyPersistenceRoundTrip();
        }
        if (shotsDir != null) {
            captureVisualGate2D(shotsDir);
        }
        System.out.println("ProfessionsLuckStardropReplayTest PASS (checks=" + checks + " derby=" + withDerby + ")");
    }

    private static void testDailyLuckSystem() {
        LuckSystem luck = new LuckSystem();
        expect(luck.getTier() == LuckSystem.TIER_NEUTRAL && luck.getDailyLuck() == 0.0,
                "Initial luck is Neutral (0.0)");

        // Year 1 Spring Day 1 must ALWAYS be strictly Neutral so baseline replay suites never flake!
        luck.rollForDay(1, CalendarWeather.SPRING, 1, 1);
        expect(luck.getTier() == LuckSystem.TIER_NEUTRAL && luck.getDailyLuck() == 0.0,
                "Year 1 Spring Day 1 forces strictly Neutral daily luck");

        Set<Integer> seenTiers = new HashSet<>();
        boolean sawPos = false, sawNeg = false;
        for (int d = 2; d <= 40; d++) {
            int season = ((d - 1) / 14) % 4;
            int dom = 1 + ((d - 1) % 14);
            luck.rollForDay(1, season, dom, d);
            seenTiers.add(luck.getTier());
            if (luck.getDailyLuck() > 0.0) sawPos = true;
            if (luck.getDailyLuck() < 0.0) sawNeg = true;
        }
        expect(seenTiers.size() == 5 && sawPos && sawNeg,
                "Rolling across days deterministically covers all 5 Luck tiers");

        luck.reset();
        expect(luck.getTier() == LuckSystem.TIER_NEUTRAL && luck.getDailyLuck() == 0.0,
                "Luck reset restores Neutral (0.0)");
    }

    private static void testAll30ProfessionsAndGameplayEffects() {
        // 1. Validate full 5 x (2 Lv5 + 4 Lv10) = 30 distinct Profession Definitions
        Set<String> allIds = new HashSet<>();
        for (int s = 0; s < SkillSystem.SKILL_COUNT; s++) {
            ProfessionSystem.ProfessionDef[] lv5Pair = ProfessionSystem.optionsFor(s, 5, null);
            expect(lv5Pair != null && lv5Pair.length == 2, "Skill " + s + " exposes 2 Lv-5 professions");
            for (ProfessionSystem.ProfessionDef p5 : lv5Pair) {
                expect(allIds.add(p5.id), "Unique Lv-5 id: " + p5.id);
                ProfessionSystem.ProfessionDef[] lv10Pair = ProfessionSystem.optionsFor(s, 10, p5.id);
                expect(lv10Pair != null && lv10Pair.length == 2, "Lv-5 " + p5.id + " branches into 2 Lv-10 options");
                for (ProfessionSystem.ProfessionDef p10 : lv10Pair) {
                    expect(allIds.add(p10.id) && p5.id.equals(p10.parentId),
                            "Unique Lv-10 child " + p10.id + " under " + p5.id);
                }
            }
        }
        expect(allIds.size() == 30, "Exactly 30 distinct Skill Professions exist across 5 skills");

        // 2. Farming professions: Tiller, Artisan, Rancher, Agriculturist, Coopmaster & UI dual-card Picker
        Gamepanel gp = createHeadlessGame();
        gp.player.skills.gainXp(SkillSystem.FARMING, 16000); // reach Lv 10
        expect(gp.professions.hasPendingChoice(gp.player), "Pending Lv-5 Farming choice unlocked");
        expect(gp.ui.openProfessionPicker() && gp.gameState == gp.professionState,
                "openProfessionPicker enters professionState");
        gp.ui.professionChoiceCursor = 1; // choose Tiller
        expect(gp.ui.confirmProfessionChoice() && gp.professions.has("tiller"),
                "Dual-card picker chooses Tiller and advances cleanly to Lv-10 branch");
        expect(gp.gameState == gp.professionState, "Remains in professionState when queued Lv-10 choice exists");
        gp.ui.professionChoiceCursor = 0; // choose Artisan
        expect(gp.ui.confirmProfessionChoice() && gp.professions.has("artisan"),
                "Dual-card picker chooses Artisan and closes back to playState");
        expect(gp.gameState == gp.playState, "Picker closes to playState after no pending choices left");

        Entity pump = gp.eGenerator.getObject("Pumpkin");
        int basePump = pump.sellPrice();
        expect(ShippingSystem.applyProfessionPriceBonus(pump, basePump, gp.professions) == Math.round(basePump * 1.10),
                "Tiller adds +10% crop shipping value");

        Entity wine = gp.eGenerator.getObject("Starfruit Wine");
        int baseWine = wine.sellPrice();
        expect(ShippingSystem.applyProfessionPriceBonus(wine, baseWine, gp.professions) == Math.round(baseWine * 1.40),
                "Artisan adds +40% Wine shipping value");

        Entity cheese = gp.eGenerator.getObject(objAnimalProduct.CHEESE);
        int baseCheese = cheese.sellPrice();
        expect(ShippingSystem.applyProfessionPriceBonus(cheese, baseCheese, gp.professions) == Math.round(baseCheese * 1.40),
                "Artisan adds +40% Cheese shipping value");

        // Agriculturist reduces required growth days on newly planted crops
        Gamepanel gpAg = createHeadlessGame();
        gpAg.professions.chooseProfession(gpAg.player, SkillSystem.FARMING, 5, "tiller");
        gpAg.professions.chooseProfession(gpAg.player, SkillSystem.FARMING, 10, "agriculturist");
        HoeDirtPlot pAg = gpAg.farmManager.getOrCreatePlot(0, 15, 25);
        gpAg.player.worldx = 15 * gpAg.PlayerTileSize;
        gpAg.player.worldy = 24 * gpAg.PlayerTileSize;
        gpAg.player.direction = "down";
        CropDefinition cauli = CropDefinition.get("cauliflower");
        expect(gpAg.farmManager.plantSeed(gpAg.player, gpAg.eGenerator.getObject(cauli.seedItemName)),
                "Plant Cauliflower with Agriculturist");
        expect(pAg.requiredDays < cauli.totalGrowDays(),
                "Agriculturist speeds up crop growth (" + pAg.requiredDays + " < " + cauli.totalGrowDays() + ")");

        // Rancher (+20% Animal Product) & Coopmaster (+30 petting pts)
        Gamepanel gpRanch = createHeadlessGame();
        gpRanch.professions.chooseProfession(gpRanch.player, SkillSystem.FARMING, 5, "rancher");
        gpRanch.professions.chooseProfession(gpRanch.player, SkillSystem.FARMING, 10, "coopmaster");
        Entity egg = gpRanch.eGenerator.getObject(objAnimalProduct.EGG);
        expect(ShippingSystem.applyProfessionPriceBonus(egg, egg.sellPrice(), gpRanch.professions) == Math.round(egg.sellPrice() * 1.20),
                "Rancher adds +20% Egg shipping value");
        FarmAnimal hen = new FarmAnimal(gpRanch, "h1", FarmAnimal.SPECIES_WHITE_CHICKEN, "Hen", 14, 18);
        int fBefore = hen.friendship;
        hen.onInteract(gpRanch.player);
        expect(hen.friendship == fBefore + 30, "Coopmaster gives +30 friendship on daily petting");

        // 3. Foraging professions: Forester, Lumberjack, Tapper, Botanist, Tracker
        Gamepanel gpFor = createHeadlessGame();
        gpFor.professions.chooseProfession(gpFor.player, SkillSystem.FORAGING, 5, "forester");
        gpFor.professions.chooseProfession(gpFor.player, SkillSystem.FORAGING, 10, "lumberjack");
        TreeNode tree = new TreeNode(gpFor, "test_t1", 0, 16, 25, TreeNode.STAGE_MATURE);
        Entity axe = gpFor.eGenerator.getObject(objAxe.objName);
        tree.health = 2;
        int timberBefore = countTotalWorldAndInv(gpFor, objTimber.objName);
        int hwBefore = countTotalWorldAndInv(gpFor, objHardwood.objName);
        tree.onToolHit(gpFor.player, axe);
        expect(countTotalWorldAndInv(gpFor, objTimber.objName) >= timberBefore + 5,
                "Forester boosts felled tree Timber by +25% (5+ logs)");
        expect(countTotalWorldAndInv(gpFor, objHardwood.objName) >= hwBefore + 1,
                "Lumberjack drops bonus Hardwood when felling mature tree");

        Gamepanel gpTap = createHeadlessGame();
        gpTap.professions.chooseProfession(gpTap.player, SkillSystem.FORAGING, 5, "forester");
        gpTap.professions.chooseProfession(gpTap.player, SkillSystem.FORAGING, 10, "tapper");
        TreeNode tapTree = new TreeNode(gpTap, "test_tap", 0, 16, 25, TreeNode.STAGE_MATURE);
        expect(tapTree.tapperCycleDays() == 2, "Tapper reduces tree tapper cycle from 3d to 2d");
        Entity resin = gpTap.eGenerator.getObject(objTreeResin.OAK_RESIN);
        expect(ShippingSystem.applyProfessionPriceBonus(resin, resin.sellPrice(), gpTap.professions) == Math.round(resin.sellPrice() * 1.25),
                "Tapper boosts Oak Resin sell value by +25%");

        Gamepanel gpBot = createHeadlessGame();
        gpBot.professions.chooseProfession(gpBot.player, SkillSystem.FORAGING, 5, "gatherer");
        gpBot.professions.chooseProfession(gpBot.player, SkillSystem.FORAGING, 10, "botanist");
        ForageNode fn = new ForageNode(gpBot, "test_fn", 0, 16, 25, objWildBerry.objName);
        fn.onInteract(gpBot.player);
        expect(gpBot.player.countItem(objWildBerry.objName + " [Gold]") >= 1,
                "Botanist yields Gold quality wild forage");
        expect("Foraging".equals(ShippingSystem.classifyCategory(gpBot.eGenerator.getObject(objWildBerry.objName + " [Gold]"))),
                "Gold Wild Berry ships under Foraging category");

        // 4. Mining professions: Miner, Prospector, Geologist, Excavator, Blacksmith, Gemologist
        Gamepanel gpMine = createHeadlessGame();
        gpMine.professions.chooseProfession(gpMine.player, SkillSystem.MINING, 5, "miner");
        gpMine.professions.chooseProfession(gpMine.player, SkillSystem.MINING, 10, "blacksmith");
        gpMine.mine.enterFloor(1);
        Entity pick = new objPickaxe(gpMine, 1);
        int cuBefore = gpMine.player.countItem(objCopperOre.objName);
        gpMine.mine.strikeRock(gpMine.player, pick, new MineFloor.MineRock(5, 5, MineFloor.RockKind.COPPER_VEIN, 0, 1));
        expect(gpMine.player.countItem(objCopperOre.objName) >= cuBefore + 3,
                "Miner grants +1 extra ore per copper vein (3+ Copper Ore)");
        Entity gBar = gpMine.eGenerator.getObject(objGoldBar.objName);
        expect(ShippingSystem.applyProfessionPriceBonus(gBar, gBar.sellPrice(), gpMine.professions) == Math.round(gBar.sellPrice() * 1.50),
                "Blacksmith boosts Gold Bar sell value by +50%");

        Gamepanel gpMine2 = createHeadlessGame();
        gpMine2.professions.chooseProfession(gpMine2.player, SkillSystem.MINING, 5, "miner");
        gpMine2.professions.chooseProfession(gpMine2.player, SkillSystem.MINING, 10, "prospector");
        gpMine2.mine.enterFloor(11);
        int coalBefore = gpMine2.player.countItem(objCoal.objName);
        gpMine2.mine.strikeRock(gpMine2.player, new objPickaxe(gpMine2, 1),
                new MineFloor.MineRock(5, 5, MineFloor.RockKind.DENSE_BOULDER, 1, 1));
        expect(gpMine2.player.countItem(objCoal.objName) == coalBefore + 2,
                "Prospector doubles Coal drops from Boulders");

        Gamepanel gpGem = createHeadlessGame();
        gpGem.professions.chooseProfession(gpGem.player, SkillSystem.MINING, 5, "geologist");
        gpGem.professions.chooseProfession(gpGem.player, SkillSystem.MINING, 10, "gemologist");
        Entity ruby = gpGem.eGenerator.getObject(objMineGem.RUBY);
        expect(ShippingSystem.applyProfessionPriceBonus(ruby, ruby.sellPrice(), gpGem.professions) == Math.round(ruby.sellPrice() * 1.30),
                "Gemologist boosts Ruby sell value by +30%");

        // 5. Fishing professions: Fisher, Angler, Trapper, Luremaster, Mariner
        Gamepanel gpFish = createHeadlessGame();
        gpFish.professions.chooseProfession(gpFish.player, SkillSystem.FISHING, 5, "fisher");
        gpFish.professions.chooseProfession(gpFish.player, SkillSystem.FISHING, 10, "angler");
        Entity tuna = gpFish.eGenerator.getObject("Azure Tuna");
        expect(ShippingSystem.applyProfessionPriceBonus(tuna, tuna.sellPrice(), gpFish.professions) == Math.round(tuna.sellPrice() * 1.50),
                "Angler boosts Azure Tuna sell value by +50%");

        Gamepanel gpTrap = createHeadlessGame();
        gpTrap.professions.chooseProfession(gpTrap.player, SkillSystem.FISHING, 5, "trapper");
        gpTrap.professions.chooseProfession(gpTrap.player, SkillSystem.FISHING, 10, "mariner");
        CrabPotNode potMar = new CrabPotNode(gpTrap, 0, 38, 46);
        boolean sawTrash = false;
        for (int d = 1; d <= 30; d++) {
            gpTrap.dayNumber = d;
            potMar.state = CrabPotNode.State.BAITED;
            potMar.onNewDay();
            if (objShellfish.DRIFTWOOD.equals(potMar.caughtItemName)) sawTrash = true;
        }
        expect(!sawTrash, "Mariner guarantees 0% Driftwood trash over 30 Crab Pot days");
        gpTrap.professions.reset();
        gpTrap.professions.chooseProfession(gpTrap.player, SkillSystem.FISHING, 5, "trapper");
        gpTrap.professions.chooseProfession(gpTrap.player, SkillSystem.FISHING, 10, "luremaster");
        CrabPotNode potLure = new CrabPotNode(gpTrap, 0, 38, 46);
        potLure.state = CrabPotNode.State.EMPTY;
        potLure.onNewDay();
        expect(potLure.state == CrabPotNode.State.READY && !potLure.caughtItemName.isEmpty(),
                "Luremaster catches shellfish overnight even when Crab Pot is unbaited");
        int fXpBefore = gpTrap.player.skills.getXp(SkillSystem.FISHING);
        potLure.onInteract(gpTrap.player);
        expect(gpTrap.player.skills.getXp(SkillSystem.FISHING) == fXpBefore + 10,
                "Trapper doubles Crab Pot harvest Fishing XP (10 XP)");

        // 6. Combat professions: Read-time stats & NEVER mutate raw player.speed!
        Gamepanel gpC1 = createHeadlessGame();
        int spdBefore = gpC1.player.speed;
        int hpBefore = gpC1.player.maxLife;
        int atkBefore = gpC1.player.getAttack();
        expect(gpC1.professions.chooseProfession(gpC1.player, SkillSystem.COMBAT, 5, "fighter"), "Choose Fighter Lv 5");
        expect(gpC1.player.maxLife == hpBefore + 2 && gpC1.player.getAttack() > atkBefore,
                "Fighter adds +2 Max HP and +10% Attack");
        int atkFighter = gpC1.player.getAttack();
        expect(gpC1.professions.chooseProfession(gpC1.player, SkillSystem.COMBAT, 10, "brute"), "Choose Brute Lv 10");
        expect(gpC1.player.getAttack() > atkFighter && gpC1.player.speed == spdBefore,
                "Brute boosts Attack further & NEVER mutates raw player.speed");

        Gamepanel gpC2 = createHeadlessGame();
        int defBefore = gpC2.player.getDefense();
        gpC2.professions.chooseProfession(gpC2.player, SkillSystem.COMBAT, 5, "fighter");
        gpC2.professions.chooseProfession(gpC2.player, SkillSystem.COMBAT, 10, "defender");
        expect(gpC2.player.maxLife == hpBefore + 6 && gpC2.player.getDefense() == defBefore + 1,
                "Fighter + Defender grant +6 Max HP total and +1 Defense");

        Gamepanel gpC3 = createHeadlessGame();
        gpC3.professions.chooseProfession(gpC3.player, SkillSystem.COMBAT, 5, "scout");
        gpC3.professions.chooseProfession(gpC3.player, SkillSystem.COMBAT, 10, "desperado");
        expect(Math.abs(gpC3.player.getProfessionCritBonus() - 0.15) < 0.001,
                "Scout grants +15% crit chance bonus");
        expect(Math.abs(gpC3.player.getProfessionCritDamageMultiplier() - 2.0) < 0.001,
                "Desperado grants 2.0x critical damage multiplier");
    }

    private static void testFiveStardropsAndMaxEnergy() {
        Gamepanel gp = createHeadlessGame();
        expect(gp.player.maxStamina == 100 && gp.professions.stardropsConsumed == 0,
                "Starter player begins with 100 Max Energy & 0 Stardrops");

        // Trigger all 5 one-time Stardrop milestones
        gp.mine.highestFloorReached = 30; // 1. Mine Floor 30
        for (RestorationWing w : gp.restoration.getWings()) {
            w.completed = true; // 2. 5/5 Restoration Wings
        }
        for (MonsterSlayerGuild.SlayerGoal g : gp.guild.getGoals()) {
            g.progress = g.target; // 3. 6/6 Monster Slayer Goals
        }
        gp.player.skills.gainXp(SkillSystem.FISHING, 2200);
        gp.player.fieldJournal.fishCaught = 6; // 4. Master Angler (Fishing Lv 5 & 6+ fish)
        gp.ranch.adoptPet(gp.player, PetCompanion.DOG);
        gp.ranch.pet.friendship = 1000; // 5. 5-Heart Pet/Animal bond

        int granted = gp.professions.checkAndGrantMilestones(gp.player);
        expect(granted == 5 && gp.player.countItem(objStardrop.objName) == 5,
                "All 5 permanent Stardrop milestones award exactly 5 Stardrops");
        expect(gp.professions.checkAndGrantMilestones(gp.player) == 0,
                "Repeat milestone checks are strictly idempotent (0 extra Stardrops)");

        // Consume all 5 Stardrops -> 100 -> 270 Max Energy
        for (int i = 0; i < 5; i++) {
            int slot = gp.player.searchItemInInventory(objStardrop.objName);
            expect(slot != 999, "Stardrop #" + (i + 1) + " present in backpack");
            gp.player.hotbarIndex = slot;
            gp.player.stamina = 10;
            gp.player.attackCooldown = 0;
            expect(gp.player.startAttack(false), "Consume Stardrop #" + (i + 1) + " via hotbar use");
            int expectedMax = 100 + (i + 1) * objStardrop.ENERGY_BONUS;
            expect(gp.player.maxStamina == expectedMax && gp.player.stamina == expectedMax,
                    "Stardrop #" + (i + 1) + " permanently raises & refills Max EN to " + expectedMax);
        }
        expect(gp.professions.stardropsConsumed == 5 && gp.player.maxStamina == 270,
                "5 Stardrops reach exact 270 Max Energy cap cleanly");
    }

    private static void testDerbyPersistenceRoundTrip() throws Exception {
        String testId = "9805";
        try (Connection c = DriverManager.getConnection("jdbc:derby://localhost:1527/Player_account", "root", "root")) {
            cleanupUser(c, testId);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO USERS (PLAYERID, USERNAME, PASSWORD, USERCHARACTER) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, testId);
                ps.setString(2, "p5mast");
                ps.setString(3, "pw");
                ps.setString(4, "FIGHTER");
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO PLAYER_STATS (PLAYER_ID, LEVEL, MAXLIFE, LIFE, STRENGTH, DEXTERITY, EXP, NEXTLVLEXP, COIN) "
                            + "VALUES (?, 1, 6, 6, 1, 1, 0, 5, 3000)")) {
                ps.setString(1, testId);
                ps.executeUpdate();
            }

            Gamepanel gp = createHeadlessGame();
            gp.player.userid = testId;
            gp.player.skills.gainXp(SkillSystem.FARMING, 16000);
            gp.player.skills.gainXp(SkillSystem.FISHING, 16000);
            gp.professions.chooseProfession(gp.player, SkillSystem.FARMING, 5, "tiller");
            gp.professions.chooseProfession(gp.player, SkillSystem.FARMING, 10, "artisan");
            gp.professions.chooseProfession(gp.player, SkillSystem.FISHING, 5, "fisher");
            gp.professions.chooseProfession(gp.player, SkillSystem.FISHING, 10, "angler");
            for (int i = 0; i < 5; i++) {
                new objStardrop(gp).use(gp.player);
            }
            gp.mine.highestFloorReached = 30;
            gp.professions.checkAndGrantMilestones(gp.player); // records mine_30 milestone
            gp.saveLoad.saveToDatabase(testId);
            gp.saveLoad.savePlayerItems(testId);

            Gamepanel gp2 = createHeadlessGame();
            gp2.player.userid = testId;
            gp2.saveLoad.loadFromDatabase(testId);
            expect(gp2.professions.has("tiller") && gp2.professions.has("artisan")
                            && gp2.professions.has("fisher") && gp2.professions.has("angler"),
                    "Derby round-trip restores all chosen Lv-5 & Lv-10 Professions");
            expect(gp2.professions.stardropsConsumed == 5 && gp2.player.maxStamina == 270,
                    "Derby round-trip restores stardropsConsumed=5 and Max Energy=270");
            expect(gp2.professions.getGrantedStardropMilestones().contains(ProfessionSystem.STAR_MINE_30),
                    "Derby round-trip restores granted Stardrop milestones without re-granting");

            cleanupUser(c, testId);
        }
    }

    private static void captureVisualGate2D(String outDir) throws Exception {
        File dir = new File(outDir);
        dir.mkdirs();

        // 1. Dual-Card Level 10 Farming Profession Picker Modal (Artisan vs Agriculturist)
        Gamepanel gp1 = createHeadlessGame();
        gp1.player.skills.gainXp(SkillSystem.FARMING, 15500);
        gp1.professions.chooseProfession(gp1.player, SkillSystem.FARMING, 5, "tiller");
        gp1.ui.openProfessionPicker();
        gp1.drawToTempScreen();
        ImageIO.write(gp1.captureFrame(), "png", new File(dir, "live_p5_profession_picker.png"));

        // 2. Journal [Q] -> SKILLS Tab showing Daily Luck, Stardrops (3/5, 202 EN), Badges & Pending [P]!
        Gamepanel gp2 = createHeadlessGame();
        gp2.player.skills.gainXp(SkillSystem.FARMING, 15500);
        gp2.player.skills.gainXp(SkillSystem.FORAGING, 2400);
        gp2.player.skills.gainXp(SkillSystem.MINING, 2250);
        gp2.player.skills.gainXp(SkillSystem.FISHING, 15500);
        gp2.player.skills.gainXp(SkillSystem.COMBAT, 2300);
        gp2.professions.chooseProfession(gp2.player, SkillSystem.FARMING, 5, "tiller");
        gp2.professions.chooseProfession(gp2.player, SkillSystem.FARMING, 10, "artisan");
        gp2.professions.chooseProfession(gp2.player, SkillSystem.FORAGING, 5, "forester");
        gp2.professions.chooseProfession(gp2.player, SkillSystem.FISHING, 5, "fisher");
        gp2.professions.chooseProfession(gp2.player, SkillSystem.FISHING, 10, "angler");
        gp2.professions.chooseProfession(gp2.player, SkillSystem.COMBAT, 5, "fighter");
        // Leave Mining Lv 5 pending so "[P] CHOOSE PROFESSION!" displays brightly!
        gp2.luck.setTier(LuckSystem.TIER_VERY_HAPPY);
        for (int i = 0; i < 3; i++) {
            new objStardrop(gp2).use(gp2.player);
        }
        gp2.ui.showQuestLog = true;
        gp2.ui.journalTab = 1;
        gp2.drawToTempScreen();
        ImageIO.write(gp2.captureFrame(), "png", new File(dir, "live_p5_journal_skills_luck.png"));
    }

    private static int countTotalWorldAndInv(Gamepanel gp, String itemName) {
        int total = gp.player.countItem(itemName);
        for (Entity e : gp.obj[gp.currentMap]) {
            if (e != null && itemName.equals(e.name)) {
                total += e.stackable ? Math.max(1, e.amount) : 1;
            }
        }
        return total;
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
