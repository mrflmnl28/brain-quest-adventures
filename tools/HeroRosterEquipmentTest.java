import entity.Entity;
import entity.HeroClass;
import entity.HeroSpriteRenderer;
import mining.BlacksmithSystem;
import my2dgame.Gamepanel;
import objectclass.objCopperBar;
import objectclass.objGoldBar;
import objectclass.objHeroGear;
import objectclass.objIronBar;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Exhaustive headless verification for the 4-Hero Roster & 4-Layer Modular Equipment System:
 * - Zero missing native 24x24 sprite layers across Fighter, Ranger, Scholar, Wanderer
 * - Every objHeroGear item resolves via EntityGenerator with a non-empty icon
 * - 4-hero Choose Your Hero navigation & wrap (0..3) + legacy DB ID compatibility
 * - Live Armor / Headgear / Weapon equipping updates Defense, Attack, and rendered pixels
 * - Blacksmith Hero Gear Forge upgrades all 4 heroes cleanly from Tier 1 -> Endgame Tier
 * - Optional --shots <dir> renders real in-game screenshots for visual inspection
 */
public class HeroRosterEquipmentTest {
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        String shotsDir = null;
        for (int i = 0; i < args.length - 1; i++) {
            if ("--shots".equals(args[i])) {
                shotsDir = args[i + 1];
            }
        }

        testAllNativeLayersAndIconsExist();
        testHeroSelectFourHeroFlowAndLegacyIds();
        testEquippingUpdatesStatsAndRenderedPixels();
        testBlacksmithHeroGearFullProgressionAllHeroes();

        if (shotsDir != null) {
            captureVisualChecks(shotsDir);
        }

        System.out.println("PASS hero-roster-equipment checks=" + checks);
        System.exit(0);
    }

    private static Gamepanel createHeadlessGame(String heroId) {
        Gamepanel gp = new Gamepanel();
        gp.ui.chosen = heroId;
        gp.player.setClass();
        gp.ui.setAvatar(heroId);
        gp.ui.userName = "Hero";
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

    private static void testAllNativeLayersAndIconsExist() {
        String[] dirs = {"down", "left", "right", "up"};
        Gamepanel gp = createHeadlessGame("FIGHTER");

        for (HeroClass hero : HeroClass.values()) {
            // Verify all 16 base body frames
            for (String d : dirs) {
                for (int f = 1; f <= 4; f++) {
                    BufferedImage body = HeroSpriteRenderer.loadLayer(hero, "body_" + d + "_" + f + ".png");
                    expect(body != null && body.getWidth() == 24 && body.getHeight() == 24,
                            hero + " body_" + d + "_" + f + " is native 24x24");
                }
            }
        }

        // Verify every single registered gear piece has all direction/frame/pose layers + valid EntityGenerator icon
        for (Map.Entry<String, objHeroGear.GearSpec> entry : objHeroGear.allSpecs().entrySet()) {
            objHeroGear.GearSpec spec = entry.getValue();
            Entity generated = gp.eGenerator.getObject(spec.itemName);
            expect(generated != null && spec.itemName.equals(generated.name),
                    "EntityGenerator builds " + spec.itemName);
            expect(hasOpaquePixel(generated.down1), "non-empty icon for " + spec.itemName);

            if (spec.slot == objHeroGear.Slot.ARMOR) {
                for (String d : dirs) {
                    for (int f = 1; f <= 4; f++) {
                        BufferedImage img = HeroSpriteRenderer.loadLayer(spec.hero, "armor_" + spec.layerId + "_" + d + "_" + f + ".png");
                        expect(img != null && img.getWidth() == 24 && img.getHeight() == 24,
                                spec.hero + " armor " + spec.layerId + " " + d + " f" + f + " native 24x24");
                    }
                }
            } else if (spec.slot == objHeroGear.Slot.HEADGEAR) {
                for (String d : dirs) {
                    BufferedImage img = HeroSpriteRenderer.loadLayer(spec.hero, "head_" + spec.layerId + "_" + d + ".png");
                    expect(img != null && img.getWidth() == 24 && img.getHeight() == 24,
                            spec.hero + " head " + spec.layerId + " " + d + " native 24x24");
                }
            } else if (spec.slot == objHeroGear.Slot.SHIELD) {
                String[] shieldPoses = {"down", "up", "left", "right", "guard"};
                for (String sp : shieldPoses) {
                    BufferedImage img = HeroSpriteRenderer.loadLayer(spec.hero, "shield_" + spec.layerId + "_" + sp + ".png");
                    expect(img != null && img.getWidth() == 12 && img.getHeight() == 12 && hasOpaquePixel(img),
                            spec.hero + " shield " + spec.layerId + " " + sp + " native 12x12");
                }
            } else {
                String pfx = spec.hero.weaponPrefix;
                String atk = spec.hero.attackPoseSuffix;
                String[] variants = {
                        pfx + "_" + spec.layerId + "_idle.png",
                        pfx + "_" + spec.layerId + "_idle_flip.png",
                        pfx + "_" + spec.layerId + "_" + atk + ".png",
                        pfx + "_" + spec.layerId + "_" + atk + "_flip.png"
                };
                for (String v : variants) {
                    BufferedImage img = HeroSpriteRenderer.loadLayer(spec.hero, v);
                    expect(img != null && hasOpaquePixel(img), spec.hero + " weapon layer " + v);
                }
            }
        }
    }

    private static void testHeroSelectFourHeroFlowAndLegacyIds() {
        Gamepanel gp = createHeadlessGame("FIGHTER");
        gp.gameState = gp.titleState;
        gp.ui.titleScreenState = 1;
        gp.ui.commandNum = 0;

        // 4-hero wrap check
        gp.ui.titleState(KeyEvent.VK_A);
        expect(gp.ui.commandNum == 3, "A wraps from Fighter(0) to Wanderer(3)");
        gp.ui.titleState(KeyEvent.VK_D);
        expect(gp.ui.commandNum == 0, "D wraps from Wanderer(3) to Fighter(0)");

        String[] expectedLegacy = {"FIGHTER", "GIRL", "SCHOOLGIRL", "BLACKHAIR"};
        HeroClass[] expectedEnums = {HeroClass.FIGHTER, HeroClass.RANGER, HeroClass.SCHOLAR, HeroClass.WANDERER};
        for (int i = 0; i < 4; i++) {
            gp.ui.titleScreenState = 1;
            gp.ui.commandNum = i;
            gp.drawToTempScreen(); // verify Choose Your Hero renders cleanly for every selection
            gp.ui.titleState(KeyEvent.VK_ENTER);
            expect(expectedLegacy[i].equals(gp.ui.chosen), "hero card " + i + " sets chosen=" + expectedLegacy[i]);
            gp.player.setClass();
            expect(gp.player.heroClass == expectedEnums[i], "setClass resolves " + expectedEnums[i]);
            expect(gp.player.currentWeapon != null
                            && expectedEnums[i].starterWeaponItemName().equals(gp.player.currentWeapon.name),
                    expectedEnums[i] + " starts with " + expectedEnums[i].starterWeaponItemName());
            expect(gp.player.attack == 10, expectedEnums[i] + " starter attack remains 10 for combat balance");
        }

        // Legacy removed classes fall back gracefully without crashing
        expect(HeroClass.fromId("REDHEAD") == HeroClass.WANDERER, "legacy REDHEAD maps safely to WANDERER");
        expect(HeroClass.fromId("RICHKID") == HeroClass.FIGHTER, "legacy RICHKID maps safely to FIGHTER");
        expect(HeroClass.fromId("RANGER") == HeroClass.RANGER, "alias RANGER resolves");
        expect(HeroClass.fromId("SCHOLAR") == HeroClass.SCHOLAR, "alias SCHOLAR resolves");
        expect(HeroClass.fromId("WANDERER") == HeroClass.WANDERER, "alias WANDERER resolves");
    }

    private static void testEquippingUpdatesStatsAndRenderedPixels() {
        Gamepanel gp = createHeadlessGame("SCHOOLGIRL");
        expect(gp.player.heroClass == HeroClass.SCHOLAR, "Scholar created");
        int baseDef = gp.player.defense;
        long beforeFp = imageFingerprint(HeroSpriteRenderer.renderPaddedComposite(
                gp.player.heroClass, "down", 0,
                gp.player.getActiveArmorLayer(), gp.player.getActiveHeadLayer(), gp.player.getActiveWeaponLayer(),
                false, 2));

        Entity archRobe = gp.eGenerator.getObject("Archmage Regalia");
        Entity archHat = gp.eGenerator.getObject("Archmage Hat");
        Entity starWand = gp.eGenerator.getObject("Starlight Wand");
        expect(archRobe != null && archHat != null && starWand != null, "Scholar endgame pieces instantiate");

        gp.player.inventory.add(archRobe);
        gp.player.inventory.add(archHat);
        gp.player.inventory.add(starWand);

        expect(gp.player.equipArmor(archRobe), "Scholar equips Archmage Regalia");
        expect(gp.player.equipHeadgear(archHat), "Scholar equips Archmage Hat");
        gp.player.currentWeapon = starWand;
        gp.player.attack = gp.player.getAttack();
        gp.player.refreshHeroSprites();

        expect(gp.player.defense == baseDef + 11 + 8, "equipping Armor(+11) + Head(+8) raises Defense accurately");
        expect(gp.player.attack == 28, "equipping Starlight Wand raises Attack to 28");

        long afterFp = imageFingerprint(HeroSpriteRenderer.renderPaddedComposite(
                gp.player.heroClass, "down", 0,
                gp.player.getActiveArmorLayer(), gp.player.getActiveHeadLayer(), gp.player.getActiveWeaponLayer(),
                false, 2));
        expect(beforeFp != afterFp, "live composite pixels visibly change when equipping Archmage gear");

        // Re-equipping same headgear toggles cleanly back to starter Ginger Locks
        expect(gp.player.equipHeadgear(archHat), "re-selecting Archmage Hat toggles back to starter hair");
        expect("ginger".equals(gp.player.getActiveHeadLayer()), "head layer returns to ginger");
        expect(gp.player.defense == baseDef + 11, "defense drops by Archmage Hat value when toggled off");

        // Cross-class gear guard
        Entity fighterHelm = gp.eGenerator.getObject("Sovereign Helm");
        expect(!gp.player.equipHeadgear(fighterHelm), "Scholar cannot wear Fighter-only Sovereign Helm");
    }

    private static void testBlacksmithHeroGearFullProgressionAllHeroes() {
        for (HeroClass hero : HeroClass.values()) {
            Gamepanel gp = createHeadlessGame(hero.legacyId);
            gp.ui.openBlacksmith(0);
            expect(gp.ui.blacksmithTab == 0, hero + " blacksmith starts on tab 0 (Tools)");
            gp.keyH.blacksmithState(KeyEvent.VK_D);
            expect(gp.ui.blacksmithTab == 1, hero + " [D] moves from Tools(0) -> Geodes(1)");
            gp.keyH.blacksmithState(KeyEvent.VK_D);
            expect(gp.ui.blacksmithTab == 2, hero + " [D] moves from Geodes(1) -> Hero Gear(2)");
            gp.drawToTempScreen(); // verify Hero Gear tab renders cleanly

            // Supply ample bars and coins, then forge every single tier up to Endgame
            gp.player.coin = 50000;
            addBars(gp, new objCopperBar(gp), 99);
            addBars(gp, new objIronBar(gp), 99);
            addBars(gp, new objGoldBar(gp), 99);

            int forgedCount = 0;
            while (true) {
                List<BlacksmithSystem.HeroGearOffer> offers = gp.blacksmith.getAvailableHeroGearOffers(gp.player);
                if (offers.isEmpty()) break;
                BlacksmithSystem.HeroGearOffer offer = offers.get(0);
                expect(gp.blacksmith.canAffordHeroGear(gp.player, offer), hero + " can afford " + offer.toName);
                expect(gp.blacksmith.forgeHeroGear(gp.player, offer), hero + " forges " + offer.toName);
                forgedCount++;
                expect(forgedCount < 30, "forging terminates cleanly without infinite loop");
            }

            String expectedEndWpn = hero.weaponProgression[hero.weaponProgression.length - 1];
            String expectedEndArmor = hero.armorProgression[hero.armorProgression.length - 1];
            String expectedEndHead = hero.headProgression[hero.headProgression.length - 1];
            expect(expectedEndWpn.equals(gp.player.currentWeapon.name),
                    hero + " reaches endgame weapon " + expectedEndWpn);
            expect(expectedEndArmor.equals(gp.player.currentArmor.name),
                    hero + " reaches endgame armor " + expectedEndArmor);
            expect(expectedEndHead.equals(gp.player.currentHeadgear.name),
                    hero + " reaches endgame headgear " + expectedEndHead);
            expect(gp.player.attack == 28, hero + " endgame attack is 28");
            expect(gp.player.defense >= 20, hero + " endgame defense includes Armor(11)+Head(8)+Shield(1)");
        }
    }

    private static void addBars(Gamepanel gp, Entity bar, int qty) {
        bar.amount = qty;
        gp.player.canObtainItem(bar);
    }

    private static void captureVisualChecks(String outDir) throws Exception {
        File dir = new File(outDir);
        dir.mkdirs();

        // 1. Choose Your Hero screen (4-hero roster)
        Gamepanel gp = createHeadlessGame("FIGHTER");
        gp.gameState = gp.titleState;
        gp.ui.titleScreenState = 1;
        gp.ui.commandNum = 2; // Highlight Scholar
        gp.drawToTempScreen();
        ImageIO.write(gp.captureFrame(), "png", new File(dir, "in_game_hero_select.png"));

        // 2. Forged Endgame Wanderer on Character Screen ([C])
        Gamepanel gpW = createHeadlessGame("BLACKHAIR");
        gpW.ui.userName = "Kael";
        gpW.player.coin = 2450;
        addBars(gpW, new objCopperBar(gpW), 50);
        addBars(gpW, new objIronBar(gpW), 50);
        addBars(gpW, new objGoldBar(gpW), 50);
        for (int i = 0; i < 6; i++) {
            List<BlacksmithSystem.HeroGearOffer> ofs = gpW.blacksmith.getAvailableHeroGearOffers(gpW.player);
            for (BlacksmithSystem.HeroGearOffer o : ofs) gpW.blacksmith.forgeHeroGear(gpW.player, o);
        }
        gpW.gameState = gpW.characterState;
        gpW.drawToTempScreen();
        ImageIO.write(gpW.captureFrame(), "png", new File(dir, "in_game_character_equip.png"));

        // 3. Blacksmith Hero Gear tab on Ranger (previewing Valkyrie Mail!)
        Gamepanel gpR = createHeadlessGame("GIRL");
        gpR.player.coin = 5000;
        addBars(gpR, new objCopperBar(gpR), 30);
        addBars(gpR, new objIronBar(gpR), 30);
        addBars(gpR, new objGoldBar(gpR), 30);
        for (int step = 0; step < 4; step++) {
            for (BlacksmithSystem.HeroGearOffer o : gpR.blacksmith.getAvailableHeroGearOffers(gpR.player)) {
                gpR.blacksmith.forgeHeroGear(gpR.player, o);
            }
        }
        gpR.ui.openBlacksmith(2);
        gpR.ui.blacksmithCursor = 1; // Preview Valkyrie Mail
        for (int f = 0; f < 150; f++) gpR.drawToTempScreen(); // let toast expire cleanly
        ImageIO.write(gpR.captureFrame(), "png", new File(dir, "in_game_blacksmith_gear.png"));

        // 4. Live in-world Veridale Town + HUD portrait for Endgame Scholar
        Gamepanel gpS = createHeadlessGame("SCHOOLGIRL");
        gpS.ui.userName = "Lyra";
        gpS.player.coin = 9999;
        addBars(gpS, new objCopperBar(gpS), 99);
        addBars(gpS, new objIronBar(gpS), 99);
        addBars(gpS, new objGoldBar(gpS), 99);
        while (!gpS.blacksmith.getAvailableHeroGearOffers(gpS.player).isEmpty()) {
            for (BlacksmithSystem.HeroGearOffer o : gpS.blacksmith.getAvailableHeroGearOffers(gpS.player)) {
                gpS.blacksmith.forgeHeroGear(gpS.player, o);
            }
        }
        gpS.gameState = gpS.playState;
        gpS.ui.settleHudIntro(ui.UIMotion.millis());
        for (int f = 0; f < 150; f++) gpS.drawToTempScreen();
        ImageIO.write(gpS.captureFrame(), "png", new File(dir, "in_game_world_hud.png"));

        // 5. Crisp 4-Hero Starter vs Endgame + Attack Pose Sheet rendered through HeroSpriteRenderer
        BufferedImage sheet = new BufferedImage(520, 290, BufferedImage.TYPE_INT_ARGB);
        Graphics2D sg = sheet.createGraphics();
        sg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        sg.setColor(new Color(0x96a652));
        sg.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
        HeroClass[] roster = HeroClass.values();
        for (int i = 0; i < roster.length; i++) {
            HeroClass h = roster[i];
            int bx = 18 + i * 124;
            // Row 1: Starter Idle (3x)
            HeroSpriteRenderer.drawHeroCentered(sg, h, "down", 0,
                    h.starterArmorLayer, h.starterHeadLayer, h.starterWeaponLayer, false,
                    bx, 12, 108, 86, true);
            // Row 2: Endgame Idle (3x)
            String endW = objHeroGear.specForName(h.weaponProgression[h.weaponProgression.length - 1]).layerId;
            String endA = objHeroGear.specForName(h.armorProgression[h.armorProgression.length - 1]).layerId;
            String endH = objHeroGear.specForName(h.headProgression[h.headProgression.length - 1]).layerId;
            HeroSpriteRenderer.drawHeroCentered(sg, h, "down", 0,
                    endA, endH, endW, false,
                    bx, 104, 108, 86, true);
            // Row 3: Endgame Attack Pose (3x)
            HeroSpriteRenderer.drawHeroCentered(sg, h, "down", 1,
                    endA, endH, endW, true,
                    bx, 196, 108, 86, true);
        }
        sg.dispose();
        ImageIO.write(sheet, "png", new File(dir, "in_game_4hero_sheet.png"));
    }

    private static void expect(boolean ok, String what) {
        checks++;
        if (!ok) {
            throw new AssertionError("FAIL: " + what);
        }
    }
}
