package entity;

import java.awt.Rectangle;
import java.util.Random;
import my2dgame.Gamepanel;

public class MonkAssistant extends Entity {
    
    public MonkAssistant(Gamepanel gp) {
        super(gp);
        
        direction = "down";
        speed = 1; 
        solidArea = new Rectangle(8, 18, 30, 30);
        solidAreax = solidArea.x;
        solidAreay = solidArea.y;
        
        getImage(); // get the image
        setdialogue(); // get the dialogue
    }   
    
    public void getImage() {
        up1 = setup("npc/MonkAssistant BACK1", gp.PlayerTileSize, gp.PlayerTileSize);
        up2 = setup("npc/MonkAssistant BACK2", gp.PlayerTileSize, gp.PlayerTileSize);
        up3 = setup("npc/MonkAssistant BACK3", gp.PlayerTileSize, gp.PlayerTileSize);
        up4 = setup("npc/MonkAssistant BACK4", gp.PlayerTileSize, gp.PlayerTileSize);
        down1 = setup("npc/MonkAssistant FRONT1", gp.PlayerTileSize, gp.PlayerTileSize);
        down2 = setup("npc/MonkAssistant FRONT2", gp.PlayerTileSize, gp.PlayerTileSize);
        down3 = setup("npc/MonkAssistant FRONT3", gp.PlayerTileSize, gp.PlayerTileSize);
        down4 = setup("npc/MonkAssistant FRONT4", gp.PlayerTileSize, gp.PlayerTileSize);
        left1 = setup("npc/MonkAssistant LEFT1", gp.PlayerTileSize, gp.PlayerTileSize);
        left2 = setup("npc/MonkAssistant LEFT2", gp.PlayerTileSize, gp.PlayerTileSize);
        left3 = setup("npc/MonkAssistant LEFT3", gp.PlayerTileSize, gp.PlayerTileSize);
        left4 = setup("npc/MonkAssistant LEFT4", gp.PlayerTileSize, gp.PlayerTileSize);
        right1 = setup("npc/MonkAssistant RIGHT1", gp.PlayerTileSize, gp.PlayerTileSize);
        right2 = setup("npc/MonkAssistant RIGHT2", gp.PlayerTileSize, gp.PlayerTileSize);
        right3 = setup("npc/MonkAssistant RIGHT3", gp.PlayerTileSize, gp.PlayerTileSize);
        right4 = setup("npc/MonkAssistant RIGHT4", gp.PlayerTileSize, gp.PlayerTileSize);
    } 
    
    public void setdialogue() {
        dialogues[0] = "Hello, lad";
        dialogues[1] = "I haven't seen someone in decades";
        dialogues[2] = "So you've come to this\nisland to find the treasure.";
        dialogues[3] = "I'll give you a hint, good luck on you";
    }
    
    public void setAction() {      
        actionlockcount++;
        
        if (actionlockcount == 120) {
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
    
    @Override
    public void speak() {
        super.speak();
    }
}