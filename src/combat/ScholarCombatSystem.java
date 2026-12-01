package combat;

import entity.Entity;
import entity.HeroClass;
import entity.HeroSpriteRenderer;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import mining.MineFloor;
import monster.Green_Slime;
import my2dgame.Gamepanel;

/**
 * Full real-time Scholar (Elemental Archmage) combat engine:
 *  - Deliberate, explosive 3-Cast Arcane Cadence:
 *      Cast 1: Arcane Splash Orb (slow weighty orb -> 48px AoE burst)
 *      Cast 2: Twin Homing Orbs (curved homing orbs -> twin 42px AoE splashes)
 *      Cast 3: Starburst Nova Orb (huge 80px celestial detonation + stagger + Arcane Resonance)
 *  - Arcane Barrier (hold [H], -70% dmg) & timed Mana Reflect (first 12 ticks: 0 dmg, 100px Counter Pulse + stun + +28 Mana)
 *  - Mana Gauge (0..100) + Astral Convergence ([Y] or [R] with Wand): +35% Spell Power, +25% Splash Radius & Overcharges next skill
 *  - 4 Elemental Archmage Skills:
 *      [U] Arcane Blink (i-frame phase teleport + delayed explosive departure rune)
 *      [I] Frost Nova (360° ice spike burst + 105-tick Freeze -> Shatter +35% crit synergy!)
 *      [O] Ember Meteor (delayed sky comet + huge volcanic explosion + scorching burn crater)
 *      [P] Chain Lightning (crisp pixel lightning jumping across up to 4/6 foes + shock stun)
 *  - Full parity across Overworld (playState) and Mines (mineState)
 */
public class ScholarCombatSystem {
    public enum ActiveSkill {
        NONE,
        ARCANE_BLINK,
        FROST_NOVA,
        EMBER_METEOR,
        CHAIN_LIGHTNING,
        ASTRAL_CONVERGENCE
    }

    public enum BarrierOutcome {
        NONE,
        WARDED,
        REFLECTED
    }

    // Cooldowns in 60 Hz ticks
    public static final int CD_ARCANE_BLINK = 240;    // 4.0s
    public static final int CD_FROST_NOVA = 330;      // 5.5s
    public static final int CD_EMBER_METEOR = 420;    // 7.0s
    public static final int CD_CHAIN_LIGHTNING = 480; // 8.0s

    // Arcane Barrier / Reflect / Mana / Astral Aura constants
    public static final int REFLECT_WINDOW_TICKS = 12;
    public static final int BARRIER_RELEASE_COOLDOWN = 10;
    public static final int MAX_MANA = 100;
    public static final int ASTRAL_AURA_DURATION = 600; // 10s
    public static final int RESONANCE_DURATION = 300;   // 5s
    public static final int COMBO_CHAIN_WINDOW = 48;

    // Deliberate, weighty, explosive 3-cast cadence (60 Hz)
    public static final int C1_WINDUP = 8,  C1_TOTAL = 22, C1_COOLDOWN = 4;
    public static final int C2_WINDUP = 9,  C2_TOTAL = 24, C2_COOLDOWN = 5;
    public static final int C3_WINDUP = 12, C3_TOTAL = 32, C3_COOLDOWN = 9;

    public static final class ArcaneOrb {
        public double x;
        public double y;
        public double vx;
        public double vy;
        public final double speed;
        public final String dir;
        public final int tierIdx;
        public final boolean homing;
        public final boolean starburst;
        public final int splashRadius;
        public final int damage;
        public final int stunTicks;
        public final boolean appliesResonance;
        public final boolean mineSpace;
        public int ticks = 0;
        public final int maxTicks;
        public boolean alive = true;

        public ArcaneOrb(double x, double y, double vx, double vy, double speed, String dir,
                         int tierIdx, boolean homing, boolean starburst, int splashRadius,
                         int damage, int stunTicks, boolean appliesResonance, int maxTicks, boolean mineSpace) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.speed = speed;
            this.dir = CombatSpriteBank.normalizeDir(dir);
            this.tierIdx = tierIdx;
            this.homing = homing;
            this.starburst = starburst;
            this.splashRadius = splashRadius;
            this.damage = Math.max(2, damage);
            this.stunTicks = stunTicks;
            this.appliesResonance = appliesResonance;
            this.maxTicks = maxTicks;
            this.mineSpace = mineSpace;
        }
    }

    public static final class BlinkRune {
        public final double x;
        public final double y;
        public final boolean mineSpace;
        public final boolean overcharged;
        public final int damage;
        public int ticks = 0;
        public final int detonateTick = 10;
        public boolean alive = true;

        public BlinkRune(double x, double y, boolean mineSpace, boolean overcharged, int damage) {
            this.x = x;
            this.y = y;
            this.mineSpace = mineSpace;
            this.overcharged = overcharged;
            this.damage = Math.max(2, damage);
        }
    }

    public static final class MeteorStrike {
        public final double x;
        public final double y;
        public final boolean mineSpace;
        public final boolean overcharged;
        public final int damage;
        public final int burnDamage;
        public int ticks = 0;
        public final int impactTick = 16;
        public boolean alive = true;

        public MeteorStrike(double x, double y, boolean mineSpace, boolean overcharged, int damage, int burnDamage) {
            this.x = x;
            this.y = y;
            this.mineSpace = mineSpace;
            this.overcharged = overcharged;
            this.damage = Math.max(3, damage);
            this.burnDamage = Math.max(1, burnDamage);
        }
    }

    public static final class EmberCrater {
        public final double x;
        public final double y;
        public final boolean mineSpace;
        public final boolean overcharged;
        public final int burnDamage;
        public int ticks = 0;
        public final int maxTicks = 110;
        public boolean alive = true;

        public EmberCrater(double x, double y, boolean mineSpace, boolean overcharged, int burnDamage) {
            this.x = x;
            this.y = y;
            this.mineSpace = mineSpace;
            this.overcharged = overcharged;
            this.burnDamage = Math.max(1, burnDamage);
        }
    }

    public static final class LightningArc {
        public final double x1, y1, x2, y2;
        public final boolean mineSpace;
        public final boolean overcharged;
        public int ticks = 0;
        public final int maxTicks = 12;

        public LightningArc(double x1, double y1, double x2, double y2, boolean mineSpace, boolean overcharged) {
            this.x1 = x1;
            this.y1 = y1;
            this.x2 = x2;
            this.y2 = y2;
            this.mineSpace = mineSpace;
            this.overcharged = overcharged;
        }
    }

    private final Gamepanel gp;

    public final List<ArcaneOrb> orbs = new ArrayList<>();
    public final List<BlinkRune> runes = new ArrayList<>();
    public final List<MeteorStrike> meteors = new ArrayList<>();
    public final List<EmberCrater> craters = new ArrayList<>();
    public final List<LightningArc> arcs = new ArrayList<>();

    // 3-Cast Arcane Cadence state
    public int comboStep = 0; // 1, 2, or 3
    public int comboWindowTicks = 0;
    public boolean castFiredThisSwing = false;

    // Arcane Barrier & Mana Reflect ([H] hold)
    public boolean barrierHeld = false;
    public boolean barrierActive = false;
    public int barrierTicks = 0;
    public int barrierCooldown = 0;
    public int reflectFlashTicks = 0;

    // Mana & Astral Convergence Aura state
    public int mana = 0;
    public int astralAuraTicks = 0;
    public boolean nextSkillOvercharged = false;

    // Active Skill state
    public ActiveSkill activeSkill = ActiveSkill.NONE;
    public int skillTicks = 0;
    public int skillTotalTicks = 0;
    public boolean skillOvercharged = false;
    public boolean skillInMine = false;
    public String skillDir = "down";

    // Skill cooldowns
    public int cdArcaneBlink = 0;
    public int cdFrostNova = 0;
    public int cdEmberMeteor = 0;
    public int cdChainLightning = 0;

    // Telemetry for tests & UI
    public int orbsCastCount = 0;
    public int explosionsCount = 0;
    public int reflectCount = 0;
    public int wardCount = 0;
    public int shatterCount = 0;
    public int resonanceCritCount = 0;
    public int lightningChainsCount = 0;
    public int lastSpellDamage = 0;

    public ScholarCombatSystem(Gamepanel gp) {
        this.gp = gp;
    }

    public CombatVfxManager vfx() {
        return gp.fighterCombat != null ? gp.fighterCombat.vfx : null;
    }

    public void reset() {
        orbs.clear();
        runes.clear();
        meteors.clear();
        craters.clear();
        arcs.clear();
        comboStep = 0;
        comboWindowTicks = 0;
        castFiredThisSwing = false;
        barrierHeld = false;
        barrierActive = false;
        barrierTicks = 0;
        barrierCooldown = 0;
        reflectFlashTicks = 0;
        mana = 0;
        astralAuraTicks = 0;
        nextSkillOvercharged = false;
        activeSkill = ActiveSkill.NONE;
        skillTicks = 0;
        skillTotalTicks = 0;
        skillOvercharged = false;
        cdArcaneBlink = 0;
        cdFrostNova = 0;
        cdEmberMeteor = 0;
        cdChainLightning = 0;
        orbsCastCount = 0;
        explosionsCount = 0;
        reflectCount = 0;
        wardCount = 0;
        shatterCount = 0;
        resonanceCritCount = 0;
        lightningChainsCount = 0;
        lastSpellDamage = 0;
    }

    public void clearMineSpace() {
        orbs.removeIf(o -> o.mineSpace);
        runes.removeIf(r -> r.mineSpace);
        meteors.removeIf(m -> m.mineSpace);
        craters.removeIf(c -> c.mineSpace);
        arcs.removeIf(a -> a.mineSpace);
        barrierActive = false;
        barrierTicks = 0;
        if (activeSkill != ActiveSkill.NONE) {
            activeSkill = ActiveSkill.NONE;
            skillTicks = 0;
            skillTotalTicks = 0;
            skillOvercharged = false;
        }
    }

    public boolean isScholarActive() {
        return gp.player != null && gp.player.heroClass == HeroClass.SCHOLAR;
    }

    public boolean isBusyInSkill() {
        return activeSkill != ActiveSkill.NONE;
    }

    public boolean isBarrierActive() {
        return barrierActive && isScholarActive();
    }

    public boolean isReflectWindowActive() {
        return barrierActive && barrierTicks >= 1 && barrierTicks <= REFLECT_WINDOW_TICKS && isScholarActive();
    }

    public boolean isAstralAuraActive() {
        return astralAuraTicks > 0;
    }

    public boolean isBlinkInvincible() {
        return isScholarActive() && activeSkill == ActiveSkill.ARCANE_BLINK && skillTicks >= 1 && skillTicks <= 12;
    }

    public int getWeaponTierIndex() {
        return CombatSpriteBank.resolveScholarWeaponTierIndex(gp.player != null ? gp.player.currentWeapon : null);
    }

    public void addMana(int amount) {
        if (amount <= 0 || !isScholarActive()) return;
        int prev = mana;
        mana = Math.min(MAX_MANA, mana + amount);
        if (prev < MAX_MANA && mana == MAX_MANA && gp.ui != null) {
            gp.ui.addMessage("MANA FULL! Press [Y] or [R] for Astral Convergence!", new Color(214, 152, 255));
        }
    }

    // =========================================================================
    // EXPLOSIVE 3-CAST ARCANE CADENCE (Slow, Weighty, Booming Splashes!)
    // =========================================================================

    public int beginWandCast(boolean inMine) {
        if (!isScholarActive()) {
            comboStep = 1;
            castFiredThisSwing = false;
            return 1;
        }
        if (comboWindowTicks > 0 && comboStep >= 1 && comboStep < 3) {
            comboStep++;
        } else {
            comboStep = 1;
        }
        comboWindowTicks = 0;
        castFiredThisSwing = false;
        barrierActive = false;
        barrierTicks = 0;
        return comboStep;
    }

    public int currentCastWindup() {
        if (!isScholarActive()) return entity.Player.SWING_WINDUP_TICKS;
        return (comboStep == 3) ? C3_WINDUP : (comboStep == 2 ? C2_WINDUP : C1_WINDUP);
    }

    public int currentCastTotal() {
        if (!isScholarActive()) return entity.Player.SWING_TOTAL_TICKS;
        return (comboStep == 3) ? C3_TOTAL : (comboStep == 2 ? C2_TOTAL : C1_TOTAL);
    }

    public int currentCastCooldown() {
        if (!isScholarActive()) return entity.Player.SWING_COOLDOWN_TICKS;
        return (comboStep == 3) ? C3_COOLDOWN : (comboStep == 2 ? C2_COOLDOWN : C1_COOLDOWN);
    }

    public void onWandCastFinished() {
        if (comboStep >= 1 && comboStep < 3) {
            comboWindowTicks = COMBO_CHAIN_WINDOW;
        } else {
            comboStep = 0;
            comboWindowTicks = 0;
        }
    }

    /** Launches the slow, explosive arcane orb(s) for the current cast step. */
    public void triggerWandCastProjectile(String dir, boolean inMine) {
        if (castFiredThisSwing || !isScholarActive()) return;
        castFiredThisSwing = true;

        int tier = getWeaponTierIndex();
        String tierId = CombatSpriteBank.scholarTierId(tier);
        String d = CombatSpriteBank.normalizeDir(dir);
        double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
        double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
        double[] uv = dirUnit(d);
        double mx = px + uv[0] * 18.0;
        double my = py + uv[1] * 18.0;

        double auraMult = isAstralAuraActive() ? 1.35 : 1.0;
        double radMult = isAstralAuraActive() ? 1.25 : 1.0;
        int baseAtk = Math.max(2, gp.player.getAttack());

        CombatVfxManager vm = vfx();
        if (vm != null) {
            vm.spawnHeroEffect("scholar", "cast_flash_" + tierId, 3, 2, mx, my, 2, false, inMine);
        }

        if (comboStep == 3) {
            // Cast 3: Heavy Starburst Splash Orb (slower dramatic travel -> HUGE 92px explosion + Resonance!)
            double spd = 7.0;
            int dmg = (int) Math.round(baseAtk * 1.55 * auraMult);
            int splash = (int) Math.round(92 * radMult);
            orbs.add(new ArcaneOrb(mx, my, uv[0] * spd, uv[1] * spd, spd, d, tier,
                    false, true, splash, dmg, 26, true, 36, inMine));
            orbsCastCount++;
            addMana(20);
            if (vm != null) vm.triggerShake(4, 2);
        } else if (comboStep == 2) {
            // Cast 2: Twin Homing Splash Orbs (fan slightly outward then curve onto target!)
            double spd = 8.4;
            int dmg = Math.max(2, (int) Math.round(baseAtk * 0.72 * auraMult));
            int splash = (int) Math.round(52 * radMult);
            double baseAng = dirAngleRad(d);
            double[] offs = {-0.26, 0.26};
            for (double off : offs) {
                double rad = baseAng + off;
                orbs.add(new ArcaneOrb(mx, my, Math.cos(rad) * spd, Math.sin(rad) * spd, spd, d, tier,
                        true, false, splash, dmg, 0, false, 36, inMine));
                orbsCastCount++;
            }
            addMana(14);
        } else {
            // Cast 1: Weighty Explosive Arcane Orb (62px splash on impact!)
            double spd = 8.0;
            int dmg = Math.max(2, (int) Math.round(baseAtk * 1.05 * auraMult));
            int splash = (int) Math.round(62 * radMult);
            orbs.add(new ArcaneOrb(mx, my, uv[0] * spd, uv[1] * spd, spd, d, tier,
                    false, false, splash, dmg, 0, false, 34, inMine));
            orbsCastCount++;
            addMana(12);
        }
        gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);
    }

    // =========================================================================
    // ARCANE BARRIER & TIMED MANA REFLECT ([H] Hold)
    // =========================================================================

    public void setBarrierHeld(boolean held) {
        if (!isScholarActive()) {
            barrierHeld = false;
            barrierActive = false;
            return;
        }
        if (held && !barrierHeld) {
            if (!isBusyInSkill() && !gp.player.dodging && barrierCooldown == 0) {
                gp.player.attacking = false;
                gp.player.attackOffsetX = 0;
                gp.player.attackOffsetY = 0;
                barrierActive = true;
                barrierTicks = 0;
                gp.playSE(8);
            }
        } else if (!held && barrierActive) {
            barrierActive = false;
            barrierTicks = 0;
            barrierCooldown = BARRIER_RELEASE_COOLDOWN;
        }
        barrierHeld = held;
    }

    /** Evaluates incoming damage against Scholar's Arcane Barrier / timed Mana Reflect. */
    public BarrierOutcome evaluateIncomingHit(Object attacker, int rawDamage, String knockDir, boolean inMine) {
        if (!isScholarActive() || !barrierActive) {
            return BarrierOutcome.NONE;
        }
        double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
        double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
        CombatVfxManager vm = vfx();

        if (isReflectWindowActive()) {
            reflectCount++;
            reflectFlashTicks = 14;
            barrierActive = false;
            barrierTicks = 0;
            addMana(28);
            if (vm != null) {
                vm.spawnHeroEffect("scholar", "reflect_pulse", 4, 3, px, py, 2, false, inMine);
                vm.spawnText(px, py - 24, "REFLECT!", new Color(138, 245, 255), true, inMine);
                vm.triggerShake(6, 4);
                vm.reflectFlashOverlayTicks = 5;
            }
            gp.playSE(14);
            if (gp.ui != null) {
                gp.ui.addMessage("MANA REFLECT! Counter Pulse (+28 Mana)", new Color(138, 245, 255));
            }
            // Counter Resonance Pulse damages, knocks back, stuns & marks nearby foes!
            double auraMult = isAstralAuraActive() ? 1.35 : 1.0;
            int pulseDmg = Math.max(3, (int) Math.round(gp.player.getAttack() * 1.15 * auraMult));
            applyRadialSpellDamage(px, py, 102.0, pulseDmg, 60, 0, true, false, inMine, "PULSE!");

            if (attacker instanceof Green_Slime) {
                Green_Slime slime = (Green_Slime) attacker;
                slime.combatState = Green_Slime.CombatState.RECOVERY;
                slime.stateTicks = 0;
                slime.attacking = false;
                slime.stunTicks = Math.max(slime.stunTicks, 60);
            }
            return BarrierOutcome.REFLECTED;
        }

        // Standard Arcane Barrier: mitigates 70% damage, grants +12 Mana
        wardCount++;
        addMana(12);
        int reduced = Math.max(1, (int) Math.ceil(rawDamage * 0.30)
                - (gp.player.currentShield != null ? gp.player.currentShield.defenseValue / 3 : 0));
        if (rawDamage <= 2 && gp.player.currentShield != null && gp.player.currentShield.defenseValue >= 4) {
            reduced = 0;
        }
        if (reduced > 0) {
            gp.player.life = Math.max(0, gp.player.life - reduced);
        }
        gp.player.invincible = true;
        gp.player.invinciblecount = 18;
        if (!inMine && knockDir != null) {
            gp.player.applyKnockback(knockDir, 2, 4);
        }
        if (vm != null) {
            String tierId = CombatSpriteBank.scholarTierId(getWeaponTierIndex());
            vm.spawnHeroEffect("scholar", "cast_flash_" + tierId, 3, 2, px, py, 2, false, inMine);
            vm.spawnText(px, py - 20, reduced == 0 ? "WARDED!" : "WARD -" + reduced, new Color(188, 218, 255), false, inMine);
            vm.triggerShake(3, 2);
        }
        gp.playSE(11);
        return BarrierOutcome.WARDED;
    }

    // =========================================================================
    // ACTIVE ELEMENTAL ARCHMAGE SKILLS (U, I, O, P, Y/R)
    // =========================================================================

    public boolean triggerSkill(ActiveSkill skill, boolean inMine) {
        if (!isScholarActive() || skill == null || skill == ActiveSkill.NONE) return false;
        if (isBusyInSkill() || gp.player.dodging) return false;
        if (inMine && (gp.mine == null || gp.mine.currentFloor == null || gp.mine.elevatorMenuOpen)) return false;

        switch (skill) {
            case ARCANE_BLINK:
                if (cdArcaneBlink > 0) return false;
                cdArcaneBlink = CD_ARCANE_BLINK;
                skillTotalTicks = 16;
                break;
            case FROST_NOVA:
                if (cdFrostNova > 0) return false;
                cdFrostNova = CD_FROST_NOVA;
                skillTotalTicks = 24;
                break;
            case EMBER_METEOR:
                if (cdEmberMeteor > 0) return false;
                cdEmberMeteor = CD_EMBER_METEOR;
                skillTotalTicks = 26;
                break;
            case CHAIN_LIGHTNING:
                if (cdChainLightning > 0) return false;
                cdChainLightning = CD_CHAIN_LIGHTNING;
                skillTotalTicks = 26;
                break;
            case ASTRAL_CONVERGENCE:
                if (mana < MAX_MANA) {
                    if (gp.ui != null) {
                        gp.ui.addMessage("Astral Convergence needs 100 Mana (" + mana + "/100)!", new Color(214, 152, 255));
                    }
                    return false;
                }
                mana = 0;
                astralAuraTicks = ASTRAL_AURA_DURATION;
                nextSkillOvercharged = true;
                skillTotalTicks = 22;
                break;
            default:
                return false;
        }

        gp.player.attacking = false;
        gp.player.attackOffsetX = 0;
        gp.player.attackOffsetY = 0;
        barrierActive = false;
        barrierTicks = 0;

        activeSkill = skill;
        skillTicks = 0;
        skillInMine = inMine;
        skillDir = CombatSpriteBank.normalizeDir(inMine ? gp.mine.playerDir : gp.player.direction);

        if (skill != ActiveSkill.ASTRAL_CONVERGENCE && nextSkillOvercharged) {
            skillOvercharged = true;
            nextSkillOvercharged = false;
            CombatVfxManager vm = vfx();
            if (vm != null) {
                double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
                double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 12.0;
                vm.spawnText(px, py - 18, "OVERCHARGE!", new Color(224, 162, 255), true, inMine);
            }
        } else {
            skillOvercharged = false;
        }

        gp.playSE(skill == ActiveSkill.ASTRAL_CONVERGENCE ? Sounclass.Sounds.SFX_FANFARE : Sounclass.Sounds.SFX_HIT_SWING);
        return true;
    }

    public void update(boolean inMine) {
        if (comboWindowTicks > 0) {
            comboWindowTicks--;
            if (comboWindowTicks == 0 && !gp.player.attacking) {
                comboStep = 0;
            }
        }
        if (cdArcaneBlink > 0) cdArcaneBlink--;
        if (cdFrostNova > 0) cdFrostNova--;
        if (cdEmberMeteor > 0) cdEmberMeteor--;
        if (cdChainLightning > 0) cdChainLightning--;
        if (barrierCooldown > 0) barrierCooldown--;
        if (reflectFlashTicks > 0) reflectFlashTicks--;
        if (astralAuraTicks > 0) {
            astralAuraTicks--;
            if (astralAuraTicks > 0 && astralAuraTicks % 30 == 0) {
                addMana(1); // subtle passive Archmage mana flow
            }
            if (astralAuraTicks == 0) {
                nextSkillOvercharged = false;
                if (gp.ui != null) {
                    gp.ui.addMessage("Astral Convergence faded.", Color.WHITE);
                }
            }
        }
        if (barrierActive) {
            barrierTicks++;
            if (!barrierHeld && barrierTicks > REFLECT_WINDOW_TICKS) {
                barrierActive = false;
                barrierTicks = 0;
                barrierCooldown = BARRIER_RELEASE_COOLDOWN;
            }
        }

        if (activeSkill != ActiveSkill.NONE && skillInMine == inMine) {
            stepActiveSkill(inMine);
        }

        updateOrbs(inMine);
        updateRunes(inMine);
        updateMeteors(inMine);
        updateCraters(inMine);
        updateArcs(inMine);
    }

    private void stepActiveSkill(boolean inMine) {
        skillTicks++;
        double auraMult = isAstralAuraActive() ? 1.35 : 1.0;
        double overMult = skillOvercharged ? 1.40 : 1.0;
        int baseAtk = Math.max(2, gp.player.getAttack());
        CombatVfxManager vm = vfx();

        switch (activeSkill) {
            case ARCANE_BLINK: {
                if (skillTicks == 3) {
                    double depX = (inMine ? gp.mine.playerX : gp.player.worldx);
                    double depY = (inMine ? gp.mine.playerY : gp.player.worldy);
                    int runeDmg = (int) Math.round(baseAtk * 1.15 * auraMult * overMult);
                    runes.add(new BlinkRune(depX + 24.0, depY + 24.0, inMine, skillOvercharged, runeDmg));
                    if (vm != null) {
                        vm.spawnGhost(depX, depY, skillDir, 1, HeroSpriteRenderer.CombatPose.WAND_CHANNEL, inMine);
                    }
                    // Safe phase-teleport up to 112px in facing direction (stepped for crisp collision safety)
                    for (int step = 0; step < 14; step++) {
                        if (!stepPlayerMotion(skillDir, 8, inMine)) break;
                    }
                    double arrX = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
                    double arrY = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
                    if (vm != null) {
                        vm.spawnHeroEffect("scholar", "cast_flash_" + CombatSpriteBank.scholarTierId(getWeaponTierIndex()),
                                3, 2, arrX, arrY, 2, false, inMine);
                    }
                    addMana(12);
                    gp.playSE(8);
                }
                break;
            }
            case FROST_NOVA: {
                // Ticks 1..8 skyward wand raise -> tick 9 crystalline 360° Frost Nova + FREEZE!
                if (skillTicks == 9) {
                    double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
                    double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
                    double rad = skillOvercharged ? 124.0 : 98.0;
                    int freeze = skillOvercharged ? 130 : 105;
                    int dmg = (int) Math.round(baseAtk * 1.35 * auraMult * overMult);
                    if (vm != null) {
                        vm.spawnHeroEffect("scholar", "frost_nova", 5, 3, px, py, skillOvercharged ? 3 : 2, false, inMine);
                        vm.triggerShake(6, skillOvercharged ? 5 : 3);
                    }
                    int hits = applyRadialSpellDamage(px, py, rad, dmg, freeze, freeze, false, false, inMine, "FROZEN!");
                    if (hits > 0) addMana(14);
                    gp.playSE(11);
                }
                break;
            }
            case EMBER_METEOR: {
                // Ticks 1..10 skyward summon -> tick 10 locks blazing meteor strike zone!
                if (skillTicks == 10) {
                    double[] target = resolveForwardTarget(inMine, skillDir, 116.0);
                    int dmg = (int) Math.round(baseAtk * 1.95 * auraMult * overMult);
                    int burnDmg = Math.max(2, (int) Math.round(baseAtk * 0.40 * auraMult * overMult));
                    meteors.add(new MeteorStrike(target[0], target[1], inMine, skillOvercharged, dmg, burnDmg));
                    if (vm != null) {
                        double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
                        double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 8.0;
                        vm.spawnHeroEffect("scholar", "cast_flash_s6_ember", 3, 2, px, py, 2, false, inMine);
                    }
                    addMana(14);
                    gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);
                }
                break;
            }
            case CHAIN_LIGHTNING: {
                // Ticks 1..9 channel -> tick 10 instant multi-jump Chain Lightning!
                if (skillTicks == 10) {
                    int dmg = (int) Math.round(baseAtk * 1.50 * auraMult * overMult);
                    int maxTargets = skillOvercharged ? 6 : 4;
                    int chains = executeChainLightning(inMine, dmg, maxTargets, skillOvercharged);
                    if (chains > 0) addMana(16);
                    if (vm != null) vm.triggerShake(5, skillOvercharged ? 4 : 3);
                    gp.playSE(14);
                }
                break;
            }
            case ASTRAL_CONVERGENCE: {
                if (skillTicks == 8) {
                    double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
                    double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
                    int dmg = (int) Math.round(baseAtk * 1.25 * 1.35);
                    if (vm != null) {
                        vm.spawnHeroEffect("scholar", "astral_ring", 4, 4, px, py, 2, true, inMine);
                        vm.spawnText(px, py - 28, "ASTRAL CONVERGENCE!", new Color(224, 168, 255), true, inMine);
                        vm.triggerShake(7, 4);
                    }
                    applyRadialSpellDamage(px, py, 180.0, dmg, 30, 0, true, false, inMine, "ASTRAL!");
                    if (gp.ui != null) {
                        gp.ui.addMessage("ASTRAL CONVERGENCE! +35% Spell Power, +25% Blast & Next Skill OVERCHARGED!",
                                new Color(224, 168, 255));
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
            skillOvercharged = false;
        }
    }

    // =========================================================================
    // EXPLOSIVE ORBS, BLINK RUNES, METEORS, CRATERS & CHAIN LIGHTNING
    // =========================================================================

    private void updateOrbs(boolean mineSpace) {
        Iterator<ArcaneOrb> it = orbs.iterator();
        while (it.hasNext()) {
            ArcaneOrb o = it.next();
            if (o.mineSpace != mineSpace) continue;
            o.ticks++;

            if (o.homing) {
                steerOrbHoming(o);
            }
            o.x += o.vx;
            o.y += o.vy;

            boolean hitSomething = checkOrbImpact(o);
            if (hitSomething || !o.alive || o.ticks >= o.maxTicks) {
                detonateOrb(o);
                o.alive = false;
                it.remove();
            }
        }
    }

    private void steerOrbHoming(ArcaneOrb o) {
        double bestX = Double.NaN, bestY = Double.NaN, bestDist = 280.0;
        if (o.mineSpace) {
            if (gp.mine != null && gp.mine.currentFloor != null) {
                for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
                    if (!en.alive) continue;
                    double d = Math.hypot((en.x + 24) - o.x, (en.y + 24) - o.y);
                    if (d < bestDist) { bestDist = d; bestX = en.x + 24; bestY = en.y + 24; }
                }
            }
        } else {
            for (Entity m : gp.monster[gp.currentMap]) {
                if (m == null || !m.alive || m.dying) continue;
                double d = Math.hypot((m.worldx + 24) - o.x, (m.worldy + 28) - o.y);
                if (d < bestDist) { bestDist = d; bestX = m.worldx + 24; bestY = m.worldy + 28; }
            }
        }
        if (Double.isNaN(bestX)) return;
        double dx = bestX - o.x, dy = bestY - o.y;
        double len = Math.hypot(dx, dy);
        if (len < 1.0) return;
        double tx = (dx / len) * o.speed;
        double ty = (dy / len) * o.speed;
        // Smooth magical homing blend
        o.vx = o.vx * 0.80 + tx * 0.20;
        o.vy = o.vy * 0.80 + ty * 0.20;
        double nlen = Math.hypot(o.vx, o.vy);
        if (nlen > 0.01) {
            o.vx = (o.vx / nlen) * o.speed;
            o.vy = (o.vy / nlen) * o.speed;
        }
    }

    private boolean checkOrbImpact(ArcaneOrb o) {
        int hitHalf = o.starburst ? 22 : 18;
        Rectangle hb = new Rectangle((int) Math.round(o.x) - hitHalf, (int) Math.round(o.y) + 6 - hitHalf, hitHalf * 2, hitHalf * 2);

        if (o.mineSpace) {
            if (gp.mine == null || gp.mine.currentFloor == null) return true;
            int col = (int) Math.floor(o.x / 48.0);
            int row = (int) Math.floor(o.y / 48.0);
            if (col <= 0 || col >= MineFloor.COLS - 1 || row <= 0 || row >= MineFloor.ROWS - 1) return true;
            MineFloor.MineRock rk = gp.mine.currentFloor.getRockAt(col, row);
            if (rk != null) {
                if (rk.kind == MineFloor.RockKind.SUPPLY_CRATE) {
                    gp.mine.strikeRock(gp.player, gp.player.currentWeapon, rk);
                }
                return true;
            }
            for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
                if (!en.alive) continue;
                Rectangle eBox = new Rectangle((int) en.x + 6, (int) en.y + 6, 36, 36);
                if (hb.intersects(eBox)) {
                    o.x = (o.x + en.x + 24.0) * 0.5;
                    o.y = (o.y + en.y + 24.0) * 0.5;
                    return true;
                }
            }
            return false;
        }

        int col = (int) Math.floor(o.x / gp.PlayerTileSize);
        int row = (int) Math.floor(o.y / gp.PlayerTileSize);
        if (col < 0 || col >= gp.maxWorldCol || row < 0 || row >= gp.maxWorldRow) return true;
        int tileId = gp.tileM.mapTileNum[gp.currentMap][col][row];
        if (tileId >= 0 && tileId < gp.tileM.tile.length && gp.tileM.tile[tileId] != null && gp.tileM.tile[tileId].collision) {
            return true;
        }
        for (Entity m : gp.monster[gp.currentMap]) {
            if (m == null || !m.alive || m.dying) continue;
            Rectangle mBox = new Rectangle((int) m.worldx + m.solidArea.x, (int) m.worldy + m.solidArea.y,
                    m.solidArea.width, m.solidArea.height);
            if (hb.intersects(mBox)) {
                o.x = (o.x + m.worldx + 24.0) * 0.5;
                o.y = (o.y + m.worldy + 24.0) * 0.5;
                return true;
            }
        }
        return false;
    }

    private void detonateOrb(ArcaneOrb o) {
        explosionsCount++;
        String tierId = CombatSpriteBank.scholarTierId(o.tierIdx);
        CombatVfxManager vm = vfx();
        if (vm != null) {
            if (o.starburst) {
                vm.spawnHeroEffect("scholar", "starburst_" + tierId, 5, 3, o.x, o.y, isAstralAuraActive() ? 3 : 2, false, o.mineSpace);
                vm.triggerShake(5, 4);
            } else {
                vm.spawnHeroEffect("scholar", "orb_burst_" + tierId, 4, 2, o.x, o.y, isAstralAuraActive() ? 3 : 2, false, o.mineSpace);
                vm.triggerShake(3, 2);
            }
        }
        gp.playSE(o.starburst ? Sounclass.Sounds.SFX_IMPACT : Sounclass.Sounds.SFX_HIT_SWING);
        applyRadialSpellDamage(o.x, o.y, o.splashRadius, o.damage, o.stunTicks, 0,
                o.appliesResonance, true, o.mineSpace, o.starburst ? "STARBURST!" : null);
    }

    private void updateRunes(boolean mineSpace) {
        Iterator<BlinkRune> it = runes.iterator();
        while (it.hasNext()) {
            BlinkRune r = it.next();
            if (r.mineSpace != mineSpace) continue;
            r.ticks++;
            if (r.ticks >= r.detonateTick) {
                CombatVfxManager vm = vfx();
                if (vm != null) {
                    vm.spawnHeroEffect("scholar", "blink_burst", 4, 3, r.x, r.y, r.overcharged ? 3 : 2, false, mineSpace);
                    vm.triggerShake(4, r.overcharged ? 3 : 2);
                }
                applyRadialSpellDamage(r.x, r.y, r.overcharged ? 94.0 : 72.0, r.damage,
                        r.overcharged ? 30 : 0, 0, r.overcharged, true, mineSpace, "BLINK!");
                gp.playSE(11);
                r.alive = false;
                it.remove();
            }
        }
    }

    private void updateMeteors(boolean mineSpace) {
        Iterator<MeteorStrike> it = meteors.iterator();
        while (it.hasNext()) {
            MeteorStrike m = it.next();
            if (m.mineSpace != mineSpace) continue;
            m.ticks++;
            if (m.ticks >= m.impactTick) {
                explosionsCount++;
                CombatVfxManager vm = vfx();
                if (vm != null) {
                    vm.spawnHeroEffect("scholar", "meteor_boom", 5, 3, m.x, m.y, m.overcharged ? 3 : 2, false, mineSpace);
                    vm.triggerShake(8, m.overcharged ? 6 : 4);
                }
                int hits = applyRadialSpellDamage(m.x, m.y, m.overcharged ? 116.0 : 92.0,
                        m.damage, 45, 0, false, true, mineSpace, "METEOR!");
                // Overhead meteor slams foes down into its scorching crater instead of punting them out!
                if (!mineSpace) {
                    double capR = m.overcharged ? 116.0 : 92.0;
                    for (Entity mon : gp.monster[gp.currentMap]) {
                        if (mon != null && mon.alive && !mon.dying
                                && Math.hypot((mon.worldx + 24) - m.x, (mon.worldy + 24) - m.y) <= capR) {
                            mon.knockbackTicks = Math.min(mon.knockbackTicks, 2);
                        }
                    }
                }
                if (hits > 0) addMana(10);
                craters.add(new EmberCrater(m.x, m.y, mineSpace, m.overcharged, m.burnDamage));
                gp.playSE(11);
                m.alive = false;
                it.remove();
            }
        }
    }

    private void updateCraters(boolean mineSpace) {
        Iterator<EmberCrater> it = craters.iterator();
        while (it.hasNext()) {
            EmberCrater c = it.next();
            if (c.mineSpace != mineSpace) continue;
            c.ticks++;
            if (c.ticks == 28 || c.ticks == 64 || c.ticks == 100) {
                applyRadialSpellDamage(c.x, c.y, c.overcharged ? 110.0 : 88.0,
                        c.burnDamage, 0, 0, false, true, mineSpace, "BURN");
            }
            if (c.ticks >= c.maxTicks) {
                c.alive = false;
                it.remove();
            }
        }
    }

    private void updateArcs(boolean mineSpace) {
        Iterator<LightningArc> it = arcs.iterator();
        while (it.hasNext()) {
            LightningArc a = it.next();
            if (a.mineSpace != mineSpace) continue;
            a.ticks++;
            if (a.ticks >= a.maxTicks) it.remove();
        }
    }

    private int executeChainLightning(boolean inMine, int dmg, int maxTargets, boolean overcharged) {
        double[] uv = dirUnit(skillDir);
        double curX = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0 + uv[0] * 18.0;
        double curY = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0 + uv[1] * 10.0;
        CombatVfxManager vm = vfx();
        HashSet<Object> visited = new HashSet<>();
        int chains = 0;

        if (inMine) {
            if (gp.mine == null || gp.mine.currentFloor == null) return 0;
            MineFloor.MineEnemy lastHit = null;
            for (int step = 0; step < maxTargets; step++) {
                MineFloor.MineEnemy best = null;
                double bestD = (step == 0) ? 260.0 : 210.0;
                for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
                    if (!en.alive || visited.contains(en)) continue;
                    double d = Math.hypot((en.x + 24) - curX, (en.y + 24) - curY);
                    if (d <= bestD) { bestD = d; best = en; }
                }
                if (best == null) break;
                visited.add(best);
                lastHit = best;
                chains++;
                lightningChainsCount++;
                double tx = best.x + 24.0, ty = best.y + 24.0;
                arcs.add(new LightningArc(curX, curY, tx, ty, true, overcharged));
                if (vm != null) {
                    vm.spawnHeroEffect("scholar", "lightning_hit", 4, 3, tx, ty, 2, false, true);
                }
                applySingleMineSpellHit(best, dmg, 35, 0, false, true, "ZAP!");
                curX = tx; curY = ty;
            }
            if (chains == 1 && lastHit != null && lastHit.alive) {
                // Single-target double overload bolt!
                applySingleMineSpellHit(lastHit, (int) Math.round(dmg * 0.45), 20, 0, false, true, "OVERLOAD!");
            }
            return chains;
        }

        Entity[] monsters = gp.monster[gp.currentMap];
        int lastIdx = -1;
        Entity lastEnt = null;
        for (int step = 0; step < maxTargets; step++) {
            int bestIdx = -1;
            Entity best = null;
            double bestD = (step == 0) ? 260.0 : 210.0;
            for (int i = 0; i < monsters.length; i++) {
                Entity m = monsters[i];
                if (m == null || !m.alive || m.dying || visited.contains(m)) continue;
                double d = Math.hypot((m.worldx + 24) - curX, (m.worldy + 24) - curY);
                if (d <= bestD) { bestD = d; best = m; bestIdx = i; }
            }
            if (best == null) break;
            visited.add(best);
            lastIdx = bestIdx;
            lastEnt = best;
            chains++;
            lightningChainsCount++;
            double tx = best.worldx + 24.0, ty = best.worldy + 24.0;
            arcs.add(new LightningArc(curX, curY, tx, ty, false, overcharged));
            if (vm != null) {
                vm.spawnHeroEffect("scholar", "lightning_hit", 4, 3, tx, ty, 2, false, false);
            }
            applySingleOverworldSpellHit(bestIdx, best, dmg, 35, 0, false, true, "ZAP!");
            curX = tx; curY = ty;
        }
        if (chains == 1 && lastEnt != null && lastEnt.alive && !lastEnt.dying) {
            applySingleOverworldSpellHit(lastIdx, lastEnt, (int) Math.round(dmg * 0.45), 20, 0, false, true, "OVERLOAD!");
        }
        return chains;
    }

    private int applyRadialSpellDamage(double cx, double cy, double radius, int rawDamage,
                                       int stunTicks, int freezeTicks, boolean applyResonance,
                                       boolean canTriggerShatter, boolean inMine, String callout) {
        int hits = 0;
        if (inMine) {
            if (gp.mine == null || gp.mine.currentFloor == null) return 0;
            for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
                if (!en.alive) continue;
                if (Math.hypot((en.x + 24) - cx, (en.y + 24) - cy) <= radius) {
                    if (applySingleMineSpellHit(en, rawDamage, stunTicks, freezeTicks, applyResonance, canTriggerShatter, callout) > 0) {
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
                String outDir = (Math.abs(dx) >= Math.abs(dy))
                        ? (dx >= 0 ? "right" : "left")
                        : (dy >= 0 ? "down" : "up");
                if (applySingleOverworldSpellHit(i, m, rawDamage, outDir, stunTicks, freezeTicks, applyResonance, canTriggerShatter, callout) > 0) {
                    hits++;
                }
            }
        }
        return hits;
    }

    private int applySingleOverworldSpellHit(int idx, Entity m, int rawDamage, int stunTicks,
                                             int freezeTicks, boolean applyResonance,
                                             boolean canTriggerShatter, String callout) {
        return applySingleOverworldSpellHit(idx, m, rawDamage, null, stunTicks, freezeTicks, applyResonance, canTriggerShatter, callout);
    }

    private int applySingleOverworldSpellHit(int idx, Entity m, int rawDamage, String hitDir, int stunTicks,
                                             int freezeTicks, boolean applyResonance,
                                             boolean canTriggerShatter, String callout) {
        CombatVfxManager vm = vfx();
        boolean shattered = canTriggerShatter && m.freezeTicks > 0;
        boolean resonated = !shattered && m.resonanceTicks > 0;
        int power = rawDamage;
        if (shattered) {
            power = Math.max(rawDamage + 3, (int) Math.round(rawDamage * 1.35));
        } else if (resonated) {
            power = Math.max(rawDamage + 2, (int) Math.round(rawDamage * 1.25));
        }
        int effStun = shattered ? Math.max(stunTicks, 20) : stunTicks;
        int dealt = gp.player.damageMonsterSkill(idx, m, power, hitDir, shattered || resonated, effStun);
        if (dealt > 0) {
            lastSpellDamage = dealt;
            if (shattered) {
                m.freezeTicks = 0;
                shatterCount++;
                addMana(8);
                if (vm != null) vm.spawnHeroEffect("scholar", "shatter_burst", 4, 3, m.worldx + 24, m.worldy + 24, 2, false, false);
            } else if (resonated) {
                resonanceCritCount++;
                addMana(6);
            }
            if (freezeTicks > 0 && m.type != m.type_boss) {
                m.freezeTicks = Math.max(m.freezeTicks, freezeTicks);
            }
            if (applyResonance) {
                m.resonanceTicks = Math.max(m.resonanceTicks, RESONANCE_DURATION);
            }
            if (vm != null) {
                String txt = shattered ? ("SHATTER! -" + dealt)
                        : (resonated ? ("RESONATE! -" + dealt)
                        : (callout != null ? (callout + " -" + dealt) : ("-" + dealt)));
                Color col = shattered ? new Color(138, 245, 255)
                        : (resonated ? new Color(224, 168, 255)
                        : ("METEOR!".equals(callout) ? new Color(255, 186, 86) : Color.WHITE));
                vm.spawnText(m.worldx + 24, m.worldy + 2, txt, col, shattered || resonated || callout != null, false);
            }
        }
        return dealt;
    }

    private int applySingleMineSpellHit(MineFloor.MineEnemy en, int rawDamage, int stunTicks,
                                        int freezeTicks, boolean applyResonance,
                                        boolean canTriggerShatter, String callout) {
        CombatVfxManager vm = vfx();
        boolean shattered = canTriggerShatter && en.freezeTicks > 0;
        boolean resonated = !shattered && en.resonanceTicks > 0;
        int power = rawDamage;
        if (shattered) {
            power = Math.max(rawDamage + 3, (int) Math.round(rawDamage * 1.35));
            en.freezeTicks = 0;
            shatterCount++;
            addMana(8);
            if (vm != null) vm.spawnHeroEffect("scholar", "shatter_burst", 4, 3, en.x + 24, en.y + 24, 2, false, true);
        } else if (resonated) {
            power = Math.max(rawDamage + 2, (int) Math.round(rawDamage * 1.25));
            resonanceCritCount++;
            addMana(6);
        }
        int effStun = shattered ? Math.max(stunTicks, 20) : stunTicks;
        int dealt = gp.mine.damageMineEnemy(en, power, null, effStun);
        if (dealt > 0) {
            lastSpellDamage = dealt;
            if (freezeTicks > 0) {
                en.freezeTicks = Math.max(en.freezeTicks, freezeTicks);
            }
            if (applyResonance) {
                en.resonanceTicks = Math.max(en.resonanceTicks, RESONANCE_DURATION);
            }
            if (vm != null) {
                String txt = shattered ? ("SHATTER! -" + dealt)
                        : (resonated ? ("RESONATE! -" + dealt)
                        : (callout != null ? (callout + " -" + dealt) : ("-" + dealt)));
                Color col = shattered ? new Color(138, 245, 255)
                        : (resonated ? new Color(224, 168, 255)
                        : ("METEOR!".equals(callout) ? new Color(255, 186, 86) : Color.WHITE));
                vm.spawnText(en.x + 24, en.y + 2, txt, col, shattered || resonated || callout != null, true);
            }
        }
        return dealt;
    }

    // =========================================================================
    // LIVE COMBAT POSE & RENDERING (STRICT INTEGER NEAREST-NEIGHBOR)
    // =========================================================================

    public HeroSpriteRenderer.CombatPose getActiveCombatPose(boolean inMine) {
        if (!isScholarActive()) {
            return HeroSpriteRenderer.CombatPose.IDLE;
        }
        if (reflectFlashTicks > 0) {
            return HeroSpriteRenderer.CombatPose.PARRY;
        }
        if (barrierActive) {
            return HeroSpriteRenderer.CombatPose.WAND_WARD;
        }
        if (activeSkill != ActiveSkill.NONE && skillInMine == inMine) {
            switch (activeSkill) {
                case ARCANE_BLINK:
                    return (skillTicks <= 10) ? HeroSpriteRenderer.CombatPose.WAND_CHANNEL : HeroSpriteRenderer.CombatPose.IDLE;
                case FROST_NOVA:
                    return (skillTicks <= 8) ? HeroSpriteRenderer.CombatPose.WAND_SKY : HeroSpriteRenderer.CombatPose.WAND_RELEASE;
                case EMBER_METEOR:
                    return (skillTicks <= 14) ? HeroSpriteRenderer.CombatPose.WAND_SKY : HeroSpriteRenderer.CombatPose.WAND_RELEASE;
                case CHAIN_LIGHTNING:
                    return (skillTicks <= 9) ? HeroSpriteRenderer.CombatPose.WAND_CHANNEL : HeroSpriteRenderer.CombatPose.WAND_RELEASE;
                case ASTRAL_CONVERGENCE:
                    return (skillTicks <= 16) ? HeroSpriteRenderer.CombatPose.WAND_SKY : HeroSpriteRenderer.CombatPose.IDLE;
                default:
                    break;
            }
        }

        boolean casting = inMine ? (gp.mine != null && gp.mine.swingTicks > 0) : gp.player.attacking;
        if (casting) {
            int tick = inMine ? (gp.mine.swingTotalTicks - gp.mine.swingTicks + 1) : gp.player.spriteCounter;
            int windup = currentCastWindup();
            if (tick <= windup) {
                return (comboStep == 3) ? HeroSpriteRenderer.CombatPose.WAND_SKY : HeroSpriteRenderer.CombatPose.WAND_CHANNEL;
            }
            return HeroSpriteRenderer.CombatPose.WAND_RELEASE;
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
            // 1. Armed Blink Departure Runes
            for (BlinkRune r : runes) {
                if (!r.alive || r.mineSpace != mineSpace) continue;
                int f = 1 + Math.min(2, r.ticks / 3);
                BufferedImage img = CombatSpriteBank.loadScholarVfx("blink_rune_" + f);
                if (img != null) {
                    CombatSpriteBank.drawCenteredNearest(g2, img, vm.toScreenX(r.x, mineSpace, originX),
                            vm.toScreenY(r.y, mineSpace, originY), r.overcharged ? 3 : 2);
                }
            }
            // 2. Ember Meteor Ground Warning Sigils
            for (MeteorStrike m : meteors) {
                if (!m.alive || m.mineSpace != mineSpace) continue;
                int f = 1 + ((m.ticks / 4) % 4);
                BufferedImage img = CombatSpriteBank.loadScholarVfx("meteor_sigil_" + f);
                if (img != null) {
                    CombatSpriteBank.drawCenteredNearest(g2, img, vm.toScreenX(m.x, mineSpace, originX),
                            vm.toScreenY(m.y, mineSpace, originY), m.overcharged ? 3 : 2);
                }
            }
            // 3. Scorching Ember Ground Craters
            for (EmberCrater c : craters) {
                if (!c.alive || c.mineSpace != mineSpace) continue;
                int f = 1 + ((c.ticks / 8) % 3);
                BufferedImage img = CombatSpriteBank.loadScholarVfx("ember_crater_" + f);
                if (img != null) {
                    CombatSpriteBank.drawCenteredNearest(g2, img, vm.toScreenX(c.x, mineSpace, originX),
                            vm.toScreenY(c.y, mineSpace, originY), c.overcharged ? 3 : 2);
                }
            }
            return;
        }

        // Over-entity pass:
        // 1. Flying Arcane & Starburst Orbs
        for (ArcaneOrb o : orbs) {
            if (!o.alive || o.mineSpace != mineSpace) continue;
            int f = 1 + ((o.ticks / 3) % 3);
            String prefix = (o.starburst ? "starorb_" : "orb_") + CombatSpriteBank.scholarTierId(o.tierIdx) + "_" + f;
            BufferedImage img = CombatSpriteBank.loadScholarVfx(prefix);
            if (img != null) {
                CombatSpriteBank.drawCenteredNearest(g2, img, vm.toScreenX(o.x, mineSpace, originX),
                        vm.toScreenY(o.y, mineSpace, originY), 2);
            }
        }
        // 2. Falling Blazing Ember Meteors streaking diagonally down from upper-left!
        for (MeteorStrike m : meteors) {
            if (!m.alive || m.mineSpace != mineSpace) continue;
            double progress = Math.min(1.0, m.ticks / (double) m.impactTick);
            double mx = m.x - (1.0 - progress) * 140.0;
            double my = m.y - (1.0 - progress) * 180.0;
            int f = 1 + ((m.ticks / 3) % 3);
            BufferedImage img = CombatSpriteBank.loadScholarVfx("meteor_rock_" + f);
            if (img != null) {
                CombatSpriteBank.drawCenteredNearest(g2, img, vm.toScreenX(mx, mineSpace, originX),
                        vm.toScreenY(my, mineSpace, originY), m.overcharged ? 3 : 2);
            }
        }
        // 3. Crisp Integer Pixel-Stepped Chain Lightning Bolts (zero blurry AA strokes!)
        for (LightningArc a : arcs) {
            if (a.mineSpace != mineSpace) continue;
            int sx1 = vm.toScreenX(a.x1, mineSpace, originX);
            int sy1 = vm.toScreenY(a.y1, mineSpace, originY);
            int sx2 = vm.toScreenX(a.x2, mineSpace, originX);
            int sy2 = vm.toScreenY(a.y2, mineSpace, originY);
            drawPixelLightningArc(g2, sx1, sy1, sx2, sy2, a.ticks, a.overcharged);
        }
    }

    /** Renders a crisp integer 2px pixel-grid jagged lightning arc between two points (zero distortion). */
    private static void drawPixelLightningArc(Graphics2D g2, int x1, int y1, int x2, int y2, int seed, boolean over) {
        int segs = 6;
        int[] xs = new int[segs + 1];
        int[] ys = new int[segs + 1];
        xs[0] = x1; ys[0] = y1;
        xs[segs] = x2; ys[segs] = y2;
        double dx = x2 - x1, dy = y2 - y1;
        double len = Math.max(1.0, Math.hypot(dx, dy));
        double px = -dy / len, py = dx / len;
        for (int i = 1; i < segs; i++) {
            double t = i / (double) segs;
            int jag = (((i + seed) % 2 == 0) ? 1 : -1) * (over ? 14 : 10);
            xs[i] = ((int) Math.round(x1 + dx * t + px * jag)) & ~1;
            ys[i] = ((int) Math.round(y1 + dy * t + py * jag)) & ~1;
        }
        Color outer = over ? new Color(252, 224, 114) : new Color(168, 92, 255);
        Color mid = new Color(128, 242, 255);
        Color core = Color.WHITE;
        for (int i = 0; i < segs; i++) {
            drawPixelLine(g2, xs[i], ys[i], xs[i + 1], ys[i + 1], 6, outer);
            drawPixelLine(g2, xs[i], ys[i], xs[i + 1], ys[i + 1], 4, mid);
            drawPixelLine(g2, xs[i], ys[i], xs[i + 1], ys[i + 1], 2, core);
        }
    }

    private static void drawPixelLine(Graphics2D g2, int x0, int y0, int x1, int y1, int blk, Color col) {
        g2.setColor(col);
        int steps = Math.max(1, Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)) / 2);
        int half = blk / 2;
        for (int i = 0; i <= steps; i++) {
            int x = ((int) Math.round(x0 + (x1 - x0) * (i / (double) steps))) & ~1;
            int y = ((int) Math.round(y0 + (y1 - y0) * (i / (double) steps))) & ~1;
            g2.fillRect(x - half, y - half, blk, blk);
        }
    }

    // =========================================================================
    // INTERNAL TARGETING & COLLISION HELPERS
    // =========================================================================

    private double[] resolveForwardTarget(boolean inMine, String dir, double defaultDist) {
        double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
        double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
        double[] uv = dirUnit(dir);
        double bestX = px + uv[0] * defaultDist;
        double bestY = py + uv[1] * defaultDist;
        double bestDist = 250.0;

        if (inMine && gp.mine != null && gp.mine.currentFloor != null) {
            for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
                if (!en.alive) continue;
                double ex = en.x + 24.0, ey = en.y + 24.0;
                double d = Math.hypot(ex - px, ey - py);
                double dot = ((ex - px) * uv[0] + (ey - py) * uv[1]);
                if (dot > 12.0 && d < bestDist) { bestDist = d; bestX = ex; bestY = ey; }
            }
            bestX = Math.max(72.0, Math.min((MineFloor.COLS - 1) * 48.0 - 24.0, bestX));
            bestY = Math.max(72.0, Math.min((MineFloor.ROWS - 1) * 48.0 - 24.0, bestY));
            return new double[]{bestX, bestY};
        }
        for (Entity m : gp.monster[gp.currentMap]) {
            if (m == null || !m.alive || m.dying) continue;
            double mx = m.worldx + 24.0, my = m.worldy + 24.0;
            double d = Math.hypot(mx - px, my - py);
            double dot = ((mx - px) * uv[0] + (my - py) * uv[1]);
            if (dot > 12.0 && d < bestDist) { bestDist = d; bestX = mx; bestY = my; }
        }
        return new double[]{bestX, bestY};
    }

    private boolean stepPlayerMotion(String dir, int px, boolean inMine) {
        if (inMine) {
            double nx = gp.mine.playerX + ("left".equals(dir) ? -px : ("right".equals(dir) ? px : 0));
            double ny = gp.mine.playerY + ("up".equals(dir) ? -px : ("down".equals(dir) ? px : 0));
            if (!gp.mine.wouldCollide(nx, ny)) {
                gp.mine.playerX = nx;
                gp.mine.playerY = ny;
                return true;
            }
            return false;
        }
        String savedDir = gp.player.direction;
        int savedSpd = gp.player.speed;
        gp.player.direction = dir;
        gp.player.speed = px;
        gp.player.collision = false;
        gp.checker.checkTile(gp.player);
        gp.checker.checKoBJECT(gp.player, false);
        boolean moved = false;
        if (!gp.player.collision) {
            switch (dir) {
                case "up": gp.player.worldy -= px; moved = true; break;
                case "down": gp.player.worldy += px; moved = true; break;
                case "left": gp.player.worldx -= px; moved = true; break;
                case "right": gp.player.worldx += px; moved = true; break;
                default: break;
            }
        }
        gp.player.direction = savedDir;
        gp.player.speed = savedSpd;
        return moved;
    }

    private static double[] dirUnit(String dir) {
        switch (CombatSpriteBank.normalizeDir(dir)) {
            case "up": return new double[]{0, -1};
            case "down": return new double[]{0, 1};
            case "left": return new double[]{-1, 0};
            default: return new double[]{1, 0};
        }
    }

    private static double dirAngleRad(String dir) {
        switch (CombatSpriteBank.normalizeDir(dir)) {
            case "up": return -Math.PI / 2.0;
            case "down": return Math.PI / 2.0;
            case "left": return Math.PI;
            default: return 0.0;
        }
    }
}
