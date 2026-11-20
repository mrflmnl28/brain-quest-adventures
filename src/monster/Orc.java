package monster;

import entity.Entity;
import java.awt.Rectangle;
import java.util.Random;
import my2dgame.Gamepanel;
import objectclass.objAxe;
import objectclass.objCoinBronze;
import objectclass.objShieldBlue;

public class Orc extends Entity{
    Gamepanel gp;
    public static final String monName = "Orc";
    public Orc(Gamepanel gp) {
        super(gp);
        
        this.gp = gp;
        type = type_Orc;
        name = monName;
        speed = 2;
        maxLife = 30;
        life = maxLife;
        attack = 2;
        defense = 2;
        exp = 1;
        
        solidArea = new Rectangle(14,26,30,30);
        solidAreax = solidArea.x;
        solidAreay = solidArea.y;
        solidArea.width = 30;
        solidArea.height = 30;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
        
        getImage();
    }
    
    public void getImage(){
        up1 = setup("monsterpics/Orc BACK1", gp.PlayerTileSize + 16, gp.PlayerTileSize + 12);
        up2 = setup("monsterpics/Orc BACK2", gp.PlayerTileSize + 16, gp.PlayerTileSize+ 12);
        up3 = setup("monsterpics/Orc BACK3", gp.PlayerTileSize+ 16, gp.PlayerTileSize+ 12);
        up4 = setup("monsterpics/Orc BACK4", gp.PlayerTileSize+ 16, gp.PlayerTileSize+ 12);
        down1 = setup("monsterpics/Orc FRONT1", gp.PlayerTileSize+ 16, gp.PlayerTileSize+ 12);
        down2 = setup("monsterpics/Orc FRONT2", gp.PlayerTileSize+ 16, gp.PlayerTileSize+ 12);
        down3 = setup("monsterpics/Orc FRONT3", gp.PlayerTileSize+ 16, gp.PlayerTileSize+ 12);
        down4 = setup("monsterpics/Orc FRONT4", gp.PlayerTileSize+ 16, gp.PlayerTileSize+ 12);
        left1 = setup("monsterpics/Orc LEFT1", gp.PlayerTileSize+ 16, gp.PlayerTileSize+ 12);
        left2 = setup("monsterpics/Orc LEFT2", gp.PlayerTileSize+ 16, gp.PlayerTileSize+ 12);
        left3 = setup("monsterpics/Orc LEFT3", gp.PlayerTileSize+ 16, gp.PlayerTileSize+ 12);
        left4 = setup("monsterpics/Orc LEFT4", gp.PlayerTileSize+ 16, gp.PlayerTileSize+ 12);
        right1 = setup("monsterpics/Orc RIGHT1", gp.PlayerTileSize+ 16, gp.PlayerTileSize+ 12);
        right2 = setup("monsterpics/Orc RIGHT2", gp.PlayerTileSize+ 16, gp.PlayerTileSize+ 12);
        right3 = setup("monsterpics/Orc RIGHT3", gp.PlayerTileSize+ 16, gp.PlayerTileSize+ 12);
        right4 = setup("monsterpics/Orc RIGHT4", gp.PlayerTileSize+ 16, gp.PlayerTileSize+ 12);
    }
    
    public void setAction(){
         actionlockcount++;
        
        if(actionlockcount == 120){
            Random random = new Random();
            int i = random.nextInt(100) +1; // random number 1-100

            if( i <=25){
                direction = "up";
            }
            if(i > 25 && i <= 50){
                direction = "down";
            }
            if( i> 50 && i <= 75){
                direction = "left";
            }
            if( i > 75 && i <=100){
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
    
    public void damageReaction(){
        actionlockcount = 0;
        direction = gp.player.direction;
    }
    
    public void checkDrop() {
       int i = new Random().nextInt(100)+1;
       
       if(i < 97){
           dropItem(new objCoinBronze(gp));
       }
       if(i >= 97 && i <= 98){
           dropItem(new objAxe(gp));
       }
       if(i >= 99 && i <= 100){
           dropItem(new objShieldBlue(gp));
       }
    }
}
