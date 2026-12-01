package objectclass;

import entity.Entity;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Random;
import my2dgame.Gamepanel;

public class objBoulder extends Entity {  
    Gamepanel gp;
    public boolean moved = false;
    public boolean isBeingPushed = false;
    double pushSpeedX = 0;
    double pushSpeedY = 0;
    double targetWorldX = 0;
    double targetWorldY = 0;

    private int shakeCounter = 0;
    private final int SHAKE_DURATION = 60; // How long to shake
    private final int SHAKE_INTENSITY = 2; // How much to shake by
    private boolean shakeLeft = true;
    private double shakeOffsetX = 0;
    private double shakeOffsetY = 0;

    private ArrayList<Particle> particles = new ArrayList<>();
    private final int MAX_PARTICLES = 20;
    private Random random = new Random();

    private final double PUSH_SPEED = 1.0;
    
    private boolean wasCameraFocused = false;
    private boolean canMoveInDirection = true;

    public static final String objName = "boulder";

    private class Particle {
        double x, y;
        double speedX, speedY;
        int life;
        Color color;
        
        public Particle(double x, double y) {
            this.x = x;
            this.y = y;
            this.speedX = -1 + random.nextDouble() * 2;
            this.speedY = -1 + random.nextDouble() * 2;
            this.life = 20 + random.nextInt(20);
            
            int colorValue = 150 + random.nextInt(100);
            this.color = new Color(colorValue, colorValue, colorValue, 200);
        }
        
        public void update() {
            x += speedX;
            y += speedY;
            life--;
        }
        
        public void draw(Graphics2D g2, int screenX, int screenY) {
            int size = 3 + (life / 10);
            g2.setColor(color);
            g2.fillRect((int)(screenX + x), (int)(screenY + y), size, size);
        }
    }

    public objBoulder(Gamepanel gp) {
        super(gp);
        this.gp = gp;
        type = type_obstacle;
        name = objName;
        down1 = WorldPixelSprites.get("puzzle_boulder", gp.PlayerTileSize, gp.PlayerTileSize);
        collision = true;

        solidArea.x = 5;
        solidArea.y = 8;
        solidArea.width = 39;
        solidArea.height = 38;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
    }

    @Override
    public void interact() {
        gp.ui.openBoulderQnA(this);
    }

    private boolean isBoulderInDirection(double checkX, double checkY) {
        for (int i = 0; i < gp.obj[gp.currentMap].length; i++) {
            Entity entity = gp.obj[gp.currentMap][i];
            
            if (entity != null && entity != this && entity instanceof objBoulder) {
                double distX = Math.abs(checkX - entity.worldx);
                double distY = Math.abs(checkY - entity.worldy);
                
                if (distX < gp.PlayerTileSize * 0.8 && distY < gp.PlayerTileSize * 0.8) {
                    System.out.println("may boulder sa target");
                    return true;
                }
            }
        }
        return false;
    }

    public void startPushingBasedOnPlayer() {
        String playerDirection = gp.player.direction;
        double moveDistance = gp.PlayerTileSize;
        pushSpeedX = 0;
        pushSpeedY = 0;

        switch (playerDirection) {
            case "up":
                pushSpeedY = -PUSH_SPEED;
                targetWorldY = worldy - moveDistance;
                targetWorldX = worldx;
                break;
            case "down":
                pushSpeedY = PUSH_SPEED;
                targetWorldY = worldy + moveDistance;
                targetWorldX = worldx;
                break;
            case "left":
                pushSpeedX = -PUSH_SPEED;
                targetWorldX = worldx - moveDistance;
                targetWorldY = worldy;
                break;
            case "right":
                pushSpeedX = PUSH_SPEED;
                targetWorldX = worldx + moveDistance;
                targetWorldY = worldy;
                break;
        }
        
        double origX = worldx;
        double origY = worldy;
        
        if (pushSpeedX != 0) {
            worldx += pushSpeedX * 10;
        }
        if (pushSpeedY != 0) {
            worldy += pushSpeedY * 10;
        }
        
        collision = false;  
        gp.checker.checkTile(this);
        boolean boulderCollision = isBoulderInDirection(targetWorldX, targetWorldY); 
        canMoveInDirection = !collision && !boulderCollision;
        
        worldx = origX;
        worldy = origY;
        
        isBeingPushed = true;
        shakeCounter = SHAKE_DURATION;
        wasCameraFocused = gp.cameraFollowingPlayer;

        if (canMoveInDirection) {
            moved = true;
            collision = false;
            gp.cameraFollowingPlayer = false;
            gp.cameraFocusTarget = this;
        } else {
            moved = false;
            collision = true;
            pushSpeedX = 0;
            pushSpeedY = 0;
            System.out.println("may tile coli");
        }
    }

    @Override
    public void update() {
        if (isBeingPushed) {
            if (canMoveInDirection) {
                boolean canMove = true;
                
                double origX = worldx;
                double origY = worldy;
                
                if (pushSpeedX != 0) {
                    worldx += pushSpeedX;
                }
                if (pushSpeedY != 0) {
                    worldy += pushSpeedY;
                }
                
                collision = false;  
                gp.checker.checkTile(this);
                
                boolean dynamicBoulderCollision = isBoulderInDirection(worldx, worldy);
                
                if (collision || dynamicBoulderCollision) {
                    canMove = false;
                    worldx = origX;
                    worldy = origY;
                    
                    pushSpeedX = 0;
                    pushSpeedY = 0;
                    collision = true;
                    
                    gp.cameraFollowingPlayer = wasCameraFocused;
                    gp.cameraFocusTarget = null;
                    System.out.println("nag hit sa another boulder");
                }
                
                worldx = origX;
                worldy = origY;
                
                if (canMove) {
                    if (pushSpeedX != 0) {
                        worldx += pushSpeedX;
                        
                        if ((pushSpeedX > 0 && worldx >= targetWorldX) ||
                            (pushSpeedX < 0 && worldx <= targetWorldX)) {
                            worldx = targetWorldX;
                            pushSpeedX = 0;
                        }
                    }
                    
                    if (pushSpeedY != 0) {
                        worldy += pushSpeedY;                
                        if ((pushSpeedY > 0 && worldy >= targetWorldY) ||
                            (pushSpeedY < 0 && worldy <= targetWorldY)) {
                            worldy = targetWorldY;
                            pushSpeedY = 0;
                        }
                    }
                }
            }
            
            updateShake();
            generateParticles();
            updateParticles();
            
            if (pushSpeedX == 0 && pushSpeedY == 0 && shakeCounter <= 0 && particles.isEmpty()) {
                isBeingPushed = false;
                collision = true;
                
                if (gp.cameraFocusTarget == this) {
                    gp.cameraFollowingPlayer = wasCameraFocused;
                    gp.cameraFocusTarget = null;
                }
            }
        }
    }
    
    private void updateShake() {
        if (shakeCounter > 0) {
            shakeCounter--;
            
            if (shakeLeft) {
                shakeOffsetX = -SHAKE_INTENSITY + random.nextDouble() * (SHAKE_INTENSITY/2);
            } else {
                shakeOffsetX = random.nextDouble() * SHAKE_INTENSITY;
            }
            
            shakeOffsetY = -SHAKE_INTENSITY/2 + random.nextDouble() * SHAKE_INTENSITY;
            shakeLeft = !shakeLeft;
        } else {
            shakeOffsetX = 0;
            shakeOffsetY = 0;
        }
    }
    
    private void generateParticles() {
        if (isBeingPushed && shakeCounter > 0) {
            if (random.nextInt(5) == 0 && particles.size() < MAX_PARTICLES) {
                double particleX = 10 + random.nextInt(gp.PlayerTileSize - 20);
                double particleY = gp.PlayerTileSize - 10 - random.nextInt(10);
                particles.add(new Particle(particleX, particleY));
            }
        }
    }
    
    private void updateParticles() {
        for (int i = particles.size() - 1; i >= 0; i--) {
            Particle p = particles.get(i);
            p.update();
            if (p.life <= 0) {
                particles.remove(i);
            }
        }
    }
    
    @Override
    public void draw(Graphics2D g2) {
        Graphics2D g2copy = (Graphics2D) g2.create();

        if (isBeingPushed && shakeCounter > 0) {
            g2copy.translate(shakeOffsetX, shakeOffsetY);
        }

        super.draw(g2copy);
        int screenX;
        int screenY;

        if (gp.cameraFollowingPlayer) {
            screenX = (int)(worldx - gp.player.worldx + gp.player.screenX);
            screenY = (int)(worldy - gp.player.worldy + gp.player.screenY);
        } else if (gp.cameraFocusTarget == this) {
            screenX = gp.screenWidth / 2 - gp.PlayerTileSize / 2;
            screenY = gp.screenHeight / 2 - gp.PlayerTileSize / 2;
        } else {
            screenX = (int)(worldx - gp.cameraFocusTarget.worldx + gp.screenWidth / 2 - gp.PlayerTileSize / 2);
            screenY = (int)(worldy - gp.cameraFocusTarget.worldy + gp.screenHeight / 2 - gp.PlayerTileSize / 2);
        }

        if (isBeingPushed && shakeCounter > 0) {
            screenX += (int)shakeOffsetX;
            screenY += (int)shakeOffsetY;
        }

        double viewportLeft, viewportRight, viewportTop, viewportBottom;

        if (gp.cameraFollowingPlayer || gp.cameraFocusTarget == null) {
            viewportLeft = gp.player.worldx - gp.player.screenX;
            viewportRight = viewportLeft + gp.screenWidth;
            viewportTop = gp.player.worldy - gp.player.screenY;
            viewportBottom = viewportTop + gp.screenHeight;
        } else {
            viewportLeft = gp.cameraFocusTarget.worldx - gp.screenWidth / 2 + gp.PlayerTileSize / 2;
            viewportRight = viewportLeft + gp.screenWidth;
            viewportTop = gp.cameraFocusTarget.worldy - gp.screenHeight / 2 + gp.PlayerTileSize / 2;
            viewportBottom = viewportTop + gp.screenHeight;
        }

        if (worldx + gp.PlayerTileSize > viewportLeft &&
            worldx - gp.PlayerTileSize < viewportRight &&
            worldy + gp.PlayerTileSize > viewportTop &&
            worldy - gp.PlayerTileSize < viewportBottom) {

            for (Particle p : particles) {
                p.draw(g2copy, screenX, screenY);
            }
        }

        g2copy.dispose();
    }

    public boolean isPushFinished() {
        return !isBeingPushed;
    }
}