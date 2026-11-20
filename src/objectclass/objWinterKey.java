package objectclass;
import entity.Entity;
import my2dgame.Gamepanel;

public class objWinterKey extends Entity{
    Gamepanel gp;
    public static final String objName = "winterKey";
    public objWinterKey(Gamepanel gp){
        super(gp);
        this.gp = gp;
        type = type_consumable;
        name = objName;      
        down1 = setup("objects/WINTERkey" , gp.PlayerTileSize, gp.PlayerTileSize);
        description = "{" + name + "}\n An Winter Key for chest!";
        price = 10;
        stackable = true;
    }
    public boolean use(Entity entity){
        gp.gameState = gp.dialoguestate;
            
        gp.ui.currentdialogue = "What are you doing?";
        return false;
    }
}
