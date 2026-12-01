import combat.CombatSpriteBank;
import combat.ScholarCombatSystem;
import entity.Entity;
import entity.HeroClass;
import entity.HeroSpriteRenderer;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import mining.MineFloor;
import monster.Green_Slime;
import my2dgame.Gamepanel;
import objectclass.objHeroGear;
import objectclass.objMineGear;

/**
 * Deterministic 60 Hz verification suite for the Scholar (Elemental Archmage) Combat System:
 *  1. Verifies all 249 new native pixel-art assets (7 wands x 6 poses, 4 floating grimoires x 5 views,
 *     7 gear-evolving spell VFX tiers, 15 Archmage elemental VFX, and 6 HUD skill icons).
 *  2. Verifies deliberate explosive 3-Cast Arcane Cadence (Arcane Splash Orb -> Twin Homing Orbs ->
 *     Starburst Nova Orb AoE detonation + Resonance + Mana gain).
 *  3. Verifies Arcane Barrier (-70% dmg) and timed Mana Reflect (first 12 ticks: 0 dmg, Counter Pulse
 *     damage/stun/resonance + +28 Mana).
 *  4. Verifies all 5 Archmage skills ([U] Arcane Blink i-frame teleport + explosive departure rune,
 *     [I] Frost Nova 360° Freeze -> SHATTER +35% crit synergy, [O] Ember Meteor volcanic impact + DoT crater,
 *     [P] Chain Lightning multi-enemy pixel arcs, [Y] Astral Convergence 100-Mana Aura + Overcharge).
 *  5. Verifies 7-tier Wand VFX resolution and all 4 visible 5th-layer Floating Grimoires.
 *  6. Verifies full Mines (mineState) Scholar combat parity and live HUD/pose rendering (+ optional --shots).
 */
public class ScholarCombatReplayTest {
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        String shotsDir = null;
        for (int i = 0; i < args.length - 1; i++) {
            if ("--shots".equals(args[i])) {
                shotsDir = args[i + 1];
            }
        }

        testAllScholarCombatAssetsExist();
        testExplosiveThreeCastCadenceAndHoming();
        testArcaneBarrierAndManaReflect();
        testAllFiveArchmageSkillsAndShatterOvercharge();
        testSevenTierVfxAndFloatingGrimoires();
        testMinesCombatParityAndLiveRendering(shotsDir);

        System.out.println("PASS scholar-combat-replay checks=" + checks);
        System.exit(0);
    }

    private static Gamepanel createArena() {
        Gamepanel gp = new Gamepanel();
        gp.ui.chosen = "SCHOOLGIRL";
        gp.player.setClass();
        gp.setupgame();
        gp.gameState = gp.playState;
        gp.currentMap = 0;
        gp.currentArea = gp.outside;
        gp.drawToTempScreen();

        for (int i = 0; i < gp.monster[0].length; i++) gp.monster[0][i] = null;
        for (int i = 0; i < gp.obj[0].length; i++) gp.obj[0][i] = null;

        gp.player.worldx = 26 * gp.PlayerTileSize;
        gp.player.worldy = 30 * gp.PlayerTileSize;
        gp.player.direction = "right";
        gp.player.maxLife = 20;
        gp.player.life = 20;
        gp.player.invincible = false;
        gp.player.invinciblecount = 0;
        gp.fighterCombat.reset();
        gp.rangerCombat.reset();
        gp.scholarCombat.reset();
        return gp;
    }

    private static Green_Slime spawnSlime(Gamepanel gp, int slot, double tileX, double tileY, int hp) {
        Green_Slime slime = new Green_Slime(gp);
        slime.worldx = tileX * gp.PlayerTileSize;
        slime.worldy = tileY * gp.PlayerTileSize;
        slime.maxLife = hp;
        slime.life = hp;
        slime.attackCooldownTicks = 999;
        gp.monster[0][slot] = slime;
        return slime;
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
        long h = 1469598103934665603L;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                h = (h ^ img.getRGB(x, y)) * 1099511628211L;
            }
        }
        return h;
    }

    private static void testAllScholarCombatAssetsExist() {
        String[] wands = {"wood_wand", "sapphire_wand", "amethyst_wand", "verdant_wand",
                "frost_wand", "ember_wand", "starlight_wand"};
        String[] poses = {"channel", "channel_flip", "release", "release_flip", "sky", "sky_flip"};
        for (String w : wands) {
            for (String p : poses) {
                BufferedImage img = HeroSpriteRenderer.loadLayer(HeroClass.SCHOLAR, "wand_" + w + "_" + p + ".png");
                expect(img != null && img.getWidth() == 16 && img.getHeight() == 16 && hasOpaque(img),
                        "wand pose wand_" + w + "_" + p);
            }
        }

        String[] tomes = {"tome_novice", "tome_frost", "tome_ember", "tome_astral"};
        String[] tPoses = {"down", "up", "left", "right", "guard"};
        for (String t : tomes) {
            for (String p : tPoses) {
                BufferedImage img = HeroSpriteRenderer.loadLayer(HeroClass.SCHOLAR, "shield_" + t + "_" + p + ".png");
                expect(img != null && img.getWidth() == 12 && img.getHeight() == 12 && hasOpaque(img),
                        "grimoire layer shield_" + t + "_" + p);
            }
        }

        for (String tier : CombatSpriteBank.SCHOLAR_TIER_IDS) {
            for (int f = 1; f <= 3; f++) {
                expect(hasOpaque(CombatSpriteBank.loadScholarVfx("orb_" + tier + "_" + f)), "orb " + tier + " " + f);
                expect(hasOpaque(CombatSpriteBank.loadScholarVfx("starorb_" + tier + "_" + f)), "starorb " + tier + " " + f);
                expect(hasOpaque(CombatSpriteBank.loadScholarVfx("cast_flash_" + tier + "_" + f)), "cast_flash " + tier + " " + f);
            }
            for (int f = 1; f <= 4; f++) {
                expect(hasOpaque(CombatSpriteBank.loadScholarVfx("orb_burst_" + tier + "_" + f)), "orb_burst " + tier + " " + f);
            }
            for (int f = 1; f <= 5; f++) {
                expect(hasOpaque(CombatSpriteBank.loadScholarVfx("starburst_" + tier + "_" + f)), "starburst " + tier + " " + f);
            }
        }

        for (int f = 1; f <= 2; f++) expect(hasOpaque(CombatSpriteBank.loadScholarVfx("barrier_ward_" + f)), "barrier_ward " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadScholarVfx("reflect_pulse_" + f)), "reflect_pulse " + f);
        for (int f = 1; f <= 3; f++) expect(hasOpaque(CombatSpriteBank.loadScholarVfx("blink_rune_" + f)), "blink_rune " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadScholarVfx("blink_burst_" + f)), "blink_burst " + f);
        for (int f = 1; f <= 5; f++) expect(hasOpaque(CombatSpriteBank.loadScholarVfx("frost_nova_" + f)), "frost_nova " + f);
        for (int f = 1; f <= 2; f++) expect(hasOpaque(CombatSpriteBank.loadScholarVfx("frozen_shell_" + f)), "frozen_shell " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadScholarVfx("shatter_burst_" + f)), "shatter_burst " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadScholarVfx("meteor_sigil_" + f)), "meteor_sigil " + f);
        for (int f = 1; f <= 3; f++) expect(hasOpaque(CombatSpriteBank.loadScholarVfx("meteor_rock_" + f)), "meteor_rock " + f);
        for (int f = 1; f <= 5; f++) expect(hasOpaque(CombatSpriteBank.loadScholarVfx("meteor_boom_" + f)), "meteor_boom " + f);
        for (int f = 1; f <= 3; f++) expect(hasOpaque(CombatSpriteBank.loadScholarVfx("ember_crater_" + f)), "ember_crater " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadScholarVfx("lightning_hit_" + f)), "lightning_hit " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadScholarVfx("astral_ring_" + f)), "astral_ring " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadScholarVfx("astral_aura_" + f)), "astral_aura " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadScholarVfx("resonance_mark_" + f)), "resonance_mark " + f);

        String[] icons = {
                "scholar_arcane_blink", "scholar_frost_nova", "scholar_ember_meteor",
                "scholar_chain_lightning", "scholar_arcane_barrier", "scholar_astral_convergence"
        };
        for (String ic : icons) {
            BufferedImage img = CombatSpriteBank.loadSkillIcon(ic);
            expect(img != null && img.getWidth() == 16 && img.getHeight() == 16 && hasOpaque(img), "skill icon " + ic);
        }
    }

    private static void testExplosiveThreeCastCadenceAndHoming() {
        Gamepanel gp = createArena();
        Green_Slime s1 = spawnSlime(gp, 0, 29.0, 30.0, 180);
        Green_Slime s2 = spawnSlime(gp, 1, 29.3, 30.5, 180); // clustered neighbor caught by explosive splash!

        // Cast 1: Weighty Explosive Arcane Orb (48px AoE splash hits BOTH clustered slimes!)
        expect(gp.player.startAttack(), "cast 1 starts");
        expect(gp.scholarCombat.comboStep == 1, "cast step is 1");
        boolean sawChannel = false, sawRelease = false;
        for (int t = 0; t < 30; t++) {
            gp.update();
            HeroSpriteRenderer.CombatPose p = gp.scholarCombat.getActiveCombatPose(false);
            if (p == HeroSpriteRenderer.CombatPose.WAND_CHANNEL) sawChannel = true;
            if (p == HeroSpriteRenderer.CombatPose.WAND_RELEASE) sawRelease = true;
        }
        expect(sawChannel && sawRelease, "cast 1 visits WAND_CHANNEL -> WAND_RELEASE");
        expect(gp.scholarCombat.orbsCastCount == 1 && gp.scholarCombat.explosionsCount >= 1, "cast 1 orb explodes");
        expect(s1.life < 180 && s2.life < 180, "cast 1 AoE splash damages BOTH clustered enemies: s1=" + s1.life + " s2=" + s2.life);
        expect(gp.scholarCombat.mana == 12, "cast 1 grants +12 Mana, got " + gp.scholarCombat.mana);

        // Cast 2: Twin Homing Splash Orbs (curves onto off-axis enemy!)
        s1.worldx = 29.0 * gp.PlayerTileSize;
        s1.worldy = 29.3 * gp.PlayerTileSize; // off-axis above!
        gp.monster[0][1] = null;
        int hpBefore2 = s1.life;
        expect(gp.player.startAttack(), "cast 2 chains cleanly");
        expect(gp.scholarCombat.comboStep == 2, "cast step advances to 2");
        for (int t = 0; t < 38; t++) gp.update();
        expect(gp.scholarCombat.orbsCastCount == 3, "cast 2 launches 2 homing orbs (+2, total 3)");
        expect(hpBefore2 - s1.life >= 12, "twin homing orbs curve onto off-axis target: dealt=" + (hpBefore2 - s1.life));
        expect(gp.scholarCombat.mana == 26, "cast 2 grants +14 Mana (total 26), got " + gp.scholarCombat.mana);

        // Cast 3: Giant Starburst Splash Orb (WAND_SKY -> huge 80px explosion + stagger + Resonance!)
        s1.worldx = 29.0 * gp.PlayerTileSize;
        s1.worldy = 30.0 * gp.PlayerTileSize;
        int hpBefore3 = s1.life;
        expect(gp.player.startAttack(), "cast 3 chains cleanly");
        expect(gp.scholarCombat.comboStep == 3, "cast step advances to 3");
        boolean sawSky = false;
        for (int t = 0; t < 48; t++) {
            gp.update();
            if (gp.scholarCombat.getActiveCombatPose(false) == HeroSpriteRenderer.CombatPose.WAND_SKY) sawSky = true;
        }
        expect(sawSky, "cast 3 hoists wand skyward in WAND_SKY pose");
        expect(hpBefore3 - s1.life >= 15, "Starburst Nova Orb deals massive AoE burst: dealt=" + (hpBefore3 - s1.life));
        expect(s1.resonanceTicks > 200, "Starburst Nova Orb primes Arcane Resonance");
        expect(gp.scholarCombat.mana == 46, "cast 3 grants +20 Mana (total 46), got " + gp.scholarCombat.mana);
        expect(gp.scholarCombat.comboStep == 0, "3-cast cadence resets cleanly");
    }

    private static void testArcaneBarrierAndManaReflect() {
        Gamepanel gp = createArena();
        Green_Slime slime = spawnSlime(gp, 0, 27.0, 30.0, 120);

        // 1. Timed Mana Reflect (hit arrives inside first 12 ticks of holding H)
        gp.scholarCombat.setBarrierHeld(true);
        for (int t = 0; t < 4; t++) gp.update();
        expect(gp.scholarCombat.isReflectWindowActive(), "barrier within first 12 ticks opens Mana Reflect window");
        int hpBefore = gp.player.life;
        int slimeBefore = slime.life;
        boolean tookDmg = gp.player.receiveCombatDamage(slime, 8, "left");
        expect(!tookDmg && gp.player.life == hpBefore, "Mana Reflect nullifies 100% incoming damage");
        expect(gp.scholarCombat.reflectCount == 1, "reflect counter increments");
        expect(gp.scholarCombat.mana == 28, "Mana Reflect grants +28 Mana");
        expect(slime.life < slimeBefore && slime.stunTicks > 40 && slime.resonanceTicks > 200,
                "Counter Pulse damages, stuns, and primes Resonance on attacker");

        // 2. Standard Arcane Barrier (held past 12 ticks -> 70% mitigation + +12 Mana)
        gp.scholarCombat.setBarrierHeld(false);
        for (int t = 0; t < 14; t++) gp.update();
        gp.player.invincible = false;
        gp.scholarCombat.setBarrierHeld(true);
        for (int t = 0; t < 16; t++) gp.update();
        expect(gp.scholarCombat.isBarrierActive() && !gp.scholarCombat.isReflectWindowActive(),
                "holding barrier past 12 ticks transitions to standard Arcane Ward");
        int hpBeforeWard = gp.player.life;
        gp.player.receiveCombatDamage(slime, 10, "left");
        int wardLoss = hpBeforeWard - gp.player.life;
        expect(wardLoss >= 1 && wardLoss <= 3, "Arcane Barrier mitigates ~70% damage (lost " + wardLoss + " from 10)");
        expect(gp.scholarCombat.wardCount == 1, "ward counter increments");
        expect(gp.scholarCombat.mana == 40, "Arcane Barrier grants +12 Mana (total 40)");
    }

    private static void testAllFiveArchmageSkillsAndShatterOvercharge() {
        Gamepanel gp = createArena();

        // Skill 1: [U] Arcane Blink (teleports forward with i-frames + departure rune explodes on pursuer!)
        Green_Slime pursuer = spawnSlime(gp, 0, 26.2, 30.0, 120);
        double startX = gp.player.worldx;
        expect(gp.scholarCombat.triggerSkill(ScholarCombatSystem.ActiveSkill.ARCANE_BLINK, false), "Arcane Blink triggers");
        boolean sawBlinkIframes = false;
        for (int t = 0; t < 20; t++) {
            gp.update();
            if (gp.player.isDodgeInvincible()) sawBlinkIframes = true;
        }
        expect(sawBlinkIframes, "Arcane Blink grants real i-frames");
        expect(gp.player.worldx > startX + 80, "Arcane Blink phase-teleports forward");
        expect(pursuer.life < 120, "departure Blink Rune detonates on pursuer: hp=" + pursuer.life);

        // Skill 2: [I] Frost Nova (360° Freeze -> follow-up spell triggers SHATTER +35% crit!)
        gp.player.worldx = 26 * gp.PlayerTileSize;
        gp.monster[0][0] = null;
        Green_Slime f1 = spawnSlime(gp, 1, 27.2, 30.0, 150);
        Green_Slime f2 = spawnSlime(gp, 2, 25.0, 30.0, 150);
        expect(gp.scholarCombat.triggerSkill(ScholarCombatSystem.ActiveSkill.FROST_NOVA, false), "Frost Nova triggers");
        for (int t = 0; t < 26; t++) gp.update();
        expect(f1.life < 150 && f2.life < 150, "Frost Nova hits surrounded foes on both sides");
        expect(f1.freezeTicks > 70 && f1.stunTicks > 70, "Frost Nova freezes & stuns victims");

        // Follow-up Cast 1 shatters frozen f1 for +35% SHATTER bonus!
        int hpBeforeShatter = f1.life;
        expect(gp.player.startAttack(), "follow-up orb cast starts");
        for (int t = 0; t < 32; t++) gp.update();
        expect(gp.scholarCombat.shatterCount >= 1, "hitting frozen enemy triggers SHATTER! bonus crit");
        expect(hpBeforeShatter - f1.life >= 14, "Shatter crit deals amplified burst: dealt=" + (hpBeforeShatter - f1.life));

        // Skill 3: [O] Ember Meteor (delayed sky meteor + huge impact + scorching DoT crater!)
        gp.monster[0][1] = null;
        gp.monster[0][2] = null;
        Green_Slime mTarget = spawnSlime(gp, 3, 28.2, 30.0, 260);
        expect(gp.scholarCombat.triggerSkill(ScholarCombatSystem.ActiveSkill.EMBER_METEOR, false), "Ember Meteor triggers");
        for (int t = 0; t < 32; t++) gp.update();
        int meteorImpactDmg = 260 - mTarget.life;
        expect(meteorImpactDmg >= 18, "Ember Meteor impact deals heavy volcanic burst (" + meteorImpactDmg + ")");
        expect(gp.scholarCombat.craters.size() == 1, "Ember Meteor leaves scorching burn crater");
        int hpAfterImpact = mTarget.life;
        for (int t = 0; t < 85; t++) gp.update();
        expect(mTarget.life < hpAfterImpact, "Ember Crater pulses scorching DoT damage");

        // Skill 4: [P] Chain Lightning (leaps across 3 spread enemies!)
        gp.monster[0][3] = null;
        Green_Slime c1 = spawnSlime(gp, 4, 28.0, 30.0, 150);
        Green_Slime c2 = spawnSlime(gp, 5, 30.5, 29.0, 150);
        Green_Slime c3 = spawnSlime(gp, 6, 32.5, 31.0, 150);
        expect(gp.scholarCombat.triggerSkill(ScholarCombatSystem.ActiveSkill.CHAIN_LIGHTNING, false), "Chain Lightning triggers");
        for (int t = 0; t < 28; t++) gp.update();
        expect(c1.life < 150 && c2.life < 150 && c3.life < 150,
                "Chain Lightning arcs across all 3 enemies: c1=" + c1.life + " c2=" + c2.life + " c3=" + c3.life);
        expect(gp.scholarCombat.lightningChainsCount >= 3, "recorded 3+ lightning chain jumps");

        // Skill 5: [Y] Astral Convergence at 100 Mana -> Resonance + Astral Aura + Overcharged Ember Meteor!
        gp.monster[0][4] = null;
        gp.monster[0][5] = null;
        gp.monster[0][6] = null;
        gp.scholarCombat.mana = 100;
        gp.scholarCombat.cdEmberMeteor = 0;
        Green_Slime overTarget = spawnSlime(gp, 7, 28.2, 30.0, 320);
        expect(gp.scholarCombat.triggerSkill(ScholarCombatSystem.ActiveSkill.ASTRAL_CONVERGENCE, false), "Astral Convergence triggers at 100 Mana");
        expect(gp.scholarCombat.mana == 0, "Astral Convergence consumes 100 Mana");
        expect(gp.scholarCombat.isAstralAuraActive(), "Astral Aura active");
        expect(gp.scholarCombat.nextSkillOvercharged, "Astral Convergence primes nextSkillOvercharged");
        for (int t = 0; t < 24; t++) gp.update();
        expect(overTarget.resonanceTicks > 250, "Astral Convergence primes Resonance on nearby foes");

        int hpPreOverMeteor = overTarget.life;
        expect(gp.scholarCombat.triggerSkill(ScholarCombatSystem.ActiveSkill.EMBER_METEOR, false), "Overcharged Ember Meteor triggers");
        expect(!gp.scholarCombat.nextSkillOvercharged, "Overcharge consumed on cast");
        for (int t = 0; t < 32; t++) gp.update();
        int overMeteorDmg = hpPreOverMeteor - overTarget.life;
        expect(overMeteorDmg > meteorImpactDmg + 18,
                "Overcharged + Astral + Resonant Meteor hits dramatically harder: " + overMeteorDmg + " vs " + meteorImpactDmg);
    }

    private static void testSevenTierVfxAndFloatingGrimoires() {
        Gamepanel gp = createArena();
        String[] wands = {"Wood Wand", "Sapphire Wand", "Amethyst Wand", "Verdant Wand",
                "Frost Wand", "Ember Wand", "Starlight Wand"};
        for (int i = 0; i < wands.length; i++) {
            Entity w = objHeroGear.forName(gp, wands[i]);
            expect(CombatSpriteBank.resolveScholarWeaponTierIndex(w) == i, wands[i] + " resolves Scholar VFX tier " + i);
        }

        // Verify all 4 visible 5th-layer Floating Grimoires produce distinct rendered pixels!
        long[] fps = new long[4];
        String[] tomeLayers = {"tome_novice", "tome_frost", "tome_ember", "tome_astral"};
        for (int i = 0; i < tomeLayers.length; i++) {
            BufferedImage img = new BufferedImage(96, 96, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = img.createGraphics();
            HeroSpriteRenderer.drawHero(g2, HeroClass.SCHOLAR, "down", 0,
                    "archmage", "archmage", "starlight_wand", tomeLayers[i],
                    HeroSpriteRenderer.CombatPose.WAND_WARD, 24, 24, 2);
            g2.dispose();
            fps[i] = fingerprint(img);
        }
        expect(fps[0] != fps[1] && fps[1] != fps[2] && fps[2] != fps[3],
                "all 4 visible Floating Grimoires produce distinct rendered pixels");

        Entity frostC = objHeroGear.forName(gp, "Frost Codex");
        Entity emberG = objHeroGear.forName(gp, "Ember Grimoire");
        Entity astralL = objHeroGear.forName(gp, "Astral Lexicon");
        Entity frostS = objMineGear.forName(gp, objMineGear.FROSTGUARD_SHIELD);
        expect("tome_frost".equals(HeroSpriteRenderer.resolveShieldLayer(HeroClass.SCHOLAR, frostC)), "Frost Codex resolves");
        expect("tome_ember".equals(HeroSpriteRenderer.resolveShieldLayer(HeroClass.SCHOLAR, emberG)), "Ember Grimoire resolves");
        expect("tome_astral".equals(HeroSpriteRenderer.resolveShieldLayer(HeroClass.SCHOLAR, astralL)), "Astral Lexicon resolves");
        expect("tome_frost".equals(HeroSpriteRenderer.resolveShieldLayer(HeroClass.SCHOLAR, frostS)), "Frostguard maps to Frost Codex on Scholar");
    }

    private static void testMinesCombatParityAndLiveRendering(String shotsDir) throws Exception {
        Gamepanel gp = createArena();
        // Equip Endgame Archmage gear for live visual verification!
        gp.player.currentWeapon = objHeroGear.forName(gp, "Starlight Wand");
        gp.player.currentArmor = objHeroGear.forName(gp, "Archmage Regalia");
        gp.player.currentHeadgear = objHeroGear.forName(gp, "Archmage Hat");
        gp.player.currentShield = objHeroGear.forName(gp, "Astral Lexicon");
        gp.player.attack = gp.player.getAttack();
        gp.player.defense = gp.player.getDefense();
        gp.player.refreshHeroSprites();

        if (shotsDir != null) {
            File dir = new File(shotsDir);
            dir.mkdirs();

            // Shot 1: Overworld Frost Nova + Frozen Crystal Shells + Falling Ember Meteor + Astral Aura + HUD!
            Green_Slime o1 = spawnSlime(gp, 0, 27.4, 30.0, 260);
            Green_Slime o2 = spawnSlime(gp, 1, 29.0, 30.0, 260);
            Green_Slime o3 = spawnSlime(gp, 2, 30.6, 29.5, 260);
            gp.scholarCombat.astralAuraTicks = 500;
            gp.scholarCombat.nextSkillOvercharged = true;
            gp.scholarCombat.triggerSkill(ScholarCombatSystem.ActiveSkill.FROST_NOVA, false);
            for (int t = 0; t < 25; t++) gp.update();
            gp.scholarCombat.triggerSkill(ScholarCombatSystem.ActiveSkill.EMBER_METEOR, false);
            for (int t = 0; t < 20; t++) gp.update();
            gp.ui.settleHudIntro(ui.UIMotion.millis());
            ImageIO.write(gp.captureFrame(), "png", new File(dir, "scholar_overworld_meteor_frost.png"));

            // Shot 2: Overworld Chain Lightning arcing across 3 enemies + Starburst Splash!
            for (int t = 0; t < 16; t++) gp.update();
            o1.life = 220; o2.life = 220; o3.life = 220;
            gp.scholarCombat.nextSkillOvercharged = true;
            gp.scholarCombat.triggerSkill(ScholarCombatSystem.ActiveSkill.CHAIN_LIGHTNING, false);
            for (int t = 0; t < 12; t++) gp.update();
            ImageIO.write(gp.captureFrame(), "png", new File(dir, "scholar_overworld_lightning.png"));
        }

        // Mines parity: Frost Nova + Chain Lightning + Mana Reflect + Wand Orb Cast!
        gp.mine.enterFloor(1);
        expect(gp.gameState == gp.mineState && gp.mine.currentFloor != null, "entered Mine Floor 1");

        MineFloor.MineEnemy en1 = new MineFloor.MineEnemy(5, 3, "Cavern Slime", 180, 2, 12);
        MineFloor.MineEnemy en2 = new MineFloor.MineEnemy(7, 3, "Cavern Slime", 180, 2, 12);
        gp.mine.currentFloor.enemies.clear();
        gp.mine.currentFloor.enemies.add(en1);
        gp.mine.currentFloor.enemies.add(en2);
        gp.mine.currentFloor.rocks.clear();
        gp.mine.playerX = 2 * 48.0;
        gp.mine.playerY = 3 * 48.0;
        gp.mine.playerDir = "right";
        gp.scholarCombat.cdChainLightning = 0;
        gp.scholarCombat.astralAuraTicks = 400;

        expect(gp.mine.triggerAction(), "Mine Scholar wand cast launches explosive orb");
        for (int t = 0; t < 26; t++) gp.update();
        expect(en1.hp < 180, "Mine explosive orb damages Cavern Slime: hp=" + en1.hp);

        expect(gp.scholarCombat.triggerSkill(ScholarCombatSystem.ActiveSkill.CHAIN_LIGHTNING, true), "Mine Chain Lightning triggers");
        for (int t = 0; t < 26; t++) {
            gp.update();
            if (t == 12) {
                gp.drawToTempScreen();
                if (shotsDir != null) {
                    ImageIO.write(gp.captureFrame(), "png", new File(shotsDir, "scholar_mine_combat.png"));
                }
            }
        }
        expect(en2.hp < 180, "Mine Chain Lightning leaps to second Cavern Slime: hp=" + en2.hp);

        // Verify Mine Mana Reflect blocks contact damage & stuns enemy!
        gp.scholarCombat.setBarrierHeld(true);
        for (int t = 0; t < 3; t++) gp.update();
        en1.x = gp.mine.playerX + 10;
        en1.y = gp.mine.playerY;
        en1.hitCooldown = 0;
        en1.stunTicks = 0;
        int hpPreReflect = gp.player.life;
        gp.update();
        expect(gp.player.life == hpPreReflect && gp.scholarCombat.reflectCount >= 1 && en1.stunTicks > 0,
                "Mine Mana Reflect negates contact damage & stuns MineEnemy");

        // Verify Character Screen GRIMOIRE slot & 3x Pose/Grimoire Alignment sheet
        gp.mine.exitMine();
        gp.gameState = gp.characterState;
        gp.drawToTempScreen();
        if (shotsDir != null) {
            ImageIO.write(gp.captureFrame(), "png", new File(shotsDir, "scholar_character_grimoire.png"));

            BufferedImage sheet = new BufferedImage(760, 520, BufferedImage.TYPE_INT_ARGB);
            Graphics2D sg = sheet.createGraphics();
            sg.setColor(new Color(0x363F54));
            sg.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
            String[] dirs = {"down", "left", "right", "up"};
            HeroSpriteRenderer.CombatPose[] poses = {
                    HeroSpriteRenderer.CombatPose.IDLE,
                    HeroSpriteRenderer.CombatPose.WAND_WARD,
                    HeroSpriteRenderer.CombatPose.WAND_CHANNEL,
                    HeroSpriteRenderer.CombatPose.WAND_RELEASE,
                    HeroSpriteRenderer.CombatPose.WAND_SKY
            };
            String[] gIds = {"tome_novice", "tome_frost", "tome_ember", "tome_astral"};
            String[] wIds = {"wood_wand", "frost_wand", "ember_wand", "starlight_wand"};
            String[] aIds = {"novice", "cryo", "pyro", "archmage"};
            String[] hIds = {"ginger", "cryo", "pyro", "archmage"};
            for (int row = 0; row < 4; row++) {
                String d = dirs[row];
                for (int col = 0; col < poses.length; col++) {
                    int tier = Math.min(3, col % 4);
                    int tx = 30 + col * 144;
                    int ty = 20 + row * 124;
                    HeroSpriteRenderer.drawHero(sg, HeroClass.SCHOLAR, d, 0,
                            aIds[tier], hIds[tier], wIds[tier], gIds[tier],
                            poses[col], tx, ty, 3);
                }
            }
            sg.dispose();
            ImageIO.write(sheet, "png", new File(shotsDir, "scholar_pose_alignment_3x.png"));
        }
    }

    private static void expect(boolean ok, String what) {
        checks++;
        if (!ok) {
            throw new AssertionError("FAIL: " + what);
        }
    }
}
