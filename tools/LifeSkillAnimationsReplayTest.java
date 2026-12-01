import combat.CombatSpriteBank;
import entity.Entity;
import entity.HeroClass;
import entity.HeroSpriteRenderer;
import farming.HoeDirtPlot;
import fishing.BobberBar;
import fishing.FishDefinition;
import fishing.FishingSystem;
import mining.MineFloor;
import my2dgame.Gamepanel;
import objectclass.objCopperHoe;
import objectclass.objCopperWateringCan;
import objectclass.objPickaxe;
import systems.CalendarWeather;
import world.ResourceClumpNode;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Deterministic headless verification & visual screenshot capture suite for
 * Farming, Fishing, Mining, and Gathering 16-bit animations:
 *  - Verifies every native tool sprite (124 PNGs) and life-skill VFX sprite (156 PNGs) loads & is non-empty
 *  - Verifies live in-hand tool rendering visibly updates hero composite pixels across all 4 heroes
 *  - Verifies Farming animations (Hoe swing + soil clods, Watering Can pour + splash + refill, Seed toss,
 *    Fertilizer sprinkle, Harvest pop + crop arc)
 *  - Verifies Fishing animations (Charge rod pose, Cast flight arc + landing splash, Bite burst + alert,
 *    Reeling flexing rod + whitewater thrash, Fish catch leap arc)
 *  - Verifies Mining animations (Mine Pickaxe cleave, Clank sparks, Rock hit sparks & cracks,
 *    Ore/Crate shatter + shards, Ladder reveal beam, Overworld boulder cracks & shatter)
 *  - Supports --shots <dir> to render real live in-game screenshots for visual inspection
 */
public class LifeSkillAnimationsReplayTest {
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        String shotsDir = null;
        for (int i = 0; i < args.length - 1; i++) {
            if ("--shots".equals(args[i])) {
                shotsDir = args[i + 1];
            }
        }

        testAllAssetsExistAndNonEmpty();
        testInHandToolsRenderDistinctPixelsAllHeroes();
        testFarmingAnimationsAndVfx();
        testFishingAnimationsAndVfx();
        testMiningAndOverworldAnimationsAndVfx();

        if (shotsDir != null) {
            captureVisualShowcase(shotsDir);
        }

        System.out.println("PASS life-skill-animations checks=" + checks);
        System.exit(0);
    }

    private static Gamepanel createGame(String heroId) {
        Gamepanel gp = new Gamepanel();
        gp.ui.chosen = heroId;
        gp.player.setClass();
        gp.ui.setAvatar(heroId);
        gp.ui.userName = "Hero";
        gp.setupgame();
        gp.gameState = gp.playState;
        gp.currentMap = 0;
        gp.currentArea = gp.outside;
        gp.ui.settleHudIntro(ui.UIMotion.millis());
        gp.drawToTempScreen();
        gp.ui.settleHudIntro(ui.UIMotion.millis());
        gp.drawToTempScreen();
        return gp;
    }

    private static boolean hasOpaquePixel(BufferedImage img) {
        if (img == null) return false;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                if (((img.getRGB(x, y) >>> 24) & 0xFF) > 10) return true;
            }
        }
        return false;
    }

    private static long imageFingerprint(BufferedImage img) {
        long h = 1125899906842597L;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                h = 31 * h + img.getRGB(x, y);
            }
        }
        return h;
    }

    private static void testAllAssetsExistAndNonEmpty() {
        String[] families = {"hoe", "pick", "axe"};
        String[] poses = {"idle", "windup", "strike", "follow"};
        for (String fam : families) {
            for (int t = 0; t <= 3; t++) {
                for (String p : poses) {
                    for (String suf : new String[]{"", "_flip"}) {
                        String file = fam + "_t" + t + "_" + p + suf + ".png";
                        BufferedImage img = HeroSpriteRenderer.loadSharedTool(file);
                        expect(img != null && img.getWidth() == 16 && img.getHeight() == 16 && hasOpaquePixel(img),
                                "tool sprite " + file + " is opaque 16x16");
                    }
                }
            }
        }
        for (int t = 0; t <= 3; t++) {
            for (String p : new String[]{"idle", "pour"}) {
                for (String suf : new String[]{"", "_flip"}) {
                    String file = "can_t" + t + "_" + p + suf + ".png";
                    BufferedImage img = HeroSpriteRenderer.loadSharedTool(file);
                    expect(img != null && img.getWidth() == 16 && img.getHeight() == 16 && hasOpaquePixel(img),
                            "watering can sprite " + file + " is opaque 16x16");
                }
            }
            for (String dirSuf : new String[]{"pour_down", "pour_up"}) {
                String file = "can_t" + t + "_" + dirSuf + ".png";
                BufferedImage img = HeroSpriteRenderer.loadSharedTool(file);
                expect(img != null && img.getWidth() == 16 && img.getHeight() == 16 && hasOpaquePixel(img),
                        "watering can sprite " + file + " is opaque 16x16");
            }
        }
        for (String p : new String[]{"idle", "charge", "wait", "tug", "reel_lo", "reel_hi"}) {
            for (String suf : new String[]{"", "_flip"}) {
                String file = "rod_" + p + suf + ".png";
                BufferedImage img = HeroSpriteRenderer.loadSharedTool(file);
                expect(img != null && img.getWidth() == 20 && img.getHeight() == 20 && hasOpaquePixel(img),
                        "fishing rod sprite " + file + " is opaque 20x20");
            }
        }

        // Verify all life-skill VFX sprite sheets
        String[] dirs = {"right", "left", "down", "up"};
        for (String d : dirs) {
            for (int f = 1; f <= 3; f++) {
                expect(hasOpaquePixel(CombatSpriteBank.loadLifeVfx("hoe_swing_" + d + "_" + f)), "hoe_swing_" + d + "_" + f);
                expect(hasOpaquePixel(CombatSpriteBank.loadLifeVfx("pick_cleave_" + d + "_" + f)), "pick_cleave_" + d + "_" + f);
                expect(hasOpaquePixel(CombatSpriteBank.loadLifeVfx("axe_cleave_" + d + "_" + f)), "axe_cleave_" + d + "_" + f);
            }
            for (int f = 1; f <= 4; f++) {
                expect(hasOpaquePixel(CombatSpriteBank.loadLifeVfx("water_pour_" + d + "_" + f)), "water_pour_" + d + "_" + f);
            }
        }
        checkFrames("soil_till", 5);
        checkFrames("water_splash", 5);
        checkFrames("water_refill", 4);
        checkFrames("seed_plant", 4);
        checkFrames("fert_sprinkle", 4);
        checkFrames("harvest_pop", 5);
        checkFrames("ripe_twinkle", 4);
        checkFrames("wet_shimmer", 3);
        checkFrames("bobber_float", 4);
        checkFrames("bobber_plunge", 3);
        checkFrames("water_ripple", 5);
        checkFrames("cast_splash", 5);
        checkFrames("bite_splash", 4);
        checkFrames("bite_alert", 4);
        checkFrames("reel_thrash", 4);
        checkFrames("catch_burst", 5);
        checkFrames("mine_spark", 4);
        checkFrames("clank_spark", 4);
        checkFrames("rock_crack", 2);
        checkFrames("rock_shatter", 5);
        checkFrames("crate_splinter", 4);
        checkFrames("wood_chip", 4);
        checkFrames("ladder_reveal", 5);
        checkFrames("ore_glint", 4);
        checkFrames("mine_torch", 4);
    }

    private static void checkFrames(String prefix, int count) {
        for (int f = 1; f <= count; f++) {
            BufferedImage img = CombatSpriteBank.loadLifeVfx(prefix + "_" + f);
            expect(hasOpaquePixel(img), "life VFX " + prefix + "_" + f + " exists & non-empty");
        }
    }

    private static void testInHandToolsRenderDistinctPixelsAllHeroes() {
        HeroSpriteRenderer.ToolKind[] kinds = {
                HeroSpriteRenderer.ToolKind.HOE,
                HeroSpriteRenderer.ToolKind.WATERING_CAN,
                HeroSpriteRenderer.ToolKind.PICKAXE,
                HeroSpriteRenderer.ToolKind.FISHING_ROD
        };
        for (HeroClass hero : HeroClass.values()) {
            BufferedImage empty = renderToolComposite(hero, "right", HeroSpriteRenderer.ToolKind.NONE, 0, HeroSpriteRenderer.ToolPose.IDLE);
            long emptyFp = imageFingerprint(empty);
            for (HeroSpriteRenderer.ToolKind kind : kinds) {
                BufferedImage held = renderToolComposite(hero, "right", kind, 1, HeroSpriteRenderer.ToolPose.IDLE);
                HeroSpriteRenderer.ToolPose actionPose = (kind == HeroSpriteRenderer.ToolKind.WATERING_CAN)
                        ? HeroSpriteRenderer.ToolPose.POUR
                        : (kind == HeroSpriteRenderer.ToolKind.FISHING_ROD
                        ? HeroSpriteRenderer.ToolPose.REEL_HI : HeroSpriteRenderer.ToolPose.STRIKE);
                BufferedImage active = renderToolComposite(hero, "right", kind, 1, actionPose);
                long heldFp = imageFingerprint(held);
                long activeFp = imageFingerprint(active);
                expect(heldFp != emptyFp, hero + " holding " + kind + " renders distinct pixels vs empty hands");
                expect(activeFp != heldFp, hero + " active pose " + actionPose + " for " + kind + " differs from idle");
            }
        }
    }

    private static BufferedImage renderToolComposite(HeroClass hero, String dir,
                                                     HeroSpriteRenderer.ToolKind kind, int tier,
                                                     HeroSpriteRenderer.ToolPose pose) {
        BufferedImage img = new BufferedImage(96, 96, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        HeroSpriteRenderer.drawHero(g2, hero, dir, 0,
                hero.starterArmorLayer, hero.starterHeadLayer, null, null,
                HeroSpriteRenderer.CombatPose.IDLE, kind, tier, pose, 24, 24, 2);
        g2.dispose();
        return img;
    }

    private static void testFarmingAnimationsAndVfx() {
        Gamepanel gp = createGame("FIGHTER");
        int tile = gp.PlayerTileSize;
        gp.calendarWeather.weather = CalendarWeather.WEATHER_SUNNY;
        gp.calendarWeather.tomorrowWeather = CalendarWeather.WEATHER_SUNNY;

        // 1. Charged Copper Hoe swing spawns hoe_swing smear + 3 staggered soil_till bursts + debris
        gp.player.inventory.set(2, new objCopperHoe(gp));
        gp.player.inventory.set(3, new objCopperWateringCan(gp));
        gp.player.worldx = 20 * tile;
        gp.player.worldy = 31 * tile;
        gp.player.direction = "right";
        gp.player.selectHotbarSlot(2);
        expect(gp.player.getActiveToolKind(false) == HeroSpriteRenderer.ToolKind.HOE, "selecting Hoe reports HOE tool kind");
        gp.player.startAttack(true);
        expect(gp.player.getActiveToolPose(false) == HeroSpriteRenderer.ToolPose.WINDUP, "Hoe swing starts in WINDUP pose");
        for (int i = 0; i < 6; i++) gp.update();
        expect(gp.player.getActiveToolPose(false) == HeroSpriteRenderer.ToolPose.STRIKE, "Hoe swing reaches STRIKE pose");
        expect(gp.lifeVfx.effects.size() >= 4, "charged Copper Hoe spawns swing smear + 3 soil_till effects");
        expect(gp.lifeVfx.debris.size() >= 12, "charged Copper Hoe spawns flying soil clods");
        gp.drawToTempScreen();
        for (int i = 0; i < 24; i++) gp.update();

        // 2. Seed planting spawns seed_plant + tossed seed particles
        gp.lifeVfx.clearAll();
        gp.player.selectHotbarSlot(4); // Sunturnip Seeds
        gp.player.attackCooldown = 0;
        expect(gp.player.startAttack(false), "planting seed succeeds");
        expect(gp.lifeVfx.effects.size() >= 1 && gp.lifeVfx.debris.size() >= 4,
                "planting seed spawns sprout pop and parabolic seed toss debris");

        // 3. Charged Copper Watering Can triggers POUR pose + water_pour + 3 water_splash bursts
        gp.lifeVfx.clearAll();
        gp.player.selectHotbarSlot(3);
        gp.player.attackCooldown = 0;
        expect(gp.player.startAttack(true), "charged watering succeeds");
        expect(gp.player.getActiveToolPose(false) == HeroSpriteRenderer.ToolPose.POUR,
                "Watering Can enters non-blocking POUR animation pose");
        expect(gp.lifeVfx.effects.size() >= 4, "charged watering spawns water_pour + 3 water_splash effects");
        gp.drawToTempScreen();

        // 4. Watering Can refill at trough (19, 22) spawns water_refill + FULL! callout
        gp.lifeVfx.clearAll();
        gp.player.worldx = 20 * tile;
        gp.player.worldy = 22 * tile;
        gp.player.direction = "left";
        gp.player.attackCooldown = 0;
        expect(gp.player.startAttack(false), "refilling watering can succeeds");
        expect(gp.lifeVfx.callouts.stream().anyMatch(c -> "FULL!".equals(c.text)),
                "refilling Watering Can spawns FULL! callout");

        // 5. Harvesting ripe crop spawns harvest_pop + bouncing crop arcItem
        HoeDirtPlot plot = gp.farmManager.getPlot(0, 21, 31);
        plot.daysGrown = plot.requiredDays;
        plot.fullyGrown = true;
        gp.player.worldx = 20 * tile;
        gp.player.worldy = 31 * tile;
        gp.player.direction = "right";
        gp.lifeVfx.clearAll();
        expect(gp.farmManager.harvestAtPlayer(gp.player), "harvesting ripe crop succeeds");
        expect(gp.lifeVfx.effects.stream().anyMatch(e -> "harvest_pop".equals(e.prefix)),
                "harvest spawns harvest_pop burst");
        expect(!gp.lifeVfx.arcItems.isEmpty(), "harvest spawns bouncing harvested crop arc");
        gp.drawToTempScreen();
    }

    private static void testFishingAnimationsAndVfx() {
        Gamepanel gp = createGame("RANGER");
        int tile = gp.PlayerTileSize;
        // Stand at Seaside Pier south edge (39, 45) facing south into open ocean
        gp.player.worldx = 39 * tile;
        gp.player.worldy = 45 * tile;
        gp.player.direction = "down";
        gp.player.selectHotbarSlot(5); // Bamboo Fishing Rod
        expect(gp.player.getActiveToolKind(false) == HeroSpriteRenderer.ToolKind.FISHING_ROD,
                "selecting Fishing Rod reports FISHING_ROD tool kind");

        gp.keyH.playState(KeyEvent.VK_SPACE);
        expect(gp.player.getActiveToolPose(false) == HeroSpriteRenderer.ToolPose.CHARGE,
                "charging cast sets rod pose to CHARGE");
        for (int i = 0; i < 16; i++) gp.update();
        gp.drawToTempScreen();

        gp.keyH.fishingStateReleased(KeyEvent.VK_SPACE);
        expect(gp.fishing.phase == FishingSystem.Phase.WAITING_BITE && gp.fishing.castFlightTicks > 0,
                "releasing cast starts non-blocking bobber flight arc while immediately in WAITING_BITE");
        gp.drawToTempScreen();

        // Wait for bobber landing splash
        for (int i = 0; i < FishingSystem.CAST_FLIGHT_TOTAL; i++) gp.update();
        expect(gp.fishing.castFlightTicks == 0 && gp.fishing.castSplashPlayed,
                "bobber completes cast flight and plays landing splash");
        expect(gp.lifeVfx.effects.stream().anyMatch(e -> "cast_splash".equals(e.prefix)),
                "cast landing spawns 16-bit cast_splash effect");

        // Advance to NIBBLE_ALERT -> bite_splash + TUG pose
        int rem = gp.fishing.biteWaitTicks;
        for (int i = 0; i < rem; i++) gp.update();
        expect(gp.fishing.phase == FishingSystem.Phase.NIBBLE_ALERT, "reaches NIBBLE_ALERT");
        expect(gp.player.getActiveToolPose(false) == HeroSpriteRenderer.ToolPose.TUG, "NIBBLE_ALERT sets rod pose to TUG");
        expect(gp.lifeVfx.effects.stream().anyMatch(e -> "bite_splash".equals(e.prefix)),
                "bite triggers 16-bit bite_splash fountain");
        gp.drawToTempScreen();

        // Hook fish -> REELING with flexing rod & whitewater thrash, then catch -> leaping fish arc!
        BobberBar bar = gp.fishing.hookFish(FishDefinition.byId("sunfish_perch"), false);
        expect(gp.fishing.phase == FishingSystem.Phase.REELING, "enters REELING");
        gp.fishing.reelHeld = true;
        gp.update();
        HeroSpriteRenderer.ToolPose reelPose = gp.player.getActiveToolPose(false);
        expect(reelPose == HeroSpriteRenderer.ToolPose.REEL_HI || reelPose == HeroSpriteRenderer.ToolPose.REEL_LO,
                "REELING sets flexing rod pose");
        gp.drawToTempScreen();

        gp.lifeVfx.clearAll();
        for (int t = 0; t < 600 && gp.fishing.phase == FishingSystem.Phase.REELING; t++) {
            double bc = bar.bobberBarPos + bar.bobberBarHeight * 0.5;
            double fc = bar.fishPos + BobberBar.FISH_SIZE * 0.5;
            gp.fishing.reelHeld = (bc > fc - 2.0);
            gp.update();
        }
        expect(gp.gameState == gp.playState && bar.outcome == BobberBar.Outcome.CAUGHT, "catches fish cleanly");
        expect(!gp.lifeVfx.arcItems.isEmpty(), "catching fish spawns leaping fish splash arc in playState");
        expect(gp.lifeVfx.effects.stream().anyMatch(e -> "catch_burst".equals(e.prefix)),
                "catching fish spawns catch_burst splash crown");
        gp.drawToTempScreen();
    }

    private static void testMiningAndOverworldAnimationsAndVfx() {
        Gamepanel gp = createGame("SCHOLAR");
        gp.player.selectHotbarSlot(6); // Starter Pickaxe
        expect(gp.player.getActiveToolKind(true) == HeroSpriteRenderer.ToolKind.PICKAXE,
                "Pickaxe reports PICKAXE tool kind inside Mines");

        gp.mine.enterFloor(2);
        MineFloor fl = gp.mine.currentFloor;
        MineFloor.MineRock dense = new MineFloor.MineRock(5, 3, MineFloor.RockKind.DENSE_BOULDER, 1, 16);
        MineFloor.MineRock copper = new MineFloor.MineRock(4, 3, MineFloor.RockKind.COPPER_VEIN, 0, 9);
        fl.rocks.add(dense);
        fl.rocks.add(copper);

        // 1. Starter Pickaxe clanks on Dense Boulder -> clank_spark + CLANK! callout
        gp.lifeVfx.clearAll();
        expect(!gp.mine.strikeRock(gp.player, gp.player.getActiveHotbarItem(), dense),
                "Starter Pickaxe clanks on Dense Boulder");
        expect(gp.lifeVfx.effects.stream().anyMatch(e -> "clank_spark".equals(e.prefix)),
                "clank spawns clank_spark");
        expect(gp.lifeVfx.callouts.stream().anyMatch(c -> "CLANK!".equals(c.text)),
                "clank spawns CLANK! callout");

        // 2. Equip Copper Pickaxe -> swing spawns pick_cleave, rock hit spawns mine_spark, rock break spawns rock_shatter
        Entity copperPick = new objPickaxe(gp, 1);
        gp.player.inventory.set(6, copperPick);
        gp.player.selectHotbarSlot(6);
        gp.mine.playerX = 3 * 48.0;
        gp.mine.playerY = 3 * 48.0;
        gp.mine.playerDir = "right";
        gp.lifeVfx.clearAll();
        expect(gp.mine.triggerAction(), "Copper Pickaxe strikes Copper Vein in front of player");
        expect(gp.lifeVfx.effects.stream().anyMatch(e -> e.prefix.startsWith("pick_cleave_")),
                "Pickaxe swing spawns directional pick_cleave smear");
        expect(gp.lifeVfx.effects.stream().anyMatch(e -> "mine_spark".equals(e.prefix)),
                "Copper Vein hit spawns mine_spark");
        gp.drawToTempScreen();

        // Break the Copper Vein -> rock_shatter + copper ore shards
        gp.lifeVfx.clearAll();
        while (copper.alive) {
            gp.mine.strikeRock(gp.player, copperPick, copper);
        }
        expect(gp.lifeVfx.effects.stream().anyMatch(e -> "rock_shatter".equals(e.prefix)),
                "breaking Copper Vein spawns rock_shatter burst");
        expect(gp.lifeVfx.debris.size() >= 10, "breaking Copper Vein spawns stone + copper ore shards");
        gp.drawToTempScreen();

        // 3. Overworld Dense Boulder hit & shatter
        gp.mine.exitMine();
        gp.currentMap = 2;
        ResourceClumpNode boulder = (ResourceClumpNode) gp.worldNodes.findById("m2_boulder_1");
        expect(boulder != null && boulder.alive, "Map 2 Dense Boulder exists");
        gp.lifeVfx.clearAll();
        boulder.onToolHit(gp.player, copperPick);
        expect(gp.lifeVfx.effects.stream().anyMatch(e -> "mine_spark".equals(e.prefix)),
                "Overworld Dense Boulder hit spawns mine_spark");
        gp.drawToTempScreen();
    }

    private static void captureVisualShowcase(String outDir) throws Exception {
        File dir = new File(outDir);
        dir.mkdirs();

        // 1. 4-Hero In-Hand Life-Skill Tool Alignment Sheet (3x integer scale, all 4 heroes + directions!)
        BufferedImage align = new BufferedImage(860, 420, BufferedImage.TYPE_INT_ARGB);
        Graphics2D ag = align.createGraphics();
        ag.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        ag.setColor(new Color(0x7E9C52));
        ag.fillRect(0, 0, align.getWidth(), align.getHeight());
        ag.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        ag.setColor(new Color(0x1E2614));
        ag.drawString("4-HERO LIFE-SKILL TOOL POSE ALIGNMENT (3x NEAREST) — HOE / WATER CAN / PICKAXE / FISHING ROD", 18, 22);

        HeroClass[] roster = HeroClass.values();
        Object[][] cols = {
                {"Hoe Strike (R)", HeroSpriteRenderer.ToolKind.HOE, 1, HeroSpriteRenderer.ToolPose.STRIKE, "right"},
                {"Hoe Strike (D)", HeroSpriteRenderer.ToolKind.HOE, 3, HeroSpriteRenderer.ToolPose.STRIKE, "down"},
                {"Can Pour (R)",   HeroSpriteRenderer.ToolKind.WATERING_CAN, 1, HeroSpriteRenderer.ToolPose.POUR, "right"},
                {"Pick Windup(R)", HeroSpriteRenderer.ToolKind.PICKAXE, 2, HeroSpriteRenderer.ToolPose.WINDUP, "right"},
                {"Pick Strike(L)", HeroSpriteRenderer.ToolKind.PICKAXE, 3, HeroSpriteRenderer.ToolPose.STRIKE, "left"},
                {"Rod Charge (R)", HeroSpriteRenderer.ToolKind.FISHING_ROD, 0, HeroSpriteRenderer.ToolPose.CHARGE, "right"},
                {"Rod ReelHi (R)", HeroSpriteRenderer.ToolKind.FISHING_ROD, 0, HeroSpriteRenderer.ToolPose.REEL_HI, "right"}
        };
        for (int c = 0; c < cols.length; c++) {
            ag.setColor(new Color(0x1A2412));
            ag.drawString((String) cols[c][0], 102 + c * 106, 44);
        }
        for (int r = 0; r < roster.length; r++) {
            HeroClass h = roster[r];
            int y = 56 + r * 88;
            ag.setColor(new Color(0x223018));
            ag.drawString(h.name(), 16, y + 48);
            for (int c = 0; c < cols.length; c++) {
                int x = 104 + c * 106;
                ag.setColor(new Color(0x141C10, true));
                ag.fillOval(x + 16, y + 60, 42, 12);
                HeroSpriteRenderer.drawHero(ag, h, (String) cols[c][4], 1,
                        h.starterArmorLayer, h.starterHeadLayer, null, null,
                        HeroSpriteRenderer.CombatPose.IDLE,
                        (HeroSpriteRenderer.ToolKind) cols[c][1],
                        (Integer) cols[c][2],
                        (HeroSpriteRenderer.ToolPose) cols[c][3],
                        x, y, 3);
            }
        }
        ag.dispose();
        ImageIO.write(align, "png", new File(dir, "life_tool_alignment_sheet.png"));

        // 2. Live Overworld Farming Action (Charged Copper Hoe 1x3 soil eruption + ripe twinkling crops + Watering Can pour!)
        Gamepanel gpFarm = createGame("FIGHTER");
        int tile = gpFarm.PlayerTileSize;
        gpFarm.calendarWeather.weather = CalendarWeather.WEATHER_SUNNY;
        gpFarm.player.inventory.set(2, new objCopperHoe(gpFarm));
        gpFarm.player.inventory.set(3, new objCopperWateringCan(gpFarm));
        // Seed a nice little farm patch right below with ripe crops twinkling & watered plots!
        gpFarm.player.worldx = 20 * tile;
        gpFarm.player.worldy = 32 * tile;
        gpFarm.player.direction = "right";
        gpFarm.player.selectHotbarSlot(2);
        gpFarm.player.startAttack(true);
        for (int i = 0; i < 24; i++) gpFarm.update();
        for (int c = 21; c <= 23; c++) {
            HoeDirtPlot p = gpFarm.farmManager.getPlot(0, c, 32);
            if (p != null) {
                p.plant(c == 22 ? "dewberry" : "sunturnip", CalendarWeather.SPRING);
                p.daysGrown = p.requiredDays;
                p.fullyGrown = true;
                p.water();
            }
        }
        // Now stand one row above (20, 31) and trigger charged Copper Hoe 1x3 mid-swing + dirt burst!
        gpFarm.player.worldx = 20 * tile;
        gpFarm.player.worldy = 31 * tile;
        gpFarm.player.direction = "right";
        gpFarm.player.attackCooldown = 0;
        gpFarm.player.selectHotbarSlot(2);
        gpFarm.player.startAttack(true);
        for (int i = 0; i < 6; i++) gpFarm.update();
        gpFarm.frameCount = 28; // trigger ripe twinkle + wet shimmer
        gpFarm.drawToTempScreen();
        ImageIO.write(gpFarm.captureFrame(), "png", new File(dir, "live_farming_hoe.png"));

        // Finish hoe swing, then trigger charged Copper Watering Can 1x3 pour + harvest pop!
        for (int i = 0; i < 22; i++) gpFarm.update();
        gpFarm.player.selectHotbarSlot(3);
        gpFarm.player.attackCooldown = 0;
        gpFarm.player.startAttack(true);
        gpFarm.lifeVfx.spawnHarvestBurst(22, 32, gpFarm.player.worldx, gpFarm.player.worldy, "dewberry", 2, "+Dewberry [GOLD]");
        for (int i = 0; i < 4; i++) gpFarm.update();
        gpFarm.drawToTempScreen();
        ImageIO.write(gpFarm.captureFrame(), "png", new File(dir, "live_farming_water_harvest.png"));

        // 2b. Dedicated 4-Direction Watering Can Pour Proof Sheet (RIGHT / LEFT / DOWN / UP on live tilled plots!)
        BufferedImage water4 = new BufferedImage(760, 220, BufferedImage.TYPE_INT_ARGB);
        Graphics2D wg = water4.createGraphics();
        wg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        wg.setColor(new Color(0x1E261B));
        wg.fillRect(0, 0, water4.getWidth(), water4.getHeight());
        wg.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        wg.setColor(new Color(0xFFE082));
        wg.drawString("4-DIRECTION WATERING CAN NOZZLE ALIGNMENT (LIVE IN-WORLD CROPS)", 16, 22);
        String[] wDirs = {"right", "left", "down", "up"};
        int[][] wOffsets = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int i = 0; i < 4; i++) {
            Gamepanel gpw = createGame("FIGHTER");
            int tsz = gpw.PlayerTileSize;
            gpw.player.inventory.set(2, new objCopperHoe(gpw));
            gpw.player.inventory.set(3, new objCopperWateringCan(gpw));
            gpw.player.worldx = 22 * tsz;
            gpw.player.worldy = 31 * tsz;
            gpw.player.direction = wDirs[i];
            gpw.player.selectHotbarSlot(2);
            gpw.player.startAttack(false);
            for (int k = 0; k < 24; k++) gpw.update();
            gpw.lifeVfx.clearAll();
            gpw.player.selectHotbarSlot(3);
            gpw.player.attackCooldown = 0;
            gpw.player.startAttack(false);
            for (int k = 0; k < 3; k++) gpw.update();
            gpw.drawToTempScreen();
            BufferedImage full = gpw.captureFrame();
            int pxScr = (int) Math.round(gpw.player.screenX) + tsz / 2;
            int pyScr = (int) Math.round(gpw.player.screenY) + tsz / 2;
            int cxCrop = Math.max(0, Math.min(full.getWidth() - 176, pxScr + wOffsets[i][0] * 18 - 88));
            int cyCrop = Math.max(0, Math.min(full.getHeight() - 168, pyScr + wOffsets[i][1] * 18 - 84));
            BufferedImage sub = full.getSubimage(cxCrop, cyCrop, 176, 168);
            int dx = 14 + i * 186;
            wg.drawImage(sub, dx, 38, 176, 168, null);
            wg.setColor(new Color(0xFFF3B0));
            wg.drawRect(dx, 38, 176, 168);
            wg.drawString("DIR: " + wDirs[i].toUpperCase(), dx + 8, 54);
        }
        wg.dispose();
        ImageIO.write(water4, "png", new File(dir, "live_watering_4dirs.png"));

        // 3. Live Seaside Pier Fishing — Bite Alert splash + rod tug + pixel catenary line!
        Gamepanel gpFish = createGame("RANGER");
        gpFish.player.worldx = 39 * tile;
        gpFish.player.worldy = 45 * tile;
        gpFish.player.direction = "down";
        gpFish.player.adjustCameraForMapBoundaries();
        gpFish.player.selectHotbarSlot(5);
        gpFish.keyH.playState(KeyEvent.VK_SPACE);
        for (int i = 0; i < 22; i++) gpFish.update();
        gpFish.keyH.fishingStateReleased(KeyEvent.VK_SPACE);
        int wait = gpFish.fishing.biteWaitTicks;
        for (int i = 0; i < wait; i++) gpFish.update();
        // Step 2 frames into the bite splash fountain!
        for (int i = 0; i < 3; i++) gpFish.update();
        gpFish.frameCount = 24;
        gpFish.drawToTempScreen();
        ImageIO.write(gpFish.captureFrame(), "png", new File(dir, "live_fishing_bite.png"));

        // Hook & show live REELING with flexing rod, taut pixel line, whitewater thrash & bubbling BobberBar!
        gpFish.fishing.hookFish(FishDefinition.byId("sunfish_perch"), true);
        gpFish.fishing.reelHeld = true;
        for (int i = 0; i < 8; i++) gpFish.update();
        gpFish.frameCount = 40;
        gpFish.drawToTempScreen();
        ImageIO.write(gpFish.captureFrame(), "png", new File(dir, "live_fishing_reel.png"));

        // Catch fish -> capture triumphant leaping fish arc + catch splash crown in playState!
        gpFish.lifeVfx.clearAll();
        gpFish.fishing.cancel();
        FishDefinition tuna = FishDefinition.byId("azure_tuna");
        gpFish.lifeVfx.spawnFishCatchArc(tuna != null ? tuna.iconKey : "fish_perch",
                tuna != null ? tuna.displayName : "Azure Tuna", true,
                gpFish.fishing.bobberCol * tile + 24, gpFish.fishing.bobberRow * tile + 24,
                gpFish.player.worldx + 24, gpFish.player.worldy + 20);
        for (int i = 0; i < 11; i++) gpFish.update();
        gpFish.drawToTempScreen();
        ImageIO.write(gpFish.captureFrame(), "png", new File(dir, "live_fishing_catch.png"));

        // 4. Live Mine Chamber — flickering torches, Gold Pickaxe cleave, cracked rocks, sparks, ore shatter & ladder beam!
        Gamepanel gpMine = createGame("WANDERER");
        gpMine.player.inventory.set(6, new objPickaxe(gpMine, 3)); // Gold Pickaxe
        gpMine.player.selectHotbarSlot(6);
        gpMine.mine.enterFloor(1);
        MineFloor fl = gpMine.mine.currentFloor;
        fl.rocks.clear();
        MineFloor.MineRock rCopper = new MineFloor.MineRock(7, 5, MineFloor.RockKind.COPPER_VEIN, 0, 12);
        rCopper.hp = 4; // cracked stage 2!
        MineFloor.MineRock rGem = new MineFloor.MineRock(9, 5, MineFloor.RockKind.GEM_NODE, 0, 12);
        rGem.hp = 7; // cracked stage 1!
        MineFloor.MineRock rGold = new MineFloor.MineRock(8, 7, MineFloor.RockKind.GOLD_VEIN, 0, 20);
        MineFloor.MineRock rBroken = new MineFloor.MineRock(8, 3, MineFloor.RockKind.COPPER_VEIN, 0, 9);
        fl.rocks.add(rCopper);
        fl.rocks.add(rGem);
        fl.rocks.add(rGold);
        fl.ladderSpawned = true;
        fl.ladderCol = 10;
        fl.ladderRow = 4;
        gpMine.mine.playerX = 6 * 48.0;
        gpMine.mine.playerY = 5 * 48.0;
        gpMine.mine.playerDir = "right";
        gpMine.mine.swingTotalTicks = 14;
        gpMine.mine.swingTicks = 9; // active STRIKE pose!
        gpMine.lifeVfx.spawnPickCleave("right", gpMine.mine.playerX, gpMine.mine.playerY, true);
        gpMine.lifeVfx.spawnMineRockHit(rCopper, false, 0);
        gpMine.lifeVfx.spawnMineRockBreak(rBroken, 0);
        gpMine.lifeVfx.spawnLadderReveal(10, 4);
        for (int i = 0; i < 4; i++) gpMine.update();
        gpMine.frameCount = 12;
        gpMine.drawToTempScreen();
        ImageIO.write(gpMine.captureFrame(), "png", new File(dir, "live_mining_cavern.png"));
    }

    private static void expect(boolean ok, String what) {
        checks++;
        if (!ok) {
            throw new AssertionError("FAIL: " + what);
        }
    }
}
