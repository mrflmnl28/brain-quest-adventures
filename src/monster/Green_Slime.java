package monster;

import entity.Entity;
import java.awt.Rectangle;
import java.util.Random;
import my2dgame.Gamepanel;
import objectclass.objAxe;
import objectclass.objCoinBronze;
import objectclass.objShieldBlue;

public class Green_Slime extends Entity {
    Gamepanel gp;
    public static final String monName = "Green Slime";
    public Green_Slime(Gamepanel gp) {
        super(gp);
        
        this.gp = gp;
        type = type_monster;
        name = monName;
        speed = 1;
        maxLife = 40;
        life = maxLife;
        attack = 5;
        defense = 0;
        exp = 2;
        
        solidArea = new Rectangle(14, 26, 20, 20);
        solidAreax = solidArea.x;
        solidAreay = solidArea.y;
        solidArea.width = 20;
        solidArea.height = 20;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
        
        getImage();
    }
    
    public void getImage() {
        up1 = setup("monsterpics/greenslime_down_1", gp.PlayerTileSize, gp.PlayerTileSize);
        up2 = setup("monsterpics/greenslime_down_2", gp.PlayerTileSize, gp.PlayerTileSize);
        down1 = setup("monsterpics/greenslime_down_1", gp.PlayerTileSize, gp.PlayerTileSize);
        down2 = setup("monsterpics/greenslime_down_2", gp.PlayerTileSize, gp.PlayerTileSize);
        left1 = setup("monsterpics/greenslime_down_1", gp.PlayerTileSize, gp.PlayerTileSize);
        left2 = setup("monsterpics/greenslime_down_2", gp.PlayerTileSize, gp.PlayerTileSize);
        right1 = setup("monsterpics/greenslime_down_1", gp.PlayerTileSize, gp.PlayerTileSize);
        right2 = setup("monsterpics/greenslime_down_2", gp.PlayerTileSize, gp.PlayerTileSize);
    }
    
    public void setAction() {
        actionlockcount++;
        
        if (actionlockcount == 120) {
            Random random = new Random();
            int i = random.nextInt(100) + 1;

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
    }
    
    public void damageReaction() {
        actionlockcount = 0;
        direction = gp.player.direction;
    }
    
    public void checkDrop() {
        int i = new Random().nextInt(100) + 1;
        
        if (i < 97) {
            int coinValue = new Random().nextInt(5) + 1;
            dropItem(new objCoinBronze(gp, coinValue));
        }
        if (i >= 97 && i <= 98) {
            dropItem(new objAxe(gp));
        }
        if (i >= 99 && i <= 100) {
            dropItem(new objShieldBlue(gp));
        }
    }
}