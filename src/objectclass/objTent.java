
package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;


public class objTent extends Entity {
    Gamepanel gp;
    public static final String objName = "Tent";
    public objTent(Gamepanel gp){
        super(gp);
        this.gp = gp;
        
        type = type_consumable;
        name = objName;
        down1 = setup("objects/tent", gp.PlayerTileSize, gp.PlayerTileSize);
        description = "{Tent}\nYou can sleep until\nnext morning.";
        price = 300;
        stackable = true;
    }
    public boolean use(Entity entity){
        gp.gameState = gp.sleepState;
        gp.playSE(15);
        gp.player.life = gp.player.maxLife;
        gp.player.getSleepingImage(down1);
        return true;
    }
}
