package monster;

import entity.Entity;
import java.awt.Rectangle;
import java.util.Random;
import my2dgame.Gamepanel;
import objectclass.objAxe;
import objectclass.objCoinBronze;
import objectclass.objShieldBlue;

public class Skeleton extends Entity{
    Gamepanel gp;
    public static final String monName = "Skeleton";
    public Skeleton(Gamepanel gp) {
        super(gp);
        
        this.gp = gp;
        type = type_Skeleton;
        name = monName;
        speed = 1;
        maxLife = 70;
        life = maxLife;
        attack = 7;
        defense = 5;
        exp = 4;
        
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
        up1 = setup("monsterpics/Skeleton BACK1", gp.PlayerTileSize + 12, gp.PlayerTileSize + 12);
        up2 = setup("monsterpics/Skeleton BACK2", gp.PlayerTileSize + 12, gp.PlayerTileSize + 12);
        up3 = setup("monsterpics/Skeleton BACK3", gp.PlayerTileSize + 12, gp.PlayerTileSize + 12);
        up4 = setup("monsterpics/Skeleton BACK4", gp.PlayerTileSize + 12, gp.PlayerTileSize + 12);
        down1 = setup("monsterpics/Skeleton FRONT1", gp.PlayerTileSize + 12, gp.PlayerTileSize + 12);
        down2 = setup("monsterpics/Skeleton FRONT2", gp.PlayerTileSize + 12, gp.PlayerTileSize + 12);
        down3 = setup("monsterpics/Skeleton FRONT3", gp.PlayerTileSize + 12, gp.PlayerTileSize + 12);
        down4 = setup("monsterpics/Skeleton FRONT4", gp.PlayerTileSize + 12, gp.PlayerTileSize + 12);
        left1 = setup("monsterpics/Skeleton LEFT1", gp.PlayerTileSize + 12, gp.PlayerTileSize + 12);
        left2 = setup("monsterpics/Skeleton LEFT2", gp.PlayerTileSize + 12, gp.PlayerTileSize + 12);
        left3 = setup("monsterpics/Skeleton LEFT3", gp.PlayerTileSize + 12, gp.PlayerTileSize + 12);
        left4 = setup("monsterpics/Skeleton LEFT4", gp.PlayerTileSize + 12, gp.PlayerTileSize + 12);
        right1 = setup("monsterpics/Skeleton RIGHT1", gp.PlayerTileSize + 12, gp.PlayerTileSize + 12);
        right2 = setup("monsterpics/Skeleton RIGHT2", gp.PlayerTileSize + 12, gp.PlayerTileSize + 12);
        right3 = setup("monsterpics/Skeleton RIGHT3", gp.PlayerTileSize + 12, gp.PlayerTileSize + 12);
        right4 = setup("monsterpics/Skeleton RIGHT4", gp.PlayerTileSize + 12, gp.PlayerTileSize + 12);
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
