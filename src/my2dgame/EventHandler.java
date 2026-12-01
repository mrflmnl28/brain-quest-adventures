package my2dgame;

import entity.Entity;
import java.awt.Color;
import java.awt.Graphics2D;
import monster.Boss_Cave;
import monster.Boss_Cliff;
import monster.Boss_Desert;
import monster.Boss_Forest;
import monster.Boss_Winter;
import objectclass.objTicketCave;
import objectclass.objTicketCliff;
import objectclass.objTicketDesert;
import objectclass.objTicketForest;
import objectclass.objTicketWinter;

public class EventHandler {
    Gamepanel gp;
    EventRect eventRect[][][];
    
    int previousEventX, previousEventY;
    boolean canTouchEvent = true;
    int tempMap, tempCol, tempRow;
    
    public EventHandler(Gamepanel gp){
        this.gp = gp;
        eventRect = new EventRect[gp.maxMap][gp.maxWorldCol][gp.maxWorldRow];
        
        int map = 0;
        int col = 0;
        int row = 0;
        while(map < gp.maxMap && col < gp.maxWorldCol && row < gp.maxWorldRow){
            eventRect[map][col][row] = new EventRect();
            eventRect[map][col][row].x = 23;
            eventRect[map][col][row].y = 23;
            eventRect[map][col][row].width = 2;
            eventRect[map][col][row].height = 2;
            eventRect[map][col][row].eventRectDefaultX = eventRect[map][col][row].x;
            eventRect[map][col][row].eventRectDefaultY = eventRect[map][col][row].y;

            col++;
            if(col == gp.maxWorldCol){
                col = 0;
                row++;
                
                if(row == gp.maxWorldRow){
                    row = 0;
                    map++;
                }
            }
        }
       
    }
    
    public void checkEvent(){
        //check if player is one tile away from last event
        double xDistance = Math.abs(gp.player.worldx - previousEventX);
        double yDistance = Math.abs(gp.player.worldy - previousEventY);
        int distance = (int)Math.max(xDistance, yDistance);
        if(distance >gp.PlayerTileSize){
            canTouchEvent = true;
        }
        if(canTouchEvent == true){
            //damage pit location
            if(hit(0,12,41,"any") == true){damagePit(gp.dialoguestate);} // main map
            else if(hit(2,9,37,"any") == true){damagePit(gp.dialoguestate);} // extension map
            
            //interior main map
            else if(hit(0,7,10,"up") == true){teleport(3,21,31, gp.indoor); gp.saveLoad.saveToDatabase(gp.player.userid);
                gp.saveLoad.saveAtSavepoint(gp.player.userid,0,7,10,"any",gp.eManager.lighting.dayCounter); 
                gp.saveLoad.savePlayerItems(gp.player.userid);
                gp.saveLoad.combineInventory();} // main map interior
            else if(hit(3,21,31,"any") == true){teleport(0,7,10, gp.outside);} // main map
            
            //papunta extension
            else if(hit(0,36,1,"any") == true){teleport(2,24,47,gp.lobby);switchMap2();}
            else if(hit(0,37,1,"any") == true){teleport(2,25,47,gp.lobby);switchMap2();}

            //pabalik sa main map
            else if(hit(2,24,48,"any") == true){ teleport(0,36,2,gp.lobby);switchMap1();}
            else if(hit(2,25,48,"any") == true){teleport(0,37,2,gp.lobby);switchMap1();}
   
            //character tent
            else if(hit(2,8,37,"any") == true){teleport(5,25,27,gp.indoor); }
            else if(hit(5,24,27,"any") == true){teleport(2,8,37,gp.lobby);} //exit extension

            //extension map merchant
            else if(hit(2,40,5,"any") == true){teleport(4,24,30,gp.indoor);}
            else if(hit(4,24,30,"any") == true){teleport(2,40,5,gp.lobby);}
            
            //papunta winter
            else if (hit(2,3,1,"any")) {
                if (gp.player.searchItemInInventory(objTicketWinter.objName) != 999
                        || (gp.restoration != null && gp.restoration.isFerryRepaired())) {
                    teleport(7,45,47,gp.outside);
                    switchMap4();
                }else{
                    gp.gameState = gp.dialoguestate;
                    gp.ui.currentdialogue = "You need a Winter Ticket to enter the Winter Dungeon!";
                    canTouchEvent = false;
                }
            }
            
            //winter interior
            else if(hit(7,5,4,"up") == true){teleport(12,36,15,gp.indoor);}
            else if(hit(12,36,15,"up") == true){teleport(7,5,4,gp.indoor);}
            
            //boss interior
            else if(hit(7,40,5,"up") == true){teleport(13,36,20,gp.indoor); canTouchEvent = true;}
            else if(hit(13,36,21,"down") == true){teleport(7,40,5,gp.outside);}
            else if (hit(13, 36, 20, "any")){bossWinter();}
            else if (hit(13, 36, 18, "any")){triggerBossQnA();}
            
            //pabalik extension
            else if(hit(7,45,48,"any") == true){ teleport(2,3,2,gp.outside); switchMap2();}
            else if(hit(7,44,48,"any") == true){ teleport(2,3,2,gp.outside); switchMap2();}
            else if(hit(1,12,9,"up") == true){speak(gp.npc[1][0]);}
            else if(hit(4,29,25,"up") == true){speak(gp.npc[4][0]);}
            
            //forest map
            else if (hit(2,1,25,"any")){
                if (gp.player.searchItemInInventory(objTicketForest.objName) != 999
                        || (gp.restoration != null && gp.restoration.isFerryRepaired())) {
                    gp.music.fadeOutAndStop(100);
                    teleport(6,48,37,gp.outside);
                    switchMap3();
                }else{
                    gp.gameState = gp.dialoguestate;
                    gp.ui.currentdialogue = "You need a Forest Ticket to enter the Forest Dungeon!";
                    canTouchEvent = false;
                }
            }
            else if(hit(2,1,25,"any") == true){teleport(6,48,37,gp.outside);switchMap3();} //extension to forest
            else if(hit(6,48,37,"any") == true){teleport(2,1,25,gp.outside); switchMap2();} //exit ng forest
            else if(hit(6,48,36,"any") == true){teleport(2,1,25,gp.outside);  switchMap2();} //exit ng forest
            else if(hit(6,43,1,"any") == true){teleport(18,24,48,gp.outside);canTouchEvent = true;} //exit ng forest
            else if(hit(18,24,49,"any") == true){teleport(6,43,1,gp.outside);}
            //boss
            else if (hit(18, 24, 42, "any")){triggerBossQnA();}
             //MODIFIED 5-12-2025(WARREN)
            else if (hit(18, 24, 47, "any")){skeletonLord();}
            
            //forest chest interior
            else if(hit(6,2,3,"up") == true){teleport(11,25,35,gp.indoor);}
            else if(hit(11,25,35,"any") == true){teleport(6,2,3,gp.outside);}
            
            //cave
            else if(hit(2,24,3,"any") == true){
                if (gp.player.searchItemInInventory(objTicketCave.objName) != 999
                        || (gp.restoration != null && gp.restoration.isFerryRepaired())) {
                    teleport(8,14,47,gp.outside);
                    switchMap5();
                } else {
                    gp.gameState = gp.dialoguestate;
                    gp.ui.currentdialogue = "You need a Cave Ticket to enter the Cave Dungeon!";
                    canTouchEvent = false;
                }
            }
            else if(hit(8,14,48,"any") == true){teleport(2,24,3,gp.outside);switchMap2();}
            else if(hit(8,13,48,"any") == true){teleport(2,24,3,gp.outside);switchMap2();}
            else if (hit(8, 11, 13, "any")){bossCave();}
            else if (hit(8, 12, 13, "any")){bossCave();}
            else if (hit(8, 13, 13, "any")){bossCave();}
            else if (hit(8, 12, 10, "any")){triggerBossQnA();}
            
            //cave chest interior
            else if(hit(8,41,2,"any") == true){teleport(16,21,23,gp.indoor);}
            else if(hit(16,20,23,"any") == true){teleport(8,41,2,gp.outside);}
            else if(hit(16,21,23,"any") == true){teleport(8,41,2,gp.outside);}
            
            //cliff
            else if(hit(2,48,1,"any") == true){
                if (gp.player.searchItemInInventory(objTicketCliff.objName) != 999
                        || (gp.restoration != null && gp.restoration.isFerryRepaired())) {
                    teleport(9,5,48,gp.outside);
                    switchMap6();
                } else {
                    gp.gameState = gp.dialoguestate;
                    gp.ui.currentdialogue = "You need a Cliff Ticket to enter the Cliff Dungeon!";
                    canTouchEvent = false;
                }
            }

            else if(hit(9,5,48,"any") == true){teleport(2,48,1,gp.outside);switchMap2();}
           
            //boss room interior
            else if(hit(9,24,20,"any") == true){teleport(14,6,18,gp.outside);}
            else if(hit(14,6,18,"any") == true){teleport(9,24,20,gp.outside);}
            else if (hit(14, 6, 17, "any")){bossCliff();}
            else if (hit(14, 7, 11, "any")){triggerBossQnA();}
            else if (hit(14, 8, 11, "any")){triggerBossQnA();}
            else if (hit(14, 9, 11, "any")){triggerBossQnA();}
            
            //chest room
            else if(hit(9,18,15,"any") == true){teleport(15,11,18,gp.indoor);}
            else if(hit(15,11,18,"any") == true){teleport(9,18,15,gp.outside);}
            
            //desert
            else if(hit(2,48,28,"any") == true){
                if (gp.player.searchItemInInventory(objTicketDesert.objName) != 999
                        || (gp.restoration != null && gp.restoration.isFerryRepaired())) {
                    teleport(10,0,24,gp.outside);
                    switchMap7();
                } else {
                    gp.gameState = gp.dialoguestate;
                    gp.ui.currentdialogue = "You need a Desert Ticket to enter the Desert Dungeon!";
                    canTouchEvent = false;
                }
            }
            else if(hit(10,0,24,"any") == true){teleport(2,48,28,gp.outside);switchMap2();}
            else if(hit(10,0,23,"any") == true){teleport(2,48,28,gp.outside);switchMap2();}
            
            //desert interior
            else if(hit(10,11,8,"any") == true){teleport(19,36,16,gp.indoor);}
            else if(hit(19,36,16,"any") == true){teleport(10,11,8,gp.outside);}
            
            //desert boss
            else if(hit(10,32,8,"any") == true){teleport(17,36,18,gp.indoor); canTouchEvent = true;}
            else if(hit(17,36,19,"any") == true){teleport(10,32,8,gp.outside);}
            else if(hit(17, 36, 18, "any")){bossDesert();}
            else if(hit(17, 36, 16, "any")){triggerBossQnA();}
        }
    }
    public void switchMap0(){
        gp.music.fadeOutAndStop(100);
        gp.pendingMusic = 0; 
        gp.musicFadeTimer = 6; 
        gp.ui.CorrectAnswer = 0;
        gp.ui.monsterDefeatedCounter = 0;
        gp.ui.timeStart = false; 
        gp.ui.timingActive = false;
    }
    public void switchMap1(){
        gp.pendingMusic = 1; 
        gp.musicFadeTimer = 12; 
        gp.queuedPopup = "Veridale"; gp.popupDelay = 60;
        gp.ui.CorrectAnswer = 0;
        gp.ui.monsterDefeatedCounter = 0;
        gp.ui.timeStart = false; 
        gp.ui.timingActive = false;   
    }
    public void switchMap2() {
        gp.pendingMusic = 2; 
        gp.musicFadeTimer = 12; 
        gp.queuedPopup = " Crossroads of Insight"; gp.popupDelay = 60;
        gp.ui.CorrectAnswer = 0;
        gp.ui.monsterDefeatedCounter = 0;
        gp.ui.timeStart = false; 
        gp.ui.timingActive = false;
    }
    public void switchMap3(){
        gp.pendingMusic = 3; 
        gp.musicFadeTimer = 12; 
        gp.queuedPopup = "Whispering Grove"; gp.popupDelay = 60;
        gp.ui.timeStart = true; 
        gp.ui.playtime += (double)1/60;
        gp.ui.timingActive = true;
    }
    public void switchMap4(){
        gp.pendingMusic = 4; 
        gp.musicFadeTimer = 12; 
        gp.queuedPopup = "Glacial Depths"; gp.popupDelay = 60; 
        gp.ui.timeStart = true; 
        gp.ui.playtime += (double)1/60;
        gp.ui.timingActive = true;
    }
    public void switchMap5(){
        gp.pendingMusic = 5; 
        gp.musicFadeTimer = 12; 
        gp.queuedPopup = "Echoing Abyss"; gp.popupDelay = 60; 
        gp.ui.timeStart = true; 
        gp.ui.playtime += (double)1/60;
        gp.ui.timingActive = true;
    }
    public void switchMap6(){
        gp.pendingMusic = 6; 
        gp.musicFadeTimer = 12; 
        gp.queuedPopup = "Skyfall Bridge"; gp.popupDelay = 60; 
        gp.ui.timeStart = true; 
        gp.ui.playtime += (double)1/60;
        gp.ui.timingActive = true;
    }
    public void switchMap7(){
        gp.pendingMusic = 7; 
        gp.musicFadeTimer = 12; 
        gp.queuedPopup = "Scorchwind Ruins"; gp.popupDelay = 60;
        gp.ui.timeStart = true; 
        gp.ui.playtime += (double)1/60;
        gp.ui.timingActive = true;
    }
    //Modified part 2 trap with effect under the players feet
    public void drawEventRects(Graphics2D g2) {
        g2.setColor(Color.red);

        int[][] eventPositions = {
            //Damage pit
            {0, 12, 41},
            {0, 20, 6},
            //interior
            {3,21,31},
            //save position
             {2, 8, 37}, // save
             {0,7,13},
             
            //Teleport locations
            {0, 7, 10},
            {1, 12, 13},
            {0,36,1},
            {0, 37, 1},
            {2, 24, 48},
            {2, 25, 48},
            {2, 40, 5},
            {4, 24, 30},
            {2, 3, 1},
            {3, 45, 48},
            {3, 44, 48},
            //NPC interaction spots
            {1, 12, 9},
            {4, 29, 25},
            
            
            
            {2, 2,23}, //forest leaderboard
            {2, 3,5}, // winter leaderboard
            {2, 22, 5}, //cave
            {2, 47, 3},
            {2, 46, 27},
            //forest
            {2,1,25},
            {6,48,37},
            {6,48,36},
            
            //forest interior chest room
            {6,2,3},
            {11,25,35},
            
            //winter finished
            {7,40,6},
            {7,40,5},//chest
            {7,5,4},//boss
            
            
            //cliff
            {2,48,1},
            {9,5,48},
            {9,24,20},
            {9,18,15},
            
            //cave
            {2,24,3},
            {8,14,48},
            {8,15,48},
            {8,41,2},
            
            //desert
            {2,48,28},
            {10,0,24},
            {10,0,23},
            {10,11,8},
            {16,36,16},
            {10,32,8},//boss room
            {17,36,19}        
        };

        for (int[] position : eventPositions) {
            int map = position[0];
            int col = position[1];
            int row = position[2];

            if (map == gp.currentMap) {
                EventRect rect = eventRect[map][col][row];

                int worldX = col * gp.PlayerTileSize;
                int worldY = row * gp.PlayerTileSize;
                int screenX = worldX - (int)gp.player.worldx + (int)gp.player.screenX;
                int screenY = worldY - (int)gp.player.worldy + (int)gp.player.screenY;

                if (worldX + gp.PlayerTileSize > gp.player.worldx - gp.player.screenX && 
                    worldX - gp.PlayerTileSize < gp.player.worldx + gp.player.screenX && 
                    worldY + gp.PlayerTileSize > gp.player.worldy - gp.player.screenY && 
                    worldY - gp.PlayerTileSize < gp.player.worldy + gp.player.screenY) {

                    g2.setColor(Color.yellow);
                    g2.drawRect(screenX, screenY, gp.PlayerTileSize, gp.PlayerTileSize);

                    g2.setColor(Color.red);
                    g2.drawRect(screenX + rect.x, screenY + rect.y, rect.width, rect.height);

                    Color transparentRed = new Color(255, 0, 0, 64);
                    g2.setColor(transparentRed);
                    g2.fillRect(screenX + rect.x, screenY + rect.y, rect.width, rect.height);
                }
            }
        }
    }
    public boolean hit(int map, int col, int row, String reqDirection){
        boolean hit = false;
         
        if(map == gp.currentMap){
            gp.player.solidArea.x = (int)gp.player.worldx + gp.player.solidArea.x;
            gp.player.solidArea.y = (int)gp.player.worldy + gp.player.solidArea.y;
            eventRect[map][col][row].x = col * gp.PlayerTileSize + eventRect[map][col][row].x;
            eventRect[map][col][row].y = row * gp.PlayerTileSize + eventRect[map][col][row].y;

            if(gp.player.solidArea.intersects(eventRect[map][col][row]) && eventRect[map][col][row].eventDone == false){
                if(gp.player.direction.contentEquals(reqDirection) || reqDirection.contentEquals("any")){
                    hit = true;

                    previousEventX = (int)gp.player.worldx;
                    previousEventY = (int)gp.player.worldy;
                }
            }

            gp.player.solidArea.x = gp.player.solidAreax;
            gp.player.solidArea.y = gp.player.solidAreay;
            eventRect[map][col][row].x = eventRect[map][col][row].eventRectDefaultX;
            eventRect[map][col][row].y = eventRect[map][col][row].eventRectDefaultY;
        }

        return hit;
    }  
    public void damagePit(int gameState) {
        // Save player position for potential respawn
        int playerX = (int)gp.player.worldx;
        int playerY = (int)gp.player.worldy;
        int currentMap = gp.currentMap;

        // Instead of direct damage, open QnA
        gp.gameState = gp.pitQnAState;
        gp.ui.openDamagePitQnA(playerX, playerY, currentMap);
        canTouchEvent = false;
    } 
    public void teleport(int map, int col, int row, int area){
        if (gp.bombs != null) {
            gp.bombs.clearSpace(false);
        }
        gp.gameState = gp.transitionState;
        gp.nextArea = area;
        tempMap = map;
        tempCol = col;
        tempRow = row;
        
        canTouchEvent = false;
    }
    public void speak(Entity entity){
        if(gp.keyH.enterPressed == true){
            gp.gameState = gp.dialoguestate;
            entity.speak();
        }
    }
    public void triggerBossQnA() {
        for (int i = 0; i < gp.monster[gp.currentMap].length; i++) {
            if (gp.monster[gp.currentMap][i] != null && gp.monster[gp.currentMap][i].type == gp.monster[gp.currentMap][i].type_boss) {
                System.out.println("Boss found at index " + i + ": " + gp.monster[gp.currentMap][i].name);
                gp.music.pause();
                if(gp.monster[gp.currentMap][i].name == "Boss_Forest"){
                    gp.playMusic(18);
                }else if(gp.monster[gp.currentMap][i].name == "Boss_Winter"){
                    gp.playMusic(17);
                }
                gp.gameState = gp.qnaState;
                gp.ui.openQnA(gp.monster[gp.currentMap][i]);
                canTouchEvent = false;
                gp.player.collisionCooldown = true;
                gp.player.collisionCooldownCounter = 0;
                break;
            }
        }
    }
     //MODIFIED 5-12-2025(WARREN)
    public void skeletonLord() {
        boolean bossAlive = false;
        for (int i = 0; i < gp.monster[gp.currentMap].length; i++) {
            if (gp.monster[gp.currentMap][i] != null && 
                gp.monster[gp.currentMap][i].name.equals(Boss_Forest.monName)) {
                bossAlive = true;
                break;
            }
        }

        if (gp.bossBattleOn == false && bossAlive) {
            gp.gameState = gp.cutsceneState;
            gp.csManager.sceneNum = gp.csManager.skeletonLord;
        }
    }
    
    public void bossWinter() {
        boolean bossAlive = false;
        for (int i = 0; i < gp.monster[gp.currentMap].length; i++) {
            if (gp.monster[gp.currentMap][i] != null && 
                gp.monster[gp.currentMap][i].name.equals(Boss_Winter.monName)) {
                bossAlive = true;
                break;
            }
        }

        if (gp.bossBattleOn == false && bossAlive) {
            gp.gameState = gp.cutsceneState;
            gp.csManager.sceneNum = gp.csManager.winterBoss;
        }
    }
    public void bossCave() {
        boolean bossAlive = false;
        for (int i = 0; i < gp.monster[gp.currentMap].length; i++) {
            if (gp.monster[gp.currentMap][i] != null && 
                gp.monster[gp.currentMap][i].name.equals(Boss_Cave.monName)) {
                bossAlive = true;
                break;
            }
        }

        if (gp.bossBattleOn == false && bossAlive) {
            gp.gameState = gp.cutsceneState;
            gp.csManager.sceneNum = gp.csManager.caveBoss;
        }
    }
    public void bossCliff() {
        boolean bossAlive = false;
        for (int i = 0; i < gp.monster[gp.currentMap].length; i++) {
            if (gp.monster[gp.currentMap][i] != null && 
                gp.monster[gp.currentMap][i].name.equals(Boss_Cliff.monName)) {
                bossAlive = true;
                break;
            }
        }

        if (gp.bossBattleOn == false && bossAlive) {
            gp.gameState = gp.cutsceneState;
            gp.csManager.sceneNum = gp.csManager.cliffBoss;
        }
    }
    public void bossDesert() {
        boolean bossAlive = false;
        for (int i = 0; i < gp.monster[gp.currentMap].length; i++) {
            if (gp.monster[gp.currentMap][i] != null && 
                gp.monster[gp.currentMap][i].name.equals(Boss_Desert.monName)) {
                bossAlive = true;
                break;
            }
        }

        if (gp.bossBattleOn == false && bossAlive) {
            gp.gameState = gp.cutsceneState;
            gp.csManager.sceneNum = gp.csManager.desertBoss;
        }
    }
}
