package entity;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import javax.imageio.ImageIO;
import my2dgame.Gamepanel;
import my2dgame.SpriteAtlas;
import my2dgame.Utilitytool;

public class Entity{
    public double worldx, worldy;
    public int shakeOffsetX = 0;
    public int shakeOffsetY = 0;

    public int speed;
    
    //bufffered images
    public BufferedImage up1, up2, up3, up4, down1, down2, down3,down4, 
            left1, left2, left3, left4, right1, right2, right3, right4,animated;
    public BufferedImage attackup1, attackup2, attackdown1, 
            attackdown2, attackleft1, attackleft2, attackright1, attackright2;
    
    
    public String direction = "down";
    public int spriteCounter = 0;
    public int dyingCounter = 0;
    public int spriteNum = 1;
    public int knockbackTicks = 0;
    public int knockbackSpeed = 0;
    public String knockbackDirection = "down";
    public int stunTicks = 0;
    public int markTicks = 0;
    public int slowTicks = 0;
    public int freezeTicks = 0;
    public int resonanceTicks = 0;
    public int bleedTicks = 0;
    public int poisonTicks = 0;
    /** Fixed simulation step; animations take seconds, not frames. */
    public static final double STEP_SECONDS = 1.0 / 60.0;
    public Animation walkAnimation = new Animation(new int[]{1, 2, 3, 4}, 10, true);

    public enum MotionState { IDLE, WALK, ATTACK, HURT, DEATH }
    public MotionState motionState = MotionState.IDLE;
    public int attackOffsetX = 0;
    public int attackOffsetY = 0;
    private static final Map<String, BufferedImage> IMAGE_CACHE = new HashMap<>();
    private static final Map<String, Boolean> MISSING_LOGGED = new HashMap<>();
    public String user = "";
    public Rectangle solidArea = new Rectangle(0,0,48,48);
    public Rectangle attackArea = new Rectangle(0,0,0,0);
    public int solidAreaDefaultX, solidAreaDefaultY;
    public String dialogues[] = new String[20];
    public int dialogue_index = 0;
    public boolean attacking = false;
    public int solidAreax , solidAreay;
    public boolean collision = false;
    public boolean invincible = false;
    public boolean alive = true;
    public boolean dying = false;
    public int invinciblecount = 0;
    public boolean hpBarOn = false;
    public int level;
    public int strength;
    public int dexterity;
    public int attack;
    public int defense;
    public int exp;
    public int nextlvlexp;
    public int coin;
    public String playerclass = "FIGHTER";
    
    public int LeaderBoardNum;
    public ArrayList<Entity> inventory = new ArrayList<>();
    public final int maxinventorySize = 20;
    public int value;
    public int attackValue;
    public int defenseValue;
    public String description = "";
    public int price;
    public boolean stackable = false;
    public int amount = 1;
    public int toolTier = 0;
    public int staminaRestore = 0;
    public int quality = 0;
    public String cropId = "";
    public int fertilizerKind = 0;
    public String placeableKind = "";

    public static String qualitySuffixFor(int q) {
        if (q == 2) return " [Gold]";
        if (q == 1) return " [Silver]";
        return "";
    }

    public double qualityMultiplier() {
        if (quality == 2) return 1.5;
        if (quality == 1) return 1.25;
        return 1.0;
    }

    public int sellPrice() {
        return (int) Math.round(price * qualityMultiplier());
    }
    
    public int lightRadius;
    public Entity currentWeapon;
    public Entity currentShield;
    public Entity currentLight;
    public Entity currentArmor;
    public Entity currentHeadgear;
    public Entity currentRing1;
    public Entity currentRing2;

    // 4-layer hero equipment metadata
    public String heroClassId = "";
    public String visualLayerId = "";
    public int gearTier = 1;
    
    public int type; // 0 = player 1 = npc 2 = monster
    public final int type_player = 0;
    public final int type_npc = 1;
    public final int type_monster = 2;
    public final int type_sword = 3;
    public final int type_axe = 4;
    public final int type_shield = 5;
    public final int type_consumable = 6;
    public final int type_pickupOnly = 7;
    public final int type_obstacle = 8;
    public final int type_Orc = 9;
    public final int type_orcWarrior = 10;
    public final int type_winterAssasin = 11;
    public final int type_winterWarrior = 12;
    public final int type_Skeleton = 13;
    public final int type_SkeletonWarrior = 14;
    public final int type_Zombie = 15;
    public final int type_ZombieWarrior = 16;
     //eManager
    public final int type_light = 18;
    //MODIFIED 5-10-2025(WARREN)
    public final int type_boss = 17;
    public final int type_Reptile = 19;
    public final int type_ReptileWarrior = 20;
    public final int type_hoe = 21;
    public final int type_pickaxe = 22;
    public final int type_wateringCan = 23;
    public final int type_fishingRod = 24;
    public final int type_resource = 25;
    public final int type_worldNode = 26;
    public final int type_seed = 27;
    public final int type_fertilizer = 28;
    public final int type_placeable = 29;
    public final int type_armor = 30;
    public final int type_headgear = 31;
    public final int type_ring = 32;
    public final int type_bomb = 33;
    public final int type_milkPail = 34;
    public final int type_bait = 35;
    public final int type_tackle = 36;

    public boolean isEquippableToolOrWeapon() {
        return type == type_sword
                || type == type_axe
                || type == type_hoe
                || type == type_pickaxe
                || type == type_wateringCan
                || type == type_fishingRod
                || type == type_milkPail;
    }
    
    public int actionlockcount = 0;
    int hpBarCounter = 0;
    public BufferedImage image, image2, image3, image4, image5, image6, image7;
    public String name;
    
    public ArrayList<Quest> availableQuests = new ArrayList<>();
    public ArrayList<Quest> activeQuests = new ArrayList<>();
    public ArrayList<Quest> completedQuests = new ArrayList<>();
    public boolean deathCounted = false;
    boolean hasActiveQuestFromThisNPC = false;
    
    //character status
    public int maxLife;
    public int life;
    public Entity loot;
    public boolean opened = false;
    public String userid; 
    
    //MODIFIED 5-12-2025(WARREN)
    public boolean temp = false;
    //MODIFIED 5-12-2025(WARREN)
    public boolean drawing = true;
   
    protected Gamepanel gp;
    public Entity(Gamepanel gp){
        this.gp = gp;
    }
    public void setAction(){
        
    }
    public int getLeftX(){
        return (int)worldx + solidArea.x;
    }
    public int getRightX(){
        return (int)worldx + solidArea.x + solidArea.width;
    }
    public int getTopY(){
        return (int)worldy + solidArea.y;
    }
    public int getBottomY(){
        return (int)worldy + solidArea.y + solidArea.height;
    }
    public int getCol(){
        return (int)(worldx + solidArea.x)/gp.PlayerTileSize;
    }
    public int getRow(){
        return (int)(worldy + solidArea.y)/gp.PlayerTileSize;
    }
    public void damageReaction(){
        
    }
    public boolean isHostileMonster() {
        return type == type_monster
                || type == type_Orc
                || type == type_orcWarrior
                || type == type_winterAssasin
                || type == type_winterWarrior
                || type == type_Skeleton
                || type == type_SkeletonWarrior
                || type == type_Zombie
                || type == type_ZombieWarrior
                || type == type_Reptile
                || type == type_ReptileWarrior
                || type == type_boss;
    }
    public boolean isVulnerableToCounter() {
        return false;
    }
    public void onCombatHit(int damage, boolean counter, String hitDirection) {
        hpBarOn = true;
        hpBarCounter = 0;
        if (type != type_boss && hitDirection != null) {
            applyKnockback(hitDirection, counter ? 5 : 3, counter ? 8 : 5);
        }
        damageReaction();
    }
    public void applyKnockback(String dir, int speedPx, int ticks) {
        if (dir == null || speedPx <= 0 || ticks <= 0) {
            return;
        }
        knockbackDirection = dir;
        knockbackSpeed = speedPx;
        knockbackTicks = ticks;
    }
    public void stepKnockback() {
        if (knockbackTicks <= 0) {
            return;
        }
        String savedDir = direction;
        int savedSpeed = speed;
        direction = knockbackDirection;
        speed = knockbackSpeed;
        collision = false;
        gp.checker.checkTile(this);
        gp.checker.checKoBJECT(this, false);
        if (!collision) {
            switch (direction) {
                case "up": worldy -= speed; break;
                case "down": worldy += speed; break;
                case "left": worldx -= speed; break;
                case "right": worldx += speed; break;
                default: break;
            }
        }
        direction = savedDir;
        speed = savedSpeed;
        knockbackTicks--;
    }
    public void updateDying() {
        dyingCounter++;
        motionState = MotionState.DEATH;
        if (dyingCounter >= 40) {
            alive = false;
        }
    }
    public boolean use(Entity entity) {
        return false;
    }
    public void setLoot(Entity loot){
        
    }
    public void checkDrop() {
        
    }
   //(modified by warren)
    private boolean isSolidTile(int col, int row) {
        if (col < 0 || col >= gp.maxWorldCol || row < 0 || row >= gp.maxWorldRow) {
            return true;
        }
        int id = gp.tileM.mapTileNum[gp.currentMap][col][row];
        if (id < 0 || id >= gp.tileM.tile.length) {
            return true;
        }
        tiles.Tiles tile = gp.tileM.tile[id];
        return tile == null || tile.collision;
    }

    public void dropItem(Entity droppedItem) {
        for(int i = 0; i < gp.obj[1].length; i++) {
            if(gp.obj[gp.currentMap][i] == null) {
                gp.obj[gp.currentMap][i] = droppedItem; 
                gp.obj[gp.currentMap][i].worldx = worldx;
                gp.obj[gp.currentMap][i].worldy = worldy;

                boolean validPositionFound = false;

                int centerCol = (int)worldx / gp.PlayerTileSize;
                int centerRow = (int)worldy / gp.PlayerTileSize;
                centerCol = Math.max(0, Math.min(gp.maxWorldCol - 1, centerCol));
                centerRow = Math.max(0, Math.min(gp.maxWorldRow - 1, centerRow));

                if(!isSolidTile(centerCol, centerRow)) {
                    validPositionFound = true;
                } else {
                    for(int radius = 1; radius <= 3 && !validPositionFound; radius++) {
                        for(int offsetY = -radius; offsetY <= radius && !validPositionFound; offsetY++) {
                            for(int offsetX = -radius; offsetX <= radius && !validPositionFound; offsetX++) {
                                if(Math.abs(offsetX) == radius || Math.abs(offsetY) == radius) {
                                    int newCol = centerCol + offsetX;
                                    int newRow = centerRow + offsetY;
                                    if(newCol >= 0 && newCol < gp.maxWorldCol && 
                                       newRow >= 0 && newRow < gp.maxWorldRow) {

                                        if(!isSolidTile(newCol, newRow)) {
                                            gp.obj[gp.currentMap][i].worldx = newCol * gp.PlayerTileSize;
                                            gp.obj[gp.currentMap][i].worldy = newRow * gp.PlayerTileSize;
                                            validPositionFound = true;
                                            break;
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if(!validPositionFound) {
                        int playerCol = (int)gp.player.worldx / gp.PlayerTileSize;
                        int playerRow = (int)gp.player.worldy / gp.PlayerTileSize;

                        gp.obj[gp.currentMap][i].worldx = playerCol * gp.PlayerTileSize;
                        gp.obj[gp.currentMap][i].worldy = playerRow * gp.PlayerTileSize;
                    }
                }
                break;
            }
        }
    }
    public void addQuest(Quest quest) {
        quest.setQuestGiver(this);
        availableQuests.add(quest);
    }
    

    public void speak() {
        // 1. Check for completed quest from this NPC
        for (Quest quest : gp.player.activeQuests) {
            if (quest.getQuestGiver() == this && quest.getState() == Quest.COMPLETED) {
                String[] completionDialogues = quest.getCurrentDialogues();
                int index = quest.getDialogueIndex();

                if (completionDialogues[index] == null) {
                    quest.resetDialogueIndex();
                    index = 0;
                }

                gp.ui.currentdialogue = completionDialogues[index];
                quest.incrementDialogueIndex();

                if (completionDialogues[quest.getDialogueIndex()] == null) {
                    gp.ui.showQuestRewards(quest);
                    quest.giveRewards(gp.player);
                    gp.player.activeQuests.remove(quest);
                    gp.player.completedQuests.add(quest);
                    quest.resetDialogueIndex();
                }

                gp.gameState = gp.dialoguestate;
                return;
            }
        }

        // 2. Check if player has active quest from this NPC
        hasActiveQuestFromThisNPC = false;
        for (Quest quest : gp.player.activeQuests) {
            if (quest.getQuestGiver() == this && quest.getState() != Quest.COMPLETED && quest.getState() != Quest.REWARDED) {
                hasActiveQuestFromThisNPC = true;

                // Show in-progress dialogue for active quest
                String[] inProgressDialogues = quest.getCurrentDialogues();
                int index = quest.getDialogueIndex();

                if (inProgressDialogues[index] == null) {
                    quest.resetDialogueIndex();
                    index = 0;
                }

                gp.ui.currentdialogue = inProgressDialogues[index];
                quest.incrementDialogueIndex();

                gp.gameState = gp.dialoguestate;
                return;
            }
        }

        // 3. Offer new quest only if none are active from this NPC
        if (!availableQuests.isEmpty() && !hasActiveQuestFromThisNPC) {
            Quest quest = availableQuests.get(0);
            String[] currentDialogues = quest.getCurrentDialogues();
            int index = quest.getDialogueIndex();

            if (currentDialogues[index] == null) {
                quest.resetDialogueIndex();
                index = 0;
            }

            gp.ui.currentdialogue = currentDialogues[index];
            quest.incrementDialogueIndex();

            if (quest.getState() == Quest.NOT_STARTED && currentDialogues[quest.getDialogueIndex()] == null) {
                gp.ui.showQuestAcceptance(quest);
            }

            gp.gameState = gp.dialoguestate;
            return;
        }

        // 4. Fallback: regular NPC dialogue
        if (dialogues[dialogue_index] == null) {
            dialogue_index = 0;
        }

        gp.ui.currentdialogue = dialogues[dialogue_index];
        dialogue_index++;

        // Face the player
        switch (gp.player.direction) {
            case "up": direction = "down"; break;
            case "down": direction = "up"; break;
            case "left": direction = "right"; break;
            case "right": direction = "left"; break;
        }

        gp.gameState = gp.dialoguestate;
    }

    public void interact (){
        
    }
    
    public void update(){
        if (stunTicks > 0) {
            stunTicks--;
            shakeOffsetX = (stunTicks % 4 < 2) ? -1 : 1;
            motionState = MotionState.HURT;
            if (knockbackTicks > 0) {
                stepKnockback();
            }
            if (invincible) {
                invinciblecount++;
                if (invinciblecount > 40) {
                    invincible = false;
                    invinciblecount = 0;
                }
            }
            if (stunTicks == 0) {
                shakeOffsetX = 0;
            }
            return;
        }
        if (knockbackTicks > 0) {
            stepKnockback();
            motionState = MotionState.HURT;
            if (invincible) {
                invinciblecount++;
                if (invinciblecount > 40) {
                    invincible = false;
                    invinciblecount = 0;
                }
            }
            return;
        }

        setAction();      
        collision = false;
        gp.checker.checkTile(this);
        gp.checker.checKoBJECT(this, false);
        boolean contactPlayer = gp.checker.checkPlayer(this);
        gp.checker.checkEntity(this, gp.npc);
        gp.checker.checkEntity(this, gp.monster);
       
        if (isHostileMonster() && contactPlayer && !dying && alive) {
            gp.player.receiveCombatDamage(this, Math.max(1, this.attack), this.direction);
        }

        double previousX = worldx;
        double previousY = worldy;
        if(collision == false){
                switch(direction){
                    case "up":
                         worldy -= speed;  
                        break;
                    case "down":
                        worldy += speed;
                        break;    
                    case "left":
                        worldx -= speed;
                        break;
                    case "right":
                        worldx += speed;
                        break;
                }
            }

        boolean moved = worldx != previousX || worldy != previousY;
        walkAnimation.update(STEP_SECONDS);
        spriteNum = walkAnimation.frame();

        if (dying) {
            motionState = MotionState.DEATH;
        } else if (invincible) {
            motionState = MotionState.HURT;
        } else if (attacking) {
            motionState = MotionState.ATTACK;
        } else if (moved) {
            motionState = MotionState.WALK;
        } else {
            motionState = MotionState.IDLE;
        }
            
        if(invincible == true){
            invinciblecount++;
            if(invinciblecount > 40){
                invincible = false;
                invinciblecount =0;
            }
        }
            
    }
    public String getRandomDirectionExcept(String excludeDirection) {
        String[] directions = {"up", "down", "left", "right"};
        ArrayList<String> options = new ArrayList<>();
        for (String dir : directions) {
            if (!dir.equals(excludeDirection)) {
                options.add(dir);
            }
        }
        Random rand = new Random();
        return options.get(rand.nextInt(options.size()));
    }
    //MODIFIED 5-10-2025(WARREN)
    public void draw(Graphics2D g2) {
        BufferedImage image = selectImage();
        if (image == null) {
            return;
        }

        double screenX, screenY;

        if (gp.cameraFollowingPlayer || gp.cameraFocusTarget == null) {
            screenX = worldx - gp.player.worldx + gp.player.screenX + shakeOffsetX;
            screenY = worldy - gp.player.worldy + gp.player.screenY + shakeOffsetY;
        } else if (gp.cameraFocusTarget == this) {
            screenX = gp.screenWidth / 2.0 - gp.PlayerTileSize / 2.0 + shakeOffsetX;
            screenY = gp.screenHeight / 2.0 - gp.PlayerTileSize / 2.0 + shakeOffsetY;
        } else {
            screenX = worldx - gp.cameraFocusTarget.worldx + gp.screenWidth / 2.0 - gp.PlayerTileSize / 2.0 + shakeOffsetX;
            screenY = worldy - gp.cameraFocusTarget.worldy + gp.screenHeight / 2.0 - gp.PlayerTileSize / 2.0 + shakeOffsetY;
        }

        screenX += attackOffsetX;
        screenY += attackOffsetY;

        int renderWidth = image.getWidth();
        int renderHeight = image.getHeight();

        // Boss art is authored at 4x tile size; centre it on the entity tile
        // instead of drawing from the top-left corner.
        if (type == type_boss) {
            screenX -= (renderWidth - gp.PlayerTileSize) / 2.0;
            screenY -= (renderHeight - gp.PlayerTileSize) / 2.0;
        }

        if (screenX + renderWidth <= 0 ||
            screenX - renderWidth >= gp.screenWidth ||
            screenY + renderHeight <= 0 ||
            screenY - renderHeight >= gp.screenHeight) {
            return;
        }

        if (type == type_player || type == type_npc || type == type_monster
                || type == type_boss) {
            drawShadow(g2, (int) screenX, (int) screenY, renderWidth, renderHeight);
        }

        if (isHostileMonster() && hpBarOn && maxLife > 0) {

            int barWidth = Math.max(gp.PlayerTileSize, renderWidth);
            double oneScale = (double) barWidth / maxLife;
            double hpBarValue = Math.max(0, oneScale * life);

            g2.setColor(new Color(35, 35, 35));
            g2.fillRect((int) screenX - 1, (int) screenY - 16, barWidth + 2, 12);

            g2.setColor(new Color(255, 0, 30));
            g2.fillRect((int) screenX, (int) screenY - 15, (int) hpBarValue, 10);

            hpBarCounter++;
            if (hpBarCounter > 600) {
                hpBarCounter = 0;
                hpBarOn = false;
            }
        }

        if (invincible) {
            hpBarOn = true;
            hpBarCounter = 0;
            changeAlpha(g2, 0.4f);
        }

        if (dying) {
            dyingAnimation(g2);
        }

        g2.drawImage(image, (int) screenX, (int) screenY, null);

        if (this == gp.player && attacking) {
            drawAttackEffect(g2, (int) screenX, (int) screenY, renderWidth, renderHeight);
        }

        changeAlpha(g2, 1f);
    }

    private BufferedImage selectImage() {
        if (type == type_boss && attacking) {
            switch (direction) {
                case "up":
                    return spriteNum == 1 ? attackup1 : attackup2;
                case "down":
                    return spriteNum == 1 ? attackdown1 : attackdown2;
                case "left":
                    return spriteNum == 1 ? attackleft1 : attackleft2;
                case "right":
                    return spriteNum == 1 ? attackright1 : attackright2;
                default:
                    break;
            }
        }
        switch (direction) {
            case "up":
                return (spriteNum == 1) ? up1 : (spriteNum == 2) ? up2 : (spriteNum == 3) ? up3 : up4;
            case "down":
                return (spriteNum == 1) ? down1 : (spriteNum == 2) ? down2 : (spriteNum == 3) ? down3 : down4;
            case "left":
                return (spriteNum == 1) ? left1 : (spriteNum == 2) ? left2 : (spriteNum == 3) ? left3 : left4;
            case "right":
                return (spriteNum == 1) ? right1 : (spriteNum == 2) ? right2 : (spriteNum == 3) ? right3 : right4;
            default:
                return null;
        }
    }

    protected void drawShadow(Graphics2D g2, int x, int y, int w, int h) {
        int shadowW = Math.max(12, (int) (w * 0.62));
        int shadowH = Math.max(6, (int) (h * 0.16));
        int shadowX = x + (w - shadowW) / 2;
        int shadowY = y + h - shadowH;

        java.awt.Composite old = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.28f));
        g2.setColor(Color.BLACK);
        g2.fillOval(shadowX, shadowY, shadowW, shadowH);
        g2.setComposite(old);
    }

    protected void drawAttackEffect(Graphics2D g2, int x, int y, int w, int h) {
        int tick = spriteCounter;
        float progress = Math.min(1f, tick / 25f);
        float alpha = Math.max(0f, 0.9f - progress);
        if (alpha <= 0f) {
            return;
        }

        int cx = x + w / 2;
        int cy = y + h / 2;
        int radius = Math.max(w, h) / 2 + 10;
        int startAngle;
        switch (direction) {
            case "right":
                startAngle = -50;
                break;
            case "left":
                startAngle = 130;
                break;
            case "up":
                startAngle = 40;
                break;
            default:
                startAngle = 220;
                break;
        }

        java.awt.Composite old = g2.getComposite();
        java.awt.Stroke oldStroke = g2.getStroke();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2.setColor(new Color(255, 244, 180));
        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(cx - radius, cy - radius, radius * 2, radius * 2, startAngle, 100);
        g2.setComposite(old);
        g2.setStroke(oldStroke);
    }
    
     //MODIFIED 5-12-2025(WARREN)
    public void dyingAnimation(Graphics2D g2) {
        int i = 5;

        if (dyingCounter <= i) {
            changeAlpha(g2, 0f);
        } else if (dyingCounter <= i * 2) {
            changeAlpha(g2, 1f);
        } else if (dyingCounter <= i * 3) {
            changeAlpha(g2, 0f);
        } else if (dyingCounter <= i * 4) {
            changeAlpha(g2, 1f);
        } else if (dyingCounter <= i * 5) {
            changeAlpha(g2, 0f);
        } else if (dyingCounter <= i * 6) {
            changeAlpha(g2, 1f);
        } else if (dyingCounter <= i * 7) {
            changeAlpha(g2, 0f);
        } else if (dyingCounter <= i * 8) {
            changeAlpha(g2, 1f);
        }
    }
    
    public void changeAlpha(Graphics2D g2, float alphaValue){
         g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alphaValue));
    }
    public BufferedImage setup(String imagePath, int width, int height) {
        String key = imagePath + "@" + width + "x" + height;
        BufferedImage cached = IMAGE_CACHE.get(key);
        if (cached != null) {
            return cached;
        }

        // First choice: shared sprite atlas region. Falls back to the original
        // PNG (and then a visible placeholder) if a path was not packed.
        BufferedImage base = SpriteAtlas.get(imagePath);
        if (base == null) {
            try {
                base = ImageIO.read(getClass().getResourceAsStream("/" + imagePath + ".png"));
            } catch (Exception e) {
                // handled below
            }
        }
        if (base == null) {
            if (!MISSING_LOGGED.containsKey(imagePath)) {
                MISSING_LOGGED.put(imagePath, Boolean.TRUE);
                System.err.println("[Entity] missing sprite: " + imagePath);
            }
            base = placeholder(width, height);
        }

        BufferedImage image = (base.getWidth() == width && base.getHeight() == height)
                ? base
                : new Utilitytool().scaleImage(base, width, height);
        IMAGE_CACHE.put(key, image);
        return image;
    }

    private static BufferedImage placeholder(int width, int height) {
        if (width <= 0) {
            width = 48;
        }
        if (height <= 0) {
            height = 48;
        }
        String key = "placeholder@" + width + "x" + height;
        BufferedImage cached = IMAGE_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setColor(new Color(255, 0, 255));
        g2.fillRect(0, 0, width, height);
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, width / 2, height / 2);
        g2.fillRect(width / 2, height / 2, width - width / 2, height - height / 2);
        g2.dispose();
        IMAGE_CACHE.put(key, img);
        return img;
    }
    
    public int getDetected(Entity user, Entity target[][], String targetName){
        int index = 999;
        
        int nextWorldX = user.getLeftX();
        int nextWorldY = user.getTopY();
        
        switch(user.direction){
            case "up": nextWorldY = user.getTopY()-1; break;
            case "down": nextWorldY = user.getBottomY()+1; break;
            case "left": nextWorldX = user.getLeftX()-1; break;
            case "right": nextWorldX = user.getRightX()+1; break;
        }
        int col = nextWorldX/gp.PlayerTileSize;
        int row = nextWorldY/gp.PlayerTileSize;
        
        for(int i = 0; i < target[1].length; i++){
            if(target[gp.currentMap][i] != null){
                if(target[gp.currentMap][i].getCol() == col &&
                        target[gp.currentMap][i].getRow() == row &&
                        target[gp.currentMap][i].name.equals(targetName)){
                    index = i;
                    break;
                }
                            
            }
        }
        return index;
    }
}
