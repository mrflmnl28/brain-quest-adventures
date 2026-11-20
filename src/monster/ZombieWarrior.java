package monster;

import entity.Entity;
import java.awt.Rectangle;
import java.util.Random;
import my2dgame.Gamepanel;
import objectclass.objAxe;
import objectclass.objCoinBronze;
import objectclass.objShieldBlue;

public class ZombieWarrior extends Entity{
    Gamepanel gp;
    public ZombieWarrior(Gamepanel gp) {
        super(gp);
        
        this.gp = gp;
        type = type_ZombieWarrior;
        name = "Zombie Warrior";
        speed = 1;
        maxLife = 50;
        life = maxLife;
        attack = 3;
        defense = 3;
        exp = 2;
        
        solidArea = new Rectangle(14,26,40,50);
        solidAreax = solidArea.x;
        solidAreay = solidArea.y;
        solidArea.width = 40;
        solidArea.height = 50;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
        
        getImage();
    }
    
    public void getImage(){
        up1 = setup("monsterpics/ZombieWarrior BACK1", gp.PlayerTileSize + 24, gp.PlayerTileSize + 24);
        up2 = setup("monsterpics/ZombieWarrior BACK2", gp.PlayerTileSize + 24, gp.PlayerTileSize + 24);
        up3 = setup("monsterpics/ZombieWarrior BACK3", gp.PlayerTileSize + 24, gp.PlayerTileSize + 24);
        up4 = setup("monsterpics/ZombieWarrior BACK4", gp.PlayerTileSize + 24, gp.PlayerTileSize + 24);
        down1 = setup("monsterpics/ZombieWarrior FRONT1", gp.PlayerTileSize + 24, gp.PlayerTileSize + 24);
        down2 = setup("monsterpics/ZombieWarrior FRONT2", gp.PlayerTileSize + 24, gp.PlayerTileSize + 24);
        down3 = setup("monsterpics/ZombieWarrior FRONT3", gp.PlayerTileSize + 24, gp.PlayerTileSize + 24);
        down4 = setup("monsterpics/ZombieWarrior FRONT4", gp.PlayerTileSize + 24, gp.PlayerTileSize + 24);
        left1 = setup("monsterpics/ZombieWarrior LEFT1", gp.PlayerTileSize + 24, gp.PlayerTileSize + 24);
        left2 = setup("monsterpics/ZombieWarrior LEFT2", gp.PlayerTileSize + 24, gp.PlayerTileSize + 24);
        left3 = setup("monsterpics/ZombieWarrior LEFT3", gp.PlayerTileSize + 24, gp.PlayerTileSize + 24);
        left4 = setup("monsterpics/ZombieWarrior LEFT4", gp.PlayerTileSize + 24, gp.PlayerTileSize + 24);
        right1 = setup("monsterpics/ZombieWarrior RIGHT1", gp.PlayerTileSize + 24, gp.PlayerTileSize + 24);
        right2 = setup("monsterpics/ZombieWarrior RIGHT2", gp.PlayerTileSize + 24, gp.PlayerTileSize + 24);
        right3 = setup("monsterpics/ZombieWarrior RIGHT3", gp.PlayerTileSize + 24, gp.PlayerTileSize + 24);
        right4 = setup("monsterpics/ZombieWarrior RIGHT 4", gp.PlayerTileSize + 24, gp.PlayerTileSize + 24);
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
