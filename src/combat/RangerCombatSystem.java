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
import my2dgame.Gamepanel;

/**
 * Full real-time Ranger combat engine:
 *  - Rhythmic 3-Shot Bow Cadence (Quick Shot -> Snap Shot -> Twin-Arrow Finisher)
 *  - Deadeye Snipe Stance (hold [H] to aim/charge; golden sweet-spot ticks 16..28 = Perfect Release crit + Hunter's Mark)
 *  - Focus Gauge (0..100) + Eagle Eye ([Y] or [R] with Bow) granting +30% ATK, +1 speed, +1 pierce & Overcharging next skill
 *  - 4 Active Marksman & Trapper Skills:
 *      [U] Vault Shot (backstep i-frames + 3-arrow slowing fan; 5-arrow fan Overcharged)
 *      [I] Piercing Gale (supersonic piercing rail-arrow across map; stuns & marks Overcharged)
 *      [O] Briar Snare Trap (armed ground trap that roots/stuns & marks foes on snap)
 *      [P] Arrow Rain (skyward bow hoist + 3-wave targeted AoE barrage; 4 waves Overcharged)
 *  - Hunter's Mark Synergy: marked foes take +30% Mark Crit damage & grant +6 bonus Focus
 *  - Seamless parity across both Overworld (playState) and Mines (mineState)
 */
public class RangerCombatSystem {
    public enum ActiveSkill {
        NONE,
        VAULT_SHOT,
        PIERCING_GALE,
        BRIAR_SNARE,
        ARROW_RAIN,
        EAGLE_EYE
    }

    // Cooldowns in 60 Hz ticks
    public static final int CD_VAULT_SHOT = 240;     // 4.0s
    public static final int CD_PIERCING_GALE = 300;  // 5.0s
    public static final int CD_BRIAR_SNARE = 390;    // 6.5s
    public static final int CD_ARROW_RAIN = 510;     // 8.5s

    // Deadeye Aim / Focus / Eagle Eye / Hunter's Mark constants
    public static final int PERFECT_MIN_TICKS = 16;
    public static final int PERFECT_MAX_TICKS = 28;
    public static final int AIM_RELEASE_COOLDOWN = 20;
    public static final int MAX_FOCUS = 100;
    public static final int EAGLE_EYE_DURATION = 600; // 10s
    public static final int MARK_DURATION = 300;      // 5s
    public static final int COMBO_CHAIN_WINDOW = 42;  // 0.7s

    // 3-shot bow volley timing (60 Hz)
    public static final int S1_WINDUP = 5, S1_TOTAL = 16, S1_COOLDOWN = 2;
    public static final int S2_WINDUP = 5, S2_TOTAL = 16, S2_COOLDOWN = 2;
    public static final int S3_WINDUP = 8, S3_TOTAL = 24, S3_COOLDOWN = 6;

    public static final class ArrowProjectile {
        public double x;
        public double y;
        public final double vx;
        public final double vy;
        public final String dir;
        public final int tierIdx;
        public final boolean piercingVisual;
        public final boolean overcharged;
        public final boolean marksTarget;
        public final boolean slowsTarget;
        public final boolean deadeyeCrit;
        public final int stunOnHitTicks;
        public final boolean mineSpace;
        public final int damage;
        public int pierceRemaining;
        public int ticks = 0;
        public final int maxTicks;
        public final HashSet<Object> hitTargets = new HashSet<>();
        public boolean alive = true;

        public ArrowProjectile(double x, double y, double vx, double vy, String dir,
                               int tierIdx, boolean piercingVisual, boolean overcharged,
                               boolean marksTarget, boolean slowsTarget, boolean deadeyeCrit,
                               int stunOnHitTicks, int pierceRemaining, int maxTicks,
                               boolean mineSpace, int damage) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.dir = CombatSpriteBank.normalizeDir(dir);
            this.tierIdx = tierIdx;
            this.piercingVisual = piercingVisual;
            this.overcharged = overcharged;
            this.marksTarget = marksTarget;
            this.slowsTarget = slowsTarget;
            this.deadeyeCrit = deadeyeCrit;
            this.stunOnHitTicks = stunOnHitTicks;
            this.pierceRemaining = pierceRemaining;
            this.maxTicks = maxTicks;
            this.mineSpace = mineSpace;
            this.damage = Math.max(1, damage);
        }

        public Rectangle getHitbox() {
            int half = piercingVisual ? (overcharged ? 30 : 24) : 20;
            // Cover full 48px sprite + lower solidArea band so arrows never skim over shorter monsters like slimes
            return new Rectangle((int) Math.round(x) - half, (int) Math.round(y) + 8 - half, half * 2, half * 2);
        }
    }

    public static final class BriarTrap {
        public final double x;
        public final double y;
        public final boolean mineSpace;
        public final boolean overcharged;
        public final int tierIdx;
        public final int damage;
        public int ticks = 0;
        public final int maxTicks = 600;
        public boolean alive = true;

        public BriarTrap(double x, double y, boolean mineSpace, boolean overcharged, int tierIdx, int damage) {
            this.x = x;
            this.y = y;
            this.mineSpace = mineSpace;
            this.overcharged = overcharged;
            this.tierIdx = tierIdx;
            this.damage = Math.max(2, damage);
        }
    }

    public static final class ArrowRainStrike {
        public final double x;
        public final double y;
        public final boolean mineSpace;
        public final boolean overcharged;
        public final int tierIdx;
        public final int waveDamage;
        public int ticks = 0;
        public final int maxTicks;
        public boolean alive = true;

        public ArrowRainStrike(double x, double y, boolean mineSpace, boolean overcharged, int tierIdx, int waveDamage) {
            this.x = x;
            this.y = y;
            this.mineSpace = mineSpace;
            this.overcharged = overcharged;
            this.tierIdx = tierIdx;
            this.waveDamage = Math.max(1, waveDamage);
            this.maxTicks = overcharged ? 58 : 46;
        }
    }

    private final Gamepanel gp;

    public final List<ArrowProjectile> arrows = new ArrayList<>();
    public final List<BriarTrap> traps = new ArrayList<>();
    public final List<ArrowRainStrike> rains = new ArrayList<>();

    // 3-Shot rhythmic volley state
    public int comboStep = 0; // 1, 2, or 3
    public int comboWindowTicks = 0;
    public boolean shotFiredThisSwing = false;

    // Deadeye Snipe Stance ([H] hold & release)
    public boolean aimHeld = false;
    public boolean aiming = false;
    public boolean aimInMine = false;
    public int aimTicks = 0;
    public int aimCooldown = 0;
    public int releasePoseTicks = 0;
    public int deadeyeFlashTicks = 0;

    // Focus & Eagle Eye Aura state
    public int focus = 0;
    public int eagleEyeTicks = 0;
    public boolean nextSkillOvercharged = false;

    // Active Skill state
    public ActiveSkill activeSkill = ActiveSkill.NONE;
    public int skillTicks = 0;
    public int skillTotalTicks = 0;
    public boolean skillOvercharged = false;
    public boolean skillInMine = false;
    public String skillDir = "down";

    // Skill cooldowns
    public int cdVaultShot = 0;
    public int cdPiercingGale = 0;
    public int cdBriarSnare = 0;
    public int cdArrowRain = 0;

    // Telemetry for tests & UI
    public int arrowsFiredCount = 0;
    public int perfectReleaseCount = 0;
    public int markCritCount = 0;
    public int trapsSnappedCount = 0;
    public int rainWavesCount = 0;
    public int lastArrowDamage = 0;

    public RangerCombatSystem(Gamepanel gp) {
        this.gp = gp;
    }

    public CombatVfxManager vfx() {
        return gp.fighterCombat != null ? gp.fighterCombat.vfx : null;
    }

    public void reset() {
        arrows.clear();
        traps.clear();
        rains.clear();
        comboStep = 0;
        comboWindowTicks = 0;
        shotFiredThisSwing = false;
        aimHeld = false;
        aiming = false;
        aimInMine = false;
        aimTicks = 0;
        aimCooldown = 0;
        releasePoseTicks = 0;
        deadeyeFlashTicks = 0;
        focus = 0;
        eagleEyeTicks = 0;
        nextSkillOvercharged = false;
        activeSkill = ActiveSkill.NONE;
        skillTicks = 0;
        skillTotalTicks = 0;
        skillOvercharged = false;
        cdVaultShot = 0;
        cdPiercingGale = 0;
        cdBriarSnare = 0;
        cdArrowRain = 0;
        arrowsFiredCount = 0;
        perfectReleaseCount = 0;
        markCritCount = 0;
        trapsSnappedCount = 0;
        rainWavesCount = 0;
        lastArrowDamage = 0;
    }

    public void clearMineSpace() {
        arrows.removeIf(a -> a.mineSpace);
        traps.removeIf(t -> t.mineSpace);
        rains.removeIf(r -> r.mineSpace);
        if (aimInMine) {
            aiming = false;
            aimHeld = false;
            aimTicks = 0;
        }
        if (skillInMine && activeSkill != ActiveSkill.NONE) {
            activeSkill = ActiveSkill.NONE;
            skillTicks = 0;
            skillTotalTicks = 0;
        }
    }

    public boolean isRangerActive() {
        return gp.player != null && gp.player.heroClass == HeroClass.RANGER;
    }

    public boolean isBusyInSkill() {
        return activeSkill != ActiveSkill.NONE;
    }

    public boolean isAiming() {
        return aiming && isRangerActive();
    }

    public boolean isInPerfectReleaseWindow() {
        return aiming && aimTicks >= PERFECT_MIN_TICKS && aimTicks <= PERFECT_MAX_TICKS && isRangerActive();
    }

    public boolean isEagleEyeActive() {
        return eagleEyeTicks > 0;
    }

    public boolean isVaultInvincible() {
        return isRangerActive() && activeSkill == ActiveSkill.VAULT_SHOT && skillTicks >= 1 && skillTicks <= 11;
    }

    public int getWeaponTierIndex() {
        return CombatSpriteBank.resolveRangerWeaponTierIndex(gp.player != null ? gp.player.currentWeapon : null);
    }

    public void addFocus(int amount) {
        if (amount <= 0 || !isRangerActive()) return;
        int prev = focus;
        focus = Math.min(MAX_FOCUS, focus + amount);
        if (prev < MAX_FOCUS && focus == MAX_FOCUS && gp.ui != null) {
            gp.ui.addMessage("FOCUS FULL! Press [Y] or [R] for Eagle Eye!", new Color(138, 255, 192));
        }
    }

    // =========================================================================
    // 3-SHOT RHYTHMIC BOW VOLLEY (Quick Shot -> Snap Shot -> Twin Finisher)
    // =========================================================================

    public int beginBowShot(boolean inMine) {
        if (!isRangerActive()) {
            comboStep = 1;
            shotFiredThisSwing = false;
            return 1;
        }
        if (comboWindowTicks > 0 && comboStep >= 1 && comboStep < 3) {
            comboStep++;
        } else {
            comboStep = 1;
        }
        comboWindowTicks = 0;
        shotFiredThisSwing = false;
        aiming = false;
        aimTicks = 0;
        return comboStep;
    }

    public int currentShotWindup() {
        if (!isRangerActive()) return entity.Player.SWING_WINDUP_TICKS;
        return (comboStep == 3) ? S3_WINDUP : (comboStep == 2 ? S2_WINDUP : S1_WINDUP);
    }

    public int currentShotTotal() {
        if (!isRangerActive()) return entity.Player.SWING_TOTAL_TICKS;
        return (comboStep == 3) ? S3_TOTAL : (comboStep == 2 ? S2_TOTAL : S1_TOTAL);
    }

    public int currentShotCooldown() {
        if (!isRangerActive()) return entity.Player.SWING_COOLDOWN_TICKS;
        return (comboStep == 3) ? S3_COOLDOWN : (comboStep == 2 ? S2_COOLDOWN : S1_COOLDOWN);
    }

    public void onBowShotFinished() {
        if (comboStep >= 1 && comboStep < 3) {
            comboWindowTicks = COMBO_CHAIN_WINDOW;
        } else {
            comboStep = 0;
            comboWindowTicks = 0;
        }
    }

    /** Fires the rhythmic bow shot arrow(s) on the release beat. */
    public void triggerBowVolleyShot(String dir, boolean inMine) {
        if (shotFiredThisSwing || !isRangerActive()) return;
        shotFiredThisSwing = true;

        int tier = getWeaponTierIndex();
        String tierId = CombatSpriteBank.rangerTierId(tier);
        String d = CombatSpriteBank.normalizeDir(dir);
        double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
        double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
        double[] uv = dirUnit(d);
        double muzzleX = px + uv[0] * 14.0;
        double muzzleY = py + uv[1] * 14.0;

        double auraMult = isEagleEyeActive() ? 1.30 : 1.0;
        double spdMult = isEagleEyeActive() ? 1.25 : 1.0;
        int extraPierce = isEagleEyeActive() ? 1 : 0;
        int baseAtk = Math.max(2, gp.player.getAttack());

        CombatVfxManager vm = vfx();
        if (vm != null) {
            vm.spawnHeroEffect("ranger", "muzzle_" + tierId + "_" + d, 3, 2, muzzleX, muzzleY, 2, false, inMine);
        }

        if (comboStep == 3) {
            // Shot 3: Twin-Arrow Finisher (tight double-nocked tandem twin volley!)
            double spd = 13.0 * spdMult;
            int dmg = Math.max(2, (int) Math.round(baseAtk * 0.78 * auraMult));
            double perpX = -uv[1] * 5.0;
            double perpY = uv[0] * 5.0;
            spawnArrow(muzzleX + uv[0] * 6.0 + perpX, muzzleY + uv[1] * 6.0 + perpY, uv[0] * spd, uv[1] * spd, d, tier,
                    false, false, false, false, false, 0, extraPierce, 28, inMine, dmg);
            spawnArrow(muzzleX - uv[0] * 4.0 - perpX, muzzleY - uv[1] * 4.0 - perpY, uv[0] * spd, uv[1] * spd, d, tier,
                    false, false, false, false, false, 0, extraPierce, 28, inMine, dmg);
            addFocus(16);
            if (vm != null) vm.triggerShake(3, 2);
        } else if (comboStep == 2) {
            double spd = 12.5 * spdMult;
            int dmg = Math.max(2, (int) Math.round(baseAtk * 1.12 * auraMult));
            spawnArrow(muzzleX, muzzleY, uv[0] * spd, uv[1] * spd, d, tier,
                    false, false, false, false, false, 0, extraPierce, 28, inMine, dmg);
            addFocus(12);
        } else {
            double spd = 11.5 * spdMult;
            int dmg = Math.max(2, (int) Math.round(baseAtk * 1.0 * auraMult));
            spawnArrow(muzzleX, muzzleY, uv[0] * spd, uv[1] * spd, d, tier,
                    false, false, false, false, false, 0, extraPierce, 28, inMine, dmg);
            addFocus(10);
        }
        gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);
    }

    // =========================================================================
    // DEADEYE SNIPE STANCE ([H] Hold to Charge -> Golden Sweet-Spot Release!)
    // =========================================================================

    public void setAimHeld(boolean held, boolean inMine) {
        if (!isRangerActive()) {
            aimHeld = false;
            aiming = false;
            aimTicks = 0;
            return;
        }
        if (held && !aimHeld) {
            if (!isBusyInSkill() && !gp.player.dodging && aimCooldown == 0) {
                gp.player.attacking = false;
                gp.player.attackOffsetX = 0;
                gp.player.attackOffsetY = 0;
                aiming = true;
                aimInMine = inMine;
                aimTicks = 0;
                gp.playSE(8);
            }
        } else if (!held && aiming) {
            releaseDeadeyeShot(aimInMine);
        }
        aimHeld = held;
    }

    public boolean releaseDeadeyeShot(boolean inMine) {
        if (!isRangerActive() || !aiming) return false;
        int charged = aimTicks;
        aiming = false;
        aimTicks = 0;
        aimCooldown = AIM_RELEASE_COOLDOWN;
        releasePoseTicks = 10;

        boolean perfect = charged >= PERFECT_MIN_TICKS && charged <= PERFECT_MAX_TICKS;
        boolean fullDraw = charged > PERFECT_MAX_TICKS;

        String d = CombatSpriteBank.normalizeDir(inMine ? gp.mine.playerDir : gp.player.direction);
        int tier = getWeaponTierIndex();
        String tierId = CombatSpriteBank.rangerTierId(tier);
        double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
        double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
        double[] uv = dirUnit(d);
        double mx = px + uv[0] * 16.0;
        double my = py + uv[1] * 16.0;

        double auraMult = isEagleEyeActive() ? 1.30 : 1.0;
        int baseAtk = Math.max(2, gp.player.getAttack());
        CombatVfxManager vm = vfx();

        if (perfect) {
            perfectReleaseCount++;
            deadeyeFlashTicks = 14;
            int dmg = (int) Math.round(baseAtk * 1.90 * auraMult);
            spawnArrow(mx, my, uv[0] * 15.5, uv[1] * 15.5, d, tier,
                    true, true, true, false, true, 24, 3, 36, inMine, dmg);
            addFocus(26);
            if (vm != null) {
                vm.spawnHeroEffect("ranger", "perfect_release", 4, 3, mx, my, 2, false, inMine);
                vm.spawnText(px, py - 24, "DEADEYE!", new Color(255, 232, 102), true, inMine);
                vm.triggerShake(5, 4);
                vm.deadeyeFlashOverlayTicks = 5;
            }
            gp.playSE(14);
            if (gp.ui != null) {
                gp.ui.addMessage("PERFECT RELEASE! Deadeye Arrow (+26 Focus)", new Color(255, 226, 98));
            }
        } else if (fullDraw) {
            int dmg = (int) Math.round(baseAtk * 1.55 * auraMult);
            spawnArrow(mx, my, uv[0] * 14.0, uv[1] * 14.0, d, tier,
                    true, false, true, false, false, 0, 2, 34, inMine, dmg);
            addFocus(16);
            if (vm != null) {
                vm.spawnHeroEffect("ranger", "muzzle_" + tierId + "_" + d, 3, 2, mx, my, 2, false, inMine);
                vm.triggerShake(3, 2);
            }
            gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);
        } else {
            int dmg = (int) Math.round(baseAtk * 1.15 * auraMult);
            spawnArrow(mx, my, uv[0] * 12.5, uv[1] * 12.5, d, tier,
                    false, false, false, false, false, 0, 1, 30, inMine, dmg);
            addFocus(10);
            if (vm != null) {
                vm.spawnHeroEffect("ranger", "muzzle_" + tierId + "_" + d, 3, 2, mx, my, 2, false, inMine);
            }
            gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);
        }
        return true;
    }

    // =========================================================================
    // ACTIVE RANGER SKILLS (U, I, O, P, Y/R)
    // =========================================================================

    public boolean triggerSkill(ActiveSkill skill, boolean inMine) {
        if (!isRangerActive() || skill == null || skill == ActiveSkill.NONE) return false;
        if (isBusyInSkill() || gp.player.dodging) return false;
        if (inMine && (gp.mine == null || gp.mine.currentFloor == null || gp.mine.elevatorMenuOpen)) return false;

        switch (skill) {
            case VAULT_SHOT:
                if (cdVaultShot > 0) return false;
                cdVaultShot = CD_VAULT_SHOT;
                skillTotalTicks = 20;
                break;
            case PIERCING_GALE:
                if (cdPiercingGale > 0) return false;
                cdPiercingGale = CD_PIERCING_GALE;
                skillTotalTicks = 24;
                break;
            case BRIAR_SNARE:
                if (cdBriarSnare > 0) return false;
                cdBriarSnare = CD_BRIAR_SNARE;
                skillTotalTicks = 18;
                break;
            case ARROW_RAIN:
                if (cdArrowRain > 0) return false;
                cdArrowRain = CD_ARROW_RAIN;
                skillTotalTicks = 26;
                break;
            case EAGLE_EYE:
                if (focus < MAX_FOCUS) {
                    if (gp.ui != null) {
                        gp.ui.addMessage("Eagle Eye needs 100 Focus (" + focus + "/100)!", new Color(152, 238, 178));
                    }
                    return false;
                }
                focus = 0;
                eagleEyeTicks = EAGLE_EYE_DURATION;
                nextSkillOvercharged = true;
                skillTotalTicks = 20;
                break;
            default:
                return false;
        }

        // Cancel active basic shot or aim stance cleanly
        gp.player.attacking = false;
        gp.player.attackOffsetX = 0;
        gp.player.attackOffsetY = 0;
        aiming = false;
        aimTicks = 0;

        activeSkill = skill;
        skillTicks = 0;
        skillInMine = inMine;
        skillDir = CombatSpriteBank.normalizeDir(inMine ? gp.mine.playerDir : gp.player.direction);

        if (skill != ActiveSkill.EAGLE_EYE && nextSkillOvercharged) {
            skillOvercharged = true;
            nextSkillOvercharged = false;
            CombatVfxManager vm = vfx();
            if (vm != null) {
                double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
                double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 12.0;
                vm.spawnText(px, py - 18, "OVERCHARGE!", new Color(148, 255, 198), true, inMine);
            }
        } else {
            skillOvercharged = false;
        }

        gp.playSE(skill == ActiveSkill.EAGLE_EYE ? Sounclass.Sounds.SFX_FANFARE : Sounclass.Sounds.SFX_HIT_SWING);
        return true;
    }

    public void update(boolean inMine) {
        if (comboWindowTicks > 0) {
            comboWindowTicks--;
            if (comboWindowTicks == 0 && !gp.player.attacking) {
                comboStep = 0;
            }
        }
        if (cdVaultShot > 0) cdVaultShot--;
        if (cdPiercingGale > 0) cdPiercingGale--;
        if (cdBriarSnare > 0) cdBriarSnare--;
        if (cdArrowRain > 0) cdArrowRain--;
        if (aimCooldown > 0) aimCooldown--;
        if (releasePoseTicks > 0) releasePoseTicks--;
        if (deadeyeFlashTicks > 0) deadeyeFlashTicks--;
        if (eagleEyeTicks > 0) {
            eagleEyeTicks--;
            if (eagleEyeTicks == 0) {
                nextSkillOvercharged = false;
                if (gp.ui != null) {
                    gp.ui.addMessage("Eagle Eye faded.", Color.WHITE);
                }
            }
        }
        if (aiming && aimInMine == inMine) {
            aimTicks++;
            if (aimTicks == PERFECT_MIN_TICKS) {
                gp.playSE(8);
            }
        }

        if (activeSkill != ActiveSkill.NONE && skillInMine == inMine) {
            stepActiveSkill(inMine);
        }

        updateArrows(inMine);
        updateTraps(inMine);
        updateArrowRains(inMine);
    }

    private void stepActiveSkill(boolean inMine) {
        skillTicks++;
        int tier = getWeaponTierIndex();
        String tierId = CombatSpriteBank.rangerTierId(tier);
        double auraMult = isEagleEyeActive() ? 1.30 : 1.0;
        double overMult = skillOvercharged ? 1.38 : 1.0;
        int baseAtk = Math.max(2, gp.player.getAttack());
        CombatVfxManager vm = vfx();

        switch (activeSkill) {
            case VAULT_SHOT: {
                // Ticks 1..10 nimble acrobatic backstep with full i-frames; tick 5 unleashes 3/5-arrow fan forward!
                if (skillTicks == 1 && vm != null) {
                    double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
                    double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 34.0;
                    vm.spawnHeroEffect("ranger", "vault_gust", 3, 3, px, py, 2, true, inMine);
                }
                if (skillTicks >= 1 && skillTicks <= 10) {
                    stepPlayerMotion(oppositeDir(skillDir), 7, inMine);
                    if (vm != null && (skillTicks == 2 || skillTicks == 6 || skillTicks == 9)) {
                        double gx = inMine ? gp.mine.playerX : gp.player.worldx;
                        double gy = inMine ? gp.mine.playerY : gp.player.worldy;
                        vm.spawnGhost(gx, gy, skillDir, 1, HeroSpriteRenderer.CombatPose.BOW_RELEASE, inMine);
                    }
                }
                if (skillTicks == 5) {
                    double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
                    double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
                    double baseAng = dirAngleRad(skillDir);
                    double[] spreadDeg = skillOvercharged
                            ? new double[]{-26, -13, 0, 13, 26}
                            : new double[]{-18, 0, 18};
                    int dmg = Math.max(2, (int) Math.round(baseAtk * 0.85 * auraMult * overMult));
                    double spd = skillOvercharged ? 13.5 : 12.0;
                    for (double deg : spreadDeg) {
                        double rad = baseAng + Math.toRadians(deg);
                        double vx = Math.cos(rad) * spd;
                        double vy = Math.sin(rad) * spd;
                        spawnArrow(px + Math.cos(rad) * 14.0, py + Math.sin(rad) * 14.0, vx, vy, skillDir, tier,
                                false, skillOvercharged, skillOvercharged, true, false, 0,
                                isEagleEyeActive() ? 1 : 0, 26, inMine, dmg);
                    }
                    if (vm != null) {
                        double[] uv = dirUnit(skillDir);
                        vm.spawnHeroEffect("ranger", "muzzle_" + tierId + "_" + skillDir, 3, 2,
                                px + uv[0] * 16.0, py + uv[1] * 16.0, 2, false, inMine);
                        vm.triggerShake(3, 2);
                    }
                    addFocus(12);
                    gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);
                }
                break;
            }
            case PIERCING_GALE: {
                // Ticks 1..9 coiled full draw -> tick 10 fires supersonic piercing rail-arrow!
                if (skillTicks == 10) {
                    double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
                    double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
                    double[] uv = dirUnit(skillDir);
                    double spd = skillOvercharged ? 17.5 : 16.0;
                    int dmg = (int) Math.round(baseAtk * 1.65 * auraMult * overMult);
                    spawnArrow(px + uv[0] * 18.0, py + uv[1] * 18.0, uv[0] * spd, uv[1] * spd, skillDir, tier,
                            true, skillOvercharged, skillOvercharged, false, false,
                            skillOvercharged ? 35 : 0, 99, 40, inMine, dmg);
                    if (vm != null) {
                        vm.spawnHeroEffect("ranger", "muzzle_" + tierId + "_" + skillDir, 3, 2,
                                px + uv[0] * 18.0, py + uv[1] * 18.0, skillOvercharged ? 3 : 2, false, inMine);
                        vm.triggerShake(5, skillOvercharged ? 4 : 3);
                    }
                    addFocus(14);
                    gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);
                }
                break;
            }
            case BRIAR_SNARE: {
                // Tick 6 drops an armed Briar Snare Trap 1.25 tiles ahead
                if (skillTicks == 6) {
                    double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
                    double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
                    double[] uv = dirUnit(skillDir);
                    double tx = px + uv[0] * 60.0;
                    double ty = py + uv[1] * 60.0;
                    if (inMine) {
                        tx = Math.max(72.0, Math.min((MineFloor.COLS - 1) * 48.0 - 24.0, tx));
                        ty = Math.max(72.0, Math.min((MineFloor.ROWS - 1) * 48.0 - 24.0, ty));
                    } else {
                        tx = Math.max(48.0, Math.min((gp.maxWorldCol - 1) * gp.PlayerTileSize - 24.0, tx));
                        ty = Math.max(48.0, Math.min((gp.maxWorldRow - 1) * gp.PlayerTileSize - 24.0, ty));
                    }
                    // Keep at most 2 active traps in this space
                    int activeInSpace = 0;
                    BriarTrap oldest = null;
                    for (BriarTrap t : traps) {
                        if (t.alive && t.mineSpace == inMine) {
                            activeInSpace++;
                            if (oldest == null) oldest = t;
                        }
                    }
                    if (activeInSpace >= 2 && oldest != null) {
                        oldest.alive = false;
                    }
                    int dmg = (int) Math.round(baseAtk * 1.35 * auraMult * overMult);
                    traps.add(new BriarTrap(tx, ty, inMine, skillOvercharged, tier, dmg));
                    if (vm != null) {
                        vm.spawnHeroEffect("ranger", "vault_gust", 3, 2, tx, ty, 2, true, inMine);
                        vm.spawnText(tx, ty - 14, skillOvercharged ? "THORNGUARD!" : "TRAP SET",
                                new Color(136, 244, 152), skillOvercharged, inMine);
                    }
                    addFocus(8);
                    gp.playSE(8);
                }
                break;
            }
            case ARROW_RAIN: {
                // Ticks 1..12 skyward bow hoist -> tick 12 locks target zone & triggers 3/4-wave rain!
                if (skillTicks == 12) {
                    double[] target = resolveArrowRainTarget(inMine, skillDir);
                    int waveDmg = Math.max(2, (int) Math.round(baseAtk * 0.75 * auraMult * overMult));
                    rains.add(new ArrowRainStrike(target[0], target[1], inMine, skillOvercharged, tier, waveDmg));
                    if (vm != null) {
                        double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
                        double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 8.0;
                        vm.spawnHeroEffect("ranger", "muzzle_" + tierId + "_up", 3, 2, px, py, 2, false, inMine);
                        vm.triggerShake(4, 2);
                    }
                    addFocus(12);
                    gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);
                }
                break;
            }
            case EAGLE_EYE: {
                // Tick 7 emits Eagle Eye shockwave ring & marks all nearby foes!
                if (skillTicks == 7) {
                    double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
                    double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
                    markAllInRadius(px, py, 240.0, 360, inMine);
                    if (vm != null) {
                        vm.spawnHeroEffect("ranger", "eagle_pulse", 4, 4, px, py, 2, true, inMine);
                        vm.spawnText(px, py - 28, "EAGLE EYE!", new Color(142, 255, 186), true, inMine);
                        vm.triggerShake(5, 3);
                    }
                    if (gp.ui != null) {
                        gp.ui.addMessage("EAGLE EYE! +30% ATK, +1 Pierce, Foes MARKED & Next Skill OVERCHARGED!",
                                new Color(142, 255, 186));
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
    // ARROW PROJECTILES, BRIAR TRAPS & ARROW RAIN UPDATES
    // =========================================================================

    private void spawnArrow(double x, double y, double vx, double vy, String dir,
                            int tierIdx, boolean piercingVisual, boolean overcharged,
                            boolean marksTarget, boolean slowsTarget, boolean deadeyeCrit,
                            int stunOnHitTicks, int pierceRemaining, int maxTicks,
                            boolean mineSpace, int damage) {
        arrows.add(new ArrowProjectile(x, y, vx, vy, dir, tierIdx, piercingVisual, overcharged,
                marksTarget, slowsTarget, deadeyeCrit, stunOnHitTicks, pierceRemaining, maxTicks,
                mineSpace, damage));
        arrowsFiredCount++;
    }

    private void updateArrows(boolean mineSpace) {
        Iterator<ArrowProjectile> it = arrows.iterator();
        while (it.hasNext()) {
            ArrowProjectile a = it.next();
            if (a.mineSpace != mineSpace) continue;
            a.ticks++;
            a.x += a.vx;
            a.y += a.vy;

            if (mineSpace) {
                stepMineArrowCollision(a);
            } else {
                stepOverworldArrowCollision(a);
            }
            if (!a.alive || a.ticks >= a.maxTicks) {
                it.remove();
            }
        }
    }

    private void stepOverworldArrowCollision(ArrowProjectile a) {
        CombatVfxManager vm = vfx();
        String tierId = CombatSpriteBank.rangerTierId(a.tierIdx);

        int col = (int) Math.floor(a.x / gp.PlayerTileSize);
        int row = (int) Math.floor(a.y / gp.PlayerTileSize);
        if (col < 0 || col >= gp.maxWorldCol || row < 0 || row >= gp.maxWorldRow) {
            a.alive = false;
            return;
        }
        int tileId = gp.tileM.mapTileNum[gp.currentMap][col][row];
        if (tileId >= 0 && tileId < gp.tileM.tile.length && gp.tileM.tile[tileId] != null && gp.tileM.tile[tileId].collision) {
            if (vm != null) vm.spawnHeroEffect("ranger", "hit_spark_" + tierId, 3, 2, a.x, a.y, 2, false, false);
            a.alive = false;
            return;
        }

        Rectangle hb = a.getHitbox();
        Entity[] monsters = gp.monster[gp.currentMap];
        for (int i = 0; i < monsters.length; i++) {
            Entity m = monsters[i];
            if (m == null || !m.alive || m.dying || a.hitTargets.contains(m)) continue;
            Rectangle mBox = new Rectangle(
                    (int) m.worldx + m.solidArea.x,
                    (int) m.worldy + m.solidArea.y,
                    m.solidArea.width,
                    m.solidArea.height);
            if (hb.intersects(mBox)) {
                a.hitTargets.add(m);
                boolean markCrit = m.markTicks > 0;
                int raw = markCrit ? Math.max(a.damage + 2, (int) Math.round(a.damage * 1.30)) : a.damage;
                int dealt = gp.player.damageMonsterSkill(i, m, raw, a.dir, a.deadeyeCrit || markCrit, a.stunOnHitTicks);
                if (dealt > 0) {
                    lastArrowDamage = dealt;
                    if (markCrit) {
                        markCritCount++;
                        addFocus(6);
                    }
                    if (a.marksTarget) {
                        m.markTicks = Math.max(m.markTicks, MARK_DURATION);
                    }
                    if (a.slowsTarget) {
                        m.slowTicks = Math.max(m.slowTicks, 60);
                    }
                    if (vm != null) {
                        vm.spawnHeroEffect("ranger", "hit_spark_" + tierId, 3, 2, m.worldx + 24, m.worldy + 24, 2, false, false);
                        String txt = a.deadeyeCrit ? ("DEADEYE! -" + dealt)
                                : (markCrit ? ("MARK! -" + dealt) : ("-" + dealt));
                        Color colTxt = (a.deadeyeCrit || markCrit) ? new Color(255, 228, 96)
                                : (a.overcharged ? new Color(142, 255, 192) : Color.WHITE);
                        vm.spawnText(m.worldx + 24, m.worldy + 4, txt, colTxt, a.deadeyeCrit || markCrit || a.overcharged, false);
                        if (a.deadeyeCrit || a.piercingVisual) vm.triggerShake(3, 2);
                    }
                }
                if (a.pierceRemaining > 0) {
                    a.pierceRemaining--;
                } else {
                    a.alive = false;
                    return;
                }
            }
        }
    }

    private void stepMineArrowCollision(ArrowProjectile a) {
        if (gp.mine == null || gp.mine.currentFloor == null) {
            a.alive = false;
            return;
        }
        CombatVfxManager vm = vfx();
        String tierId = CombatSpriteBank.rangerTierId(a.tierIdx);

        int col = (int) Math.floor(a.x / 48.0);
        int row = (int) Math.floor(a.y / 48.0);
        if (col <= 0 || col >= MineFloor.COLS - 1 || row <= 0 || row >= MineFloor.ROWS - 1) {
            if (vm != null) vm.spawnHeroEffect("ranger", "hit_spark_" + tierId, 3, 2, a.x, a.y, 2, false, true);
            a.alive = false;
            return;
        }
        MineFloor.MineRock rk = gp.mine.currentFloor.getRockAt(col, row);
        if (rk != null) {
            if (rk.kind == MineFloor.RockKind.SUPPLY_CRATE) {
                gp.mine.strikeRock(gp.player, gp.player.currentWeapon, rk);
            }
            if (vm != null) vm.spawnHeroEffect("ranger", "hit_spark_" + tierId, 3, 2, a.x, a.y, 2, false, true);
            if (!a.piercingVisual || rk.kind != MineFloor.RockKind.SUPPLY_CRATE) {
                a.alive = false;
                return;
            }
        }

        Rectangle hb = a.getHitbox();
        for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
            if (!en.alive || a.hitTargets.contains(en)) continue;
            Rectangle eBox = new Rectangle((int) en.x + 6, (int) en.y + 6, 36, 36);
            if (hb.intersects(eBox)) {
                a.hitTargets.add(en);
                boolean markCrit = en.markTicks > 0;
                int raw = markCrit ? Math.max(a.damage + 2, (int) Math.round(a.damage * 1.30)) : a.damage;
                int dealt = gp.mine.damageMineEnemy(en, raw, a.dir, a.stunOnHitTicks);
                if (dealt > 0) {
                    lastArrowDamage = dealt;
                    if (markCrit) {
                        markCritCount++;
                        addFocus(6);
                    }
                    if (a.marksTarget) {
                        en.markTicks = Math.max(en.markTicks, MARK_DURATION);
                    }
                    if (a.slowsTarget) {
                        en.slowTicks = Math.max(en.slowTicks, 60);
                    }
                    if (vm != null) {
                        vm.spawnHeroEffect("ranger", "hit_spark_" + tierId, 3, 2, en.x + 24, en.y + 24, 2, false, true);
                        String txt = a.deadeyeCrit ? ("DEADEYE! -" + dealt)
                                : (markCrit ? ("MARK! -" + dealt) : ("-" + dealt));
                        Color colTxt = (a.deadeyeCrit || markCrit) ? new Color(255, 228, 96)
                                : (a.overcharged ? new Color(142, 255, 192) : Color.WHITE);
                        vm.spawnText(en.x + 24, en.y + 4, txt, colTxt, a.deadeyeCrit || markCrit || a.overcharged, true);
                    }
                }
                if (a.pierceRemaining > 0) {
                    a.pierceRemaining--;
                } else {
                    a.alive = false;
                    return;
                }
            }
        }
    }

    private void updateTraps(boolean mineSpace) {
        Iterator<BriarTrap> it = traps.iterator();
        while (it.hasNext()) {
            BriarTrap t = it.next();
            if (t.mineSpace != mineSpace) continue;
            t.ticks++;
            if (!t.alive || t.ticks >= t.maxTicks) {
                it.remove();
                continue;
            }
            if (t.ticks < 6) continue; // brief drop-in beat

            double trigRad = t.overcharged ? 56.0 : 44.0;
            boolean triggered = false;
            if (mineSpace) {
                if (gp.mine != null && gp.mine.currentFloor != null) {
                    for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
                        if (en.alive && Math.hypot((en.x + 24) - t.x, (en.y + 24) - t.y) <= trigRad) {
                            triggered = true;
                            break;
                        }
                    }
                }
            } else {
                for (Entity m : gp.monster[gp.currentMap]) {
                    if (m != null && m.alive && !m.dying
                            && Math.hypot((m.worldx + 24) - t.x, (m.worldy + 24) - t.y) <= trigRad) {
                        triggered = true;
                        break;
                    }
                }
            }

            if (triggered) {
                detonateTrap(t);
                t.alive = false;
                it.remove();
            }
        }
    }

    private void detonateTrap(BriarTrap t) {
        trapsSnappedCount++;
        double snapRad = t.overcharged ? 86.0 : 66.0;
        int rootTicks = t.overcharged ? 120 : 95;
        CombatVfxManager vm = vfx();
        if (vm != null) {
            vm.spawnHeroEffect("ranger", "trap_snap", 5, 4, t.x, t.y, t.overcharged ? 3 : 2, false, t.mineSpace);
            vm.triggerShake(5, t.overcharged ? 4 : 3);
        }
        gp.playSE(11);

        int hits = 0;
        if (t.mineSpace) {
            if (gp.mine != null && gp.mine.currentFloor != null) {
                for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
                    if (!en.alive) continue;
                    if (Math.hypot((en.x + 24) - t.x, (en.y + 24) - t.y) <= snapRad) {
                        boolean markCrit = en.markTicks > 0;
                        int raw = markCrit ? Math.max(t.damage + 2, (int) Math.round(t.damage * 1.30)) : t.damage;
                        int dealt = gp.mine.damageMineEnemy(en, raw, null, rootTicks);
                        en.markTicks = Math.max(en.markTicks, MARK_DURATION);
                        if (dealt > 0) {
                            hits++;
                            if (markCrit) markCritCount++;
                            if (vm != null) {
                                vm.spawnText(en.x + 24, en.y + 2, "SNARED! -" + dealt,
                                        new Color(144, 255, 162), true, true);
                            }
                        }
                    }
                }
            }
        } else {
            Entity[] monsters = gp.monster[gp.currentMap];
            for (int i = 0; i < monsters.length; i++) {
                Entity m = monsters[i];
                if (m == null || !m.alive || m.dying) continue;
                if (Math.hypot((m.worldx + 24) - t.x, (m.worldy + 24) - t.y) <= snapRad) {
                    boolean markCrit = m.markTicks > 0;
                    int raw = markCrit ? Math.max(t.damage + 2, (int) Math.round(t.damage * 1.30)) : t.damage;
                    int dealt = gp.player.damageMonsterSkill(i, m, raw, null, true, rootTicks);
                    m.markTicks = Math.max(m.markTicks, MARK_DURATION);
                    if (dealt > 0) {
                        hits++;
                        if (markCrit) markCritCount++;
                        if (vm != null) {
                            vm.spawnText(m.worldx + 24, m.worldy + 2, "SNARED! -" + dealt,
                                    new Color(144, 255, 162), true, false);
                        }
                    }
                }
            }
        }
        if (hits > 0) {
            addFocus(14);
        }
    }

    private void updateArrowRains(boolean mineSpace) {
        Iterator<ArrowRainStrike> it = rains.iterator();
        while (it.hasNext()) {
            ArrowRainStrike r = it.next();
            if (r.mineSpace != mineSpace) continue;
            r.ticks++;
            boolean isWaveTick = (r.ticks == 10 || r.ticks == 22 || r.ticks == 34 || (r.overcharged && r.ticks == 46));
            if (isWaveTick) {
                triggerArrowRainWave(r);
            }
            if (r.ticks >= r.maxTicks) {
                r.alive = false;
                it.remove();
            }
        }
    }

    private void triggerArrowRainWave(ArrowRainStrike r) {
        rainWavesCount++;
        String tierId = CombatSpriteBank.rangerTierId(r.tierIdx);
        double rad = r.overcharged ? 92.0 : 74.0;
        CombatVfxManager vm = vfx();
        if (vm != null) {
            vm.spawnHeroEffect("ranger", "rain_arrow_" + tierId, 3, 2, r.x, r.y - 26, r.overcharged ? 3 : 2, false, r.mineSpace);
            vm.spawnHeroEffect("ranger", "rain_impact_" + tierId, 4, 3, r.x, r.y, r.overcharged ? 3 : 2, false, r.mineSpace);
            vm.triggerShake(3, r.overcharged ? 3 : 2);
        }
        gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);

        int hits = 0;
        if (r.mineSpace) {
            if (gp.mine != null && gp.mine.currentFloor != null) {
                for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
                    if (!en.alive) continue;
                    if (Math.hypot((en.x + 24) - r.x, (en.y + 24) - r.y) <= rad) {
                        boolean markCrit = en.markTicks > 0;
                        int raw = markCrit ? Math.max(r.waveDamage + 2, (int) Math.round(r.waveDamage * 1.30)) : r.waveDamage;
                        int dealt = gp.mine.damageMineEnemy(en, raw, null, 0);
                        en.markTicks = Math.max(en.markTicks, MARK_DURATION);
                        if (dealt > 0) {
                            hits++;
                            if (markCrit) markCritCount++;
                            if (vm != null) {
                                vm.spawnText(en.x + 24, en.y + 2, (markCrit ? "MARK! -" : "-") + dealt,
                                        markCrit ? new Color(255, 228, 96) : Color.WHITE, markCrit, true);
                            }
                        }
                    }
                }
            }
        } else {
            Entity[] monsters = gp.monster[gp.currentMap];
            for (int i = 0; i < monsters.length; i++) {
                Entity m = monsters[i];
                if (m == null || !m.alive || m.dying) continue;
                if (Math.hypot((m.worldx + 24) - r.x, (m.worldy + 24) - r.y) <= rad) {
                    boolean markCrit = m.markTicks > 0;
                    int raw = markCrit ? Math.max(r.waveDamage + 2, (int) Math.round(r.waveDamage * 1.30)) : r.waveDamage;
                    int dealt = gp.player.damageMonsterSkill(i, m, raw, null, markCrit, 0);
                    m.markTicks = Math.max(m.markTicks, MARK_DURATION);
                    if (dealt > 0) {
                        hits++;
                        if (markCrit) markCritCount++;
                        if (vm != null) {
                            vm.spawnText(m.worldx + 24, m.worldy + 2, (markCrit ? "MARK! -" : "-") + dealt,
                                    markCrit ? new Color(255, 228, 96) : Color.WHITE, markCrit, false);
                        }
                    }
                }
            }
        }
        if (hits > 0) {
            addFocus(6);
        }
    }

    // =========================================================================
    // LIVE COMBAT POSE & RENDERING (STRICT INTEGER NEAREST-NEIGHBOR)
    // =========================================================================

    public HeroSpriteRenderer.CombatPose getActiveCombatPose(boolean inMine) {
        if (!isRangerActive()) {
            return HeroSpriteRenderer.CombatPose.IDLE;
        }
        if (aiming && aimInMine == inMine) {
            return HeroSpriteRenderer.CombatPose.BOW_DRAW;
        }
        if (activeSkill != ActiveSkill.NONE && skillInMine == inMine) {
            switch (activeSkill) {
                case VAULT_SHOT:
                    return (skillTicks <= 4) ? HeroSpriteRenderer.CombatPose.BOW_DRAW
                            : (skillTicks <= 14 ? HeroSpriteRenderer.CombatPose.BOW_RELEASE : HeroSpriteRenderer.CombatPose.IDLE);
                case PIERCING_GALE:
                    if (skillTicks <= 9) return HeroSpriteRenderer.CombatPose.BOW_DRAW;
                    if (skillTicks <= 17) return HeroSpriteRenderer.CombatPose.BOW_RELEASE;
                    return HeroSpriteRenderer.CombatPose.IDLE;
                case BRIAR_SNARE:
                    return (skillTicks <= 10) ? HeroSpriteRenderer.CombatPose.STRIKE : HeroSpriteRenderer.CombatPose.IDLE;
                case ARROW_RAIN:
                    return (skillTicks <= 16) ? HeroSpriteRenderer.CombatPose.BOW_SKY : HeroSpriteRenderer.CombatPose.BOW_RELEASE;
                case EAGLE_EYE:
                    return (skillTicks <= 14) ? HeroSpriteRenderer.CombatPose.BOW_SKY : HeroSpriteRenderer.CombatPose.IDLE;
                default:
                    break;
            }
        }
        if (releasePoseTicks > 0) {
            return HeroSpriteRenderer.CombatPose.BOW_RELEASE;
        }

        boolean shooting = inMine ? (gp.mine != null && gp.mine.swingTicks > 0) : gp.player.attacking;
        if (shooting) {
            int tick = inMine ? (gp.mine.swingTotalTicks - gp.mine.swingTicks + 1) : gp.player.spriteCounter;
            int windup = currentShotWindup();
            if (tick <= windup) {
                return (comboStep == 3) ? HeroSpriteRenderer.CombatPose.BOW_DRAW : HeroSpriteRenderer.CombatPose.STRIKE;
            }
            return HeroSpriteRenderer.CombatPose.BOW_RELEASE;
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
            // 1. Armed Briar Snare Traps on ground
            int tf = 1 + (int) ((gp.frameCount / 10) % 2);
            BufferedImage trapImg = CombatSpriteBank.loadRangerVfx("trap_armed_" + tf);
            if (trapImg != null) {
                for (BriarTrap t : traps) {
                    if (!t.alive || t.mineSpace != mineSpace) continue;
                    int sx = vm.toScreenX(t.x, mineSpace, originX);
                    int sy = vm.toScreenY(t.y, mineSpace, originY);
                    CombatSpriteBank.drawCenteredNearest(g2, trapImg, sx, sy, t.overcharged ? 3 : 2);
                }
            }
            // 2. Arrow Rain Ground Strike Zone Reticles
            for (ArrowRainStrike r : rains) {
                if (!r.alive || r.mineSpace != mineSpace) continue;
                int rf = 1 + ((r.ticks / 4) % 4);
                BufferedImage zoneImg = CombatSpriteBank.loadRangerVfx("rain_zone_" + rf);
                if (zoneImg != null) {
                    int sx = vm.toScreenX(r.x, mineSpace, originX);
                    int sy = vm.toScreenY(r.y, mineSpace, originY);
                    CombatSpriteBank.drawCenteredNearest(g2, zoneImg, sx, sy, r.overcharged ? 3 : 2);
                }
            }
            return;
        }

        // Over-entity pass: Flying Standard & Piercing Gale Arrows
        for (ArrowProjectile a : arrows) {
            if (!a.alive || a.mineSpace != mineSpace) continue;
            String tierId = CombatSpriteBank.rangerTierId(a.tierIdx);
            String spriteName;
            if (a.piercingVisual) {
                int f = 1 + ((a.ticks / 2) % 3);
                spriteName = "pierce_" + tierId + "_" + a.dir + "_" + f;
            } else {
                int f = 1 + ((a.ticks / 3) % 2);
                spriteName = "arrow_" + tierId + "_" + a.dir + "_" + f;
            }
            BufferedImage img = CombatSpriteBank.loadRangerVfx(spriteName);
            if (img == null) continue;
            int sx = vm.toScreenX(a.x, mineSpace, originX);
            int sy = vm.toScreenY(a.y, mineSpace, originY);
            int sc = (a.piercingVisual && a.overcharged) ? 3 : 2;
            CombatSpriteBank.drawCenteredNearest(g2, img, sx, sy, sc);
        }
    }

    /** Returns the current Deadeye charge ring frame (1..4; 4 = bright golden Perfect Release sweet spot!). */
    public int getAimRingFrame() {
        if (!aiming) return 1;
        if (aimTicks >= PERFECT_MIN_TICKS && aimTicks <= PERFECT_MAX_TICKS) return 4;
        if (aimTicks > PERFECT_MAX_TICKS) return 3;
        if (aimTicks >= 10) return 3;
        if (aimTicks >= 5) return 2;
        return 1;
    }

    // =========================================================================
    // INTERNAL TARGETING, MOTION & MARKING HELPERS
    // =========================================================================

    private double[] resolveArrowRainTarget(boolean inMine, String dir) {
        double px = (inMine ? gp.mine.playerX : gp.player.worldx) + 24.0;
        double py = (inMine ? gp.mine.playerY : gp.player.worldy) + 24.0;
        double[] uv = dirUnit(dir);
        double bestX = px + uv[0] * 120.0;
        double bestY = py + uv[1] * 120.0;
        double bestDist = 240.0;

        if (inMine && gp.mine != null && gp.mine.currentFloor != null) {
            for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
                if (!en.alive) continue;
                double ex = en.x + 24.0, ey = en.y + 24.0;
                double d = Math.hypot(ex - px, ey - py);
                double dot = ((ex - px) * uv[0] + (ey - py) * uv[1]);
                if (dot > 12.0 && d < bestDist) {
                    bestDist = d;
                    bestX = ex;
                    bestY = ey;
                }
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
            if (dot > 12.0 && d < bestDist) {
                bestDist = d;
                bestX = mx;
                bestY = my;
            }
        }
        return new double[]{bestX, bestY};
    }

    private void markAllInRadius(double cx, double cy, double radius, int duration, boolean inMine) {
        if (inMine && gp.mine != null && gp.mine.currentFloor != null) {
            for (MineFloor.MineEnemy en : gp.mine.currentFloor.enemies) {
                if (en.alive && Math.hypot((en.x + 24) - cx, (en.y + 24) - cy) <= radius) {
                    en.markTicks = Math.max(en.markTicks, duration);
                }
            }
            return;
        }
        for (Entity m : gp.monster[gp.currentMap]) {
            if (m != null && m.alive && !m.dying
                    && Math.hypot((m.worldx + 24) - cx, (m.worldy + 24) - cy) <= radius) {
                m.markTicks = Math.max(m.markTicks, duration);
            }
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

    private static String oppositeDir(String dir) {
        switch (CombatSpriteBank.normalizeDir(dir)) {
            case "up": return "down";
            case "down": return "up";
            case "left": return "right";
            default: return "left";
        }
    }
}
