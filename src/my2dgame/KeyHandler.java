package my2dgame;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler implements KeyListener{
    Gamepanel gp;
    public boolean upPressed, downPressed, leftPressed, rightPressed, enterPressed, escapePressed, qPressed;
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
        if(code == KeyEvent.VK_W){
            gp.playSE(8);
            if(gp.ui.playerSlotRow != 0){
                gp.ui.playerSlotRow--;
            }
        }
        if(code == KeyEvent.VK_A){
            gp.playSE(8);
            if(gp.ui.playerSlotCol != 0){
                gp.ui.playerSlotCol--;
            }
        }
        if(code == KeyEvent.VK_S){
            gp.playSE(8);
            if(gp.ui.playerSlotRow != 3){
                gp.ui.playerSlotRow++;
            }
        }
        if(code == KeyEvent.VK_D){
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
            // While the quest log is open, W/S walk the list instead of the player.
            if (gp.ui.showQuestLog) {
                int questCount = gp.player.activeQuests.size();
                if (questCount > 0 && (code == KeyEvent.VK_W || code == KeyEvent.VK_UP)) {
                    gp.ui.questSlotRow = (gp.ui.questSlotRow - 1 + questCount) % questCount;
                    gp.playSE(8);
                    return;
                }
                if (questCount > 0 && (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN)) {
                    gp.ui.questSlotRow = (gp.ui.questSlotRow + 1) % questCount;
                    gp.playSE(8);
                    return;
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
            if(code == KeyEvent.VK_ENTER){
               enterPressed = true;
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
        if(code == KeyEvent.VK_C){
            gp.gameState = gp.playState;
        }
       
        if(code == KeyEvent.VK_ENTER){
            gp.player.selectItem();
        }
        
        playerInventory(code);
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
    }
}
