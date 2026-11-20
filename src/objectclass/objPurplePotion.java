package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objPurplePotion extends Entity {
    Gamepanel gp;
    public static final String objName = "Purple Potion";
    public static final int EFFECT_DURATION = 1800;//30secs × 60 frames
    
    public objPurplePotion(Gamepanel gp){
        super(gp);
        this.gp = gp;  
        type = type_consumable;
        name = objName;
        value = 2;
        price = 50;
        stackable = true;
        down1 = setup("objects/potion_purple", gp.PlayerTileSize, gp.PlayerTileSize);
        description = "{Purple Potion}\nDoubles EXP gained from \nmonsters.\nLasts for 30 seconds.";
    }
    
    public boolean use(Entity entity){
        if (gp.player.expBuffActive) {
            gp.ui.previousGameState = gp.gameState;
            gp.gameState = gp.dialoguestate;
            gp.ui.currentdialogue = "You already have an EXP buff active!";
            return false;
        }
        
        gp.ui.previousGameState = gp.gameState;
        gp.gameState = gp.dialoguestate;
        gp.ui.currentdialogue = "You drink the " + name + "!\n"
                + "Your EXP gain is doubled for 30 seconds.";
        
        // Apply buff
        gp.player.expMultiplier = value;
        gp.player.expBuffActive = true;
        gp.player.expBuffCounter = 0;
        gp.ui.potionUsed = true;
        gp.ui.potionUsed = true;
        gp.ui.potionDisplayCounter = 0;
        gp.ui.lastUsedPotionName = name;
        gp.ui.lastUsedEffect = "Attack +" + value;
        
        //gp.playSE(2);
        return true;
    }
}