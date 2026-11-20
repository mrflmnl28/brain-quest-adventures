package objectclass;
import entity.Entity;
import my2dgame.Gamepanel;

public class objForestKey extends Entity{
    Gamepanel gp;
    public static final String objName = "forestKey";
    public objForestKey(Gamepanel gp){
        super(gp);
        this.gp = gp;
        type = type_consumable;
        name = objName;      
        down1 = setup("objects/FORESTkey" , gp.PlayerTileSize, gp.PlayerTileSize);
        description = "{" + name + "}\n An ForestKey for chest!";
        price = 10;
        stackable = true;
    }
    public boolean use(Entity entity){
        gp.gameState = gp.dialoguestate;
        
        int objIndex = getDetected(entity, gp.obj, "door");
        
        System.out.println(objIndex);
        if(objIndex != 999){
            gp.ui.currentdialogue = "Are you trying to eat the " + name + "?!\nYou donkey!";
            gp.obj[gp.currentMap][objIndex] = null;
            return true;
        }else{
            
            gp.ui.currentdialogue = "What are you doing?";
            return false;
        }
    }
}
