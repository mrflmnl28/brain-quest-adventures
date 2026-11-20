
package entity;

import java.awt.Rectangle;
import my2dgame.Gamepanel;

public class npcWoman extends Entity{
    
    public npcWoman(Gamepanel gp) {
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
        down1 = setup("npc/womanNPC", gp.PlayerTileSize, gp.PlayerTileSize);
        down2 = setup("npc/womanNPC", gp.PlayerTileSize, gp.PlayerTileSize);
        down3 = setup("npc/womanNPC", gp.PlayerTileSize, gp.PlayerTileSize);
        down4 = setup("npc/womanNPC", gp.PlayerTileSize, gp.PlayerTileSize);
    } 
    
    public void setdialogue(){
        dialogues[0] = "So you found me.\nI have some good stuff.\nDo you want to trade?";
    }
   
    public void speak(){
        super.speak();
    }
}