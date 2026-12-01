package combat;

import entity.Entity;
import entity.HeroClass;
import entity.HeroSpriteRenderer;
import java.awt.Color;
import java.awt.Rectangle;
import java.util.HashSet;
import mining.MineFloor;
import monster.Green_Slime;
import my2dgame.Gamepanel;

/**
 * Full real-time Fighter combat engine:
 *  - Heavy, deliberate 3-hit melee combo (Forehand Cleave -> Backhand Sweep -> Overhead Crusher)
 *  - Shield Guard (hold [H], -70% dmg) & timed Perfect Parry (first 12 ticks, 0 dmg, stagger, +28 Fury)
 *  - Fury Gauge (0..100) + Battle Cry / Sovereign Aura ([Y] or [R] with blade) that Overcharges next skill
 *  - 4 Active Skills: [U] Dash Cleave, [I] Crescent Wave, [O] Whirlwind Spin, [P] Earthshatter Slam
 *  - Seamless parity across both Overworld (playState) and Mines (mineState)
 */
public class FighterCombatSystem {
    public enum ActiveSkill {
        NONE,
        DASH_CLEAVE,
        CRESCENT_WAVE,
        WHIRLWIND,
        EARTHSHATTER,
        BATTLE_CRY
    }

    public enum GuardOutcome {
        NONE,
        BLOCKED,
        PARRIED
    }

    // Cooldowns in 60 Hz ticks
    public static final int CD_DASH_CLEAVE = 270;    // 4.5s
    public static final int CD_CRESCENT_WAVE = 330;  // 5.5s
    public static final int CD_WHIRLWIND = 450;      // 7.5s
    public static final int CD_EARTHSHATTER = 570;   // 9.5s

    // Guard / Parry / Fury / Sovereign Aura constants
    public static final int PARRY_WINDOW_TICKS = 12; // 200ms crisp parry window
    public static final int GUARD_RELEASE_COOLDOWN = 8;
    public static final int MAX_FURY = 100;
    public static final int SOVEREIGN_AURA_DURATION = 600; // 10 seconds
    public static final int COMBO_CHAIN_WINDOW = 36; // 0.6s after swing finishes to chain

    // Heavy 3-hit combo frame counts (Combo 1 fits cleanly inside 25 ticks for CombatReplayTest compatibility!)
    public static final int C1_WINDUP = 8,  C1_ACTIVE_END = 14, C1_TOTAL = 22, C1_COOLDOWN = 3;
    public static final int C2_WINDUP = 9,  C2_ACTIVE_END = 16, C2_TOTAL = 26, C2_COOLDOWN = 4;
    public static final int C3_WINDUP = 12, C3_ACTIVE_END = 20, C3_TOTAL = 34, C3_COOLDOWN = 8;

    private final Gamepanel gp;
    public final CombatVfxManager vfx;

    // 3-Hit Combo state
    public int comboStep = 0; // 1, 2, or 3 during/after swing
    public int comboWindowTicks = 0;
    public boolean swingVfxSpawned = false;

    // Guard & Parry state
    public boolean guardHeld = false;
    public boolean guarding = false;
    public int guardTicks = 0;
    public int guardCooldown = 0;
    public int parryFlashTicks = 0;

    // Fury & Battle Cry / Sovereign Aura state
    public int fury = 0;
    public int sovereignAuraTicks = 0;
    public boolean nextSkillOvercharged = false;

    // Active skill execution state
    public ActiveSkill activeSkill = ActiveSkill.NONE;
    public int skillTicks = 0;
    public int skillTotalTicks = 0;
    public boolean skillOvercharged = false;
    public boolean skillInMine = false;
    public String skillDir = "down";
    private final HashSet<Object> skillHitTargets = new HashSet<>();
    private final HashSet<Object> skillHitTargetsPulse2 = new HashSet<>();

    // Skill cooldowns (ticks remaining)
    public int cdDashCleave = 0;
    public int cdCrescentWave = 0;
    public int cdWhirlwind = 0;
    public int cdEarthshatter = 0;

    // Telemetry for tests & UI
    public int lastSkillHitCount = 0;
    public int lastSkillDamage = 0;
    public int parryCount = 0;
    public int blockCount = 0;

    public FighterCombatSystem(Gamepanel gp) {
        this.gp = gp;
        this.vfx = new CombatVfxManager(gp);
    }

    public void reset() {
        comboStep = 0;
        comboWindowTicks = 0;
        swingVfxSpawned = false;
        guardHeld = false;
        guarding = false;
        guardTicks = 0;
        guardCooldown = 0;
        parryFlashTicks = 0;
        fury = 0;
        sovereignAuraTicks = 0;
        nextSkillOvercharged = false;
        activeSkill = ActiveSkill.NONE;
        skillTicks = 0;
        skillTotalTicks = 0;
        skillOvercharged = false;
        skillHitTargets.clear();
        skillHitTargetsPulse2.clear();
        cdDashCleave = 0;
        cdCrescentWave = 0;
        cdWhirlwind = 0;
        cdEarthshatter = 0;
        lastSkillHitCount = 0;
        lastSkillDamage = 0;
        parryCount = 0;
        blockCount = 0;
        vfx.clearAll();
    }

    public boolean isFighterActive() {
        return gp.player != null && gp.player.heroClass == HeroClass.FIGHTER;
    }

    public boolean isBusyInSkill() {
        return activeSkill != ActiveSkill.NONE;
    }

    public boolean isGuarding() {
        return guarding && isFighterActive();
    }

    public boolean isParryWindowActive() {
        return guarding && guardTicks >= 1 && guardTicks <= PARRY_WINDOW_TICKS && isFighterActive();
    }

    public boolean isSovereignAuraActive() {
        return sovereignAuraTicks > 0;
    }

    public int getWeaponTierIndex() {
        return CombatSpriteBank.resolveWeaponTierIndex(gp.player != null ? gp.player.currentWeapon : null);
    }

    public void addFury(int amount) {
        if (amount <= 0 || !isFighterActive()) return;
        int prev = fury;
        fury = Math.min(MAX_FURY, fury + amount);
        if (prev < MAX_FURY && fury == MAX_FURY && gp.ui != null) {
            gp.ui.addMessage("FURY FULL! Press [Y] or [R] for Battle Cry!", new Color(255, 224, 96));
        }
    }

    /** Called by Player.startAttack() when starting a melee Fighter blade swing. */
    public int beginHeavyComboStep(boolean inMine) {
        if (!isFighterActive()) {
            comboStep = 1;
            swingVfxSpawned = false;
            return 1;
        }
        if (comboWindowTicks > 0 && comboStep >= 1 && comboStep < 3) {
            comboStep++;
        } else {
            comboStep = 1;
        }
        comboWindowTicks = 0;
        swingVfxSpawned = false;
        // Boot dust scuff on coiled windup (weighty ground contact!)
        double px = inMine ? gp.mine.playerX + 24 : gp.player.worldx + 24;
        double py = inMine ? gp.mine.playerY + 42 : gp.player.worldy + 42;
        vfx.spawnEffect("dash_dust", 3, 3, px, py, 2, true, inMine);
        return comboStep;
    }

    public int currentSwingWindup() {
        if (!isFighterActive()) return entity.Player.SWING_WINDUP_TICKS;
        if (comboStep == 2) return C2_WINDUP;
        if (comboStep == 3) return C3_WINDUP;
        return C1_WINDUP;
    }

    public int currentSwingActiveEnd() {
        if (!isFighterActive()) return entity.Player.SWING_ACTIVE_END_TICKS;
        if (comboStep == 2) return C2_ACTIVE_END;
        if (comboStep == 3) return C3_ACTIVE_END;
        return C1_ACTIVE_END;
    }

    public int currentSwingTotal() {
        if (!isFighterActive()) return entity.Player.SWING_TOTAL_TICKS;
        if (comboStep == 2) return C2_TOTAL;
        if (comboStep == 3) return C3_TOTAL;
        return C1_TOTAL;
    }

    public int currentSwingCooldown() {
        if (!isFighterActive()) return entity.Player.SWING_COOLDOWN_TICKS;
        if (comboStep == 2) return C2_COOLDOWN;
        if (comboStep == 3) return C3_COOLDOWN;
        return C1_COOLDOWN;
    }

    public double currentComboDamageMultiplier() {
        if (!isFighterActive()) return 1.0;
        double mult = (comboStep == 3) ? 1.45 : (comboStep == 2 ? 1.15 : 1.0);
        if (sovereignAuraTicks > 0) mult *= 1.35;
        return mult;
    }

    public void onComboSwingFinished() {
        if (comboStep >= 1 && comboStep < 3) {
            comboWindowTicks = COMBO_CHAIN_WINDOW;
        } else {
            comboStep = 0;
            comboWindowTicks = 0;
        }
    }

    /** Spawns the gear-evolving heavy slash VFX on the active swing beat. */
    public void triggerComboSlashVfx(String dir, boolean inMine) {
        if (swingVfxSpawned || !isFighterActive()) return;
        swingVfxSpawned = true;
        int tier = getWeaponTierIndex();
        String tierId = CombatSpriteBank.tierId(tier);
        String d = CombatSpriteBank.normalizeDir(dir);
        int offX = 0, offY = 0;
        int reach = (comboStep == 3) ? 34 : 28;
        switch (d) {
            case "up": offY = -reach; break;
            case "down": offY = reach; break;
            case "left": offX = -reach; break;
            default: offX = reach; break;
        }
        String prefix;
        if (comboStep == 3) {
            prefix = "slash_crush_" + tierId + "_" + d;
            vfx.triggerShake(5, 3);
        } else if (comboStep == 2) {
            prefix = "slash_back_" + tierId + "_" + d;
            vfx.triggerShake(3, 2);
        } else {
            prefix = "slash_fore_" + tierId + "_" + d;
        }
        vfx.spawnPlayerBoundEffect(prefix, 4, comboStep == 3 ? 3 : 2, offX, offY, 2, false, inMine);
    }

    // =========================================================================
    // GUARD & PERFECT PARRY
    // =========================================================================

    public void setGuardHeld(boolean held) {
        if (!isFighterActive()) {
            guardHeld = false;
            guarding = false;
            return;
        }
        if (held && !guardHeld) {
            // Fresh press -> start guard if not locked in skill/dodge/cooldown
            if (!isBusyInSkill() && !gp.player.dodging && guardCooldown == 0) {
                gp.player.attacking = false;
                gp.player.attackOffsetX = 0;
                gp.player.attackOffsetY = 0;
                guarding = true;
                guardTicks = 0;
                gp.playSE(8);
            }
        } else if (!held && guarding) {
            guarding = false;
            guardTicks = 0;
            guardCooldown = GUARD_RELEASE_COOLDOWN;
        }
        guardHeld = held;
    }

    /** Evaluates an incoming hit against Fighter's Shield Guard / Perfect Parry. */
    public GuardOutcome evaluateIncomingHit(Object attacker, int rawDamage, String knockDir, boolean inMine) {
        if (!isFighterActive() || !guarding) {
            return GuardOutcome.NONE;
        }
        double px = inMine ? gp.mine.playerX + 24 : gp.player.worldx + 24;
        double py = inMine ? gp.mine.playerY + 24 : gp.player.worldy + 24;

        if (isParryWindowActive()) {
            parryCount++;
            parryFlashTicks = 14;
            guarding = false;
            guardTicks = 0;
            addFury(28);
            vfx.spawnEffect("parry_burst", 4, 3, px, py, 2, false, inMine);
            vfx.spawnText(px, py - 24, "PARRY!", new Color(255, 232, 102), true, inMine);
            vfx.triggerShake(6, 4);
            vfx.parryFlashOverlayTicks = 5;
            gp.playSE(14);
            if (gp.ui != null) {
                gp.ui.addMessage("PERFECT PARRY! (+28 Fury)", new Color(255, 224, 96));
            }
            // Stagger the attacker into a juicy counter-vulnerable state!
            if (attacker instanceof Green_Slime) {
                Green_Slime slime = (Green_Slime) attacker;
                slime.combatState = Green_Slime.CombatState.RECOVERY;
                slime.stateTicks = 0;
                slime.attacking = false;
                slime.stunTicks = 55;
                slime.applyKnockback(oppositeDir(knockDir), 5, 8);
            } else if (attacker instanceof Entity) {
                Entity e = (Entity) attacker;
                e.stunTicks = 60;
                if (e.type != e.type_boss) {
                    e.applyKnockback(oppositeDir(knockDir), 5, 8);
                }
            } else if (attacker instanceof MineFloor.MineEnemy) {
                MineFloor.MineEnemy me = (MineFloor.MineEnemy) attacker;
                me.stunTicks = 60;
                me.hurtTicks = 12;
                pushMineEnemy(me, oppositeDir(knockDir), 22);
            }
            return GuardOutcome.PARRIED;
        }

        // Standard Shield Guard: mitigates 70% damage, grants +10 Fury
        blockCount++;
        addFury(10);
        int reduced = Math.max(1, (int) Math.ceil(rawDamage * 0.30) - (gp.player.currentShield != null ? gp.player.currentShield.defenseValue / 3 : 0));
        if (rawDamage <= 2 && gp.player.currentShield != null && gp.player.currentShield.defenseValue >= 4) {
            reduced = 0;
        }
        if (reduced > 0) {
            gp.player.life = Math.max(0, gp.player.life - reduced);
        }
        gp.player.invincible = true;
        gp.player.invinciblecount = 18; // shorter guard i-frames so rhythmic blocking feels responsive
        if (!isSovereignAuraActive() && !inMine && knockDir != null) {
            gp.player.applyKnockback(knockDir, 2, 4);
        }
        vfx.spawnEffect("hit_spark_" + CombatSpriteBank.tierId(getWeaponTierIndex()), 3, 2, px, py, 2, false, inMine);
        vfx.spawnText(px, py - 20, reduced == 0 ? "BLOCKED!" : "GUARD -" + reduced, new Color(156, 224, 255), false, inMine);
        vfx.triggerShake(3, 2);
        gp.playSE(11);
        return GuardOutcome.BLOCKED;
    }

    // =========================================================================
    // ACTIVE FIGHTER SKILLS (U, I, O, P, Y/R)
    // =========================================================================

    public boolean triggerSkill(ActiveSkill skill, boolean inMine) {
        if (!isFighterActive() || skill == null || skill == ActiveSkill.NONE) return false;
        if (isBusyInSkill() || gp.player.dodging) return false;
        if (inMine && (gp.mine == null || gp.mine.currentFloor == null || gp.mine.elevatorMenuOpen)) return false;

        switch (skill) {
            case DASH_CLEAVE:
                if (cdDashCleave > 0) return false;
                cdDashCleave = CD_DASH_CLEAVE;
                skillTotalTicks = 30;
                break;
            case CRESCENT_WAVE:
                if (cdCrescentWave > 0) return false;
                cdCrescentWave = CD_CRESCENT_WAVE;
                skillTotalTicks = 24;
                break;
            case WHIRLWIND:
                if (cdWhirlwind > 0) return false;
                cdWhirlwind = CD_WHIRLWIND;
                skillTotalTicks = 40;
                break;
            case EARTHSHATTER:
                if (cdEarthshatter > 0) return false;
                cdEarthshatter = CD_EARTHSHATTER;
                skillTotalTicks = 40;
                break;
            case BATTLE_CRY:
                if (fury < MAX_FURY) {
                    if (gp.ui != null) {
                        gp.ui.addMessage("Battle Cry needs 100 Fury (" + fury + "/100)!", new Color(255, 184, 108));
                    }
                    return false;
                }
                fury = 0;
                sovereignAuraTicks = SOVEREIGN_AURA_DURATION;
                nextSkillOvercharged = true;
                skillTotalTicks = 22;
                break;
            default:
                return false;
        }

        // Cancel basic swing/guard cleanly
        gp.player.attacking = false;
        gp.player.attackOffsetX = 0;
        gp.player.attackOffsetY = 0;
        guarding = false;
        guardTicks = 0;

        activeSkill = skill;
        skillTicks = 0;
        skillInMine = inMine;
        skillDir = inMine ? gp.mine.playerDir : gp.player.direction;
        skillHitTargets.clear();
        skillHitTargetsPulse2.clear();
        lastSkillHitCount = 0;
        lastSkillDamage = 0;

        if (skill != ActiveSkill.BATTLE_CRY && nextSkillOvercharged) {
            skillOvercharged = true;
            nextSkillOvercharged = false;
            double px = inMine ? gp.mine.playerX + 24 : gp.player.worldx + 24;
            double py = inMine ? gp.mine.playerY + 12 : gp.player.worldy + 12;
            vfx.spawnText(px, py - 18, "OVERCHARGE!", new Color(255, 224, 96), true, inMine);
        } else {
            skillOvercharged = false;
        }

        gp.playSE(skill == ActiveSkill.BATTLE_CRY ? Sounclass.Sounds.SFX_FANFARE : Sounclass.Sounds.SFX_HIT_SWING);
        return true;
    }

    public void update(boolean inMine) {
        if (comboWindowTicks > 0) {
            comboWindowTicks--;
            if (comboWindowTicks == 0 && !gp.player.attacking) {
                comboStep = 0;
            }
        }
        if (cdDashCleave > 0) cdDashCleave--;
        if (cdCrescentWave > 0) cdCrescentWave--;
        if (cdWhirlwind > 0) cdWhirlwind--;
        if (cdEarthshatter > 0) cdEarthshatter--;
        if (guardCooldown > 0) guardCooldown--;
        if (parryFlashTicks > 0) parryFlashTicks--;
        if (sovereignAuraTicks > 0) {
            sovereignAuraTicks--;
            if (sovereignAuraTicks == 0) {
                nextSkillOvercharged = false;
                if (gp.ui != null) {
                    gp.ui.addMessage("Sovereign Aura faded.", Color.WHITE);
                }
            }
        }
        if (guarding) {
            guardTicks++;
            if (!guardHeld && guardTicks > PARRY_WINDOW_TICKS) {
                guarding = false;
                guardTicks = 0;
                guardCooldown = GUARD_RELEASE_COOLDOWN;
            }
        }

        if (activeSkill != ActiveSkill.NONE && skillInMine == inMine) {
            stepActiveSkill(inMine);
        }
        vfx.update(inMine);
    }

    private void stepActiveSkill(boolean inMine) {
        skillTicks++;
        int tier = getWeaponTierIndex();
        String tierId = CombatSpriteBank.tierId(tier);
        double overMult = skillOvercharged ? 1.40 : 1.0;
        double auraMult = (sovereignAuraTicks > 0) ? 1.35 : 1.0;
        int baseAtk = Math.max(2, gp.player.getAttack());

        switch (activeSkill) {
            case DASH_CLEAVE: {
                // Ticks 1..6 crouch coil, 7..14 fast lunge, 15..21 heavy wide cleave, 22..30 follow-through
                if (skillTicks == 1) {
                    double px = inMine ? gp.mine.playerX + 24 : gp.player.worldx + 24;
                    double py = inMine ? gp.mine.playerY + 42 : gp.player.worldy + 42;
                    vfx.spawnEffect("dash_dust", 3, 3, px, py, 2, true, inMine);
                } else if (skillTicks >= 7 && skillTicks <= 14) {
                    if (!hasEnemyDirectlyAhead(skillDir, 38, inMine)) {
                        stepPlayerMotion(skillDir, 15, inMine);
                    }
                    if (skillTicks % 2 == 1) {
                        double gx = inMine ? gp.mine.playerX : gp.player.worldx;
                        double gy = inMine ? gp.mine.playerY : gp.player.worldy;
                        vfx.spawnGhost(gx, gy, skillDir, 1, HeroSpriteRenderer.CombatPose.WINDUP, inMine);
                    }
                } else if (skillTicks == 15) {
                    int reach = 32;
                    int ox = "left".equals(skillDir) ? -reach : ("right".equals(skillDir) ? reach : 0);
                    int oy = "up".equals(skillDir) ? -reach : ("down".equals(skillDir) ? reach : 0);
                    vfx.spawnPlayerBoundEffect("slash_fore_" + tierId + "_" + CombatSpriteBank.normalizeDir(skillDir),
                            4, 2, ox, oy, skillOvercharged ? 3 : 2, false, inMine);
                    vfx.triggerShake(5, skillOvercharged ? 4 : 3);
                    gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);
                }
                if (skillTicks >= 15 && skillTicks <= 21) {
                    Rectangle box = directionalHitbox(inMine, skillDir, skillOvercharged ? 94 : 76, skillOvercharged ? 82 : 68);
                    box.grow(20, 20); // Sweeps cleanly across Fighter's lunge stop-point so close targets never whiff
                    int dmg = (int) Math.round(baseAtk * 1.35 * auraMult * overMult);
                    int hits = applySkillHitbox(box, dmg, skillDir, 0, skillHitTargets, inMine, "CLEAVE!");
                    if (hits > 0) addFury(12);
                }
                break;
            }
            case CRESCENT_WAVE: {
                // Ticks 1..10 heavy draw-back coil, tick 11 unleash traveling crescent beam!
                if (skillTicks == 11) {
                    double px = inMine ? gp.mine.playerX + 24 : gp.player.worldx + 24;
                    double py = inMine ? gp.mine.playerY + 24 : gp.player.worldy + 24;
                    int ox = "left".equals(skillDir) ? -22 : ("right".equals(skillDir) ? 22 : 0);
                    int oy = "up".equals(skillDir) ? -22 : ("down".equals(skillDir) ? 22 : 0);
                    int dmg = (int) Math.round(baseAtk * 1.20 * auraMult * overMult);
                    vfx.spawnWave(px + ox, py + oy, skillDir, tier, skillOvercharged, inMine, dmg);
                    vfx.spawnPlayerBoundEffect("slash_fore_" + tierId + "_" + CombatSpriteBank.normalizeDir(skillDir),
                            4, 2, ox, oy, 2, false, inMine);
                    vfx.triggerShake(4, skillOvercharged ? 3 : 2);
                    addFury(12);
                    gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);
                }
                break;
            }
            case WHIRLWIND: {
                // Ticks 1..7 coil, 8..31 spinning 360 cyclone with 2 distinct heavy hit pulses!
                if (skillTicks == 8 || skillTicks == 20) {
                    vfx.spawnPlayerBoundEffect("whirlwind_" + tierId, 4, 3, 0, 0,
                            skillOvercharged ? 3 : 2, false, inMine);
                    vfx.triggerShake(4, 2);
                    gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);
                }
                // Spin player visual facing cleanly across 4 directions
                if (skillTicks >= 8 && skillTicks <= 31 && (skillTicks % 3 == 0)) {
                    String[] ring = {"down", "left", "up", "right"};
                    String nextD = ring[(skillTicks / 3) % 4];
                    if (inMine) gp.mine.playerDir = nextD;
                    else gp.player.direction = nextD;
                }
                if (skillTicks >= 10 && skillTicks <= 17) {
                    int rad = skillOvercharged ? 84 : 70;
                    int dmg = (int) Math.round(baseAtk * 0.85 * auraMult * overMult);
                    int hits = applySkillHitbox(centeredHitbox(inMine, rad), dmg, null, 0, skillHitTargets, inMine, "SPIN!");
                    if (hits > 0) addFury(7);
                } else if (skillTicks >= 22 && skillTicks <= 29) {
                    int rad = skillOvercharged ? 84 : 70;
                    int dmg = (int) Math.round(baseAtk * 0.85 * auraMult * overMult);
                    int hits = applySkillHitbox(centeredHitbox(inMine, rad), dmg, null, 0, skillHitTargetsPulse2, inMine, "SPIN!");
                    if (hits > 0) addFury(7);
                }
                break;
            }
            case EARTHSHATTER: {
                // Ticks 1..14 high overhead hoist + brief upward hop, tick 15 brutal ground slam + 90-tick stun!
                if (skillTicks == 15) {
                    double px = inMine ? gp.mine.playerX + 24 : gp.player.worldx + 24;
                    double py = inMine ? gp.mine.playerY + 26 : gp.player.worldy + 26;
                    int ox = "left".equals(skillDir) ? -28 : ("right".equals(skillDir) ? 28 : 0);
                    int oy = "up".equals(skillDir) ? -28 : ("down".equals(skillDir) ? 28 : 0);
                    vfx.spawnEffect("earthshatter_" + tierId, 5, 4, px + ox, py + oy,
                            skillOvercharged ? 3 : 2, true, inMine);
                    vfx.spawnEffect("slash_crush_" + tierId + "_" + CombatSpriteBank.normalizeDir(skillDir),
                            4, 3, px + ox, py + oy, 2, false, inMine);
                    vfx.triggerShake(8, skillOvercharged ? 6 : 4);
                    gp.playSE(11);
                }
                if (skillTicks >= 15 && skillTicks <= 22) {
                    int rad = skillOvercharged ? 94 : 74;
                    int ox = "left".equals(skillDir) ? -28 : ("right".equals(skillDir) ? 28 : 0);
                    int oy = "up".equals(skillDir) ? -28 : ("down".equals(skillDir) ? 28 : 0);
                    Rectangle box = offsetCenteredHitbox(inMine, ox, oy, rad);
                    int dmg = (int) Math.round(baseAtk * 1.85 * auraMult * overMult);
                    int hits = applySkillHitbox(box, dmg, skillDir, 90, skillHitTargets, inMine, "SHATTER!");
                    if (hits > 0) addFury(16);
                }
                break;
            }
            case BATTLE_CRY: {
                if (skillTicks == 7) {
                    double px = inMine ? gp.mine.playerX + 24 : gp.player.worldx + 24;
                    double py = inMine ? gp.mine.playerY + 24 : gp.player.worldy + 24;
                    vfx.spawnEffect("warcry_ring", 4, 4, px, py, 2, true, inMine);
                    vfx.spawnText(px, py - 28, "SOVEREIGN AURA!", new Color(255, 224, 96), true, inMine);
                    vfx.triggerShake(7, 4);
                    // Push back nearby foes & stun briefly with the shockwave roar!
                    Rectangle roarBox = centeredHitbox(inMine, 84);
                    applyRoarKnockback(roarBox, inMine);
                    if (gp.ui != null) {
                        gp.ui.addMessage("BATTLE CRY! +35% ATK, Poise & Next Skill OVERCHARGED!", new Color(255, 215, 72));
                    }
                }
                break;
            }
            default:
                break;
        }

        if (skillTicks >= skillTotalTicks) {
            if (activeSkill == ActiveSkill.WHIRLWIND) {
                if (inMine) gp.mine.playerDir = skillDir;
                else gp.player.direction = skillDir;
            }
            activeSkill = ActiveSkill.NONE;
            skillTicks = 0;
            skillTotalTicks = 0;
            skillOvercharged = false;
        }
    }

    /** Returns the Fighter's active heavy multi-beat CombatPose for live 5-layer sprite rendering. */
    public HeroSpriteRenderer.CombatPose getActiveCombatPose(boolean inMine) {
        if (!isFighterActive()) {
            return gp.player.attacking ? HeroSpriteRenderer.CombatPose.STRIKE : HeroSpriteRenderer.CombatPose.IDLE;
        }
        if (parryFlashTicks > 0) {
            return HeroSpriteRenderer.CombatPose.PARRY;
        }
        if (guarding) {
            return HeroSpriteRenderer.CombatPose.GUARD;
        }
        if (activeSkill != ActiveSkill.NONE && skillInMine == inMine) {
            switch (activeSkill) {
                case DASH_CLEAVE:
                    if (skillTicks <= 14) return HeroSpriteRenderer.CombatPose.WINDUP;
                    if (skillTicks <= 21) return HeroSpriteRenderer.CombatPose.STRIKE;
                    return HeroSpriteRenderer.CombatPose.FOLLOW;
                case CRESCENT_WAVE:
                    if (skillTicks <= 10) return HeroSpriteRenderer.CombatPose.WINDUP;
                    if (skillTicks <= 16) return HeroSpriteRenderer.CombatPose.STRIKE;
                    return HeroSpriteRenderer.CombatPose.FOLLOW;
                case WHIRLWIND:
                    if (skillTicks <= 7) return HeroSpriteRenderer.CombatPose.WINDUP;
                    if (skillTicks <= 31) return HeroSpriteRenderer.CombatPose.SPIN;
                    return HeroSpriteRenderer.CombatPose.FOLLOW;
                case EARTHSHATTER:
                    if (skillTicks <= 14) return HeroSpriteRenderer.CombatPose.OVERHEAD;
                    if (skillTicks <= 22) return HeroSpriteRenderer.CombatPose.STRIKE;
                    return HeroSpriteRenderer.CombatPose.FOLLOW;
                case BATTLE_CRY:
                    return (skillTicks <= 16) ? HeroSpriteRenderer.CombatPose.OVERHEAD : HeroSpriteRenderer.CombatPose.IDLE;
                default:
                    break;
            }
        }

        // Standard 3-hit heavy melee combo pose timing
        boolean swinging = inMine ? (gp.mine != null && gp.mine.swingTicks > 0) : gp.player.attacking;
        if (swinging) {
            int tick = inMine ? (gp.mine.swingTotalTicks - gp.mine.swingTicks + 1) : gp.player.spriteCounter;
            int windup = currentSwingWindup();
            int actEnd = currentSwingActiveEnd();
            if (tick <= windup) {
                return (comboStep == 3) ? HeroSpriteRenderer.CombatPose.OVERHEAD : HeroSpriteRenderer.CombatPose.WINDUP;
            }
            if (tick <= actEnd) {
                return HeroSpriteRenderer.CombatPose.STRIKE;
            }
            return HeroSpriteRenderer.CombatPose.FOLLOW;
        }
        return HeroSpriteRenderer.CombatPose.IDLE;
    }

    /** Optional pixel Y hop offset during Earthshatter Slam leap-up! */
    public int getVerticalLiftPx(boolean inMine) {
        if (activeSkill == ActiveSkill.EARTHSHATTER && skillInMine == inMine) {
            if (skillTicks >= 4 && skillTicks <= 14) {
                double t = (skillTicks - 4) / 10.0;
                return -(int) Math.round(Math.sin(t * Math.PI) * 14.0);
            }
        }
        return 0;
    }

    // =========================================================================
    // INTERNAL HITBOX / MOVEMENT / KNOCKBACK HELPERS
    // =========================================================================

    private boolean hasEnemyDirectlyAhead(String dir, int stopDistPx, boolean inMine) {
        double px = inMine ? gp.mine.playerX + 24 : gp.player.worldx + 24;
        double py = inMine ? gp.mine.playerY + 24 : gp.player.worldy + 24;
        if (inMine && gp.mine != null && gp.mine.currentFloor != null) {
            for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
                if (!en.alive) continue;
                if (isInForwardStopZone(px, py, en.x + 24, en.y + 24, dir, stopDistPx)) return true;
            }
            return false;
        }
        for (Entity m : gp.monster[gp.currentMap]) {
            if (m == null || !m.alive || m.dying) continue;
            if (isInForwardStopZone(px, py, m.worldx + 24, m.worldy + 24, dir, stopDistPx)) return true;
        }
        return false;
    }

    private static boolean isInForwardStopZone(double px, double py, double tx, double ty, String dir, int stopDist) {
        double dx = tx - px;
        double dy = ty - py;
        switch (CombatSpriteBank.normalizeDir(dir)) {
            case "right": return dx >= 8 && dx <= stopDist && Math.abs(dy) <= 32;
            case "left":  return dx <= -8 && dx >= -stopDist && Math.abs(dy) <= 32;
            case "down":  return dy >= 8 && dy <= stopDist && Math.abs(dx) <= 32;
            default:      return dy <= -8 && dy >= -stopDist && Math.abs(dx) <= 32;
        }
    }

    private void stepPlayerMotion(String dir, int px, boolean inMine) {
        if (inMine) {
            double nx = gp.mine.playerX + ("left".equals(dir) ? -px : ("right".equals(dir) ? px : 0));
            double ny = gp.mine.playerY + ("up".equals(dir) ? -px : ("down".equals(dir) ? px : 0));
            if (!gp.mine.wouldCollide(nx, ny)) {
                gp.mine.playerX = nx;
                gp.mine.playerY = ny;
            }
            return;
        }
        String savedDir = gp.player.direction;
        int savedSpd = gp.player.speed;
        gp.player.direction = dir;
        gp.player.speed = px;
        gp.player.collision = false;
        gp.checker.checkTile(gp.player);
        gp.checker.checKoBJECT(gp.player, false);
        if (!gp.player.collision) {
            switch (dir) {
                case "up": gp.player.worldy -= px; break;
                case "down": gp.player.worldy += px; break;
                case "left": gp.player.worldx -= px; break;
                case "right": gp.player.worldx += px; break;
                default: break;
            }
        }
        gp.player.direction = savedDir;
        gp.player.speed = savedSpd;
    }

    private Rectangle directionalHitbox(boolean inMine, String dir, int forwardSpan, int sideSpan) {
        int cx = (int) Math.round(inMine ? gp.mine.playerX + 24 : gp.player.worldx + 24);
        int cy = (int) Math.round(inMine ? gp.mine.playerY + 24 : gp.player.worldy + 24);
        switch (CombatSpriteBank.normalizeDir(dir)) {
            case "up":    return new Rectangle(cx - sideSpan / 2, cy - forwardSpan, sideSpan, forwardSpan);
            case "down":  return new Rectangle(cx - sideSpan / 2, cy, sideSpan, forwardSpan);
            case "left":  return new Rectangle(cx - forwardSpan, cy - sideSpan / 2, forwardSpan, sideSpan);
            default:      return new Rectangle(cx, cy - sideSpan / 2, forwardSpan, sideSpan);
        }
    }

    private Rectangle centeredHitbox(boolean inMine, int radius) {
        return offsetCenteredHitbox(inMine, 0, 0, radius);
    }

    private Rectangle offsetCenteredHitbox(boolean inMine, int ox, int oy, int radius) {
        int cx = (int) Math.round(inMine ? gp.mine.playerX + 24 : gp.player.worldx + 24) + ox;
        int cy = (int) Math.round(inMine ? gp.mine.playerY + 24 : gp.player.worldy + 24) + oy;
        return new Rectangle(cx - radius, cy - radius, radius * 2, radius * 2);
    }

    private int applySkillHitbox(Rectangle box, int rawDamage, String forcedDir, int stunTicks,
                                 HashSet<Object> alreadyHit, boolean inMine, String callout) {
        int hits = 0;
        String tierId = CombatSpriteBank.tierId(getWeaponTierIndex());
        if (inMine) {
            if (gp.mine == null || gp.mine.currentFloor == null) return 0;
            for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
                if (!en.alive || alreadyHit.contains(en)) continue;
                Rectangle eb = new Rectangle((int) en.x + 6, (int) en.y + 6, 36, 36);
                if (box.intersects(eb)) {
                    alreadyHit.add(en);
                    String kDir = forcedDir != null ? forcedDir : radialDir(gp.mine.playerX, gp.mine.playerY, en.x, en.y);
                    int dealt = gp.mine.damageMineEnemy(en, rawDamage, kDir, stunTicks);
                    if (dealt > 0) {
                        hits++;
                        lastSkillHitCount++;
                        lastSkillDamage = dealt;
                        vfx.spawnEffect("hit_spark_" + tierId, 3, 3, en.x + 24, en.y + 24, 2, false, true);
                        vfx.spawnText(en.x + 24, en.y + 2,
                                (stunTicks > 0 ? "STUN -" : "-") + dealt,
                                skillOvercharged ? new Color(255, 224, 96) : Color.WHITE,
                                skillOvercharged || stunTicks > 0, true);
                    }
                }
            }
            return hits;
        }

        Entity[] monsters = gp.monster[gp.currentMap];
        for (int i = 0; i < monsters.length; i++) {
            Entity m = monsters[i];
            if (m == null || !m.alive || m.dying || alreadyHit.contains(m)) continue;
            Rectangle mb = new Rectangle((int) m.worldx + m.solidArea.x, (int) m.worldy + m.solidArea.y,
                    m.solidArea.width, m.solidArea.height);
            if (box.intersects(mb)) {
                alreadyHit.add(m);
                String kDir = forcedDir != null ? forcedDir : radialDir(gp.player.worldx, gp.player.worldy, m.worldx, m.worldy);
                int dealt = gp.player.damageMonsterSkill(i, m, rawDamage, kDir, stunTicks > 0, stunTicks);
                if (dealt > 0) {
                    hits++;
                    lastSkillHitCount++;
                    lastSkillDamage = dealt;
                    vfx.spawnEffect("hit_spark_" + tierId, 3, 3, m.worldx + 24, m.worldy + 24, 2, false, false);
                    vfx.spawnText(m.worldx + 24, m.worldy + 2,
                            (stunTicks > 0 ? "STUN -" : (callout != null && skillOvercharged ? callout + " -" : "-")) + dealt,
                            skillOvercharged ? new Color(255, 224, 96) : (stunTicks > 0 ? new Color(255, 198, 92) : Color.WHITE),
                            skillOvercharged || stunTicks > 0, false);
                }
            }
        }
        return hits;
    }

    private void applyRoarKnockback(Rectangle box, boolean inMine) {
        if (inMine && gp.mine != null && gp.mine.currentFloor != null) {
            for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
                if (!en.alive) continue;
                Rectangle eb = new Rectangle((int) en.x + 6, (int) en.y + 6, 36, 36);
                if (box.intersects(eb)) {
                    String kDir = radialDir(gp.mine.playerX, gp.mine.playerY, en.x, en.y);
                    pushMineEnemy(en, kDir, 28);
                    en.stunTicks = Math.max(en.stunTicks, 40);
                }
            }
            return;
        }
        for (Entity m : gp.monster[gp.currentMap]) {
            if (m == null || !m.alive || m.dying) continue;
            Rectangle mb = new Rectangle((int) m.worldx + m.solidArea.x, (int) m.worldy + m.solidArea.y,
                    m.solidArea.width, m.solidArea.height);
            if (box.intersects(mb)) {
                String kDir = radialDir(gp.player.worldx, gp.player.worldy, m.worldx, m.worldy);
                if (m.type != m.type_boss) {
                    m.applyKnockback(kDir, 6, 8);
                }
                m.stunTicks = Math.max(m.stunTicks, 40);
            }
        }
    }

    private void pushMineEnemy(MineFloor.MineEnemy en, String dir, int px) {
        if (gp.mine == null || dir == null) return;
        double nx = en.x + ("left".equals(dir) ? -px : ("right".equals(dir) ? px : 0));
        double ny = en.y + ("up".equals(dir) ? -px : ("down".equals(dir) ? px : 0));
        if (!gp.mine.wouldCollide(nx, ny)) {
            en.x = nx;
            en.y = ny;
        }
    }

    private static String radialDir(double ox, double oy, double tx, double ty) {
        double dx = tx - ox;
        double dy = ty - oy;
        if (Math.abs(dx) >= Math.abs(dy)) return dx >= 0 ? "right" : "left";
        return dy >= 0 ? "down" : "up";
    }

    private static String oppositeDir(String d) {
        if (d == null) return "down";
        switch (d) {
            case "up": return "down";
            case "down": return "up";
            case "left": return "right";
            case "right": return "left";
            default: return "down";
        }
    }
}
