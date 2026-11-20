package objectclass;
import entity.Entity;
import my2dgame.Gamepanel;

public class objCaveKey extends Entity{
    Gamepanel gp;
    public static final String objName = "caveKey";
    public objCaveKey(Gamepanel gp){
        super(gp);
        this.gp = gp;
        type = type_consumable;
        name = objName;      
        down1 = setup("objects/CAVEkey" , gp.PlayerTileSize, gp.PlayerTileSize);
        description = "{" + name + "}\n An Cave Key for chest!";
        price = 10;
        stackable = true;
    }
    public boolean use(Entity entity){
        gp.gameState = gp.dialoguestate;
        
        gp.ui.currentdialogue = "What are you doing?";
        return false;
    }
}
