package entity;

import java.awt.Rectangle;
import my2dgame.Gamepanel;
public class npcCaveLeaderboard extends Entity{
    
    public npcCaveLeaderboard(Gamepanel gp) {
        super(gp);
        
        direction = "down";
        speed = 0; 
        solidArea = new Rectangle(8,18,30,30);
        solidAreax = solidArea.x;
        solidAreay = solidArea.y;
        getImage(); // pangkuha ng image
        setdialogue(); // pangkuha ng dialogue
    }   
    public void getImage(){
        down1 = setup("npc/guard1", gp.PlayerTileSize, gp.PlayerTileSize);
        down2 = setup("npc/guard1", gp.PlayerTileSize, gp.PlayerTileSize);
        down3 = setup("npc/guard1", gp.PlayerTileSize, gp.PlayerTileSize);
        down4 = setup("npc/guard1", gp.PlayerTileSize, gp.PlayerTileSize);
    } 
    
    public void setdialogue(){
        dialogues[0] = "Do you want to check the Leaderboards for this dungeon?";
    }
   
    public void speak(){
        super.speak();
        gp.gameState = gp.LeaderBoardState;
        gp.ui.leaderBoardNum = 8;
        gp.ui.npc = this;
    }
}