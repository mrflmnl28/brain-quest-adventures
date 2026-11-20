
package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;


public class objRedPotion extends Entity {
    Gamepanel gp;
    public static final String objName = "Red Potion";
    public objRedPotion(Gamepanel gp){
        super(gp);
        this.gp = gp;  
        type = type_consumable;
        name = objName;
        value = 5;
        price = 10;
        stackable = true;
        down1 = setup("objects/portion_red", gp.PlayerTileSize, gp.PlayerTileSize);
        description = "{Red Potion}\nHeals your life by " + value + ".";
    }
    public boolean use(Entity entity){
        gp.ui.previousGameState = gp.gameState;
        gp.gameState = gp.dialoguestate;
        gp.ui.currentdialogue = "You drink the " + name + "!\n"
                + "Your life has been recovered by " + value + ".";
        entity.life += value;
        if(gp.player.life > gp.player.maxLife){
            gp.player.life = gp.player.maxLife;
        }
        //gp.playSE(2);
        return true;
    }
}
