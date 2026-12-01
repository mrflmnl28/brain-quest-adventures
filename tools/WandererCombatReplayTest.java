import combat.CombatSpriteBank;
import combat.WandererCombatSystem;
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
 * Deterministic 60 Hz verification suite for the Wanderer (Shadow Assassin) Combat System:
 *  1. Verifies all 230 native pixel-art assets (7 blade sets x 6 poses, 4 flowing cloaks x 5 views,
 *     7 gear-evolving slash/cross/spin/dagger VFX tiers, 14 Shadow Assassin VFX, and 6 HUD skill icons).
 *  2. Verifies Blazing 4-Hit Twin-Blade Flurry (Left Slash -> Right Reverse -> Twin X-Cross double-hit ->
 *     Spinning Cross-Rend Finisher applying Bleed + Assassin's Mark + Shadow gauge).
 *  3. Verifies Shadow Veil (-60% dmg + Stealth) and timed Phantom Riposte (first 12 ticks: 0 dmg,
 *     blinks behind attacker for guaranteed BACKSTAB! crit + stun + Bleed + Mark + +28 Shadow).
 *  4. Verifies all 5 Shadow Assassin skills ([U] Shadowstep behind-target blink + Backstab,
 *     [I] Fan of Knives 5-dagger Poison spread, [O] Smoke Bomb blind/stun + Stealth -> +55% AMBUSH! crit,
 *     [P] Phantom Rush i-frame dash-through + delayed after-slash, [Y] Eclipse Assault 3-clone barrage).
 *  5. Verifies 7-tier Blade VFX resolution and all 4 visible 5th-layer Flowing Rogue Cloaks.
 *  6. Verifies full Mines (mineState) Wanderer combat parity and live HUD/pose rendering (+ optional --shots).
 */
public class WandererCombatReplayTest {
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        String shotsDir = null;
        for (int i = 0; i < args.length - 1; i++) {
            if ("--shots".equals(args[i])) {
                shotsDir = args[i + 1];
            }
        }

        testAllWandererCombatAssetsExist();
        testBlazingFourHitTwinBladeFlurry();
        testShadowVeilAndPhantomRiposte();
        testAllFiveAssassinSkillsAndAmbushEclipse();
        testSevenTierVfxAndFlowingCloaks();
        testMinesCombatParityAndLiveRendering(shotsDir);

        System.out.println("PASS wanderer-combat-replay checks=" + checks);
        System.exit(0);
    }

    private static Gamepanel createArena() {
        Gamepanel gp = new Gamepanel();
        gp.ui.chosen = "WANDERER";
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
        gp.wandererCombat.reset();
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

    private static void testAllWandererCombatAssetsExist() {
        String[] blades = {"twin_sticks", "iron_shivs", "steel_dirks", "kukris",
                "venom_fangs", "ruby_kris", "eclipse_blades"};
        String[] poses = {"cross", "cross_flip", "spin", "spin_flip", "lunge", "lunge_flip"};
        for (String b : blades) {
            for (String p : poses) {
                BufferedImage img = HeroSpriteRenderer.loadLayer(HeroClass.WANDERER, "wpn_" + b + "_" + p + ".png");
                expect(img != null && img.getWidth() == 12 && img.getHeight() == 12 && hasOpaque(img),
                        "blade pose wpn_" + b + "_" + p);
            }
        }

        String[] cloaks = {"cloak_drifter", "cloak_nightblade", "cloak_phantom", "cloak_eclipse"};
        String[] cPoses = {"down", "up", "left", "right", "guard"};
        for (String c : cloaks) {
            for (String p : cPoses) {
                BufferedImage img = HeroSpriteRenderer.loadLayer(HeroClass.WANDERER, "shield_" + c + "_" + p + ".png");
                expect(img != null && img.getWidth() == 12 && img.getHeight() == 12 && hasOpaque(img),
                        "cloak layer shield_" + c + "_" + p);
            }
        }

        for (String tier : CombatSpriteBank.WANDERER_TIER_IDS) {
            for (int f = 1; f <= 3; f++) {
                expect(hasOpaque(CombatSpriteBank.loadWandererVfx("slash_l_" + tier + "_" + f)), "slash_l " + tier + " " + f);
                expect(hasOpaque(CombatSpriteBank.loadWandererVfx("slash_r_" + tier + "_" + f)), "slash_r " + tier + " " + f);
            }
            for (int f = 1; f <= 4; f++) {
                expect(hasOpaque(CombatSpriteBank.loadWandererVfx("x_slash_" + tier + "_" + f)), "x_slash " + tier + " " + f);
                expect(hasOpaque(CombatSpriteBank.loadWandererVfx("spin_rend_" + tier + "_" + f)), "spin_rend " + tier + " " + f);
            }
            for (int f = 1; f <= 2; f++) {
                expect(hasOpaque(CombatSpriteBank.loadWandererVfx("dagger_" + tier + "_" + f)), "dagger " + tier + " " + f);
            }
        }

        for (int f = 1; f <= 2; f++) expect(hasOpaque(CombatSpriteBank.loadWandererVfx("shadow_veil_" + f)), "shadow_veil " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadWandererVfx("shadow_poof_" + f)), "shadow_poof " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadWandererVfx("backstab_crit_" + f)), "backstab_crit " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadWandererVfx("smoke_cloud_" + f)), "smoke_cloud " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadWandererVfx("rush_ribbon_" + f)), "rush_ribbon " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadWandererVfx("rush_detonate_" + f)), "rush_detonate " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadWandererVfx("eclipse_ring_" + f)), "eclipse_ring " + f);
        for (int f = 1; f <= 5; f++) expect(hasOpaque(CombatSpriteBank.loadWandererVfx("eclipse_slash_" + f)), "eclipse_slash " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadWandererVfx("eclipse_aura_" + f)), "eclipse_aura " + f);
        for (int f = 1; f <= 3; f++) expect(hasOpaque(CombatSpriteBank.loadWandererVfx("bleed_drop_" + f)), "bleed_drop " + f);
        for (int f = 1; f <= 3; f++) expect(hasOpaque(CombatSpriteBank.loadWandererVfx("poison_drip_" + f)), "poison_drip " + f);
        for (int f = 1; f <= 4; f++) expect(hasOpaque(CombatSpriteBank.loadWandererVfx("assassin_mark_" + f)), "assassin_mark " + f);
        for (int f = 1; f <= 2; f++) expect(hasOpaque(CombatSpriteBank.loadWandererVfx("stealth_shimmer_" + f)), "stealth_shimmer " + f);
        for (int f = 1; f <= 3; f++) expect(hasOpaque(CombatSpriteBank.loadWandererVfx("dagger_hit_" + f)), "dagger_hit " + f);

        String[] icons = {
                "wanderer_shadowstep", "wanderer_fan_of_knives", "wanderer_smoke_bomb",
                "wanderer_phantom_rush", "wanderer_shadow_veil", "wanderer_eclipse_assault"
        };
        for (String ic : icons) {
            BufferedImage img = CombatSpriteBank.loadSkillIcon(ic);
            expect(img != null && img.getWidth() == 16 && img.getHeight() == 16 && hasOpaque(img), "skill icon " + ic);
        }
    }

    private static void testBlazingFourHitTwinBladeFlurry() {
        Gamepanel gp = createArena();
        Green_Slime slime = spawnSlime(gp, 0, 26.8, 30.0, 260);

        // Hit 1: Left Slash
        expect(gp.player.startAttack(), "flurry hit 1 starts");
        expect(gp.wandererCombat.comboStep == 1, "comboStep is 1");
        for (int t = 0; t < 15; t++) gp.update();
        expect(slime.life < 260, "hit 1 damages enemy: hp=" + slime.life);

        // Keep slime within melee duel range after knockback
        slime.worldx = gp.player.worldx + 36;
        slime.worldy = gp.player.worldy;

        // Hit 2: Right Reverse Slash
        int hp2 = slime.life;
        expect(gp.player.startAttack(), "flurry hit 2 chains");
        expect(gp.wandererCombat.comboStep == 2, "comboStep advances to 2");
        for (int t = 0; t < 15; t++) gp.update();
        expect(slime.life < hp2, "hit 2 damages enemy: dealt=" + (hp2 - slime.life));

        slime.worldx = gp.player.worldx + 36;
        slime.worldy = gp.player.worldy;

        // Hit 3: Twin X-Cross Strike (2 rapid scissor hits!)
        int hitsBefore3 = gp.wandererCombat.flurryHitsCount;
        int hp3 = slime.life;
        expect(gp.player.startAttack(), "flurry hit 3 chains");
        expect(gp.wandererCombat.comboStep == 3, "comboStep advances to 3");
        for (int t = 0; t < 18; t++) gp.update();
        expect(gp.wandererCombat.flurryHitsCount >= hitsBefore3 + 2,
                "hit 3 Twin X-Cross lands 2 rapid scissor strikes: delta=" + (gp.wandererCombat.flurryHitsCount - hitsBefore3));
        expect(hp3 - slime.life >= 12, "hit 3 deals twin scissor burst: dealt=" + (hp3 - slime.life));

        slime.worldx = gp.player.worldx + 36;
        slime.worldy = gp.player.worldy;

        // Hit 4: 360° Spinning Cross-Rend Finisher -> Bleed + Assassin's Mark + resets combo!
        int hp4 = slime.life;
        expect(gp.player.startAttack(), "flurry hit 4 chains");
        expect(gp.wandererCombat.comboStep == 4, "comboStep advances to 4");
        for (int t = 0; t < 24; t++) gp.update();
        expect(slime.life < hp4, "hit 4 Spinning Rend hits hard: dealt=" + (hp4 - slime.life));
        expect(slime.bleedTicks > 100 && slime.markTicks > 150, "hit 4 applies Bleed & Assassin's Mark");
        expect(gp.wandererCombat.comboStep == 0, "4-hit flurry resets cleanly");
        expect(gp.wandererCombat.shadow >= 40, "4-hit flurry builds Shadow gauge: " + gp.wandererCombat.shadow);

        // Verify Bleed DoT actually ticks!
        int hpPreBleed = slime.life;
        for (int t = 0; t < 70; t++) gp.update();
        expect(gp.wandererCombat.bleedTicksDealt >= 1 && slime.life < hpPreBleed, "Bleed DoT pulses crimson damage");
    }

    private static void testShadowVeilAndPhantomRiposte() {
        Gamepanel gp = createArena();
        Green_Slime slime = spawnSlime(gp, 0, 27.0, 30.0, 180);

        // 1. Timed Phantom Riposte (first 12 ticks of holding H): 0 dmg, blinks behind attacker + BACKSTAB!
        gp.wandererCombat.setVeilHeld(true);
        for (int t = 0; t < 4; t++) gp.update();
        expect(gp.wandererCombat.isRiposteWindowActive(), "veil within first 12 ticks opens Phantom Riposte window");
        int hpBefore = gp.player.life;
        int slimeBefore = slime.life;
        boolean tookDmg = gp.player.receiveCombatDamage(slime, 10, "left");
        expect(!tookDmg && gp.player.life == hpBefore, "Phantom Riposte nullifies 100% incoming damage");
        expect(gp.wandererCombat.riposteCount == 1 && gp.wandererCombat.backstabCount >= 1,
                "Phantom Riposte increments riposte & backstab counters");
        expect(gp.wandererCombat.shadow == 28, "Phantom Riposte grants +28 Shadow");
        expect(slime.life < slimeBefore && slime.stunTicks > 30 && slime.bleedTicks > 100 && slime.markTicks > 150,
                "Phantom Riposte backstabs, stuns, bleeds & marks attacker");
        expect(gp.player.worldx > slime.worldx, "Phantom Riposte blinked behind the attacker on far side");

        // 2. Sustained Shadow Veil (held past 12 ticks -> 60% mitigation + Stealth + +12 Shadow)
        gp.wandererCombat.setVeilHeld(false);
        for (int t = 0; t < 14; t++) gp.update();
        gp.player.invincible = false;
        gp.wandererCombat.setVeilHeld(true);
        for (int t = 0; t < 16; t++) gp.update();
        expect(gp.wandererCombat.isVeilActive() && !gp.wandererCombat.isRiposteWindowActive(),
                "holding veil past 12 ticks transitions to sustained Shadow Veil");
        int hpBeforeVeil = gp.player.life;
        gp.player.receiveCombatDamage(slime, 10, "right");
        int veilLoss = hpBeforeVeil - gp.player.life;
        expect(veilLoss >= 1 && veilLoss <= 4, "Shadow Veil mitigates ~60% damage (lost " + veilLoss + " from 10)");
        expect(gp.wandererCombat.evadeCount == 1 && gp.wandererCombat.isStealthed(),
                "sustained Veil triggers evade & slips into Stealth");
        expect(gp.wandererCombat.shadow == 40, "sustained Veil grants +12 Shadow (total 40)");
    }

    private static void testAllFiveAssassinSkillsAndAmbushEclipse() {
        Gamepanel gp = createArena();

        // Skill 1: [U] Shadowstep (blinks behind enemy + guaranteed BACKSTAB! + Mark)
        Green_Slime t1 = spawnSlime(gp, 0, 28.5, 30.0, 200);
        expect(gp.wandererCombat.triggerSkill(WandererCombatSystem.ActiveSkill.SHADOWSTEP, false), "Shadowstep triggers");
        boolean sawIframes = false;
        for (int t = 0; t < 18; t++) {
            gp.update();
            if (gp.player.isDodgeInvincible()) sawIframes = true;
        }
        expect(sawIframes, "Shadowstep grants real i-frames");
        expect(gp.player.worldx > t1.worldx, "Shadowstep teleports behind target");
        expect(t1.life < 200 && t1.markTicks > 150 && gp.wandererCombat.backstabCount >= 1,
                "Shadowstep backstabs & marks target: hp=" + t1.life);

        // Skill 2: [I] Fan of Knives (5-dagger spread + Venom Poison DoT!)
        gp.monster[0][0] = null;
        gp.player.worldx = 26 * gp.PlayerTileSize;
        gp.player.worldy = 30 * gp.PlayerTileSize;
        gp.player.direction = "right";
        Green_Slime k1 = spawnSlime(gp, 1, 28.2, 30.0, 180);
        Green_Slime k2 = spawnSlime(gp, 2, 28.4, 30.8, 180);
        expect(gp.wandererCombat.triggerSkill(WandererCombatSystem.ActiveSkill.FAN_OF_KNIVES, false), "Fan of Knives triggers");
        for (int t = 0; t < 24; t++) gp.update();
        expect(gp.wandererCombat.daggersThrownCount == 5, "Fan of Knives throws 5 daggers");
        expect(k1.life < 180 && k1.poisonTicks > 100, "Fan of Knives hits & poisons targets: hp=" + k1.life);
        int hpPrePoison = k1.life;
        for (int t = 0; t < 70; t++) gp.update();
        expect(gp.wandererCombat.poisonTicksDealt >= 1 && k1.life < hpPrePoison, "Venom Poison DoT pulses damage");

        // Skill 3: [O] Smoke Bomb -> Blind/Stun + Stealth -> next attack erupts as +55% AMBUSH!
        gp.monster[0][1] = null;
        gp.monster[0][2] = null;
        Green_Slime s1 = spawnSlime(gp, 3, 27.0, 30.0, 220);
        expect(gp.wandererCombat.triggerSkill(WandererCombatSystem.ActiveSkill.SMOKE_BOMB, false), "Smoke Bomb triggers");
        for (int t = 0; t < 20; t++) gp.update();
        expect(gp.wandererCombat.clouds.size() == 1 && gp.wandererCombat.isStealthed(),
                "Smoke Bomb leaves stealth cloud & cloaks Wanderer");
        expect(s1.stunTicks > 60, "Smoke Bomb blinds & stuns nearby enemies");

        s1.worldx = gp.player.worldx + 34;
        s1.worldy = gp.player.worldy;
        int hpPreAmbush = s1.life;
        expect(gp.player.startAttack(), "attack from Stealth starts");
        for (int t = 0; t < 15; t++) gp.update();
        expect(gp.wandererCombat.ambushCount >= 1 && !gp.wandererCombat.isStealthed(),
                "striking from Stealth triggers AMBUSH! crit & breaks stealth");
        expect(hpPreAmbush - s1.life >= 14, "Ambush deals massive crit burst: dealt=" + (hpPreAmbush - s1.life));

        // Skill 4: [P] Phantom Rush (dash-through slices line + delayed after-slash burst!)
        gp.monster[0][3] = null;
        gp.player.worldx = 25 * gp.PlayerTileSize;
        gp.player.worldy = 30 * gp.PlayerTileSize;
        gp.player.direction = "right";
        Green_Slime r1 = spawnSlime(gp, 4, 26.5, 30.0, 220);
        Green_Slime r2 = spawnSlime(gp, 5, 28.0, 30.0, 220);
        double rushStart = gp.player.worldx;
        expect(gp.wandererCombat.triggerSkill(WandererCombatSystem.ActiveSkill.PHANTOM_RUSH, false), "Phantom Rush triggers");
        for (int t = 0; t < 22; t++) gp.update();
        expect(gp.player.worldx > rushStart + 110, "Phantom Rush dashes cleanly through targets");
        int hpR1AfterDash = r1.life;
        expect(r1.life < 220 && r2.life < 220, "Phantom Rush slices every enemy along path");
        for (int t = 0; t < 16; t++) gp.update();
        expect(r1.life < hpR1AfterDash, "delayed Phantom Rush after-slash detonates on sliced foes");

        // Skill 5: [Y] Eclipse Assault (100 Shadow -> 3-clone omnislash barrage + Eclipse State + Empowered next skill!)
        gp.monster[0][4] = null;
        gp.monster[0][5] = null;
        gp.player.worldx = 26 * gp.PlayerTileSize;
        gp.player.worldy = 30 * gp.PlayerTileSize;
        gp.wandererCombat.shadow = 100;
        gp.wandererCombat.cdFanOfKnives = 0;
        Green_Slime e1 = spawnSlime(gp, 6, 27.6, 30.0, 340);
        expect(gp.wandererCombat.triggerSkill(WandererCombatSystem.ActiveSkill.ECLIPSE_ASSAULT, false), "Eclipse Assault triggers at 100 Shadow");
        expect(gp.wandererCombat.shadow == 0 && gp.wandererCombat.isEclipseActive() && gp.wandererCombat.nextSkillEmpowered,
                "Eclipse Assault spends 100 Shadow, activates Eclipse State & Empowers next skill");
        for (int t = 0; t < 26; t++) gp.update();
        expect(340 - e1.life >= 35, "3-Clone Eclipse Assault omnislash deals massive multi-strike burst: dealt=" + (340 - e1.life));
        expect(e1.bleedTicks > 100 && e1.poisonTicks > 100 && e1.markTicks > 150,
                "Eclipse Assault inflicts Bleed, Poison & Assassin's Mark");

        // Empowered Fan of Knives throws 7 piercing daggers!
        int beforeKnives = gp.wandererCombat.daggersThrownCount;
        expect(gp.wandererCombat.triggerSkill(WandererCombatSystem.ActiveSkill.FAN_OF_KNIVES, false), "Empowered Fan of Knives triggers");
        expect(!gp.wandererCombat.nextSkillEmpowered, "Empower consumed on cast");
        for (int t = 0; t < 18; t++) gp.update();
        expect(gp.wandererCombat.daggersThrownCount == beforeKnives + 7, "Eclipse-empowered Fan of Knives throws 7 daggers");
    }

    private static void testSevenTierVfxAndFlowingCloaks() {
        Gamepanel gp = createArena();
        String[] blades = {"Twin Sticks", "Iron Shivs", "Steel Dirks", "Curved Kukris",
                "Venom Fangs", "Ruby Kris", "Eclipse Blades"};
        for (int i = 0; i < blades.length; i++) {
            Entity w = objHeroGear.forName(gp, blades[i]);
            expect(CombatSpriteBank.resolveWandererWeaponTierIndex(w) == i, blades[i] + " resolves Wanderer VFX tier " + i);
        }

        // Verify all 4 visible 5th-layer Flowing Rogue Cloaks produce distinct rendered pixels!
        long[] fps = new long[4];
        String[] cloakLayers = {"cloak_drifter", "cloak_nightblade", "cloak_phantom", "cloak_eclipse"};
        for (int i = 0; i < cloakLayers.length; i++) {
            BufferedImage img = new BufferedImage(96, 96, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = img.createGraphics();
            HeroSpriteRenderer.drawHero(g2, HeroClass.WANDERER, "up", 0,
                    "eclipse", "eclipse", "eclipse_blades", cloakLayers[i],
                    HeroSpriteRenderer.CombatPose.DAGGER_VEIL, 24, 24, 2);
            g2.dispose();
            fps[i] = fingerprint(img);
        }
        expect(fps[0] != fps[1] && fps[1] != fps[2] && fps[2] != fps[3],
                "all 4 visible Flowing Rogue Cloaks produce distinct rendered pixels");

        Entity nightM = objHeroGear.forName(gp, "Nightblade Mantle");
        Entity phantC = objHeroGear.forName(gp, "Phantom Cape");
        Entity eclC = objHeroGear.forName(gp, "Eclipse Cloak");
        Entity frostS = objMineGear.forName(gp, objMineGear.FROSTGUARD_SHIELD);
        expect("cloak_nightblade".equals(HeroSpriteRenderer.resolveShieldLayer(HeroClass.WANDERER, nightM)), "Nightblade Mantle resolves");
        expect("cloak_phantom".equals(HeroSpriteRenderer.resolveShieldLayer(HeroClass.WANDERER, phantC)), "Phantom Cape resolves");
        expect("cloak_eclipse".equals(HeroSpriteRenderer.resolveShieldLayer(HeroClass.WANDERER, eclC)), "Eclipse Cloak resolves");
        expect("cloak_nightblade".equals(HeroSpriteRenderer.resolveShieldLayer(HeroClass.WANDERER, frostS)), "Frostguard maps to Nightblade Mantle on Wanderer");
    }

    private static void testMinesCombatParityAndLiveRendering(String shotsDir) throws Exception {
        Gamepanel gp = createArena();
        // Equip Endgame Eclipse Assassin gear for live visual verification!
        gp.player.currentWeapon = objHeroGear.forName(gp, "Eclipse Blades");
        gp.player.currentArmor = objHeroGear.forName(gp, "Eclipse Shroud");
        gp.player.currentHeadgear = objHeroGear.forName(gp, "Eclipse Hood");
        gp.player.currentShield = objHeroGear.forName(gp, "Eclipse Cloak");
        gp.player.attack = gp.player.getAttack();
        gp.player.defense = gp.player.getDefense();
        gp.player.refreshHeroSprites();

        if (shotsDir != null) {
            File dir = new File(shotsDir);
            dir.mkdirs();

            // Shot 1: Overworld Eclipse Assault 3-Clone Omnislash Barrage + Judgement-Cut Slashes + Eclipse Corona!
            Green_Slime o1 = spawnSlime(gp, 0, 27.4, 30.0, 400);
            Green_Slime o2 = spawnSlime(gp, 1, 28.6, 29.6, 400);
            Green_Slime o3 = spawnSlime(gp, 2, 28.5, 30.8, 400);
            gp.wandererCombat.shadow = 100;
            gp.wandererCombat.triggerSkill(WandererCombatSystem.ActiveSkill.ECLIPSE_ASSAULT, false);
            for (int t = 0; t < 13; t++) gp.update();
            gp.ui.settleHudIntro(ui.UIMotion.millis());
            ImageIO.write(gp.captureFrame(), "png", new File(dir, "wanderer_overworld_eclipse.png"));

            // Finish Eclipse Assault then capture Shot 2: Smoke Bomb + Empowered 7-Dagger Fan of Knives + Backstab!
            for (int t = 0; t < 14; t++) gp.update();
            o1.life = 360; o2.life = 360; o3.life = 360;
            gp.wandererCombat.triggerSkill(WandererCombatSystem.ActiveSkill.SMOKE_BOMB, false);
            for (int t = 0; t < 20; t++) gp.update();
            gp.wandererCombat.nextSkillEmpowered = true;
            gp.wandererCombat.triggerSkill(WandererCombatSystem.ActiveSkill.FAN_OF_KNIVES, false);
            for (int t = 0; t < 11; t++) gp.update();
            ImageIO.write(gp.captureFrame(), "png", new File(dir, "wanderer_overworld_smoke_knives.png"));
            for (int t = 0; t < 10; t++) gp.update();
        }

        // Mines parity: Blazing Flurry + Fan of Knives + Phantom Riposte!
        gp.mine.enterFloor(1);
        expect(gp.gameState == gp.mineState && gp.mine.currentFloor != null, "entered Mine Floor 1");

        MineFloor.MineEnemy en1 = new MineFloor.MineEnemy(3, 3, "Cavern Slime", 240, 2, 12);
        MineFloor.MineEnemy en2 = new MineFloor.MineEnemy(5, 3, "Cavern Slime", 240, 2, 12);
        gp.mine.currentFloor.enemies.clear();
        gp.mine.currentFloor.enemies.add(en1);
        gp.mine.currentFloor.enemies.add(en2);
        gp.mine.currentFloor.rocks.clear();
        gp.mine.playerX = 2 * 48.0;
        gp.mine.playerY = 3 * 48.0;
        gp.mine.playerDir = "right";
        gp.wandererCombat.cdFanOfKnives = 0;
        gp.wandererCombat.cdPhantomRush = 0;
        gp.wandererCombat.eclipseTicks = 400;

        expect(gp.mine.triggerAction(), "Mine Wanderer twin-blade flurry strikes");
        for (int t = 0; t < 14; t++) gp.update();
        expect(en1.hp < 240, "Mine flurry damages Cavern Slime: hp=" + en1.hp);

        expect(gp.wandererCombat.triggerSkill(WandererCombatSystem.ActiveSkill.PHANTOM_RUSH, true), "Mine Phantom Rush triggers");
        for (int t = 0; t < 26; t++) {
            gp.update();
            if (t == 9) {
                gp.drawToTempScreen();
                if (shotsDir != null) {
                    ImageIO.write(gp.captureFrame(), "png", new File(shotsDir, "wanderer_mine_combat.png"));
                }
            }
        }
        expect(en2.hp < 240, "Mine Phantom Rush slices through Cavern Slime 2: hp=" + en2.hp);

        // Verify Mine Phantom Riposte blocks contact damage, blinks & stuns MineEnemy!
        gp.wandererCombat.setVeilHeld(true);
        for (int t = 0; t < 3; t++) gp.update();
        en1.x = gp.mine.playerX + 10;
        en1.y = gp.mine.playerY;
        en1.hitCooldown = 0;
        en1.stunTicks = 0;
        int hpPreRiposte = gp.player.life;
        gp.update();
        expect(gp.player.life == hpPreRiposte && gp.wandererCombat.riposteCount >= 1 && en1.stunTicks > 0,
                "Mine Phantom Riposte negates contact damage & stuns MineEnemy");

        // Verify Character Screen CLOAK slot & 3x Pose/Cloak Alignment sheet
        gp.mine.exitMine();
        gp.gameState = gp.characterState;
        gp.drawToTempScreen();
        if (shotsDir != null) {
            ImageIO.write(gp.captureFrame(), "png", new File(shotsDir, "wanderer_character_cloak.png"));

            BufferedImage sheet = new BufferedImage(880, 520, BufferedImage.TYPE_INT_ARGB);
            Graphics2D sg = sheet.createGraphics();
            sg.setColor(new Color(0x363F54));
            sg.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
            String[] dirs = {"down", "left", "right", "up"};
            HeroSpriteRenderer.CombatPose[] poses = {
                    HeroSpriteRenderer.CombatPose.IDLE,
                    HeroSpriteRenderer.CombatPose.DAGGER_VEIL,
                    HeroSpriteRenderer.CombatPose.DAGGER_SLASH_L,
                    HeroSpriteRenderer.CombatPose.DAGGER_CROSS,
                    HeroSpriteRenderer.CombatPose.DAGGER_SPIN,
                    HeroSpriteRenderer.CombatPose.DAGGER_LUNGE
            };
            String[] cIds = {"cloak_drifter", "cloak_nightblade", "cloak_phantom", "cloak_eclipse"};
            String[] wIds = {"twin_sticks", "venom_fangs", "ruby_kris", "eclipse_blades"};
            String[] aIds = {"drifter", "nightblade", "phantom", "eclipse"};
            String[] hIds = {"bandana", "nightblade", "phantom", "eclipse"};
            for (int row = 0; row < 4; row++) {
                String d = dirs[row];
                for (int col = 0; col < poses.length; col++) {
                    int tier = Math.min(3, col % 4);
                    int tx = 28 + col * 142;
                    int ty = 20 + row * 124;
                    HeroSpriteRenderer.drawHero(sg, HeroClass.WANDERER, d, 0,
                            aIds[tier], hIds[tier], wIds[tier], cIds[tier],
                            poses[col], tx, ty, 3);
                }
            }
            sg.dispose();
            ImageIO.write(sheet, "png", new File(shotsDir, "wanderer_pose_alignment_3x.png"));
        }
    }

    private static void expect(boolean ok, String what) {
        checks++;
        if (!ok) {
            throw new AssertionError("FAIL: " + what);
        }
    }
}
