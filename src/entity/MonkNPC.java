package entity;

import java.awt.Rectangle;
import java.util.Random;
import my2dgame.Gamepanel;

public class MonkNPC extends Entity {
    
    public MonkNPC(Gamepanel gp) {
        super(gp);
        
        direction = "down";
        speed = 0; 
        solidArea = new Rectangle(8, 18, 30, 30);
        solidAreax = solidArea.x;
        solidAreay = solidArea.y;
        
        getImage(); // get the image
        setdialogue(); // get the dialogue  
    }   
    
    public void getImage() {
        up1 = setup("npc/Monk BACK1", gp.PlayerTileSize, gp.PlayerTileSize);
        up2 = setup("npc/Monk BACK1", gp.PlayerTileSize, gp.PlayerTileSize);
        up3 = setup("npc/Monk BACK1", gp.PlayerTileSize, gp.PlayerTileSize);
        up4 = setup("npc/Monk BACK1", gp.PlayerTileSize, gp.PlayerTileSize);
        down1 = setup("npc/Monk FRONT1", gp.PlayerTileSize, gp.PlayerTileSize);
        down2 = setup("npc/Monk FRONT1", gp.PlayerTileSize, gp.PlayerTileSize);
        down3 = setup("npc/Monk FRONT1", gp.PlayerTileSize, gp.PlayerTileSize);
        down4 = setup("npc/Monk FRONT1", gp.PlayerTileSize, gp.PlayerTileSize);
        left1 = setup("npc/Monk LEFT1", gp.PlayerTileSize, gp.PlayerTileSize);
        left2 = setup("npc/Monk LEFT1", gp.PlayerTileSize, gp.PlayerTileSize);
        left3 = setup("npc/Monk LEFT1", gp.PlayerTileSize, gp.PlayerTileSize);
        left4 = setup("npc/Monk LEFT1", gp.PlayerTileSize, gp.PlayerTileSize);
        right1 = setup("npc/Monk RIGHT1", gp.PlayerTileSize, gp.PlayerTileSize);
        right2 = setup("npc/Monk RIGHT1", gp.PlayerTileSize, gp.PlayerTileSize);
        right3 = setup("npc/Monk RIGHT1", gp.PlayerTileSize, gp.PlayerTileSize);
        right4 = setup("npc/Monk RIGHT1", gp.PlayerTileSize, gp.PlayerTileSize);
    } 
    
    public void setdialogue() {
        dialogues[0] = "Hello, lad";
        dialogues[1] = "I haven't seen someone in decades";
        dialogues[2] = "So you've come to this\nisland to find the treasure.";
        dialogues[3] = "I'll give you a hint, good luck on you";
    }
   
    @Override
    public void speak() {
        super.speak();
    }
}