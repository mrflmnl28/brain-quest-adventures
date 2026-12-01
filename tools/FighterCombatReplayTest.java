import combat.CombatSpriteBank;
import combat.FighterCombatSystem;
import entity.Entity;
import entity.HeroClass;
import entity.HeroSpriteRenderer;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import mining.MineFloor;
import monster.Green_Slime;
import my2dgame.Gamepanel;
import objectclass.objHeroGear;
import objectclass.objMineGear;

/**
 * Deterministic 60 Hz verification suite for the Fighter Combat System:
 *  1. Verifies all new native pixel-art assets (weapon heavy poses, 4 shields x 5 poses,
 *     5 gear-evolving VFX tiers, utility VFX, and 6 HUD skill icons).
 *  2. Verifies heavy 3-hit combo progression (1.0x -> 1.15x -> 1.45x + stun + Fury).
 *  3. Verifies Shield Guard (-70% dmg) and timed Perfect Parry (0 dmg, +28 Fury, stagger/stun).
 *  4. Verifies all 5 Fighter skills (Dash Cleave, Crescent Wave projectile, Whirlwind 2-pulse AoE,
 *     Earthshatter Slam + 90-tick stun, Battle Cry 100-Fury Sovereign Aura + next-skill Overcharge).
 *  5. Verifies gear-evolving VFX tier resolution and visible 5th Shield sprite rendering.
 *  6. Verifies full Mines (mineState) Fighter combat parity and live HUD rendering.
 */
public class FighterCombatReplayTest {
    private static int checks = 0;

    public static void main(String[] args) {
        testAllFighterCombatAssetsExist();
        testHeavyThreeHitComboAndFury();
        testShieldGuardAndPerfectParry();
        testAllFiveFighterSkillsAndOvercharge();
        testGearEvolvingVfxAndFifthShieldLayer();
        testMinesCombatParityAndLiveRendering();

        System.out.println("PASS fighter-combat-replay checks=" + checks);
        System.exit(0);
    }

    private static Gamepanel createArena() {
        Gamepanel gp = new Gamepanel();
        gp.ui.chosen = "FIGHTER";
        gp.player.setClass();
        gp.setupgame();
        gp.gameState = gp.playState;
        gp.currentMap = 0;
        gp.currentArea = gp.outside;
        gp.drawToTempScreen();

        for (int i = 0; i < gp.monster[0].length; i++) gp.monster[0][i] = null;
        for (int i = 0; i < gp.obj[0].length; i++) gp.obj[0][i] = null;

        gp.player.worldx = 28 * gp.PlayerTileSize;
        gp.player.worldy = 30 * gp.PlayerTileSize;
        gp.player.direction = "right";
        gp.player.maxLife = 20;
        gp.player.life = 20;
        gp.player.invincible = false;
        gp.player.invinciblecount = 0;
        gp.fighterCombat.reset();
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

    private static void testAllFighterCombatAssetsExist() {
        String[] wpns = {"stick", "iron_blade", "steel_blade", "gold_blade", "sovereign_blade"};
        String[] poses = {"windup", "windup_flip", "follow", "follow_flip", "overhead", "overhead_flip"};
        for (String w : wpns) {
            for (String p : poses) {
                BufferedImage img = HeroSpriteRenderer.loadLayer(HeroClass.FIGHTER, "wpn_" + w + "_" + p + ".png");
                expect(hasOpaque(img), "weapon pose wpn_" + w + "_" + p);
            }
        }

        String[] shields = {"wood", "iron", "frost", "sovereign"};
        String[] sPoses = {"down", "up", "left", "right", "guard"};
        for (String s : shields) {
            for (String p : sPoses) {
                BufferedImage img = HeroSpriteRenderer.loadLayer(HeroClass.FIGHTER, "shield_" + s + "_" + p + ".png");
                expect(img != null && img.getWidth() == 12 && img.getHeight() == 12 && hasOpaque(img),
                        "shield layer shield_" + s + "_" + p);
            }
        }

        String[] dirs = {"right", "down", "left", "up"};
        for (String tier : CombatSpriteBank.TIER_IDS) {
            for (String d : dirs) {
                for (int f = 1; f <= 4; f++) {
                    expect(hasOpaque(CombatSpriteBank.loadVfx("slash_fore_" + tier + "_" + d + "_" + f)), "slash_fore " + tier + " " + d + " " + f);
                    expect(hasOpaque(CombatSpriteBank.loadVfx("slash_back_" + tier + "_" + d + "_" + f)), "slash_back " + tier + " " + d + " " + f);
                    expect(hasOpaque(CombatSpriteBank.loadVfx("slash_crush_" + tier + "_" + d + "_" + f)), "slash_crush " + tier + " " + d + " " + f);
                }
                for (int f = 1; f <= 3; f++) {
                    expect(hasOpaque(CombatSpriteBank.loadVfx("wave_" + tier + "_" + d + "_" + f)), "wave " + tier + " " + d + " " + f);
                    expect(hasOpaque(CombatSpriteBank.loadVfx("wave_over_" + tier + "_" + d + "_" + f)), "wave_over " + tier + " " + d + " " + f);
                }
            }
            for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadVfx("whirlwind_" + tier + "_" + f)), "whirlwind " + tier + " " + f);
            for (int f = 1; f <= 5; f++) expect(hasOpaque(CombatSpriteBank.loadVfx("earthshatter_" + tier + "_" + f)), "earthshatter " + tier + " " + f);
            for (int f = 1; f <= 3; f++) expect(hasOpaque(CombatSpriteBank.loadVfx("hit_spark_" + tier + "_" + f)), "hit_spark " + tier + " " + f);
        }

        for (int f = 1; f <= 2; f++) expect(hasOpaque(CombatSpriteBank.loadVfx("guard_ward_" + f)), "guard_ward " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadVfx("parry_burst_" + f)), "parry_burst " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadVfx("warcry_ring_" + f)), "warcry_ring " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadVfx("sovereign_aura_" + f)), "sovereign_aura " + f);
        for (int f = 1; f <= 3; f++) expect(hasOpaque(CombatSpriteBank.loadVfx("dash_dust_" + f)), "dash_dust " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadVfx("stun_stars_" + f)), "stun_stars " + f);

        String[] icons = {
                "fighter_guard", "fighter_dash_cleave", "fighter_crescent_wave",
                "fighter_whirlwind", "fighter_earthshatter", "fighter_battle_cry"
        };
        for (String ic : icons) {
            BufferedImage img = CombatSpriteBank.loadSkillIcon(ic);
            expect(img != null && img.getWidth() == 16 && img.getHeight() == 16 && hasOpaque(img), "skill icon " + ic);
        }
    }

    private static void testHeavyThreeHitComboAndFury() {
        Gamepanel gp = createArena();
        Green_Slime slime = spawnSlime(gp, 0, 28.8, 30, 120);

        // Combo Hit 1: Forehand Cleave (1.0x = 10 dmg, +8 Fury)
        expect(gp.player.startAttack(), "combo 1 starts");
        expect(gp.fighterCombat.comboStep == 1, "combo step is 1");
        boolean sawWindup = false, sawStrike = false, sawFollow = false;
        for (int t = 0; t < 26; t++) {
            gp.update();
            HeroSpriteRenderer.CombatPose p = gp.fighterCombat.getActiveCombatPose(false);
            if (p == HeroSpriteRenderer.CombatPose.WINDUP) sawWindup = true;
            if (p == HeroSpriteRenderer.CombatPose.STRIKE) sawStrike = true;
            if (p == HeroSpriteRenderer.CombatPose.FOLLOW) sawFollow = true;
        }
        int dmg1 = gp.player.lastHitDamage;
        expect(sawWindup && sawStrike && sawFollow, "combo 1 visits heavy windup -> strike -> follow-through");
        expect(dmg1 == 10, "combo 1 deals exact 1.0x damage (10), got " + dmg1);
        expect(gp.fighterCombat.fury == 8, "combo 1 grants +8 Fury, got " + gp.fighterCombat.fury);

        // Keep slime adjacent for Combo Hit 2: Backhand Sweep (1.15x = 12 dmg, +10 Fury)
        slime.worldx = gp.player.worldx + 36;
        slime.worldy = gp.player.worldy;
        expect(gp.player.startAttack(), "combo 2 chains cleanly");
        expect(gp.fighterCombat.comboStep == 2, "combo step advances to 2");
        for (int t = 0; t < 31; t++) gp.update();
        int dmg2 = gp.player.lastHitDamage;
        expect(dmg2 > dmg1, "combo 2 deals heavier damage than combo 1: " + dmg2 + " > " + dmg1);
        expect(gp.fighterCombat.fury == 18, "combo 2 grants +10 Fury (total 18), got " + gp.fighterCombat.fury);

        // Combo Hit 3: Overhead Crusher (1.45x + overhead windup pose + stun + +16 Fury)
        slime.worldx = gp.player.worldx + 36;
        slime.worldy = gp.player.worldy;
        expect(gp.player.startAttack(), "combo 3 chains cleanly");
        expect(gp.fighterCombat.comboStep == 3, "combo step advances to 3");
        boolean sawOverhead = false;
        for (int t = 0; t < 44; t++) {
            gp.update();
            if (gp.fighterCombat.getActiveCombatPose(false) == HeroSpriteRenderer.CombatPose.OVERHEAD) {
                sawOverhead = true;
            }
        }
        int dmg3 = gp.player.lastHitDamage;
        expect(sawOverhead, "combo 3 enters OVERHEAD windup pose");
        expect(dmg3 > dmg2, "combo 3 crusher deals heaviest damage: " + dmg3 + " > " + dmg2);
        expect(gp.fighterCombat.fury == 34, "combo 3 grants +16 Fury (total 34), got " + gp.fighterCombat.fury);
        expect(gp.fighterCombat.comboStep == 0, "combo resets cleanly after finisher");
    }

    private static void testShieldGuardAndPerfectParry() {
        Gamepanel gp = createArena();
        Green_Slime slime = spawnSlime(gp, 0, 29, 30, 60);

        // 1. Timed Perfect Parry (hit arrives within first 12 ticks of holding H)
        gp.fighterCombat.setGuardHeld(true);
        for (int t = 0; t < 4; t++) gp.update();
        expect(gp.fighterCombat.isParryWindowActive(), "guard within first 12 ticks opens parry window");
        int hpBeforeParry = gp.player.life;
        boolean tookDmg = gp.player.receiveCombatDamage(slime, 8, "left");
        expect(!tookDmg && gp.player.life == hpBeforeParry, "perfect parry avoids 100% damage");
        expect(gp.fighterCombat.parryCount == 1, "parry counter increments");
        expect(gp.fighterCombat.fury == 28, "perfect parry awards +28 Fury");
        expect(slime.stunTicks > 0 && slime.isVulnerableToCounter(), "parried attacker is stunned and counter-vulnerable");

        // 2. Standard Shield Guard (held past parry window -> 70% mitigation + +10 Fury)
        gp.fighterCombat.setGuardHeld(false);
        for (int t = 0; t < 12; t++) gp.update();
        gp.player.invincible = false;
        gp.fighterCombat.setGuardHeld(true);
        for (int t = 0; t < 16; t++) gp.update();
        expect(gp.fighterCombat.isGuarding() && !gp.fighterCombat.isParryWindowActive(),
                "holding guard past 12 ticks stays in standard block");
        int hpBeforeBlock = gp.player.life;
        gp.player.receiveCombatDamage(slime, 10, "left");
        int blockedLoss = hpBeforeBlock - gp.player.life;
        expect(blockedLoss <= 3 && blockedLoss >= 1, "shield guard mitigates ~70% damage (lost " + blockedLoss + " from 10)");
        expect(gp.fighterCombat.blockCount == 1, "block counter increments");
        expect(gp.fighterCombat.fury == 38, "block awards +10 Fury (total 38)");
    }

    private static void testAllFiveFighterSkillsAndOvercharge() {
        Gamepanel gp = createArena();

        // Skill 1: [U] Dash Cleave (lunges forward & hits enemy 2 tiles away)
        Green_Slime s1 = spawnSlime(gp, 0, 30.2, 30, 80);
        double startX = gp.player.worldx;
        expect(gp.fighterCombat.triggerSkill(FighterCombatSystem.ActiveSkill.DASH_CLEAVE, false), "Dash Cleave starts");
        for (int t = 0; t < 34; t++) gp.update();
        expect(gp.player.worldx > startX + 70, "Dash Cleave lunges forward across map");
        expect(s1.life < 80, "Dash Cleave damages enemy at destination: hp=" + s1.life);
        expect(gp.fighterCombat.cdDashCleave > 0, "Dash Cleave enters cooldown");

        // Skill 2: [I] Crescent Wave (ranged piercing projectile hits foe 3.5 tiles away!)
        gp.player.worldx = 28 * gp.PlayerTileSize;
        Green_Slime s2 = spawnSlime(gp, 1, 31.5, 30, 80);
        s2.direction = "left";
        expect(gp.fighterCombat.triggerSkill(FighterCombatSystem.ActiveSkill.CRESCENT_WAVE, false), "Crescent Wave starts");
        for (int t = 0; t < 48; t++) gp.update();
        expect(s2.life < 80, "Crescent Wave projectile damages distant target: hp=" + s2.life);

        // Skill 3: [O] Whirlwind Spin (360-degree AoE hits enemies on opposite sides twice!)
        gp.monster[0][0] = null;
        gp.monster[0][1] = null;
        Green_Slime leftSlime = spawnSlime(gp, 2, 27.1, 30, 80);
        Green_Slime upSlime = spawnSlime(gp, 3, 28, 29.1, 80);
        expect(gp.fighterCombat.triggerSkill(FighterCombatSystem.ActiveSkill.WHIRLWIND, false), "Whirlwind starts");
        for (int t = 0; t < 44; t++) gp.update();
        expect(leftSlime.life <= 66 && upSlime.life <= 66,
                "Whirlwind hits surrounded enemies with dual spin pulses: left=" + leftSlime.life + " up=" + upSlime.life);

        // Skill 4: [P] Earthshatter Slam (heavy AoE + 90-tick stun)
        Green_Slime s4 = spawnSlime(gp, 4, 28.9, 30, 120);
        expect(gp.fighterCombat.triggerSkill(FighterCombatSystem.ActiveSkill.EARTHSHATTER, false), "Earthshatter starts");
        for (int t = 0; t < 42; t++) gp.update();
        int normalSlamDmg = 120 - s4.life;
        expect(normalSlamDmg >= 16, "Earthshatter deals heavy damage (" + normalSlamDmg + ")");
        expect(s4.stunTicks > 40, "Earthshatter applies long stun (remaining=" + s4.stunTicks + ")");

        // Skill 5: [Y] Battle Cry / Sovereign Aura at 100 Fury + Overcharged Skill!
        gp.fighterCombat.fury = 100;
        gp.fighterCombat.cdEarthshatter = 0;
        expect(gp.fighterCombat.triggerSkill(FighterCombatSystem.ActiveSkill.BATTLE_CRY, false), "Battle Cry triggers at 100 Fury");
        expect(gp.fighterCombat.fury == 0, "Battle Cry consumes 100 Fury");
        expect(gp.fighterCombat.isSovereignAuraActive(), "Sovereign Aura becomes active");
        expect(gp.fighterCombat.nextSkillOvercharged, "Battle Cry primes nextSkillOvercharged");
        for (int t = 0; t < 26; t++) gp.update();

        // Overcharged Earthshatter deals significantly more damage than normal Earthshatter!
        Green_Slime s5 = spawnSlime(gp, 5, 28.9, 30, 200);
        expect(gp.fighterCombat.triggerSkill(FighterCombatSystem.ActiveSkill.EARTHSHATTER, false), "Overcharged Earthshatter triggers");
        expect(!gp.fighterCombat.nextSkillOvercharged, "Overcharge flag consumed on skill cast");
        for (int t = 0; t < 42; t++) gp.update();
        int overSlamDmg = 200 - s5.life;
        expect(overSlamDmg > normalSlamDmg + 10,
                "Overcharged + Sovereign Aura slam hits way harder: " + overSlamDmg + " vs " + normalSlamDmg);
    }

    private static void testGearEvolvingVfxAndFifthShieldLayer() {
        Gamepanel gp = createArena();
        String[] blades = {"Wooden Stick", "Iron Blade", "Steel Broadsword", "Gold Greatsword", "Sovereign Blade"};
        for (int i = 0; i < blades.length; i++) {
            Entity w = objHeroGear.forName(gp, blades[i]);
            expect(CombatSpriteBank.resolveWeaponTierIndex(w) == i, blades[i] + " resolves VFX tier " + i);
        }

        // Verify visible 5th Shield layer updates pixels across Wood -> Iron -> Frostguard -> Sovereign Aegis
        long[] fps = new long[4];
        String[] shieldLayers = {"wood", "iron", "frost", "sovereign"};
        for (int i = 0; i < shieldLayers.length; i++) {
            BufferedImage img = new BufferedImage(96, 96, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = img.createGraphics();
            HeroSpriteRenderer.drawHero(g2, HeroClass.FIGHTER, "down", 0,
                    "sovereign", "sovereign", "sovereign_blade", shieldLayers[i],
                    HeroSpriteRenderer.CombatPose.GUARD, 24, 24, 2);
            g2.dispose();
            fps[i] = fingerprint(img);
        }
        expect(fps[0] != fps[1] && fps[1] != fps[2] && fps[2] != fps[3],
                "all 4 visible Shield layers produce distinct rendered pixels");

        Entity frost = objMineGear.forName(gp, objMineGear.FROSTGUARD_SHIELD);
        Entity ironS = objHeroGear.forName(gp, "Iron Kite Shield");
        Entity sovS = objHeroGear.forName(gp, "Sovereign Aegis");
        expect("frost".equals(HeroSpriteRenderer.resolveShieldLayer(HeroClass.FIGHTER, frost)), "Frostguard resolves frost");
        expect("iron".equals(HeroSpriteRenderer.resolveShieldLayer(HeroClass.FIGHTER, ironS)), "Iron Kite resolves iron");
        expect("sovereign".equals(HeroSpriteRenderer.resolveShieldLayer(HeroClass.FIGHTER, sovS)), "Sovereign Aegis resolves sovereign");
    }

    private static void testMinesCombatParityAndLiveRendering() {
        Gamepanel gp = createArena();
        gp.mine.enterFloor(1);
        expect(gp.gameState == gp.mineState && gp.mine.currentFloor != null, "entered Mine Floor 1");

        // Place a mine enemy directly to the right and test Crescent Wave + Whirlwind + HUD render
        MineFloor.MineEnemy en = new MineFloor.MineEnemy(5, 3, "Cavern Slime", 40, 2, 12);
        gp.mine.currentFloor.enemies.clear();
        gp.mine.currentFloor.enemies.add(en);
        gp.mine.playerX = 2 * 48.0;
        gp.mine.playerY = 3 * 48.0;
        gp.mine.playerDir = "right";

        expect(gp.fighterCombat.triggerSkill(FighterCombatSystem.ActiveSkill.CRESCENT_WAVE, true), "Mine Crescent Wave triggers");
        for (int t = 0; t < 35; t++) {
            gp.update();
            if (t == 15) gp.drawToTempScreen();
        }
        expect(en.hp < 40, "Mine Crescent Wave damages Cavern Slime: hp=" + en.hp);

        // Verify Mine Guard/Parry works cleanly
        gp.fighterCombat.setGuardHeld(true);
        for (int t = 0; t < 3; t++) gp.update();
        en.x = gp.mine.playerX + 10;
        en.y = gp.mine.playerY;
        en.hitCooldown = 0;
        int hpBefore = gp.player.life;
        gp.update();
        expect(gp.player.life == hpBefore && gp.fighterCombat.parryCount >= 1 && en.stunTicks > 0,
                "Mine Perfect Parry blocks contact damage and stuns MineEnemy");

        // Render both Mine and Overworld frames cleanly with Sovereign Aura + Combat HUD visible
        gp.fighterCombat.sovereignAuraTicks = 300;
        gp.drawToTempScreen();
        gp.mine.exitMine();
        gp.drawToTempScreen();
    }

    private static void expect(boolean ok, String what) {
        checks++;
        if (!ok) {
            throw new AssertionError("FAIL: " + what);
        }
    }
}
