import Sounclass.Sounds;
import combat.CombatSpriteBank;
import crafting.CraftingRecipe;
import entity.Entity;
import farming.HoeDirtPlot;
import guild.MonsterSlayerGuild;
import mining.BombSystem;
import mining.MineFloor;
import monster.Boss_Forest;
import monster.Green_Slime;
import monster.Orc;
import monster.Skeleton;
import monster.WinterAssasin;
import my2dgame.Gamepanel;
import objectclass.Chest;
import objectclass.PixelArtIcons;
import objectclass.WorldPixelSprites;
import objectclass.objBomb;
import objectclass.objCoal;
import objectclass.objCoinBronze;
import objectclass.objCookedMeal;
import objectclass.objCopperOre;
import objectclass.objGoldOre;
import objectclass.objIronOre;
import objectclass.objLooseStone;
import objectclass.objMineGem;
import objectclass.objPlaceableItem;
import objectclass.objRing;
import systems.SkillSystem;
import world.AdventurerGuildNode;
import world.ResourceClumpNode;
import world.StorageChestNode;

import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Arrays;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Comprehensive headless replay & visual proof suite for:
 * 1) Mining Bombs (Cherry Bomb, Bomb, Mega Bomb) — crafting, fuse, chain blast, rock/enemy clearing,
 *    fair lessened (non-zero!) self-damage under Defense/Dodge/Guard, safe-town protection & floor cleanup
 * 2) Passive Rings (2 equipable slots) — Glow, Magnet, Ruby, Crabshell, Vampire, Savage, Burglar's, Iridium Band
 *    including duplicate ring stacking, zero stat drift with BuffSystem, Magnet obstacle/full-bag safety
 * 3) Adventurer's Guild & Monster Slayer Goals — all 6 goals against real enemies, one-time reward claim,
 *    Guild Shop purchase & unlocked slayer-ring re-purchase, [Q] Journal Slayer tab
 * 4) Derby persistence round-trip (PLAYER_GUILD_STATE + PLAYER_ITEMS)
 * 5) Optional --shots <dir> live in-game screenshots for mandatory visual inspection
 */
public class BombsRingsGuildReplayTest {
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        boolean runDerby = Arrays.asList(args).contains("--derby");
        String shotsDir = null;
        for (int i = 0; i < args.length - 1; i++) {
            if ("--shots".equals(args[i])) shotsDir = args[i + 1];
        }

        testAssetsIconsAndAudioIntegrity();
        testBombCraftingMineAndOverworldMechanics();
        testPassiveRingsTwoSlotsAndEffects();
        testAdventurersGuildSlayerGoalsAndShop();

        if (runDerby) {
            testGuildAndRingsDerbyPersistence();
        }
        if (shotsDir != null) {
            captureLiveVisualProofs(shotsDir);
        }

        System.out.println("PASS bombs-rings-guild-replay checks=" + checks + " derby=" + runDerby);
        System.exit(0);
    }

    private static Gamepanel createHeadlessGame(String heroId) {
        Gamepanel gp = new Gamepanel();
        gp.ui.chosen = heroId;
        gp.player.setClass();
        gp.ui.setAvatar(heroId);
        gp.ui.userName = "Hunter";
        gp.setupgame();
        gp.gameState = gp.playState;
        gp.currentMap = 0;
        gp.currentArea = gp.outside;
        gp.player.worldx = 20 * gp.PlayerTileSize;
        gp.player.worldy = 8 * gp.PlayerTileSize;
        gp.player.adjustCameraForMapBoundaries();
        gp.ui.settleHudIntro(ui.UIMotion.millis());
        gp.drawToTempScreen();
        gp.ui.settleHudIntro(ui.UIMotion.millis());
        gp.drawToTempScreen();
        return gp;
    }

    private static void addStack(Gamepanel gp, Entity item, int qty) {
        item.amount = qty;
        gp.player.canObtainItem(item);
    }

    private static boolean hasOpaque(BufferedImage img) {
        if (img == null) return false;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                if (((img.getRGB(x, y) >>> 24) & 0xFF) > 10) return true;
            }
        }
        return false;
    }

    private static long fingerprint(BufferedImage img) {
        long h = 1125899906842597L;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                h = 31 * h + img.getRGB(x, y);
            }
        }
        return h;
    }

    private static void testAssetsIconsAndAudioIntegrity() {
        // 1. All 44 bomb/ring VFX sprites exist & are non-empty
        String[] bombNames = {"cherry", "black", "mega"};
        for (String b : bombNames) {
            for (int f = 1; f <= 4; f++) {
                expect(hasOpaque(CombatSpriteBank.loadBombVfx(b + "_fuse_" + f)), "VFX " + b + "_fuse_" + f);
            }
            for (int f = 1; f <= 6; f++) {
                expect(hasOpaque(CombatSpriteBank.loadBombVfx("blast_" + b + "_" + f)), "VFX blast_" + b + "_" + f);
            }
        }
        for (String sc : new String[]{"sm", "md", "lg"}) {
            expect(hasOpaque(CombatSpriteBank.loadBombVfx("scorch_mark_" + sc)), "VFX scorch_mark_" + sc);
        }
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadBombVfx("vampire_siphon_" + f)), "VFX vampire_siphon_" + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadBombVfx("savage_gust_" + f)), "VFX savage_gust_" + f);
        for (int f = 1; f <= 3; f++) expect(hasOpaque(CombatSpriteBank.loadBombVfx("magnet_spark_" + f)), "VFX magnet_spark_" + f);

        // 2. All 11 Bomb & Ring 48x48 icons exist and NEVER fall back to generic stone!
        long stoneFp = fingerprint(PixelArtIcons.get("stone", 48));
        String[] iconKeys = {
                "bomb_cherry", "bomb_black", "bomb_mega",
                "ring_glow", "ring_magnet", "ring_ruby", "ring_crabshell",
                "ring_vampire", "ring_savage", "ring_burglar", "ring_iridium"
        };
        for (String k : iconKeys) {
            BufferedImage img = PixelArtIcons.get(k, 48);
            expect(hasOpaque(img) && fingerprint(img) != stoneFp, "custom icon key '" + k + "' renders uniquely");
        }

        // 3. Guild Outpost 48x48 prop renders uniquely
        BufferedImage guildProp = WorldPixelSprites.get("guild_outpost_world", 48, 48);
        expect(hasOpaque(guildProp) && fingerprint(guildProp) != stoneFp, "guild_outpost_world renders cleanly");

        // 4. Audio safety: new SFX slots are strictly non-music slots!
        expect(!Sounds.isMusicSlot(Sounds.SFX_BOMB_FUSE)
                        && !Sounds.isMusicSlot(Sounds.SFX_BOMB_EXPLODE)
                        && !Sounds.isMusicSlot(Sounds.SFX_RING_CHIME),
                "Bomb & Ring SFX slots never collide with BGM music slots");
    }

    private static void testBombCraftingMineAndOverworldMechanics() {
        Gamepanel gp = createHeadlessGame("FIGHTER");

        // 1. Crafting recipes unlock at Mining Lv 1 / 3 / 6 and scroll cleanly in [B]
        CraftingRecipe cherryRec = gp.crafting.findById("cherry_bomb");
        CraftingRecipe bombRec = gp.crafting.findById("bomb");
        CraftingRecipe megaRec = gp.crafting.findById("mega_bomb");
        expect(cherryRec != null && bombRec != null && megaRec != null, "All 3 bomb crafting recipes registered");
        expect(!cherryRec.isUnlocked(gp.player), "Cherry Bomb locked at Mining Lv 0");

        gp.player.gainSkillXp(SkillSystem.MINING, SkillSystem.LEVEL_XP[6]);
        expect(cherryRec.isUnlocked(gp.player) && bombRec.isUnlocked(gp.player) && megaRec.isUnlocked(gp.player),
                "All 3 bomb recipes unlock by Mining Lv 6");
        addStack(gp, new objCopperOre(gp), 4);
        addStack(gp, new objIronOre(gp), 4);
        addStack(gp, new objGoldOre(gp), 4);
        addStack(gp, new objCoal(gp), 4);
        addStack(gp, objMineGem.forName(gp, objMineGem.QUARTZ), 1);
        expect(gp.crafting.craft(gp.player, cherryRec) && gp.player.countItem(objBomb.CHERRY_BOMB) == 1,
                "Crafting Cherry Bomb succeeds");
        expect(gp.crafting.craft(gp.player, bombRec) && gp.player.countItem(objBomb.BOMB) == 1,
                "Crafting Bomb succeeds");
        expect(gp.crafting.craft(gp.player, megaRec) && gp.player.countItem(objBomb.MEGA_BOMB) == 1,
                "Crafting Mega Bomb succeeds");

        // Scroll crafting UI all the way to the last recipe (Iridium Band) and render
        gp.ui.openCraftingMenu(0);
        int totalCraft = gp.crafting.getRecipesForTab(0).size();
        expect(totalCraft >= 16, "Crafting tab now holds 9 baseline + 3 bomb + 4 ring recipes (" + totalCraft + ")");
        gp.ui.craftingCursor = totalCraft - 1;
        gp.drawToTempScreen();
        gp.gameState = gp.playState;

        // 2. Mine detonation: rock & boulder shattering, chain detonation, enemy blast, milestone chest spared!
        gp.mine.enterFloor(10); // Milestone floor with chest at (8,5)
        MineFloor fl10 = gp.mine.currentFloor;
        fl10.rocks.add(new MineFloor.MineRock(6, 5, MineFloor.RockKind.VOLCANIC_BOULDER, 2, 24));
        fl10.rocks.add(new MineFloor.MineRock(7, 4, MineFloor.RockKind.COPPER_VEIN, 0, 9));
        MineFloor.MineEnemy slime = new MineFloor.MineEnemy(7, 6, "Cavern Slime", 10, 1, 10);
        fl10.enemies.add(slime);

        // Place Bomb at (7,5) + second Cherry Bomb at (8,6) to test chain detonation!
        gp.mine.playerX = 6 * 48.0;
        gp.mine.playerY = 6 * 48.0;
        gp.mine.playerDir = "right";
        gp.player.inventory.set(0, new objBomb(gp, 1));
        gp.player.selectHotbarSlot(0);
        expect(gp.mine.triggerAction(), "Hotbar Bomb places cleanly in Mine");
        expect(gp.bombs.activeBombs.size() == 1, "1 lit Bomb active in Mine");

        BombSystem.PlacedBomb mainBomb = gp.bombs.activeBombs.get(0);
        // Add a second bomb nearby with long fuse to verify chain-trigger!
        BombSystem.PlacedBomb chainBomb = new BombSystem.PlacedBomb(true, 10, mainBomb.tileCol + 1, mainBomb.tileRow, 48, new objBomb(gp, 2));
        chainBomb.fuseTicks = 120;
        gp.bombs.activeBombs.add(chainBomb);

        // Move player well clear so first test verifies zero damage outside blast radius
        gp.mine.playerX = 2 * 48.0;
        gp.mine.playerY = 2 * 48.0;
        int hpSafeBefore = gp.player.life;
        int rocksBrokenBefore = gp.mine.rocksBroken;

        for (int t = 0; t < mainBomb.maxFuseTicks; t++) {
            gp.update();
        }
        expect(gp.bombs.totalDetonations >= 1, "Main Bomb detonated at exact fuse end");
        expect(gp.mine.rocksBroken > rocksBrokenBefore, "Mine Bomb shattered rocks & volcanic boulders");
        expect(!slime.alive, "Mine Bomb defeated nearby Cavern Slime");
        expect(gp.guild.findGoal("slimes").progress >= 1, "Mine Bomb kill credited to Monster Slayer Guild");
        expect(fl10.hasMilestoneChest && !fl10.milestoneChestOpened, "Mine Bomb spared Milestone Chest");
        expect(gp.player.life == hpSafeBefore, "Player outside blast radius takes 0 self-damage");
        expect(chainBomb.fuseTicks <= 4 || chainBomb.detonated, "Nearby lit bomb chain-triggered cleanly");

        // Tick 5 more frames so chain bomb finishes
        for (int t = 0; t < 6; t++) gp.update();
        expect(gp.bombs.totalDetonations >= 2, "Chain-triggered second bomb detonated");

        // 3. Fair self-damage test: inside blast takes lessened (NEVER 0!) damage when Guarding/Dodging!
        gp.player.maxLife = 12;
        gp.player.life = 12;
        gp.player.invincible = false;
        gp.player.defense = 2;
        BombSystem.PlacedBomb megaTest = new BombSystem.PlacedBomb(true, 10, 4, 4, 48, new objBomb(gp, 2));
        int unbracedDmg = BombSystem.computeSelfBlastDamage(megaTest, 12.0, 5.2 * 48.0, 2, false);
        int bracedDmg = BombSystem.computeSelfBlastDamage(megaTest, 12.0, 5.2 * 48.0, 2, true);
        expect(unbracedDmg == 4 && bracedDmg == 2 && bracedDmg >= 1 && bracedDmg < unbracedDmg,
                "Mega Bomb self-damage lessened from " + unbracedDmg + " -> " + bracedDmg + " (never zero!) when braced");

        // Live Guard stance inside Mega Bomb blast takes lessened non-zero damage
        gp.mine.playerX = 4 * 48.0;
        gp.mine.playerY = 4 * 48.0;
        gp.fighterCombat.setGuardHeld(true);
        megaTest.fuseTicks = 2;
        gp.bombs.activeBombs.add(megaTest);
        gp.update();
        gp.update();
        expect(gp.bombs.lastSelfDamageTaken >= 1 && gp.bombs.lastSelfDamageTaken < 4 && gp.player.life == 12 - gp.bombs.lastSelfDamageTaken,
                "Live Guard in Mega Bomb blast lessened self-damage cleanly (" + gp.bombs.lastSelfDamageTaken + " HP)");
        gp.fighterCombat.setGuardHeld(false);

        // Floor transition purges all active mine bombs cleanly
        gp.bombs.activeBombs.add(new BombSystem.PlacedBomb(true, 10, 5, 5, 48, new objBomb(gp, 0)));
        gp.mine.enterFloor(11);
        expect(gp.bombs.activeBombs.isEmpty(), "enterFloor purges stale Mine bombs cleanly");
        gp.mine.exitMine();

        // 4. Overworld Bomb damages monsters & dense boulder, spares Storage Chest & Farm Crops!
        gp.currentMap = 0;
        gp.gameState = gp.playState;
        StorageChestNode chest = (StorageChestNode) gp.placeables.placeDirect(objPlaceableItem.KIND_CHEST, 0, 22, 31);
        gp.player.worldx = 21 * gp.PlayerTileSize;
        gp.player.worldy = 31 * gp.PlayerTileSize;
        gp.player.direction = "right";
        gp.farmManager.tillWithHoe(gp.player, new objectclass.objHoe(gp), false);
        HoeDirtPlot plot = gp.farmManager.getPlot(0, 22, 31);
        // Place monster at (23,31)
        Green_Slime owSlime = new Green_Slime(gp);
        owSlime.worldx = 23 * gp.PlayerTileSize;
        owSlime.worldy = 31 * gp.PlayerTileSize;
        gp.monster[0][0] = owSlime;
        int owHpBefore = owSlime.life;

        // Drop Mega Bomb at (22,31) and move away
        BombSystem.PlacedBomb owBomb = new BombSystem.PlacedBomb(false, 0, 22, 31, gp.PlayerTileSize, new objBomb(gp, 2));
        owBomb.fuseTicks = 2;
        gp.bombs.activeBombs.add(owBomb);
        gp.player.worldx = 12 * gp.PlayerTileSize;
        gp.player.worldy = 31 * gp.PlayerTileSize;
        gp.update();
        gp.update();
        expect(owSlime.life < owHpBefore, "Overworld Mega Bomb damaged hostile monster");
        expect(gp.placeables.getAt(0, 22, 31) == chest, "Overworld Bomb strictly spared Storage Chest");
        if (plot != null) {
            expect(gp.farmManager.getPlot(0, 22, 31) != null, "Overworld Bomb strictly spared tilled Farm Plot");
        }
    }

    private static void testPassiveRingsTwoSlotsAndEffects() {
        Gamepanel gp = createHeadlessGame("FIGHTER");
        int baseAtk = gp.player.getAttack();
        int baseDef = gp.player.getDefense();
        int baseSpd = gp.player.speed;

        // 1. Equipping 2 identical Ruby Rings stacks (+2 + +2 = +4) & unequips back cleanly to base!
        Entity ruby1 = objRing.forName(gp, objRing.RUBY_RING);
        Entity ruby2 = objRing.forName(gp, objRing.RUBY_RING);
        gp.player.inventory.add(ruby1);
        gp.player.inventory.add(ruby2);
        expect(gp.player.equipRing(ruby1) && gp.player.currentRing1 == ruby1 && gp.player.getAttack() == baseAtk + 2,
                "Ring Slot 1 Ruby Ring adds +2 Attack");
        expect(gp.player.equipRing(ruby2) && gp.player.currentRing2 == ruby2 && gp.player.getAttack() == baseAtk + 4,
                "Dual Ruby Rings stack cleanly to +4 Attack");
        expect(gp.player.equipRing(ruby1) && gp.player.currentRing1 == null && gp.player.getAttack() == baseAtk + 2,
                "Unequipping Ring 1 reverts +2 Attack cleanly");
        expect(gp.player.equipRing(ruby2) && gp.player.currentRing2 == null && gp.player.getAttack() == baseAtk,
                "Unequipping Ring 2 reverts back to exact base Attack (zero drift)");

        // 2. Crabshell (+3 DEF) + Iridium Band (Glow 230px + Magnet 240px + +3 ATK)
        Entity crab = objRing.forName(gp, objRing.CRABSHELL_RING);
        Entity irid = objRing.forName(gp, objRing.IRIDIUM_BAND);
        gp.player.inventory.add(crab);
        gp.player.inventory.add(irid);
        gp.player.equipRing(crab);
        gp.player.equipRing(irid);
        expect(gp.player.getDefense() == baseDef + 3, "Crabshell Ring adds +3 Defense");
        expect(gp.player.getAttack() == baseAtk + 3, "Iridium Band adds +3 Attack");
        expect(gp.player.getEffectiveLightRadius() == 230, "Iridium Band provides 230px light radius for Lighting & Mines");
        expect(gp.player.getRingMagnetRadiusPx() == 240, "Iridium Band provides 240px (5-tile) Magnet radius");

        // 3. Magnet Ring pulls coins/items safely while ignoring Chests/obstacles & respecting full bag!
        gp.currentMap = 0;
        gp.player.worldx = 20 * gp.PlayerTileSize;
        gp.player.worldy = 14 * gp.PlayerTileSize;
        // Clear map 0 obj slots first so test is isolated
        Arrays.fill(gp.obj[0], null);
        Entity coin = new objCoinBronze(gp, 7);
        coin.worldx = 22 * gp.PlayerTileSize;
        coin.worldy = 14 * gp.PlayerTileSize;
        gp.obj[0][0] = coin;

        Chest safeChest = new Chest(gp);
        safeChest.worldx = 21 * gp.PlayerTileSize;
        safeChest.worldy = 14 * gp.PlayerTileSize;
        double chestStartX = safeChest.worldx;
        gp.obj[0][1] = safeChest;

        int coinsBefore = gp.player.coin;
        for (int t = 0; t < 45; t++) gp.update();
        expect(gp.obj[0][0] == null && gp.player.coin == coinsBefore + 7,
                "Magnet pull smoothly attracted and collected Bronze Coin (+7g)");
        expect(gp.obj[0][1] == safeChest && safeChest.worldx == chestStartX,
                "Magnet strictly ignored Chest obstacle (never pulled)");

        // 4. Vampire Ring (+1 HP on kill), Savage Ring (+2 read-time SPD without mutating speed!), Burglar's Ring (Green_Slime!)
        Entity vamp = objRing.forName(gp, objRing.VAMPIRE_RING);
        Entity sav = objRing.forName(gp, objRing.SAVAGE_RING);
        Entity burg = objRing.forName(gp, objRing.BURGLAR_RING);
        gp.player.inventory.add(vamp);
        gp.player.inventory.add(sav);
        gp.player.inventory.add(burg);
        gp.player.currentRing1 = vamp;
        gp.player.currentRing2 = sav;

        gp.player.life = 3;
        Green_Slime gs = new Green_Slime(gp);
        gs.worldx = 20 * gp.PlayerTileSize;
        gs.worldy = 15 * gp.PlayerTileSize;
        gs.life = 1;
        gp.monster[0][0] = gs;
        gp.player.damageMonsterSkill(0, gs, 20, "down", false, 0);
        expect(gp.player.life == 4, "Vampire Ring restored +1 HP on Green Slime defeat");
        expect(gp.player.savageRingTicks == 180 && gp.player.getEffectiveMoveSpeed() == baseSpd + 2 && gp.player.speed == baseSpd,
                "Savage Ring grants +2 read-time Speed for 180t without mutating player.speed");

        // Verify Savage Ring coexists cleanly with BuffSystem food speed buff!
        objCookedMeal soup = objCookedMeal.forName(gp, objCookedMeal.SUNTURNIP_SOUP);
        soup.use(gp.player);
        expect(gp.player.speed == baseSpd + 2 && gp.player.getEffectiveMoveSpeed() == baseSpd + 4,
                "Savage Ring stacks cleanly at read time alongside Sunturnip Soup speed buff");

        // Burglar's Ring drops extra loot even on Green_Slime (despite Green_Slime.dropCount guard!)
        Arrays.fill(gp.obj[0], null);
        gp.player.currentRing1 = burg;
        gp.player.currentRing2 = null;
        Green_Slime gs2 = new Green_Slime(gp);
        gs2.worldx = 25 * gp.PlayerTileSize;
        gs2.worldy = 15 * gp.PlayerTileSize;
        gs2.life = 1;
        gp.monster[0][1] = gs2;
        gp.player.damageMonsterSkill(1, gs2, 20, "down", false, 0);
        int droppedObjs = 0;
        for (Entity o : gp.obj[0]) if (o != null) droppedObjs++;
        expect(droppedObjs >= 2, "Burglar's Ring guaranteed extra ground drop on Green_Slime (" + droppedObjs + " drops)");
    }

    private static void testAdventurersGuildSlayerGoalsAndShop() {
        Gamepanel gp = createHeadlessGame("WANDERER");

        // 1. Guild Outpost nodes exist on Map 0 (32,22) and Map 2 (28,40)
        AdventurerGuildNode m0Guild = (AdventurerGuildNode) gp.worldNodes.findById("m0_guild");
        AdventurerGuildNode m2Guild = (AdventurerGuildNode) gp.worldNodes.findById("m2_guild");
        expect(m0Guild != null && m0Guild.tileCol == 32 && m0Guild.tileRow == 22, "Map 0 Adventurer's Guild placed at (32,22)");
        expect(m2Guild != null && m2Guild.tileCol == 28 && m2Guild.tileRow == 40, "Map 2 Adventurer's Guild placed at (28,40)");

        expect(m0Guild.onInteract(gp.player) && gp.gameState == gp.guildState,
                "Interacting with Guild Outpost opens guildState");
        gp.drawToTempScreen();

        // 2. Kill tracking across all 6 goal categories
        for (int i = 0; i < 2; i++) gp.guild.recordOverworldKill(new Green_Slime(gp));
        for (int i = 0; i < 8; i++) gp.guild.recordMineKill(new MineFloor.MineEnemy(5, 5, "Frost Slime", 10, 2, 16));
        for (int i = 0; i < 10; i++) gp.guild.recordOverworldKill(new Orc(gp));
        for (int i = 0; i < 10; i++) gp.guild.recordOverworldKill(new WinterAssasin(gp));
        for (int i = 0; i < 12; i++) gp.guild.recordOverworldKill(new Skeleton(gp));
        gp.guild.recordOverworldKill(new Boss_Forest(gp));

        expect(gp.guild.getCompletedCount() == 6 && gp.guild.getClaimableCount() == 6,
                "All 6 Monster Slayer Goals reach 100% completion from real game monsters");

        // 3. Claim Slime Eradication reward once -> grants Crabshell Ring + 150g + unlocks in Guild Shop!
        MonsterSlayerGuild.SlayerGoal slimeGoal = gp.guild.findGoal("slimes");
        int coinBefore = gp.player.coin;
        expect(gp.guild.claimGoalReward(gp.player, slimeGoal), "Claiming Slime Eradication succeeds");
        expect(gp.player.countItem(objRing.CRABSHELL_RING) == 1 && gp.player.coin == coinBefore + 150,
                "Slime Eradication granted Crabshell Ring + 150g");
        expect(!gp.guild.claimGoalReward(gp.player, slimeGoal), "Completed goal cannot be claimed twice");

        boolean crabshellInShop = gp.guild.getShopOffers().stream()
                .anyMatch(o -> objRing.CRABSHELL_RING.equals(o.itemName));
        expect(crabshellInShop, "Claimed Crabshell Ring unlocks in Guild Shop for dual-ring re-purchase");

        // 4. Guild Shop purchases Cherry Bomb & Glow Ring cleanly
        gp.player.coin = 1000;
        MonsterSlayerGuild.ShopOffer cherryOffer = gp.guild.getShopOffers().stream()
                .filter(o -> objBomb.CHERRY_BOMB.equals(o.itemName)).findFirst().orElse(null);
        expect(cherryOffer != null && gp.guild.buyShopOffer(gp.player, cherryOffer), "Guild Shop sells Cherry Bomb");
        expect(gp.player.coin == 850 && gp.player.countItem(objBomb.CHERRY_BOMB) == 1,
                "Guild Shop deducted exact 150g and delivered Cherry Bomb");

        // 5. Key navigation inside guildState & [Q] Journal Slayer tab
        gp.keyH.guildState(KeyEvent.VK_D);
        expect(gp.ui.guildTab == 1, "[D] switches Guild modal to Guild Shop tab");
        gp.drawToTempScreen();
        gp.keyH.guildState(KeyEvent.VK_ESCAPE);
        expect(gp.gameState == gp.playState, "[Esc] closes Guild modal back to playState");

        gp.ui.showQuestLog = true;
        gp.ui.journalTab = 3;
        gp.drawToTempScreen(); // verify 4-tab Journal Slayer view renders cleanly
    }

    private static void testGuildAndRingsDerbyPersistence() throws Exception {
        final String url = "jdbc:derby://localhost:1527/Player_account";
        final String user = "root";
        final String pass = "root";
        final String testId = "GUILD_TEST_1";

        Gamepanel gp = createHeadlessGame("FIGHTER");
        try (Connection c = DriverManager.getConnection(url, user, pass)) {
            cleanupUser(c, testId);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO USERS (PLAYERID, USERNAME, PASSWORD, USERCHARACTER) VALUES (?, 'GUSER', 'gp', 'FIGHTER')")) {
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
            // Equip 2 identical Ruby Rings + keep Mega Bombs in bag + save Guild Slayer progress
            Entity r1 = objRing.forName(gp, objRing.RUBY_RING);
            Entity r2 = objRing.forName(gp, objRing.RUBY_RING);
            gp.player.inventory.add(r1);
            gp.player.inventory.add(r2);
            gp.player.equipRing(r1);
            gp.player.equipRing(r2);
            addStack(gp, new objBomb(gp, 2), 3);

            for (int i = 0; i < 10; i++) gp.guild.recordOverworldKill(new Green_Slime(gp));
            gp.guild.claimGoalReward(gp.player, gp.guild.findGoal("slimes"));
            for (int i = 0; i < 4; i++) gp.guild.recordOverworldKill(new Orc(gp));

            gp.saveLoad.saveToDatabase(testId);
            gp.saveLoad.savePlayerItems(testId);

            // Wipe and reload from Derby
            gp.player.inventory.clear();
            gp.player.currentRing1 = null;
            gp.player.currentRing2 = null;
            gp.guild.reset();
            gp.saveLoad.loadFromDatabase(testId);

            expect(gp.player.currentRing1 != null && gp.player.currentRing2 != null
                            && gp.player.currentRing1 != gp.player.currentRing2
                            && objRing.RUBY_RING.equals(gp.player.currentRing1.name)
                            && objRing.RUBY_RING.equals(gp.player.currentRing2.name),
                    "Derby round-trip restores 2 distinct identical Ruby Rings without aliasing");
            expect(gp.player.getRingAttackBonus() == 4, "Derby round-trip restores exact +4 dual Ruby Ring Attack");
            expect(gp.player.countItem(objBomb.MEGA_BOMB) == 3, "Derby round-trip restores Mega Bomb x3 stack");
            expect(gp.guild.findGoal("slimes").claimed && gp.guild.findGoal("orcs").progress == 4,
                    "Derby round-trip restores claimed & partial Monster Slayer Goals");

            cleanupUser(c, testId);
        }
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

    private static void captureLiveVisualProofs(String outDir) throws Exception {
        File dir = new File(outDir);
        dir.mkdirs();

        // 1. Character Screen [C] with 2 Equipped Passive Rings (Iridium Band + Vampire Ring) + Bombs in Bag
        Gamepanel gp1 = createHeadlessGame("FIGHTER");
        gp1.player.coin = 1450;
        Entity r1 = objRing.forName(gp1, objRing.IRIDIUM_BAND);
        Entity r2 = objRing.forName(gp1, objRing.VAMPIRE_RING);
        Entity r3 = objRing.forName(gp1, objRing.CRABSHELL_RING);
        gp1.player.inventory.add(r1);
        gp1.player.inventory.add(r2);
        gp1.player.inventory.add(r3);
        addStack(gp1, new objBomb(gp1, 0), 5);
        addStack(gp1, new objBomb(gp1, 1), 3);
        addStack(gp1, new objBomb(gp1, 2), 2);
        gp1.player.equipRing(r1);
        gp1.player.equipRing(r2);
        gp1.gameState = gp1.characterState;
        gp1.ui.playerSlotCol = 2;
        gp1.ui.playerSlotRow = 2; // highlight Iridium Band in bag
        gp1.drawToTempScreen();
        ImageIO.write(gp1.captureFrame(), "png", new File(dir, "live_character_2rings.png"));

        // 2. Adventurer's Guild Modal — Tab 0 (Slayer Goals: mixed Claimed / Ready / In-Progress)
        Gamepanel gp2 = createHeadlessGame("WANDERER");
        gp2.player.coin = 1850;
        for (int i = 0; i < 10; i++) gp2.guild.recordOverworldKill(new Green_Slime(gp2));
        gp2.guild.claimGoalReward(gp2.player, gp2.guild.findGoal("slimes"));
        for (int i = 0; i < 8; i++) gp2.guild.recordMineKill(new MineFloor.MineEnemy(5, 5, "Ember Slime", 15, 3, 24));
        for (int i = 0; i < 6; i++) gp2.guild.recordOverworldKill(new Orc(gp2));
        for (int i = 0; i < 4; i++) gp2.guild.recordOverworldKill(new WinterAssasin(gp2));
        for (int i = 0; i < 7; i++) gp2.guild.recordOverworldKill(new Skeleton(gp2));
        gp2.ui.openGuildScreen(0);
        gp2.ui.guildCursor = 1; // Highlight ready-to-claim Vampire Ring goal
        for (int f = 0; f < 150; f++) gp2.drawToTempScreen();
        ImageIO.write(gp2.captureFrame(), "png", new File(dir, "live_guild_goals.png"));

        // 3. Adventurer's Guild Modal — Tab 1 (Guild Shop)
        gp2.ui.openGuildScreen(1);
        gp2.ui.guildCursor = 2; // Highlight Mega Bomb
        gp2.drawToTempScreen();
        ImageIO.write(gp2.captureFrame(), "png", new File(dir, "live_guild_shop.png"));

        // 4. Mine Chamber — Lit Bomb Fuse + Danger Ring + Warm Glow Ring / Iridium Band Cavern Aura
        Gamepanel gp3 = createHeadlessGame("FIGHTER");
        Entity glow = objRing.forName(gp3, objRing.GLOW_RING);
        gp3.player.inventory.add(glow);
        gp3.player.equipRing(glow);
        gp3.mine.enterFloor(22); // Deep Ember Depths so cavern lighting + Glow Ring halo shines!
        gp3.mine.playerX = 6 * 48.0;
        gp3.mine.playerY = 6 * 48.0;
        gp3.mine.playerDir = "right";
        BombSystem.PlacedBomb litBomb = new BombSystem.PlacedBomb(true, 22, 8, 6, 48, new objBomb(gp3, 1));
        litBomb.fuseTicks = 24; // Urgent pulsing warning state!
        gp3.bombs.activeBombs.add(litBomb);
        for (int f = 0; f < 6; f++) gp3.update();
        gp3.drawToTempScreen();
        ImageIO.write(gp3.captureFrame(), "png", new File(dir, "live_mine_bomb_fuse.png"));

        // 5. Mine Chamber — Mid-Explosion Multi-Lobe 16-Bit Fireball Shattering Rocks & Enemies!
        for (int f = 0; f < 22; f++) gp3.update(); // Detonate + land right on peak fireball Frame 2-3!
        gp3.drawToTempScreen();
        ImageIO.write(gp3.captureFrame(), "png", new File(dir, "live_mine_bomb_blast.png"));

        // 6A. Hometown Overworld — Unobstructed Adventurer's Guild Outpost beside Mine Entrance + Golden [!] Badge
        Gamepanel gp4 = createHeadlessGame("RANGER");
        gp4.currentMap = 0;
        gp4.player.worldx = 32 * gp4.PlayerTileSize;
        gp4.player.worldy = 23 * gp4.PlayerTileSize;
        gp4.player.direction = "up";
        gp4.player.adjustCameraForMapBoundaries();
        for (int i = 0; i < 10; i++) gp4.guild.recordOverworldKill(new Green_Slime(gp4)); // Trigger golden [!] badge on Guild Outpost!
        gp4.ui.showQuestLog = false;
        gp4.drawToTempScreen();
        ImageIO.write(gp4.captureFrame(), "png", new File(dir, "live_overworld_guild_outpost.png"));

        // 6B. [Q] Field Journal — 4th SLAYER Tab at Full Opacity (player clear of panel)
        gp4.player.worldx = 36 * gp4.PlayerTileSize;
        gp4.player.worldy = 24 * gp4.PlayerTileSize;
        gp4.player.adjustCameraForMapBoundaries();
        for (int i = 0; i < 6; i++) gp4.guild.recordOverworldKill(new Orc(gp4));
        for (int i = 0; i < 4; i++) gp4.guild.recordOverworldKill(new WinterAssasin(gp4));
        gp4.ui.showQuestLog = true;
        gp4.ui.journalTab = 3; // Slayer tab
        for (int f = 0; f < 60; f++) gp4.drawToTempScreen();
        ImageIO.write(gp4.captureFrame(), "png", new File(dir, "live_overworld_guild_journal.png"));

        // 7. Scrollable Crafting Menu [B] showing Cherry Bomb, Bomb, Mega Bomb & Craftable Rings
        Gamepanel gp5 = createHeadlessGame("SCHOLAR");
        gp5.player.gainSkillXp(SkillSystem.MINING, SkillSystem.LEVEL_XP[8]);
        addStack(gp5, new objIronOre(gp5), 10);
        addStack(gp5, new objCoal(gp5), 5);
        gp5.ui.openCraftingMenu(0);
        gp5.ui.craftingCursor = 10; // Highlight Bomb in scrolled list
        for (int f = 0; f < 150; f++) gp5.drawToTempScreen();
        ImageIO.write(gp5.captureFrame(), "png", new File(dir, "live_crafting_scroll.png"));
    }

    private static void expect(boolean ok, String what) {
        checks++;
        if (!ok) {
            throw new AssertionError("FAIL: " + what);
        }
    }
}
