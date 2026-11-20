
package entity;

import java.awt.Rectangle;
import java.util.Random;
import my2dgame.Gamepanel;
import objectclass.objAxe;
import objectclass.objBluePotion;
import objectclass.objCoinBronze;
import objectclass.objOrangePotion;
import objectclass.objPurplePotion;
import objectclass.objRedPotion;
import objectclass.objShield;
import objectclass.objShieldBlue;
import objectclass.objWeapon;
import objectclass.objboots;
import objectclass.objkey;

public class npcGentleMan extends Entity{
    
    public npcGentleMan(Gamepanel gp) {
        super(gp);
        
        direction = "down";
        speed = 1; 
        solidArea = new Rectangle(8,18,30,30);
        solidAreax = solidArea.x;
        solidAreay = solidArea.y;
        getImage(); // pangkuha ng image
        setdialogue(); // pangkuha ng dialogue
    }   
    
    public void getImage(){
        up1 = setup("npc/gentleMan BACK1", gp.PlayerTileSize, gp.PlayerTileSize);
        up2 = setup("npc/gentleMan BACK2", gp.PlayerTileSize, gp.PlayerTileSize);
        up3 = setup("npc/gentleMan BACK3", gp.PlayerTileSize, gp.PlayerTileSize);
        up4 = setup("npc/gentleMan BACK4", gp.PlayerTileSize, gp.PlayerTileSize);
        down1 = setup("npc/gentleMan FRONT1", gp.PlayerTileSize, gp.PlayerTileSize);
        down2 = setup("npc/gentleMan FRONT2", gp.PlayerTileSize, gp.PlayerTileSize);
        down3 = setup("npc/gentleMan FRONT3", gp.PlayerTileSize, gp.PlayerTileSize);
        down4 = setup("npc/gentleMan FRONT4", gp.PlayerTileSize, gp.PlayerTileSize);
        left1 = setup("npc/gentleMan LEFT1", gp.PlayerTileSize, gp.PlayerTileSize);
        left2 = setup("npc/gentleMan LEFT2", gp.PlayerTileSize, gp.PlayerTileSize);
        left3 = setup("npc/gentleMan LEFT3", gp.PlayerTileSize, gp.PlayerTileSize);
        left4 = setup("npc/gentleMan LEFT4", gp.PlayerTileSize, gp.PlayerTileSize);
        right1 = setup("npc/gentleMan RIGHT1", gp.PlayerTileSize, gp.PlayerTileSize);
        right2 = setup("npc/gentleMan RIGHT2", gp.PlayerTileSize, gp.PlayerTileSize);
        right3 = setup("npc/gentleMan RIGHT3", gp.PlayerTileSize, gp.PlayerTileSize);
        right4 = setup("npc/gentleMan RIGHT4", gp.PlayerTileSize, gp.PlayerTileSize);
    } 
    public void setAction() {      
        actionlockcount++;
        
        if (actionlockcount == 150) {
            Random random = new Random();
            int i = random.nextInt(100) + 1; // random number 1-100

            if (i <= 25) {
                direction = "up";
            }
            if (i > 25 && i <= 50) {
                direction = "down";
            }
            if (i > 50 && i <= 75) {
                direction = "left";
            }
            if (i > 75 && i <= 100) {
                direction = "right";
            }
            
            actionlockcount = 0;
        }   
        
        if (collision) {
            // Move in a new random direction, not the one that caused the collision
            String oldDirection = direction;
            direction = getRandomDirectionExcept(oldDirection);
            collision = false; // Reset collision so NPC can move immediately
        }
    }
    public void setdialogue(){
        dialogues[0] = "So you found me.\nI have some good stuff.\nDo you want to trade?";
    }
   
    public void speak(){
        super.speak();
    }
}