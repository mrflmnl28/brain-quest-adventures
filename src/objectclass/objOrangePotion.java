package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objOrangePotion extends Entity {
    Gamepanel gp;
    public static final String objName = "Orange Potion";
    public static final int EFFECT_DURATION = 900;//15secs × 60 frames
    
    public objOrangePotion(Gamepanel gp){
        super(gp);
        this.gp = gp;  
        type = type_consumable;
        name = objName;
        value = 3;
        price = 25;
        stackable = true;
        down1 = setup("objects/potion_orange", gp.PlayerTileSize, gp.PlayerTileSize);
        description = "{Orange Potion}\nTemporarily increases \nyour attack by " + value + ".\nLasts for 15 seconds.";
    }
    
    public boolean use(Entity entity){
        if (gp.player.attackBuffActive) {
            gp.ui.previousGameState = gp.gameState;
            gp.gameState = gp.dialoguestate;
            gp.ui.currentdialogue = "You already have an attack buff active!";
            return false;
        }
        
        gp.ui.previousGameState = gp.gameState;
        gp.gameState = gp.dialoguestate;
        gp.ui.currentdialogue = "You drink the " + name + "!\n"
                + "Your attack has been increased by " + value + " for 15 seconds.";
        
        gp.player.originalAttack = gp.player.attack;
        
        gp.player.attack += value;
        gp.player.attackBuffActive = true;
        gp.player.attackBuffCounter = 0;
        gp.ui.potionUsed = true;
        
        gp.ui.potionUsed = true;
        gp.ui.potionDisplayCounter = 0;
        gp.ui.lastUsedPotionName = name;
        gp.ui.lastUsedEffect = "Attack +" + value;
        
        //gp.playSE(2);
        return true;
    }
}