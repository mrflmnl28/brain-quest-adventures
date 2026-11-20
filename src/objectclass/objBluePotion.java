package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objBluePotion extends Entity {
    Gamepanel gp;
    public static final String objName = "Blue Potion";
    public static final int EFFECT_DURATION = 900;//15secs × 60 frames
    
    public objBluePotion(Gamepanel gp){
        super(gp);
        this.gp = gp;  
        type = type_consumable;
        name = objName;
        value = 3;
        price = 25;
        stackable = true;
        down1 = setup("objects/potion_blue", gp.PlayerTileSize, gp.PlayerTileSize);
        description = "{Blue Potion}\nTemporarily increases \nyour defense by " + value + ".\nLasts for 15 seconds.";
    }
    
    public boolean use(Entity entity){
        if (gp.player.defenseBuffActive) {
            gp.ui.previousGameState = gp.gameState;
            gp.gameState = gp.dialoguestate;
            gp.ui.currentdialogue = "You already have a defense buff active!";
            return false;
        }
        
        gp.ui.previousGameState = gp.gameState;
        gp.gameState = gp.dialoguestate;
        gp.ui.currentdialogue = "You drink the " + name + "!\n"
                + "Your defense has been increased by " + value + " for 15 seconds.";
        
        gp.player.originalDefense = gp.player.defense;

        gp.player.defense += value;
        gp.player.defenseBuffActive = true;
        gp.player.defenseBuffCounter = 0;
        gp.ui.potionUsed = true;
        
        gp.ui.potionUsed = true;
        gp.ui.potionDisplayCounter = 0;
        gp.ui.lastUsedPotionName = name;
        gp.ui.lastUsedEffect = "Defense +" + value;
        
        //gp.playSE(2);
        return true;
    }
}