package entity;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import my2dgame.Gamepanel;
import my2dgame.KeyHandler;
import objectclass.objBluePotion;
import objectclass.objOrangePotion;
import objectclass.objPurplePotion;
import objectclass.objLantern;
import objectclass.objShield;
import objectclass.objWeapon;
import objectclass.objkey;
import objectclass.objCoinBronze;

public class Player extends Entity{

    KeyHandler keyH;
    public double screenX;
    public double screenY;
    public int haskey = 0;
    public int standcounter = 0;

    public String Pclass;
    
    public boolean attackCancel = false;
    public boolean lightUpdated = false;
    public boolean collisionCooldown = false;
    public int collisionCooldownCounter = 0;
    
    public ArrayList<Quest> activeQuests = new ArrayList<>();
    public ArrayList<Quest> completedQuests = new ArrayList<>();
    public boolean attackBuffActive = false;
    public boolean defenseBuffActive = false;
    public boolean expBuffActive = false;
    public int attackBuffCounter = 0;
    public int defenseBuffCounter = 0;
    public int expBuffCounter = 0;
    public int originalAttack;
    public int originalDefense;
    public int expMultiplier = 1;

    public Player(Gamepanel gp, KeyHandler keyH){
        super(gp);
        this.keyH= keyH;
        
        screenX = gp.screenWidth/2 - (gp.PlayerTileSize /2);
        screenY = gp.screenHeight/2 - (gp.PlayerTileSize /2);
        
        solidArea = new Rectangle(8,26,30,20);
        solidAreax = solidArea.x;
        solidAreay = solidArea.y;
        setDefaultValues();      
    }
    
    public void setDefaultValues(){
        worldx = gp.PlayerTileSize * 20;
        worldy = gp.PlayerTileSize * 8;
        speed = 6;
        direction = "down";
  
        //player status
        if(gp.gameState == gp.playState){
            setClass();
            gp.saveLoad.loadFromDatabase(userid);
        }
        level = 1;
        maxLife = 6;
        life = maxLife;
        strength = 1;
        dexterity = 1;
        exp = 0;
        nextlvlexp = 5;
        coin = 50;
        currentWeapon = new objWeapon(gp);
        currentShield = new objShield(gp);
        attack = getAttack();
        defense = getDefense();
        
        setItems();
    }
    public void setDefaultPositions(){
        worldx = gp.PlayerTileSize * 20;
        worldy = gp.PlayerTileSize * 6;
        direction = "down";
    }
    public void restoreLife(){
        life = maxLife;
        invincible = false;
    }
    public void setItems(){
        inventory.clear();
        inventory.add(currentWeapon);
        inventory.add(currentShield);
        inventory.add(new objkey(gp));
        inventory.add(new objBluePotion(gp));
        inventory.add(new objPurplePotion(gp));
        inventory.add(new objOrangePotion(gp));
    }
    public int getAttack(){
        attackArea = currentWeapon.attackArea;
        return attack = strength * currentWeapon.attackValue;
    }
    public int getDefense(){
        return defense = dexterity * currentShield.defenseValue;
    }
    public void setClass(){
        Pclass = gp.ui.chosen;
        getPlayerImage(Pclass);
        getPlayerAttackImage(Pclass);

    }
    public void getPlayerImage(String names){
        up1 = setup("playerpic/BACK/" + names + " BACK1", gp.PlayerTileSize, gp.PlayerTileSize);
        up2 = setup("playerpic/BACK/" + names + " BACK2", gp.PlayerTileSize, gp.PlayerTileSize);
        up3 = setup("playerpic/BACK/" + names + " BACK3", gp.PlayerTileSize, gp.PlayerTileSize);
        up4 = setup("playerpic/BACK/" + names + " BACK4", gp.PlayerTileSize, gp.PlayerTileSize);
        down1 = setup("playerpic/FRONT/" + names + " FRONT1", gp.PlayerTileSize, gp.PlayerTileSize);
        down2 = setup("playerpic/FRONT/" + names + " FRONT2", gp.PlayerTileSize, gp.PlayerTileSize);
        down3 = setup("playerpic/FRONT/" + names + " FRONT3", gp.PlayerTileSize, gp.PlayerTileSize);
        down4 = setup("playerpic/FRONT/" + names + " FRONT4", gp.PlayerTileSize, gp.PlayerTileSize);
        left1 = setup("playerpic/LEFT/" + names + " LEFT1", gp.PlayerTileSize, gp.PlayerTileSize);
        left2 = setup("playerpic/LEFT/" + names + " LEFT2", gp.PlayerTileSize, gp.PlayerTileSize);
        left3 = setup("playerpic/LEFT/" + names + " LEFT3", gp.PlayerTileSize, gp.PlayerTileSize);
        left4 = setup("playerpic/LEFT/" + names + " LEFT4", gp.PlayerTileSize, gp.PlayerTileSize);
        right1 = setup("playerpic/RIGHT/" + names + " RIGHT1", gp.PlayerTileSize, gp.PlayerTileSize);
        right2 = setup("playerpic/RIGHT/" + names + " RIGHT2", gp.PlayerTileSize, gp.PlayerTileSize);
        right3 = setup("playerpic/RIGHT/" + names + " RIGHT3", gp.PlayerTileSize, gp.PlayerTileSize);
        right4 = setup("playerpic/RIGHT/" + names + " RIGHT4", gp.PlayerTileSize, gp.PlayerTileSize);
    }
    public void getPlayerAttackImage(String names){
        attackup1 = setup("playerpic/BACK/" + names + " BACK2", gp.PlayerTileSize, gp.PlayerTileSize);
        attackup2 = setup("playerpic/BACK/" + names + " BACK2", gp.PlayerTileSize, gp.PlayerTileSize);
        attackdown1 = setup("playerpic/FRONT/" + names + " FRONT2", gp.PlayerTileSize, gp.PlayerTileSize);
        attackdown2 = setup("playerpic/FRONT/" + names + " FRONT2", gp.PlayerTileSize, gp.PlayerTileSize);
        attackleft1 = setup("playerpic/LEFT/" + names + " LEFT2", gp.PlayerTileSize, gp.PlayerTileSize);
        attackleft2 = setup("playerpic/LEFT/" + names + " LEFT2", gp.PlayerTileSize, gp.PlayerTileSize);
        attackright1 = setup("playerpic/RIGHT/" + names + " RIGHT2", gp.PlayerTileSize, gp.PlayerTileSize);
        attackright2 = setup("playerpic/RIGHT/" + names + " RIGHT2", gp.PlayerTileSize, gp.PlayerTileSize);
    }
     //eManager
    public void getSleepingImage(BufferedImage image){
        up1 = image;
        up2 = image;
        down1 = image;
        down2 = image;
        left1 = image;
        left2 = image;
        right1 = image;
        right2 = image;
    }
    public void update(){
        handleCollisionCooldown();
        if (gp.gameState == gp.dialoguestate) {
            if (gp.ui.questAcceptanceOpen) {
                gp.ui.handleQuestAcceptanceInput();
            }
        }

        if (gp.gameState == gp.playState) {
            if (gp.ui.showQuestLog) {
                //gp.ui.handleQuestLogNavigation(); // Handles up/down navigation
            }
        }

        if(attacking == true){
           attacking(); 
        }
        else if(keyH.upPressed == true || keyH.downPressed == true || keyH.leftPressed == true
                || keyH.rightPressed == true || keyH.enterPressed == true){
            if(keyH.upPressed == true){
                direction = "up";   
            }else if(keyH.downPressed == true){
               direction = "down";
            }else if(keyH.leftPressed == true){
               direction = "left";
            }else if(keyH.rightPressed == true){
               direction = "right";
            }else if(keyH.upPressed == true){
               direction = "up";    
            }else if(keyH.downPressed == true){
               direction = "down";
            }else if(keyH.leftPressed == true){
               direction = "left";
            }else if(keyH.rightPressed == true){
               direction = "right";
            }

            collision = false;
            gp.checker.checkTile(this);
            
            //check npc collision
            int npcIndex = gp.checker.checkEntity(this, gp.npc);
            interactNPC(npcIndex);
            
            //check object collision
            int objectindex = gp.checker.checKoBJECT(this, true);
            
            //check monster collision
            int monsterindex = gp.checker.checkEntity(this, gp.monster);
            contactMonster(monsterindex);
           
            gp.ehandler.checkEvent();
           
            pickobject(objectindex);

            double previousX = worldx;
            double previousY = worldy;
            if(collision == false && keyH.enterPressed == false){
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
            /*if(keyH.enterPressed == true && attackCancel == false){
                gp.playSE(4);
                attacking = true;
                spriteCounter = 0;
            }*/
            
            attackCancel = false;
            
            gp.keyH.enterPressed = false;

            boolean moved = worldx != previousX || worldy != previousY;
            walkAnimation.update(STEP_SECONDS);
            spriteNum = walkAnimation.frame();
            motionState = moved ? MotionState.WALK : MotionState.IDLE;
        }  
        else{
            standcounter++;
            if(standcounter == 20){
                spriteNum = 1;
                standcounter = 0;
            }
            if (!attacking) {
                motionState = MotionState.IDLE;
            }
        }
        
        if(invincible == true){
            invinciblecount++;
            if(invinciblecount > 60){
                invincible = false;
                invinciblecount =0;
            }
        }
        
        if(life <= 0){
            gp.music.fadeOutAndStop(100);
            gp.gameState = gp.gameOverState;
        }
         //(modified by warren)
        adjustCameraForMapBoundaries();
        updateBuffEffects();
    }   
    public void updateBuffEffects() {
        //attack buff
        if (attackBuffActive) {
            attackBuffCounter++;
            if (attackBuffCounter > objOrangePotion.EFFECT_DURATION) {
                attackBuffActive = false;
                attack = originalAttack;
                gp.ui.addMessage("Attack buff wore off!" , Color.WHITE);
            }
        }

        //defense buff
        if (defenseBuffActive) {
            defenseBuffCounter++;
            if (defenseBuffCounter > objBluePotion.EFFECT_DURATION) {
                defenseBuffActive = false;
                defense = originalDefense;
                gp.ui.addMessage("Defense buff wore off!" , Color.WHITE);
            }
        }

        //experience buff
        if (expBuffActive) {
            expBuffCounter++;
            if (expBuffCounter > objPurplePotion.EFFECT_DURATION) {
                expBuffActive = false;
                expMultiplier = 1;
                gp.ui.addMessage("Experience buff wore off!", Color.WHITE);
            }
        }
    }
    
    //(modified by warren)
    public void adjustCameraForMapBoundaries() {
        double standardScreenX = gp.screenWidth/2 - (gp.PlayerTileSize/2);
        double standardScreenY = gp.screenHeight/2 - (gp.PlayerTileSize/2);

        screenX = standardScreenX;
        screenY = standardScreenY;

        int mapWidth = gp.maxWorldCol * gp.PlayerTileSize;
        int mapHeight = gp.maxWorldRow * gp.PlayerTileSize;

        if (worldx < standardScreenX) {
            screenX = worldx;
        }

        if (worldx > mapWidth - (gp.screenWidth - standardScreenX)) {
            screenX = gp.screenWidth - (mapWidth - worldx);
        }

        if (worldy < standardScreenY) {
            screenY = worldy;
        }

        if (worldy > mapHeight - (gp.screenHeight - standardScreenY)) {
            screenY = gp.screenHeight - (mapHeight - worldy);
        }
    }
    private void handleCollisionCooldown() {
        if (collisionCooldown) {
            collisionCooldownCounter++;
            if (collisionCooldownCounter > 800) {
                collisionCooldown = false;
                collisionCooldownCounter = 0;
            }
        }
    }
    public void attacking(){
        spriteCounter++;

        // Three beats: wind-up, lunge, recover. The visual offset is applied
        // in Entity.draw; collision still uses the real world position.
        if(spriteCounter <= 5){
            spriteNum = 1;
            setAttackOffset(-2);
        }
        else if(spriteCounter <= 15){
            spriteNum = 2;
            setAttackOffset(10);
        }
        else if(spriteCounter <= 25){
            spriteNum = 2;
            setAttackOffset(4);

            // save current world x and y
            double currentWorldX = worldx;
            double currentWorldY = worldy;
            int solidAreaWidth = solidArea.width;
            int solidAreaHeight = solidArea.height;

            // update
            switch(direction){
                case "up": worldy -= attackArea.height;
                break;
                case "down": worldy += attackArea.height;
                break;
                case "left": worldx -= attackArea.width;
                break;
                case "right": worldx += attackArea.width;
                break;
            }

            // attack area becomes solid area
            solidArea.width = attackArea.width;
            solidArea.height = attackArea.height;

            worldx = currentWorldX;
            worldy = currentWorldY;
            solidArea.width = solidAreaWidth;
            solidArea.height = solidAreaHeight;
        }

        if(spriteCounter > 25){
            spriteNum = 1;
            spriteCounter = 0;
            attacking = false;
            attackOffsetX = 0;
            attackOffsetY = 0;
        }
    }

    private void setAttackOffset(int value) {
        attackOffsetX = 0;
        attackOffsetY = 0;
        switch (direction) {
            case "up": attackOffsetY = -value; break;
            case "down": attackOffsetY = value; break;
            case "left": attackOffsetX = -value; break;
            case "right": attackOffsetX = value; break;
            default: break;
        }
    }

    public void checkLevelUp(){
        if(exp >= nextlvlexp){
            level++;
            nextlvlexp = nextlvlexp * 2;
            int oldMaxLife = maxLife;
            maxLife += 2;
            life = maxLife;
            strength++;
            dexterity++;
            attack = getAttack();
            defense = getDefense();
            gp.playSE(14);
            gp.gameState = gp.dialoguestate;
            gp.ui.currentdialogue = "You are level " + level + " now!\n" + "You became stronger!";
            
        }
    }
    public void gainExperience(int baseExp) {
        int gainedExp = baseExp * expMultiplier;
        exp += gainedExp;
        gp.ui.addMessage("Gained " + gainedExp + " EXP!" + (expMultiplier > 1 ? " (×" + expMultiplier + " bonus)" : "") , Color.WHITE);
        checkLevelUp();
    }
    public void contactMonster(int i) {
        if (i != 999 && !collisionCooldown && gp.monster[gp.currentMap][i].dying == false) {
            gp.playMusic(16);
            gp.gameState = gp.qnaState;
            gp.ui.openQnA(gp.monster[gp.currentMap][i]);
            collisionCooldown = true;
            collisionCooldownCounter = 0;    
        }
    }
    
    public void interactNPC(int i){
        if(gp.keyH.enterPressed == true){
            if(i != 999){
                attackCancel = true;
                gp.gameState = gp.dialoguestate;
                gp.npc[gp.currentMap][i].speak();
            }
        }
    }
    
    public void faceEntity(Entity target) {
        double dx = target.worldx - this.worldx;
        double dy = target.worldy - this.worldy;

        if (Math.abs(dx) > Math.abs(dy)) {
            direction = dx > 0 ? "right" : "left";
            target.direction = dx > 0 ? "left" : "right";
        } else {
            direction = dy > 0 ? "down" : "up";
            target.direction = dy > 0 ? "up" : "down";
        }
    }
    
    public String getOppositeDirection() {
        switch(direction) {
            case "up": return "down";
            case "down": return "up";
            case "left": return "right";
            case "right": return "left";
        }
        return "down";
    }
    
    public void pickobject(int i) {
        if (i != 999) {
            // Update quest progress for item collection
            for (Quest quest : activeQuests) {
                // Check if this is the item we need for a quest
                if (quest.getState() == Quest.IN_PROGRESS && quest.getItemToCollect() == gp.obj[gp.currentMap][i].type) {
                    quest.addItemCollection(gp.obj[gp.currentMap][i].type);

                    // If the quest is now completed, notify the player
                    if (quest.getState() == Quest.COMPLETED) {
                        gp.ui.addMessage("Quest completed: " + quest.getName() , Color.GREEN);
                    }
                }
            }

            // Handle coin pickups directly
            if (gp.obj[gp.currentMap][i].name.equals(objCoinBronze.objName)) {
                gp.obj[gp.currentMap][i].use(this);
                gp.obj[gp.currentMap][i] = null;
            }
            // Handle obstacle interactions
            else if (gp.obj[gp.currentMap][i].type == type_obstacle) {
                if (keyH.enterPressed == true) {
                    gp.obj[gp.currentMap][i].interact();
                }
            }
            // Handle other items (add to inventory)
            else {
                String text;
                if (canObtainItem(gp.obj[gp.currentMap][i]) == true) {
                    gp.music.pause();
                    gp.playSE(14);
                    new java.util.Timer().schedule(new java.util.TimerTask() {
                        @Override
                        public void run() {
                            gp.music.resume();
                        }
                    }, 3000);
                    text = "Got a " + gp.obj[gp.currentMap][i].name + "!";
                } else {
                    text = "You cannot carry anymore items!";
                }
                
                gp.ui.addMessage(text , Color.WHITE);
                gp.obj[gp.currentMap][i] = null;
            }
        }
    }
    //MODIFIED 5-10-2025(WARREN)
    public void selectItem() {
    int itemIndex = gp.ui.getItemIndexonSlot(gp.ui.playerSlotCol, gp.ui.playerSlotRow);
    if (itemIndex < inventory.size()) {
        Entity selectedItem = inventory.get(itemIndex);
        if (selectedItem.type == type_sword || selectedItem.type == type_axe) {
            currentWeapon = selectedItem;
            attack = getAttack();
        }
        if (selectedItem.type == type_shield) {
            currentShield = selectedItem;
            defense = getDefense();
        }
        if (selectedItem.type == type_light) {
            if (currentLight == selectedItem) {
                currentLight = null;
                System.out.println("Lantern unequipped.");
            } else {
                currentLight = selectedItem;
                System.out.println("Lantern equipped: " + selectedItem.name);
            }
            lightUpdated = true;
            System.out.println("Light updated flag set.");
        }
        if (selectedItem.type == type_consumable) {
            gp.ui.previousGameState = gp.gameState;
            if (selectedItem.use(this)) {
                if (selectedItem.amount > 1) {
                    selectedItem.amount--;
                } else {
                    inventory.remove(itemIndex);
                }
            }
        }
    }
}

    public int searchItemInInventory(String itemName){
        int itemIndex = 999;
        for(int i = 0; i < inventory.size(); i++){
            if(inventory.get(i).name.equals(itemName)){
                itemIndex = i;
                break;
            }
        }
        return itemIndex;
    }
    //hehehehehe
    public boolean canObtainItem(Entity item) {
        boolean canObtain = false;
        Entity newItem;

        if (item.name.equals(objCoinBronze.objName)) {
            newItem = new objCoinBronze(gp, item.value);
        } else {
            newItem = gp.eGenerator.getObject(item.name);
        }

        if (newItem.stackable) {
            int index = searchItemInInventory(newItem.name);
            if (index != 999) {

                if (newItem instanceof objCoinBronze && inventory.get(index) instanceof objCoinBronze) {
                    if (((objCoinBronze) newItem).value == ((objCoinBronze) inventory.get(index)).value) {
                        inventory.get(index).amount++;
                        canObtain = true;
                    } else {

                        if (inventory.size() < maxinventorySize) {
                            inventory.add(newItem);
                            canObtain = true;
                        }
                    }
                } else {

                    inventory.get(index).amount++;
                    canObtain = true;
                }
            } else {

                if (inventory.size() < maxinventorySize) {
                    inventory.add(newItem);
                    canObtain = true;
                }
            }
        } else {

            if (inventory.size() < maxinventorySize) {
                inventory.add(newItem);
                canObtain = true;
            }
        }
        return canObtain;
    }
    
  //MODIFIED 5-12-2025(WARREN)
    @Override
    public void draw(Graphics2D g2) {
        BufferedImage image = null;
        double tempscreenX, tempscreenY;

        // Determine screen coordinates based on camera state
        if (gp.cameraFollowingPlayer || gp.cameraFocusTarget == null) {
            tempscreenX = screenX + shakeOffsetX;
            tempscreenY = screenY + shakeOffsetY;
        } else if (gp.cameraFocusTarget == this) {
            tempscreenX = gp.screenWidth / 2.0 - gp.PlayerTileSize / 2.0 + shakeOffsetX;
            tempscreenY = gp.screenHeight / 2.0 - gp.PlayerTileSize / 2.0 + shakeOffsetY;
        } else {
            tempscreenX = worldx - gp.cameraFocusTarget.worldx + gp.screenWidth / 2.0 - gp.PlayerTileSize / 2.0 + shakeOffsetX;
            tempscreenY = worldy - gp.cameraFocusTarget.worldy + gp.screenHeight / 2.0 - gp.PlayerTileSize / 2.0 + shakeOffsetY;
        }

        switch (direction) {
            case "up":
                if (attacking == false) {
                    if (spriteNum == 1) image = up1;
                    if (spriteNum == 2) image = up2;
                    if (spriteNum == 3) image = up3;
                    if (spriteNum == 4) image = up4;
                }
                if (attacking == true) {
                    tempscreenY -= gp.PlayerTileSize;
                    if (spriteNum == 1) image = attackup1;
                    if (spriteNum == 2) image = attackup2;
                }
                break;
            case "down":
                if (attacking == false) {
                    if (spriteNum == 1) image = down1;
                    if (spriteNum == 2) image = down2;
                    if (spriteNum == 3) image = down3;
                    if (spriteNum == 4) image = down4;
                }
                if (attacking == true) {
                    if (spriteNum == 1) image = attackdown1;
                    if (spriteNum == 2) image = attackdown2;
                }
                break;
            case "left":
                if (attacking == false) {
                    if (spriteNum == 1) image = left1;
                    if (spriteNum == 2) image = left2;
                    if (spriteNum == 3) image = left3;
                    if (spriteNum == 4) image = left4;
                }
                if (attacking == true) {
                    tempscreenX -= gp.PlayerTileSize;
                    if (spriteNum == 1) image = attackleft1;
                    if (spriteNum == 2) image = attackleft2;
                }
                break;
            case "right":
                if (attacking == false) {
                    if (spriteNum == 1) image = right1;
                    if (spriteNum == 2) image = right2;
                    if (spriteNum == 3) image = right3;
                    if (spriteNum == 4) image = right4;
                }
                if (attacking == true) {
                    if (spriteNum == 1) image = attackright1;
                    if (spriteNum == 2) image = attackright2;
                }
                break;
        }

        if (drawing) {
            g2.drawImage(image, (int)tempscreenX, (int)tempscreenY, null);
        } 
    }
}