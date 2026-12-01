package my2dgame;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler implements KeyListener{
    Gamepanel gp;
    public boolean upPressed, downPressed, leftPressed, rightPressed, enterPressed, escapePressed, qPressed;
    public boolean attackPressed, dodgePressed;
    public StringBuilder typedText = new StringBuilder();
    public StringBuilder passtypedText = new StringBuilder();
    public StringBuilder logtypedText = new StringBuilder();
    public StringBuilder logpasstypedText = new StringBuilder();
    public String chosenchar;
    char typecode;
    @Override
    public void keyTyped(KeyEvent e) {
       
    }
    public KeyHandler(Gamepanel gp){
        this.gp = gp;
    }
    public String getTypedText() {
        return typedText.toString();
    }
    public String getpassTypedText() {
        return passtypedText.toString();
    }
    public String getlogTypedText() {
        return logtypedText.toString();
    }
    public String getlogpassTypedText() {
        return logpasstypedText.toString();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        typecode = e.getKeyChar();
        if(gp.gameState == gp.titleState){ 
            titleState(code);
        }
        else if(gp.gameState == gp.characterCreationState){
            createState(code);
        }
        else if(gp.gameState == gp.loadState){
            loadsaveState(code);
        }
        else if(gp.gameState == gp.optionState){
            optionState(code);
        }
        //playstate
        else if(gp.gameState == gp.playState){
            playState(code);
        }     
        //dialogue state
        else if(gp.gameState == gp.pauseState){
            //exitState(code);
        }
        //MODIFIED 5-12-2025(WARREN)
        else if (gp.gameState == gp.dialoguestate || gp.gameState == gp.cutsceneState){
           dialougeState(code);
        }
        // characterstate
        else if (gp.gameState == gp.characterState){
           characterState(code);
        }
        // characterstate
        else if (gp.gameState == gp.tradeState){
           tradeState(code);
        }
        else if(gp.gameState == gp.qnaState){
            qnaState(code);
        }
        else if (gp.gameState == gp.gameOverState){
            gameOverState(code);
        }
        else if (gp.gameState == gp.gameOptionState){
            gameOptionState(code);
        }
         else if(gp.gameState == gp.pitQnAState){
            pitQnAState(code);
        }
        else if(gp.gameState == gp.boulderState){
            boulderState(code);
        }
        else if(gp.gameState == gp.LeaderBoardState){
            LeaderBoardState(code);
        }
        //MODIFIED 5-10-2025(WARREN)
        else if (gp.gameState == gp.qnaPauseState) {
            qnaPauseState(code);
        }
        else if (gp.gameState == gp.craftingState) {
            craftingState(code);
        }
        else if (gp.gameState == gp.chestState) {
            chestState(code);
        }
        else if (gp.gameState == gp.fishingState) {
            fishingStatePressed(code);
        }
        else if (gp.gameState == gp.mineState) {
            mineState(code);
        }
        else if (gp.gameState == gp.blacksmithState) {
            blacksmithState(code);
        }
        else if (gp.gameState == gp.restorationState) {
            restorationState(code);
        }
        else if (gp.gameState == gp.noticeboardState) {
            noticeboardState(code);
        }
        else if (gp.gameState == gp.guildState) {
            guildState(code);
        }
        else if (gp.gameState == gp.ranchShopState) {
            ranchShopState(code);
        }
        else if (gp.gameState == gp.tackleShopState) {
            tackleShopState(code);
        }
        else if (gp.gameState == gp.professionState) {
            professionState(code);
        }
    }
    public void LeaderBoardState(int code){
        if (code == KeyEvent.VK_A) {
            gp.ui.commandNum--;
            if(gp.ui.commandNum < 0){
               gp.ui.commandNum = 2;
            }
        }
        if (code == KeyEvent.VK_D) {
            gp.ui.commandNum++;
            if(gp.ui.commandNum > 2){
               gp.ui.commandNum = 0;
            }
        }
        
        if(code == KeyEvent.VK_ESCAPE){
            gp.gameState = gp.playState;
        }
    }
   //MODIFIED 5-10-2025(WARREN)
    public void boulderState(int code) {
        if (gp.ui.isBoulderAnswerProcessing) {
            return;
        }

        if (code == KeyEvent.VK_C) {
            gp.ui.inventoryOpen = !gp.ui.inventoryOpen;
            gp.playSE(8);
            return;
        }

        if (gp.ui.inventoryOpen) {
            if (code == KeyEvent.VK_ESCAPE) {
                gp.ui.inventoryOpen = false;
                gp.playSE(8);
            } else if (code == KeyEvent.VK_ENTER) {
                gp.player.selectItem();
                gp.ui.inventoryOpen = false;
                gp.playSE(8);
            } else {
                playerInventory(code);
            }
        } else {
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
                gp.ui.selectedAnswerIndex--;
                gp.playSE(8);
                if (gp.ui.selectedAnswerIndex < 0) {
                    gp.ui.selectedAnswerIndex = gp.ui.currentChoices.length - 1;
                }
            } else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
                gp.ui.selectedAnswerIndex++;
                gp.playSE(8);
                if (gp.ui.selectedAnswerIndex >= gp.ui.currentChoices.length) {
                    gp.ui.selectedAnswerIndex = 0;
                }
            } else if (code == KeyEvent.VK_ENTER) {
                gp.ui.checkBoulderQnAAnswer();
            }
        }
    }
    //MODIFIED 5-10-2025(WARREN)
    public void pitQnAState(int code) {
        if (gp.ui.isTransitioning) {
            return;
        }

        if (code == KeyEvent.VK_C) {
            gp.ui.inventoryOpen = !gp.ui.inventoryOpen;
            gp.playSE(8);
            return;
        }

        if (gp.ui.inventoryOpen) {
            if (code == KeyEvent.VK_ESCAPE) {
                gp.ui.inventoryOpen = false;
                gp.playSE(8);
            } else if (code == KeyEvent.VK_ENTER) {
                gp.player.selectItem();
                gp.ui.inventoryOpen = false;
                gp.playSE(8);
            } else {
                playerInventory(code);
            }
        } else {
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
                gp.playSE(8);
                gp.ui.selectedAnswerIndex--;
                if (gp.ui.selectedAnswerIndex < 0) {
                    gp.ui.selectedAnswerIndex = gp.ui.currentChoices.length - 1;
                }
            } else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
                gp.playSE(8);
                gp.ui.selectedAnswerIndex++;
                if (gp.ui.selectedAnswerIndex >= gp.ui.currentChoices.length) {
                    gp.ui.selectedAnswerIndex = 0;
                }
            } else if (code == KeyEvent.VK_ENTER) {
                gp.ui.checkQnAAnswer();
            }
        }
    }
    public void gameOverState(int code){
        if(code == KeyEvent.VK_W){
            gp.ui.commandNum--;
            if(gp.ui.commandNum < 0){
                gp.ui.commandNum = 1;
            }
        }
        if(code == KeyEvent.VK_S){
            gp.ui.commandNum++;
            if(gp.ui.commandNum > 1){
                gp.ui.commandNum = 0;
            }
        }
        if(code == KeyEvent.VK_UP){
            gp.ui.commandNum--;
            if(gp.ui.commandNum < 0){
                gp.ui.commandNum = 1;
            }
        }
        if(code == KeyEvent.VK_DOWN){
            gp.ui.commandNum++;
            if(gp.ui.commandNum > 1){
                gp.ui.commandNum = 0;
            }
        }
        if(code == KeyEvent.VK_ENTER){
            if(gp.ui.commandNum == 0){
                gp.ui.fade = true;       
                gp.ui.fadeIn = false;
                if(gp.ui.fadeIn == false){
                    gp.ui.targetState = 4;
                    gp.ui.needToResetGame = true;
                    gp.ui.timeStart = false; 
                    gp.ui.timingActive = false;
                }
                return;
            }
            if(gp.ui.commandNum == 1){
                gp.ui.fade = true;       
                gp.ui.fadeIn = false;
                gp.ui.targetState = 1;
                gp.resetGame(true);
                return;
            }
        }
    }
    public void tradeState(int code){
        if(code == KeyEvent.VK_ENTER){
            enterPressed = true;
        }
        if(gp.ui.subState == 0){
            if(code == KeyEvent.VK_W){
                gp.playSE(8);
                gp.ui.commandNum--;
                if(gp.ui.commandNum < 0){
                    gp.ui.commandNum = 2;
                }
            }
            if(code == KeyEvent.VK_S){
                gp.playSE(8);
                gp.ui.commandNum++;
                if(gp.ui.commandNum > 2){
                    gp.ui.commandNum = 0;
                }
            }
        }
        if(gp.ui.subState == 1){
            npcInventory(code);
            if(code == KeyEvent.VK_ESCAPE){
                gp.ui.subState = 0;
            }
        }
        if(gp.ui.subState == 2){
            playerInventory(code);
            if(code == KeyEvent.VK_ESCAPE){
                gp.ui.subState = 0;
            }
        }
    }
    public void playerInventory(int code){
        if(code == KeyEvent.VK_W || code == KeyEvent.VK_UP){
            gp.playSE(8);
            if(gp.ui.playerSlotRow != 0){
                gp.ui.playerSlotRow--;
            }
        }
        if(code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT){
            gp.playSE(8);
            if(gp.ui.playerSlotCol != 0){
                gp.ui.playerSlotCol--;
            }
        }
        if(code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN){
            gp.playSE(8);
            if(gp.ui.playerSlotRow != 3){
                gp.ui.playerSlotRow++;
            }
        }
        if(code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT){
            gp.playSE(8);
            if(gp.ui.playerSlotCol != 4){
                gp.ui.playerSlotCol++;
            }
        }
    } 
    public void npcInventory(int code){
        if(code == KeyEvent.VK_W){
            gp.playSE(8);
            if(gp.ui.npcSlotRow != 0){
                gp.ui.npcSlotRow--;
            }
        }
        if(code == KeyEvent.VK_A){
            gp.playSE(8);
            if(gp.ui.npcSlotCol != 0){
                gp.ui.npcSlotCol--;
            }
        }
        if(code == KeyEvent.VK_S){
            gp.playSE(8);
            if(gp.ui.npcSlotRow != 3){
                gp.ui.npcSlotRow++;
            }
        }
        if(code == KeyEvent.VK_D){
            gp.playSE(8);
            if(gp.ui.npcSlotCol != 4){
                gp.ui.npcSlotCol++;
            }
        }
    }  
    //MODIFIED 5-10-2025(WARREN)
    public void qnaState(int code) {
        if (gp.ui.isTransitioning || gp.gameState == gp.qnaPauseState) {
            return;
        }

        if (code == KeyEvent.VK_C) {
            gp.ui.inventoryOpen = !gp.ui.inventoryOpen;
            gp.playSE(8);
            return;
        }

        if (gp.ui.inventoryOpen) {
            if (code == KeyEvent.VK_ESCAPE) {
                gp.ui.inventoryOpen = false;
                gp.playSE(8);
            } else if (code == KeyEvent.VK_ENTER) {
                gp.player.selectItem();
                gp.ui.inventoryOpen = false;
                gp.playSE(8);
            } else {
                playerInventory(code);
            }
        } else {
            if (code == KeyEvent.VK_UP || code == KeyEvent.VK_W) {
                gp.playSE(8);
                gp.ui.selectedAnswerIndex--;
                if (gp.ui.selectedAnswerIndex < 0) {
                    gp.ui.selectedAnswerIndex = gp.ui.currentChoices.length - 1;
                }
            } else if (code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S) {
                gp.playSE(8);
                gp.ui.selectedAnswerIndex++;
                if (gp.ui.selectedAnswerIndex >= gp.ui.currentChoices.length) {
                    gp.ui.selectedAnswerIndex = 0;
                }
            } else if (code == KeyEvent.VK_ENTER) {
                gp.ui.checkQnAAnswer();
            }
        }
    }
    //MODIFIED 5-10-2025(WARREN)
    public void qnaPauseState(int code) {
        if (code == KeyEvent.VK_C) {
            gp.ui.inventoryOpen = !gp.ui.inventoryOpen;
            gp.playSE(8);
            return;
        }

        if (gp.ui.inventoryOpen) {
            if (code == KeyEvent.VK_ESCAPE) {
                gp.ui.inventoryOpen = false;
                gp.playSE(8);
            } else if (code == KeyEvent.VK_ENTER) {
                gp.player.selectItem();
                gp.ui.inventoryOpen = false;
                gp.playSE(8);
            } else {
                playerInventory(code);
            }
        }
    }  
    public void optionState(int code){
        if(code == KeyEvent.VK_ENTER){
           enterPressed = true;
           return;
        }
        if(code == KeyEvent.VK_ESCAPE){
            // Sub-screens step back to the settings list first.
            if(gp.ui.subState != 0){
                gp.ui.subState = 0;
                return;
            }
            gp.ui.fade = true;       
            gp.ui.fadeIn = false;
            gp.ui.targetState = 1;
            return;
        }
        if(gp.ui.subState != 0){
            return;
        }
       if(code == KeyEvent.VK_W){
           gp.playSE(8);
            gp.ui.optionNum--;
                if(gp.ui.optionNum < 0){
                    gp.ui.optionNum = 3;
                }
            }
        if(code == KeyEvent.VK_S){
            gp.playSE(8);
            gp.ui.optionNum++;
            if(gp.ui.optionNum > 3){
                gp.ui.optionNum = 0;
            }
        }
        if(code == KeyEvent.VK_UP){
            gp.playSE(8);
            gp.ui.optionNum--;
                if(gp.ui.optionNum < 0){
                    gp.ui.optionNum = 3;
                }
            } 
        if(code == KeyEvent.VK_DOWN){
            gp.playSE(8);
            gp.ui.optionNum++;
            if(gp.ui.optionNum > 3){
                gp.ui.optionNum = 0;
            }
        }
        if(code == KeyEvent.VK_A){
            gp.playSE(8);
            if(gp.ui.subState == 0){
                if(gp.ui.optionNum == 1 && gp.music.volumeScale > 0){
                    gp.music.volumeScale--;
                    gp.music.checkVolume(); 
                }
                if(gp.ui.optionNum == 2 && gp.se.volumeScale > 0){
                    gp.se.volumeScale--;    
                }
            }
        }
        if(code == KeyEvent.VK_D){
             if(gp.ui.subState == 0){
                if(gp.ui.optionNum == 1 && gp.music.volumeScale < 5){
                    gp.music.volumeScale++;
                    gp.music.checkVolume();
                    //gp.playSE(0);   
                }
                if(gp.ui.optionNum == 2 && gp.se.volumeScale < 5){
                    gp.se.volumeScale++;
                    //gp.playSE(0);      
                }
            }
        }
    }
    public void gameOptionState(int code){
        if(!gp.ui.exit ){
            if(code == KeyEvent.VK_ENTER){
                enterPressed = true;

                if(gp.ui.optionNum == 4){
                    gp.ui.exit = true;
                    gp.ui.exitNum = 0; 
                }
                return;
            }
            if(code == KeyEvent.VK_ESCAPE){
                // Sub-screens step back to the settings list first.
                if(gp.ui.subState != 0){
                    gp.ui.subState = 0;
                    return;
                }
                gp.ui.fade = true;       
                gp.ui.fadeIn = false;
                gp.ui.targetState = 4;
                return;
            }
            if(gp.ui.subState == 0){
            if(code == KeyEvent.VK_W){
                gp.playSE(8);
                gp.ui.optionNum--;
                    if(gp.ui.optionNum < 0){
                        gp.ui.optionNum = 4;
                    }
                }
            if(code == KeyEvent.VK_S){
                gp.playSE(8);
                gp.ui.optionNum++;
                if(gp.ui.optionNum > 4){
                    gp.ui.optionNum = 0;
                }
            }
            if(code == KeyEvent.VK_UP){
                gp.playSE(8);
                gp.ui.optionNum--;
                    if(gp.ui.optionNum < 0){
                        gp.ui.optionNum = 4;
                    }
                } 
            if(code == KeyEvent.VK_DOWN){
                gp.playSE(8);
                gp.ui.optionNum++;
                if(gp.ui.optionNum > 4){
                    gp.ui.optionNum = 0;
                }
            }
            }
            if(code == KeyEvent.VK_A){
                if(gp.ui.subState == 0){
                    if(gp.ui.optionNum == 1 && gp.music.volumeScale > 0){
                        gp.music.volumeScale--;
                        gp.music.checkVolume();
                    }
                    if(gp.ui.optionNum == 2 && gp.se.volumeScale > 0){
                        gp.se.volumeScale--;         
                    }
                }
            }
            if(code == KeyEvent.VK_D){
                 if(gp.ui.subState == 0){
                    if(gp.ui.optionNum == 1 && gp.music.volumeScale < 5){
                        gp.music.volumeScale++;
                        gp.music.checkVolume();
                    }
                    if(gp.ui.optionNum == 2 && gp.se.volumeScale < 5){
                        gp.se.volumeScale++;

                    }
                }
            }
        }
       
        if(gp.ui.exit){
            if((code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) && gp.ui.exitNum > 0){
                gp.playSE(8);
                gp.ui.exitNum--;
            }
            if((code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) && gp.ui.exitNum < 1){
                gp.playSE(8);
                gp.ui.exitNum++;
            }
            if(code == KeyEvent.VK_ENTER){
                switch (gp.ui.exitNum){
                    case 0:
                        gp.music.fadeOutAndStop(100);
                        gp.ehandler.switchMap0();
                        gp.ui.fade = true;       
                        gp.ui.fadeIn = false;      
                        gp.ui.targetState = 1;
                        gp.ui.exit = false;
                        break;
                    case 1:
                        gp.gameState = gp.playState;
                        gp.ui.exit = false;
                        break;
                }
                return;
            }
        }
    
    }
    public void playState(int code){
        
        if(!gp.ui.exit){
            // While the Field Journal / Quest log is open, A/D switch tabs and W/S walk lists.
            if (gp.ui.showQuestLog) {
                if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) {
                    gp.ui.journalTab = (gp.ui.journalTab + 3) % 4;
                    gp.playSE(Sounclass.Sounds.SFX_SELECT);
                    return;
                }
                if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) {
                    gp.ui.journalTab = (gp.ui.journalTab + 1) % 4;
                    gp.playSE(Sounclass.Sounds.SFX_SELECT);
                    return;
                }
                int questCount = gp.player.activeQuests.size();
                if (gp.ui.journalTab == 0 && questCount > 0 && (code == KeyEvent.VK_W || code == KeyEvent.VK_UP)) {
                    gp.ui.questSlotRow = (gp.ui.questSlotRow - 1 + questCount) % questCount;
                    gp.playSE(8);
                    return;
                }
                if (gp.ui.journalTab == 0 && questCount > 0 && (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN)) {
                    gp.ui.questSlotRow = (gp.ui.questSlotRow + 1) % questCount;
                    gp.playSE(8);
                    return;
                }
                if (code == KeyEvent.VK_P && gp.professions != null && gp.professions.hasPendingChoice(gp.player)) {
                    gp.ui.openProfessionPicker();
                    return;
                }
            }
            if (code >= KeyEvent.VK_1 && code <= KeyEvent.VK_9) {
                gp.player.selectHotbarSlot(code - KeyEvent.VK_1);
                gp.playSE(8);
            }
            if (code == KeyEvent.VK_OPEN_BRACKET) {
                gp.player.cycleHotbar(-1);
                gp.playSE(8);
            }
            if (code == KeyEvent.VK_CLOSE_BRACKET) {
                gp.player.cycleHotbar(1);
                gp.playSE(8);
            }
            if (code == KeyEvent.VK_F) {
                gp.player.craftFieldSnack();
            }
            if (code == KeyEvent.VK_G) {
                gp.player.craftTravelRation();
            }
            if (code == KeyEvent.VK_R) {
                entity.Entity active = gp.player.getActiveHotbarItem();
                boolean holdingFighterBlade = gp.fighterCombat != null && gp.fighterCombat.isFighterActive()
                        && (active == null || active.type == active.type_sword);
                boolean holdingRangerBow = gp.rangerCombat != null && gp.rangerCombat.isRangerActive()
                        && (active == null || active.type == active.type_sword);
                boolean holdingScholarWand = gp.scholarCombat != null && gp.scholarCombat.isScholarActive()
                        && (active == null || active.type == active.type_sword);
                boolean holdingWandererBlades = gp.wandererCombat != null && gp.wandererCombat.isWandererActive()
                        && (active == null || active.type == active.type_sword);
                if (holdingFighterBlade) {
                    gp.fighterCombat.triggerSkill(combat.FighterCombatSystem.ActiveSkill.BATTLE_CRY, false);
                } else if (holdingRangerBow) {
                    gp.rangerCombat.triggerSkill(combat.RangerCombatSystem.ActiveSkill.EAGLE_EYE, false);
                } else if (holdingScholarWand) {
                    gp.scholarCombat.triggerSkill(combat.ScholarCombatSystem.ActiveSkill.ASTRAL_CONVERGENCE, false);
                } else if (holdingWandererBlades) {
                    gp.wandererCombat.triggerSkill(combat.WandererCombatSystem.ActiveSkill.ECLIPSE_ASSAULT, false);
                } else {
                    gp.player.startAttack(true); // Charged AoE tool swing for upgraded Hoe / Watering Can
                }
            }
            if (code == KeyEvent.VK_H) {
                if (gp.rangerCombat != null && gp.rangerCombat.isRangerActive()) {
                    gp.rangerCombat.setAimHeld(true, false);
                } else if (gp.scholarCombat != null && gp.scholarCombat.isScholarActive()) {
                    gp.scholarCombat.setBarrierHeld(true);
                } else if (gp.wandererCombat != null && gp.wandererCombat.isWandererActive()) {
                    gp.wandererCombat.setVeilHeld(true);
                } else if (gp.fighterCombat != null) {
                    gp.fighterCombat.setGuardHeld(true);
                }
            }
            if (code == KeyEvent.VK_U) {
                if (gp.rangerCombat != null && gp.rangerCombat.isRangerActive()) {
                    gp.rangerCombat.triggerSkill(combat.RangerCombatSystem.ActiveSkill.VAULT_SHOT, false);
                } else if (gp.scholarCombat != null && gp.scholarCombat.isScholarActive()) {
                    gp.scholarCombat.triggerSkill(combat.ScholarCombatSystem.ActiveSkill.ARCANE_BLINK, false);
                } else if (gp.wandererCombat != null && gp.wandererCombat.isWandererActive()) {
                    gp.wandererCombat.triggerSkill(combat.WandererCombatSystem.ActiveSkill.SHADOWSTEP, false);
                } else if (gp.fighterCombat != null) {
                    gp.fighterCombat.triggerSkill(combat.FighterCombatSystem.ActiveSkill.DASH_CLEAVE, false);
                }
            }
            if (code == KeyEvent.VK_I) {
                if (gp.rangerCombat != null && gp.rangerCombat.isRangerActive()) {
                    gp.rangerCombat.triggerSkill(combat.RangerCombatSystem.ActiveSkill.PIERCING_GALE, false);
                } else if (gp.scholarCombat != null && gp.scholarCombat.isScholarActive()) {
                    gp.scholarCombat.triggerSkill(combat.ScholarCombatSystem.ActiveSkill.FROST_NOVA, false);
                } else if (gp.wandererCombat != null && gp.wandererCombat.isWandererActive()) {
                    gp.wandererCombat.triggerSkill(combat.WandererCombatSystem.ActiveSkill.FAN_OF_KNIVES, false);
                } else if (gp.fighterCombat != null) {
                    gp.fighterCombat.triggerSkill(combat.FighterCombatSystem.ActiveSkill.CRESCENT_WAVE, false);
                }
            }
            if (code == KeyEvent.VK_O) {
                if (gp.rangerCombat != null && gp.rangerCombat.isRangerActive()) {
                    gp.rangerCombat.triggerSkill(combat.RangerCombatSystem.ActiveSkill.BRIAR_SNARE, false);
                } else if (gp.scholarCombat != null && gp.scholarCombat.isScholarActive()) {
                    gp.scholarCombat.triggerSkill(combat.ScholarCombatSystem.ActiveSkill.EMBER_METEOR, false);
                } else if (gp.wandererCombat != null && gp.wandererCombat.isWandererActive()) {
                    gp.wandererCombat.triggerSkill(combat.WandererCombatSystem.ActiveSkill.SMOKE_BOMB, false);
                } else if (gp.fighterCombat != null) {
                    gp.fighterCombat.triggerSkill(combat.FighterCombatSystem.ActiveSkill.WHIRLWIND, false);
                }
            }
            if (code == KeyEvent.VK_P) {
                if (gp.rangerCombat != null && gp.rangerCombat.isRangerActive()) {
                    gp.rangerCombat.triggerSkill(combat.RangerCombatSystem.ActiveSkill.ARROW_RAIN, false);
                } else if (gp.scholarCombat != null && gp.scholarCombat.isScholarActive()) {
                    gp.scholarCombat.triggerSkill(combat.ScholarCombatSystem.ActiveSkill.CHAIN_LIGHTNING, false);
                } else if (gp.wandererCombat != null && gp.wandererCombat.isWandererActive()) {
                    gp.wandererCombat.triggerSkill(combat.WandererCombatSystem.ActiveSkill.PHANTOM_RUSH, false);
                } else if (gp.fighterCombat != null) {
                    gp.fighterCombat.triggerSkill(combat.FighterCombatSystem.ActiveSkill.EARTHSHATTER, false);
                }
            }
            if (code == KeyEvent.VK_Y) {
                if (gp.rangerCombat != null && gp.rangerCombat.isRangerActive()) {
                    gp.rangerCombat.triggerSkill(combat.RangerCombatSystem.ActiveSkill.EAGLE_EYE, false);
                } else if (gp.scholarCombat != null && gp.scholarCombat.isScholarActive()) {
                    gp.scholarCombat.triggerSkill(combat.ScholarCombatSystem.ActiveSkill.ASTRAL_CONVERGENCE, false);
                } else if (gp.wandererCombat != null && gp.wandererCombat.isWandererActive()) {
                    gp.wandererCombat.triggerSkill(combat.WandererCombatSystem.ActiveSkill.ECLIPSE_ASSAULT, false);
                } else if (gp.fighterCombat != null) {
                    gp.fighterCombat.triggerSkill(combat.FighterCombatSystem.ActiveSkill.BATTLE_CRY, false);
                }
            }
            if(code == KeyEvent.VK_W){
                upPressed = true;
            }
            if(code == KeyEvent.VK_S){
                downPressed = true;
            }
            if(code == KeyEvent.VK_A){
                leftPressed = true;
            }
            if(code == KeyEvent.VK_D){
                rightPressed = true;
            }
            if(code == KeyEvent.VK_UP){
                upPressed = true;
            }
            if(code == KeyEvent.VK_DOWN){
                downPressed = true;
            }
            if(code == KeyEvent.VK_LEFT){
                leftPressed = true;
            }
            if(code == KeyEvent.VK_RIGHT){
                rightPressed = true;    
            }
            if(code == KeyEvent.VK_C){
                gp.gameState = gp.characterState;
            }
            if(code == KeyEvent.VK_B){
                gp.ui.openCraftingMenu(0);
                gp.playSE(8);
            }
            if(code == KeyEvent.VK_ENTER || code == KeyEvent.VK_E){
               enterPressed = true;
            }
            if(code == KeyEvent.VK_SPACE || code == KeyEvent.VK_J){
               entity.Entity active = gp.player.getActiveHotbarItem();
               if (active != null && active.type == active.type_fishingRod && gp.fishing != null) {
                   gp.fishing.beginCharge();
               } else {
                   attackPressed = true;
               }
            }
            if(code == KeyEvent.VK_SHIFT || code == KeyEvent.VK_K){
               dodgePressed = true;
            }
            if (code == KeyEvent.VK_Q) {
                gp.ui.toggleQuestLog();
            }
        }
        
        if(code == KeyEvent.VK_ESCAPE){
            gp.gameState = gp.gameOptionState;
        }
        if(code == KeyEvent.VK_Z){
            gp.startZoom(gp.PlayerTileSize + 16);// Zoom in by 16px
            System.out.println("Zooming In: Current Size = " + gp.PlayerTileSize); 
        }
        if(code == KeyEvent.VK_X){
            gp.startZoom(gp.PlayerTileSize - 16); // Zoom out by 16px
            System.out.println("Zooming out: Current Size = " + gp.PlayerTileSize);
        }
        if (code == KeyEvent.VK_Q) {
            qPressed = true;
        }
        if (code == KeyEvent.VK_L) {
            gp.ui.showLeaderBoards = true;
            gp.gameState = gp.LeaderBoardState;
        }
       
    }
    public void dialougeState(int code) {
        if (gp.ui.questAcceptanceOpen) {
            if (code == KeyEvent.VK_A) {
                gp.ui.commandNum = 0; // Accept
                leftPressed = true;
            }
            if (code == KeyEvent.VK_D) {
                gp.ui.commandNum = 1; // Decline
                rightPressed = true;
            }
            if (code == KeyEvent.VK_ENTER) {
                enterPressed = true;
                gp.ui.handleQuestAcceptanceInput();
            }
        } else {
            if (code == KeyEvent.VK_ENTER) {
                enterPressed = true;
                gp.ui.handleDialogueEnter();
            }
        }
    }

    public void characterState(int code){
        if(code == KeyEvent.VK_C || code == KeyEvent.VK_ESCAPE){
            gp.ui.inventorySwapSlot = -1;
            gp.gameState = gp.playState;
            return;
        }
        int curIdx = gp.ui.getItemIndexonSlot(gp.ui.playerSlotCol, gp.ui.playerSlotRow);
        if (code >= KeyEvent.VK_1 && code <= KeyEvent.VK_9) {
            int targetSlot = code - KeyEvent.VK_1;
            if (gp.player.assignInventoryItemToHotbar(curIdx, targetSlot)) {
                gp.ui.inventorySwapSlot = -1;
                gp.playSE(8);
            }
            return;
        }
        if (code == KeyEvent.VK_SPACE || code == KeyEvent.VK_M) {
            if (gp.ui.inventorySwapSlot < 0) {
                if (curIdx < gp.player.inventory.size()) {
                    gp.ui.inventorySwapSlot = curIdx;
                    gp.playSE(8);
                }
            } else {
                if (curIdx < gp.player.inventory.size() && curIdx != gp.ui.inventorySwapSlot) {
                    gp.player.swapInventorySlots(gp.ui.inventorySwapSlot, curIdx);
                }
                gp.ui.inventorySwapSlot = -1;
                gp.playSE(8);
            }
            return;
        }
       
        if (code == KeyEvent.VK_R) {
            gp.player.swapRingSlots();
            return;
        }
       
        if(code == KeyEvent.VK_ENTER){
            gp.ui.inventorySwapSlot = -1;
            gp.player.selectItem();
        }
        
        playerInventory(code);
    }

    public void craftingState(int code) {
        if (code == KeyEvent.VK_B || code == KeyEvent.VK_ESCAPE) {
            gp.gameState = gp.playState;
            gp.playSE(8);
            return;
        }
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_D
                || code == KeyEvent.VK_LEFT || code == KeyEvent.VK_RIGHT
                || code == KeyEvent.VK_TAB) {
            gp.ui.craftingTab = (gp.ui.craftingTab == 0) ? 1 : 0;
            gp.ui.craftingCursor = 0;
            gp.playSE(8);
            return;
        }
        java.util.List<crafting.CraftingRecipe> list = gp.crafting.getRecipesForTab(gp.ui.craftingTab);
        if (list.isEmpty()) return;
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
            gp.ui.craftingCursor = (gp.ui.craftingCursor - 1 + list.size()) % list.size();
            gp.playSE(8);
        } else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
            gp.ui.craftingCursor = (gp.ui.craftingCursor + 1) % list.size();
            gp.playSE(8);
        } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
            int idx = Math.max(0, Math.min(list.size() - 1, gp.ui.craftingCursor));
            gp.crafting.craft(gp.player, list.get(idx));
        }
    }

    public void chestState(int code) {
        if (code == KeyEvent.VK_ESCAPE || code == KeyEvent.VK_B || code == KeyEvent.VK_C) {
            gp.ui.activeChest = null;
            gp.gameState = gp.playState;
            gp.playSE(8);
            return;
        }
        if (gp.ui.activeChest == null) {
            gp.gameState = gp.playState;
            return;
        }
        if (code == KeyEvent.VK_TAB) {
            gp.ui.chestFocusPanel = (gp.ui.chestFocusPanel == 0) ? 1 : 0;
            gp.playSE(8);
            return;
        }
        if (gp.ui.chestFocusPanel == 0) {
            // Chest grid: 6 cols x 4 rows = 24 slots
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
                gp.ui.chestSlotRow = Math.max(0, gp.ui.chestSlotRow - 1);
                gp.playSE(8);
            } else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
                gp.ui.chestSlotRow = Math.min(3, gp.ui.chestSlotRow + 1);
                gp.playSE(8);
            } else if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) {
                gp.ui.chestSlotCol = Math.max(0, gp.ui.chestSlotCol - 1);
                gp.playSE(8);
            } else if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) {
                if (gp.ui.chestSlotCol < 5) {
                    gp.ui.chestSlotCol++;
                } else {
                    gp.ui.chestFocusPanel = 1;
                    gp.ui.playerSlotCol = 0;
                }
                gp.playSE(8);
            } else if (code == KeyEvent.VK_ENTER) {
                int idx = gp.ui.chestSlotRow * 6 + gp.ui.chestSlotCol;
                gp.ui.activeChest.withdrawToPlayer(gp.player, idx);
            }
        } else {
            // Backpack grid: 5 cols x 4 rows = 20 slots
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
                gp.ui.playerSlotRow = Math.max(0, gp.ui.playerSlotRow - 1);
                gp.playSE(8);
            } else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
                gp.ui.playerSlotRow = Math.min(3, gp.ui.playerSlotRow + 1);
                gp.playSE(8);
            } else if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) {
                if (gp.ui.playerSlotCol > 0) {
                    gp.ui.playerSlotCol--;
                } else {
                    gp.ui.chestFocusPanel = 0;
                    gp.ui.chestSlotCol = 5;
                }
                gp.playSE(8);
            } else if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) {
                gp.ui.playerSlotCol = Math.min(4, gp.ui.playerSlotCol + 1);
                gp.playSE(8);
            } else if (code == KeyEvent.VK_ENTER) {
                int idx = gp.ui.playerSlotRow * 5 + gp.ui.playerSlotCol;
                gp.ui.activeChest.depositFromPlayer(gp.player, idx);
            }
        }
    }

    public void fishingStatePressed(int code) {
        if (gp.fishing == null) return;
        if (code == KeyEvent.VK_ESCAPE) {
            gp.fishing.cancel();
            gp.playSE(8);
            return;
        }
        if (code == KeyEvent.VK_SPACE || code == KeyEvent.VK_J) {
            gp.fishing.onActionPressed();
        } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_E) {
            if (gp.fishing.phase == fishing.FishingSystem.Phase.CHARGING) {
                gp.fishing.releaseCast();
            } else {
                gp.fishing.onActionPressed();
            }
        }
    }

    public void fishingStateReleased(int code) {
        if (gp.fishing == null) return;
        if (code == KeyEvent.VK_SPACE || code == KeyEvent.VK_J) {
            gp.fishing.onActionReleased();
        }
    }

    public void mineState(int code) {
        if (gp.mine == null) return;
        if (gp.mine.elevatorMenuOpen) {
            java.util.List<Integer> stops = gp.mine.getUnlockedElevatorFloors();
            if (code == KeyEvent.VK_ESCAPE) {
                if (gp.mine.currentFloor == null) {
                    gp.mine.exitMine();
                } else {
                    gp.mine.elevatorMenuOpen = false;
                }
                gp.playSE(8);
                return;
            }
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
                gp.mine.elevatorCursor = (gp.mine.elevatorCursor - 1 + stops.size()) % stops.size();
                gp.playSE(8);
            } else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
                gp.mine.elevatorCursor = (gp.mine.elevatorCursor + 1) % stops.size();
                gp.playSE(8);
            } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
                int floor = stops.get(Math.max(0, Math.min(stops.size() - 1, gp.mine.elevatorCursor)));
                gp.mine.enterFloor(floor);
                gp.playSE(8);
            }
            return;
        }

        if (code == KeyEvent.VK_ESCAPE) {
            gp.mine.exitMine();
            gp.playSE(8);
            return;
        }
        if (code == KeyEvent.VK_TAB) {
            gp.mine.elevatorMenuOpen = true;
            gp.mine.elevatorCursor = 0;
            gp.playSE(8);
            return;
        }
        if (code >= KeyEvent.VK_1 && code <= KeyEvent.VK_9) {
            gp.player.selectHotbarSlot(code - KeyEvent.VK_1);
            gp.playSE(8);
        }
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) upPressed = true;
        if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) downPressed = true;
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) leftPressed = true;
        if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) rightPressed = true;
        if (code == KeyEvent.VK_SPACE || code == KeyEvent.VK_J) {
            gp.mine.triggerAction();
        }
        if (code == KeyEvent.VK_SHIFT || code == KeyEvent.VK_K) {
            gp.mine.startMineDodge();
        }
        if (code == KeyEvent.VK_H) {
            if (gp.rangerCombat != null && gp.rangerCombat.isRangerActive()) {
                gp.rangerCombat.setAimHeld(true, true);
            } else if (gp.scholarCombat != null && gp.scholarCombat.isScholarActive()) {
                gp.scholarCombat.setBarrierHeld(true);
            } else if (gp.wandererCombat != null && gp.wandererCombat.isWandererActive()) {
                gp.wandererCombat.setVeilHeld(true);
            } else if (gp.fighterCombat != null) {
                gp.fighterCombat.setGuardHeld(true);
            }
        }
        if (code == KeyEvent.VK_U) {
            if (gp.rangerCombat != null && gp.rangerCombat.isRangerActive()) {
                gp.rangerCombat.triggerSkill(combat.RangerCombatSystem.ActiveSkill.VAULT_SHOT, true);
            } else if (gp.scholarCombat != null && gp.scholarCombat.isScholarActive()) {
                gp.scholarCombat.triggerSkill(combat.ScholarCombatSystem.ActiveSkill.ARCANE_BLINK, true);
            } else if (gp.wandererCombat != null && gp.wandererCombat.isWandererActive()) {
                gp.wandererCombat.triggerSkill(combat.WandererCombatSystem.ActiveSkill.SHADOWSTEP, true);
            } else if (gp.fighterCombat != null) {
                gp.fighterCombat.triggerSkill(combat.FighterCombatSystem.ActiveSkill.DASH_CLEAVE, true);
            }
        }
        if (code == KeyEvent.VK_I) {
            if (gp.rangerCombat != null && gp.rangerCombat.isRangerActive()) {
                gp.rangerCombat.triggerSkill(combat.RangerCombatSystem.ActiveSkill.PIERCING_GALE, true);
            } else if (gp.scholarCombat != null && gp.scholarCombat.isScholarActive()) {
                gp.scholarCombat.triggerSkill(combat.ScholarCombatSystem.ActiveSkill.FROST_NOVA, true);
            } else if (gp.wandererCombat != null && gp.wandererCombat.isWandererActive()) {
                gp.wandererCombat.triggerSkill(combat.WandererCombatSystem.ActiveSkill.FAN_OF_KNIVES, true);
            } else if (gp.fighterCombat != null) {
                gp.fighterCombat.triggerSkill(combat.FighterCombatSystem.ActiveSkill.CRESCENT_WAVE, true);
            }
        }
        if (code == KeyEvent.VK_O) {
            if (gp.rangerCombat != null && gp.rangerCombat.isRangerActive()) {
                gp.rangerCombat.triggerSkill(combat.RangerCombatSystem.ActiveSkill.BRIAR_SNARE, true);
            } else if (gp.scholarCombat != null && gp.scholarCombat.isScholarActive()) {
                gp.scholarCombat.triggerSkill(combat.ScholarCombatSystem.ActiveSkill.EMBER_METEOR, true);
            } else if (gp.wandererCombat != null && gp.wandererCombat.isWandererActive()) {
                gp.wandererCombat.triggerSkill(combat.WandererCombatSystem.ActiveSkill.SMOKE_BOMB, true);
            } else if (gp.fighterCombat != null) {
                gp.fighterCombat.triggerSkill(combat.FighterCombatSystem.ActiveSkill.WHIRLWIND, true);
            }
        }
        if (code == KeyEvent.VK_P) {
            if (gp.rangerCombat != null && gp.rangerCombat.isRangerActive()) {
                gp.rangerCombat.triggerSkill(combat.RangerCombatSystem.ActiveSkill.ARROW_RAIN, true);
            } else if (gp.scholarCombat != null && gp.scholarCombat.isScholarActive()) {
                gp.scholarCombat.triggerSkill(combat.ScholarCombatSystem.ActiveSkill.CHAIN_LIGHTNING, true);
            } else if (gp.wandererCombat != null && gp.wandererCombat.isWandererActive()) {
                gp.wandererCombat.triggerSkill(combat.WandererCombatSystem.ActiveSkill.PHANTOM_RUSH, true);
            } else if (gp.fighterCombat != null) {
                gp.fighterCombat.triggerSkill(combat.FighterCombatSystem.ActiveSkill.EARTHSHATTER, true);
            }
        }
        if (code == KeyEvent.VK_Y || code == KeyEvent.VK_R) {
            if (gp.rangerCombat != null && gp.rangerCombat.isRangerActive()) {
                gp.rangerCombat.triggerSkill(combat.RangerCombatSystem.ActiveSkill.EAGLE_EYE, true);
            } else if (gp.scholarCombat != null && gp.scholarCombat.isScholarActive()) {
                gp.scholarCombat.triggerSkill(combat.ScholarCombatSystem.ActiveSkill.ASTRAL_CONVERGENCE, true);
            } else if (gp.wandererCombat != null && gp.wandererCombat.isWandererActive()) {
                gp.wandererCombat.triggerSkill(combat.WandererCombatSystem.ActiveSkill.ECLIPSE_ASSAULT, true);
            } else if (gp.fighterCombat != null) {
                gp.fighterCombat.triggerSkill(combat.FighterCombatSystem.ActiveSkill.BATTLE_CRY, true);
            }
        }
        if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_E) {
            gp.mine.interact();
        }
    }

    public void blacksmithState(int code) {
        if (code == KeyEvent.VK_ESCAPE) {
            gp.gameState = gp.playState;
            gp.playSE(8);
            return;
        }
        if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_TAB) {
            gp.ui.blacksmithTab = (gp.ui.blacksmithTab + 1) % 3;
            gp.ui.blacksmithCursor = 0;
            gp.playSE(8);
            return;
        }
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) {
            gp.ui.blacksmithTab = (gp.ui.blacksmithTab + 2) % 3;
            gp.ui.blacksmithCursor = 0;
            gp.playSE(8);
            return;
        }
        if (gp.ui.blacksmithTab == 0) {
            java.util.List<mining.BlacksmithSystem.UpgradeOffer> offers = gp.blacksmith.getAvailableUpgrades(gp.player);
            if (offers.isEmpty()) return;
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
                gp.ui.blacksmithCursor = (gp.ui.blacksmithCursor - 1 + offers.size()) % offers.size();
                gp.playSE(8);
            } else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
                gp.ui.blacksmithCursor = (gp.ui.blacksmithCursor + 1) % offers.size();
                gp.playSE(8);
            } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
                int idx = Math.max(0, Math.min(offers.size() - 1, gp.ui.blacksmithCursor));
                gp.blacksmith.performUpgrade(gp.player, offers.get(idx));
            }
        } else if (gp.ui.blacksmithTab == 1) {
            if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
                gp.blacksmith.crackGeode(gp.player);
            }
        } else {
            java.util.List<mining.BlacksmithSystem.HeroGearOffer> gearOffers = gp.blacksmith.getAvailableHeroGearOffers(gp.player);
            if (gearOffers.isEmpty()) return;
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
                gp.ui.blacksmithCursor = (gp.ui.blacksmithCursor - 1 + gearOffers.size()) % gearOffers.size();
                gp.playSE(8);
            } else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
                gp.ui.blacksmithCursor = (gp.ui.blacksmithCursor + 1) % gearOffers.size();
                gp.playSE(8);
            } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
                int idx = Math.max(0, Math.min(gearOffers.size() - 1, gp.ui.blacksmithCursor));
                gp.blacksmith.forgeHeroGear(gp.player, gearOffers.get(idx));
            }
        }
    }

    public void restorationState(int code) {
        if (code == KeyEvent.VK_ESCAPE) {
            gp.gameState = gp.playState;
            gp.playSE(8);
            return;
        }
        java.util.List<restoration.RestorationWing> wings = gp.restoration.getWings();
        if (wings.isEmpty()) return;
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) {
            gp.ui.restorationWingIdx = (gp.ui.restorationWingIdx - 1 + wings.size()) % wings.size();
            gp.ui.restorationSlotCursor = 0;
            gp.playSE(8);
        } else if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) {
            gp.ui.restorationWingIdx = (gp.ui.restorationWingIdx + 1) % wings.size();
            gp.ui.restorationSlotCursor = 0;
            gp.playSE(8);
        } else {
            restoration.RestorationWing wing = wings.get(Math.max(0, Math.min(wings.size() - 1, gp.ui.restorationWingIdx)));
            int slots = wing.slots.size();
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
                gp.ui.restorationSlotCursor = (gp.ui.restorationSlotCursor - 1 + slots) % slots;
                gp.playSE(8);
            } else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
                gp.ui.restorationSlotCursor = (gp.ui.restorationSlotCursor + 1) % slots;
                gp.playSE(8);
            } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
                gp.restoration.donateSlot(gp.player, wing, gp.ui.restorationSlotCursor);
            } else if (code >= KeyEvent.VK_1 && code <= KeyEvent.VK_4 && gp.restoration.isMinecartsRepaired()) {
                gp.restoration.minecartFastTravel(gp.player, code - KeyEvent.VK_1);
            } else if (code == KeyEvent.VK_P && gp.restoration.isBoulderCleared()) {
                gp.restoration.panForOre(gp.player);
            }
        }
    }

    public void noticeboardState(int code) {
        if (gp.noticeboard.activeQuiz != null && gp.noticeboard.activeQuestion != null) {
            if (code == KeyEvent.VK_ESCAPE) {
                gp.noticeboard.activeQuiz = null;
                gp.noticeboard.activeQuestion = null;
                gp.playSE(8);
                return;
            }
            int choices = gp.noticeboard.activeQuestion.choices.length;
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
                gp.noticeboard.quizChoiceCursor = (gp.noticeboard.quizChoiceCursor - 1 + choices) % choices;
                gp.playSE(8);
            } else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
                gp.noticeboard.quizChoiceCursor = (gp.noticeboard.quizChoiceCursor + 1) % choices;
                gp.playSE(8);
            } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
                gp.noticeboard.submitQuizAnswer(gp.player, gp.noticeboard.quizChoiceCursor);
            }
            return;
        }
        if (code == KeyEvent.VK_ESCAPE) {
            gp.gameState = gp.playState;
            gp.playSE(8);
            return;
        }
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_D
                || code == KeyEvent.VK_LEFT || code == KeyEvent.VK_RIGHT
                || code == KeyEvent.VK_TAB) {
            gp.ui.noticeboardTab = (gp.ui.noticeboardTab == 0) ? 1 : 0;
            gp.ui.noticeboardCursor = 0;
            gp.playSE(8);
            return;
        }
        int count = gp.ui.noticeboardTab == 0
                ? gp.noticeboard.getOrders().size()
                : gp.noticeboard.getQuizzes().size();
        if (count == 0) return;
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
            gp.ui.noticeboardCursor = (gp.ui.noticeboardCursor - 1 + count) % count;
            gp.playSE(8);
        } else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
            gp.ui.noticeboardCursor = (gp.ui.noticeboardCursor + 1) % count;
            gp.playSE(8);
        } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
            int idx = Math.max(0, Math.min(count - 1, gp.ui.noticeboardCursor));
            if (gp.ui.noticeboardTab == 0) {
                gp.noticeboard.completeOrder(gp.player, gp.noticeboard.getOrders().get(idx));
            } else {
                gp.noticeboard.startQuiz(gp.noticeboard.getQuizzes().get(idx));
            }
        }
    }

    public void guildState(int code) {
        if (code == KeyEvent.VK_ESCAPE) {
            gp.gameState = gp.playState;
            gp.playSE(Sounclass.Sounds.SFX_SELECT);
            return;
        }
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_D
                || code == KeyEvent.VK_LEFT || code == KeyEvent.VK_RIGHT
                || code == KeyEvent.VK_TAB) {
            gp.ui.guildTab = (gp.ui.guildTab == 0) ? 1 : 0;
            gp.ui.guildCursor = 0;
            gp.playSE(Sounclass.Sounds.SFX_SELECT);
            return;
        }
        int count = gp.ui.guildTab == 0
                ? gp.guild.getGoals().size()
                : gp.guild.getShopOffers().size();
        if (count == 0) return;
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
            gp.ui.guildCursor = (gp.ui.guildCursor - 1 + count) % count;
            gp.playSE(Sounclass.Sounds.SFX_SELECT);
        } else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
            gp.ui.guildCursor = (gp.ui.guildCursor + 1) % count;
            gp.playSE(Sounclass.Sounds.SFX_SELECT);
        } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
            int idx = Math.max(0, Math.min(count - 1, gp.ui.guildCursor));
            if (gp.ui.guildTab == 0) {
                gp.guild.claimGoalReward(gp.player, gp.guild.getGoals().get(idx));
            } else {
                gp.guild.buyShopOffer(gp.player, gp.guild.getShopOffers().get(idx));
            }
        }
    }

    public void ranchShopState(int code) {
        if (code == KeyEvent.VK_ESCAPE) {
            gp.gameState = gp.playState;
            gp.playSE(Sounclass.Sounds.SFX_SELECT);
            return;
        }
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_D
                || code == KeyEvent.VK_LEFT || code == KeyEvent.VK_RIGHT
                || code == KeyEvent.VK_TAB) {
            gp.ui.ranchShopTab = (gp.ui.ranchShopTab == 0) ? 1 : 0;
            gp.ui.ranchShopCursor = 0;
            gp.playSE(Sounclass.Sounds.SFX_SELECT);
            return;
        }
        int count = gp.ui.getRanchShopOfferCount(gp.ui.ranchShopTab);
        if (count == 0) return;
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
            gp.ui.ranchShopCursor = (gp.ui.ranchShopCursor - 1 + count) % count;
            gp.playSE(Sounclass.Sounds.SFX_SELECT);
        } else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
            gp.ui.ranchShopCursor = (gp.ui.ranchShopCursor + 1) % count;
            gp.playSE(Sounclass.Sounds.SFX_SELECT);
        } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
            gp.ui.purchaseRanchShopOffer(gp.ui.ranchShopTab, gp.ui.ranchShopCursor);
        }
    }

    public void tackleShopState(int code) {
        if (code == KeyEvent.VK_ESCAPE) {
            gp.gameState = gp.playState;
            gp.playSE(Sounclass.Sounds.SFX_SELECT);
            return;
        }
        int count = gp.ui.getTackleShopOfferCount();
        if (count == 0) return;
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
            gp.ui.tackleShopCursor = (gp.ui.tackleShopCursor - 1 + count) % count;
            gp.playSE(Sounclass.Sounds.SFX_SELECT);
        } else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
            gp.ui.tackleShopCursor = (gp.ui.tackleShopCursor + 1) % count;
            gp.playSE(Sounclass.Sounds.SFX_SELECT);
        } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
            gp.ui.purchaseTackleShopOffer(gp.ui.tackleShopCursor);
        }
    }

    public void professionState(int code) {
        if (code == KeyEvent.VK_ESCAPE) {
            gp.gameState = gp.playState;
            gp.playSE(Sounclass.Sounds.SFX_SELECT);
            return;
        }
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_D
                || code == KeyEvent.VK_LEFT || code == KeyEvent.VK_RIGHT
                || code == KeyEvent.VK_TAB) {
            gp.ui.professionChoiceCursor = (gp.ui.professionChoiceCursor == 0) ? 1 : 0;
            gp.playSE(Sounclass.Sounds.SFX_SELECT);
        } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
            gp.ui.confirmProfessionChoice();
        }
    }
    public String getUserCharacter(String username, String password) {
        return gp.ui.getUserCharacter(username, password);
    }

    public void loadsaveState(int code) {
        gp.ui.loadsaveState(code);
    }

    public void createState(int code) {
        gp.ui.createState(code);
    }

    public void titleState(int code) {
        gp.ui.titleState(code);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if(code == KeyEvent.VK_W){
            upPressed = false;
        }
        if(code == KeyEvent.VK_S){
            downPressed = false;
        }
        if(code == KeyEvent.VK_A){
            leftPressed = false;
        }
        if(code == KeyEvent.VK_D){
            rightPressed = false;
        }
        if(code == KeyEvent.VK_UP){
            upPressed = false;
        }
        if(code == KeyEvent.VK_DOWN){
            downPressed = false;
        }
        if(code == KeyEvent.VK_LEFT){
            leftPressed = false;
        }
        if(code == KeyEvent.VK_RIGHT){
            rightPressed = false;
        }
        if(code == KeyEvent.VK_SPACE || code == KeyEvent.VK_J){
            attackPressed = false;
            if (gp.gameState == gp.fishingState) {
                fishingStateReleased(code);
            }
        }
        if(code == KeyEvent.VK_SHIFT || code == KeyEvent.VK_K){
            dodgePressed = false;
        }
        if (code == KeyEvent.VK_H) {
            if (gp.fighterCombat != null) {
                gp.fighterCombat.setGuardHeld(false);
            }
            if (gp.rangerCombat != null) {
                gp.rangerCombat.setAimHeld(false, gp.gameState == gp.mineState);
            }
            if (gp.scholarCombat != null) {
                gp.scholarCombat.setBarrierHeld(false);
            }
            if (gp.wandererCombat != null) {
                gp.wandererCombat.setVeilHeld(false);
            }
        }
    }
}
