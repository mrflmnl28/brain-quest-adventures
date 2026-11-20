//MODIFIED 5-12-2025(WARREN)
package my2dgame;

import entity.Entity;
import entity.PlayerDummy;
import java.awt.Graphics2D;
import monster.Boss_Cave;
import monster.Boss_Cliff;
import monster.Boss_Desert;
import monster.Boss_Forest;
import monster.Boss_Winter;
import objectclass.objIronDoor;

public class CutSceneManager {
    Gamepanel gp;
    Graphics2D g2;
    
    public int sceneNum;
    public int scenePhase;
    
    public final int NA = 0;
    public final int skeletonLord = 1;
    public final int winterBoss = 2;
    public final int caveBoss = 3;
    public final int cliffBoss = 4;
    public final int desertBoss = 5;
    
    public CutSceneManager(Gamepanel gp){
        this.gp = gp;
        
    }
    public void draw(Graphics2D g2){
        this.g2 = g2;
        
        switch(sceneNum){
            case skeletonLord: scene_skeletonLord(); break;
            case winterBoss: scene_bossWinter(); break;
            case caveBoss: scene_bossCave(); break;
            case cliffBoss: scene_bossCliff(); break;
            case desertBoss: scene_bossDesert(); break;
        }
    }
    public void scene_skeletonLord() {
        if (scenePhase == 0) {
            gp.bossBattleOn = true;
            for (int i = 0; i < gp.obj[1].length; i++) {
                if (gp.obj[gp.currentMap][i] == null) {
                    gp.obj[gp.currentMap][i] = new objIronDoor(gp);
                    gp.obj[gp.currentMap][i].worldx = 24 * gp.PlayerTileSize;
                    gp.obj[gp.currentMap][i].worldy = 48 * gp.PlayerTileSize;
                    gp.obj[gp.currentMap][i].temp = true;
                    break;
                }
            }
            for (int i = 0; i < gp.npc[1].length; i++) {
                if (gp.npc[gp.currentMap][i] == null) {
                    gp.npc[gp.currentMap][i] = new PlayerDummy(gp);
                    gp.npc[gp.currentMap][i].worldx = gp.player.worldx;
                    gp.npc[gp.currentMap][i].worldy = gp.player.worldy;
                    gp.npc[gp.currentMap][i].direction = gp.player.direction;
                    break;
                }
            }
            gp.player.drawing = false;
            scenePhase++;
        }
        if (scenePhase == 1) {
            gp.player.worldy -= 2;
            if (gp.player.worldy < gp.PlayerTileSize * 45) {
                scenePhase++;
            }
        }
        if (scenePhase == 2) {
            for (int i = 0; i < gp.monster[1].length; i++) {
                if (gp.monster[gp.currentMap][i] != null &&
                        gp.monster[gp.currentMap][i].name == Boss_Forest.monName) {
                    gp.ui.npc = gp.monster[gp.currentMap][i];
                    scenePhase++;
                    break;
                }
            }
        }
        if (scenePhase == 3) {
            Entity boss = gp.ui.npc;
            if (boss != null && boss.dialogues[boss.dialogue_index] != null) {
                if (!gp.ui.currentdialogue.equals(boss.dialogues[boss.dialogue_index])) {
                    gp.ui.currentdialogue = boss.dialogues[boss.dialogue_index];
                    gp.ui.fullDialogueText = "";
                    gp.ui.currentAnimatedText.setLength(0);
                    gp.ui.charIndex = 0;
                    gp.ui.isDialogueAnimating = true;
                    gp.ui.dialogueFinished = false;
                }
                if (gp.ui.isDialogueAnimating) {
                    gp.ui.textAnimationCounter++;
                    if (gp.ui.textAnimationCounter >= gp.ui.TEXT_SPEED) {
                        gp.ui.textAnimationCounter = 0;
                        if (gp.ui.charIndex < gp.ui.fullDialogueText.length()) {
                            gp.ui.currentAnimatedText.append(gp.ui.fullDialogueText.charAt(gp.ui.charIndex));
                            gp.ui.charIndex++;
                            if (gp.ui.charIndex % 3 == 0) {
                                gp.playSE(10);
                            }
                        } else {
                            gp.ui.isDialogueAnimating = false;
                            gp.ui.dialogueFinished = true;
                        }
                    }
                }
                gp.ui.drawDialogueScreen();
                if (gp.keyH.enterPressed) {
                    gp.keyH.enterPressed = false;
                    if (gp.ui.isDialogueAnimating) {
                        gp.ui.currentAnimatedText = new StringBuilder(gp.ui.fullDialogueText);
                        gp.ui.isDialogueAnimating = false;
                        gp.ui.dialogueFinished = true;
                    } else if (gp.ui.dialogueFinished) {
                        boss.dialogue_index++;
                        gp.ui.fullDialogueText = "";
                        gp.ui.currentAnimatedText.setLength(0);
                        gp.ui.charIndex = 0;
                        gp.ui.isDialogueAnimating = true;
                        gp.ui.dialogueFinished = false;
                    }
                }
            } else {
                if (boss != null) {
                    boss.dialogue_index = 0;
                }
                gp.ui.currentdialogue = null;
                gp.ui.fullDialogueText = "";
                gp.ui.currentAnimatedText.setLength(0);
                gp.ui.charIndex = 0;
                gp.ui.isDialogueAnimating = false;
                gp.ui.dialogueFinished = false;
                scenePhase++;
            }
        }
        if(scenePhase == 4) {
            for(int i = 0; i < gp.npc[1].length; i++){
                if(gp.npc[gp.currentMap][i] != null && 
                        gp.npc[gp.currentMap][i].name.equals(PlayerDummy.npcName)){
                    gp.player.worldx = gp.npc[gp.currentMap][i].worldx;
                    gp.player.worldy = gp.npc[gp.currentMap][i].worldy;
                    gp.npc[gp.currentMap][i] = null;
                    break;
                }
            }
            gp.player.drawing = true;
            sceneNum = NA;
            scenePhase = 0;
            gp.gameState = gp.playState;
            //gp.stopMusic();
            //gp.playMusic(NA);
        }
    }
    public void scene_bossWinter() {
        if (scenePhase == 0) {
            gp.bossBattleOn = true;
            for (int i = 0; i < gp.obj[1].length; i++) {
                if (gp.obj[gp.currentMap][i] == null) {
                    gp.obj[gp.currentMap][i] = new objIronDoor(gp);
                    gp.obj[gp.currentMap][i].worldx = 36 * gp.PlayerTileSize;
                    gp.obj[gp.currentMap][i].worldy = 21 * gp.PlayerTileSize;
                    gp.obj[gp.currentMap][i].temp = true;
                    break;
                }
            }
            for (int i = 0; i < gp.npc[1].length; i++) {
                if (gp.npc[gp.currentMap][i] == null) {
                    gp.npc[gp.currentMap][i] = new PlayerDummy(gp);
                    gp.npc[gp.currentMap][i].worldx = gp.player.worldx;
                    gp.npc[gp.currentMap][i].worldy = gp.player.worldy;
                    gp.npc[gp.currentMap][i].direction = gp.player.direction;
                    break;
                }
            }
            gp.player.drawing = false;
            scenePhase++;
        }
        if (scenePhase == 1) {
            gp.player.worldy -= 2;
            if (gp.player.worldy < gp.PlayerTileSize * 15) {
                scenePhase++;
            }
        }
        if (scenePhase == 2) {
            for (int i = 0; i < gp.monster[1].length; i++) {
                if (gp.monster[gp.currentMap][i] != null &&
                        gp.monster[gp.currentMap][i].name == Boss_Winter.monName) {
                    gp.ui.npc = gp.monster[gp.currentMap][i];
                    scenePhase++;
                    break;
                }
            }
        }
        if (scenePhase == 3) {
            Entity boss = gp.ui.npc;
            if (boss != null && boss.dialogues[boss.dialogue_index] != null) {
                if (!gp.ui.currentdialogue.equals(boss.dialogues[boss.dialogue_index])) {
                    gp.ui.currentdialogue = boss.dialogues[boss.dialogue_index];
                    gp.ui.fullDialogueText = "";
                    gp.ui.currentAnimatedText.setLength(0);
                    gp.ui.charIndex = 0;
                    gp.ui.isDialogueAnimating = true;
                    gp.ui.dialogueFinished = false;
                }
                if (gp.ui.isDialogueAnimating) {
                    gp.ui.textAnimationCounter++;
                    if (gp.ui.textAnimationCounter >= gp.ui.TEXT_SPEED) {
                        gp.ui.textAnimationCounter = 0;
                        if (gp.ui.charIndex < gp.ui.fullDialogueText.length()) {
                            gp.ui.currentAnimatedText.append(gp.ui.fullDialogueText.charAt(gp.ui.charIndex));
                            gp.ui.charIndex++;
                            if (gp.ui.charIndex % 3 == 0) {
                                gp.playSE(10);
                            }
                        } else {
                            gp.ui.isDialogueAnimating = false;
                            gp.ui.dialogueFinished = true;
                        }
                    }
                }
                gp.ui.drawDialogueScreen();
                if (gp.keyH.enterPressed) {
                    gp.keyH.enterPressed = false;
                    if (gp.ui.isDialogueAnimating) {
                        gp.ui.currentAnimatedText = new StringBuilder(gp.ui.fullDialogueText);
                        gp.ui.isDialogueAnimating = false;
                        gp.ui.dialogueFinished = true;
                    } else if (gp.ui.dialogueFinished) {
                        boss.dialogue_index++;
                        gp.ui.fullDialogueText = "";
                        gp.ui.currentAnimatedText.setLength(0);
                        gp.ui.charIndex = 0;
                        gp.ui.isDialogueAnimating = true;
                        gp.ui.dialogueFinished = false;
                    }
                }
            } else {
                if (boss != null) {
                    boss.dialogue_index = 0;
                }
                gp.ui.currentdialogue = null;
                gp.ui.fullDialogueText = "";
                gp.ui.currentAnimatedText.setLength(0);
                gp.ui.charIndex = 0;
                gp.ui.isDialogueAnimating = false;
                gp.ui.dialogueFinished = false;
                scenePhase++;
            }
        }
        if(scenePhase == 4) {
            for(int i = 0; i < gp.npc[1].length; i++){
                if(gp.npc[gp.currentMap][i] != null && 
                        gp.npc[gp.currentMap][i].name.equals(PlayerDummy.npcName)){
                    gp.player.worldx = gp.npc[gp.currentMap][i].worldx;
                    gp.player.worldy = gp.npc[gp.currentMap][i].worldy;
                    gp.npc[gp.currentMap][i] = null;
                    break;
                }
            }
            gp.player.drawing = true;
            sceneNum = NA;
            scenePhase = 0;
            gp.gameState = gp.playState;
            //gp.stopMusic();
            //gp.playMusic(NA);
        }
    }
    public void scene_bossCave() {
        if (scenePhase == 0) {
            gp.bossBattleOn = true;
            for (int i = 0; i < gp.obj[1].length; i++) {
                if (gp.obj[gp.currentMap][i] == null) {
                    gp.obj[gp.currentMap][i] = new objIronDoor(gp);
                    gp.obj[gp.currentMap][i].worldx = 10 * gp.PlayerTileSize;
                    gp.obj[gp.currentMap][i].worldy = 14 * gp.PlayerTileSize;
                    gp.obj[gp.currentMap][i].temp = true;
                    break;
                }
            }
            for (int i = 0; i < gp.npc[1].length; i++) {
                if (gp.npc[gp.currentMap][i] == null) {
                    gp.npc[gp.currentMap][i] = new PlayerDummy(gp);
                    gp.npc[gp.currentMap][i].worldx = gp.player.worldx;
                    gp.npc[gp.currentMap][i].worldy = gp.player.worldy;
                    gp.npc[gp.currentMap][i].direction = gp.player.direction;
                    break;
                }
            }
            gp.player.drawing = false;
            scenePhase++;
        }
        if (scenePhase == 1) {
            gp.player.worldy -= 2;
            if (gp.player.worldy < gp.PlayerTileSize * 3) {
                scenePhase++;
            }
        }
        if (scenePhase == 2) {
            for (int i = 0; i < gp.monster[1].length; i++) {
                if (gp.monster[gp.currentMap][i] != null &&
                        gp.monster[gp.currentMap][i].name == Boss_Cave.monName) {
                    gp.ui.npc = gp.monster[gp.currentMap][i];
                    scenePhase++;
                    break;
                }
            }
        }
        if (scenePhase == 3) {
            Entity boss = gp.ui.npc;
            if (boss != null && boss.dialogues[boss.dialogue_index] != null) {
                if (!gp.ui.currentdialogue.equals(boss.dialogues[boss.dialogue_index])) {
                    gp.ui.currentdialogue = boss.dialogues[boss.dialogue_index];
                    gp.ui.fullDialogueText = "";
                    gp.ui.currentAnimatedText.setLength(0);
                    gp.ui.charIndex = 0;
                    gp.ui.isDialogueAnimating = true;
                    gp.ui.dialogueFinished = false;
                }
                if (gp.ui.isDialogueAnimating) {
                    gp.ui.textAnimationCounter++;
                    if (gp.ui.textAnimationCounter >= gp.ui.TEXT_SPEED) {
                        gp.ui.textAnimationCounter = 0;
                        if (gp.ui.charIndex < gp.ui.fullDialogueText.length()) {
                            gp.ui.currentAnimatedText.append(gp.ui.fullDialogueText.charAt(gp.ui.charIndex));
                            gp.ui.charIndex++;
                            if (gp.ui.charIndex % 3 == 0) {
                                gp.playSE(10);
                            }
                        } else {
                            gp.ui.isDialogueAnimating = false;
                            gp.ui.dialogueFinished = true;
                        }
                    }
                }
                gp.ui.drawDialogueScreen();
                if (gp.keyH.enterPressed) {
                    gp.keyH.enterPressed = false;
                    if (gp.ui.isDialogueAnimating) {
                        gp.ui.currentAnimatedText = new StringBuilder(gp.ui.fullDialogueText);
                        gp.ui.isDialogueAnimating = false;
                        gp.ui.dialogueFinished = true;
                    } else if (gp.ui.dialogueFinished) {
                        boss.dialogue_index++;
                        gp.ui.fullDialogueText = "";
                        gp.ui.currentAnimatedText.setLength(0);
                        gp.ui.charIndex = 0;
                        gp.ui.isDialogueAnimating = true;
                        gp.ui.dialogueFinished = false;
                    }
                }
            } else {
                if (boss != null) {
                    boss.dialogue_index = 0;
                }
                gp.ui.currentdialogue = null;
                gp.ui.fullDialogueText = "";
                gp.ui.currentAnimatedText.setLength(0);
                gp.ui.charIndex = 0;
                gp.ui.isDialogueAnimating = false;
                gp.ui.dialogueFinished = false;
                scenePhase++;
            }
        }
        if(scenePhase == 4) {
            for(int i = 0; i < gp.npc[1].length; i++){
                if(gp.npc[gp.currentMap][i] != null && 
                        gp.npc[gp.currentMap][i].name.equals(PlayerDummy.npcName)){
                    gp.player.worldx = gp.npc[gp.currentMap][i].worldx;
                    gp.player.worldy = gp.npc[gp.currentMap][i].worldy;
                    gp.npc[gp.currentMap][i] = null;
                    break;
                }
            }
            gp.player.drawing = true;
            sceneNum = NA;
            scenePhase = 0;
            gp.gameState = gp.playState;
            //gp.stopMusic();
            //gp.playMusic(NA);
        }
    }
    public void scene_bossCliff() {
        if (scenePhase == 0) {
            gp.bossBattleOn = true;
            for (int i = 0; i < gp.obj[1].length; i++) {
                if (gp.obj[gp.currentMap][i] == null) {
                    gp.obj[gp.currentMap][i] = new objIronDoor(gp);
                    gp.obj[gp.currentMap][i].worldx = 10 * gp.PlayerTileSize;
                    gp.obj[gp.currentMap][i].worldy = 14 * gp.PlayerTileSize;
                    gp.obj[gp.currentMap][i].temp = true;
                    break;
                }
            }
            for (int i = 0; i < gp.npc[1].length; i++) {
                if (gp.npc[gp.currentMap][i] == null) {
                    gp.npc[gp.currentMap][i] = new PlayerDummy(gp);
                    gp.npc[gp.currentMap][i].worldx = gp.player.worldx;
                    gp.npc[gp.currentMap][i].worldy = gp.player.worldy;
                    gp.npc[gp.currentMap][i].direction = gp.player.direction;
                    break;
                }
            }
            gp.player.drawing = false;
            scenePhase++;
        }
        if (scenePhase == 1) {
            gp.player.worldy -= 2;
            if (gp.player.worldy < gp.PlayerTileSize * 8) {
                scenePhase++;
            }
        }
        if (scenePhase == 2) {
            for (int i = 0; i < gp.monster[1].length; i++) {
                if (gp.monster[gp.currentMap][i] != null &&
                        gp.monster[gp.currentMap][i].name == Boss_Cliff.monName) {
                    gp.ui.npc = gp.monster[gp.currentMap][i];
                    scenePhase++;
                    break;
                }
            }
        }
        if (scenePhase == 3) {
            Entity boss = gp.ui.npc;
            if (boss != null && boss.dialogues[boss.dialogue_index] != null) {
                if (!gp.ui.currentdialogue.equals(boss.dialogues[boss.dialogue_index])) {
                    gp.ui.currentdialogue = boss.dialogues[boss.dialogue_index];
                    gp.ui.fullDialogueText = "";
                    gp.ui.currentAnimatedText.setLength(0);
                    gp.ui.charIndex = 0;
                    gp.ui.isDialogueAnimating = true;
                    gp.ui.dialogueFinished = false;
                }
                if (gp.ui.isDialogueAnimating) {
                    gp.ui.textAnimationCounter++;
                    if (gp.ui.textAnimationCounter >= gp.ui.TEXT_SPEED) {
                        gp.ui.textAnimationCounter = 0;
                        if (gp.ui.charIndex < gp.ui.fullDialogueText.length()) {
                            gp.ui.currentAnimatedText.append(gp.ui.fullDialogueText.charAt(gp.ui.charIndex));
                            gp.ui.charIndex++;
                            if (gp.ui.charIndex % 3 == 0) {
                                gp.playSE(10);
                            }
                        } else {
                            gp.ui.isDialogueAnimating = false;
                            gp.ui.dialogueFinished = true;
                        }
                    }
                }
                gp.ui.drawDialogueScreen();
                if (gp.keyH.enterPressed) {
                    gp.keyH.enterPressed = false;
                    if (gp.ui.isDialogueAnimating) {
                        gp.ui.currentAnimatedText = new StringBuilder(gp.ui.fullDialogueText);
                        gp.ui.isDialogueAnimating = false;
                        gp.ui.dialogueFinished = true;
                    } else if (gp.ui.dialogueFinished) {
                        boss.dialogue_index++;
                        gp.ui.fullDialogueText = "";
                        gp.ui.currentAnimatedText.setLength(0);
                        gp.ui.charIndex = 0;
                        gp.ui.isDialogueAnimating = true;
                        gp.ui.dialogueFinished = false;
                    }
                }
            } else {
                if (boss != null) {
                    boss.dialogue_index = 0;
                }
                gp.ui.currentdialogue = null;
                gp.ui.fullDialogueText = "";
                gp.ui.currentAnimatedText.setLength(0);
                gp.ui.charIndex = 0;
                gp.ui.isDialogueAnimating = false;
                gp.ui.dialogueFinished = false;
                scenePhase++;
            }
        }
        if(scenePhase == 4) {
            for(int i = 0; i < gp.npc[1].length; i++){
                if(gp.npc[gp.currentMap][i] != null && 
                        gp.npc[gp.currentMap][i].name.equals(PlayerDummy.npcName)){
                    gp.player.worldx = gp.npc[gp.currentMap][i].worldx;
                    gp.player.worldy = gp.npc[gp.currentMap][i].worldy;
                    gp.npc[gp.currentMap][i] = null;
                    break;
                }
            }
            gp.player.drawing = true;
            sceneNum = NA;
            scenePhase = 0;
            gp.gameState = gp.playState;
            //gp.stopMusic();
            //gp.playMusic(NA);
        }
    }
    public void scene_bossDesert() {
        if (scenePhase == 0) {
            gp.bossBattleOn = true;
            for (int i = 0; i < gp.obj[1].length; i++) {
                if (gp.obj[gp.currentMap][i] == null) {
                    gp.obj[gp.currentMap][i] = new objIronDoor(gp);
                    gp.obj[gp.currentMap][i].worldx = 36 * gp.PlayerTileSize;
                    gp.obj[gp.currentMap][i].worldy = 19 * gp.PlayerTileSize;
                    gp.obj[gp.currentMap][i].temp = true;
                    break;
                }
            }
            for (int i = 0; i < gp.npc[1].length; i++) {
                if (gp.npc[gp.currentMap][i] == null) {
                    gp.npc[gp.currentMap][i] = new PlayerDummy(gp);
                    gp.npc[gp.currentMap][i].worldx = gp.player.worldx;
                    gp.npc[gp.currentMap][i].worldy = gp.player.worldy;
                    gp.npc[gp.currentMap][i].direction = gp.player.direction;
                    break;
                }
            }
            gp.player.drawing = false;
            scenePhase++;
        }
        if (scenePhase == 1) {
            gp.player.worldy -= 2;
            if (gp.player.worldy < gp.PlayerTileSize * 8) {
                scenePhase++;
            }
        }
        if (scenePhase == 2) {
            for (int i = 0; i < gp.monster[1].length; i++) {
                if (gp.monster[gp.currentMap][i] != null &&
                        gp.monster[gp.currentMap][i].name == Boss_Desert.monName) {
                    gp.ui.npc = gp.monster[gp.currentMap][i];
                    scenePhase++;
                    break;
                }
            }
        }
        if (scenePhase == 3) {
            Entity boss = gp.ui.npc;
            if (boss != null && boss.dialogues[boss.dialogue_index] != null) {
                if (!gp.ui.currentdialogue.equals(boss.dialogues[boss.dialogue_index])) {
                    gp.ui.currentdialogue = boss.dialogues[boss.dialogue_index];
                    gp.ui.fullDialogueText = "";
                    gp.ui.currentAnimatedText.setLength(0);
                    gp.ui.charIndex = 0;
                    gp.ui.isDialogueAnimating = true;
                    gp.ui.dialogueFinished = false;
                }
                if (gp.ui.isDialogueAnimating) {
                    gp.ui.textAnimationCounter++;
                    if (gp.ui.textAnimationCounter >= gp.ui.TEXT_SPEED) {
                        gp.ui.textAnimationCounter = 0;
                        if (gp.ui.charIndex < gp.ui.fullDialogueText.length()) {
                            gp.ui.currentAnimatedText.append(gp.ui.fullDialogueText.charAt(gp.ui.charIndex));
                            gp.ui.charIndex++;
                            if (gp.ui.charIndex % 3 == 0) {
                                gp.playSE(10);
                            }
                        } else {
                            gp.ui.isDialogueAnimating = false;
                            gp.ui.dialogueFinished = true;
                        }
                    }
                }
                gp.ui.drawDialogueScreen();
                if (gp.keyH.enterPressed) {
                    gp.keyH.enterPressed = false;
                    if (gp.ui.isDialogueAnimating) {
                        gp.ui.currentAnimatedText = new StringBuilder(gp.ui.fullDialogueText);
                        gp.ui.isDialogueAnimating = false;
                        gp.ui.dialogueFinished = true;
                    } else if (gp.ui.dialogueFinished) {
                        boss.dialogue_index++;
                        gp.ui.fullDialogueText = "";
                        gp.ui.currentAnimatedText.setLength(0);
                        gp.ui.charIndex = 0;
                        gp.ui.isDialogueAnimating = true;
                        gp.ui.dialogueFinished = false;
                    }
                }
            } else {
                if (boss != null) {
                    boss.dialogue_index = 0;
                }
                gp.ui.currentdialogue = null;
                gp.ui.fullDialogueText = "";
                gp.ui.currentAnimatedText.setLength(0);
                gp.ui.charIndex = 0;
                gp.ui.isDialogueAnimating = false;
                gp.ui.dialogueFinished = false;
                scenePhase++;
            }
        }
        if(scenePhase == 4) {
            for(int i = 0; i < gp.npc[1].length; i++){
                if(gp.npc[gp.currentMap][i] != null && 
                        gp.npc[gp.currentMap][i].name.equals(PlayerDummy.npcName)){
                    gp.player.worldx = gp.npc[gp.currentMap][i].worldx;
                    gp.player.worldy = gp.npc[gp.currentMap][i].worldy;
                    gp.npc[gp.currentMap][i] = null;
                    break;
                }
            }
            gp.player.drawing = true;
            sceneNum = NA;
            scenePhase = 0;
            gp.gameState = gp.playState;
            //gp.stopMusic();
            //gp.playMusic(NA);
        }
    }
}
