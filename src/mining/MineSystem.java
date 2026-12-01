package mining;

import entity.Entity;
import entity.Player;
import java.awt.Color;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import my2dgame.Gamepanel;
import objectclass.objCoal;
import objectclass.objCopperOre;
import objectclass.objGeode;
import objectclass.objGoldOre;
import objectclass.objIronOre;
import objectclass.objLooseStone;
import objectclass.objMineGear;
import objectclass.objMineGem;
import systems.SkillSystem;

/**
 * Interactive real-time Multi-Floor Mine (Floors 1..30) & 5-Floor Elevator controller
 * modeled on StardewValley.Locations.MineShaft (REA ref: ev_3ff1a518...).
 */
public class MineSystem {
    private final Gamepanel gp;
    public MineFloor currentFloor = null;
    public boolean elevatorMenuOpen = false;
    public int elevatorCursor = 0;

    // Real-time player position inside the 16x12 mine chamber (48px tile space)
    public double playerX = MineFloor.SPAWN_COL * 48.0;
    public double playerY = MineFloor.SPAWN_ROW * 48.0;
    public String playerDir = "down";
    public int swingTicks = 0;
    public int swingTotalTicks = 12;
    public int swingCooldown = 0;
    public int dodgeTicks = 0;
    public int dodgeCooldown = 0;
    public String dodgeDir = "down";

    // Persisted mine progression
    public int highestFloorReached = 0;
    public final Set<Integer> claimedMilestoneFloors = new HashSet<>();
    public int rocksBroken = 0;
    public int laddersFound = 0;
    public int geodesCracked = 0;
    public int geodeCrackSeedCounter = 0;

    public MineSystem(Gamepanel gp) {
        this.gp = gp;
    }

    public void reset() {
        currentFloor = null;
        elevatorMenuOpen = false;
        elevatorCursor = 0;
        highestFloorReached = 0;
        claimedMilestoneFloors.clear();
        rocksBroken = 0;
        laddersFound = 0;
        geodesCracked = 0;
        geodeCrackSeedCounter = 0;
    }

    /** Returns unlocked elevator stops: always Floor 1 plus every multiple of 5 <= highestFloorReached. */
    public List<Integer> getUnlockedElevatorFloors() {
        List<Integer> stops = new ArrayList<>();
        stops.add(1);
        for (int f = 5; f <= MineFloor.MAX_FLOOR; f += 5) {
            if (highestFloorReached >= f) {
                stops.add(f);
            }
        }
        return stops;
    }

    public boolean isElevatorFloorUnlocked(int floor) {
        if (floor == 1) return true;
        return floor % 5 == 0 && floor >= 5 && floor <= MineFloor.MAX_FLOOR && highestFloorReached >= floor;
    }

    /** Opens the Mine Elevator picker (or enters Floor 1 directly if no elevator stops yet). */
    public void openMineEntrance() {
        gp.gameState = gp.mineState;
        if (highestFloorReached >= 5) {
            elevatorMenuOpen = true;
            elevatorCursor = 0;
        } else {
            enterFloor(1);
        }
    }

    /** Enters the specified floor deterministically seeded by (dayNumber, floorNumber). */
    public MineFloor enterFloor(int floorNumber) {
        int clamped = Math.max(1, Math.min(MineFloor.MAX_FLOOR, floorNumber));
        boolean newlyUnlockedElevator = (clamped % 5 == 0) && (highestFloorReached < clamped);
        if (clamped > highestFloorReached) {
            highestFloorReached = clamped;
        }
        boolean claimed = claimedMilestoneFloors.contains(clamped);
        currentFloor = MineFloor.generate(clamped, gp.dayNumber, claimed);
        elevatorMenuOpen = false;
        playerX = MineFloor.SPAWN_COL * 48.0;
        playerY = MineFloor.SPAWN_ROW * 48.0;
        playerDir = "down";
        swingTicks = 0;
        swingTotalTicks = 12;
        swingCooldown = 0;
        dodgeTicks = 0;
        dodgeCooldown = 0;
        if (gp.fighterCombat != null) {
            gp.fighterCombat.vfx.clearSpace(true);
            gp.fighterCombat.guarding = false;
            gp.fighterCombat.guardTicks = 0;
        }
        if (gp.rangerCombat != null) {
            gp.rangerCombat.clearMineSpace();
        }
        if (gp.scholarCombat != null) {
            gp.scholarCombat.clearMineSpace();
        }
        if (gp.wandererCombat != null) {
            gp.wandererCombat.clearMineSpace();
        }
        if (gp.lifeVfx != null) {
            gp.lifeVfx.clearSpace(true);
        }
        if (gp.bombs != null) {
            gp.bombs.clearSpace(true);
        }
        gp.gameState = gp.mineState;

        if (newlyUnlockedElevator) {
            gp.ui.addMessage("Mine Elevator Unlocked: Floor " + clamped + "!", new Color(255, 224, 86));
        } else {
            gp.ui.addMessage("Entered Mine Floor " + clamped + " — " + currentFloor.getStratumName(),
                    new Color(168, 224, 255));
        }
        gp.player.fieldJournal.recordMineFloorReached(highestFloorReached);
        return currentFloor;
    }

    public void exitMine() {
        elevatorMenuOpen = false;
        currentFloor = null;
        if (gp.fighterCombat != null) {
            gp.fighterCombat.vfx.clearSpace(true);
            gp.fighterCombat.guarding = false;
            gp.fighterCombat.guardTicks = 0;
        }
        if (gp.rangerCombat != null) {
            gp.rangerCombat.clearMineSpace();
        }
        if (gp.scholarCombat != null) {
            gp.scholarCombat.clearMineSpace();
        }
        if (gp.wandererCombat != null) {
            gp.wandererCombat.clearMineSpace();
        }
        if (gp.lifeVfx != null) {
            gp.lifeVfx.clearSpace(true);
        }
        if (gp.bombs != null) {
            gp.bombs.clearSpace(true);
        }
        gp.gameState = gp.playState;
        gp.ui.addMessage("Returned to the surface.", new Color(188, 232, 188));
    }

    public boolean startMineDodge() {
        if (elevatorMenuOpen || currentFloor == null || dodgeTicks > 0 || dodgeCooldown > 0) return false;
        dodgeTicks = 12;
        dodgeCooldown = 28;
        dodgeDir = playerDir;
        if (gp.fighterCombat != null) {
            gp.fighterCombat.guarding = false;
            gp.fighterCombat.guardTicks = 0;
            if (gp.fighterCombat.isFighterActive()) {
                gp.fighterCombat.vfx.spawnEffect("dash_dust", 3, 3, playerX + 24, playerY + 42, 2, true, true);
            } else if (gp.rangerCombat != null && gp.rangerCombat.isRangerActive()) {
                gp.fighterCombat.vfx.spawnHeroEffect("ranger", "vault_gust", 3, 3, playerX + 24, playerY + 40, 2, true, true);
            } else if (gp.scholarCombat != null && gp.scholarCombat.isScholarActive()) {
                gp.fighterCombat.vfx.spawnHeroEffect("scholar",
                        "cast_flash_" + combat.CombatSpriteBank.scholarTierId(gp.scholarCombat.getWeaponTierIndex()),
                        3, 2, playerX + 24, playerY + 34, 2, true, true);
            } else if (gp.wandererCombat != null && gp.wandererCombat.isWandererActive()) {
                gp.fighterCombat.vfx.spawnHeroEffect("wanderer", "shadow_poof", 4, 2, playerX + 24, playerY + 34, 2, true, true);
            }
        }
        if (gp.rangerCombat != null) {
            gp.rangerCombat.aiming = false;
            gp.rangerCombat.aimTicks = 0;
        }
        if (gp.scholarCombat != null) {
            gp.scholarCombat.barrierActive = false;
            gp.scholarCombat.barrierTicks = 0;
        }
        if (gp.wandererCombat != null) {
            gp.wandererCombat.veilActive = false;
            gp.wandererCombat.veilTicks = 0;
        }
        return true;
    }

    public boolean wouldCollide(double wx, double wy) {
        return collidesWithFloor(wx, wy);
    }

    /** Updates real-time movement, enemy patrols, and cooldowns at 60 Hz while inside mineState. */
    public void update() {
        if (elevatorMenuOpen || currentFloor == null) return;
        if (swingTicks > 0) {
            swingTicks--;
            if (swingTicks == 0) {
                if (gp.fighterCombat != null && gp.fighterCombat.isFighterActive()) {
                    gp.fighterCombat.onComboSwingFinished();
                } else if (gp.rangerCombat != null && gp.rangerCombat.isRangerActive()) {
                    gp.rangerCombat.onBowShotFinished();
                } else if (gp.scholarCombat != null && gp.scholarCombat.isScholarActive()) {
                    gp.scholarCombat.onWandCastFinished();
                } else if (gp.wandererCombat != null && gp.wandererCombat.isWandererActive()) {
                    gp.wandererCombat.onFlurryStepFinished();
                }
            }
        }
        if (swingCooldown > 0) swingCooldown--;
        if (dodgeCooldown > 0) dodgeCooldown--;
        if (gp.player.savageRingTicks > 0) gp.player.savageRingTicks--;
        if (gp.player.invincible) {
            gp.player.invinciblecount++;
            if (gp.player.invinciblecount > entity.Player.HURT_IFRAME_TICKS) {
                gp.player.invincible = false;
                gp.player.invinciblecount = 0;
            }
        }

        if (dodgeTicks > 0) {
            dodgeTicks--;
            boolean ghostHero = (gp.fighterCombat != null && gp.fighterCombat.isFighterActive())
                    || (gp.rangerCombat != null && gp.rangerCombat.isRangerActive())
                    || (gp.scholarCombat != null && gp.scholarCombat.isScholarActive())
                    || (gp.wandererCombat != null && gp.wandererCombat.isWandererActive());
            if (gp.fighterCombat != null && ghostHero && (dodgeTicks == 10 || dodgeTicks == 6)) {
                gp.fighterCombat.vfx.spawnGhost(playerX, playerY, dodgeDir, 1,
                        entity.HeroSpriteRenderer.CombatPose.IDLE, true);
            }
            double ddx = "left".equals(dodgeDir) ? -10 : ("right".equals(dodgeDir) ? 10 : 0);
            double ddy = "up".equals(dodgeDir) ? -10 : ("down".equals(dodgeDir) ? 10 : 0);
            if (!collidesWithFloor(playerX + ddx, playerY + ddy)) {
                playerX += ddx;
                playerY += ddy;
            }
        } else if ((gp.fighterCombat != null && gp.fighterCombat.isBusyInSkill())
                || (gp.rangerCombat != null && gp.rangerCombat.isBusyInSkill())
                || (gp.scholarCombat != null && gp.scholarCombat.isBusyInSkill())
                || (gp.wandererCombat != null && gp.wandererCombat.isBusyInSkill())) {
            // Skill state machine drives movement
        } else if ((gp.fighterCombat != null && gp.fighterCombat.isGuarding())
                || (gp.rangerCombat != null && gp.rangerCombat.isAiming())
                || (gp.scholarCombat != null && gp.scholarCombat.isBarrierActive())
                || (gp.wandererCombat != null && gp.wandererCombat.isVeilActive())) {
            if (gp.keyH.upPressed) playerDir = "up";
            else if (gp.keyH.downPressed) playerDir = "down";
            else if (gp.keyH.leftPressed) playerDir = "left";
            else if (gp.keyH.rightPressed) playerDir = "right";
        } else {
            // Player movement via KeyHandler flags (includes Eagle Eye + Savage Ring read-time speed!)
            int spd = Math.max(3, gp.player.getEffectiveMoveSpeed());
            double dx = 0, dy = 0;
            if (gp.keyH.upPressed) { dy -= spd; playerDir = "up"; }
            else if (gp.keyH.downPressed) { dy += spd; playerDir = "down"; }
            else if (gp.keyH.leftPressed) { dx -= spd; playerDir = "left"; }
            else if (gp.keyH.rightPressed) { dx += spd; playerDir = "right"; }

            if (dx != 0 || dy != 0) {
                double nx = playerX + dx;
                double ny = playerY + dy;
                if (!collidesWithFloor(nx, ny)) {
                    playerX = nx;
                    playerY = ny;
                }
            }
        }

        for (MineFloor.MineRock rk : currentFloor.rocks) {
            if (rk.shakeTicks > 0) rk.shakeTicks--;
        }

        // Update mine enemies (gentle chase + contact damage + stun + Fighter Guard/Parry!)
        for (MineFloor.MineEnemy en : currentFloor.enemies) {
            if (!en.alive) continue;
            if (en.hurtTicks > 0) en.hurtTicks--;
            if (en.hitCooldown > 0) en.hitCooldown--;
            if (en.markTicks > 0) en.markTicks--;
            if (en.slowTicks > 0) en.slowTicks--;
            if (en.freezeTicks > 0) en.freezeTicks--;
            if (en.resonanceTicks > 0) en.resonanceTicks--;
            if (en.stunTicks > 0) {
                en.stunTicks--;
                continue;
            }
            double ex = playerX - en.x;
            double ey = playerY - en.y;
            double dist = Math.hypot(ex, ey);
            if (dist > 6.0 && dist < 240.0) {
                double step = (1.1 + currentFloor.stratum * 0.25) * (en.slowTicks > 0 ? 0.5 : 1.0);
                double enx = en.x + (ex / dist) * step;
                double eny = en.y + (ey / dist) * step;
                if (!collidesWithFloor(enx, eny)) {
                    en.x = enx;
                    en.y = eny;
                }
            }
            boolean vaultInv = gp.rangerCombat != null && gp.rangerCombat.isVaultInvincible();
            boolean blinkInv = gp.scholarCombat != null && gp.scholarCombat.isBlinkInvincible();
            boolean assnInv = gp.wandererCombat != null && gp.wandererCombat.isSkillInvincible();
            if (dist < 28.0 && en.hitCooldown == 0 && !gp.player.invincible && dodgeTicks == 0 && !vaultInv && !blinkInv && !assnInv) {
                String kDir = Math.abs(ex) >= Math.abs(ey) ? (ex >= 0 ? "right" : "left") : (ey >= 0 ? "down" : "up");
                if (gp.fighterCombat != null) {
                    combat.FighterCombatSystem.GuardOutcome outcome =
                            gp.fighterCombat.evaluateIncomingHit(en, en.attack, kDir, true);
                    if (outcome == combat.FighterCombatSystem.GuardOutcome.PARRIED) {
                        en.hitCooldown = 60;
                        continue;
                    }
                    if (outcome == combat.FighterCombatSystem.GuardOutcome.BLOCKED) {
                        en.hitCooldown = 50;
                        if (gp.player.life <= 0) {
                            gp.player.life = Math.max(1, gp.player.maxLife / 2);
                            exitMine();
                            gp.advanceDay(true);
                            return;
                        }
                        continue;
                    }
                }
                if (gp.scholarCombat != null) {
                    combat.ScholarCombatSystem.BarrierOutcome sOutcome =
                            gp.scholarCombat.evaluateIncomingHit(en, en.attack, kDir, true);
                    if (sOutcome == combat.ScholarCombatSystem.BarrierOutcome.REFLECTED) {
                        en.hitCooldown = 60;
                        continue;
                    }
                    if (sOutcome == combat.ScholarCombatSystem.BarrierOutcome.WARDED) {
                        en.hitCooldown = 50;
                        if (gp.player.life <= 0) {
                            gp.player.life = Math.max(1, gp.player.maxLife / 2);
                            exitMine();
                            gp.advanceDay(true);
                            return;
                        }
                        continue;
                    }
                }
                if (gp.wandererCombat != null) {
                    combat.WandererCombatSystem.VeilEvaluation ve =
                            gp.wandererCombat.evaluateIncomingHit(en, en.attack, true);
                    if (ve.riposted) {
                        en.hitCooldown = 60;
                        continue;
                    }
                    if (ve.evaded) {
                        gp.player.life = Math.max(0, gp.player.life - ve.finalDamage);
                        en.hitCooldown = 50;
                        if (gp.player.life <= 0) {
                            gp.player.life = Math.max(1, gp.player.maxLife / 2);
                            exitMine();
                            gp.advanceDay(true);
                            return;
                        }
                        continue;
                    }
                }
                int dmg = Math.max(1, en.attack - (gp.player.defense / 2));
                gp.player.life = Math.max(0, gp.player.life - dmg);
                en.hitCooldown = 50;
                gp.ui.addMessage(en.name + " hit you! -" + dmg + " HP", new Color(255, 108, 108));
                if (gp.player.life <= 0) {
                    gp.player.life = Math.max(1, gp.player.maxLife / 2);
                    exitMine();
                    gp.advanceDay(true);
                    return;
                }
            }
        }
    }

    public int damageMineEnemy(MineFloor.MineEnemy en, int rawDamage, String hitDir, int stunTicks) {
        if (en == null || !en.alive || currentFloor == null) return 0;
        int dmg = Math.max(1, rawDamage);
        en.hp = Math.max(0, en.hp - dmg);
        en.hurtTicks = 10;
        if (stunTicks > 0) {
            en.stunTicks = Math.max(en.stunTicks, stunTicks);
        }
        if (hitDir != null) {
            double kx = "left".equals(hitDir) ? -14 : ("right".equals(hitDir) ? 14 : 0);
            double ky = "up".equals(hitDir) ? -14 : ("down".equals(hitDir) ? 14 : 0);
            if (!collidesWithFloor(en.x + kx, en.y + ky)) {
                en.x += kx;
                en.y += ky;
            }
        }
        gp.ui.addMessage(en.name + " -" + dmg, Color.WHITE);
        if (en.hp <= 0) {
            en.alive = false;
            gp.player.gainSkillXp(SkillSystem.COMBAT, en.xp);
            gp.player.onEnemySlain(null, en, true);
            int ec = Math.max(1, Math.min(MineFloor.COLS - 2, (int) Math.round(en.x / 48.0)));
            int er = Math.max(1, Math.min(MineFloor.ROWS - 2, (int) Math.round(en.y / 48.0)));
            if (currentFloor.trySpawnLadderAt(ec, er, getBestPickaxeTier(gp.player))) {
                laddersFound++;
                if (gp.lifeVfx != null) {
                    gp.lifeVfx.spawnLadderReveal(currentFloor.ladderCol, currentFloor.ladderRow);
                }
                gp.playSE(Sounclass.Sounds.SFX_FANFARE);
                gp.ui.addMessage("A Ladder Down appeared!", new Color(255, 224, 96));
            }
        }
        return dmg;
    }

    /** Performs a Pickaxe/Weapon swing or consumes food from active hotbar inside the mine. */
    public boolean triggerAction() {
        if (elevatorMenuOpen || currentFloor == null || swingCooldown > 0) return false;
        if ((gp.fighterCombat != null && gp.fighterCombat.isBusyInSkill())
                || (gp.rangerCombat != null && gp.rangerCombat.isBusyInSkill())
                || (gp.scholarCombat != null && gp.scholarCombat.isBusyInSkill())
                || (gp.wandererCombat != null && gp.wandererCombat.isBusyInSkill())) return false;
        Entity held = gp.player.getActiveHotbarItem();
        if (held instanceof objectclass.objBomb && gp.bombs != null) {
            if (gp.bombs.placeBombInMine(gp.player, (objectclass.objBomb) held) != null) {
                if (held.amount > 1) held.amount--;
                else gp.player.inventory.remove(gp.player.hotbarIndex);
                swingCooldown = 14;
                return true;
            }
            return false;
        }
        if (held != null && held.type == held.type_consumable) {
            if (held.use(gp.player)) {
                if (held.amount > 1) held.amount--;
                else gp.player.inventory.remove(gp.player.hotbarIndex);
                swingCooldown = 10;
                return true;
            }
            return false;
        }

        boolean rangerBow = gp.rangerCombat != null && gp.rangerCombat.isRangerActive()
                && (held == null || held.type == held.type_sword);
        if (rangerBow) {
            gp.rangerCombat.beginBowShot(true);
            swingTotalTicks = gp.rangerCombat.currentShotTotal();
            swingTicks = swingTotalTicks;
            swingCooldown = Math.max(10, gp.rangerCombat.currentShotWindup() + 5);
            gp.rangerCombat.triggerBowVolleyShot(playerDir, true);
            return true;
        }
        boolean scholarWand = gp.scholarCombat != null && gp.scholarCombat.isScholarActive()
                && (held == null || held.type == held.type_sword);
        if (scholarWand) {
            gp.scholarCombat.beginWandCast(true);
            swingTotalTicks = gp.scholarCombat.currentCastTotal();
            swingTicks = swingTotalTicks;
            swingCooldown = Math.max(14, gp.scholarCombat.currentCastWindup() + 8);
            gp.scholarCombat.triggerWandCastProjectile(playerDir, true);
            return true;
        }
        boolean wandererBlades = gp.wandererCombat != null && gp.wandererCombat.isWandererActive()
                && (held == null || held.type == held.type_sword);
        if (wandererBlades) {
            gp.wandererCombat.beginFlurryStep(true);
            swingTotalTicks = gp.wandererCombat.currentFlurryTotal();
            swingTicks = swingTotalTicks;
            swingCooldown = Math.max(7, gp.wandererCombat.currentFlurryWindup() + gp.wandererCombat.currentFlurryCooldown());
            gp.wandererCombat.executeFlurryStrike(playerDir, true, false);
            if (gp.wandererCombat.comboStep == 3) {
                gp.wandererCombat.executeFlurryStrike(playerDir, true, true);
            }
            return true;
        }

        boolean fighterBlade = gp.fighterCombat != null && gp.fighterCombat.isFighterActive()
                && (held == null || held.type == held.type_sword);
        if (fighterBlade) {
            gp.fighterCombat.guarding = false;
            gp.fighterCombat.guardTicks = 0;
            gp.fighterCombat.beginHeavyComboStep(true);
            swingTotalTicks = gp.fighterCombat.currentSwingTotal();
            swingTicks = swingTotalTicks;
            swingCooldown = Math.max(12, gp.fighterCombat.currentSwingActiveEnd());
            gp.fighterCombat.triggerComboSlashVfx(playerDir, true);
        } else {
            swingTotalTicks = 14;
            swingTicks = 14;
            swingCooldown = 14;
            if (gp.lifeVfx != null && held != null && held.type == held.type_pickaxe) {
                gp.lifeVfx.spawnPickCleave(playerDir, playerX, playerY, true);
            } else if (gp.lifeVfx != null && held != null && held.type == held.type_axe) {
                gp.lifeVfx.spawnPickCleave(playerDir, playerX, playerY, true);
            }
        }
        gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);

        int[] target = getFacingTile();
        int tc = target[0], tr = target[1];

        // 1. Check mine enemies in front of player
        Rectangle hitBox = new Rectangle(tc * 48 - 10, tr * 48 - 10, 68, 68);
        boolean hitEnemy = false;
        for (MineFloor.MineEnemy en : currentFloor.enemies) {
            if (!en.alive) continue;
            Rectangle eBox = new Rectangle((int) en.x + 6, (int) en.y + 6, 36, 36);
            if (hitBox.intersects(eBox)) {
                double mult = fighterBlade ? gp.fighterCombat.currentComboDamageMultiplier() : 1.0;
                int dmg = Math.max(2, (int) Math.round(gp.player.getAttack() * mult));
                int stun = (fighterBlade && gp.fighterCombat.comboStep == 3) ? 28 : 0;
                int dealt = damageMineEnemy(en, dmg, playerDir, stun);
                hitEnemy = true;
                if (fighterBlade && dealt > 0) {
                    int step = gp.fighterCombat.comboStep;
                    gp.fighterCombat.addFury(step == 3 ? 16 : (step == 2 ? 10 : 8));
                    String tierId = combat.CombatSpriteBank.tierId(gp.fighterCombat.getWeaponTierIndex());
                    gp.fighterCombat.vfx.spawnEffect("hit_spark_" + tierId, 3, 2, en.x + 24, en.y + 24, 2, false, true);
                    gp.fighterCombat.vfx.triggerShake(step == 3 ? 5 : 3, step == 3 ? 4 : 2);
                    gp.fighterCombat.vfx.spawnText(en.x + 24, en.y + 4,
                            (step == 3 ? "CRUSH! -" : "-") + dealt,
                            step == 3 ? new Color(255, 198, 92) : Color.WHITE, step == 3, true);
                }
            }
        }
        if (hitEnemy) return true;

        // 2. Check rock / ore vein / supply crate at facing tile
        MineFloor.MineRock rock = currentFloor.getRockAt(tc, tr);
        if (rock != null) {
            return strikeRock(gp.player, held, rock);
        }
        return true;
    }

    /** Strikes a specific MineRock with the given tool (enforcing Pickaxe tier gating cleanly). */
    public boolean strikeRock(Player player, Entity tool, MineFloor.MineRock rock) {
        if (rock == null || !rock.alive || currentFloor == null) return false;
        rock.shakeTicks = 8;

        // Supply crates can be broken with any sword, axe, or pickaxe
        boolean isCrate = rock.kind == MineFloor.RockKind.SUPPLY_CRATE;
        if (!isCrate) {
            if (tool == null || tool.type != tool.type_pickaxe) {
                if (gp.lifeVfx != null) {
                    gp.lifeVfx.spawnMineRockHit(rock, true, currentFloor.stratum);
                }
                gp.ui.addMessage("Equip a Pickaxe to break mine rocks!", new Color(255, 196, 110));
                return false;
            }
            if (tool.toolTier < rock.requiredPickaxeTier) {
                if (gp.lifeVfx != null) {
                    gp.lifeVfx.spawnMineRockHit(rock, true, currentFloor.stratum);
                }
                String needed = rock.requiredPickaxeTier == 1 ? "Copper Pickaxe (Tier 1)" : "Iron Pickaxe (Tier 2)";
                gp.ui.addMessage("Clank! Needs " + needed + " to break " + rock.kind.name().replace('_', ' ') + ".",
                        new Color(255, 178, 96));
                return false;
            }
            player.spendStamina(2, SkillSystem.MINING);
            if (gp.gameState != gp.mineState) {
                return false; // exhausted pass-out
            }
        }

        int tier = tool != null ? tool.toolTier : 0;
        int dmg = isCrate ? 5 : (3 + tier * 3 + player.getEffectiveMiningLevel() / 2);
        rock.hp = Math.max(0, rock.hp - dmg);

        if (rock.hp <= 0) {
            rock.alive = false;
            rocksBroken++;
            if (gp.lifeVfx != null) {
                gp.lifeVfx.spawnMineRockBreak(rock, currentFloor.stratum);
            }
            grantRockLoot(player, rock);
            if (currentFloor.trySpawnLadderAt(rock.col, rock.row, Math.max(tier, getBestPickaxeTier(player)))) {
                laddersFound++;
                if (gp.lifeVfx != null) {
                    gp.lifeVfx.spawnLadderReveal(currentFloor.ladderCol, currentFloor.ladderRow);
                }
                gp.playSE(14);
                gp.ui.addMessage("Found a Ladder Down!", new Color(255, 224, 96));
            }
        } else if (gp.lifeVfx != null) {
            gp.lifeVfx.spawnMineRockHit(rock, false, currentFloor.stratum);
        }
        return true;
    }

    void grantRockLoot(Player player, MineFloor.MineRock rock) {
        int bonusOre = player.skills.getLevel(SkillSystem.MINING) >= 2 ? 1 : 0;
        if (gp.professions != null && gp.professions.has("miner")) {
            bonusOre += 1;
        }
        boolean geologist = gp.professions != null && gp.professions.has("geologist");
        int coalMult = (gp.professions != null && gp.professions.has("prospector")) ? 2 : 1;
        int geodeMult = (gp.professions != null && gp.professions.has("excavator")) ? 2 : 1;
        double luckVal = gp.luck != null ? gp.luck.getDailyLuck() : 0.0;
        double magnetBonus = player.getRingMagnetMineBonusChance();
        if (magnetBonus > 0.0 && currentFloor != null && currentFloor.nextUnit() < magnetBonus) {
            bonusOre += 1;
            if (gp.lifeVfx != null) {
                gp.lifeVfx.spawnMagnetSpark(rock.col * 48.0 + 24.0, rock.row * 48.0 + 20.0, true);
            }
        }
        switch (rock.kind) {
            case COPPER_VEIN:
                giveItem(player, new objCopperOre(gp), 2 + bonusOre);
                player.gainSkillXp(SkillSystem.MINING, 12);
                break;
            case IRON_VEIN:
                giveItem(player, new objIronOre(gp), 2 + bonusOre);
                player.gainSkillXp(SkillSystem.MINING, 16);
                break;
            case GOLD_VEIN:
                giveItem(player, new objGoldOre(gp), 2 + bonusOre);
                player.gainSkillXp(SkillSystem.MINING, 22);
                break;
            case DENSE_BOULDER:
                giveItem(player, new objLooseStone(gp), 4);
                giveItem(player, new objCoal(gp), 1 * coalMult);
                player.gainSkillXp(SkillSystem.MINING, 18);
                break;
            case VOLCANIC_BOULDER:
                giveItem(player, new objGoldOre(gp), 2);
                giveItem(player, new objCoal(gp), 2 * coalMult);
                player.gainSkillXp(SkillSystem.MINING, 24);
                break;
            case GEM_NODE: {
                String gemName = currentFloor.stratum == 0 ? objMineGem.AMETHYST
                        : (currentFloor.stratum == 1 ? objMineGem.FROST_CRYSTAL : objMineGem.RUBY);
                int gemQty = (geologist && currentFloor != null && currentFloor.nextInt(2) == 0) ? 2 : 1;
                giveItem(player, objMineGem.forName(gp, gemName), gemQty);
                player.gainSkillXp(SkillSystem.MINING, 20);
                break;
            }
            case SUPPLY_CRATE: {
                int r = currentFloor.nextInt(3);
                if (r == 0) giveItem(player, new objCoal(gp), 2 * coalMult);
                else if (r == 1) giveItem(player, new objGeode(gp), 1 * geodeMult);
                else giveItem(player, new objCopperOre(gp), 3 + (gp.professions != null && gp.professions.has("miner") ? 1 : 0));
                player.gainSkillXp(SkillSystem.MINING, 8);
                break;
            }
            case STONE:
            default:
                giveItem(player, new objLooseStone(gp), 2);
                if (currentFloor.nextInt(5) == 0) {
                    giveItem(player, new objCoal(gp), 1 * coalMult);
                } else if (currentFloor.nextInt(6) == 0
                        || (luckVal > 0.0 && currentFloor.nextUnit() < luckVal)) {
                    giveItem(player, new objGeode(gp), 1 * geodeMult);
                }
                player.gainSkillXp(SkillSystem.MINING, 6);
                break;
        }
    }

    /** Interacting ([Enter/E]) inside the mine: descend Ladder, open Milestone Chest, or climb Exit Ladder. */
    public boolean interact() {
        if (elevatorMenuOpen || currentFloor == null) return false;
        int pc = (int) Math.floor((playerX + 24.0) / 48.0);
        int pr = (int) Math.floor((playerY + 24.0) / 48.0);

        // 1. Near Milestone Chest (Floors 10, 20, 30)
        if (currentFloor.hasMilestoneChest && !currentFloor.milestoneChestOpened
                && Math.abs(pc - currentFloor.chestCol) <= 1 && Math.abs(pr - currentFloor.chestRow) <= 1) {
            return claimMilestoneChest(gp.player);
        }

        // 2. Near Ladder Down
        if (currentFloor.ladderSpawned
                && Math.abs(pc - currentFloor.ladderCol) <= 1 && Math.abs(pr - currentFloor.ladderRow) <= 1) {
            enterFloor(currentFloor.floorNumber + 1);
            return true;
        }

        // 3. Near Entry Ladder Up -> exit mine to surface
        if (Math.abs(pc - MineFloor.ENTRY_COL) <= 1 && Math.abs(pr - MineFloor.ENTRY_ROW) <= 1) {
            exitMine();
            return true;
        }
        return false;
    }

    public boolean claimMilestoneChest(Player player) {
        if (currentFloor == null || !currentFloor.hasMilestoneChest || currentFloor.milestoneChestOpened) {
            return false;
        }
        String rewardName;
        int bonusHp = 0;
        if (currentFloor.floorNumber == 10) {
            rewardName = objMineGear.STEEL_CUTLASS;
        } else if (currentFloor.floorNumber == 20) {
            rewardName = objMineGear.FROSTGUARD_SHIELD;
        } else {
            rewardName = objMineGear.EMBERBLADE;
            bonusHp = 2;
        }
        Entity reward = objMineGear.forName(gp, rewardName);
        if (reward == null) return false;
        if (!player.canObtainItem(reward)) {
            gp.ui.addMessage("Backpack full! Free a slot to claim " + rewardName + ".", new Color(255, 178, 96));
            return false;
        }
        if (bonusHp > 0) {
            player.maxLife += bonusHp;
            player.life = Math.min(player.maxLife, player.life + bonusHp);
        }
        currentFloor.milestoneChestOpened = true;
        claimedMilestoneFloors.add(currentFloor.floorNumber);
        if (gp.lifeVfx != null) {
            gp.lifeVfx.spawnMilestoneChestBurst(currentFloor.chestCol, currentFloor.chestRow, rewardName);
        }
        gp.playSE(14);
        gp.ui.addMessage("Floor " + currentFloor.floorNumber + " Chest: Obtained " + rewardName + "!",
                new Color(255, 224, 86));
        return true;
    }

    public int[] getFacingTile() {
        int col = (int) Math.floor((playerX + 24.0) / 48.0);
        int row = (int) Math.floor((playerY + 24.0) / 48.0);
        switch (playerDir) {
            case "up": row -= 1; break;
            case "down": row += 1; break;
            case "left": col -= 1; break;
            case "right": col += 1; break;
            default: row += 1; break;
        }
        return new int[]{col, row};
    }

    private boolean collidesWithFloor(double wx, double wy) {
        Rectangle box = new Rectangle((int) wx + 10, (int) wy + 18, 28, 24);
        int minC = box.x / 48;
        int maxC = (box.x + box.width) / 48;
        int minR = box.y / 48;
        int maxR = (box.y + box.height) / 48;
        for (int c = minC; c <= maxC; c++) {
            for (int r = minR; r <= maxR; r++) {
                if (c <= 0 || c >= MineFloor.COLS - 1 || r <= 0 || r >= MineFloor.ROWS - 1) return true;
                if (currentFloor.getRockAt(c, r) != null) return true;
                if (currentFloor.hasMilestoneChest && !currentFloor.milestoneChestOpened
                        && c == currentFloor.chestCol && r == currentFloor.chestRow) return true;
            }
        }
        return false;
    }

    private void giveItem(Player player, Entity item, int qty) {
        if (item == null || qty <= 0) return;
        item.amount = item.stackable ? qty : 1;
        player.canObtainItem(item);
    }

    int getBestPickaxeTier(Player player) {
        int best = 0;
        for (Entity e : player.inventory) {
            if (e != null && e.type == e.type_pickaxe) {
                best = Math.max(best, e.toolTier);
            }
        }
        return best;
    }

    public String serializeClaimedChests() {
        List<Integer> sorted = new ArrayList<>(claimedMilestoneFloors);
        Collections.sort(sorted);
        StringBuilder sb = new StringBuilder();
        for (Integer f : sorted) {
            if (sb.length() > 0) sb.append(',');
            sb.append(f);
        }
        return sb.toString();
    }

    public void deserializeClaimedChests(String data) {
        claimedMilestoneFloors.clear();
        if (data == null || data.isBlank()) return;
        for (String tok : data.split(",")) {
            try {
                claimedMilestoneFloors.add(Integer.parseInt(tok.trim()));
            } catch (NumberFormatException ignored) {
            }
        }
    }

    public String serializeStats() {
        return rocksBroken + "," + laddersFound + "," + geodesCracked + "," + geodeCrackSeedCounter;
    }

    public void deserializeStats(String data) {
        rocksBroken = 0;
        laddersFound = 0;
        geodesCracked = 0;
        geodeCrackSeedCounter = 0;
        if (data == null || data.isBlank()) return;
        String[] p = data.split(",");
        try {
            if (p.length > 0) rocksBroken = Integer.parseInt(p[0].trim());
            if (p.length > 1) laddersFound = Integer.parseInt(p[1].trim());
            if (p.length > 2) geodesCracked = Integer.parseInt(p[2].trim());
            if (p.length > 3) geodeCrackSeedCounter = Integer.parseInt(p[3].trim());
        } catch (NumberFormatException ignored) {
        }
    }
}
