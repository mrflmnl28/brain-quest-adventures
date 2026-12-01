package combat;

import entity.Entity;
import entity.HeroClass;
import entity.HeroSpriteRenderer;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import mining.MineFloor;
import my2dgame.Gamepanel;

/**
 * Wanderer (Shadow Assassin) Real-Time Combat System — full Overworld + Mines parity.
 *
 * Pillars:
 *  - Blazing 4-Hit Twin-Blade Flurry (J / SPACE):
 *      Hit 1: Left Slash (snappy micro-lunge, +8 Shadow)
 *      Hit 2: Right Reverse Slash (snappy micro-lunge, +9 Shadow)
 *      Hit 3: Twin X-Cross Strike (rapid dual-blade double-hit, +12 Shadow)
 *      Hit 4: Spinning Cross-Rend Finisher (360° cyclone applying Bleed + Assassin's Mark, +18 Shadow)
 *  - Signature [H] Shadow Veil & Timed Phantom Riposte:
 *      Hold H for crouched Shadow Stance (WASD pivots). Incoming hit inside first 12 ticks deals 0 damage,
 *      vanishes in shadow smoke, blinks behind attacker for an automatic BACKSTAB! crit + stun + Bleed + Mark
 *      and +28 Shadow. Sustained veil mitigates 60% damage, grants 1.5s Stealth & +12 Shadow.
 *  - Active Shadow Assassin Skills (U/I/O/P + Y/R 100-Shadow Ultimate):
 *      [U] Shadowstep     — i-frame teleport behind nearest forward target + guaranteed BACKSTAB! + Mark
 *      [I] Fan of Knives  — 5-dagger (7 Eclipse) 7-tier razor fan applying Poison + Mark bonus
 *      [O] Smoke Bomb     — billowing blind/stun cloud + 3s Stealth (next strike erupts as +55% AMBUSH! crit)
 *      [P] Phantom Rush   — lightning i-frame dash-through slicing all foes + delayed after-slash burst + Bleed
 *      [Y/R] Eclipse Assault (100 Shadow) — 3-clone omnislash barrage across 190px + 10s Eclipse State
 *                           (+35% crit/blade dmg, faster recovery & empowers next skill)
 *  - 7-Tier Blade-Evolving Slash & Dagger VFX (w1_sticks -> w7_eclipse) + 4 Flowing Rogue Cloaks.
 */
public class WandererCombatSystem {
    public enum ActiveSkill {
        NONE,
        SHADOWSTEP,
        FAN_OF_KNIVES,
        SMOKE_BOMB,
        PHANTOM_RUSH,
        ECLIPSE_ASSAULT
    }

    // Blazing 4-Hit Twin-Blade Flurry timings (60 Hz)
    public static final int H1_WINDUP = 3, H1_TOTAL = 10, H1_COOLDOWN = 3;
    public static final int H2_WINDUP = 3, H2_TOTAL = 10, H2_COOLDOWN = 3;
    public static final int H3_WINDUP = 4, H3_TOTAL = 12, H3_COOLDOWN = 4;
    public static final int H4_WINDUP = 4, H4_TOTAL = 14, H4_COOLDOWN = 7;
    public static final int COMBO_CHAIN_WINDOW = 26;

    // Shadow Veil & Phantom Riposte
    public static final int RIPOSTE_WINDOW_TICKS = 12;
    public static final int VEIL_RELEASE_COOLDOWN = 8;

    // Cooldowns (60 Hz)
    public static final int CD_SHADOWSTEP = 240;     // 4.0s
    public static final int CD_FAN_OF_KNIVES = 270;  // 4.5s
    public static final int CD_SMOKE_BOMB = 420;     // 7.0s
    public static final int CD_PHANTOM_RUSH = 360;   // 6.0s

    // Shadow Gauge, Stealth, Statuses & Eclipse Ultimate
    public static final int MAX_SHADOW = 100;
    public static final int ECLIPSE_DURATION = 600;       // 10.0s
    public static final int STEALTH_SMOKE_TICKS = 180;    // 3.0s
    public static final int STEALTH_EVADE_TICKS = 90;     // 1.5s
    public static final int BLEED_DURATION = 180;         // 3.0s (3 DoT ticks)
    public static final int POISON_DURATION = 180;        // 3.0s (3 DoT ticks)
    public static final int ASSASSIN_MARK_DURATION = 240; // 4.0s

    public static final class ThrownDagger {
        public double x, y;
        public final double vx, vy;
        public final double angleRad;
        public final int tierIdx;
        public final int damage;
        public final boolean mineSpace;
        public final boolean empowered;
        public int ticks = 0;
        public final int maxTicks = 28;
        public boolean alive = true;
        public final HashSet<Object> hitTargets = new HashSet<>();

        public ThrownDagger(double x, double y, double vx, double vy, int tierIdx,
                            int damage, boolean mineSpace, boolean empowered) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.angleRad = Math.atan2(vy, vx);
            this.tierIdx = tierIdx;
            this.damage = damage;
            this.mineSpace = mineSpace;
            this.empowered = empowered;
        }
    }

    public static final class SmokeCloud {
        public final double x, y;
        public final boolean mineSpace;
        public final boolean empowered;
        public int ticks = 0;
        public final int maxTicks = 150;
        public boolean alive = true;

        public SmokeCloud(double x, double y, boolean mineSpace, boolean empowered) {
            this.x = x;
            this.y = y;
            this.mineSpace = mineSpace;
            this.empowered = empowered;
        }
    }

    public static final class DelayedAfterSlash {
        public final double x, y;
        public final boolean mineSpace;
        public final boolean empowered;
        public final int damage;
        public int ticks = 0;
        public final int triggerTick = 10;
        public boolean alive = true;

        public DelayedAfterSlash(double x, double y, boolean mineSpace, boolean empowered, int damage) {
            this.x = x;
            this.y = y;
            this.mineSpace = mineSpace;
            this.empowered = empowered;
            this.damage = damage;
        }
    }

    public static final class VeilEvaluation {
        public final boolean riposted;
        public final boolean evaded;
        public final int finalDamage;

        public VeilEvaluation(boolean riposted, boolean evaded, int finalDamage) {
            this.riposted = riposted;
            this.evaded = evaded;
            this.finalDamage = finalDamage;
        }
    }

    private final Gamepanel gp;

    // 4-Hit Flurry State
    public int comboStep = 0; // 0 idle, 1..4 active step
    public int comboWindowTicks = 0;
    public boolean hitDealtThisSwing = false;
    public boolean hit2DealtThisSwing = false; // second rapid strike on Hit 3 Twin X-Cross

    // Shadow Veil & Riposte
    public boolean veilHeld = false;
    public boolean veilActive = false;
    public int veilTicks = 0;
    public int veilCooldown = 0;
    public int riposteFlashTicks = 0;

    // Stealth, Shadow Gauge & Eclipse Ultimate
    public int shadow = 0;
    public int stealthTicks = 0;
    public int eclipseTicks = 0;
    public boolean nextSkillEmpowered = false;

    // Active Skill State
    public ActiveSkill activeSkill = ActiveSkill.NONE;
    public int skillTicks = 0;
    public int skillTotalTicks = 0;
    public String skillDir = "down";
    public boolean skillInMine = false;
    public boolean skillEmpowered = false;
    public double rushStartX = 0, rushStartY = 0;
    public final HashSet<Object> rushHitTargets = new HashSet<>();

    // Cooldowns
    public int cdShadowstep = 0;
    public int cdFanOfKnives = 0;
    public int cdSmokeBomb = 0;
    public int cdPhantomRush = 0;

    // Active Projectiles & Zones
    public final List<ThrownDagger> daggers = new ArrayList<>();
    public final List<SmokeCloud> clouds = new ArrayList<>();
    public final List<DelayedAfterSlash> afterSlashes = new ArrayList<>();

    // Telemetry for deterministic replay verification
    public int flurryHitsCount = 0;
    public int riposteCount = 0;
    public int evadeCount = 0;
    public int backstabCount = 0;
    public int ambushCount = 0;
    public int daggersThrownCount = 0;
    public int bleedTicksDealt = 0;
    public int poisonTicksDealt = 0;
    public int lastDamageDealt = 0;

    public WandererCombatSystem(Gamepanel gp) {
        this.gp = gp;
    }

    private CombatVfxManager vfx() {
        return gp.fighterCombat != null ? gp.fighterCombat.vfx : null;
    }

    public void reset() {
        daggers.clear();
        clouds.clear();
        afterSlashes.clear();
        rushHitTargets.clear();
        comboStep = 0;
        comboWindowTicks = 0;
        hitDealtThisSwing = false;
        hit2DealtThisSwing = false;
        veilHeld = false;
        veilActive = false;
        veilTicks = 0;
        veilCooldown = 0;
        riposteFlashTicks = 0;
        shadow = 0;
        stealthTicks = 0;
        eclipseTicks = 0;
        nextSkillEmpowered = false;
        activeSkill = ActiveSkill.NONE;
        skillTicks = 0;
        skillTotalTicks = 0;
        skillEmpowered = false;
        cdShadowstep = 0;
        cdFanOfKnives = 0;
        cdSmokeBomb = 0;
        cdPhantomRush = 0;
        flurryHitsCount = 0;
        riposteCount = 0;
        evadeCount = 0;
        backstabCount = 0;
        ambushCount = 0;
        daggersThrownCount = 0;
        bleedTicksDealt = 0;
        poisonTicksDealt = 0;
        lastDamageDealt = 0;
    }

    public void clearMineSpace() {
        daggers.removeIf(d -> d.mineSpace);
        clouds.removeIf(c -> c.mineSpace);
        afterSlashes.removeIf(a -> a.mineSpace);
        veilActive = false;
        veilTicks = 0;
        if (activeSkill != ActiveSkill.NONE) {
            activeSkill = ActiveSkill.NONE;
            skillTicks = 0;
            skillTotalTicks = 0;
            skillEmpowered = false;
            rushHitTargets.clear();
        }
    }

    public boolean isWandererActive() {
        return gp.player != null && gp.player.heroClass == HeroClass.WANDERER;
    }

    public boolean isBusyInSkill() {
        return activeSkill != ActiveSkill.NONE;
    }

    public boolean isVeilActive() {
        return veilActive && isWandererActive();
    }

    public boolean isRiposteWindowActive() {
        return veilActive && veilTicks >= 1 && veilTicks <= RIPOSTE_WINDOW_TICKS && isWandererActive();
    }

    public boolean isStealthed() {
        return stealthTicks > 0 && isWandererActive();
    }

    public boolean isEclipseActive() {
        return eclipseTicks > 0;
    }

    public boolean isSkillInvincible() {
        if (!isWandererActive()) return false;
        if (activeSkill == ActiveSkill.SHADOWSTEP && skillTicks >= 1 && skillTicks <= 10) return true;
        if (activeSkill == ActiveSkill.PHANTOM_RUSH && skillTicks >= 1 && skillTicks <= 14) return true;
        if (activeSkill == ActiveSkill.ECLIPSE_ASSAULT && skillTicks >= 1 && skillTicks <= 18) return true;
        return false;
    }

    public int getWeaponTierIndex() {
        return CombatSpriteBank.resolveWandererWeaponTierIndex(gp.player != null ? gp.player.currentWeapon : null);
    }

    public void addShadow(int amount) {
        if (amount <= 0 || !isWandererActive()) return;
        int prev = shadow;
        shadow = Math.min(MAX_SHADOW, shadow + amount);
        if (prev < MAX_SHADOW && shadow == MAX_SHADOW && gp.ui != null) {
            gp.ui.addMessage("SHADOW FULL! Press [Y] or [R] for Eclipse Assault!", new Color(214, 138, 255));
        }
    }

    // =========================================================================
    // BLAZING 4-HIT TWIN-BLADE FLURRY (J / SPACE)
    // =========================================================================

    public int beginFlurryStep(boolean inMine) {
        if (!isWandererActive()) {
            comboStep = 1;
            hitDealtThisSwing = false;
            hit2DealtThisSwing = false;
            return 1;
        }
        if (comboWindowTicks > 0 && comboStep >= 1 && comboStep < 4) {
            comboStep++;
        } else {
            comboStep = 1;
        }
        comboWindowTicks = 0;
        hitDealtThisSwing = false;
        hit2DealtThisSwing = false;
        veilActive = false;
        veilTicks = 0;
        return comboStep;
    }

    public int currentFlurryWindup() {
        if (!isWandererActive()) return entity.Player.SWING_WINDUP_TICKS;
        switch (comboStep) {
            case 2: return H2_WINDUP;
            case 3: return H3_WINDUP;
            case 4: return H4_WINDUP;
            default: return H1_WINDUP;
        }
    }

    public int currentFlurryTotal() {
        if (!isWandererActive()) return entity.Player.SWING_TOTAL_TICKS;
        int t;
        switch (comboStep) {
            case 2: t = H2_TOTAL; break;
            case 3: t = H3_TOTAL; break;
            case 4: t = H4_TOTAL; break;
            default: t = H1_TOTAL; break;
        }
        return isEclipseActive() ? Math.max(8, t - 2) : t;
    }

    public int currentFlurryCooldown() {
        if (!isWandererActive()) return entity.Player.SWING_COOLDOWN_TICKS;
        int c;
        switch (comboStep) {
            case 2: c = H2_COOLDOWN; break;
            case 3: c = H3_COOLDOWN; break;
            case 4: c = H4_COOLDOWN; break;
            default: c = H1_COOLDOWN; break;
        }
        return isEclipseActive() ? Math.max(2, c - 2) : c;
    }

    public void onFlurryStepFinished() {
        if (comboStep >= 1 && comboStep < 4) {
            comboWindowTicks = COMBO_CHAIN_WINDOW;
        } else {
            comboStep = 0;
            comboWindowTicks = 0;
        }
    }

    /** Executes the active strike for Hit 1..4 (plus second rapid scissor hit on Hit 3). */
    public void executeFlurryStrike(String dir, boolean inMine, boolean secondScissorHit) {
        if (!isWandererActive()) return;
        if (!secondScissorHit) {
            if (hitDealtThisSwing) return;
            hitDealtThisSwing = true;
        } else {
            if (hit2DealtThisSwing || comboStep != 3) return;
            hit2DealtThisSwing = true;
        }

        String d = CombatSpriteBank.normalizeDir(dir);
        int tier = getWeaponTierIndex();
        String tierId = CombatSpriteBank.wandererTierId(tier);
        double[] uv = dirUnit(d);

        // Snappy forward micro-lunge on Hits 1..3
        if (!secondScissorHit && comboStep <= 3) {
            stepPlayerMotion(d, comboStep == 1 ? 4 : 5, inMine);
        }

        double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
        double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
        double hx = (comboStep == 4) ? px : (px + uv[0] * 30.0);
        double hy = (comboStep == 4) ? py : (py + uv[1] * 30.0);

        double eclipseMult = isEclipseActive() ? 1.35 : 1.0;
        int baseAtk = Math.max(2, gp.player.getAttack());
        CombatVfxManager vm = vfx();

        int dmg;
        double radius;
        boolean applyBleed = false;
        boolean applyMark = false;
        int stun = 0;
        int shadowGain = 0;
        String callout = null;

        if (comboStep == 4) {
            // Hit 4: 360° Spinning Cross-Rend Finisher!
            dmg = (int) Math.round(baseAtk * 1.38 * eclipseMult);
            radius = 70.0;
            applyBleed = true;
            applyMark = true;
            stun = 24;
            shadowGain = 18;
            callout = "REND!";
            if (vm != null) {
                vm.spawnHeroEffect("wanderer", "spin_rend_" + tierId, 4, 2, px, py, 2, false, inMine);
                vm.triggerShake(4, 3);
            }
            gp.playSE(11);
        } else if (comboStep == 3) {
            // Hit 3: Twin X-Cross Strike (2 rapid scissor hits!)
            dmg = Math.max(2, (int) Math.round(baseAtk * 0.78 * eclipseMult));
            radius = 52.0;
            shadowGain = secondScissorHit ? 6 : 6;
            if (!secondScissorHit && vm != null) {
                vm.spawnHeroEffect("wanderer", "x_slash_" + tierId, 4, 2, hx, hy, 2, false, inMine);
                vm.triggerShake(3, 2);
            }
            gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);
        } else if (comboStep == 2) {
            dmg = Math.max(2, (int) Math.round(baseAtk * 0.96 * eclipseMult));
            radius = 48.0;
            shadowGain = 9;
            if (vm != null) {
                vm.spawnHeroEffect("wanderer", "slash_r_" + tierId, 3, 2, hx, hy, 2, false, inMine);
            }
            gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);
        } else {
            dmg = Math.max(2, (int) Math.round(baseAtk * 0.92 * eclipseMult));
            radius = 48.0;
            shadowGain = 8;
            if (vm != null) {
                vm.spawnHeroEffect("wanderer", "slash_l_" + tierId, 3, 2, hx, hy, 2, false, inMine);
            }
            gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);
        }

        int hits = applyAssassinAreaHit(hx, hy, radius, dmg, d, stun, applyBleed, false, applyMark, false, inMine, callout);
        if (hits > 0) {
            flurryHitsCount += hits;
            addShadow(shadowGain);
        }
    }

    // =========================================================================
    // SHADOW VEIL & TIMED PHANTOM RIPOSTE ([H] Hold)
    // =========================================================================

    public void setVeilHeld(boolean held) {
        if (!isWandererActive()) {
            veilHeld = false;
            veilActive = false;
            return;
        }
        if (held && !veilHeld) {
            if (!isBusyInSkill() && !gp.player.dodging && veilCooldown == 0) {
                gp.player.attacking = false;
                gp.player.attackOffsetX = 0;
                gp.player.attackOffsetY = 0;
                veilActive = true;
                veilTicks = 0;
            }
        } else if (!held && veilHeld) {
            if (veilActive) {
                veilActive = false;
                veilTicks = 0;
                veilCooldown = VEIL_RELEASE_COOLDOWN;
            }
        }
        veilHeld = held;
    }

    /** Evaluates an incoming attack against Shadow Veil / Phantom Riposte (Overworld & Mines). */
    public VeilEvaluation evaluateIncomingHit(Object attacker, int incomingDamage, boolean inMine) {
        if (!isVeilActive()) {
            return new VeilEvaluation(false, false, incomingDamage);
        }
        CombatVfxManager vm = vfx();
        double px = (inMine ? gp.mine.playerX : gp.player.worldx);
        double py = (inMine ? gp.mine.playerY : gp.player.worldy);

        if (isRiposteWindowActive()) {
            // PERFECT TIMED PHANTOM RIPOSTE! 0 damage -> Blink behind attacker -> automatic BACKSTAB!
            riposteCount++;
            riposteFlashTicks = 12;
            veilActive = false;
            veilTicks = 0;
            veilCooldown = 4;
            addShadow(28);

            if (vm != null) {
                vm.spawnHeroEffect("wanderer", "shadow_poof", 4, 2, px + 24, py + 24, 2, false, inMine);
                vm.spawnGhost(px, py, inMine ? gp.mine.playerDir : gp.player.direction,
                        1, HeroSpriteRenderer.CombatPose.DAGGER_VEIL, inMine);
                vm.riposteFlashOverlayTicks = 9;
                vm.triggerShake(7, 5);
            }

            // Blink cleanly behind attacker & execute guaranteed Backstab Crit!
            double atkX = px, atkY = py;
            if (!inMine && attacker instanceof Entity) {
                Entity m = (Entity) attacker;
                atkX = m.worldx;
                atkY = m.worldy;
                blinkBehindTarget(atkX, atkY, false);
                int idx = findMonsterIndex(m);
                int baseAtk = Math.max(2, gp.player.getAttack());
                int dmg = (int) Math.round(baseAtk * 1.85 * (isEclipseActive() ? 1.35 : 1.0));
                if (idx >= 0) {
                    applySingleOverworldHit(idx, m, dmg, gp.player.direction, 45, true, false, true, true, "RIPOSTE!");
                }
            } else if (inMine && attacker instanceof MineFloor.MineEnemy) {
                MineFloor.MineEnemy en = (MineFloor.MineEnemy) attacker;
                atkX = en.x;
                atkY = en.y;
                blinkBehindTarget(atkX, atkY, true);
                int baseAtk = Math.max(2, gp.player.getAttack());
                int dmg = (int) Math.round(baseAtk * 1.85 * (isEclipseActive() ? 1.35 : 1.0));
                applySingleMineHit(en, dmg, 45, true, false, true, true, "RIPOSTE!");
            }

            if (vm != null) {
                double nx = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
                double ny = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
                vm.spawnHeroEffect("wanderer", "backstab_crit", 4, 2, atkX + 24, atkY + 24, 2, false, inMine);
                vm.spawnText(nx, ny - 26, "PHANTOM RIPOSTE!", new Color(255, 118, 152), true, inMine);
            }
            gp.player.invincible = true;
            gp.player.invinciblecount = 16;
            gp.playSE(14);
            return new VeilEvaluation(true, false, 0);
        }

        // Sustained Shadow Veil -> 60% damage mitigation + slip into Stealth + +12 Shadow!
        evadeCount++;
        addShadow(12);
        stealthTicks = Math.max(stealthTicks, STEALTH_EVADE_TICKS);
        int mitigated = Math.max(1, (int) Math.round(incomingDamage * 0.40));
        if (vm != null) {
            vm.spawnHeroEffect("wanderer", "shadow_poof", 4, 2, px + 24, py + 24, 2, false, inMine);
            vm.spawnText(px + 24, py - 12, "EVADE -" + mitigated, new Color(214, 158, 255), false, inMine);
            vm.triggerShake(3, 2);
        }
        gp.playSE(8);
        return new VeilEvaluation(false, true, mitigated);
    }

    // =========================================================================
    // ACTIVE SHADOW ASSASSIN SKILLS ([U], [I], [O], [P], [Y/R])
    // =========================================================================

    public boolean triggerSkill(ActiveSkill skill, boolean inMine) {
        if (!isWandererActive() || skill == null || skill == ActiveSkill.NONE) return false;
        if (isBusyInSkill() || gp.player.dodging) return false;

        switch (skill) {
            case SHADOWSTEP:
                if (cdShadowstep > 0) return false;
                cdShadowstep = CD_SHADOWSTEP;
                skillTotalTicks = 16;
                break;
            case FAN_OF_KNIVES:
                if (cdFanOfKnives > 0) return false;
                cdFanOfKnives = CD_FAN_OF_KNIVES;
                skillTotalTicks = 16;
                break;
            case SMOKE_BOMB:
                if (cdSmokeBomb > 0) return false;
                cdSmokeBomb = CD_SMOKE_BOMB;
                skillTotalTicks = 18;
                break;
            case PHANTOM_RUSH:
                if (cdPhantomRush > 0) return false;
                cdPhantomRush = CD_PHANTOM_RUSH;
                skillTotalTicks = 20;
                break;
            case ECLIPSE_ASSAULT:
                if (shadow < MAX_SHADOW) {
                    if (gp.ui != null) {
                        gp.ui.addMessage("Eclipse Assault needs 100 Shadow (" + shadow + "/100)!", new Color(218, 138, 255));
                    }
                    return false;
                }
                shadow = 0;
                eclipseTicks = ECLIPSE_DURATION;
                nextSkillEmpowered = true;
                skillTotalTicks = 24;
                break;
            default:
                return false;
        }

        gp.player.attacking = false;
        gp.player.attackOffsetX = 0;
        gp.player.attackOffsetY = 0;
        veilActive = false;
        veilTicks = 0;

        activeSkill = skill;
        skillTicks = 0;
        skillInMine = inMine;
        skillDir = CombatSpriteBank.normalizeDir(inMine ? gp.mine.playerDir : gp.player.direction);
        rushStartX = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
        rushStartY = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
        rushHitTargets.clear();

        if (skill != ActiveSkill.ECLIPSE_ASSAULT && nextSkillEmpowered) {
            skillEmpowered = true;
            nextSkillEmpowered = false;
            CombatVfxManager vm = vfx();
            if (vm != null) {
                double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
                double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 10.0;
                vm.spawnText(px, py - 20, "ECLIPSE EMPOWER!", new Color(235, 168, 255), true, inMine);
            }
        } else {
            skillEmpowered = false;
        }

        gp.playSE(skill == ActiveSkill.ECLIPSE_ASSAULT ? Sounclass.Sounds.SFX_FANFARE : Sounclass.Sounds.SFX_HIT_SWING);
        return true;
    }

    public void update(boolean inMine) {
        if (comboWindowTicks > 0) {
            comboWindowTicks--;
            if (comboWindowTicks == 0 && !gp.player.attacking) {
                comboStep = 0;
            }
        }
        if (cdShadowstep > 0) cdShadowstep--;
        if (cdFanOfKnives > 0) cdFanOfKnives--;
        if (cdSmokeBomb > 0) cdSmokeBomb--;
        if (cdPhantomRush > 0) cdPhantomRush--;
        if (veilCooldown > 0) veilCooldown--;
        if (riposteFlashTicks > 0) riposteFlashTicks--;
        if (stealthTicks > 0) stealthTicks--;
        if (eclipseTicks > 0) {
            eclipseTicks--;
            if (eclipseTicks == 0) {
                nextSkillEmpowered = false;
                if (gp.ui != null) {
                    gp.ui.addMessage("Eclipse state faded.", Color.WHITE);
                }
            }
        }
        if (veilActive) {
            veilTicks++;
            if (!veilHeld && veilTicks > RIPOSTE_WINDOW_TICKS) {
                veilActive = false;
                veilTicks = 0;
                veilCooldown = VEIL_RELEASE_COOLDOWN;
            }
        }

        if (activeSkill != ActiveSkill.NONE && skillInMine == inMine) {
            stepActiveSkill(inMine);
        }

        updateDaggers(inMine);
        updateClouds(inMine);
        updateAfterSlashes(inMine);
        updateBleedAndPoisonDoTs(inMine);
    }

    private void stepActiveSkill(boolean inMine) {
        skillTicks++;
        double eclipseMult = isEclipseActive() ? 1.35 : 1.0;
        double empMult = skillEmpowered ? 1.35 : 1.0;
        int baseAtk = Math.max(2, gp.player.getAttack());
        CombatVfxManager vm = vfx();

        switch (activeSkill) {
            case SHADOWSTEP: {
                if (skillTicks == 3) {
                    double depX = inMine ? gp.mine.playerX : gp.player.worldx;
                    double depY = inMine ? gp.mine.playerY : gp.player.worldy;
                    if (vm != null) {
                        vm.spawnGhost(depX, depY, skillDir, 1, HeroSpriteRenderer.CombatPose.DAGGER_LUNGE, inMine);
                        vm.spawnHeroEffect("wanderer", "shadow_poof", 4, 2, depX + 24, depY + 24, 2, false, inMine);
                    }
                    int dmg = (int) Math.round(baseAtk * 1.70 * eclipseMult * empMult);
                    Object target = findShadowstepTarget(inMine);
                    if (!inMine && target instanceof Entity) {
                        Entity m = (Entity) target;
                        blinkBehindTarget(m.worldx, m.worldy, false);
                        int idx = findMonsterIndex(m);
                        if (idx >= 0) {
                            applySingleOverworldHit(idx, m, dmg, gp.player.direction, 32, skillEmpowered, false, true, true, "BACKSTAB!");
                        }
                        if (vm != null) {
                            vm.spawnHeroEffect("wanderer", "backstab_crit", 4, 2, m.worldx + 24, m.worldy + 24, 2, false, false);
                            vm.triggerShake(5, 3);
                        }
                        addShadow(18);
                    } else if (inMine && target instanceof MineFloor.MineEnemy) {
                        MineFloor.MineEnemy en = (MineFloor.MineEnemy) target;
                        blinkBehindTarget(en.x, en.y, true);
                        applySingleMineHit(en, dmg, 32, skillEmpowered, false, true, true, "BACKSTAB!");
                        if (vm != null) {
                            vm.spawnHeroEffect("wanderer", "backstab_crit", 4, 2, en.x + 24, en.y + 24, 2, false, true);
                            vm.triggerShake(5, 3);
                        }
                        addShadow(18);
                    } else {
                        // No enemy in cone -> sleek forward shadow blink!
                        for (int s = 0; s < 14; s++) {
                            if (!stepPlayerMotion(skillDir, 8, inMine)) break;
                        }
                        addShadow(10);
                    }
                    double arrX = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
                    double arrY = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
                    if (vm != null) {
                        vm.spawnHeroEffect("wanderer", "shadow_poof", 4, 2, arrX, arrY, 2, false, inMine);
                    }
                    gp.playSE(8);
                }
                break;
            }
            case FAN_OF_KNIVES: {
                if (skillTicks == 5) {
                    double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
                    double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
                    int tier = getWeaponTierIndex();
                    int count = skillEmpowered ? 7 : 5;
                    double baseAng = dirAngleRad(skillDir);
                    double spread = skillEmpowered ? 0.92 : 0.72;
                    double spd = 11.5;
                    int dmg = Math.max(2, (int) Math.round(baseAtk * 0.88 * eclipseMult * empMult));
                    for (int i = 0; i < count; i++) {
                        double frac = (count == 1) ? 0.0 : (-0.5 + (double) i / (count - 1));
                        double ang = baseAng + frac * spread;
                        daggers.add(new ThrownDagger(
                                px + Math.cos(ang) * 14.0,
                                py + Math.sin(ang) * 14.0,
                                Math.cos(ang) * spd,
                                Math.sin(ang) * spd,
                                tier, dmg, inMine, skillEmpowered));
                        daggersThrownCount++;
                    }
                    addShadow(14);
                    if (vm != null) vm.triggerShake(3, 2);
                    gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);
                }
                break;
            }
            case SMOKE_BOMB: {
                if (skillTicks == 5) {
                    double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
                    double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
                    clouds.add(new SmokeCloud(px, py, inMine, skillEmpowered));
                    double rad = skillEmpowered ? 132.0 : 108.0;
                    int dmg = Math.max(2, (int) Math.round(baseAtk * 0.95 * eclipseMult * empMult));
                    applyAssassinAreaHit(px, py, rad, dmg, null, skillEmpowered ? 110 : 90, false, false, false, false, inMine, "BLIND!");
                    // Apply Stealth AFTER Smoke Bomb's blind burst so the cloud cloaks Wanderer cleanly!
                    stealthTicks = Math.max(stealthTicks, skillEmpowered ? 240 : STEALTH_SMOKE_TICKS);
                    addShadow(14);
                    if (vm != null) {
                        vm.spawnHeroEffect("wanderer", "shadow_poof", 4, 3, px, py, 2, false, inMine);
                        vm.spawnText(px, py - 24, "STEALTH!", new Color(214, 168, 255), true, inMine);
                        vm.triggerShake(4, 3);
                    }
                    gp.playSE(11);
                }
                break;
            }
            case PHANTOM_RUSH: {
                // Lightning dash-through ticks 2..13 -> slices every enemy along path + spawns delayed after-slash!
                if (skillTicks >= 2 && skillTicks <= 13) {
                    if (skillTicks % 3 == 2 && vm != null) {
                        double gx = inMine ? gp.mine.playerX : gp.player.worldx;
                        double gy = inMine ? gp.mine.playerY : gp.player.worldy;
                        vm.spawnGhost(gx, gy, skillDir, 2, HeroSpriteRenderer.CombatPose.DAGGER_LUNGE, inMine);
                    }
                    stepPlayerMotion(skillDir, 14, inMine);
                    double cx = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
                    double cy = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
                    if (skillTicks == 4 || skillTicks == 8 || skillTicks == 12) {
                        if (vm != null) {
                            vm.spawnHeroEffect("wanderer", "rush_ribbon", 4, 2, cx, cy, 2, false, inMine);
                        }
                    }
                    int dmg = (int) Math.round(baseAtk * 1.45 * eclipseMult * empMult);
                    sliceRushTargetsAlongPoint(cx, cy, dmg, inMine);
                }
                if (skillTicks == 13) {
                    addShadow(18);
                    if (vm != null) vm.triggerShake(5, 3);
                    gp.playSE(11);
                }
                break;
            }
            case ECLIPSE_ASSAULT: {
                // Ticks 6, 12, 18: 3-Clone Eclipse Omnislash Barrage across 190px!
                if (skillTicks == 6 || skillTicks == 12 || skillTicks == 18) {
                    double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
                    double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
                    if (skillTicks == 6 && vm != null) {
                        vm.spawnHeroEffect("wanderer", "eclipse_ring", 4, 3, px, py, 2, true, inMine);
                        vm.spawnText(px, py - 30, "ECLIPSE ASSAULT!", new Color(255, 206, 112), true, inMine);
                    }
                    int dmg = (int) Math.round(baseAtk * 1.15 * 1.35);
                    int strikeNum = skillTicks / 6;
                    executeEclipseOmnislashPulse(px, py, 190.0, dmg, strikeNum, inMine);
                    if (vm != null) vm.triggerShake(6, 4);
                    gp.playSE(strikeNum == 3 ? 14 : 11);
                    if (skillTicks == 18 && gp.ui != null) {
                        gp.ui.addMessage("ECLIPSE STATE! +35% Crit & Next Shadow Skill EMPOWERED!", new Color(235, 168, 255));
                    }
                }
                break;
            }
            default:
                break;
        }

        if (skillTicks >= skillTotalTicks) {
            activeSkill = ActiveSkill.NONE;
            skillTicks = 0;
            skillTotalTicks = 0;
            skillEmpowered = false;
            rushHitTargets.clear();
        }
    }

    // =========================================================================
    // PROJECTILES, SMOKE CLOUDS, AFTER-SLASHES & BLEED/POISON DoTs
    // =========================================================================

    private void updateDaggers(boolean mineSpace) {
        Iterator<ThrownDagger> it = daggers.iterator();
        while (it.hasNext()) {
            ThrownDagger d = it.next();
            if (d.mineSpace != mineSpace) continue;
            d.ticks++;
            d.x += d.vx;
            d.y += d.vy;

            if (checkDaggerCollision(d)) {
                d.alive = false;
                it.remove();
            } else if (d.ticks >= d.maxTicks) {
                d.alive = false;
                it.remove();
            }
        }
    }

    private boolean checkDaggerCollision(ThrownDagger d) {
        Rectangle hb = new Rectangle((int) Math.round(d.x) - 16, (int) Math.round(d.y) + 6 - 16, 32, 32);
        CombatVfxManager vm = vfx();

        if (d.mineSpace) {
            if (gp.mine == null || gp.mine.currentFloor == null) return true;
            int col = (int) Math.floor(d.x / 48.0);
            int row = (int) Math.floor(d.y / 48.0);
            if (col <= 0 || col >= MineFloor.COLS - 1 || row <= 0 || row >= MineFloor.ROWS - 1) return true;
            MineFloor.MineRock rk = gp.mine.currentFloor.getRockAt(col, row);
            if (rk != null) {
                if (rk.kind == MineFloor.RockKind.SUPPLY_CRATE) {
                    gp.mine.strikeRock(gp.player, gp.player.currentWeapon, rk);
                }
                return true;
            }
            for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
                if (!en.alive || d.hitTargets.contains(en)) continue;
                Rectangle eBox = new Rectangle((int) en.x + 6, (int) en.y + 6, 36, 36);
                if (hb.intersects(eBox)) {
                    d.hitTargets.add(en);
                    applySingleMineHit(en, d.damage, 0, false, true, false, false, "VENOM!");
                    if (vm != null) {
                        vm.spawnHeroEffect("wanderer", "dagger_hit", 3, 2, en.x + 24, en.y + 24, 2, false, true);
                    }
                    return !d.empowered; // Eclipse-empowered knives pierce!
                }
            }
            return false;
        }

        int col = (int) Math.floor(d.x / gp.PlayerTileSize);
        int row = (int) Math.floor(d.y / gp.PlayerTileSize);
        if (col < 0 || col >= gp.maxWorldCol || row < 0 || row >= gp.maxWorldRow) return true;
        int tileId = gp.tileM.mapTileNum[gp.currentMap][col][row];
        if (tileId >= 0 && tileId < gp.tileM.tile.length && gp.tileM.tile[tileId] != null && gp.tileM.tile[tileId].collision) {
            return true;
        }
        Entity[] monsters = gp.monster[gp.currentMap];
        for (int i = 0; i < monsters.length; i++) {
            Entity m = monsters[i];
            if (m == null || !m.alive || m.dying || d.hitTargets.contains(m)) continue;
            Rectangle mBox = new Rectangle((int) m.worldx + m.solidArea.x, (int) m.worldy + m.solidArea.y,
                    m.solidArea.width, m.solidArea.height);
            if (hb.intersects(mBox)) {
                d.hitTargets.add(m);
                applySingleOverworldHit(i, m, d.damage, skillDir, 0, false, true, false, false, "VENOM!");
                if (vm != null) {
                    vm.spawnHeroEffect("wanderer", "dagger_hit", 3, 2, m.worldx + 24, m.worldy + 24, 2, false, false);
                }
                return !d.empowered;
            }
        }
        return false;
    }

    private void updateClouds(boolean mineSpace) {
        Iterator<SmokeCloud> it = clouds.iterator();
        while (it.hasNext()) {
            SmokeCloud c = it.next();
            if (c.mineSpace != mineSpace) continue;
            c.ticks++;
            if (c.ticks >= c.maxTicks) {
                c.alive = false;
                it.remove();
            }
        }
    }

    private void updateAfterSlashes(boolean mineSpace) {
        Iterator<DelayedAfterSlash> it = afterSlashes.iterator();
        while (it.hasNext()) {
            DelayedAfterSlash a = it.next();
            if (a.mineSpace != mineSpace) continue;
            a.ticks++;
            if (a.ticks >= a.triggerTick) {
                CombatVfxManager vm = vfx();
                if (vm != null) {
                    vm.spawnHeroEffect("wanderer", "rush_detonate", 4, 2, a.x, a.y, a.empowered ? 3 : 2, false, mineSpace);
                    vm.triggerShake(4, 2);
                }
                applyAssassinAreaHit(a.x, a.y, 66.0, a.damage, null, 20, true, false, false, false, mineSpace, "REND!");
                gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);
                a.alive = false;
                it.remove();
            }
        }
    }

    private void updateBleedAndPoisonDoTs(boolean mineSpace) {
        CombatVfxManager vm = vfx();
        int dotDmg = Math.max(2, (int) Math.round(gp.player.getAttack() * 0.28));
        if (mineSpace) {
            if (gp.mine == null || gp.mine.currentFloor == null) return;
            for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
                if (!en.alive) continue;
                if (en.bleedTicks > 0) {
                    en.bleedTicks--;
                    if (en.bleedTicks > 0 && en.bleedTicks % 55 == 0) {
                        int d = gp.mine.damageMineEnemy(en, dotDmg, null, 0);
                        if (d > 0) {
                            bleedTicksDealt++;
                            if (vm != null) vm.spawnText(en.x + 24, en.y + 4, "BLEED -" + d, new Color(255, 92, 112), false, true);
                        }
                    }
                }
                if (en.poisonTicks > 0) {
                    en.poisonTicks--;
                    if (en.poisonTicks > 0 && en.poisonTicks % 55 == 0) {
                        int d = gp.mine.damageMineEnemy(en, dotDmg, null, 0);
                        if (d > 0) {
                            poisonTicksDealt++;
                            if (vm != null) vm.spawnText(en.x + 24, en.y + 10, "VENOM -" + d, new Color(110, 248, 168), false, true);
                        }
                    }
                }
            }
            return;
        }
        Entity[] monsters = gp.monster[gp.currentMap];
        for (int i = 0; i < monsters.length; i++) {
            Entity m = monsters[i];
            if (m == null || !m.alive || m.dying) continue;
            if (m.bleedTicks > 0) {
                m.bleedTicks--;
                if (m.bleedTicks > 0 && m.bleedTicks % 55 == 0) {
                    int d = gp.player.damageMonsterSkill(i, m, dotDmg, null, false, 0);
                    if (d > 0) {
                        bleedTicksDealt++;
                        m.knockbackTicks = 0; // Bleed DoT ticks cleanly in place
                        if (vm != null) vm.spawnText(m.worldx + 24, m.worldy + 4, "BLEED -" + d, new Color(255, 92, 112), false, false);
                    }
                }
            }
            if (m.poisonTicks > 0) {
                m.poisonTicks--;
                if (m.poisonTicks > 0 && m.poisonTicks % 55 == 0) {
                    int d = gp.player.damageMonsterSkill(i, m, dotDmg, null, false, 0);
                    if (d > 0) {
                        poisonTicksDealt++;
                        m.knockbackTicks = 0; // Poison DoT ticks cleanly in place
                        if (vm != null) vm.spawnText(m.worldx + 24, m.worldy + 10, "VENOM -" + d, new Color(110, 248, 168), false, false);
                    }
                }
            }
        }
    }

    private void sliceRushTargetsAlongPoint(double cx, double cy, int dmg, boolean inMine) {
        int afterDmg = Math.max(2, (int) Math.round(dmg * 0.55));
        if (inMine) {
            if (gp.mine == null || gp.mine.currentFloor == null) return;
            for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
                if (!en.alive || rushHitTargets.contains(en)) continue;
                if (Math.hypot((en.x + 24) - cx, (en.y + 24) - cy) <= 58.0) {
                    rushHitTargets.add(en);
                    applySingleMineHit(en, dmg, 18, true, false, false, false, "RUSH!");
                    afterSlashes.add(new DelayedAfterSlash(en.x + 24, en.y + 24, true, skillEmpowered, afterDmg));
                }
            }
            return;
        }
        Entity[] monsters = gp.monster[gp.currentMap];
        for (int i = 0; i < monsters.length; i++) {
            Entity m = monsters[i];
            if (m == null || !m.alive || m.dying || rushHitTargets.contains(m)) continue;
            if (Math.hypot((m.worldx + 24) - cx, (m.worldy + 24) - cy) <= 58.0) {
                rushHitTargets.add(m);
                applySingleOverworldHit(i, m, dmg, skillDir, 18, true, false, false, false, "RUSH!");
                afterSlashes.add(new DelayedAfterSlash(m.worldx + 24, m.worldy + 24, false, skillEmpowered, afterDmg));
            }
        }
    }

    private void executeEclipseOmnislashPulse(double cx, double cy, double rad, int dmg, int strikeNum, boolean inMine) {
        CombatVfxManager vm = vfx();
        if (inMine) {
            if (gp.mine == null || gp.mine.currentFloor == null) return;
            for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
                if (!en.alive) continue;
                if (Math.hypot((en.x + 24) - cx, (en.y + 24) - cy) <= rad) {
                    if (vm != null) {
                        double ox = (strikeNum == 1) ? -22 : (strikeNum == 2 ? 22 : 0);
                        double oy = (strikeNum == 3) ? -20 : 0;
                        vm.spawnGhost(en.x + ox, en.y + oy, strikeNum == 2 ? "left" : "right",
                                strikeNum % 4, HeroSpriteRenderer.CombatPose.DAGGER_CROSS, true);
                        vm.spawnHeroEffect("wanderer", "eclipse_slash", 5, 2, en.x + 24, en.y + 24, 2, false, true);
                    }
                    applySingleMineHit(en, dmg, 24, strikeNum == 1, strikeNum == 2, strikeNum == 1, strikeNum == 3, "ECLIPSE!");
                }
            }
            return;
        }
        Entity[] monsters = gp.monster[gp.currentMap];
        for (int i = 0; i < monsters.length; i++) {
            Entity m = monsters[i];
            if (m == null || !m.alive || m.dying) continue;
            if (Math.hypot((m.worldx + 24) - cx, (m.worldy + 24) - cy) <= rad) {
                if (vm != null) {
                    double ox = (strikeNum == 1) ? -22 : (strikeNum == 2 ? 22 : 0);
                    double oy = (strikeNum == 3) ? -20 : 0;
                    vm.spawnGhost(m.worldx + ox, m.worldy + oy, strikeNum == 2 ? "left" : "right",
                            strikeNum % 4, HeroSpriteRenderer.CombatPose.DAGGER_CROSS, false);
                    vm.spawnHeroEffect("wanderer", "eclipse_slash", 5, 2, m.worldx + 24, m.worldy + 24, 2, false, false);
                }
                applySingleOverworldHit(i, m, dmg, null, 24, strikeNum == 1, strikeNum == 2, strikeNum == 1, strikeNum == 3, "ECLIPSE!");
                m.knockbackTicks = Math.min(m.knockbackTicks, 2); // keep enemies locked inside the clone barrage!
            }
        }
    }

    private int applyAssassinAreaHit(double cx, double cy, double radius, int rawDamage, String forcedDir,
                                     int stunTicks, boolean applyBleed, boolean applyPoison, boolean applyMark,
                                     boolean isBackstab, boolean inMine, String callout) {
        int hits = 0;
        if (inMine) {
            if (gp.mine == null || gp.mine.currentFloor == null) return 0;
            for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
                if (!en.alive) continue;
                if (Math.hypot((en.x + 24) - cx, (en.y + 24) - cy) <= radius) {
                    if (applySingleMineHit(en, rawDamage, stunTicks, applyBleed, applyPoison, applyMark, isBackstab, callout) > 0) {
                        hits++;
                    }
                }
            }
            return hits;
        }
        Entity[] monsters = gp.monster[gp.currentMap];
        for (int i = 0; i < monsters.length; i++) {
            Entity m = monsters[i];
            if (m == null || !m.alive || m.dying) continue;
            double dx = (m.worldx + 24) - cx;
            double dy = (m.worldy + 24) - cy;
            if (Math.hypot(dx, dy) <= radius) {
                String outDir = (forcedDir != null) ? forcedDir
                        : ((Math.abs(dx) >= Math.abs(dy)) ? (dx >= 0 ? "right" : "left") : (dy >= 0 ? "down" : "up"));
                if (applySingleOverworldHit(i, m, rawDamage, outDir, stunTicks, applyBleed, applyPoison, applyMark, isBackstab, callout) > 0) {
                    hits++;
                }
            }
        }
        return hits;
    }

    private int applySingleOverworldHit(int idx, Entity m, int rawDamage, String hitDir, int stunTicks,
                                        boolean applyBleed, boolean applyPoison, boolean applyMark,
                                        boolean isBackstab, String callout) {
        CombatVfxManager vm = vfx();
        boolean ambush = isStealthed();
        boolean marked = m.markTicks > 0;
        int power = rawDamage;
        if (ambush) {
            power = Math.max(rawDamage + 4, (int) Math.round(rawDamage * 1.55));
        } else if (marked) {
            power = Math.max(rawDamage + 2, (int) Math.round(rawDamage * 1.25));
        }
        int dealt = gp.player.damageMonsterSkill(idx, m, power, hitDir, ambush || isBackstab || marked, stunTicks);
        if (dealt > 0) {
            lastDamageDealt = dealt;
            if (ambush) {
                stealthTicks = 0;
                ambushCount++;
                addShadow(15);
                if (vm != null) {
                    vm.spawnHeroEffect("wanderer", "backstab_crit", 4, 2, m.worldx + 24, m.worldy + 24, 2, false, false);
                }
            }
            if (isBackstab) backstabCount++;
            if (applyBleed) m.bleedTicks = Math.max(m.bleedTicks, BLEED_DURATION);
            if (applyPoison) m.poisonTicks = Math.max(m.poisonTicks, POISON_DURATION);
            if (applyMark) m.markTicks = Math.max(m.markTicks, ASSASSIN_MARK_DURATION);

            if (vm != null) {
                String txt = ambush ? ("AMBUSH! -" + dealt)
                        : (isBackstab ? ("BACKSTAB! -" + dealt)
                        : (callout != null ? (callout + " -" + dealt) : ("-" + dealt)));
                Color col = ambush ? new Color(255, 110, 148)
                        : (isBackstab ? new Color(255, 206, 98)
                        : ("VENOM!".equals(callout) ? new Color(110, 248, 168)
                        : ("ECLIPSE!".equals(callout) ? new Color(224, 152, 255) : Color.WHITE)));
                vm.spawnText(m.worldx + 24, m.worldy + 2, txt, col, ambush || isBackstab || callout != null, false);
            }
        }
        return dealt;
    }

    private int applySingleMineHit(MineFloor.MineEnemy en, int rawDamage, int stunTicks,
                                   boolean applyBleed, boolean applyPoison, boolean applyMark,
                                   boolean isBackstab, String callout) {
        CombatVfxManager vm = vfx();
        boolean ambush = isStealthed();
        boolean marked = en.markTicks > 0;
        int power = rawDamage;
        if (ambush) {
            power = Math.max(rawDamage + 4, (int) Math.round(rawDamage * 1.55));
        } else if (marked) {
            power = Math.max(rawDamage + 2, (int) Math.round(rawDamage * 1.25));
        }
        int dealt = gp.mine.damageMineEnemy(en, power, null, stunTicks);
        if (dealt > 0) {
            lastDamageDealt = dealt;
            if (ambush) {
                stealthTicks = 0;
                ambushCount++;
                addShadow(15);
                if (vm != null) {
                    vm.spawnHeroEffect("wanderer", "backstab_crit", 4, 2, en.x + 24, en.y + 24, 2, false, true);
                }
            }
            if (isBackstab) backstabCount++;
            if (applyBleed) en.bleedTicks = Math.max(en.bleedTicks, BLEED_DURATION);
            if (applyPoison) en.poisonTicks = Math.max(en.poisonTicks, POISON_DURATION);
            if (applyMark) en.markTicks = Math.max(en.markTicks, ASSASSIN_MARK_DURATION);

            if (vm != null) {
                String txt = ambush ? ("AMBUSH! -" + dealt)
                        : (isBackstab ? ("BACKSTAB! -" + dealt)
                        : (callout != null ? (callout + " -" + dealt) : ("-" + dealt)));
                Color col = ambush ? new Color(255, 110, 148)
                        : (isBackstab ? new Color(255, 206, 98)
                        : ("VENOM!".equals(callout) ? new Color(110, 248, 168)
                        : ("ECLIPSE!".equals(callout) ? new Color(224, 152, 255) : Color.WHITE)));
                vm.spawnText(en.x + 24, en.y + 2, txt, col, ambush || isBackstab || callout != null, true);
            }
        }
        return dealt;
    }

    // =========================================================================
    // LIVE COMBAT POSE & RENDERING (STRICT INTEGER NEAREST-NEIGHBOR)
    // =========================================================================

    public HeroSpriteRenderer.CombatPose getActiveCombatPose(boolean inMine) {
        if (!isWandererActive()) {
            return HeroSpriteRenderer.CombatPose.IDLE;
        }
        if (riposteFlashTicks > 0) {
            return HeroSpriteRenderer.CombatPose.DAGGER_LUNGE;
        }
        if (veilActive) {
            return HeroSpriteRenderer.CombatPose.DAGGER_VEIL;
        }
        if (activeSkill != ActiveSkill.NONE && skillInMine == inMine) {
            switch (activeSkill) {
                case SHADOWSTEP:
                case PHANTOM_RUSH:
                    return HeroSpriteRenderer.CombatPose.DAGGER_LUNGE;
                case FAN_OF_KNIVES:
                    return HeroSpriteRenderer.CombatPose.DAGGER_CROSS;
                case SMOKE_BOMB:
                    return HeroSpriteRenderer.CombatPose.DAGGER_VEIL;
                case ECLIPSE_ASSAULT:
                    return (skillTicks % 6 < 3) ? HeroSpriteRenderer.CombatPose.DAGGER_CROSS : HeroSpriteRenderer.CombatPose.DAGGER_SPIN;
                default:
                    break;
            }
        }
        boolean swinging = inMine ? (gp.mine != null && gp.mine.swingTicks > 0) : gp.player.attacking;
        if (swinging) {
            switch (comboStep) {
                case 1: return HeroSpriteRenderer.CombatPose.DAGGER_SLASH_L;
                case 2: return HeroSpriteRenderer.CombatPose.DAGGER_SLASH_R;
                case 3: return HeroSpriteRenderer.CombatPose.DAGGER_CROSS;
                case 4: return HeroSpriteRenderer.CombatPose.DAGGER_SPIN;
                default: return HeroSpriteRenderer.CombatPose.DAGGER_SLASH_L;
            }
        }
        return HeroSpriteRenderer.CombatPose.IDLE;
    }

    public void drawOverworldLayer(Graphics2D g2, boolean underEntities) {
        drawLayer(g2, underEntities, false, 0, 0);
    }

    public void drawMineLayer(Graphics2D g2, boolean underEntities, int roomOriginX, int roomOriginY) {
        drawLayer(g2, underEntities, true, roomOriginX, roomOriginY);
    }

    private void drawLayer(Graphics2D g2, boolean underEntities, boolean mineSpace, int originX, int originY) {
        CombatVfxManager vm = vfx();
        if (vm == null) return;

        if (underEntities) {
            // Smoke Bomb shrouds render softly under/around feet first
            for (SmokeCloud c : clouds) {
                if (!c.alive || c.mineSpace != mineSpace) continue;
                int f = 1 + ((c.ticks / 6) % 4);
                BufferedImage img = CombatSpriteBank.loadWandererVfx("smoke_cloud_" + f);
                if (img != null) {
                    float alpha = c.ticks > c.maxTicks - 24 ? Math.max(0.15f, (c.maxTicks - c.ticks) / 24f) : 0.78f;
                    Composite old = g2.getComposite();
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                    CombatSpriteBank.drawCenteredNearest(g2, img, vm.toScreenX(c.x, mineSpace, originX),
                            vm.toScreenY(c.y, mineSpace, originY), c.empowered ? 3 : 2);
                    g2.setComposite(old);
                }
            }
            return;
        }

        // Over-entities: Traveling 7-tier Fan of Knives daggers (rotated cleanly along flight angle)
        for (ThrownDagger d : daggers) {
            if (!d.alive || d.mineSpace != mineSpace) continue;
            int f = 1 + ((d.ticks / 3) % 2);
            String tierId = CombatSpriteBank.wandererTierId(d.tierIdx);
            BufferedImage img = CombatSpriteBank.loadWandererVfx("dagger_" + tierId + "_" + f);
            if (img == null) continue;
            int sx = vm.toScreenX(d.x, mineSpace, originX);
            int sy = vm.toScreenY(d.y, mineSpace, originY);
            Graphics2D rg = (Graphics2D) g2.create();
            rg.translate(sx, sy);
            rg.rotate(d.angleRad);
            CombatSpriteBank.drawCenteredNearest(rg, img, 0, 0, 2);
            rg.dispose();
        }
    }

    // =========================================================================
    // TARGETING, BLINK-BEHIND & SAFE MOTION HELPERS
    // =========================================================================

    private Object findShadowstepTarget(boolean inMine) {
        double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
        double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
        double[] uv = dirUnit(skillDir);
        double bestScore = Double.MAX_VALUE;
        Object best = null;

        if (inMine) {
            if (gp.mine == null || gp.mine.currentFloor == null) return null;
            for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
                if (!en.alive) continue;
                double dx = (en.x + 24) - px;
                double dy = (en.y + 24) - py;
                double dist = Math.hypot(dx, dy);
                if (dist > 250.0) continue;
                double dot = (dx * uv[0] + dy * uv[1]) / Math.max(1.0, dist);
                double score = dist * (dot >= 0.1 ? 0.65 : 1.35);
                if (score < bestScore) { bestScore = score; best = en; }
            }
            return best;
        }
        for (Entity m : gp.monster[gp.currentMap]) {
            if (m == null || !m.alive || m.dying) continue;
            double dx = (m.worldx + 24) - px;
            double dy = (m.worldy + 24) - py;
            double dist = Math.hypot(dx, dy);
            if (dist > 250.0) continue;
            double dot = (dx * uv[0] + dy * uv[1]) / Math.max(1.0, dist);
            double score = dist * (dot >= 0.1 ? 0.65 : 1.35);
            if (score < bestScore) { bestScore = score; best = m; }
        }
        return best;
    }

    private void blinkBehindTarget(double targetX, double targetY, boolean inMine) {
        double px = inMine ? gp.mine.playerX : gp.player.worldx;
        double py = inMine ? gp.mine.playerY : gp.player.worldy;
        double dx = targetX - px;
        double dy = targetY - py;
        double len = Math.hypot(dx, dy);
        double ux = (len > 1.0) ? (dx / len) : dirUnit(skillDir)[0];
        double uy = (len > 1.0) ? (dy / len) : dirUnit(skillDir)[1];

        // Ideal spot: 40px past the target on its far side, facing back toward it!
        double candX = targetX + ux * 40.0;
        double candY = targetY + uy * 40.0;
        String faceBack = (Math.abs(ux) >= Math.abs(uy)) ? (ux >= 0 ? "left" : "right") : (uy >= 0 ? "up" : "down");

        if (inMine) {
            if (canStandMine(candX, candY)) {
                gp.mine.playerX = candX;
                gp.mine.playerY = candY;
                gp.mine.playerDir = faceBack;
                return;
            }
            // Fallback: step right beside target on safe axis
            if (canStandMine(targetX - ux * 36.0, targetY - uy * 36.0)) {
                gp.mine.playerX = targetX - ux * 36.0;
                gp.mine.playerY = targetY - uy * 36.0;
            }
            return;
        }
        if (canStandOverworld(candX, candY)) {
            gp.player.worldx = candX;
            gp.player.worldy = candY;
            gp.player.direction = faceBack;
        } else if (canStandOverworld(targetX - ux * 36.0, targetY - uy * 36.0)) {
            gp.player.worldx = targetX - ux * 36.0;
            gp.player.worldy = targetY - uy * 36.0;
        }
    }

    private boolean canStandMine(double x, double y) {
        if (gp.mine == null || gp.mine.currentFloor == null) return false;
        int c0 = (int) Math.floor((x + 10) / 48.0);
        int c1 = (int) Math.floor((x + 38) / 48.0);
        int r0 = (int) Math.floor((y + 12) / 48.0);
        int r1 = (int) Math.floor((y + 40) / 48.0);
        if (c0 < 1 || c1 >= MineFloor.COLS - 1 || r0 < 1 || r1 >= MineFloor.ROWS - 1) return false;
        for (int r = r0; r <= r1; r++) {
            for (int c = c0; c <= c1; c++) {
                if (gp.mine.currentFloor.getRockAt(c, r) != null) return false;
            }
        }
        return true;
    }

    private boolean canStandOverworld(double x, double y) {
        int c0 = (int) Math.floor((x + gp.player.solidArea.x) / gp.PlayerTileSize);
        int c1 = (int) Math.floor((x + gp.player.solidArea.x + gp.player.solidArea.width) / gp.PlayerTileSize);
        int r0 = (int) Math.floor((y + gp.player.solidArea.y) / gp.PlayerTileSize);
        int r1 = (int) Math.floor((y + gp.player.solidArea.y + gp.player.solidArea.height) / gp.PlayerTileSize);
        if (c0 < 0 || c1 >= gp.maxWorldCol || r0 < 0 || r1 >= gp.maxWorldRow) return false;
        for (int r = r0; r <= r1; r++) {
            for (int c = c0; c <= c1; c++) {
                int tid = gp.tileM.mapTileNum[gp.currentMap][c][r];
                if (tid >= 0 && tid < gp.tileM.tile.length && gp.tileM.tile[tid] != null && gp.tileM.tile[tid].collision) {
                    return false;
                }
            }
        }
        return true;
    }

    private int findMonsterIndex(Entity target) {
        Entity[] monsters = gp.monster[gp.currentMap];
        for (int i = 0; i < monsters.length; i++) {
            if (monsters[i] == target) return i;
        }
        return -1;
    }

    private boolean stepPlayerMotion(String dir, int pixels, boolean inMine) {
        if (inMine) {
            if (gp.mine == null || gp.mine.currentFloor == null) return false;
            double[] uv = dirUnit(dir);
            double nx = gp.mine.playerX + uv[0] * pixels;
            double ny = gp.mine.playerY + uv[1] * pixels;
            if (!canStandMine(nx, ny)) return false;
            gp.mine.playerX = nx;
            gp.mine.playerY = ny;
            return true;
        }
        String savedDir = gp.player.direction;
        int savedSpeed = gp.player.speed;
        gp.player.direction = dir;
        gp.player.speed = pixels;
        gp.player.collision = false;
        gp.checker.checkTile(gp.player);
        gp.checker.checKoBJECT(gp.player, false);
        boolean moved = false;
        if (!gp.player.collision) {
            switch (dir) {
                case "up": gp.player.worldy -= pixels; break;
                case "down": gp.player.worldy += pixels; break;
                case "left": gp.player.worldx -= pixels; break;
                case "right": gp.player.worldx += pixels; break;
                default: break;
            }
            moved = true;
        }
        gp.player.direction = savedDir;
        gp.player.speed = savedSpeed;
        return moved;
    }

    private static double[] dirUnit(String dir) {
        switch (CombatSpriteBank.normalizeDir(dir)) {
            case "up": return new double[]{0, -1};
            case "left": return new double[]{-1, 0};
            case "right": return new double[]{1, 0};
            default: return new double[]{0, 1};
        }
    }

    private static double dirAngleRad(String dir) {
        switch (CombatSpriteBank.normalizeDir(dir)) {
            case "up": return -Math.PI / 2.0;
            case "left": return Math.PI;
            case "right": return 0.0;
            default: return Math.PI / 2.0;
        }
    }
}
