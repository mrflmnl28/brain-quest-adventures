package monster;

import entity.Entity;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Random;
import my2dgame.Gamepanel;
import objectclass.objCoinBronze;

/**
 * Phase 1 real-time combat opponent with readable Hollowmere-style cadence:
 * PATROL -> WINDUP (visible telegraph) -> LUNGE -> RECOVERY (counter window) -> PATROL.
 */
public class Green_Slime extends Entity {
    public enum CombatState {
        PATROL,
        WINDUP,
        LUNGE,
        RECOVERY,
        STAGGER
    }

    public static final String monName = "Green Slime";
    public static final int BASE_SPEED = 1;
    public static final int LUNGE_SPEED = 7;
    public static final int AGGRO_RANGE_PX = 216; // ~4.5 tiles
    public static final int WINDUP_TICKS = 26;
    public static final int LUNGE_TICKS = 14;
    public static final int RECOVERY_TICKS = 36;
    public static final int STAGGER_TICKS = 14;
    public static final int POST_ATTACK_COOLDOWN_TICKS = 30;

    Gamepanel gp;
    public CombatState combatState = CombatState.PATROL;
    public int stateTicks = 0;
    public int attackCooldownTicks = 0;
    public int dropCount = 0;
    public boolean lungeHitPlayer = false;
    private final Random rng = new Random(17L);

    public Green_Slime(Gamepanel gp) {
        super(gp);

        this.gp = gp;
        type = type_monster;
        name = monName;
        speed = BASE_SPEED;
        maxLife = 30;
        life = maxLife;
        attack = 2;
        defense = 0;
        exp = 4;

        solidArea = new Rectangle(14, 26, 20, 20);
        solidAreax = solidArea.x;
        solidAreay = solidArea.y;
        solidArea.width = 20;
        solidArea.height = 20;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;

        getImage();
    }

    public void getImage() {
        up1 = setup("monsterpics/greenslime_down_1", gp.PlayerTileSize, gp.PlayerTileSize);
        up2 = setup("monsterpics/greenslime_down_2", gp.PlayerTileSize, gp.PlayerTileSize);
        down1 = setup("monsterpics/greenslime_down_1", gp.PlayerTileSize, gp.PlayerTileSize);
        down2 = setup("monsterpics/greenslime_down_2", gp.PlayerTileSize, gp.PlayerTileSize);
        left1 = setup("monsterpics/greenslime_down_1", gp.PlayerTileSize, gp.PlayerTileSize);
        left2 = setup("monsterpics/greenslime_down_2", gp.PlayerTileSize, gp.PlayerTileSize);
        right1 = setup("monsterpics/greenslime_down_1", gp.PlayerTileSize, gp.PlayerTileSize);
        right2 = setup("monsterpics/greenslime_down_2", gp.PlayerTileSize, gp.PlayerTileSize);
    }

    @Override
    public boolean isVulnerableToCounter() {
        return combatState == CombatState.RECOVERY || stunTicks > 0;
    }

    @Override
    public void onCombatHit(int damage, boolean counter, String hitDirection) {
        hpBarOn = true;
        shakeOffsetX = 0;
        shakeOffsetY = 0;
        if (hitDirection != null) {
            applyKnockback(hitDirection, counter ? 6 : 3, counter ? 10 : 5);
        }
        if (counter || combatState == CombatState.RECOVERY) {
            combatState = CombatState.STAGGER;
            stateTicks = 0;
            attacking = false;
            speed = 0;
        }
        damageReaction();
    }

    @Override
    public void damageReaction() {
        actionlockcount = 0;
    }

    private double distanceToPlayer() {
        double dx = gp.player.worldx - worldx;
        double dy = gp.player.worldy - worldy;
        return Math.hypot(dx, dy);
    }

    private void facePlayer() {
        double dx = gp.player.worldx - worldx;
        double dy = gp.player.worldy - worldy;
        if (Math.abs(dx) >= Math.abs(dy)) {
            direction = dx >= 0 ? "right" : "left";
        } else {
            direction = dy >= 0 ? "down" : "up";
        }
    }

    private boolean overlapsPlayerBody() {
        if (gp.player.isDodgeInvincible()) {
            return false;
        }
        Rectangle myBox = new Rectangle(
                (int) worldx + solidArea.x,
                (int) worldy + solidArea.y,
                solidArea.width,
                solidArea.height
        );
        Rectangle playerBox = new Rectangle(
                (int) gp.player.worldx + gp.player.solidArea.x,
                (int) gp.player.worldy + gp.player.solidArea.y,
                gp.player.solidArea.width,
                gp.player.solidArea.height
        );
        return myBox.intersects(playerBox);
    }

    @Override
    public void update() {
        if (invincible) {
            invinciblecount++;
            if (invinciblecount > 16) {
                invincible = false;
                invinciblecount = 0;
            }
        }
        if (attackCooldownTicks > 0) {
            attackCooldownTicks--;
        }

        if (stunTicks > 0) {
            stunTicks--;
            shakeOffsetX = (stunTicks % 4 < 2) ? -1 : 1;
            motionState = MotionState.HURT;
            if (knockbackTicks > 0) {
                stepKnockback();
            }
            if (stunTicks == 0) {
                shakeOffsetX = 0;
            }
            return;
        }

        if (knockbackTicks > 0) {
            stepKnockback();
            motionState = MotionState.HURT;
            return;
        }

        stateTicks++;
        shakeOffsetX = 0;
        shakeOffsetY = 0;

        switch (combatState) {
            case PATROL:
                speed = slowTicks > 0 ? ((stateTicks % 2 == 0) ? BASE_SPEED : 0) : BASE_SPEED;
                attacking = false;
                if (attackCooldownTicks == 0 && distanceToPlayer() <= AGGRO_RANGE_PX) {
                    facePlayer();
                    combatState = CombatState.WINDUP;
                    stateTicks = 0;
                    speed = 0;
                    motionState = MotionState.ATTACK;
                    break;
                }
                setAction();
                moveWithCollision(false);
                break;

            case WINDUP:
                speed = 0;
                attacking = true;
                // Visible telegraph jitter before lunging.
                shakeOffsetX = (stateTicks % 4 < 2) ? -2 : 2;
                motionState = MotionState.ATTACK;
                if (stateTicks >= WINDUP_TICKS) {
                    shakeOffsetX = 0;
                    combatState = CombatState.LUNGE;
                    stateTicks = 0;
                    lungeHitPlayer = false;
                }
                break;

            case LUNGE:
                speed = slowTicks > 0 ? Math.max(3, LUNGE_SPEED / 2) : LUNGE_SPEED;
                attacking = true;
                motionState = MotionState.ATTACK;
                boolean hitWall = moveWithCollision(true);
                if (!lungeHitPlayer && overlapsPlayerBody()) {
                    if (gp.player.receiveCombatDamage(this, attack, direction)) {
                        lungeHitPlayer = true;
                    }
                }
                if (hitWall || stateTicks >= LUNGE_TICKS) {
                    combatState = CombatState.RECOVERY;
                    stateTicks = 0;
                    speed = 0;
                    attacking = false;
                    motionState = MotionState.IDLE;
                }
                break;

            case RECOVERY:
                speed = 0;
                attacking = false;
                motionState = MotionState.IDLE;
                if (stateTicks >= RECOVERY_TICKS) {
                    combatState = CombatState.PATROL;
                    stateTicks = 0;
                    attackCooldownTicks = POST_ATTACK_COOLDOWN_TICKS;
                }
                break;

            case STAGGER:
                speed = 0;
                attacking = false;
                motionState = MotionState.HURT;
                if (stateTicks >= STAGGER_TICKS) {
                    combatState = CombatState.PATROL;
                    stateTicks = 0;
                    attackCooldownTicks = POST_ATTACK_COOLDOWN_TICKS;
                }
                break;
        }

        walkAnimation.update(STEP_SECONDS);
        spriteNum = (walkAnimation.frame() % 2 == 0) ? 2 : 1;
    }

    private boolean moveWithCollision(boolean isLunge) {
        collision = false;
        gp.checker.checkTile(this);
        gp.checker.checKoBJECT(this, false);
        boolean contactPlayer = gp.checker.checkPlayer(this);
        gp.checker.checkEntity(this, gp.npc);
        gp.checker.checkEntity(this, gp.monster);

        if (contactPlayer && !dying && alive) {
            if (!isLunge) {
                gp.player.receiveCombatDamage(this, attack, direction);
            } else if (!lungeHitPlayer && gp.player.receiveCombatDamage(this, attack, direction)) {
                lungeHitPlayer = true;
            }
        }

        if (!collision) {
            switch (direction) {
                case "up": worldy -= speed; break;
                case "down": worldy += speed; break;
                case "left": worldx -= speed; break;
                case "right": worldx += speed; break;
                default: break;
            }
            return false;
        }
        return true;
    }

    @Override
    public void setAction() {
        actionlockcount++;
        if (actionlockcount >= 120) {
            int i = rng.nextInt(100) + 1;
            if (i <= 25) direction = "up";
            else if (i <= 50) direction = "down";
            else if (i <= 75) direction = "left";
            else direction = "right";
            actionlockcount = 0;
        }
    }

    @Override
    public void checkDrop() {
        if (dropCount > 0) {
            return;
        }
        dropCount++;
        int coinValue = 3 + rng.nextInt(3); // 3-5 bronze coins
        dropItem(new objCoinBronze(gp, coinValue));
    }

    @Override
    public void draw(Graphics2D g2) {
        super.draw(g2);
        if (dying || !alive) {
            return;
        }

        double screenX;
        double screenY;
        if (gp.cameraFollowingPlayer || gp.cameraFocusTarget == null) {
            screenX = worldx - gp.player.worldx + gp.player.screenX + shakeOffsetX;
            screenY = worldy - gp.player.worldy + gp.player.screenY + shakeOffsetY;
        } else {
            screenX = worldx - gp.cameraFocusTarget.worldx + gp.screenWidth / 2.0 - gp.PlayerTileSize / 2.0 + shakeOffsetX;
            screenY = worldy - gp.cameraFocusTarget.worldy + gp.screenHeight / 2.0 - gp.PlayerTileSize / 2.0 + shakeOffsetY;
        }

        java.awt.Composite oldComp = g2.getComposite();
        java.awt.Stroke oldStroke = g2.getStroke();
        if (combatState == CombatState.WINDUP) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.85f));
            g2.setColor(new Color(255, 110, 48));
            g2.setStroke(new BasicStroke(3f));
            g2.drawOval((int) screenX + 4, (int) screenY + 12, gp.PlayerTileSize - 8, gp.PlayerTileSize - 14);
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
            g2.setColor(new Color(255, 225, 90));
            g2.drawString("!", (int) screenX + gp.PlayerTileSize / 2 - 3, (int) screenY - 2);
        } else if (combatState == CombatState.RECOVERY) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.75f));
            g2.setColor(new Color(90, 215, 255));
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawOval((int) screenX + 6, (int) screenY + 16, gp.PlayerTileSize - 12, gp.PlayerTileSize - 18);
        }
        g2.setComposite(oldComp);
        g2.setStroke(oldStroke);
    }
}
