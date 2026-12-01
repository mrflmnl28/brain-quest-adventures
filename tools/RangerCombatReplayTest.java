import combat.CombatSpriteBank;
import combat.RangerCombatSystem;
import entity.Entity;
import entity.HeroClass;
import entity.HeroSpriteRenderer;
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
 * Deterministic 60 Hz verification suite for the Ranger Combat System:
 *  1. Verifies all 348 new native pixel-art assets (6 bows x 6 combat poses, 4 back quivers x 5 views,
 *     6 gear-evolving VFX tiers, 9 tactical VFX, and 6 HUD skill icons).
 *  2. Verifies rhythmic 3-shot Bow Cadence (Quick Shot -> Snap Shot -> Twin-Arrow Finisher),
 *     long-range projectile hit detection, Focus gain, and live draw/release bow poses.
 *  3. Verifies Deadeye Snipe Stance ([H] hold/release), golden sweet-spot Perfect Release crit +
 *     Hunter's Mark, and +30% Mark Crit synergy on follow-up arrows.
 *  4. Verifies all 5 Ranger skills ([U] Vault Shot i-frame backstep + slowing fan, [I] Piercing Gale
 *     multi-target rail-arrow, [O] Briar Snare Trap root/stun + mark, [P] Arrow Rain 3-wave sky volley,
 *     [Y] Eagle Eye 100-Focus Aura + next-skill Overcharge).
 *  5. Verifies 6-tier Bow VFX resolution and visible 5th-layer Back Quivers (Leather -> Royal).
 *  6. Verifies full Mines (mineState) Ranger combat parity and live HUD rendering (+ optional --shots).
 */
public class RangerCombatReplayTest {
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        String shotsDir = null;
        for (int i = 0; i < args.length - 1; i++) {
            if ("--shots".equals(args[i])) {
                shotsDir = args[i + 1];
            }
        }

        testAllRangerCombatAssetsExist();
        testRhythmicThreeShotCadenceAndFocus();
        testDeadeyeSnipePerfectReleaseAndHuntersMark();
        testAllFiveRangerSkillsAndOvercharge();
        testSixTierVfxAndVisibleBackQuivers();
        testMinesCombatParityAndLiveRendering(shotsDir);

        System.out.println("PASS ranger-combat-replay checks=" + checks);
        System.exit(0);
    }

    private static Gamepanel createArena() {
        Gamepanel gp = new Gamepanel();
        gp.ui.chosen = "GIRL";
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

    private static void testAllRangerCombatAssetsExist() {
        String[] bows = {"twig", "shortbow", "recurve", "emberbow", "valkyrie_bow", "royal_bow"};
        String[] poses = {"draw", "draw_flip", "release", "release_flip", "sky", "sky_flip"};
        for (String b : bows) {
            for (String p : poses) {
                BufferedImage img = HeroSpriteRenderer.loadLayer(HeroClass.RANGER, "bow_" + b + "_" + p + ".png");
                expect(img != null && img.getWidth() == 16 && img.getHeight() == 16 && hasOpaque(img),
                        "bow pose bow_" + b + "_" + p);
            }
        }

        String[] quivers = {"quiver_leather", "quiver_ember", "quiver_valkyrie", "quiver_royal"};
        String[] qPoses = {"down", "up", "left", "right", "guard"};
        for (String q : quivers) {
            for (String p : qPoses) {
                BufferedImage img = HeroSpriteRenderer.loadLayer(HeroClass.RANGER, "shield_" + q + "_" + p + ".png");
                expect(img != null && img.getWidth() == 12 && img.getHeight() == 12 && hasOpaque(img),
                        "quiver layer shield_" + q + "_" + p);
            }
        }

        String[] dirs = {"right", "down", "left", "up"};
        for (String tier : CombatSpriteBank.RANGER_TIER_IDS) {
            for (String d : dirs) {
                for (int f = 1; f <= 2; f++) {
                    expect(hasOpaque(CombatSpriteBank.loadRangerVfx("arrow_" + tier + "_" + d + "_" + f)),
                            "arrow " + tier + " " + d + " " + f);
                }
                for (int f = 1; f <= 3; f++) {
                    expect(hasOpaque(CombatSpriteBank.loadRangerVfx("pierce_" + tier + "_" + d + "_" + f)),
                            "pierce " + tier + " " + d + " " + f);
                    expect(hasOpaque(CombatSpriteBank.loadRangerVfx("muzzle_" + tier + "_" + d + "_" + f)),
                            "muzzle " + tier + " " + d + " " + f);
                }
            }
            for (int f = 1; f <= 3; f++) {
                expect(hasOpaque(CombatSpriteBank.loadRangerVfx("rain_arrow_" + tier + "_" + f)), "rain_arrow " + tier + " " + f);
                expect(hasOpaque(CombatSpriteBank.loadRangerVfx("hit_spark_" + tier + "_" + f)), "hit_spark " + tier + " " + f);
            }
            for (int f = 1; f <= 4; f++) {
                expect(hasOpaque(CombatSpriteBank.loadRangerVfx("rain_impact_" + tier + "_" + f)), "rain_impact " + tier + " " + f);
            }
        }

        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadRangerVfx("aim_ring_" + f)), "aim_ring " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadRangerVfx("perfect_release_" + f)), "perfect_release " + f);
        for (int f = 1; f <= 2; f++) expect(hasOpaque(CombatSpriteBank.loadRangerVfx("trap_armed_" + f)), "trap_armed " + f);
        for (int f = 1; f <= 5; f++) expect(hasOpaque(CombatSpriteBank.loadRangerVfx("trap_snap_" + f)), "trap_snap " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadRangerVfx("hunters_mark_" + f)), "hunters_mark " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadRangerVfx("rain_zone_" + f)), "rain_zone " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadRangerVfx("eagle_pulse_" + f)), "eagle_pulse " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadRangerVfx("eagle_aura_" + f)), "eagle_aura " + f);
        for (int f = 1; f <= 3; f++) expect(hasOpaque(CombatSpriteBank.loadRangerVfx("vault_gust_" + f)), "vault_gust " + f);

        String[] icons = {
                "ranger_vault_shot", "ranger_piercing_gale", "ranger_briar_snare",
                "ranger_arrow_rain", "ranger_deadeye_aim", "ranger_eagle_eye"
        };
        for (String ic : icons) {
            BufferedImage img = CombatSpriteBank.loadSkillIcon(ic);
            expect(img != null && img.getWidth() == 16 && img.getHeight() == 16 && hasOpaque(img), "skill icon " + ic);
        }
    }

    private static void testRhythmicThreeShotCadenceAndFocus() {
        Gamepanel gp = createArena();
        Green_Slime slime = spawnSlime(gp, 0, 29.5, 30, 150); // 3.5 tiles away — true ranged archery!

        // Shot 1: Quick Shot (1 arrow, +10 Focus)
        expect(gp.player.startAttack(), "shot 1 starts");
        expect(gp.rangerCombat.comboStep == 1, "combo step is 1");
        boolean sawRelease = false;
        for (int t = 0; t < 20; t++) {
            gp.update();
            if (gp.rangerCombat.getActiveCombatPose(false) == HeroSpriteRenderer.CombatPose.BOW_RELEASE) sawRelease = true;
        }
        expect(sawRelease, "shot 1 transitions cleanly into BOW_RELEASE pose");
        expect(gp.rangerCombat.arrowsFiredCount == 1, "shot 1 fires 1 arrow");
        expect(gp.rangerCombat.focus == 10, "shot 1 grants +10 Focus, got " + gp.rangerCombat.focus);
        expect(slime.life == 140, "shot 1 arrow damages distant target by 10: hp=" + slime.life);

        // Shot 2: Snap Shot (1 arrow, 1.12x = 11 dmg, +12 Focus -> 22)
        slime.worldx = 29.5 * gp.PlayerTileSize;
        slime.worldy = 30 * gp.PlayerTileSize;
        expect(gp.player.startAttack(), "shot 2 chains cleanly");
        expect(gp.rangerCombat.comboStep == 2, "combo step advances to 2");
        for (int t = 0; t < 20; t++) gp.update();
        expect(gp.rangerCombat.arrowsFiredCount == 2, "shot 2 fires 1 arrow (total 2)");
        expect(gp.rangerCombat.focus == 22, "shot 2 grants +12 Focus (total 22), got " + gp.rangerCombat.focus);
        expect(slime.life < 130, "shot 2 deals heavier snap shot damage: hp=" + slime.life);

        // Shot 3: Twin-Arrow Finisher (BOW_DRAW -> 2 parallel arrows -> +16 Focus -> 38!)
        slime.worldx = 29.5 * gp.PlayerTileSize;
        slime.worldy = 30 * gp.PlayerTileSize;
        int hpBeforeTwin = slime.life;
        expect(gp.player.startAttack(), "shot 3 chains cleanly");
        expect(gp.rangerCombat.comboStep == 3, "combo step advances to 3");
        boolean sawDraw = false;
        for (int t = 0; t < 32; t++) {
            gp.update();
            if (gp.rangerCombat.getActiveCombatPose(false) == HeroSpriteRenderer.CombatPose.BOW_DRAW) sawDraw = true;
        }
        expect(sawDraw, "shot 3 visits BOW_DRAW full-tension pose");
        expect(gp.rangerCombat.arrowsFiredCount == 4, "shot 3 unleashes twin arrows (+2, total 4)");
        expect(gp.rangerCombat.focus == 38, "shot 3 grants +16 Focus (total 38), got " + gp.rangerCombat.focus);
        expect(hpBeforeTwin - slime.life >= 14, "twin finisher bursts target with dual arrows: dealt=" + (hpBeforeTwin - slime.life));
        expect(gp.rangerCombat.comboStep == 0, "3-shot combo resets cleanly after twin finisher");
    }

    private static void testDeadeyeSnipePerfectReleaseAndHuntersMark() {
        Gamepanel gp = createArena();
        Green_Slime s1 = spawnSlime(gp, 0, 29.0, 30, 180);
        Green_Slime s2 = spawnSlime(gp, 1, 31.0, 30, 180);

        // Hold [H] into golden sweet-spot window (ticks 16..28), then release!
        gp.rangerCombat.setAimHeld(true, false);
        for (int t = 0; t < 20; t++) gp.update();
        expect(gp.rangerCombat.isAiming(), "holding H maintains Deadeye Aim stance");
        expect(gp.rangerCombat.isInPerfectReleaseWindow(), "tick 20 is inside golden Perfect Release window (16..28)");
        expect(gp.rangerCombat.getAimRingFrame() == 4, "aim ring flashes gold frame 4 during Perfect window");

        gp.rangerCombat.setAimHeld(false, false);
        expect(gp.rangerCombat.perfectReleaseCount == 1, "Perfect Release counter increments");
        expect(gp.rangerCombat.focus == 26, "Perfect Release grants +26 Focus");
        for (int t = 0; t < 32; t++) gp.update();

        int dmgS1 = 180 - s1.life;
        int dmgS2 = 180 - s2.life;
        expect(dmgS1 >= 19, "Deadeye Arrow deals 1.9x heavy snipe damage (" + dmgS1 + ")");
        expect(dmgS2 >= 19, "Deadeye Arrow pierces through first enemy to hit second (" + dmgS2 + ")");
        expect(s1.markTicks > 200 && s2.markTicks > 200, "Deadeye Arrow applies Hunter's Mark to both pierced targets");

        // Follow-up normal shot against MARKED enemy triggers +30% MARK CRIT & +6 bonus Focus!
        s1.worldx = 29.0 * gp.PlayerTileSize;
        s1.worldy = 30 * gp.PlayerTileSize;
        int hpBeforeMarkHit = s1.life;
        int focusBefore = gp.rangerCombat.focus;
        expect(gp.player.startAttack(), "follow-up shot starts");
        for (int t = 0; t < 24; t++) gp.update();
        int markDmg = hpBeforeMarkHit - s1.life;
        expect(markDmg >= 13, "arrow against Marked foe triggers +30% Mark Crit: dealt=" + markDmg);
        expect(gp.rangerCombat.markCritCount >= 1, "markCritCount recorded");
        expect(gp.rangerCombat.focus == focusBefore + 10 + 6, "Mark Crit grants +6 bonus Focus");
    }

    private static void testAllFiveRangerSkillsAndOvercharge() {
        Gamepanel gp = createArena();

        // Skill 1: [U] Vault Shot (leaps backward with i-frames + fires slowing 3-arrow fan!)
        Green_Slime s1 = spawnSlime(gp, 0, 28.5, 30, 120);
        double startX = gp.player.worldx;
        expect(gp.rangerCombat.triggerSkill(RangerCombatSystem.ActiveSkill.VAULT_SHOT, false), "Vault Shot triggers");
        boolean sawVaultIframes = false;
        for (int t = 0; t < 26; t++) {
            gp.update();
            if (gp.player.isDodgeInvincible()) sawVaultIframes = true;
        }
        expect(sawVaultIframes, "Vault Shot grants real invincibility frames during acrobatic backstep");
        expect(gp.player.worldx < startX - 40, "Vault Shot vaults Ranger backward away from threat");
        expect(s1.life < 120 && s1.slowTicks > 0, "Vault Shot parting fan damages and slows pursuing enemy");
        expect(gp.rangerCombat.cdVaultShot > 0, "Vault Shot enters cooldown");

        // Skill 2: [I] Piercing Gale (rail-arrow pierces 2 lined-up distant enemies!)
        gp.player.worldx = 25 * gp.PlayerTileSize;
        gp.monster[0][0] = null;
        Green_Slime g1 = spawnSlime(gp, 1, 28.0, 30, 120);
        Green_Slime g2 = spawnSlime(gp, 2, 31.0, 30, 120);
        expect(gp.rangerCombat.triggerSkill(RangerCombatSystem.ActiveSkill.PIERCING_GALE, false), "Piercing Gale triggers");
        for (int t = 0; t < 44; t++) gp.update();
        expect(g1.life <= 104 && g2.life <= 104,
                "Piercing Gale pierces both enemies in a line: g1=" + g1.life + " g2=" + g2.life);

        // Skill 3: [O] Briar Snare Trap (arms ahead, snaps on contact -> damage + 95-tick root + Mark!)
        gp.monster[0][1] = null;
        gp.monster[0][2] = null;
        expect(gp.rangerCombat.triggerSkill(RangerCombatSystem.ActiveSkill.BRIAR_SNARE, false), "Briar Snare triggers");
        for (int t = 0; t < 18; t++) gp.update();
        expect(gp.rangerCombat.traps.size() == 1, "armed Briar Snare Trap placed in world");
        Green_Slime trapped = spawnSlime(gp, 3, 26.2, 30, 120);
        for (int t = 0; t < 10; t++) gp.update();
        expect(gp.rangerCombat.trapsSnappedCount == 1, "Briar Snare snaps when enemy steps on it");
        expect(trapped.life < 120 && trapped.stunTicks > 70 && trapped.markTicks > 200,
                "Briar Snare damages, roots/stuns (stun=" + trapped.stunTicks + "), and marks victim");

        // Skill 4: [P] Arrow Rain (BOW_SKY hoist + 3 cascading waves of AoE damage!)
        gp.monster[0][3] = null;
        Green_Slime rTarget = spawnSlime(gp, 4, 28.0, 30, 200);
        expect(gp.rangerCombat.triggerSkill(RangerCombatSystem.ActiveSkill.ARROW_RAIN, false), "Arrow Rain triggers");
        boolean sawSkyPose = false;
        for (int t = 0; t < 75; t++) {
            gp.update();
            if (gp.rangerCombat.getActiveCombatPose(false) == HeroSpriteRenderer.CombatPose.BOW_SKY) sawSkyPose = true;
        }
        int normalRainDmg = 200 - rTarget.life;
        expect(sawSkyPose, "Arrow Rain raises bow skyward in BOW_SKY pose");
        expect(gp.rangerCombat.rainWavesCount == 3, "normal Arrow Rain fires 3 cascading waves");
        expect(normalRainDmg >= 24, "Arrow Rain deals substantial multi-wave damage (" + normalRainDmg + ")");

        // Skill 5: [Y] Eagle Eye at 100 Focus -> Marks nearby foes + Eagle Eye Aura + Overcharged Skill!
        gp.rangerCombat.focus = 100;
        gp.rangerCombat.cdArrowRain = 0;
        Green_Slime overTarget = spawnSlime(gp, 5, 28.0, 30, 300);
        expect(gp.rangerCombat.triggerSkill(RangerCombatSystem.ActiveSkill.EAGLE_EYE, false), "Eagle Eye triggers at 100 Focus");
        expect(gp.rangerCombat.focus == 0, "Eagle Eye consumes 100 Focus");
        expect(gp.rangerCombat.isEagleEyeActive(), "Eagle Eye aura becomes active");
        expect(gp.rangerCombat.nextSkillOvercharged, "Eagle Eye primes nextSkillOvercharged");
        for (int t = 0; t < 24; t++) gp.update();
        expect(overTarget.markTicks > 250, "Eagle Eye shockwave marks nearby enemies");

        int prevWaves = gp.rangerCombat.rainWavesCount;
        expect(gp.rangerCombat.triggerSkill(RangerCombatSystem.ActiveSkill.ARROW_RAIN, false), "Overcharged Arrow Rain triggers");
        expect(!gp.rangerCombat.nextSkillOvercharged, "Overcharge consumed on cast");
        for (int t = 0; t < 86; t++) gp.update();
        int overRainDmg = 300 - overTarget.life;
        expect(gp.rangerCombat.rainWavesCount - prevWaves == 4, "Overcharged Arrow Rain unleashes 4 waves");
        expect(overRainDmg > normalRainDmg + 25,
                "Overcharged + Eagle Eye + Marked Arrow Rain hits vastly harder: " + overRainDmg + " vs " + normalRainDmg);
    }

    private static void testSixTierVfxAndVisibleBackQuivers() {
        Gamepanel gp = createArena();
        String[] bows = {"Twig Bow", "Hunter Shortbow", "Recurve Bow", "Emberbow", "Valkyrie Bow", "Royal Warbow"};
        for (int i = 0; i < bows.length; i++) {
            Entity w = objHeroGear.forName(gp, bows[i]);
            expect(CombatSpriteBank.resolveRangerWeaponTierIndex(w) == i, bows[i] + " resolves Ranger VFX tier " + i);
        }

        // Verify visible 5th-layer Back Quivers produce distinct rendered pixels across all 4 tiers!
        long[] fps = new long[4];
        String[] quiverLayers = {"quiver_leather", "quiver_ember", "quiver_valkyrie", "quiver_royal"};
        for (int i = 0; i < quiverLayers.length; i++) {
            BufferedImage img = new BufferedImage(96, 96, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = img.createGraphics();
            HeroSpriteRenderer.drawHero(g2, HeroClass.RANGER, "up", 0,
                    "royal", "royal", "royal_bow", quiverLayers[i],
                    HeroSpriteRenderer.CombatPose.BOW_DRAW, 24, 24, 2);
            g2.dispose();
            fps[i] = fingerprint(img);
        }
        expect(fps[0] != fps[1] && fps[1] != fps[2] && fps[2] != fps[3],
                "all 4 visible Back Quiver layers produce distinct rendered pixels");

        Entity emberQ = objHeroGear.forName(gp, "Ember Quiver");
        Entity valkQ = objHeroGear.forName(gp, "Valkyrie Quiver");
        Entity royalQ = objHeroGear.forName(gp, "Royal Warquiver");
        Entity frostS = objMineGear.forName(gp, objMineGear.FROSTGUARD_SHIELD);
        expect("quiver_ember".equals(HeroSpriteRenderer.resolveShieldLayer(HeroClass.RANGER, emberQ)), "Ember Quiver resolves");
        expect("quiver_valkyrie".equals(HeroSpriteRenderer.resolveShieldLayer(HeroClass.RANGER, valkQ)), "Valkyrie Quiver resolves");
        expect("quiver_royal".equals(HeroSpriteRenderer.resolveShieldLayer(HeroClass.RANGER, royalQ)), "Royal Warquiver resolves");
        expect("quiver_valkyrie".equals(HeroSpriteRenderer.resolveShieldLayer(HeroClass.RANGER, frostS)), "Frostguard maps to silver Valkyrie quiver on Ranger");
    }

    private static void testMinesCombatParityAndLiveRendering(String shotsDir) throws Exception {
        Gamepanel gp = createArena();
        // Equip endgame Royal Ranger gear so live showcase shots show full 5-layer progression + T6 VFX!
        gp.player.currentWeapon = objHeroGear.forName(gp, "Royal Warbow");
        gp.player.currentArmor = objHeroGear.forName(gp, "Royal Cloak");
        gp.player.currentHeadgear = objHeroGear.forName(gp, "Royal Hood");
        gp.player.currentShield = objHeroGear.forName(gp, "Royal Warquiver");
        gp.player.attack = gp.player.getAttack();
        gp.player.defense = gp.player.getDefense();
        gp.player.refreshHeroSprites();

        if (shotsDir != null) {
            File dir = new File(shotsDir);
            dir.mkdirs();
            // Shot 1: Overworld live Ranger action (Eagle Eye Aura + Marked Slimes + Briar Snare + Piercing Gale + HUD)
            Green_Slime o1 = spawnSlime(gp, 0, 29.5, 30, 220);
            Green_Slime o2 = spawnSlime(gp, 1, 32.0, 30, 220);
            o1.markTicks = 280;
            o2.markTicks = 280;
            gp.rangerCombat.eagleEyeTicks = 500;
            gp.rangerCombat.nextSkillOvercharged = true;
            gp.rangerCombat.triggerSkill(RangerCombatSystem.ActiveSkill.BRIAR_SNARE, false);
            for (int t = 0; t < 19; t++) gp.update();
            gp.rangerCombat.nextSkillOvercharged = true;
            gp.rangerCombat.triggerSkill(RangerCombatSystem.ActiveSkill.PIERCING_GALE, false);
            for (int t = 0; t < 16; t++) gp.update();
            gp.ui.settleHudIntro(ui.UIMotion.millis());
            ImageIO.write(gp.captureFrame(), "png", new File(dir, "ranger_overworld_gale.png"));

            // Shot 2: Let Piercing Gale finish cleanly, then trigger Overcharged Arrow Rain!
            for (int t = 0; t < 12; t++) gp.update();
            gp.rangerCombat.cdArrowRain = 0;
            gp.rangerCombat.nextSkillOvercharged = true;
            gp.rangerCombat.triggerSkill(RangerCombatSystem.ActiveSkill.ARROW_RAIN, false);
            for (int t = 0; t < 24; t++) gp.update();
            ImageIO.write(gp.captureFrame(), "png", new File(dir, "ranger_overworld_rain.png"));

            // Shot 3: Live Deadeye Snipe Stance inside golden Perfect Release window!
            for (int t = 0; t < 10; t++) gp.update();
            gp.rangerCombat.setAimHeld(true, false);
            for (int t = 0; t < 20; t++) gp.update();
            ImageIO.write(gp.captureFrame(), "png", new File(dir, "ranger_overworld_deadeye.png"));
            gp.rangerCombat.setAimHeld(false, false);
        }

        // Enter Mine Floor 1 and test real-time Mine Bow Volley + Piercing Gale + Briar Snare + HUD!
        gp.mine.enterFloor(1);
        expect(gp.gameState == gp.mineState && gp.mine.currentFloor != null, "entered Mine Floor 1");

        MineFloor.MineEnemy en1 = new MineFloor.MineEnemy(6, 3, "Cavern Slime", 160, 2, 12);
        MineFloor.MineEnemy en2 = new MineFloor.MineEnemy(9, 3, "Cavern Slime", 160, 2, 12);
        gp.mine.currentFloor.enemies.clear();
        gp.mine.currentFloor.enemies.add(en1);
        gp.mine.currentFloor.enemies.add(en2);
        gp.mine.currentFloor.rocks.clear();
        gp.mine.playerX = 2 * 48.0;
        gp.mine.playerY = 3 * 48.0;
        gp.mine.playerDir = "right";
        gp.rangerCombat.cdPiercingGale = 0;
        gp.rangerCombat.cdBriarSnare = 0;
        gp.rangerCombat.eagleEyeTicks = 400;

        expect(gp.mine.triggerAction(), "Mine Ranger bow volley fires");
        for (int t = 0; t < 20; t++) gp.update();
        expect(en1.hp < 160, "Mine bow arrow hits distant Cavern Slime: hp=" + en1.hp);

        expect(gp.rangerCombat.triggerSkill(RangerCombatSystem.ActiveSkill.PIERCING_GALE, true), "Mine Piercing Gale triggers");
        for (int t = 0; t < 35; t++) {
            gp.update();
            if (t == 15) {
                gp.drawToTempScreen();
                if (shotsDir != null) {
                    ImageIO.write(gp.captureFrame(), "png", new File(shotsDir, "ranger_mine_combat.png"));
                }
            }
        }
        expect(en2.hp < 160, "Mine Piercing Gale pierces through both enemies: en2 hp=" + en2.hp);

        // Verify Character Screen shows QUIVER slot cleanly on Ranger
        gp.mine.exitMine();
        gp.gameState = gp.characterState;
        gp.drawToTempScreen();
        if (shotsDir != null) {
            ImageIO.write(gp.captureFrame(), "png", new File(shotsDir, "ranger_character_quiver.png"));

            // Also capture close-up 4x integer alignment sheet of Ranger across all 4 directions,
            // all 4 Quivers, and all Bow Combat Poses (IDLE, STRIKE, BOW_DRAW, BOW_RELEASE, BOW_SKY)!
            BufferedImage sheet = new BufferedImage(760, 520, BufferedImage.TYPE_INT_ARGB);
            Graphics2D sg = sheet.createGraphics();
            sg.setColor(new java.awt.Color(0x526B46));
            sg.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
            String[] dirs = {"down", "left", "right", "up"};
            HeroSpriteRenderer.CombatPose[] poses = {
                    HeroSpriteRenderer.CombatPose.IDLE,
                    HeroSpriteRenderer.CombatPose.STRIKE,
                    HeroSpriteRenderer.CombatPose.BOW_DRAW,
                    HeroSpriteRenderer.CombatPose.BOW_RELEASE,
                    HeroSpriteRenderer.CombatPose.BOW_SKY
            };
            String[] qIds = {"quiver_leather", "quiver_ember", "quiver_valkyrie", "quiver_royal"};
            String[] wIds = {"twig", "emberbow", "valkyrie_bow", "royal_bow"};
            String[] aIds = {"wrap", "falconer", "valkyrie", "royal"};
            String[] hIds = {"topknot", "falconer", "valkyrie", "royal"};
            for (int row = 0; row < 4; row++) {
                String d = dirs[row];
                for (int col = 0; col < poses.length; col++) {
                    int tier = Math.min(3, col % 4);
                    int tx = 28 + col * 144;
                    int ty = 18 + row * 124;
                    HeroSpriteRenderer.drawHero(sg, HeroClass.RANGER, d, 0,
                            aIds[tier], hIds[tier], wIds[tier], qIds[tier],
                            poses[col], tx, ty, 3);
                }
            }
            sg.dispose();
            ImageIO.write(sheet, "png", new File(shotsDir, "ranger_pose_alignment_3x.png"));
        }
    }

    private static void expect(boolean ok, String what) {
        checks++;
        if (!ok) {
            throw new AssertionError("FAIL: " + what);
        }
    }
}
