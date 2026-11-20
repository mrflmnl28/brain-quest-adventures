package entity;

import java.awt.Rectangle;
import my2dgame.Gamepanel;
public class npcWinterLeaderboard extends Entity{
    
    public npcWinterLeaderboard(Gamepanel gp) {
        super(gp);
        
        direction = "right";
        speed = 0; 
        solidArea = new Rectangle(8,18,30,30);
        solidAreax = solidArea.x;
        solidAreay = solidArea.y;
        getImage(); // pangkuha ng image
        setdialogue(); // pangkuha ng dialogue
    }   
    public void getImage(){
        right1 = setup("npc/guard15", gp.PlayerTileSize, gp.PlayerTileSize);
        right2 = setup("npc/guard15", gp.PlayerTileSize, gp.PlayerTileSize);
        right3 = setup("npc/guard15", gp.PlayerTileSize, gp.PlayerTileSize);
        right4 = setup("npc/guard15", gp.PlayerTileSize, gp.PlayerTileSize);
    } 
    
    public void setdialogue(){
        dialogues[0] = "Do you want to check the Leaderboards for this dungeon?";
    }
   
    public void speak(){
        super.speak();
        gp.gameState = gp.LeaderBoardState;
        gp.ui.leaderBoardNum = 13;
        gp.ui.npc = this;
    }
}