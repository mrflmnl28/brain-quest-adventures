package entity;

import java.awt.Rectangle;
import my2dgame.Gamepanel;
public class npcDesertLeaderboard extends Entity{
    
    public npcDesertLeaderboard(Gamepanel gp) {
        super(gp);
        
        direction = "left";
        speed = 0; 
        solidArea = new Rectangle(8,18,30,30);
        solidAreax = solidArea.x;
        solidAreay = solidArea.y;
        getImage(); // pangkuha ng image
        setdialogue(); // pangkuha ng dialogue
    }   
    public void getImage(){
        left1 = setup("npc/guard7", gp.PlayerTileSize, gp.PlayerTileSize);
        left2 = setup("npc/guard7", gp.PlayerTileSize, gp.PlayerTileSize);
        left3 = setup("npc/guard7", gp.PlayerTileSize, gp.PlayerTileSize);
        left4 = setup("npc/guard7", gp.PlayerTileSize, gp.PlayerTileSize);
    } 
    
    public void setdialogue(){
        dialogues[0] = "Do you want to check the Leaderboards for this dungeon?";
    }
   
    public void speak(){
        super.speak();
        gp.gameState = gp.LeaderBoardState;
        gp.ui.leaderBoardNum = 17;
        gp.ui.npc = this;
    }
}